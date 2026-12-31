package dev.instacart;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("instacart.properties");

    public static boolean enabled = true;
    public static int chargeTicks = 10;

    public static void load() {
        if (!Files.exists(FILE)) return;
        try (Reader r = Files.newBufferedReader(FILE)) {
            Properties p = new Properties();
            p.load(r);
            enabled = Boolean.parseBoolean(p.getProperty("enabled", "true"));
            chargeTicks = Math.clamp(Integer.parseInt(p.getProperty("chargeTicks", "10")), 3, 20);
        } catch (IOException | NumberFormatException e) {
            System.err.println("[InstaCart] Could not load config: " + e.getMessage());
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("enabled", Boolean.toString(enabled));
        p.setProperty("chargeTicks", Integer.toString(chargeTicks));
        try (Writer w = Files.newBufferedWriter(FILE)) {
            p.store(w, "InstaCart");
        } catch (IOException e) {
            System.err.println("[InstaCart] Could not save config: " + e.getMessage());
        }
    }
}
