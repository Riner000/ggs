package net.auctionmod.gui;

import it.unimi.dsi.fastutil.ints.IntList;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import net.auctionmod.config.AuctionConfig;
import net.auctionmod.config.ConfigManager;
import net.auctionmod.core.MoneyParser;
import net.auctionmod.fx.Easing;
import net.auctionmod.fx.ParticleSystem;
import net.auctionmod.gui.widget.ModernButton;
import net.auctionmod.render.FontHelper;
import net.auctionmod.render.PlayerSkins;
import net.auctionmod.render.RenderUtils;
import net.auctionmod.render.Theme;
import net.auctionmod.sound.AuctionSounds;
import net.minecraft.class_1068;
import net.minecraft.class_11909;
import net.minecraft.class_156;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;
import net.minecraft.class_5599;
import net.minecraft.class_5601;
import net.minecraft.class_5602;
import net.minecraft.class_591;
import net.minecraft.class_640;
import net.minecraft.class_7920;
import net.minecraft.class_8685;
import net.minecraft.class_9283;
import net.minecraft.class_9283.class_1782;
import org.joml.Matrix3x2fStack;

public class AuctionWinnerScreen extends class_437 {
   public static final int PANEL_WIDTH = 330;
   public static final int PANEL_HEIGHT = 196;
   private static final int LEFT_W = 100;
   private static final int REVEAL_START = 300;
   private static final int REVEAL_DURATION = 2600;
   private static final int ROW_H = 14;
   private static final int MAX_REEL_NAMES = 10;
   private static final int[] ROCKET_TIMES = new int[]{300, 750, 1250, 1800, 2500, 3300};
   private static final int[] WORLD_FIREWORK_TIMES = new int[]{400, 1400, 2600};
   private static final int[] WORLD_COLORS = new int[]{16732754, 16766784, 6942894, 4244735, 14696699, 16739904};
   private static final String[] TROPHY = new String[]{"2.22222.2", "2.23222.2", ".2232222.", "..22222..", "...222...", "....2....", "...222...", "..11111..", "..11111.."};
   private static final String[] CROWN = new String[]{"2....2....2", "22..222..22", "222.222.222", "22222222222", "24222522242", "22222222222", "11111111111"};
   private static final String[] ARROW_RIGHT = new String[]{"2..", "22.", "222", "22.", "2.."};
   private static final String[] ARROW_LEFT = new String[]{"..2", ".22", "222", ".22", "..2"};
   private static final int[] GOLD_PALETTE = new int[]{-4684277, -10496, -3152, -44462, -12532481};
   private static final int[] GRAY_PALETTE = new int[]{-12102295, -7035976, -3418655, -7035976, -7035976};
   private final AuctionConfig config;
   private final String winner;
   private final double finalAmount;
   private final class_1799 prizeStack;
   private final class_437 parent;
   private final ParticleSystem fx;
   private final Random random;
   private long openMs;
   private long lastFrameMs;
   private long lastRainMs;
   private long copiedMs;
   private boolean openFired;
   private boolean fanfareFired;
   private final boolean[] rocketFired;
   private final boolean[] worldFired;
   private final List<String> reel;
   private boolean useReveal;
   private int reelSteps;
   private long landingT;
   private boolean landed;
   private int lastReelIndex;
   private long lastTickSoundMs;
   private class_591 wideModel;
   private class_591 slimModel;
   private boolean isPanelDragging;
   private double dragOriginMouseX;
   private double dragOriginMouseY;
   private int dragOriginOffsetX;
   private int dragOriginOffsetY;
   private ModernButton copyBtn;
   private ModernButton newSessionBtn;
   private ModernButton confirmBtn;

   public AuctionWinnerScreen(String winner, double finalAmount, class_1799 prizeStack) {
      this(winner, finalAmount, prizeStack, List.of(), (class_437)null);
   }

   public AuctionWinnerScreen(String winner, double finalAmount, class_1799 prizeStack, List<String> candidates, class_437 parent) {
      super(class_2561.method_43470("Kết quả đấu giá"));
      this.config = ConfigManager.getConfig();
      this.fx = new ParticleSystem();
      this.random = new Random();
      this.openMs = -1L;
      this.lastFrameMs = 0L;
      this.lastRainMs = 0L;
      this.copiedMs = -1L;
      this.openFired = false;
      this.fanfareFired = false;
      this.rocketFired = new boolean[ROCKET_TIMES.length];
      this.worldFired = new boolean[WORLD_FIREWORK_TIMES.length];
      this.reel = new ArrayList();
      this.useReveal = false;
      this.reelSteps = 0;
      this.landingT = 0L;
      this.landed = false;
      this.lastReelIndex = Integer.MIN_VALUE;
      this.lastTickSoundMs = 0L;
      this.isPanelDragging = false;
      this.dragOriginMouseX = (double)0.0F;
      this.dragOriginMouseY = (double)0.0F;
      this.dragOriginOffsetX = 0;
      this.dragOriginOffsetY = 0;
      this.winner = winner;
      this.finalAmount = finalAmount;
      this.prizeStack = prizeStack != null ? prizeStack.method_7972() : class_1799.field_8037;
      this.parent = parent;
      this.buildReel(candidates != null ? candidates : List.of());
      if (this.hasWinner()) {
         PlayerSkins.prefetch(winner);
      }

   }

   private boolean hasWinner() {
      return this.winner != null && !this.winner.isEmpty();
   }

   private void buildReel(List<String> candidates) {
      if (this.hasWinner() && this.config.enableWinnerReveal) {
         LinkedHashSet<String> names = new LinkedHashSet();

         for(String c : candidates) {
            if (c != null && !c.isBlank() && !c.equals(this.winner)) {
               names.add(c);
            }
         }

         if (names.size() < 5) {
            class_310 mc = class_310.method_1551();
            if (mc != null && mc.method_1562() != null) {
               for(class_640 entry : mc.method_1562().method_2880()) {
                  String n = entry.method_2966().name();
                  if (n != null && !n.isBlank() && !n.equals(this.winner)) {
                     names.add(n);
                  }

                  if (names.size() >= 9) {
                     break;
                  }
               }
            }
         }

         if (!names.isEmpty()) {
            List<String> list = new ArrayList(names);
            Collections.shuffle(list, this.random);
            if (list.size() > 9) {
               list = new ArrayList(list.subList(0, 9));
            }

            int winnerIndex = this.random.nextInt(list.size() + 1);
            list.add(winnerIndex, this.winner);
            this.reel.addAll(list);
            int n = this.reel.size();
            int loops = Math.max(2, (int)Math.ceil((double)20.0F / (double)n));
            this.reelSteps = loops * n + winnerIndex;
            this.useReveal = true;
            this.landingT = 2900L;
         }
      }
   }

   private double reelPosition(long t) {
      float u = Easing.clamp01((float)(t - 300L) / 2600.0F);
      float f = 1.0F - u;
      return (double)((1.0F - f * f * f * f) * (float)this.reelSteps);
   }

   private boolean isRevealed(long t) {
      return !this.useReveal || t >= this.landingT;
   }

   public int getPanelX() {
      int baseX = (this.field_22789 - 330) / 2;
      int px = baseX + this.config.winnerOffsetX;
      return Math.max(0, Math.min(this.field_22789 - 330, px));
   }

   public int getPanelY() {
      int baseY = (this.field_22790 - 196) / 2;
      int py = baseY + this.config.winnerOffsetY;
      return Math.max(0, Math.min(this.field_22790 - 196, py));
   }

   private void updateWidgetPositions() {
      int x0 = this.getPanelX() + 100 + 6;
      int y = this.getPanelY() + 196 - 28;
      if (this.hasWinner()) {
         this.copyBtn.method_46421(x0);
         this.copyBtn.method_46419(y);
         this.newSessionBtn.method_46421(x0 + 70);
         this.newSessionBtn.method_46419(y);
         this.confirmBtn.method_46421(x0 + 140);
         this.confirmBtn.method_46419(y);
      } else {
         this.newSessionBtn.method_46421(x0);
         this.newSessionBtn.method_46419(y);
         this.confirmBtn.method_46421(x0 + 110);
         this.confirmBtn.method_46419(y);
      }

   }

   protected void method_25426() {
      if (this.hasWinner()) {
         this.copyBtn = (ModernButton)this.method_37063((new ModernButton(0, 0, 64, 20, "Copy tên", this::copyResult)).accent(-10496));
         this.newSessionBtn = (ModernButton)this.method_37063((new ModernButton(0, 0, 64, 20, "Phiên mới", this::openNewSession)).accent(-10496));
         this.confirmBtn = (ModernButton)this.method_37063((new ModernButton(0, 0, 78, 20, "Xác nhận", this::method_25419)).accent(-10496).filled());
      } else {
         this.copyBtn = null;
         this.newSessionBtn = (ModernButton)this.method_37063((new ModernButton(0, 0, 104, 20, "Phiên mới", this::openNewSession)).accent(-7035976));
         this.confirmBtn = (ModernButton)this.method_37063((new ModernButton(0, 0, 104, 20, "Xác nhận", this::method_25419)).accent(-7035976));
      }

      this.updateWidgetPositions();
      if (this.wideModel == null && this.field_22787 != null) {
         class_5599 models = this.field_22787.method_31974();
         this.wideModel = new class_591(models.method_32072(class_5602.field_27577), false);
         class_5601 slimLayer = new class_5601(class_2960.method_60656("player_slim"), "main");
         this.slimModel = new class_591(models.method_32072(slimLayer), true);
      }

   }

   public boolean method_25421() {
      return false;
   }

   private void copyResult() {
      if (this.field_22787 != null && this.hasWinner()) {
         this.field_22787.field_1774.method_1455(this.winner);
      }

      this.copiedMs = class_156.method_658();
      if (this.copyBtn != null) {
         this.copyBtn.method_25355(class_2561.method_43470("Đã copy!"));
      }

   }

   private void openNewSession() {
      if (this.field_22787 != null) {
         ConfigManager.save();
         this.field_22787.method_1507(new AuctionSettingsScreen());
      }

   }

   private class_8685 resolveSkin() {
      class_8685 skin = this.hasWinner() ? PlayerSkins.find(this.winner) : null;
      return skin != null ? skin : class_1068.method_62620();
   }

   private void updateReel(long t, long now) {
      if (this.useReveal) {
         if (t < this.landingT) {
            if (t >= 300L) {
               int idx = (int)Math.floor(this.reelPosition(t));
               if (idx != this.lastReelIndex) {
                  this.lastReelIndex = idx;
                  if (now - this.lastTickSoundMs >= 45L) {
                     this.lastTickSoundMs = now;
                     AuctionSounds.reelTick(Easing.clamp01((float)(t - 300L) / 2600.0F));
                  }
               }
            }
         } else if (!this.landed) {
            this.landed = true;
            AuctionSounds.reelLand();
         }

      }
   }

   private void runCelebration(long ct, long now) {
      if (!this.hasWinner()) {
         if (!this.openFired) {
            this.openFired = true;
            AuctionSounds.noWinner();
         }

      } else if (ct >= 0L) {
         if (!this.openFired) {
            this.openFired = true;
            AuctionSounds.confettiPop();
            float up = (-(float)Math.PI / 2F);
            this.fx.burstConfetti(0.0F, (float)this.field_22790, 90, up + 0.55F, 0.7F, 10.5F);
            this.fx.burstConfetti((float)this.field_22789, (float)this.field_22790, 90, up - 0.55F, 0.7F, 10.5F);
         }

         if (!this.fanfareFired && ct >= 150L) {
            this.fanfareFired = true;
            AuctionSounds.win();
         }

         for(int i = 0; i < ROCKET_TIMES.length; ++i) {
            if (!this.rocketFired[i] && ct >= (long)ROCKET_TIMES[i]) {
               this.rocketFired[i] = true;
               this.fx.launchRocket();
            }
         }

         for(int i = 0; i < WORLD_FIREWORK_TIMES.length; ++i) {
            if (!this.worldFired[i] && ct >= (long)WORLD_FIREWORK_TIMES[i]) {
               this.worldFired[i] = true;
               this.spawnWorldFirework(i);
            }
         }

         if (ct >= 1800L && ct <= 3800L && now - this.lastRainMs >= 180L) {
            this.lastRainMs = now;

            for(int j = 0; j < 4; ++j) {
               this.fx.burstConfetti(this.random.nextFloat() * (float)this.field_22789, -8.0F, 3, ((float)Math.PI / 2F), 0.6F, 2.0F);
            }
         }

      }
   }

   private void spawnWorldFirework(int index) {
      if (this.config.enableWorldFireworks && this.field_22787 != null && this.field_22787.field_1687 != null && this.field_22787.field_1724 != null) {
         double x = this.field_22787.field_1724.method_23317() + (this.random.nextDouble() - (double)0.5F) * (double)12.0F;
         double y = this.field_22787.field_1724.method_23318() + (double)8.0F + this.random.nextDouble() * (double)5.0F;
         double z = this.field_22787.field_1724.method_23321() + (this.random.nextDouble() - (double)0.5F) * (double)12.0F;
         IntList colors = IntList.of(WORLD_COLORS[this.random.nextInt(WORLD_COLORS.length)], WORLD_COLORS[this.random.nextInt(WORLD_COLORS.length)]);
         IntList fade = IntList.of(16777215);
         class_9283.class_1782 type = index % 2 == 0 ? class_1782.field_7977 : class_1782.field_7973;
         this.field_22787.field_1687.method_8547(x, y, z, (double)0.0F, (double)0.0F, (double)0.0F, List.of(new class_9283(type, colors, fade, true, true)));
      }
   }

   public void method_25420(class_332 context, int mouseX, int mouseY, float delta) {
      float fade = this.openMs < 0L ? 0.0F : Easing.clamp01((float)(class_156.method_658() - this.openMs) / 400.0F);
      context.method_25296(0, 0, this.field_22789, this.field_22790, Theme.withAlpha(-16052192, 0.55F * fade), Theme.withAlpha(-16777216, 0.75F * fade));
   }

   public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
      long now = class_156.method_658();
      if (this.openMs < 0L) {
         this.openMs = now;
         this.lastFrameMs = now;
      }

      long t = now - this.openMs;
      float dt = Math.min(50.0F, (float)(now - this.lastFrameMs));
      this.lastFrameMs = now;
      if (this.copyBtn != null && this.copiedMs > 0L && now - this.copiedMs > 1500L) {
         this.copiedMs = -1L;
         this.copyBtn.method_25355(class_2561.method_43470("Copy tên"));
      }

      this.fx.setViewport(this.field_22789, this.field_22790);
      this.updateReel(t, now);
      this.runCelebration(this.useReveal ? t - this.landingT - 80L : t, now);
      this.fx.update(dt);
      this.fx.renderFireworks(context);
      int px = this.getPanelX();
      int py = this.getPanelY();
      float pop = this.hasWinner() ? Easing.outBack((float)t / 600.0F) : Easing.outCubic((float)t / 400.0F);
      float scale = 0.6F + 0.4F * pop;
      float pcx = (float)px + 165.0F;
      float pcy = (float)py + 98.0F;
      Matrix3x2fStack m = context.method_51448();
      m.pushMatrix();
      m.translate(pcx, pcy);
      m.scale(scale, scale);
      m.translate(-pcx, -pcy);
      this.drawPanelContent(context, px, py, now, t);
      m.popMatrix();
      float buttonAlpha = Easing.clamp01((float)(t - 250L) / 300.0F);

      for(ModernButton b : new ModernButton[]{this.copyBtn, this.newSessionBtn, this.confirmBtn}) {
         if (b != null) {
            b.method_25350(buttonAlpha);
            b.field_22764 = buttonAlpha > 0.02F;
         }
      }

      super.method_25394(context, mouseX, mouseY, delta);
      context.method_71048();
      this.fx.renderConfetti(context);
   }

   private void drawPanelContent(class_332 context, int px, int py, long now, long t) {
      boolean win = this.hasWinner();
      int accent = win ? -10496 : -10193781;
      int border = this.isPanelDragging ? (win ? -8062 : -7035976) : accent;
      float breath = this.isPanelDragging ? 1.0F : (win ? Theme.pulse(now) : 0.2F);
      RenderUtils.drawGlassPanel(context, px, py, 330, 196, border, breath, Math.max(0.9F, this.config.backgroundOpacity));
      int cx = px + 165;
      String title = "KẾT QUẢ ĐẤU GIÁ";
      int titleW = FontHelper.width(this.field_22793, title);
      int titleX = cx - titleW / 2;
      if (win) {
         FontHelper.drawShimmer(context, this.field_22793, title, titleX, py + 8, -19712, -2347, now, 2400);
      } else {
         FontHelper.draw(context, this.field_22793, title, titleX, py + 8, -7035976);
      }

      int[] palette = win ? GOLD_PALETTE : GRAY_PALETTE;
      RenderUtils.drawPixelArt(context, titleX - 15, py + 7, TROPHY, palette, 1);
      RenderUtils.drawPixelArt(context, titleX + titleW + 6, py + 7, TROPHY, palette, 1);
      FontHelper.draw(context, this.field_22793, ":::", px + 330 - 18, py + 8, this.isPanelDragging ? -1906448 : -10193781);
      RenderUtils.drawFadeLine(context, px + 14, py + 22, 302, accent);
      context.method_25294(px + 100, py + 30, px + 100 + 1, py + 196 - 10, 285212671);
      int rx = px + 100 + 115;
      if (!win) {
         int sx = px + 50 - 16;
         RenderUtils.drawSlotBox(context, sx, py + 70, 32);
         if (!this.prizeStack.method_7960()) {
            context.method_51427(this.prizeStack, sx + 8, py + 78);
         }

         String noWin = "Không có ai đấu giá";
         float s = 1.2F;
         float w = (float)FontHelper.width(this.field_22793, noWin) * s;
         FontHelper.drawScaled(context, this.field_22793, noWin, (float)rx - w / 2.0F, (float)(py + 56), s, -44462, true);
         FontHelper.drawCentered(context, this.field_22793, "Phiên đấu giá đã kết thúc", rx, py + 82, -7035976);
         FontHelper.drawCentered(context, this.field_22793, "mà không có ai tham gia.", rx, py + 94, -7035976);
      } else {
         this.drawWinnerModel(context, px, py, t);
         FontHelper.drawCentered(context, this.field_22793, "Người thắng cuộc", rx, py + 28, -7035976);
         boolean revealed = this.isRevealed(t);
         if (revealed) {
            this.drawRevealedName(context, rx, py, now, t);
         } else {
            this.drawReel(context, rx, py, t);
         }

         String bidLabel = "Giá thắng: ";
         String bidValue;
         if (revealed) {
            long since = this.useReveal ? t - this.landingT : t;
            double shown = this.finalAmount * (double)Easing.outCubic((float)(since - 200L) / 1200.0F);
            bidValue = "$" + MoneyParser.formatMoney(shown);
         } else {
            bidValue = "$???";
         }

         int labelW = FontHelper.width(this.field_22793, bidLabel);
         int valueW = FontHelper.width(this.field_22793, bidValue);
         int bidX = rx - (labelW + valueW) / 2;
         FontHelper.draw(context, this.field_22793, bidLabel, bidX, py + 62, -460036);
         FontHelper.draw(context, this.field_22793, bidValue, bidX + labelW, py + 62, revealed ? -16718218 : -10193781);
         RenderUtils.drawFadeLine(context, px + 100 + 10, py + 76, 210, accent);
         FontHelper.drawCentered(context, this.field_22793, "Giải thưởng", rx, py + 81, -7035976);
         int slot = 40;
         int slotX = rx - slot / 2;
         int slotY = py + 92;
         RenderUtils.drawPrizeSlot(context, slotX, slotY, slot, -10496, now);
         if (!this.prizeStack.method_7960()) {
            Matrix3x2fStack m = context.method_51448();
            float bob = (float)Math.sin((double)now / (double)1600.0F * Math.PI * (double)2.0F) * 1.2F;
            float itemScale = 2.0F;
            m.pushMatrix();
            m.translate((float)rx, (float)slotY + (float)slot / 2.0F + RenderUtils.snapToPixel(bob));
            m.scale(itemScale, itemScale);
            m.translate(-8.0F, -8.0F);
            context.method_51427(this.prizeStack, 0, 0);
            context.method_51431(this.field_22793, this.prizeStack, 0, 0);
            m.popMatrix();
            int count = this.prizeStack.method_7947();
            String var10000 = this.prizeStack.method_7964().getString();
            String prizeName = var10000 + (count > 1 ? " x" + count : "");
            FontHelper.drawCentered(context, this.field_22793, FontHelper.trim(this.field_22793, prizeName, 214), rx, py + 137, -1906448);
         }

      }
   }

   private void drawReel(class_332 context, int rx, int py, long t) {
      int boxW = 170;
      int boxH = 20;
      int bx = rx - boxW / 2;
      int by = py + 38;
      RenderUtils.fillRounded(context, bx, by, boxW, boxH, -16381422);
      RenderUtils.drawRoundedBorder(context, bx, by, boxW, boxH, Theme.withAlpha(-10496, 0.45F));
      RenderUtils.drawPixelArt(context, bx - 6, by + 7, ARROW_RIGHT, GOLD_PALETTE, 1);
      RenderUtils.drawPixelArt(context, bx + boxW + 3, by + 7, ARROW_LEFT, GOLD_PALETTE, 1);
      double pos = this.reelPosition(t);
      int base = (int)Math.floor(pos);
      int size = this.reel.size();
      float centerY = (float)by + (float)boxH / 2.0F;
      float nameScale = 1.25F;
      context.method_44379(bx + 1, by + 1, bx + boxW - 1, by + boxH - 1);

      for(int k = -1; k <= 2; ++k) {
         int i = base + k;
         String name = (String)this.reel.get(Math.floorMod(i, size));
         float dy = (float)(((double)i - pos) * (double)14.0F);
         float dist = Math.min(1.0F, Math.abs(dy) / 14.0F);
         int color = RenderUtils.interpolateColor(-1, -10193781, dist);
         float w = (float)FontHelper.width(this.field_22793, name) * nameScale;
         FontHelper.drawScaled(context, this.field_22793, name, (float)rx - w / 2.0F, centerY + dy - 4.5F * nameScale, nameScale, Theme.withAlpha(color, 1.0F - dist * 0.6F), true);
      }

      context.method_44380();
   }

   private void drawRevealedName(class_332 context, int rx, int py, long now, long t) {
      long since = this.useReveal ? t - this.landingT : 10000L;
      float punch = 1.0F + 0.35F * (1.0F - Easing.outCubic((float)since / 350.0F));
      float nameScale = 1.45F * punch;
      int nameW = FontHelper.width(this.field_22793, this.winner);
      float nameX = (float)rx - (float)nameW * nameScale / 2.0F + 7.0F;
      float nameY = (float)py + 48.0F - 4.5F * nameScale;
      Matrix3x2fStack m = context.method_51448();
      m.pushMatrix();
      m.translate(nameX, nameY);
      m.scale(nameScale, nameScale);
      FontHelper.drawShimmer(context, this.field_22793, this.winner, 0, 0, -16121, -1, now, 2000);
      m.popMatrix();
      float bob = (float)Math.sin((double)now / (double)1600.0F * Math.PI * (double)2.0F) * 1.2F;
      m.pushMatrix();
      m.translate(nameX - 15.0F, (float)py + 44.0F + bob);
      RenderUtils.drawPixelArt(context, 0, 0, CROWN, GOLD_PALETTE, 1);
      m.popMatrix();
   }

   private void drawWinnerModel(class_332 context, int px, int py, long t) {
      int boxX = px + 14;
      int boxY = py + 30;
      int boxW = 72;
      int boxH = 128;
      int colCx = px + 50;
      RenderUtils.fillPill(context, colCx - 28, py + 154, 56, 7, Theme.withAlpha(-10496, 0.14F));
      RenderUtils.fillPill(context, colCx - 18, py + 156, 36, 3, Theme.withAlpha(-10496, 0.28F));
      if (this.config.enableWinnerModel) {
         if (!this.isRevealed(t)) {
            float pulse = 0.35F + 0.25F * (float)Math.sin((double)t / (double)220.0F);
            String q = "?";
            float s = 3.0F;
            float w = (float)FontHelper.width(this.field_22793, q) * s;
            FontHelper.drawScaled(context, this.field_22793, q, (float)colCx - w / 2.0F, (float)boxY + (float)boxH / 2.0F - 14.0F, s, Theme.withAlpha(-10496, pulse), true);
         } else if (this.wideModel != null && this.slimModel != null) {
            long since = this.useReveal ? t - this.landingT : t;
            float appear = Easing.outBack((float)since / 500.0F);
            if (!(appear <= 0.02F)) {
               class_8685 skin = this.resolveSkin();
               class_591 model = skin.comp_1629() == class_7920.field_41122 ? this.slimModel : this.wideModel;
               float modelScale = 0.97F * (float)boxH / 2.125F * appear;
               float yRotation = 25.0F + (float)Math.sin((double)t / (double)1400.0F) * 35.0F;
               context.method_70854(model, skin.comp_1626().comp_3627(), modelScale, -5.0F, yRotation, -1.0625F, boxX, boxY, boxX + boxW, boxY + boxH);
               PlayerSkins.Status status = PlayerSkins.status(this.winner);
               if (status != PlayerSkins.Status.FOUND) {
                  String note = status == PlayerSkins.Status.LOADING ? "Đang tải skin..." : "Không tìm thấy skin";
                  FontHelper.drawCentered(context, this.field_22793, note, colCx, py + 166, -10193781);
               }

            }
         }
      }
   }

   public boolean method_25402(class_11909 click, boolean bl) {
      int px = this.getPanelX();
      int py = this.getPanelY();
      double mouseX = click.comp_4798();
      double mouseY = click.comp_4799();
      int button = click.method_74245();
      if (button == 1 && mouseX >= (double)px && mouseX <= (double)(px + 330) && mouseY >= (double)py && mouseY <= (double)(py + 24)) {
         this.config.winnerOffsetX = 0;
         this.config.winnerOffsetY = 0;
         this.updateWidgetPositions();
         ConfigManager.save();
         return true;
      } else {
         boolean handled = super.method_25402(click, bl);
         if (handled) {
            return true;
         } else if (button == 0 && mouseX >= (double)px && mouseX <= (double)(px + 330) && mouseY >= (double)py && mouseY <= (double)(py + 196)) {
            this.isPanelDragging = true;
            this.dragOriginMouseX = mouseX;
            this.dragOriginMouseY = mouseY;
            this.dragOriginOffsetX = this.config.winnerOffsetX;
            this.dragOriginOffsetY = this.config.winnerOffsetY;
            return true;
         } else {
            return false;
         }
      }
   }

   public boolean method_25403(class_11909 click, double deltaX, double deltaY) {
      if (this.isPanelDragging && click.method_74245() == 0) {
         int dx = (int)(click.comp_4798() - this.dragOriginMouseX);
         int dy = (int)(click.comp_4799() - this.dragOriginMouseY);
         int baseX = (this.field_22789 - 330) / 2;
         int baseY = (this.field_22790 - 196) / 2;
         this.config.winnerOffsetX = Math.max(-baseX, Math.min(this.field_22789 - 330 - baseX, this.dragOriginOffsetX + dx));
         this.config.winnerOffsetY = Math.max(-baseY, Math.min(this.field_22790 - 196 - baseY, this.dragOriginOffsetY + dy));
         this.updateWidgetPositions();
         return true;
      } else {
         return super.method_25403(click, deltaX, deltaY);
      }
   }

   public boolean method_25406(class_11909 click) {
      if (this.isPanelDragging && click.method_74245() == 0) {
         this.isPanelDragging = false;
         ConfigManager.save();
         return true;
      } else {
         return super.method_25406(click);
      }
   }

   public void method_25419() {
      ConfigManager.save();
      if (this.parent != null && this.field_22787 != null) {
         this.field_22787.method_1507(this.parent);
      } else {
         super.method_25419();
      }

   }
}
