package dev.universalphone;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public final class PhoneScreen extends Screen {
    protected PhoneScreen() { super(Text.literal("Universal Phone")); }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        int left = width / 2 - 110, top = height / 2 - 145;
        context.fill(left, top, left + 220, top + 290, 0xFF171923);
        context.fill(left + 8, top + 8, left + 212, top + 274, 0xFF252A38);
        context.drawCenteredTextWithShadow(textRenderer, "UNIVERSAL PHONE", width / 2, top + 24, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, "Client-only messaging prototype", width / 2, top + 55, 0xFFB8C2D8);
        context.drawCenteredTextWithShadow(textRenderer, "Use chat commands:", width / 2, top + 105, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, "/phone connect <user> <password>", width / 2, top + 130, 0xFF8FE3B0);
        context.drawCenteredTextWithShadow(textRenderer, "/phone send <user> <message>", width / 2, top + 153, 0xFF8FE3B0);
        context.drawCenteredTextWithShadow(textRenderer, "/phone inbox", width / 2, top + 176, 0xFF8FE3B0);
        context.drawCenteredTextWithShadow(textRenderer, "ESC to close", width / 2, top + 245, 0xFFB8C2D8);
        super.render(context, mouseX, mouseY, delta);
    }
}
