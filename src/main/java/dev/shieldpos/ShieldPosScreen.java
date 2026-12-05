package dev.shieldpos;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/** Editor with sliders and two tabs: holding the shield / blocking with it. Changes show live. */
public class ShieldPosScreen extends Screen {
    private final Screen parent;
    private static int tab = 0; // 0 = holding, 1 = blocking

    public ShieldPosScreen() { this(null); }
    public ShieldPosScreen(Screen parent) { super(Component.literal("Shield position")); this.parent = parent; }

    /** Slider that maps 0..1 onto [min, max] and writes straight into the config (live preview). */
    private static class ValueSlider extends AbstractSliderButton {
        private final String label; private final float min, max; private final Consumer<Float> setter;
        ValueSlider(int x, int y, int w, int h, String label, float min, float max, float current, Consumer<Float> setter) {
            super(x, y, w, h, Component.empty(), (current - min) / (max - min));
            this.label = label; this.min = min; this.max = max; this.setter = setter;
            updateMessage();
        }
        private float real() { return min + (float) this.value * (max - min); }
        @Override protected void updateMessage() { setMessage(Component.literal(label + ": " + String.format("%.2f", real()))); }
        @Override protected void applyValue() { setter.accept(real()); }
    }

    @Override
    protected void init() {
        ShieldConfig.previewBlock = tab == 1;
        ShieldConfig.T t = tab == 0 ? ShieldConfig.INSTANCE.hold : ShieldConfig.INSTANCE.block;
        int cx = this.width / 2, w = 300, h = 20, gap = 24;
        int y = Math.max(6, this.height / 2 - 112);

        addRenderableWidget(Button.builder(Component.literal(tab == 0 ? "Editing: HOLDING (click to switch)" : "Editing: BLOCKING (click to switch)"),
            b -> { tab = 1 - tab; ShieldConfig.save(); rebuildWidgets(); }).bounds(cx - w / 2, y, w, h).build());
        y += gap + 4;
        y = slider(cx - w / 2, y, w, h, gap, "Move X (left/right)", -1.5f, 1.5f, t.x, v -> t.x = v);
        y = slider(cx - w / 2, y, w, h, gap, "Move Y (up/down)", -1.5f, 1.5f, t.y, v -> t.y = v);
        y = slider(cx - w / 2, y, w, h, gap, "Move Z (away/closer)", -1.5f, 1.5f, t.z, v -> t.z = v);
        y = slider(cx - w / 2, y, w, h, gap, "Rotate X", -180f, 180f, t.rotX, v -> t.rotX = v);
        y = slider(cx - w / 2, y, w, h, gap, "Rotate Y", -180f, 180f, t.rotY, v -> t.rotY = v);
        y = slider(cx - w / 2, y, w, h, gap, "Rotate Z", -180f, 180f, t.rotZ, v -> t.rotZ = v);
        y = slider(cx - w / 2, y, w, h, gap, "Scale", 0.1f, 3.0f, t.scale, v -> t.scale = v);
        addRenderableWidget(Button.builder(Component.literal("Reset this tab"), b -> { t.reset(); ShieldConfig.save(); rebuildWidgets(); })
            .bounds(cx - w / 2, y + 4, w / 2 - 3, h).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
            .bounds(cx + 3, y + 4, w / 2 - 3, h).build());
    }

    private int slider(int x, int y, int w, int h, int gap, String label, float min, float max, float cur, Consumer<Float> set) {
        addRenderableWidget(new ValueSlider(x, y, w, h, label, min, max, Math.max(min, Math.min(max, cur)), set));
        return y + gap;
    }

    @Override
    public void onClose() { ShieldConfig.previewBlock = false; ShieldConfig.save(); this.minecraft.setScreen(parent); }

    @Override
    public void removed() { ShieldConfig.previewBlock = false; ShieldConfig.save(); }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
    }
}
