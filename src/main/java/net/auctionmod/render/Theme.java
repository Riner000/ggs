package net.auctionmod.render;

import net.auctionmod.config.ConfigManager;

public final class Theme {
   public static final int[] PRESETS = new int[]{-16730920, -5745161, -1292135, -14498466, -680437};
   public static final String[] PRESET_NAMES = new String[]{"Cyan", "Tím", "Hồng", "Lục", "Vàng"};
   public static final int GOLD = -10496;
   public static final int AMBER = -19712;
   public static final int AMBER_LIGHT = -2347;
   public static final int GREEN = -16718218;
   public static final int RED = -44462;
   public static final int TEXT = -1906448;
   public static final int MUTED = -7035976;
   public static final int DIM = -10193781;
   public static final int TRACK = -14800581;

   private Theme() {
   }

   public static int accent() {
      return ConfigManager.getConfig().themeColor | -16777216;
   }

   public static int accentBright() {
      return lighten(accent(), 0.35F);
   }

   public static int lighten(int color, float t) {
      return RenderUtils.interpolateColor(color, color | 16777215, t);
   }

   public static int withAlpha(int color, float alpha) {
      int a = Math.round(clamp01(alpha) * 255.0F);
      return a << 24 | color & 16777215;
   }

   public static int mulAlpha(int color, float factor) {
      int a = Math.round((float)(color >>> 24 & 255) * clamp01(factor));
      return a << 24 | color & 16777215;
   }

   public static float pulse(long nowMs) {
      return !ConfigManager.getConfig().enableGlowPulse ? 0.75F : (float)(Math.sin((double)nowMs / (double)3200.0F * Math.PI * (double)2.0F) * (double)0.5F + (double)0.5F);
   }

   public static float clamp01(float v) {
      return v < 0.0F ? 0.0F : (v > 1.0F ? 1.0F : v);
   }
}
