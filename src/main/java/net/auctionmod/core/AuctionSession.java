package net.auctionmod.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.auctionmod.config.ConfigManager;
import net.auctionmod.fx.AuctionEffects;
import net.auctionmod.gui.AuctionWinnerScreen;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_437;
import net.minecraft.class_746;

public class AuctionSession {
   private static final AuctionSession INSTANCE = new AuctionSession();
   private AuctionState state;
   private int totalDurationTicks;
   private int remainingTicks;
   private class_1799 prizeStack;
   private String topBidder;
   private double topBid;
   private double minBid;
   private final Map<String, Double> cumulativeBids;
   private int lastSecond;

   public static AuctionSession getInstance() {
      return INSTANCE;
   }

   private AuctionSession() {
      this.state = AuctionState.IDLE;
      this.totalDurationTicks = 0;
      this.remainingTicks = 0;
      this.prizeStack = class_1799.field_8037;
      this.topBidder = "";
      this.topBid = (double)0.0F;
      this.minBid = (double)0.0F;
      this.cumulativeBids = new ConcurrentHashMap();
      this.lastSecond = -1;
   }

   public synchronized void startAuction(int seconds, class_1799 prize, double minBid) {
      if (seconds > 0) {
         this.totalDurationTicks = Math.max(1, seconds * 20);
         this.remainingTicks = this.totalDurationTicks;
         this.prizeStack = prize != null ? prize.method_7972() : class_1799.field_8037;
         this.topBidder = "";
         this.minBid = Math.max((double)0.0F, minBid);
         this.topBid = (double)0.0F;
         this.cumulativeBids.clear();
         this.state = AuctionState.RUNNING;
         this.lastSecond = seconds;
         AuctionEffects.onAuctionStart();
      }
   }

   public synchronized void startAuction(int seconds, class_1799 prize) {
      this.startAuction(seconds, prize, ConfigManager.getConfig().minimumStartBid);
   }

   public synchronized void cancelAuction() {
      this.state = AuctionState.IDLE;
      this.remainingTicks = 0;
      this.totalDurationTicks = 0;
      this.cumulativeBids.clear();
   }

   public synchronized void tick(class_310 client) {
      if (this.state == AuctionState.RUNNING) {
         --this.remainingTicks;
         int secondsLeft = (Math.max(0, this.remainingTicks) + 19) / 20;
         if (secondsLeft != this.lastSecond) {
            this.lastSecond = secondsLeft;
            if (secondsLeft > 0) {
               AuctionEffects.onSecondTick(secondsLeft);
            }
         }

         if (this.remainingTicks <= 0) {
            this.remainingTicks = 0;
            this.state = AuctionState.FINISHED;
            this.onAuctionFinished(client);
         }

      }
   }

   private void onAuctionFinished(class_310 client) {
      String winner = this.topBidder != null && !this.topBidder.trim().isEmpty() ? this.topBidder.trim() : null;
      double finalAmount = this.topBid;
      class_1799 finalPrize = this.prizeStack.method_7972();
      List<String> bidders = new ArrayList(this.cumulativeBids.keySet());
      AuctionEffects.onAuctionFinished();
      if (winner != null) {
         AuctionHistory.add(finalPrize, winner, finalAmount);
      }

      if (client.field_1724 != null) {
         if (winner != null) {
            client.field_1724.method_7353(class_2561.method_43470("§b[AUCTION] §6Phiên đấu giá kết thúc! §aNgười chiến thắng: §f" + winner + " §e($" + MoneyParser.formatMoney(finalAmount) + ")"), false);
         } else {
            client.field_1724.method_7353(class_2561.method_43470("§b[AUCTION] §7Phiên đấu giá kết thúc mà không có ai tham gia."), false);
         }
      }

      client.execute(() -> client.method_1507(new AuctionWinnerScreen(winner, finalAmount, finalPrize, bidders, (class_437)null)));
   }

   public synchronized void registerBid(String player, double amount, class_310 client) {
      if (this.state == AuctionState.RUNNING) {
         if (player != null && !player.trim().isEmpty() && !(amount <= (double)0.0F)) {
            if (this.minBid > (double)0.0F && amount < this.minBid) {
               if (client.field_1724 != null) {
                  class_746 var10000 = client.field_1724;
                  String var10001 = player.trim();
                  var10000.method_7353(class_2561.method_43470("§7[AUCTION] Bỏ qua chuyển tiền từ " + var10001 + " ($" + MoneyParser.formatMoney(amount) + " < Min $" + MoneyParser.formatMoney(this.minBid) + ")"), false);
               }

            } else {
               String cleanName = player.trim();
               boolean cumulative = ConfigManager.getConfig().cumulativeBids;
               double currentTotal = (Double)this.cumulativeBids.getOrDefault(cleanName, (double)0.0F);
               double newTotal = cumulative ? currentTotal + amount : amount;
               this.cumulativeBids.put(cleanName, newTotal);
               if (newTotal > this.topBid) {
                  String previousBidder = this.topBidder;
                  this.topBid = newTotal;
                  this.topBidder = cleanName;
                  AuctionEffects.onNewTopBid(previousBidder, cleanName, newTotal, amount);
                  if (client.field_1724 != null) {
                     client.field_1724.method_7353(class_2561.method_43470("§b[AUCTION] §aTop Bid: §f" + cleanName + " §e($" + MoneyParser.formatMoney(newTotal) + ")"), false);
                  }
               }

            }
         }
      }
   }

   public AuctionState getState() {
      return this.state;
   }

   public boolean isRunning() {
      return this.state == AuctionState.RUNNING;
   }

   public boolean isFinished() {
      return this.state == AuctionState.FINISHED;
   }

   public int getRemainingTicks() {
      return this.remainingTicks;
   }

   public int getTotalDurationTicks() {
      return this.totalDurationTicks;
   }

   public class_1799 getPrizeStack() {
      return this.prizeStack;
   }

   public void setPrizeStack(class_1799 prizeStack) {
      this.prizeStack = prizeStack != null ? prizeStack.method_7972() : class_1799.field_8037;
   }

   public String getTopBidder() {
      return this.topBidder;
   }

   public double getTopBid() {
      return this.topBid;
   }

   public double getMinBid() {
      return this.minBid;
   }

   public Map<String, Double> getCumulativeBids() {
      return this.cumulativeBids;
   }
}
