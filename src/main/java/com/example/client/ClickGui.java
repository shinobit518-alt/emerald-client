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
    private static final String[] TITLES = {"Combat", "Movement", "Render", "Menu", "Color"};
    private static final String[][] ROWS = {{"Trigger bot"}, {"Flight"},
        {"Players", "Mobs", "Tracers", "Health", "Distance"}, {"Bigger", "Smaller", "Reset layout"}, {}};
    private static final int[] WIDTH = {72, 72, 72, 72, 120};
    private static final int[][] POS = {{4, 8}, {78, 8}, {152, 8}, {226, 8}, {300, 8}};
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
        return switch (ROWS[w][i]) {
            case "Trigger bot" -> MyClient.trigger;
            case "Flight" -> MyClient.flight;
            case "Players" -> MyClient.players;
            case "Mobs" -> MyClient.mobs;
            case "Tracers" -> MyClient.tracers;
            case "Health" -> MyClient.health;
            case "Distance" -> MyClient.distance;
            default -> false;
        };
    }

    private void press(int w, int i) {
        switch (ROWS[w][i]) {
            case "Trigger bot" -> MyClient.trigger = !MyClient.trigger;
            case "Flight" -> MyClient.flight = !MyClient.flight;
            case "Players" -> MyClient.players = !MyClient.players;
            case "Mobs" -> MyClient.mobs = !MyClient.mobs;
            case "Tracers" -> MyClient.tracers = !MyClient.tracers;
            case "Health" -> MyClient.health = !MyClient.health;
            case "Distance" -> MyClient.distance = !MyClient.distance;
            case "Bigger" -> scale = Math.min(1.6f, scale + 0.1f);
            case "Smaller" -> scale = Math.max(0.6f, scale - 0.1f);
            default -> {
                scale = 1;
                for (int n = 0; n < 5; n++) {
                    POS[n][0] = 4 + n * 74;
                    POS[n][1] = 8;
                    CLOSED[n] = false;
                }
            }
        }
        play(SoundEvents.NOTE_BLOCK_BIT, w == 3 || on(w, i) ? 1.6f : 0.7f);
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
            g.centeredText(font, TITLES[w], x + wide / 2 - 4, y + 3, 0xFFFFFFFF);
            g.text(font, CLOSED[w] ? "+" : "-", x + wide - 9, y + 3, 0xFFFFFFFF);
            if (CLOSED[w]) continue;
            for (int i = 0; i < ROWS[w].length; i++) {
                int top = y + 14 + i * 12;
                boolean on = on(w, i);
                g.fill(x, top, x + wide, top + 12, in(mx, my, x, top, wide, 12) ? 0xD0303036 : 0xB0101014);
                if (on) {
                    g.fill(x, top, x + wide, top + 12, 0x60000000 | MyClient.color);
                    g.fill(x, top, x + 2, top + 12, accent);
                }
                g.centeredText(font, ROWS[w][i], x + wide / 2, top + 2, on ? 0xFFFFFFFF : 0xFFC8C8CC);
            }
        }
        search.setVisible(!CLOSED[4]);
        if (!CLOSED[4]) {
            int x = POS[4][0], y = POS[4][1];
            g.fill(x, y + 14, x + 120, y + 68, 0xB0101014);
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
        float hue = (float) Math.max(0, Math.min(0.999, (mx - POS[4][0] - 6) / 108));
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
                if (in(mx, my, x, y + 14 + i * 12, WIDTH[w], 12)) {
                    press(w, i);
                    return true;
                }
            }
            if (w == 4 && in(mx, my, x + 6, y + 18, 108, 10)) {
                sliding = true;
                pickHue(mx);
                return true;
            }
            if (w == 4) {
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
