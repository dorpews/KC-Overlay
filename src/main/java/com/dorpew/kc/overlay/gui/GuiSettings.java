package com.dorpew.kc.overlay.gui;

import com.dorpew.kc.overlay.config.Config;
import com.dorpew.kc.overlay.data.StatsType;
import com.dorpew.kc.overlay.state.OverlayState;
import com.dorpew.kc.overlay.handler.ChatHandler;
import net.minecraft.client.gui.FontRenderer;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class GuiSettings extends KcGuiScreen {

    private static final class Label {
        final float x;
        final float y;
        final String text;
        final int color;
        final float scale;

        Label(float x, float y, String text, int color, float scale) {
            this.x = x;
            this.y = y;
            this.text = text;
            this.color = color;
            this.scale = scale;
        }

        void draw(FontRenderer fr) {
            Ui.text(fr, text, x, y, color, scale);
        }
    }

    private final List<Label> labels = new ArrayList<Label>();
    private final List<Ui.UiButton> buttons = new ArrayList<Ui.UiButton>();
    private final List<Ui.UiSlider> sliders = new ArrayList<Ui.UiSlider>();
    private Ui.UiSelect statsSelect;
    private Config config;

    @Override
    protected void initDesign() {
        config = Config.get();
        labels.clear();
        buttons.clear();
        sliders.clear();

        FontRenderer fr = this.mc.fontRendererObj;

        buttons.add(new Ui.UiButton(10, 10,
                Ui.UiButton.preferredWidth(fr, "Retornar", true, Theme.TEXT_SMALL), 22,
                "Retornar", () -> open(new GuiOverlay())).withIcon(Theme.icon("back")));

        float y = 44.0F;

        y = header("Geral", y);

        label("Stats:", 20, y + 6, Theme.WHITE, Theme.TEXT);
        statsSelect = new Ui.UiSelect(controlX(fr, "Stats:", 200), y, 200,
                StatsType.displays(), config.statsType().display);
        statsSelect.onChange = value -> {
            config.setStatsType(StatsType.byDisplay(value));
            OverlayState.INSTANCE.clearPlayers();
            ChatHandler.refreshFromTabList();
            Config.save();
        };
        y += 22.0F;

        y = toggle(fr, "Carregar/remover jogadores automaticamente:", y,
                () -> config.automatic, value -> config.automatic = value);
        y = toggle(fr, "Esvaziar a lista ao entrar numa partida:", y,
                () -> config.remove_players, value -> config.remove_players = value);
        y = toggle(fr, "Ocultar bots e NPCs da lista:", y,
                () -> config.filter_bots, value -> {
                    config.filter_bots = value;
                    if (value) {
                        List<com.dorpew.kc.overlay.data.Player> toRemove = new ArrayList<com.dorpew.kc.overlay.data.Player>();
                        for (com.dorpew.kc.overlay.data.Player player : OverlayState.INSTANCE.players) {
                            if (OverlayState.isBotName(player.username)) toRemove.add(player);
                        }
                        OverlayState.INSTANCE.players.removeAll(toRemove);
                    }
                });

        buttons.add(new Ui.UiButton(20, y + 2, 130, 20, "Marcar jogadores", () -> open(new GuiMarkPlayers())));
        y += 28.0F;

        y = header("Janela", y);

        label("Tamanho:", 20, y + 6, Theme.WHITE, Theme.TEXT);
        Ui.UiSlider size = new Ui.UiSlider(controlX(fr, "Tamanho:", 150), y + 4, 150,
                0.50F, 2.00F, (float) config.window_scale);
        size.onChange = value -> {
            config.window_scale = value;
            Config.save();
        };
        sliders.add(size);
        y += 22.0F;

        label("Nível de transparência:", 20, y + 6, Theme.WHITE, Theme.TEXT);
        Ui.UiSlider transparency = new Ui.UiSlider(controlX(fr, "Nível de transparência:", 150), y + 4, 150,
                0, 100, config.transparency).integer(true);
        transparency.onChange = value -> {
            config.transparency = value.intValue();
            Config.save();
        };
        sliders.add(transparency);
        y += 28.0F;

        y = header("Stats", y);

        y = toggle(fr, "Mostrar winstreak:", y, () -> config.show_ws, value -> config.show_ws = value);
        y = toggle(fr, "Mostrar WLR:", y, () -> config.show_wlr, value -> config.show_wlr = value);
        y = toggle(fr, "Mostrar FKDR:", y, () -> config.show_fkdr, value -> config.show_fkdr = value);
        y = toggle(fr, "Mostrar KDR:", y, () -> config.show_kdr, value -> config.show_kdr = value);
        y = toggle(fr, "Mostrar vitórias:", y, () -> config.show_wins, value -> config.show_wins = value);
        y = toggle(fr, "Mostrar derrotas:", y, () -> config.show_losses, value -> config.show_losses = value);
        y = toggle(fr, "Mostrar bans:", y, () -> config.show_bans, value -> config.show_bans = value);
        label("Mover: botão direito ou barra no topo. Redimensionar: canto inferior direito.",
                20, y + 6, Theme.GRAY, Theme.TEXT_SMALL);
        label("Ctrl + roda do mouse também ajusta o tamanho da janela.",
                20, y + 20, Theme.GRAY, Theme.TEXT_SMALL);
    }

    private void label(String text, float x, float y, int color, float scale) {
        labels.add(new Label(x, y, text, color, scale));
    }

    private float header(String text, float y) {
        label(text, 20, y, Theme.WHITE, Theme.TEXT_HEADER);
        return y + 20.0F;
    }

    private float controlX(FontRenderer fr, String label, float controlWidth) {
        float x = 20 + Ui.width(fr, label, Theme.TEXT) + 10.0F;
        if (x + controlWidth > Theme.PANEL_W - 20) {
            x = Theme.PANEL_W - 20 - controlWidth;
        }
        return x;
    }

    private float toggle(FontRenderer fr, String label, float y,
                         final BooleanSupplier getter, final Consumer<Boolean> setter) {
        label(label, 20, y + 5, Theme.WHITE, Theme.TEXT);
        final Ui.UiButton button = new Ui.UiButton(controlX(fr, label, 48), y, 48, 18,
                getter.getAsBoolean() ? "Sim" : "Não", null);
        button.action = () -> {
            boolean value = !getter.getAsBoolean();
            setter.accept(value);
            button.label = value ? "Sim" : "Não";
            Config.save();
        };
        buttons.add(button);
        return y + 21.0F;
    }

    @Override
    protected void renderDesign(int mouseX, int mouseY, float partialTicks) {
        FontRenderer fr = this.mc.fontRendererObj;
        for (Label entry : labels) {
            entry.draw(fr);
        }
        for (Ui.UiButton button : buttons) {
            button.draw(fr, mouseX, mouseY);
        }
        for (Ui.UiSlider slider : sliders) {
            slider.draw(fr, mouseX, mouseY);
        }
        statsSelect.draw(fr, mouseX, mouseY);
    }

    @Override
    protected void handleClick(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton != 0) return;
        if (statsSelect.open && statsSelect.mousePressed(mouseX, mouseY)) {
            return;
        }
        for (Ui.UiButton button : buttons) {
            if (button.mousePressed(mouseX, mouseY)) return;
        }
        for (Ui.UiSlider slider : sliders) {
            if (slider.mousePressed(mouseX, mouseY)) return;
        }
        statsSelect.mousePressed(mouseX, mouseY);
    }

    @Override
    protected void handleDrag(int mouseX, int mouseY, int button) {
        for (Ui.UiSlider slider : sliders) {
            slider.mouseDragged(mouseX);
        }
    }

    @Override
    protected void handleRelease(int mouseX, int mouseY, int state) {
        for (Ui.UiSlider slider : sliders) {
            slider.mouseReleased();
        }
    }
}
