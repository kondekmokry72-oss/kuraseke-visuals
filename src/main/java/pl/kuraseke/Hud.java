package pl.kuraseke;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public class Hud {
    private static final ArrayDeque<Long> clicks = new ArrayDeque<>();
    private static boolean wasDown;

    public static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        var p = mc.player;
        long now = System.currentTimeMillis();
        boolean down = mc.screen == null && GLFW.glfwGetMouseButton(mc.getWindow().getWindow(), 0) == GLFW.GLFW_PRESS;
        if (down && !wasDown) clicks.add(now);
        wasDown = down;
        while (!clicks.isEmpty() && now - clicks.peek() > 1000) clicks.poll();

        if (Mod.WATERMARK.on) text(g, Mod.WATERMARK, "Kuraseke Visuals");
        if (Mod.FPS.on) text(g, Mod.FPS, mc.getFps() + " FPS");
        if (Mod.PING.on && mc.getConnection() != null) {
            var info = mc.getConnection().getPlayerInfo(p.getUUID());
            if (info != null) text(g, Mod.PING, info.getLatency() + " ms");
        }
        if (Mod.COORDS.on) text(g, Mod.COORDS, "XYZ " + p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ());
        if (Mod.DIRECTION.on) text(g, Mod.DIRECTION, p.getDirection().getName().toUpperCase());
        if (Mod.CLOCK.on) text(g, Mod.CLOCK, LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        if (Mod.CPS.on) text(g, Mod.CPS, clicks.size() + " CPS");
        if (Mod.KEYS.on) {
            int x = Mod.KEYS.x, y = Mod.KEYS.y;
            key(g, "W", x + 20, y, mc.options.keyUp.isDown());
            key(g, "A", x, y + 20, mc.options.keyLeft.isDown());
            key(g, "S", x + 20, y + 20, mc.options.keyDown.isDown());
            key(g, "D", x + 40, y + 20, mc.options.keyRight.isDown());
            key(g, "_", x + 20, y + 40, mc.options.keyJump.isDown());
        }
        if (Mod.ARMOR.on) {
            var armor = p.getInventory().armor;
            for (int i = 0; i < armor.size(); i++) {
                ItemStack s = armor.get(armor.size() - 1 - i);
                g.renderItem(s, Mod.ARMOR.x + i * 18, Mod.ARMOR.y);
                g.renderItemDecorations(mc.font, s, Mod.ARMOR.x + i * 18, Mod.ARMOR.y);
            }
        }
        if (Mod.EFFECTS.on) {
            int y = Mod.EFFECTS.y;
            for (var e : p.getActiveEffects()) {
                String t = e.getEffect().value().getDisplayName().getString() + " " + (e.getAmplifier() + 1)
                        + (e.isInfiniteDuration() ? "" : "  " + e.getDuration() / 20 + "s");
                box(g, t, Mod.EFFECTS.x, y);
                y += 15;
            }
        }
        if (Mod.TARGET.on && mc.crosshairPickEntity instanceof LivingEntity t) {
            int x = Mod.TARGET.x, y = Mod.TARGET.y;
            g.fill(x, y, x + 110, y + 28, 0xC0101826);
            g.drawString(mc.font, t.getName().getString(), x + 5, y + 5, 0xFFFFFFFF);
            float hp = Math.min(1, t.getHealth() / t.getMaxHealth());
            g.fill(x + 5, y + 19, x + 105, y + 23, 0xFF303A4D);
            g.fill(x + 5, y + 19, x + 5 + (int) (100 * hp), y + 23, Mod.accent());
        }
    }

    private static void text(GuiGraphics g, Mod m, String s) { box(g, s, m.x, m.y); }

    private static void box(GuiGraphics g, String s, int x, int y) {
        var font = Minecraft.getInstance().font;
        g.fill(x, y, x + font.width(s) + 10, y + 14, 0xC0101826);
        g.fill(x, y, x + 2, y + 14, Mod.accent());
        g.drawString(font, s, x + 6, y + 3, 0xFFFFFFFF);
    }

    private static void key(GuiGraphics g, String s, int x, int y, boolean down) {
        g.fill(x, y, x + 18, y + 18, down ? Mod.accent() : 0xC0101826);
        g.drawCenteredString(Minecraft.getInstance().font, s, x + 9, y + 5, 0xFFFFFFFF);
    }
}
