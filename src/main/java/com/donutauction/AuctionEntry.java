package com.donutauction;

/** Una subasta que estas siguiendo con su timer local. */
public class AuctionEntry {
    public final String itemName;
    public final long price;
    public final long endMillis;
    public boolean warned = false;
    public boolean finished = false;

    public AuctionEntry(String itemName, long price, int minutes) {
        this.itemName = itemName;
        this.price = price;
        this.endMillis = System.currentTimeMillis() + minutes * 60_000L;
    }

    public long remainingSeconds() {
        return Math.max(0, (endMillis - System.currentTimeMillis()) / 1000);
    }

    public String remainingText() {
        long s = remainingSeconds();
        return String.format("%02d:%02d:%02d", s / 3600, (s % 3600) / 60, s % 60);
    }
}
