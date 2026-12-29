package killfx;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class MenuScreen extends Screen {
    private static final String[] NAMES = {"Sakura", "Tusukan", "Spectre"};
    private static final String[] COLORS = {"Asli", "Merah", "Cyan", "Hijau", "Emas"};

    public MenuScreen() { super(Component.literal("Kill FX")); }

    @Override
    protected void init() {
        int x = width / 2 - 110, y = height / 2 - 80;
        for (int i = 0; i < 3; i++) {
            int n = i;
            card(x + i * 75, y + 25, 70, 40, () -> NAMES[n], () -> KillFx.effect == n, () -> KillFx.effect = n);
        }
        card(x, y + 72, 220, 20, () -> "Warna: " + COLORS[KillFx.color], () -> false,
                () -> KillFx.color = (KillFx.color + 1) % 5);
        card(x, y + 96, 220, 20, () -> "Durasi: " + KillFx.seconds + " detik", () -> false,
                () -> KillFx.seconds = KillFx.seconds >= 6 ? 2 : KillFx.seconds + 1);
        card(x, y + 120, 220, 20, () -> "Hanya kill saya: " + (KillFx.onlyMine ? "ON" : "OFF"),
                () -> KillFx.onlyMine, () -> KillFx.onlyMine = !KillFx.onlyMine);
        card(x, y + 146, 220, 20, () -> "PREVIEW", () -> false, () -> {
            onClose();
            KillFx.preview(minecraft);
        });
    }

    private void card(int x, int y, int w, int h, Supplier<String> text, BooleanSupplier on, Runnable click) {
        addRenderableWidget(new AbstractWidget(x, y, w, h, Component.literal(text.get())) {
            @Override
            protected void renderWidget(GuiGraphics g, int mx, int my, float delta) {
                int border = on.getAsBoolean() ? 0xFFB388FF : 0xFF3A3A55;
                g.fill(getX(), getY(), getX() + width, getY() + height, border);
                g.fill(getX() + 1, getY() + 1, getX() + width - 1, getY() + height - 1,
                        isHovered() ? 0xFF2C2C48 : 0xFF1A1A2C);
                g.drawCenteredString(font, text.get(), getX() + width / 2, getY() + (height - 8) / 2, 0xFFFFFFFF);
            }

            @Override
            public void onClick(MouseButtonEvent event, boolean doubleClick) { click.run(); }

            @Override
            protected void updateWidgetNarration(NarrationElementOutput out) { defaultButtonNarrationText(out); }
        });
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        int x = width / 2 - 120, y = height / 2 - 90;
        g.fill(x, y, x + 240, y + 186, 0xE60E0E18);
        g.fill(x, y, x + 240, y + 2, 0xFFB388FF);
        g.drawCenteredString(font, "KILL EFFECTS", width / 2, y + 14, 0xFFFFFFFF);
        super.render(g, mx, my, delta);
    }

    @Override
    public void removed() { KillFx.save(); }

    @Override
    public boolean isPauseScreen() { return false; }
}
