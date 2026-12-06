package com.donutauction;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Configuracion guardada en config/donutauction.json */
public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("donutauction.json");
    public static Config INSTANCE = new Config();

    // Comandos configurables (ajustalos a los comandos reales del servidor)
    public String sellCommand = "ah sell {price}";
    public String bidCommand = "ah bid {amount}";

    // Ultimos valores usados
    public long price = 1000;
    public long minBid = 100;
    public long maxBid = 10000;
    public long bidAmount = 100;
    public int timerMinutes = 60;
    public int selectedSlot = 0;

    // Opciones
    public boolean alertOnEnd = true;
    public int alertBeforeSeconds = 60;   // aviso antes de que acabe (0 = desactivado)
    public int bidCooldownSeconds = 3;    // anti-apilado: un pago a la vez

    public static void load() {
        try {
            if (Files.exists(FILE)) INSTANCE = GSON.fromJson(Files.readString(FILE), Config.class);
        } catch (Exception e) { INSTANCE = new Config(); }
        if (INSTANCE == null) INSTANCE = new Config();
    }

    public static void save() {
        try { Files.writeString(FILE, GSON.toJson(INSTANCE)); } catch (Exception ignored) {}
    }
}
