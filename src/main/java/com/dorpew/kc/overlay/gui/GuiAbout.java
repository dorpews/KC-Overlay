package com.dorpew.kc.overlay.gui;

import com.dorpew.kc.overlay.KcOverlayMod;
import net.minecraft.client.gui.FontRenderer;

import java.util.ArrayList;
import java.util.List;

public class GuiAbout extends KcGuiScreen {

    private static final String DISCORD = "https://discord.gg/SKwZSpPCN5";
    private static final String GITHUB = "https://github.com/dorpew";
    private static final String KC_OVERLAY = "https://github.com/jafkc2/KC-Overlay";

    private final List<Ui.UiButton> buttons = new ArrayList<Ui.UiButton>();

    @Override
    protected void initDesign() {
        buttons.clear();
        FontRenderer fr = this.mc.fontRendererObj;

        buttons.add(new Ui.UiButton(10, 10,
                Ui.UiButton.preferredWidth(fr, "Retornar", true, Theme.TEXT_SMALL), 22,
                "Retornar", () -> open(new GuiOverlay())).withIcon(Theme.icon("back")));
    }

    @Override
    protected void renderDesign(int mouseX, int mouseY, float partialTicks) {
        FontRenderer fr = this.mc.fontRendererObj;

        for (Ui.UiButton button : buttons) {
            button.draw(fr, mouseX, mouseY);
        }

        float x = 24.0F;
        float maxWidth = Theme.PANEL_W - 48.0F;
        float y = 56.0F;

        Ui.text(fr, "Muito obrigado por usar o KC Overlay!", x, y, Theme.WHITE, 1.45F);
        y += 28.0F;

        y = paragraph(fr,
                "Considere entrar no servidor do Discord para saber das novidades, fazer sugestões, reportar bugs e interagir com a comunidade.",
                x, y, maxWidth);
        y += 6.0F;

        float discordWidth = Ui.UiButton.preferredWidth(fr, "Discord", true, Theme.TEXT_SMALL);
        buttons.add(new Ui.UiButton(x, y, discordWidth, 22, "Discord", () -> Ui.openUrl(DISCORD))
                .withIcon(Theme.icon("discord")));
        y += 36.0F;

        y = paragraph(fr, "Acompanhe o desenvolvimento no Github!", x, y, maxWidth);
        y += 6.0F;

        float githubWidth = Ui.UiButton.preferredWidth(fr, "Github", true, Theme.TEXT_SMALL);
        buttons.add(new Ui.UiButton(x, y, githubWidth, 22, "Github", () -> Ui.openUrl(GITHUB))
                .withIcon(Theme.icon("github")));
        y += 40.0F;

        Ui.text(fr, "Agradecimentos especiais", x, y, Theme.WHITE, Theme.TEXT_HEADER);
        y += 22.0F;
        y = paragraph(fr, "Muito obrigado por apoiarem o projeto!", x, y, maxWidth);
        Ui.text(fr, "* Blade88", x, y, 0xF85D7C, Theme.TEXT);
        y += 22.0F;
        Ui.text(fr, "* KC Overlay (JafKC)", x, y, Theme.LINK, Theme.TEXT);
        y += 22.0F;

        float kcWidth = Ui.UiButton.preferredWidth(fr, "KC Overlay", true, Theme.TEXT_SMALL);
        buttons.add(new Ui.UiButton(x, y, kcWidth, 22, "KC Overlay", () -> Ui.openUrl(KC_OVERLAY))
                .withIcon(Theme.icon("github")));

        Ui.text(fr, "KC Overlay v" + KcOverlayMod.VERSION + " - Desenvolvido por Dorpew (base: JafKC)",
                x, Theme.PANEL_H - 30.0F, Theme.GRAY, Theme.TEXT_SMALL);
    }

    private float paragraph(FontRenderer fr, String text, float x, float y, float maxWidth) {
        for (String line : Ui.wrap(fr, text, maxWidth, Theme.TEXT)) {
            Ui.text(fr, line, x, y, Theme.WHITE, Theme.TEXT);
            y += 18.0F;
        }
        return y;
    }

    @Override
    protected void handleClick(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton != 0) return;
        for (Ui.UiButton button : buttons) {
            if (button.mousePressed(mouseX, mouseY)) return;
        }
    }
}
