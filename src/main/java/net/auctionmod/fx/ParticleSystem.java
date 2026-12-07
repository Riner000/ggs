package net.auctionmod.fx;

import java.util.Random;
import net.auctionmod.config.AuctionConfig;
import net.auctionmod.config.ConfigManager;
import net.auctionmod.render.Theme;
import net.auctionmod.sound.AuctionSounds;
import net.minecraft.class_332;
import org.joml.Matrix3x2fStack;

public final class ParticleSystem {
   public static final int[] COLORS = new int[]{-44462, -10432, -9834322, -12532481, -2080517, -37312, -1};
   private static final int MAX_CONFETTI = 900;
   private static final int MAX_SPARKS = 1600;
   private static final int MAX_ROCKETS = 16;
   private static final int TRAIL = 10;
   private final Confetti[] confetti = new Confetti[900];
   private final Spark[] sparks = new Spark[1600];
   private final Rocket[] rockets = new Rocket[16];
   private int confettiCount;
   private int sparkCount;
   private int rocketCount;
   private final Random random = new Random();
   private int width = 320;
   private int height = 240;
   private float unit = 1.0F;

   public ParticleSystem() {
      for(int i = 0; i < 900; ++i) {
         this.confetti[i] = new Confetti();
      }

      for(int i = 0; i < 1600; ++i) {
         this.sparks[i] = new Spark();
      }

      for(int i = 0; i < 16; ++i) {
         this.rockets[i] = new Rocket();
      }

   }

   public void setViewport(int w, int h) {
      this.width = Math.max(1, w);
      this.height = Math.max(1, h);
      this.unit = Math.max(0.5F, (float)this.height / 360.0F);
   }

   public boolean isEmpty() {
      return this.confettiCount == 0 && this.sparkCount == 0 && this.rocketCount == 0;
   }

   public void clear() {
      this.confettiCount = 0;
      this.sparkCount = 0;
      this.rocketCount = 0;
   }

   public void burstConfetti(float x, float y, int count, float angle, float spread, float speed) {
      AuctionConfig cfg = ConfigManager.getConfig();
      if (cfg.enableConfetti) {
         int n = Math.round((float)count * cfg.particleDensity);

         for(int i = 0; i < n && this.confettiCount < 900; ++i) {
            Confetti c = this.confetti[this.confettiCount++];
            float a = angle + (this.random.nextFloat() - 0.5F) * spread;
            float s = speed * this.unit * (0.45F + this.random.nextFloat() * 0.75F);
            c.x = x;
            c.y = y;
            c.vx = (float)Math.cos((double)a) * s;
            c.vy = (float)Math.sin((double)a) * s;
            c.w = 2.0F + this.random.nextFloat() * 2.5F;
            c.h = 4.0F + this.random.nextFloat() * 3.0F;
            c.rot = this.random.nextFloat() * 6.2832F;
            c.vr = (this.random.nextFloat() - 0.5F) * 0.3F;
            c.phase = this.random.nextFloat() * 6.2832F;
            c.vp = 0.08F + this.random.nextFloat() * 0.2F;
            c.color = COLORS[this.random.nextInt(COLORS.length)];
            c.life = 0.0F;
            c.max = 230.0F + this.random.nextFloat() * 120.0F;
            c.ribbon = this.random.nextFloat() < 0.2F;
         }

      }
   }

   public void launchRocket() {
      if (ConfigManager.getConfig().enableFireworks2D && this.rocketCount < 16) {
         Rocket r = this.rockets[this.rocketCount++];
         r.x = (float)this.width * (0.12F + this.random.nextFloat() * 0.76F);
         r.y = (float)this.height + 4.0F;
         r.vx = (this.random.nextFloat() - 0.5F) * 1.2F * this.unit;
         r.vy = -(6.2F + this.random.nextFloat() * 2.2F) * this.unit;
         r.color = COLORS[this.random.nextInt(6)];
         r.trailCount = 0;
         AuctionSounds.rocketLaunch();
      }
   }

   public void update(float dtMs) {
      float k = Math.max(0.0F, Math.min(3.0F, dtMs / 16.667F));
      if (k != 0.0F && !this.isEmpty()) {
         float gravity = 0.13F * this.unit * k;

         for(int i = this.rocketCount - 1; i >= 0; --i) {
            Rocket r = this.rockets[i];
            if (r.trailCount == 10) {
               System.arraycopy(r.trail, 2, r.trail, 0, 18);
               --r.trailCount;
            }

            r.trail[r.trailCount * 2] = r.x;
            r.trail[r.trailCount * 2 + 1] = r.y;
            ++r.trailCount;
            r.x += r.vx * k;
            r.y += r.vy * k;
            r.vy += gravity;
            if (r.vy >= -0.6F * this.unit) {
               this.explode(r.x, r.y, r.color);
               this.removeRocket(i);
            }
         }

         float sparkDrag = (float)Math.pow(0.975, (double)k);
         float sparkGravity = 0.045F * this.unit * k;

         for(int i = this.sparkCount - 1; i >= 0; --i) {
            Spark s = this.sparks[i];
            s.vx *= sparkDrag;
            s.vy = s.vy * sparkDrag + sparkGravity;
            s.x += s.vx * k;
            s.y += s.vy * k;
            s.life += k;
            if (s.life >= s.max) {
               this.removeSpark(i);
            }
         }

         float dragX = (float)Math.pow(0.985, (double)k);
         float dragY = (float)Math.pow(0.99, (double)k);
         float confettiGravity = 0.12F * this.unit * k;
         float terminal = 2.5F * this.unit;

         for(int i = this.confettiCount - 1; i >= 0; --i) {
            Confetti c = this.confetti[i];
            c.vx *= dragX;
            c.vy = Math.min(c.vy * dragY + confettiGravity, terminal);
            c.phase += c.vp * k;
            c.x += (c.vx + (float)Math.sin((double)c.phase) * 0.5F * this.unit) * k;
            c.y += c.vy * k;
            c.rot += c.vr * k;
            c.life += k;
            if (c.life > c.max || c.y > (float)(this.height + 20)) {
               this.removeConfetti(i);
            }
         }

      }
   }

   private void explode(float x, float y, int color) {
      float density = ConfigManager.getConfig().particleDensity;
      int n = Math.round(75.0F * density);
      int color2 = COLORS[this.random.nextInt(6)];
      boolean ring = this.random.nextFloat() < 0.35F;

      for(int i = 0; i < n && this.sparkCount < 1600; ++i) {
         Spark s = this.sparks[this.sparkCount++];
         float a = (float)((double)i / (double)n * Math.PI * (double)2.0F) + this.random.nextFloat() * 0.08F;
         float sp = (ring ? 2.2F : 0.7F + this.random.nextFloat() * 1.8F) * this.unit;
         s.x = x;
         s.y = y;
         s.vx = (float)Math.cos((double)a) * sp;
         s.vy = (float)Math.sin((double)a) * sp;
         s.color = i % 3 == 0 ? color2 : color;
         s.life = 0.0F;
         s.max = 55.0F + this.random.nextFloat() * 35.0F;
         s.twinkle = this.random.nextFloat() < 0.3F;
      }

      AuctionSounds.fireworkBlast(this.random.nextFloat() < 0.4F);
   }

   public void renderFireworks(class_332 context) {
      Matrix3x2fStack m = context.method_51448();

      for(int i = 0; i < this.rocketCount; ++i) {
         Rocket r = this.rockets[i];

         for(int j = 0; j < r.trailCount; ++j) {
            float a = ((float)j + 1.0F) / (float)r.trailCount * 0.7F;
            int tx = Math.round(r.trail[j * 2]);
            int ty = Math.round(r.trail[j * 2 + 1]);
            context.method_25294(tx, ty, tx + 1, ty + 2, Theme.withAlpha(-5720, a));
         }

         int hx = Math.round(r.x);
         int hy = Math.round(r.y);
         context.method_25294(hx - 1, hy - 1, hx + 1, hy + 1, -1);
      }

      for(int i = 0; i < this.sparkCount; ++i) {
         Spark s = this.sparks[i];
         float a = 1.0F - s.life / s.max;
         if (s.twinkle && this.random.nextFloat() < 0.35F) {
            a *= 0.15F;
         }

         if (!(a < 0.03F)) {
            float speed = (float)Math.hypot((double)s.vx, (double)s.vy);
            int len = Math.max(1, Math.round(speed * 3.0F));
            m.pushMatrix();
            m.translate(s.x, s.y);
            m.rotate((float)Math.atan2((double)s.vy, (double)s.vx));
            context.method_25294(-len, 0, 1, 1, Theme.withAlpha(s.color, a));
            m.popMatrix();
         }
      }

   }

   public void renderConfetti(class_332 context) {
      Matrix3x2fStack m = context.method_51448();

      for(int i = 0; i < this.confettiCount; ++i) {
         Confetti c = this.confetti[i];
         float a = Math.min(1.0F, (c.max - c.life) / 40.0F);
         int col = Theme.withAlpha(c.color, a);
         float flip = (float)Math.cos((double)c.phase);
         if (Math.abs(flip) < 0.08F) {
            flip = flip < 0.0F ? -0.08F : 0.08F;
         }

         m.pushMatrix();
         m.translate(c.x, c.y);
         m.rotate(c.rot);
         m.scale(1.0F, flip);
         if (c.ribbon) {
            int hw = Math.max(2, Math.round(c.w));
            context.method_25294(-hw, 0, hw, 1, col);
         } else {
            int hw = Math.max(1, Math.round(c.w / 2.0F));
            int hh = Math.max(1, Math.round(c.h / 2.0F));
            context.method_25294(-hw, -hh, hw, hh, col);
         }

         m.popMatrix();
      }

   }

   public void render(class_332 context) {
      this.renderFireworks(context);
      this.renderConfetti(context);
   }

   private void removeConfetti(int i) {
      int last = --this.confettiCount;
      Confetti tmp = this.confetti[i];
      this.confetti[i] = this.confetti[last];
      this.confetti[last] = tmp;
   }

   private void removeSpark(int i) {
      int last = --this.sparkCount;
      Spark tmp = this.sparks[i];
      this.sparks[i] = this.sparks[last];
      this.sparks[last] = tmp;
   }

   private void removeRocket(int i) {
      int last = --this.rocketCount;
      Rocket tmp = this.rockets[i];
      this.rockets[i] = this.rockets[last];
      this.rockets[last] = tmp;
   }

   private static final class Confetti {
      float x;
      float y;
      float vx;
      float vy;
      float w;
      float h;
      float rot;
      float vr;
      float phase;
      float vp;
      float life;
      float max;
      int color;
      boolean ribbon;
   }

   private static final class Spark {
      float x;
      float y;
      float vx;
      float vy;
      float life;
      float max;
      int color;
      boolean twinkle;
   }

   private static final class Rocket {
      float x;
      float y;
      float vx;
      float vy;
      int color;
      final float[] trail = new float[20];
      int trailCount;
   }
}
