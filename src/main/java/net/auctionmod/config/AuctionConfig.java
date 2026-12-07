package net.auctionmod.config;

public class AuctionConfig {
   public int defaultTimerSeconds = 60;
   public boolean cumulativeBids = true;
   public String customIgn = "";
   public String defaultItemId = "minecraft:elytra";
   public int defaultItemCount = 1;
   public double minimumStartBid = (double)0.0F;
   public int settingsOffsetX = 0;
   public int settingsOffsetY = 0;
   public int winnerOffsetX = 0;
   public int winnerOffsetY = 0;
   public int hudOffsetX = 0;
   public int hudOffsetY = 0;
   public boolean enableSounds = true;
   public float masterVolume = 0.8F;
   public boolean enableConfetti = true;
   public boolean enableFireworks2D = true;
   public boolean enableWorldFireworks = true;
   public boolean enableScreenShake = false;
   public float particleDensity = 1.0F;
   public boolean enableWinnerReveal = true;
   public boolean enableWinnerModel = true;
   public int themeColor = -16730920;
   public float hudScale = 1.0F;
   public float backgroundOpacity = 0.85F;
   public boolean enableGlowPulse = true;

   public void sanitize() {
      this.masterVolume = clamp(this.masterVolume, 0.0F, 1.0F);
      this.particleDensity = clamp(this.particleDensity, 0.25F, 2.0F);
      this.hudScale = clamp(this.hudScale, 0.75F, 1.5F);
      this.backgroundOpacity = clamp(this.backgroundOpacity, 0.4F, 1.0F);
      this.themeColor |= -16777216;
   }

   private static float clamp(float v, float min, float max) {
      return Float.isNaN(v) ? min : Math.max(min, Math.min(max, v));
   }
}
