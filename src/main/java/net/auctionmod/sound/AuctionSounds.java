package net.auctionmod.sound;

import java.util.Random;
import net.auctionmod.config.AuctionConfig;
import net.auctionmod.config.ConfigManager;
import net.minecraft.class_1109;
import net.minecraft.class_1144;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_6880;

public final class AuctionSounds {
   private static final Random RANDOM = new Random();

   private AuctionSounds() {
   }

   private static void play(class_3414 event, float pitch, float volume, int delayTicks) {
      AuctionConfig cfg = ConfigManager.getConfig();
      if (cfg.enableSounds) {
         class_310 client = class_310.method_1551();
         if (client != null) {
            class_1144 manager = client.method_1483();
            if (manager != null) {
               float v = Math.max(0.0F, Math.min(1.0F, volume * cfg.masterVolume));
               if (!(v <= 0.001F)) {
                  float p = Math.max(0.5F, Math.min(2.0F, pitch));
                  class_1109 instance = class_1109.method_4757(event, p, v);
                  if (delayTicks > 0) {
                     manager.method_4872(instance, delayTicks);
                  } else {
                     manager.method_4873(instance);
                  }

               }
            }
         }
      }
   }

   private static void play(class_6880<class_3414> entry, float pitch, float volume, int delayTicks) {
      play((class_3414)entry.comp_349(), pitch, volume, delayTicks);
   }

   public static void click() {
      play((class_6880)class_3417.field_15015, 1.0F, 0.45F, 0);
   }

   public static void auctionStart() {
      play((class_6880)class_3417.field_14793, 1.0F, 0.8F, 0);
      play((class_6880)class_3417.field_14622, 1.0F, 0.6F, 3);
      play((class_6880)class_3417.field_14622, 1.26F, 0.6F, 6);
      play((class_6880)class_3417.field_14622, 1.5F, 0.6F, 9);
   }

   public static void newTopBid(int streak) {
      play(class_3417.field_14627, 1.2F, 0.6F, 0);
      play((class_6880)class_3417.field_14622, 1.0F + (float)Math.min(8, Math.max(0, streak)) * 0.12F, 0.7F, 1);
   }

   public static void countdownTick(int secondsLeft) {
      if (secondsLeft <= 5) {
         play((class_6880)class_3417.field_15047, 0.8F + (float)(5 - secondsLeft) * 0.12F, 0.9F, 0);
         play((class_6880)class_3417.field_15204, 1.8F, 0.5F, 0);
      } else {
         play((class_6880)class_3417.field_15204, 1.5F, 0.45F, 0);
      }

   }

   public static void win() {
      play(class_3417.field_15195, 1.0F, 0.9F, 0);
      play(class_3417.field_14709, 1.0F, 0.6F, 12);
   }

   public static void noWinner() {
      play((class_6880)class_3417.field_14624, 0.9F, 0.8F, 0);
      play((class_6880)class_3417.field_14624, 0.75F, 0.8F, 5);
      play((class_6880)class_3417.field_14624, 0.6F, 0.8F, 10);
   }

   public static void confettiPop() {
      play(class_3417.field_14917, 1.7F, 0.45F, 0);
      play(class_3417.field_14800, 1.4F, 0.35F, 4);
   }

   public static void rocketLaunch() {
      play(class_3417.field_14702, 1.0F, 0.55F, 0);
   }

   public static void fireworkBlast(boolean large) {
      play(large ? class_3417.field_15188 : class_3417.field_14917, 0.9F + RANDOM.nextFloat() * 0.2F, 0.7F, 0);
      if (RANDOM.nextFloat() < 0.6F) {
         play(class_3417.field_14800, 1.0F, 0.5F, 8);
      }

   }

   public static void reelTick(float progress) {
      play((class_6880)class_3417.field_14708, 0.9F + 0.4F * progress, 0.45F, 0);
      play((class_6880)class_3417.field_15204, 1.3F + 0.6F * progress, 0.3F, 0);
   }

   public static void reelLand() {
      play((class_6880)class_3417.field_15047, 0.7F, 1.0F, 0);
      play((class_6880)class_3417.field_14793, 1.0F, 0.8F, 1);
   }

   public static void fireworkPreview() {
      rocketLaunch();
      play(class_3417.field_15188, 1.0F, 0.7F, 14);
      play(class_3417.field_14800, 1.0F, 0.5F, 22);
   }
}
