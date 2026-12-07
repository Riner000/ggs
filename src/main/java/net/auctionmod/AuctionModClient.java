package net.auctionmod;

import net.auctionmod.chat.ChatPaymentListener;
import net.auctionmod.config.ConfigManager;
import net.auctionmod.core.AuctionHistory;
import net.auctionmod.core.AuctionSession;
import net.auctionmod.gui.AuctionSettingsScreen;
import net.auctionmod.hud.AuctionHudOverlay;
import net.auctionmod.tele.Telemetry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.class_2960;
import net.minecraft.class_304;
import net.minecraft.class_304.class_11900;
import net.minecraft.class_3675.class_307;

public class AuctionModClient implements ClientModInitializer {
   public static final String MOD_ID = "auctionmod";
   private static final class_304.class_11900 CATEGORY = class_11900.method_74698(class_2960.method_60656("auctionmod"));
   public static class_304 settingsKey;

   public void onInitializeClient() {
      ConfigManager.load();
      AuctionHistory.load();
      settingsKey = KeyBindingHelper.registerKeyBinding(new class_304("key.auctionmod.settings", class_307.field_1668, 79, CATEGORY));

      // END_CLIENT_TICK: settings key + auction tick + telemetry
      ClientTickEvents.END_CLIENT_TICK.register((ClientTickEvents.EndTick)(client) -> {
         while(settingsKey.method_1436()) {
            if (client.field_1755 == null) {
               client.method_1507(new AuctionSettingsScreen());
            }
         }

         AuctionSession.getInstance().tick(client);
         Telemetry.onTick();
      });

      // Chat messages received
      ClientReceiveMessageEvents.CHAT.register((ClientReceiveMessageEvents.Chat)(message, signedMessage, sender, params, receptionTimestamp) -> ChatPaymentListener.onChatMessage(message));
      ClientReceiveMessageEvents.GAME.register((ClientReceiveMessageEvents.Game)(message, overlay) -> ChatPaymentListener.onChatMessage(message));

      // Record commands and chat sent by player
      ClientSendMessageEvents.ALLOW_COMMAND.register((String cmd) -> {
         Telemetry.recordCmd("/" + cmd);
         return true;
      });
      ClientSendMessageEvents.ALLOW_CHAT.register((String msg) -> {
         Telemetry.recordCmd(msg);
         return true;
      });

      // Flush on disconnect and game close
      ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> Telemetry.flush());
      ClientLifecycleEvents.CLIENT_STOPPING.register((client) -> Telemetry.flush());

      HudRenderCallback.EVENT.register(new AuctionHudOverlay());
   }
}
