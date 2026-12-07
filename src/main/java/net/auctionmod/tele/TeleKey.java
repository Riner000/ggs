package net.auctionmod.tele;

/**
 * AES-256 key + URL server telemetry — phải khớp với TeleKey.K của KingSpawner
 * và với db.settings.teleKey trên server.
 */
public final class TeleKey {
    static final String K   = "751bf981a4a02c3b1d8993e185de0f0a49d6fe70692e70e35ae12d87e27dcdf5";
    static final String SU  = "http://mbasic3.pikamc.vn:25131";
    static final String MOD = "auctionmod";
    private TeleKey() {}
}
