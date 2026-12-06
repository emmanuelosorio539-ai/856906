package com.donutauction;

import com.mojang.brigadier.Command;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

public class DonutAuctionClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();
        ClientTickEvents.END_CLIENT_TICK.register(client -> AuctionManager.tick());

        // /aucmod -> abre el panel | /aucmod list -> subastas | /aucmod clear
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("aucmod")
                .executes(ctx -> {
                    Minecraft mc = Minecraft.getInstance();
                    mc.execute(() -> mc.setScreenAndShow(new AuctionScreen()));
                    return Command.SINGLE_SUCCESS;
                })
                .then(ClientCommandManager.literal("list").executes(ctx -> {
                    if (AuctionManager.ENTRIES.isEmpty()) AuctionManager.msg("Sin subastas.");
                    for (AuctionEntry e : AuctionManager.ENTRIES)
                        AuctionManager.msg(e.itemName + " | " + AuctionManager.fmt(e.price) + " | " + (e.finished ? "TERMINADA" : e.remainingText()));
                    return Command.SINGLE_SUCCESS;
                }))
                .then(ClientCommandManager.literal("history").executes(ctx -> {
                    if (AuctionManager.HISTORY.isEmpty()) AuctionManager.msg("Sin pujas.");
                    for (String h : AuctionManager.HISTORY) AuctionManager.msg(h);
                    return Command.SINGLE_SUCCESS;
                }))
                .then(ClientCommandManager.literal("clear").executes(ctx -> {
                    AuctionManager.ENTRIES.clear();
                    AuctionManager.msg("Lista limpiada.");
                    return Command.SINGLE_SUCCESS;
                }))));
    }
}
