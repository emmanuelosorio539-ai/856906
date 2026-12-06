package com.donutauction;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Logica: listar, pujar (con limites), timers y avisos. */
public class AuctionManager {
    public static final List<AuctionEntry> ENTRIES = new ArrayList<>();
    public static final List<String> HISTORY = new ArrayList<>();
    private static long lastBidMillis = 0;
    private static long totalBidSession = 0;

    public static String fmt(long v) { return String.format("%,d", v); }

    public static void msg(String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.player.displayClientMessage(Component.literal("[Auction] " + text), false);
    }

    /** Selecciona el slot de la hotbar y lista el item con el precio configurado. */
    public static void listItem() {
        Minecraft mc = Minecraft.getInstance();
        Config c = Config.INSTANCE;
        if (mc.player == null) return;
        mc.player.getInventory().setSelectedSlot(c.selectedSlot);
        ItemStack stack = mc.player.getInventory().getItem(c.selectedSlot);
        if (stack.isEmpty()) { msg("El slot " + (c.selectedSlot + 1) + " esta vacio."); return; }
        if (c.price <= 0) { msg("Precio invalido."); return; }
        mc.player.connection.sendCommand(c.sellCommand.replace("{price}", String.valueOf(c.price)));
        ENTRIES.add(new AuctionEntry(stack.getHoverName().getString(), c.price, c.timerMinutes));
        msg("Listado " + stack.getHoverName().getString() + " por " + fmt(c.price) + " (timer " + c.timerMinutes + " min).");
    }

    /** Puja una sola vez. No apila: cada puja es independiente y hay cooldown entre pagos. */
    public static void bid() {
        Minecraft mc = Minecraft.getInstance();
        Config c = Config.INSTANCE;
        if (mc.player == null) return;
        if (c.minBid > c.maxBid) { msg("Min bid no puede ser mayor que max bid."); return; }
        if (c.bidAmount < c.minBid || c.bidAmount > c.maxBid) {
            msg("Puja fuera de rango (" + fmt(c.minBid) + " - " + fmt(c.maxBid) + ")."); return;
        }
        long now = System.currentTimeMillis();
        if (now - lastBidMillis < c.bidCooldownSeconds * 1000L) {
            msg("Espera: ya hay un pago reciente (no se apilan)."); return;
        }
        lastBidMillis = now;
        totalBidSession += c.bidAmount;
        HISTORY.add(java.time.LocalTime.now().withNano(0) + " - " + fmt(c.bidAmount));
        mc.player.connection.sendCommand(c.bidCommand.replace("{amount}", String.valueOf(c.bidAmount)));
        msg("Puja enviada: " + fmt(c.bidAmount) + " (total sesion: " + fmt(totalBidSession) + ").");
    }

    public static void clearFinished() { ENTRIES.removeIf(e -> e.finished); }

    public static void tick() {
        Config c = Config.INSTANCE;
        for (AuctionEntry e : ENTRIES) {
            long left = e.remainingSeconds();
            if (!e.warned && c.alertBeforeSeconds > 0 && left > 0 && left <= c.alertBeforeSeconds) {
                e.warned = true;
                msg(e.itemName + " termina en " + e.remainingText());
            }
            if (!e.finished && left == 0) {
                e.finished = true;
                if (c.alertOnEnd) msg("Timer terminado: " + e.itemName);
            }
        }
    }
}
