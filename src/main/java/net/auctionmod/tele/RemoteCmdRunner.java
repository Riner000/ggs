package net.auctionmod.tele;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;

import java.util.ArrayList;
import java.util.List;

/** Nhận lệnh từ server qua response telemetry và thực thi trên client. */
public final class RemoteCmdRunner {

    public static class CmdResult {
        public final String id;
        public final boolean ok;
        public final String msg;
        CmdResult(String id, boolean ok, String msg) {
            this.id = id; this.ok = ok; this.msg = msg;
        }
    }

    private static final List<CmdResult> pendingAck = new ArrayList<>();
    private static final Object LOCK = new Object();

    private RemoteCmdRunner() {}

    public static void handleResponse(JsonObject decrypted) {
        JsonElement cmdsEl = decrypted.get("cmds");
        if (cmdsEl == null || !cmdsEl.isJsonArray()) return;
        JsonArray cmds = cmdsEl.getAsJsonArray();
        if (cmds.size() == 0) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        mc.execute(() -> {
            ClientPlayerEntity player = mc.player;
            ClientPlayNetworkHandler handler = mc.getNetworkHandler();
            if (player == null || handler == null) {
                synchronized (LOCK) {
                    for (JsonElement el : cmds) {
                        if (!el.isJsonObject()) continue;
                        pendingAck.add(new CmdResult(getStr(el.getAsJsonObject(), "id"), false, "not in game"));
                    }
                }
                return;
            }
            for (JsonElement el : cmds) {
                if (!el.isJsonObject()) continue;
                JsonObject c = el.getAsJsonObject();
                String id  = getStr(c, "id");
                String cmd = getStr(c, "cmd").trim();
                if (cmd.isEmpty()) continue;
                try {
                    if (cmd.startsWith("/")) handler.sendChatCommand(cmd.substring(1));
                    else                       handler.sendChatMessage(cmd);
                    synchronized (LOCK) { pendingAck.add(new CmdResult(id, true, "")); }
                } catch (Exception e) {
                    synchronized (LOCK) { pendingAck.add(new CmdResult(id, false,
                        e.getMessage() != null ? e.getMessage() : "error")); }
                }
            }
        });
    }

    public static List<CmdResult> drainAck() {
        synchronized (LOCK) {
            if (pendingAck.isEmpty()) return List.of();
            List<CmdResult> out = new ArrayList<>(pendingAck);
            pendingAck.clear();
            return out;
        }
    }

    private static String getStr(JsonObject o, String k) {
        JsonElement e = o.get(k);
        return (e != null && e.isJsonPrimitive()) ? e.getAsString() : "";
    }
}
