package pl.kuraseke;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** LPM: włącz/wyłącz, przeciągnij po prawej stronie wiersza: suwak. */
public class Menu extends Screen {
    private static final String[] CATS = {"HUD", "Visuale", "Efekty"};
    private static final int W = 320, H = 250;
    private static String cat = "HUD";
    private boolean editHud;
    private Mod drag, slide;
    private int dx, dy;

    public Menu() { super(Component.literal("Kuraseke Visuals")); }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        g.fill(0, 0, width, height, 0x90050912);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        if (editHud) {
            g.drawCenteredString(font, "Przeciągaj elementy HUD. ESC kończy.", width / 2, height - 20, Mod.accent());
            for (Mod m : Mod.values())
                if (m.cat.equals("HUD") && m.on) g.renderOutline(m.x - 1, m.y - 1, 62, 18, Mod.accent());
            return;
        }
        int x = left(), y = top();
        g.fill(x, y, x + W, y + H, 0xF0101826);
        g.fill(x, y, x + W, y + 2, Mod.accent());
        g.drawString(font, "KURASEKE VISUALS", x + 10, y + 10, Mod.accent());
        for (int i = 0; i < CATS.length; i++) {
            boolean sel = CATS[i].equals(cat);
            g.fill(x + 8, y + 28 + i * 22, x + 80, y + 46 + i * 22, sel ? Mod.accent() : 0xFF1B2638);
            g.drawCenteredString(font, CATS[i], x + 44, y + 33 + i * 22, sel ? 0xFF101826 : 0xFFFFFFFF);
        }
        g.drawString(font, "Kolor", x + 10, y + H - 34, Mod.accent());
        g.drawString(font, "Edytuj HUD", x + 10, y + H - 16, 0xFFFFFFFF);
        int row = y + 26;
        for (Mod m : Mod.values()) {
            if (!m.cat.equals(cat)) continue;
            g.fill(x + 90, row, x + W - 8, row + 18, 0xFF1B2638);
            g.fill(x + 94, row + 5, x + 102, row + 13, m.on ? Mod.accent() : 0xFF4A566C);
            g.drawString(font, m.label, x + 108, row + 5, 0xFFFFFFFF);
            if (m.max > m.min) {
                int sx = x + W - 82;
                g.fill(sx, row + 8, sx + 68, row + 10, 0xFF4A566C);
                g.fill(sx, row + 8, sx + (int) (68 * (m.value - m.min) / (m.max - m.min)), row + 10, Mod.accent());
            }
            row += 20;
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (editHud) {
            for (Mod m : Mod.values())
                if (m.cat.equals("HUD") && m.on && mx >= m.x && mx < m.x + 60 && my >= m.y && my < m.y + 16) {
                    drag = m;
                    dx = (int) mx - m.x;
                    dy = (int) my - m.y;
                    return true;
                }
            return true;
        }
        int x = left(), y = top();
        if (mx >= x + 8 && mx < x + 80) {
            for (int i = 0; i < CATS.length; i++)
                if (my >= y + 28 + i * 22 && my < y + 46 + i * 22) cat = CATS[i];
            if (my >= y + H - 38 && my < y + H - 22) Mod.theme = (Mod.theme + 1) % Mod.THEMES.length;
            if (my >= y + H - 20 && my < y + H - 4) editHud = true;
        }
        int row = y + 26;
        for (Mod m : Mod.values()) {
            if (!m.cat.equals(cat)) continue;
            if (mx >= x + 90 && mx < x + W - 8 && my >= row && my < row + 18) {
                if (m.max > m.min && mx >= x + W - 84) { slide = m; setSlider(mx); }
                else m.on = !m.on;
            }
            row += 20;
        }
        return true;
    }

    private void setSlider(double mx) {
        float f = (float) Math.max(0, Math.min(1, (mx - (left() + W - 82)) / 68));
        slide.value = slide.min + f * (slide.max - slide.min);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double ddx, double ddy) {
        if (slide != null) setSlider(mx);
        if (drag != null) {
            drag.x = Math.max(0, Math.min(width - 20, (int) mx - dx));
            drag.y = Math.max(0, Math.min(height - 14, (int) my - dy));
        }
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        drag = null;
        slide = null;
        return true;
    }

    @Override
    public void onClose() {
        Mod.save();
        if (editHud) editHud = false;
        else super.onClose();
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
