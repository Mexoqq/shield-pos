package dev.shieldpos;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.Supplier;

/** Simple +/- editor. Hold shift for bigger steps. Changes apply live while you hold a shield. */
public class ShieldPosScreen extends Screen {
    private final Screen parent;
    public ShieldPosScreen() { this(null); }
    public ShieldPosScreen(Screen parent) { super(Component.literal("Shield position")); this.parent = parent; }

    @Override
    public void onClose() { ShieldConfig.save(); this.minecraft.setScreen(parent); }

    @Override
    protected void init() {
        ShieldConfig c = ShieldConfig.INSTANCE;
        int cx = this.width / 2, y = this.height / 2 - 90;
        y = row("Move X (left/right)", y, cx, 0.05f, () -> c.x, v -> c.x = v);
        y = row("Move Y (up/down)", y, cx, 0.05f, () -> c.y, v -> c.y = v);
        y = row("Move Z (away/closer)", y, cx, 0.05f, () -> c.z, v -> c.z = v);
        y = row("Rotate X (deg)", y, cx, 10f, () -> c.rotX, v -> c.rotX = v);
        y = row("Rotate Y (deg)", y, cx, 10f, () -> c.rotY, v -> c.rotY = v);
        y = row("Rotate Z (deg)", y, cx, 10f, () -> c.rotZ, v -> c.rotZ = v);
        y = row("Scale", y, cx, 0.1f, () -> c.scale, v -> c.scale = v);
        addRenderableWidget(Button.builder(Component.literal("Reset"), b -> { c.reset(); ShieldConfig.save(); rebuildWidgets(); })
            .bounds(cx - 105, y + 6, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> { ShieldConfig.save(); onClose(); })
            .bounds(cx + 5, y + 6, 100, 20).build());
    }

    private int row(String label, int y, int cx, float step, Supplier<Float> get, Consumer<Float> set) {
        addRenderableWidget(Button.builder(Component.literal("-"), b -> { set.accept(get.get() - step); ShieldConfig.save(); })
            .bounds(cx + 60, y, 20, 18).build());
        addRenderableWidget(Button.builder(Component.literal("+"), b -> { set.accept(get.get() + step); ShieldConfig.save(); })
            .bounds(cx + 84, y, 20, 18).build());
        labels.add(new Object[]{label, y, get});
        return y + 22;
    }

    private final java.util.List<Object[]> labels = new java.util.ArrayList<>();

    @Override
    protected void rebuildWidgets() { labels.clear(); super.rebuildWidgets(); }

    @Override
    @SuppressWarnings("unchecked")
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 110, 0xFFFFFFFF);
        g.drawString(this.font, "hook calls: " + ShieldConfig.dbgItemCalls + "  shield seen: " + ShieldConfig.dbgShieldCalls
            + "  applied: " + ShieldConfig.dbgApplied + "  ctx: " + ShieldConfig.dbgLastShieldCtx, 6, this.height - 14, 0xFFA0A0A0);
        g.drawString(this.font, "held now: " + ShieldConfig.dbgLastItems, 6, this.height - 26, 0xFFA0A0A0);
        for (Object[] l : labels) {
            float v = ((Supplier<Float>) l[2]).get();
            g.drawString(this.font, l[0] + ": " + String.format("%.2f", v), this.width / 2 - 105, (int) l[1] + 5, 0xFFE0E0E0);
        }
    }
}
