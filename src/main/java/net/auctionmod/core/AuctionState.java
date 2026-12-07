package net.auctionmod.core;

public enum AuctionState {
   IDLE,
   RUNNING,
   FINISHED;

   // $FF: synthetic method
   private static AuctionState[] $values() {
      return new AuctionState[]{IDLE, RUNNING, FINISHED};
   }
}
