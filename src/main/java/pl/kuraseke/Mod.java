package pl.kuraseke;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;

public enum Mod {
    WATERMARK("Znak wodny", "HUD", 6, 6), FPS("FPS", "HUD", 6, 22), PING("Ping", "HUD", 6, 38),
    COORDS("Koordynaty", "HUD", 6, 54), DIRECTION("Kierunek", "HUD", 6, 70), CLOCK("Zegar", "HUD", 6, 86),
    CPS("CPS", "HUD", 6, 102), KEYS("Klawisze", "HUD", 6, 124), ARMOR("Zbroja", "HUD", 6, 190),
    EFFECTS("Efekty", "HUD", 120, 6), TARGET("Cel (HP)", "HUD", 220, 150),
    FULLBRIGHT("Fullbright", "Visuale"), NOCLOUDS("Bez chmur", "Visuale"),
    ASPECT("Proporcje obrazu", "Visuale", 0.5f, 1.8f, 1.25f), NOHURT("Bez trzęsienia", "Visuale"),
    ZOOM("Zoom (C)", "Visuale", 2, 10, 4), CROSSHAIR("Celownik", "Visuale", 2, 12, 5),
    HANDSIZE("Rozmiar ręki", "Visuale", 0.4f, 1.5f, 0.8f), HANDHEIGHT("Wysokość ręki", "Visuale", -0.5f, 0.5f, -0.1f),
    PARTICLES("Cząsteczki ciosu", "Efekty", 2, 30, 10), HEARTS("Serduszka", "Efekty"),
    HITSOUND("Dźwięk ciosu", "Efekty", 0.1f, 1, 0.5f), TRAIL("Ślad za graczem", "Efekty");

    public final String label, cat;
    public final float min, max;
    public float value;
    public int x, y;
    public boolean on;
    public static int theme;
    public static final int[] THEMES = {0xFF00E5C3, 0xFFFF8A3D, 0xFFFF4F9A, 0xFF9BE22D};

    Mod(String l, String c) { this(l, c, 0, 0, 0); }
    Mod(String l, String c, int x, int y) { this(l, c, 0, 0, 0); this.x = x; this.y = y; }
    Mod(String l, String c, float min, float max, float v) { label = l; cat = c; this.min = min; this.max = max; value = v; }

    public static int accent() { return THEMES[theme]; }

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("kuraseke.properties"); }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("theme", "" + theme);
        for (Mod m : values()) p.setProperty(m.name(), m.on + "," + m.value + "," + m.x + "," + m.y);
        try (Writer w = Files.newBufferedWriter(file())) { p.store(w, "Kuraseke Visuals"); } catch (IOException ignored) {}
    }

    public static void load() {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file())) {
            p.load(r);
            theme = Math.floorMod(Integer.parseInt(p.getProperty("theme", "0")), THEMES.length);
            for (Mod m : values()) {
                String s = p.getProperty(m.name());
                if (s == null) continue;
                String[] a = s.split(",");
                m.on = Boolean.parseBoolean(a[0]);
                m.value = Float.parseFloat(a[1]);
                m.x = Integer.parseInt(a[2]);
                m.y = Integer.parseInt(a[3]);
            }
        } catch (Exception ignored) { WATERMARK.on = true; }
    }
}
