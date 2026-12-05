package dev.shieldpos;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Editor with two tabs: holding the shield / blocking with it. Changes show live. */
public class ShieldPosScreen extends Screen {
    private final Screen parent;
    private static int tab = 0; // 0 = holding, 1 = blocking
    private record Row(String label, int y, Supplier<Float> get) {}
    private final List<Row> rows = new ArrayList<>();

    public ShieldPosScreen() { this(null); }
    public ShieldPosScreen(Screen parent) { super(Component.literal("Shield position")); this.parent = parent; }

    @Override
    protected void init() {
        rows.clear();
        ShieldConfig.previewBlock = tab == 1;
        ShieldConfig.T t = tab == 0 ? ShieldConfig.INSTANCE.hold : ShieldConfig.INSTANCE.block;
        int cx = this.width / 2, y = this.height / 2 - 100;

        addRenderableWidget(Button.builder(Component.literal(tab == 0 ? "Editing: HOLDING (click to switch)" : "Editing: BLOCKING (click to switch)"),
            b -> { tab = 1 - tab; ShieldConfig.save(); rebuildWidgets(); }).bounds(cx - 150, y, 300, 20).build());
        y += 30;
        y = row("Move X (left/right)", y, cx, 0.05f, () -> t.x, v -> t.x = v);
        y = row("Move Y (up/down)", y, cx, 0.05f, () -> t.y, v -> t.y = v);
        y = row("Move Z (away/closer)", y, cx, 0.05f, () -> t.z, v -> t.z = v);
        y = row("Rotate X (deg)", y, cx, 5f, () -> t.rotX, v -> t.rotX = v);
        y = row("Rotate Y (deg)", y, cx, 5f, () -> t.rotY, v -> t.rotY = v);
        y = row("Rotate Z (deg)", y, cx, 5f, () -> t.rotZ, v -> t.rotZ = v);
        y = row("Scale", y, cx, 0.05f, () -> t.scale, v -> t.scale = v);
        addRenderableWidget(Button.builder(Component.literal("Reset this tab"), b -> { t.reset(); ShieldConfig.save(); rebuildWidgets(); })
            .bounds(cx - 105, y + 6, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
            .bounds(cx + 5, y + 6, 100, 20).build());
    }

    private int row(String label, int y, int cx, float step, Supplier<Float> get, Consumer<Float> set) {
        addRenderableWidget(Button.builder(Component.literal("-"), b -> { set.accept(get.get() - step); ShieldConfig.save(); })
            .bounds(cx + 60, y, 20, 18).build());
        addRenderableWidget(Button.builder(Component.literal("+"), b -> { set.accept(get.get() + step); ShieldConfig.save(); })
            .bounds(cx + 84, y, 20, 18).build());
        rows.add(new Row(label, y, get));
        return y + 22;
    }

    @Override
    public void onClose() { ShieldConfig.previewBlock = false; ShieldConfig.save(); this.minecraft.setScreen(parent); }

    @Override
    public void removed() { ShieldConfig.previewBlock = false; }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 120, 0xFFFFFFFF);
        for (Row r : rows)
            g.drawString(this.font, r.label() + ": " + String.format("%.2f", r.get().get()), this.width / 2 - 150, r.y() + 5, 0xFFE0E0E0);
    }
}
