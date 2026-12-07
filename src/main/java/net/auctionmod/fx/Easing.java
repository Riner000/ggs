package net.auctionmod.fx;

public final class Easing {
   private Easing() {
   }

   public static float clamp01(float t) {
      return t < 0.0F ? 0.0F : (t > 1.0F ? 1.0F : t);
   }

   public static float outCubic(float t) {
      t = clamp01(t);
      float f = 1.0F - t;
      return 1.0F - f * f * f;
   }

   public static float inOutCubic(float t) {
      t = clamp01(t);
      if (t < 0.5F) {
         return 4.0F * t * t * t;
      } else {
         float f = -2.0F * t + 2.0F;
         return 1.0F - f * f * f / 2.0F;
      }
   }

   public static float outBack(float t) {
      t = clamp01(t);
      float c1 = 1.70158F;
      float c3 = c1 + 1.0F;
      float f = t - 1.0F;
      return 1.0F + c3 * f * f * f + c1 * f * f;
   }

   public static float outElastic(float t) {
      t = clamp01(t);
      if (t != 0.0F && t != 1.0F) {
         double c4 = 2.0943951023931953;
         return (float)(Math.pow((double)2.0F, (double)-10.0F * (double)t) * Math.sin(((double)t * (double)10.0F - (double)0.75F) * c4) + (double)1.0F);
      } else {
         return t;
      }
   }
}
