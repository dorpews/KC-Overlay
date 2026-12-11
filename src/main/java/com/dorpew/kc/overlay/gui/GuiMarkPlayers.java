package com.dorpew.kc.overlay.gui;

import com.dorpew.kc.overlay.config.Config;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiTextField;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GuiMarkPlayers extends KcGuiScreen {

    private final List<Ui.UiButton> buttons = new ArrayList<Ui.UiButton>();
    private GuiTextField field;

    @Override
    protected void initDesign() {
        buttons.clear();
        FontRenderer fr = this.mc.fontRendererObj;

        buttons.add(new Ui.UiButton(10, 10,
                Ui.UiButton.preferredWidth(fr, "Retornar", true, Theme.TEXT_SMALL), 22,
                "Retornar", () -> open(new GuiOverlay())).withIcon(Theme.icon("back")));

        field = new GuiTextField(0, fr, 20, 120, Theme.PANEL_W - 40, 22);
        field.setEnableBackgroundDrawing(false);
        field.setTextColor(0xFFFFFF);
        field.setFocused(true);
        field.setText(String.join(",", Config.get().marked_players));
        field.setCursorPositionEnd();
    }

    private void updateMarkedPlayers() {
        Config config = Config.get();
        List<String> names = new ArrayList<String>();
        for (String part : field.getText().split(",")) {
            String name = part.trim();
            if (!name.isEmpty()) names.add(name);
        }
        config.marked_players = names;
        Config.save();
    }

    @Override
    protected void renderDesign(int mouseX, int mouseY, float partialTicks) {
        FontRenderer fr = this.mc.fontRendererObj;

        for (Ui.UiButton button : buttons) {
            button.draw(fr, mouseX, mouseY);
        }

        List<String> lines = Ui.wrap(fr,
                "Os jogadores que você escrever no campo abaixo terão o nome destacado com uma cor avermelhada.",
                Theme.PANEL_W - 40, Theme.TEXT);
        float y = 56.0F;
        for (String line : lines) {
            Ui.text(fr, line, 20, y, Theme.WHITE, Theme.TEXT);
            y += 18.0F;
        }

        Ui.text(fr, "Nomes separados por vírgula. Ex: JafKC,Player1,Player2", 20, y + 8, Theme.GRAY, Theme.TEXT_SMALL);

        field.updateCursorCounter();
        Ui.roundedRect(field.xPosition - 4, field.yPosition - 3, field.width + 8, 28, 8, Theme.BTN, 1.0F);
        field.drawTextBox();
    }

    @Override
    protected void handleClick(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton != 0) return;
        field.mouseClicked(mouseX, mouseY, mouseButton);
        for (Ui.UiButton button : buttons) {
            if (button.mousePressed(mouseX, mouseY)) return;
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (field.isFocused() && field.textboxKeyTyped(typedChar, keyCode)) {
            updateMarkedPlayers();
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }
}
