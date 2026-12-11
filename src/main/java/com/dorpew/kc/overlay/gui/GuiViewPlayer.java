package com.dorpew.kc.overlay.gui;

import com.dorpew.kc.overlay.api.MushApi;
import com.dorpew.kc.overlay.config.Config;
import com.dorpew.kc.overlay.data.Player;
import com.dorpew.kc.overlay.data.StatsType;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class GuiViewPlayer extends KcGuiScreen {

    private final List<Ui.UiButton> buttons = new ArrayList<Ui.UiButton>();
    private GuiTextField nameField;
    private Ui.UiSelect statsSelect;
    private Player player;
    private boolean searched;
    private boolean error;

    @Override
    protected void initDesign() {
        buttons.clear();
        FontRenderer fr = this.mc.fontRendererObj;

        buttons.add(new Ui.UiButton(10, 10,
                Ui.UiButton.preferredWidth(fr, "Retornar", true, Theme.TEXT_SMALL), 22,
                "Retornar", () -> open(new GuiOverlay())).withIcon(Theme.icon("back")));

        float x = 10 + Ui.UiButton.preferredWidth(fr, "Retornar", true, Theme.TEXT_SMALL) + 10;
        nameField = new GuiTextField(0, fr, (int) x, 10, 170, 22);
        nameField.setEnableBackgroundDrawing(false);
        nameField.setTextColor(0xFFFFFF);
        nameField.setDisabledTextColour(0xAAAAAA);
        nameField.setFocused(true);
        x += 180;

        float verWidth = Ui.UiButton.preferredWidth(fr, "Ver", true, Theme.TEXT_SMALL);
        buttons.add(new Ui.UiButton(x, 10, verWidth, 22, "Ver", this::search).withIcon(Theme.icon("search")));
        x += verWidth + 10;

        statsSelect = new Ui.UiSelect(x, 10, 185, StatsType.displays(), StatsType.BedwarsAll.display);
    }

    private void search() {
        String username = nameField.getText().trim();
        if (username.isEmpty()) return;
        StatsType type = StatsType.byDisplay(statsSelect.value);
        MushApi.fetchPlayer(username, type, result -> {
            player = result;
            searched = true;
            error = result == null;
        });
    }

    @Override
    protected void renderDesign(int mouseX, int mouseY, float partialTicks) {
        FontRenderer fr = this.mc.fontRendererObj;

        for (Ui.UiButton button : buttons) {
            button.draw(fr, mouseX, mouseY);
        }

        nameField.updateCursorCounter();
        Ui.roundedRect(nameField.xPosition - 4, nameField.yPosition - 1, nameField.width + 8, 24, 8, Theme.BTN, 1.0F);
        nameField.drawTextBox();

        if (!searched) {
            statsSelect.draw(fr, mouseX, mouseY);
            return;
        }

        if (error || player == null) {
            Ui.textCentered(fr, "Não foi possível ver os stats do jogador na API do Mush.",
                    Theme.PANEL_W / 2.0F, 150.0F, Theme.WHITE, Theme.TEXT);
            statsSelect.draw(fr, mouseX, mouseY);
            return;
        }

        if (player.isNicked) {
            Ui.textCentered(fr, "O(a) jogador(a) " + player.username + " nunca jogou no Mush ou é alguém usando /nick.",
                    Theme.PANEL_W / 2.0F, 150.0F, Theme.WHITE, Theme.TEXT);
            statsSelect.draw(fr, mouseX, mouseY);
            return;
        }

        renderPlayer(fr);
        statsSelect.draw(fr, mouseX, mouseY);
    }

    private void renderPlayer(FontRenderer fr) {
        boolean marked = Config.get().isMarked(player.username);

        float x = 360.0F;
        float y = 44.0F;

        int levelColor = marked ? Theme.RED : player.stats.levelColor.toInt();
        String badge = "[" + player.stats.level + "]";
        Ui.text(fr, badge, x, y, levelColor, Theme.TEXT);
        x += Ui.width(fr, badge, Theme.TEXT) + 4.0F;

        int nameColor = marked ? Theme.RED : player.usernameColor.toInt();
        Ui.text(fr, player.username, x, y, nameColor, Theme.TEXT);
        x += Ui.width(fr, player.username, Theme.TEXT) + 4.0F;

        if (player.clan != null && !player.clan.isEmpty()) {
            String clan = "[" + player.clan + "]";
            int clanColor = marked ? Theme.RED : player.clanColor.toInt();
            Ui.text(fr, clan, x, y, clanColor, Theme.TEXT);
        }

        com.dorpew.kc.overlay.skin.SkinCache.Skin body = com.dorpew.kc.overlay.skin.SkinCache.body(player.skinHash);
        float skinY = 44.0F;
        float skinH = Theme.PANEL_H - 54.0F;
        if (body != null) {
            float skinW = skinH * ((float) body.width / (float) body.height);
            Ui.image(body, 40.0F, skinY, skinW, skinH);
        } else {
            Ui.roundedRect(40.0F, skinY, 100, skinH, 6, Theme.BTN, 0.35F);
        }

        float infoX = 360.0F;
        float infoY = 76.0F;
        float line = 20.0F;

        Ui.text(fr, player.isConnected ? "Online" : "Offline", infoX, infoY,
                player.isConnected ? 0x00AA00 : Theme.RED, Theme.TEXT);
        infoY += line;

        if (player.isBanned) {
            Ui.text(fr, "Banido", infoX, infoY, Theme.RED, Theme.TEXT);
            infoY += line;
        }
        if (player.isMuted) {
            Ui.text(fr, "Silenciado", infoX, infoY, Theme.RED, Theme.TEXT);
            infoY += line;
        }

        Ui.text(fr, "Primeiro login: " + formatDate(player.accountCreation), infoX, infoY, Theme.WHITE, Theme.TEXT);
        infoY += line;
        Ui.text(fr, "Último login: " + formatDate(player.lastLogin), infoX, infoY, Theme.WHITE, Theme.TEXT);
        infoY += line;
        Ui.text(fr, "Horas jogadas: " + player.stats.hoursPlayed, infoX, infoY, Theme.WHITE, Theme.TEXT);
        infoY += line;
        Ui.text(fr, "bans: " + player.bans, infoX, infoY, Theme.WHITE, Theme.TEXT);
        infoY += line + 8;

        Ui.text(fr, "Stats", infoX, infoY, Theme.WHITE, Theme.TEXT_HEADER);
        infoY += 26;

        float col2 = infoX + 175.0F;
        float colY = infoY;

        Ui.text(fr, "Winstreak: " + player.stats.winstreak, infoX, colY, Theme.WHITE, Theme.TEXT);
        colY += line;
        Ui.text(fr, "WLR: " + format(player.stats.winrate), infoX, colY, Theme.WHITE, Theme.TEXT);
        colY += line;
        if (player.stats.isBedwars()) {
            Ui.text(fr, "FKDR: " + format(player.stats.fkdr), infoX, colY, Theme.WHITE, Theme.TEXT);
            colY += line;
        }
        Ui.text(fr, "KDR: " + format(player.stats.kdr), infoX, colY, Theme.WHITE, Theme.TEXT);
        colY += line;
        Ui.text(fr, "Vitórias: " + player.stats.wins, infoX, colY, Theme.WHITE, Theme.TEXT);
        colY += line;
        Ui.text(fr, "Derrotas: " + player.stats.losses, infoX, colY, Theme.WHITE, Theme.TEXT);

        colY = infoY;
        if (player.stats.isBridge()) {
            Ui.text(fr, "Pontos: " + player.stats.points, col2, colY, Theme.WHITE, Theme.TEXT);
            colY += line;
        }
        if (player.stats.isBedwars()) {
            Ui.text(fr, "Final kills: " + player.stats.finalKills, col2, colY, Theme.WHITE, Theme.TEXT);
            colY += line;
            Ui.text(fr, "Final deaths: " + player.stats.finalDeaths, col2, colY, Theme.WHITE, Theme.TEXT);
            colY += line;
        }
        Ui.text(fr, "Kills: " + player.stats.kills, col2, colY, Theme.WHITE, Theme.TEXT);
        colY += line;
        Ui.text(fr, "Mortes: " + player.stats.deaths, col2, colY, Theme.WHITE, Theme.TEXT);
        colY += line;
        if (player.stats.isBedwars()) {
            Ui.text(fr, "Assistências: " + player.stats.assists, col2, colY, Theme.WHITE, Theme.TEXT);
        }
    }

    private static String format(double value) {
        return String.format(Locale.US, "%.2f", value);
    }

    private static String formatDate(long millis) {
        if (millis == 0L) return "Estatística oculta";
        try {
            return new SimpleDateFormat("dd 'de' MMM 'de' yyyy, HH:mm", new Locale("pt", "BR"))
                    .format(new Date(millis));
        } catch (Exception e) {
            return "Estatística oculta";
        }
    }

    @Override
    protected void handleClick(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton != 0) return;

        if (statsSelect.open && statsSelect.mousePressed(mouseX, mouseY)) {
            return;
        }
        if (statsSelect.mousePressed(mouseX, mouseY)) {
            return;
        }
        nameField.mouseClicked(mouseX, mouseY, mouseButton);
        for (Ui.UiButton button : buttons) {
            if (button.mousePressed(mouseX, mouseY)) return;
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (nameField.isFocused() && nameField.textboxKeyTyped(typedChar, keyCode)) {
            return;
        }
        if (keyCode == Keyboard.KEY_RETURN) {
            search();
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }
}
