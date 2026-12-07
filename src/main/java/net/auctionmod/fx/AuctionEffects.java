package net.auctionmod.fx;

import net.auctionmod.hud.AuctionHudOverlay;
import net.auctionmod.sound.AuctionSounds;
import net.minecraft.class_156;

public final class AuctionEffects {
   private static final long STREAK_WINDOW_MS = 8000L;
   private static long lastTopBidMs = 0L;
   private static int streak = 0;

   private AuctionEffects() {
   }

   public static void onAuctionStart() {
      streak = 0;
      lastTopBidMs = 0L;
      AuctionHudOverlay.onAuctionStart();
      AuctionSounds.auctionStart();
   }

   public static void onSecondTick(int secondsLeft) {
      AuctionHudOverlay.onSecondTick(secondsLeft);
      if (secondsLeft <= 10) {
         AuctionSounds.countdownTick(secondsLeft);
      }

   }

   public static void onNewTopBid(String previousBidder, String newBidder, double newTotal, double increment) {
      long now = class_156.method_658();
      boolean outbid = previousBidder != null && !previousBidder.isEmpty() && !previousBidder.equals(newBidder);
      streak = outbid && now - lastTopBidMs < 8000L ? streak + 1 : 0;
      lastTopBidMs = now;
      AuctionSounds.newTopBid(streak);
      AuctionHudOverlay.onNewTopBid(increment);
   }

   public static void onAuctionFinished() {
      AuctionHudOverlay.onAuctionFinished();
   }
}
