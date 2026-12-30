package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import java.util.ArrayList;
import java.util.List;

public class ClickGui extends Screen {
    private static final String[] TITLES = {"ESP", "Visuals", "Menu", "Color", "Modules"};
    private static final String[][] ROWS = {{"Players", "Mobs"}, {"Tracers", "Health", "Distance"},
        {"Bigger", "Smaller", "Reset layout"}, {}, {"Trigger bot", "Flight"}};
    private static final int[] WIDTH = {90, 90, 90, 120, 90};
    private static final int[][] POS = {{8, 20}, {104, 20}, {200, 20}, {296, 20}, {8, 90}};
    private static final boolean[] CLOSED = new boolean[5];
    private static float scale = 1;
    private static final String[] NAMES = {"red", "orange", "gold", "yellow", "lime", "green", "emerald",
        "teal", "cyan", "sky blue", "blue", "navy", "purple", "violet", "magenta", "pink", "white", "gray"};
    private static final int[] COLORS = {0xFF0000, 0xFF8000, 0xFFC400, 0xFFFF00, 0x80FF00, 0x00FF00, 0x2ECC71,
        0x008080, 0x00FFFF, 0x66CCFF, 0x0000FF, 0x1A237E, 0x800080, 0x8F00FF, 0xFF00FF, 0xFF69B4, 0xFFFFFF, 0x888888};
    private String query = "";
    private EditBox search;
    private int drag = -1;
    private boolean sliding;
    private double grabX, grabY;

    public ClickGui() {
        super(Component.literal("Client"));
    }

    @Override
    protected void init() {
        search = new EditBox(font, 0, 0, 108, 14, Component.literal("Search color"));
        search.setHint(Component.literal("Search / #hex"));
        search.setValue(query);
        search.setResponder(t -> query = t);
        addRenderableWidget(search);
        play(SoundEvents.NOTE_BLOCK_CHIME, 0.8f);
    }

    private void play(Holder<SoundEvent> sound, float pitch) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, 0.25f));
    }

    private boolean on(int w, int i) {
        if (w == 0) return i == 0 ? MyClient.players : MyClient.mobs;
        if (w == 1) return i == 0 ? MyClient.tracers : i == 1 ? MyClient.health : MyClient.distance;
        if (w == 4) return i == 0 ? MyClient.trigger : MyClient.flight;
        return false;
    }

    private void press(int w, int i) {
        if (w == 0 && i == 0) MyClient.players = !MyClient.players;
        else if (w == 0) MyClient.mobs = !MyClient.mobs;
        else if (w == 1 && i == 0) MyClient.tracers = !MyClient.tracers;
        else if (w == 1 && i == 1) MyClient.health = !MyClient.health;
        else if (w == 1) MyClient.distance = !MyClient.distance;
        else if (w == 4 && i == 0) MyClient.trigger = !MyClient.trigger;
        else if (w == 4) MyClient.flight = !MyClient.flight;
        else if (i == 0) scale = Math.min(1.6f, scale + 0.1f);
        else if (i == 1) scale = Math.max(0.6f, scale - 0.1f);
        else {
            scale = 1;
            for (int n = 0; n < 5; n++) {
                POS[n][0] = n == 4 ? 8 : 8 + n * 96;
                POS[n][1] = n == 4 ? 90 : 20;
                CLOSED[n] = false;
            }
        }
        play(SoundEvents.NOTE_BLOCK_BIT, w == 2 || on(w, i) ? 1.6f : 0.7f);
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    // Up to 4 colors matching the search
    private List<int[]> matches() {
        List<int[]> out = new ArrayList<>();
        String q = query.trim().toLowerCase();
        if (q.matches("#[0-9a-f]{6}")) out.add(new int[]{Integer.parseInt(q.substring(1), 16)});
        if (!q.isEmpty()) {
            for (int i = 0; i < NAMES.length && out.size() < 4; i++) {
                if (NAMES[i].contains(q)) out.add(new int[]{COLORS[i], i});
            }
        }
        return out;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        double mx = g.mouseX() / scale, my = g.mouseY() / scale;
        int accent = 0xFF000000 | MyClient.color;
        g.pose().pushMatrix();
        g.pose().scale(scale, scale);
        for (int w = 0; w < 5; w++) {
            int x = POS[w][0], y = POS[w][1], wide = WIDTH[w];
            g.fill(x, y, x + wide, y + 14, accent);
            g.fill(x + 1, y + 1, x + wide - 1, y + 13, 0xFF0F1A14);
            g.centeredText(font, TITLES[w], x + wide / 2, y + 3, 0xFFFFFFFF);
            if (CLOSED[w]) continue;
            for (int i = 0; i < ROWS[w].length; i++) {
                int top = y + 14 + i * 14;
                boolean on = on(w, i);
                g.fill(x, top, x + wide, top + 14, in(mx, my, x, top, wide, 14) ? 0xF01D3326 : 0xE00B120E);
                if (on) g.fill(x, top, x + 2, top + 14, accent);
                g.text(font, ROWS[w][i], x + 6, top + 3, on ? accent : 0xFFB8C4BD);
            }
        }
        search.setVisible(!CLOSED[3]);
        if (!CLOSED[3]) {
            int x = POS[3][0], y = POS[3][1];
            g.fill(x, y + 14, x + 120, y + 68, 0xE00B120E);
            for (int i = 0; i < 108; i++) {
                g.fill(x + 6 + i, y + 18, x + 7 + i, y + 28, java.awt.Color.HSBtoRGB(i / 108f, 1, 1));
            }
            search.setX(x + 6);
            search.setY(y + 33);
            List<int[]> found = matches();
            for (int i = 0; i < found.size(); i++) {
                g.fill(x + 6 + i * 28, y + 52, x + 30 + i * 28, y + 64, 0xFF000000 | found.get(i)[0]);
            }
        }
        super.extractRenderState(g);
        g.pose().popMatrix();
    }

    private void pickHue(double mx) {
        float hue = (float) Math.max(0, Math.min(0.999, (mx - POS[3][0] - 6) / 108));
        MyClient.color = java.awt.Color.HSBtoRGB(hue, 1, 1) & 0xFFFFFF;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x() / scale, my = event.y() / scale;
        boolean left = event.button() == InputConstants.MOUSE_BUTTON_LEFT;
        for (int w = 4; w >= 0; w--) {
            int x = POS[w][0], y = POS[w][1];
            if (in(mx, my, x, y, WIDTH[w], 14)) {
                if (left) {
                    drag = w;
                    grabX = mx - x;
                    grabY = my - y;
                } else {
                    CLOSED[w] = !CLOSED[w];
                }
                return true;
            }
            if (!left || CLOSED[w]) continue;
            for (int i = 0; i < ROWS[w].length; i++) {
                if (in(mx, my, x, y + 14 + i * 14, WIDTH[w], 14)) {
                    press(w, i);
                    return true;
                }
            }
            if (w == 3 && in(mx, my, x + 6, y + 18, 108, 10)) {
                sliding = true;
                pickHue(mx);
                return true;
            }
            if (w == 3) {
                List<int[]> found = matches();
                for (int i = 0; i < found.size(); i++) {
                    if (in(mx, my, x + 6 + i * 28, y + 52, 24, 12)) {
                        MyClient.color = found.get(i)[0];
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(new MouseButtonEvent(mx, my, event.buttonInfo()), doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        double mx = event.x() / scale, my = event.y() / scale;
        if (drag >= 0) {
            POS[drag][0] = (int) (mx - grabX);
            POS[drag][1] = (int) (my - grabY);
            return true;
        }
        if (sliding) {
            pickHue(mx);
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        drag = -1;
        sliding = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
