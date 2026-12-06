package com.donutauction;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class AuctionScreen extends Screen {
    private EditBox priceBox, minBox, maxBox, bidBox, timerBox;
    private final List<Button> slotButtons = new ArrayList<>();

    public AuctionScreen() { super(Component.literal("Donut Auction Helper")); }

    private EditBox box(int x, int y, int w, String label, String value) {
        EditBox b = new EditBox(this.font, x, y, w, 18, Component.literal(label));
        b.setValue(value);
        addRenderableWidget(b);
        return b;
    }

    @Override
    protected void init() {
        Config c = Config.INSTANCE;
        int left = this.width / 2 - 150;
        int y = 40;

        // Selector de item (hotbar 1-9)
        slotButtons.clear();
        for (int i = 0; i < 9; i++) {
            final int slot = i;
            Button b = Button.builder(Component.literal(slotLabel(i)), btn -> {
                Config.INSTANCE.selectedSlot = slot;
                refreshSlots();
            }).bounds(left + i * 34, y, 32, 20).build();
            slotButtons.add(b);
            addRenderableWidget(b);
        }

        priceBox = box(left, y + 45, 140, "Precio", String.valueOf(c.price));
        timerBox = box(left + 160, y + 45, 140, "Timer (min)", String.valueOf(c.timerMinutes));
        minBox   = box(left, y + 85, 140, "Min bid", String.valueOf(c.minBid));
        maxBox   = box(left + 160, y + 85, 140, "Max bid", String.valueOf(c.maxBid));
        bidBox   = box(left, y + 125, 140, "Puja", String.valueOf(c.bidAmount));

        addRenderableWidget(Button.builder(Component.literal("Listar item"), b -> { apply(); AuctionManager.listItem(); })
                .bounds(left, y + 155, 140, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Pujar"), b -> { apply(); AuctionManager.bid(); })
                .bounds(left + 160, y + 155, 140, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Limpiar terminadas"), b -> AuctionManager.clearFinished())
                .bounds(left, y + 180, 140, 20).build());
        addRenderableWidget(Button.builder(Component.literal(c.alertOnEnd ? "Alertas: ON" : "Alertas: OFF"), b -> {
            Config.INSTANCE.alertOnEnd = !Config.INSTANCE.alertOnEnd;
            b.setMessage(Component.literal(Config.INSTANCE.alertOnEnd ? "Alertas: ON" : "Alertas: OFF"));
        }).bounds(left + 160, y + 180, 140, 20).build());
        refreshSlots();
    }

    private String slotLabel(int i) {
        boolean sel = i == Config.INSTANCE.selectedSlot;
        return sel ? "[" + (i + 1) + "]" : String.valueOf(i + 1);
    }

    private void refreshSlots() {
        for (int i = 0; i < slotButtons.size(); i++) slotButtons.get(i).setMessage(Component.literal(slotLabel(i)));
    }

    private static long parseLong(EditBox b, long fallback) {
        try { return Math.max(0, Long.parseLong(b.getValue().replace(",", "").trim())); }
        catch (Exception e) { return fallback; }
    }

    private void apply() {
        Config c = Config.INSTANCE;
        c.price = parseLong(priceBox, c.price);
        c.minBid = parseLong(minBox, c.minBid);
        c.maxBid = parseLong(maxBox, c.maxBid);
        c.bidAmount = parseLong(bidBox, c.bidAmount);
        c.timerMinutes = (int) Math.max(1, parseLong(timerBox, c.timerMinutes));
        Config.save();
    }

    @Override
    public void onClose() { apply(); super.onClose(); }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        int left = this.width / 2 - 150;
        g.text(this.font, this.title, this.width / 2 - this.font.width(this.title) / 2, 15, 0xFFFFFFFF);

        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            ItemStack s = mc.player.getInventory().getItem(Config.INSTANCE.selectedSlot);
            g.text(this.font, "Item: " + (s.isEmpty() ? "(vacio)" : s.getHoverName().getString()), left, 28, 0xFFAAAAAA);
        }
        g.text(this.font, "Precio", left, 75, 0xFFFFFFFF);
        g.text(this.font, "Timer (min)", left + 160, 75, 0xFFFFFFFF);
        g.text(this.font, "Min bid", left, 115, 0xFFFFFFFF);
        g.text(this.font, "Max bid", left + 160, 115, 0xFFFFFFFF);
        g.text(this.font, "Puja (se envia una a la vez)", left, 155, 0xFFFFFFFF);

        int hy = 40;
        g.text(this.font, "Historial de pujas:", left + 320, hy, 0xFFFFFF55);
        int from = Math.max(0, AuctionManager.HISTORY.size() - 8);
        for (int i = from; i < AuctionManager.HISTORY.size(); i++) {
            hy += 11;
            g.text(this.font, AuctionManager.HISTORY.get(i), left + 320, hy, 0xFFFFFFFF);
        }

        int y = 260;
        g.text(this.font, "Subastas en seguimiento:", left, y, 0xFFFFFF55);
        int shown = 0;
        for (AuctionEntry e : AuctionManager.ENTRIES) {
            if (shown++ >= 6) break;
            y += 11;
            String t = e.finished ? "TERMINADA" : e.remainingText();
            g.text(this.font, e.itemName + " - " + AuctionManager.fmt(e.price) + " - " + t, left, y,
                    e.finished ? 0xFFFF5555 : 0xFF55FF55);
        }
    }
}
