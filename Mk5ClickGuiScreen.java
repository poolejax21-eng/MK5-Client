package com.mk5;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class Mk5ClickGuiScreen extends Screen {
    private static final int COL_WIDTH = 92;
    private static final int COL_GAP = 8;
    private static final int BTN_HEIGHT = 16;
    private static final int BTN_GAP = 3;
    private static final int HEADER_Y = 38;

    private int scrollOffset = 0;
    private final List<Entry> entries = new ArrayList<>();

    private record Entry(String column, String label, java.util.function.BooleanSupplier getter, Runnable toggle) {}

    public Mk5ClickGuiScreen() {
        super(Text.literal("MK5 ClickGUI"));
        buildEntries();
    }

    private void buildEntries() {
        entries.clear();

        // عمود FPS
        entries.add(new Entry("FPS", "Particles", () -> !Mk5Client.disableParticles, () -> Mk5Client.disableParticles = !Mk5Client.disableParticles));
        entries.add(new Entry("FPS", "Culling", () -> Mk5Client.entityCulling, () -> Mk5Client.entityCulling = !Mk5Client.entityCulling));
        entries.add(new Entry("FPS", "Hide Fire", () -> Mk5Client.hideFire, () -> Mk5Client.hideFire = !Mk5Client.hideFire));
        entries.add(new Entry("FPS", "Fast Leaves", () -> Mk5Client.fastLeaves, () -> Mk5Client.fastLeaves = !Mk5Client.fastLeaves));

        // عمود HUD
        entries.add(new Entry("HUD", "Watermark", () -> Mk5Client.showWatermark, () -> Mk5Client.showWatermark = !Mk5Client.showWatermark));
        entries.add(new Entry("HUD", "FPS HUD", () -> Mk5Client.showFps, () -> Mk5Client.showFps = !Mk5Client.showFps));
        entries.add(new Entry("HUD", "Ping", () -> Mk5Client.showPing, () -> Mk5Client.showPing = !Mk5Client.showPing));
        entries.add(new Entry("HUD", "XYZ", () -> Mk5Client.showCoords, () -> Mk5Client.showCoords = !Mk5Client.showCoords));
        entries.add(new Entry("HUD", "Keystrokes", () -> Mk5Client.keystrokes, () -> Mk5Client.keystrokes = !Mk5Client.keystrokes));
        entries.add(new Entry("HUD", "CPS", () -> Mk5Client.cpsCounter, () -> Mk5Client.cpsCounter = !Mk5Client.cpsCounter));

        // عمود PVP
        entries.add(new Entry("PVP", "Combo", () -> Mk5Client.comboCounter, () -> Mk5Client.comboCounter = !Mk5Client.comboCounter));
        entries.add(new Entry("PVP", "Armor HUD", () -> Mk5Client.armorHud, () -> Mk5Client.armorHud = !Mk5Client.armorHud));
        entries.add(new Entry("PVP", "Totem", () -> Mk5Client.totemCounter, () -> Mk5Client.totemCounter = !Mk5Client.totemCounter));
        entries.add(new Entry("PVP", "Swing FX", () -> Mk5Client.swingEffects, () -> Mk5Client.swingEffects = !Mk5Client.swingEffects));

        // عمود PLAYERS
        entries.add(new Entry("PLAYERS", "Player ESP", () -> Mk5Client.playerEsp, () -> Mk5Client.playerEsp = !Mk5Client.playerEsp));
        entries.add(new Entry("PLAYERS", "Name Tags", () -> Mk5Client.nameTags, () -> Mk5Client.nameTags = !Mk5Client.nameTags));
        entries.add(new Entry("PLAYERS", "HP Bars", () -> Mk5Client.healthBars, () -> Mk5Client.healthBars = !Mk5Client.healthBars));
        entries.add(new Entry("PLAYERS", "Tracers", () -> Mk5Client.tracers, () -> Mk5Client.tracers = !Mk5Client.tracers));
    }

    @Override
    protected void init() {
        rebuildButtons();
    }

    private void rebuildButtons() {
        clearChildren();
        String[] cols = {"FPS", "HUD", "PVP", "PLAYERS"};
        int totalWidth = cols.length * COL_WIDTH + (cols.length - 1) * COL_GAP;
        int startX = (this.width - totalWidth) / 2;

        for (int c = 0; c < cols.length; c++) {
            String col = cols[c];
            int x = startX + c * (COL_WIDTH + COL_GAP);
            int row = 0;

            for (Entry entry : entries) {
                if (!entry.column().equals(col)) continue;
                int y = HEADER_Y + 18 + row * (BTN_HEIGHT + BTN_GAP) - scrollOffset;
                if (y >= HEADER_Y + 10 && y <= this.height - 36) {
                    boolean state = entry.getter().getAsBoolean();
                    addDrawableChild(ButtonWidget.builder(
                            Text.literal(entry.label() + ": " + (state ? "ON" : "OFF")),
                            btn -> {
                                entry.toggle().run();
                                rebuildButtons();
                            }
                    ).dimensions(x, y, COL_WIDTH, BTN_HEIGHT).build());
                }
                row++;
            }
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scrollOffset = Math.max(0, scrollOffset - (int) (verticalAmount * 14));
        rebuildButtons();
        return true;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x9909090F);

        String[] cols = {"FPS", "HUD", "PVP", "PLAYERS"};
        int totalWidth = cols.length * COL_WIDTH + (cols.length - 1) * COL_GAP;
        int startX = (this.width - totalWidth) / 2;

        context.drawCenteredTextWithShadow(this.textRenderer, "MK5 CLIENT | 1.21.11", this.width / 2, 14, 0xE066FF);

        for (int c = 0; c < cols.length; c++) {
            int x = startX + c * (COL_WIDTH + COL_GAP);
            context.fill(x - 2, HEADER_Y - 2, x + COL_WIDTH + 2, this.height - 30, 0x66161622);
            context.fill(x - 2, HEADER_Y - 2, x + COL_WIDTH + 2, HEADER_Y, 0xFFFF3366);
            context.drawCenteredTextWithShadow(this.textRenderer, cols[c], x + COL_WIDTH / 2, HEADER_Y + 4, 0xFFFFFF);
        }

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                "MK5 CLIENT — Developed by MK5 | Right Shift to Toggle",
                this.width / 2,
                this.height - 16,
                0xFF5577
        );

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
