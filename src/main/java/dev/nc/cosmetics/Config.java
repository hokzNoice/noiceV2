package dev.nc.cosmetics;

import com.google.gson.Gson;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
    public boolean cape = true, angelWings = false, darkWings = true, halo = true, crown = false;
    public boolean jumpCircles = true, hitEffects = true, shockwave = true, hud = true;

    public int sky = 0;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nccosmetics.json");

    static Config load() {
        try {
            if (Files.exists(FILE)) {
                Config c = new Gson().fromJson(Files.readString(FILE), Config.class);
                if (c != null) return c;
            }
        } catch (Exception e) {
            System.err.println("[NC] config: " + e);
        }
        return new Config();
    }

    void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(this));
        } catch (Exception e) {
            System.err.println("[NC] config: " + e);
        }
    }
}
