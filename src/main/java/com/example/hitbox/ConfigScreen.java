package com.example.hitbox;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import java.util.function.IntConsumer;

public class ConfigScreen extends Screen {
    private final Screen parent;
    private final Config cfg = Config.INSTANCE;

    public ConfigScreen(Screen parent) {
        super(Text.literal("Ustawienia hitboxow"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        addDrawableChild(ButtonWidget.builder(label("Hitboxy", cfg.enabled), b -> {
            cfg.enabled = !cfg.enabled;
            b.setMessage(label("Hitboxy", cfg.enabled));
        }).dimensions(x, 40, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(label("Twoj hitbox (F5)", cfg.showOwn), b -> {
            cfg.showOwn = !cfg.showOwn;
            b.setMessage(label("Twoj hitbox (F5)", cfg.showOwn));
        }).dimensions(x, 64, 200, 20).build());

        colorField(x, 104, cfg.normalColor, c -> cfg.normalColor = c);
        colorField(x, 144, cfg.targetColor, c -> cfg.targetColor = c);

        addDrawableChild(ButtonWidget.builder(Text.literal("Gotowe"), b -> close())
                .dimensions(x, 180, 200, 20).build());
    }

    private static Text label(String name, boolean on) {
        return Text.literal(name + ": " + (on ? "WL" : "WYL"));
    }

    private void colorField(int x, int y, int color, IntConsumer setter) {
        TextFieldWidget field = new TextFieldWidget(textRenderer, x, y, 170, 20, Text.literal("Kolor"));
        field.setMaxLength(6);
        field.setText(String.format("%06X", color));
        field.setChangedListener(s -> {
            if (s.matches("[0-9a-fA-F]{6}")) setter.accept(Integer.parseInt(s, 16));
        });
        addDrawableChild(field);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int x = width / 2 - 100;
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 20, 0xFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "Zwykly kolor (HEX)", x, 92, 0xFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "Kolor po najechaniu (HEX)", x, 132, 0xFFFFFF);
        ctx.fill(x + 178, 104, x + 198, 124, 0xFF000000 | cfg.normalColor);
        ctx.fill(x + 178, 144, x + 198, 164, 0xFF000000 | cfg.targetColor);
    }

    @Override
    public void close() {
        cfg.save();
        client.setScreen(parent);
    }
}
