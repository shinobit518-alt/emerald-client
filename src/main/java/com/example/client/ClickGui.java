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
    private static final int W = 180, H = 204;
    private static final String[] LABELS = {"ESP", "Mobs", "Tracers", "Health bar", "Distance"};
    private static final String[] NAMES = {"red", "orange", "gold", "yellow", "lime", "green", "emerald",
        "teal", "cyan", "sky blue", "blue", "navy", "purple", "violet", "magenta", "pink", "white", "gray"};
    private static final int[] COLORS = {0xFF0000, 0xFF8000, 0xFFC400, 0xFFFF00, 0x80FF00, 0x00FF00, 0x2ECC71,
        0x008080, 0x00FFFF, 0x66CCFF, 0x0000FF, 0x1A237E, 0x800080, 0x8F00FF, 0xFF00FF, 0xFF69B4, 0xFFFFFF, 0x888888};
    private String query = "";
    private int x, y;

    public ClickGui() {
        super(Component.literal("Client"));
    }

    @Override
    protected void init() {
        x = (width - W) / 2;
        y = (height - H) / 2;
        EditBox search = new EditBox(font, x + 8, y + 156, W - 16, 16, Component.literal("Search color"));
        search.setHint(Component.literal("Search color or #hex"));
        search.setValue(query);
        search.setResponder(s -> query = s);
        addRenderableWidget(search);
        play(SoundEvents.NOTE_BLOCK_CHIME, 0.8f);
    }

    private void play(Holder<SoundEvent> sound, float pitch) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, 0.25f));
    }

    private boolean on(int i) {
        return switch (i) {
            case 0 -> MyClient.esp;
            case 1 -> MyClient.mobs;
            case 2 -> MyClient.tracers;
            case 3 -> MyClient.health;
            default -> MyClient.distance;
        };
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
        int mx = g.mouseX(), my = g.mouseY();
        g.fill(x - 1, y - 1, x + W + 1, y + H + 1, 0xFF000000 | MyClient.color);
        g.fill(x, y, x + W, y + H, 0xF00B120E);
        g.centeredText(font, "E M E R A L D", width / 2, y + 6, 0xFFE8F5EC);

        for (int i = 0; i < LABELS.length; i++) {
            int top = y + 20 + i * 22;
            boolean hover = mx >= x + 8 && mx < x + W - 8 && my >= top && my < top + 20;
            g.fill(x + 8, top, x + W - 8, top + 20, hover ? 0xFF1D3326 : 0xFF121C16);
            g.text(font, LABELS[i], x + 14, top + 6, 0xFFE8F5EC);
            g.text(font, on(i) ? "ON" : "OFF", x + W - 32, top + 6, on(i) ? 0xFF000000 | MyClient.color : 0xFF8A9A92);
        }
        for (int i = 0; i < W - 16; i++) {
            g.fill(x + 8 + i, y + 136, x + 9 + i, y + 148, java.awt.Color.HSBtoRGB(i / (float) (W - 16), 1, 1));
        }
        List<int[]> found = matches();
        for (int i = 0; i < found.size(); i++) {
            int left = x + 8 + i * 42;
            g.fill(left, y + 178, left + 38, y + 196, 0xFF000000 | found.get(i)[0]);
        }
        super.extractRenderState(g); // draws the search box on top
    }

    private boolean pickHue(double mx, double my) {
        if (mx < x + 8 || mx >= x + W - 8 || my < y + 136 || my >= y + 148) return false;
        float hue = (float) ((mx - x - 8) / (W - 16));
        MyClient.color = java.awt.Color.HSBtoRGB(hue, 1, 1) & 0xFFFFFF;
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            for (int i = 0; i < LABELS.length; i++) {
                int top = y + 20 + i * 22;
                if (mx >= x + 8 && mx < x + W - 8 && my >= top && my < top + 20) {
                    switch (i) {
                        case 0 -> MyClient.esp = !MyClient.esp;
                        case 1 -> MyClient.mobs = !MyClient.mobs;
                        case 2 -> MyClient.tracers = !MyClient.tracers;
                        case 3 -> MyClient.health = !MyClient.health;
                        default -> MyClient.distance = !MyClient.distance;
                    }
                    play(SoundEvents.NOTE_BLOCK_BIT, on(i) ? 1.6f : 0.7f);
                    return true;
                }
            }
            if (pickHue(mx, my)) {
                play(SoundEvents.NOTE_BLOCK_HAT, 1.8f);
                return true;
            }
            List<int[]> found = matches();
            for (int i = 0; i < found.size(); i++) {
                int left = x + 8 + i * 42;
                if (mx >= left && mx < left + 38 && my >= y + 178 && my < y + 196) {
                    MyClient.color = found.get(i)[0];
                    play(SoundEvents.NOTE_BLOCK_BIT, 1.4f);
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        return pickHue(event.x(), event.y()) || super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
