package net.auctionmod.hud;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.auctionmod.config.AuctionConfig;
import net.auctionmod.config.ConfigManager;
import net.auctionmod.core.AuctionSession;
import net.auctionmod.core.MoneyParser;
import net.auctionmod.fx.Easing;
import net.auctionmod.fx.ParticleSystem;
import net.auctionmod.render.FontHelper;
import net.auctionmod.render.PlayerSkins;
import net.auctionmod.render.RenderUtils;
import net.auctionmod.render.Theme;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.class_156;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_408;
import net.minecraft.class_7532;
import net.minecraft.class_8685;
import net.minecraft.class_9779;
import org.joml.Matrix3x2fStack;
import org.lwjgl.glfw.GLFW;

public class AuctionHudOverlay implements HudRenderCallback {
   private static final int BOX_W = 230;
   private static final int BOARD_Y = 110;
   private static final int[] MEDALS = new int[]{-10496, -4144960, -3309774};
   private static final float TWO_PI = ((float)Math.PI * 2F);
   private static boolean isDragging = false;
   private static double dragOriginMouseX = (double)0.0F;
   private static double dragOriginMouseY = (double)0.0F;
   private static int dragOriginOffsetX = 0;
   private static int dragOriginOffsetY = 0;
   private static boolean prevRightClick = false;
   private static final ParticleSystem FX = new ParticleSystem();
   private static final ArrayDeque<FloatText> FLOATS = new ArrayDeque();
   private static long startMs = 0L;
   private static long finishMs = -1L;
   private static long flashMs = -100000L;
   private static long shakeMs = -100000L;
   private static long secondMs = 0L;
   private static long lastFrameMs = 0L;
   private static double shownBid = (double)0.0F;
   private static boolean pendingBurst = false;

   public static void onAuctionStart() {
      startMs = class_156.method_658();
      finishMs = -1L;
      flashMs = -100000L;
      shownBid = (double)0.0F;
      FLOATS.clear();
      FX.clear();
   }

   public static void onSecondTick(int secondsLeft) {
      secondMs = class_156.method_658();
   }

   public static void onNewTopBid(double increment) {
      long now = class_156.method_658();
      flashMs = now;
      FLOATS.addLast(new FloatText("+$" + MoneyParser.formatMoney(increment), now));

      while(FLOATS.size() > 4) {
         FLOATS.removeFirst();
      }

      pendingBurst = true;
      if (ConfigManager.getConfig().enableScreenShake) {
         shakeMs = now;
      }

   }

   public static void onAuctionFinished() {
      finishMs = class_156.method_658();
   }

   public void onHudRender(class_332 drawContext, class_9779 tickCounter) {
      class_310 mc = class_310.method_1551();
      if (mc.field_1724 != null && !mc.field_1690.field_1842) {
         AuctionSession session = AuctionSession.getInstance();
         long now = class_156.method_658();
         float dt = lastFrameMs == 0L ? 16.0F : Math.min(50.0F, (float)(now - lastFrameMs));
         lastFrameMs = now;
         boolean running = session.isRunning();
         float outP = 0.0F;
         if (!running) {
            if (finishMs < 0L || now - finishMs > 350L) {
               return;
            }

            outP = (float)(now - finishMs) / 350.0F;
         }

         class_327 tr = mc.field_1772;
         int sw = mc.method_22683().method_4486();
         int sh = mc.method_22683().method_4502();
         AuctionConfig config = ConfigManager.getConfig();
         float scale = config.hudScale;
         FX.setViewport(sw, sh);
         List<Map.Entry<String, Double>> top = topBidders(session, 3);
         int boxW = 230;
         int boxH = 114 + Math.max(1, top.size()) * 12;
         int scaledW = Math.round((float)boxW * scale);
         int scaledH = Math.round((float)boxH * scale);
         boolean isChatOpen = mc.field_1755 instanceof class_408;
         boolean hovered = handleDrag(mc, config, sw, sh, scaledW, scaledH, isChatOpen);
         int boxX = Math.max(0, Math.min(sw - scaledW, (sw - scaledW) / 2 + config.hudOffsetX));
         int boxY = Math.max(0, Math.min(sh - scaledH, (sh - scaledH) / 2 + config.hudOffsetY));
         int remainingTicks = session.getRemainingTicks();
         int remainingSeconds = (remainingTicks + 19) / 20;
         if (running && remainingTicks > 0 && remainingSeconds <= 5) {
            float va = 0.2F + 0.14F * (float)Math.sin((double)now / (double)110.0F);
            RenderUtils.drawVignette(drawContext, sw, sh, 16717636, va);
         }

         float inP = Easing.outBack((float)(now - startMs) / 450.0F);
         float slideY = (1.0F - inP) * -24.0F - Easing.outCubic(outP) * 24.0F;
         float shakeX = 0.0F;
         float shakeY = 0.0F;
         long shakeAge = now - shakeMs;
         if (shakeAge < 260L) {
            float amp = 2.5F * (1.0F - (float)shakeAge / 260.0F);
            shakeX = (float)Math.sin((double)shakeAge * 0.35) * amp;
            shakeY = (float)Math.cos((double)shakeAge * (double)0.5F) * amp * 0.5F;
         }

         Matrix3x2fStack m = drawContext.method_51448();
         m.pushMatrix();
         m.translate((float)boxX + shakeX, (float)boxY + slideY + shakeY);
         m.scale(scale, scale);
         renderPanel(drawContext, tr, mc, session, config, top, boxW, boxH, now, dt, isChatOpen, hovered || isDragging);
         m.popMatrix();
         if (pendingBurst) {
            pendingBurst = false;
            FX.burstConfetti((float)boxX + (float)boxW / 2.0F * scale, (float)boxY + 80.0F * scale, 16, (-(float)Math.PI / 2F), 1.8F, 4.0F);
         }

         if (!FX.isEmpty()) {
            FX.update(dt);
            drawContext.method_71048();
            FX.render(drawContext);
         }

      }
   }

   private static void renderPanel(class_332 ctx, class_327 tr, class_310 mc, AuctionSession session, AuctionConfig config, List<Map.Entry<String, Double>> top, int boxW, int boxH, long now, float dt, boolean chatOpen, boolean highlight) {
      int accent = Theme.accent();
      int accentBright = Theme.accentBright();
      float glow = highlight ? 1.0F : Theme.pulse(now);
      RenderUtils.drawGlassPanel(ctx, 0, 0, boxW, boxH, highlight ? accentBright : accent, glow, config.backgroundOpacity);
      boolean blink = now / 500L % 2L == 0L;
      RenderUtils.fillRounded(ctx, 9, 8, 4, 4, blink ? -59580 : 1442780996);
      FontHelper.draw(ctx, tr, "LIVE", 16, 6, -44462);
      String title = "ĐẤU GIÁ";
      int titleW = FontHelper.width(tr, title);
      FontHelper.drawShimmer(ctx, tr, title, (boxW - titleW) / 2, 6, -19712, -2347, now, 2400);
      if (chatOpen) {
         FontHelper.draw(ctx, tr, ":::", boxW - 18, 6, highlight ? accentBright : -10193781);
      }

      RenderUtils.drawFadeLine(ctx, 8, 20, boxW - 16, accent);
      int remainingTicks = session.getRemainingTicks();
      int totalTicks = Math.max(1, session.getTotalDurationTicks());
      int seconds = (remainingTicks + 19) / 20;
      float progress = Math.max(0.0F, Math.min(1.0F, (float)remainingTicks / (float)totalTicks));
      float cx = 32.0F;
      float cy = 48.0F;
      float start = (-(float)Math.PI / 2F);
      RenderUtils.drawRingArc(ctx, cx, cy, 14.0F, 19.0F, start, ((float)Math.PI * 2F), -14405564);
      RenderUtils.drawRingArc(ctx, cx, cy, 14.0F, 19.0F, start, progress * ((float)Math.PI * 2F), ringColor(progress, seconds, now));
      String timer = String.format("%02d:%02d", seconds / 60, seconds % 60);
      float beat = 1.0F;
      if (seconds > 0 && seconds <= 5) {
         beat = 1.0F + 0.45F * (1.0F - Easing.outCubic((float)(now - secondMs) / 450.0F));
      }

      int timerW = FontHelper.width(tr, timer);
      int timerColor = seconds <= 5 ? -30080 : -1;
      FontHelper.drawScaled(ctx, tr, timer, cx - (float)timerW * beat / 2.0F, cy - 4.5F * beat, beat, timerColor, true);
      int colX = 60;
      String ign = config.customIgn != null && !config.customIgn.trim().isEmpty() ? config.customIgn.trim() : mc.method_1548().method_1676();
      String hostLabel = "Chủ phiên: ";
      int hostLabelW = FontHelper.width(tr, hostLabel);
      FontHelper.draw(ctx, tr, hostLabel, colX, 27, -7035976);
      FontHelper.draw(ctx, tr, FontHelper.trim(tr, ign, boxW - colX - 8 - hostLabelW), colX + hostLabelW, 27, accentBright);
      class_1799 prize = session.getPrizeStack();
      if (!prize.method_7960()) {
         float bob = (float)Math.sin((double)now / (double)1600.0F * Math.PI * (double)2.0F) * 1.2F;
         Matrix3x2fStack m = ctx.method_51448();
         m.pushMatrix();
         m.translate((float)colX, 37.0F + RenderUtils.snapToPixel(bob, config.hudScale));
         ctx.method_51427(prize, 0, 0);
         ctx.method_51431(tr, prize, 0, 0);
         m.popMatrix();
         String prizeName = prize.method_7964().getString();
         FontHelper.draw(ctx, tr, FontHelper.trim(tr, prizeName, boxW - colX - 28), colX + 20, 42, -920071);
      }

      String modeLabel = "Chế độ: ";
      FontHelper.draw(ctx, tr, modeLabel, colX, 58, -7035976);
      FontHelper.draw(ctx, tr, config.cumulativeBids ? "Cộng dồn" : "Lần cao nhất", colX + FontHelper.width(tr, modeLabel), 58, -208051);
      int cardX = 8;
      int cardY = 72;
      int cardW = boxW - 16;
      int cardH = 32;
      float flash = 1.0F - Easing.clamp01((float)(now - flashMs) / 700.0F);
      RenderUtils.fillRounded(ctx, cardX, cardY, cardW, cardH, Theme.withAlpha(-16718218, 0.06F + 0.22F * flash));
      RenderUtils.drawRoundedBorder(ctx, cardX, cardY, cardW, cardH, Theme.withAlpha(-16718218, 0.25F + 0.45F * flash));
      FontHelper.draw(ctx, tr, "Giá cao nhất", cardX + 6, cardY + 3, -7035976);
      String topBidder = session.getTopBidder();
      double topBid = session.getTopBid();
      shownBid += (topBid - shownBid) * (double)Math.min(1.0F, dt / 90.0F);
      if (Math.abs(topBid - shownBid) < (double)0.5F) {
         shownBid = topBid;
      }

      if (topBidder != null && !topBidder.trim().isEmpty()) {
         String amount = "$" + MoneyParser.formatMoney(shownBid);
         float amountScale = 1.2F;
         float amountW = (float)FontHelper.width(tr, amount) * amountScale;
         FontHelper.drawScaled(ctx, tr, amount, (float)(cardX + cardW - 6) - amountW, (float)(cardY + 14), amountScale, -16718218, true);
         int nameX = cardX + 6;
         if (drawHead(ctx, mc, topBidder, nameX, cardY + 16, 9)) {
            nameX += 13;
         }

         int nameMax = Math.round((float)(cardX + cardW - 6) - amountW - 6.0F - (float)nameX);
         FontHelper.draw(ctx, tr, FontHelper.trim(tr, topBidder, nameMax), nameX, cardY + 16, -1);
      } else {
         String none = "Chưa có";
         if (session.getMinBid() > (double)0.0F) {
            none = none + " (Min: $" + MoneyParser.formatMoney(session.getMinBid()) + ")";
         }

         FontHelper.draw(ctx, tr, none, cardX + 6, cardY + 16, -10193781);
      }

      Iterator<FloatText> it = FLOATS.iterator();

      while(it.hasNext()) {
         FloatText ft = (FloatText)it.next();
         long age = now - ft.startMs();
         if (age > 1100L) {
            it.remove();
         } else {
            float p = (float)age / 1100.0F;
            int w = FontHelper.width(tr, ft.text());
            FontHelper.drawScaled(ctx, tr, ft.text(), (float)(cardX + cardW - 6 - w), (float)(cardY - 4) - p * 16.0F, 1.0F, Theme.withAlpha(-4589878, 1.0F - p), true);
         }
      }

      if (top.isEmpty()) {
         FontHelper.draw(ctx, tr, "Chưa có ai đặt giá.", 12, 110, -10193781);
      } else {
         double max = Math.max((double)1.0F, (Double)((Map.Entry)top.get(0)).getValue());
         int barLeft = 104;
         int barRight = boxW - 62;

         for(int i = 0; i < top.size(); ++i) {
            Map.Entry<String, Double> e = (Map.Entry)top.get(i);
            int y = 110 + i * 12;
            int medal = MEDALS[i];
            FontHelper.draw(ctx, tr, i + 1 + ".", 10, y + 1, medal);
            int nameX = 22;
            if (drawHead(ctx, mc, (String)e.getKey(), nameX, y + 1, 8)) {
               nameX += 11;
            }

            FontHelper.draw(ctx, tr, FontHelper.trim(tr, (String)e.getKey(), barLeft - nameX - 6), nameX, y + 1, -3418655);
            ctx.method_25294(barLeft, y + 5, barRight, y + 7, Theme.withAlpha(-1, 0.08F));
            int fillW = (int)Math.round((double)(barRight - barLeft) * ((Double)e.getValue() / max));
            if (fillW > 0) {
               ctx.method_25294(barLeft, y + 5, barLeft + fillW, y + 7, Theme.withAlpha(medal, 0.85F));
            }

            String amt = "$" + MoneyParser.formatMoney((Double)e.getValue());
            FontHelper.draw(ctx, tr, amt, boxW - 10 - FontHelper.width(tr, amt), y + 1, -7035976);
         }
      }

   }

   private static boolean drawHead(class_332 ctx, class_310 mc, String name, int x, int y, int size) {
      class_8685 skin = PlayerSkins.find(name);
      if (skin == null) {
         return false;
      } else {
         class_7532.method_52722(ctx, skin, x, y, size);
         return true;
      }
   }

   private static int ringColor(float progress, int seconds, long now) {
      int c;
      if (progress > 0.5F) {
         c = RenderUtils.interpolateColor(-19712, -16718218, (progress - 0.5F) / 0.5F);
      } else if (progress > 0.25F) {
         c = RenderUtils.interpolateColor(-44462, -19712, (progress - 0.25F) / 0.25F);
      } else {
         c = -44462;
      }

      if (seconds <= 5 && now / 250L % 2L == 0L) {
         c = -59580;
      }

      return c;
   }

   private static List<Map.Entry<String, Double>> topBidders(AuctionSession session, int limit) {
      List<Map.Entry<String, Double>> entries = new ArrayList(session.getCumulativeBids().entrySet());
      entries.sort((a, b) -> Double.compare((Double)b.getValue(), (Double)a.getValue()));
      return entries.size() > limit ? entries.subList(0, limit) : entries;
   }

   private static boolean handleDrag(class_310 mc, AuctionConfig config, int sw, int sh, int boxWidth, int boxHeight, boolean isChatOpen) {
      if (!isChatOpen) {
         if (isDragging) {
            isDragging = false;
            ConfigManager.save();
         }

         prevRightClick = false;
         return false;
      } else {
         double mouseX = mc.field_1729.method_1603() * (double)sw / (double)mc.method_22683().method_4480();
         double mouseY = mc.field_1729.method_1604() * (double)sh / (double)mc.method_22683().method_4507();
         int currentBoxX = Math.max(0, Math.min(sw - boxWidth, (sw - boxWidth) / 2 + config.hudOffsetX));
         int currentBoxY = Math.max(0, Math.min(sh - boxHeight, (sh - boxHeight) / 2 + config.hudOffsetY));
         boolean hovered = mouseX >= (double)currentBoxX && mouseX <= (double)(currentBoxX + boxWidth) && mouseY >= (double)currentBoxY && mouseY <= (double)(currentBoxY + boxHeight);
         long windowHandle = mc.method_22683().method_4490();
         boolean leftDown = GLFW.glfwGetMouseButton(windowHandle, 0) == 1;
         boolean rightDown = GLFW.glfwGetMouseButton(windowHandle, 1) == 1;
         if (hovered && rightDown && !prevRightClick) {
            config.hudOffsetX = 0;
            config.hudOffsetY = 0;
            ConfigManager.save();
         }

         prevRightClick = rightDown;
         if (!isDragging) {
            if (hovered && leftDown) {
               isDragging = true;
               dragOriginMouseX = mouseX;
               dragOriginMouseY = mouseY;
               dragOriginOffsetX = config.hudOffsetX;
               dragOriginOffsetY = config.hudOffsetY;
            }
         } else if (leftDown) {
            int dx = (int)(mouseX - dragOriginMouseX);
            int dy = (int)(mouseY - dragOriginMouseY);
            int baseX = (sw - boxWidth) / 2;
            int baseY = (sh - boxHeight) / 2;
            int minOffX = -baseX;
            int maxOffX = sw - boxWidth - baseX;
            int minOffY = -baseY;
            int maxOffY = sh - boxHeight - baseY;
            config.hudOffsetX = Math.max(minOffX, Math.min(maxOffX, dragOriginOffsetX + dx));
            config.hudOffsetY = Math.max(minOffY, Math.min(maxOffY, dragOriginOffsetY + dy));
         } else {
            isDragging = false;
            ConfigManager.save();
         }

         return hovered;
      }
   }

   private static record FloatText(String text, long startMs) {
   }
}
