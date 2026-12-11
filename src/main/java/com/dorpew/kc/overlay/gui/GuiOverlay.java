package com.dorpew.kc.overlay.gui;

import com.dorpew.kc.overlay.config.Config;
import com.dorpew.kc.overlay.data.Colors;
import com.dorpew.kc.overlay.data.Player;
import com.dorpew.kc.overlay.skin.SkinCache;
import com.dorpew.kc.overlay.state.OverlayState;
import net.minecraft.client.gui.FontRenderer;

import java.util.ArrayList;
import java.util.List;

public class GuiOverlay extends KcGuiScreen {

    private static final float ROW_HEIGHT = 20.0F;
    private static final float USER_WIDTH = 300.0F;
    private static final float TABLE_TOP = 78.0F;
    private static final float TABLE_BOTTOM = 442.0F;

    private final List<Ui.UiButton> buttons = new ArrayList<Ui.UiButton>();
    private float scroll;

    @Override
    protected void initDesign() {
        buttons.clear();
        FontRenderer fr = this.mc.fontRendererObj;

        float x = 10.0F;
        float y = 10.0F;
        float h = 22.0F;

        x = addButton(fr, x, y, h, "Configurações", "settings", () -> open(new GuiSettings()));
        x = addButton(fr, x, y, h, "Ver jogador", "search", () -> open(new GuiViewPlayer()));
        x = addButton(fr, x, y, h, "Sobre", "favorite", () -> open(new GuiAbout()));

        Ui.UiButton close = new Ui.UiButton(Theme.PANEL_W - 32.0F, y, 22.0F, h, "x", () -> this.mc.displayGuiScreen(null));
        buttons.add(close);
    }

    private float addButton(FontRenderer fr, float x, float y, float h, String label, String icon, Runnable action) {
        float width = Ui.UiButton.preferredWidth(fr, label, true, Theme.TEXT_SMALL);
        Ui.UiButton button = new Ui.UiButton(x, y, width, h, label, action::run)
                .withIcon(Theme.icon(icon));
        buttons.add(button);
        return x + width + 10.0F;
    }

    @Override
    protected void renderDesign(int mouseX, int mouseY, float partialTicks) {
        FontRenderer fr = this.mc.fontRendererObj;

        for (Ui.UiButton button : buttons) {
            button.draw(fr, mouseX, mouseY);
        }

        renderTable(fr);
    }

    private void renderTable(FontRenderer fr) {
        Config config = Config.get();
        OverlayState state = OverlayState.INSTANCE;
        List<Player> players = state.snapshot();

        String header;
        if (state.loading) {
            header = "Carregando jogadores...";
        } else if (state.waitSeconds > 0) {
            header = "Espere " + state.waitSeconds + " segundos.";
        } else if (players.isEmpty() && state.lastError != null) {
            header = "Falha ao buscar stats: " + state.lastError;
        } else {
            header = players.size() + " jogadores (" + config.statsType().display + ")";
        }
        Ui.text(fr, header, 14.0F, 46.0F, Theme.WHITE, Theme.TEXT_HEADER);

        List<Column> columns = buildColumns(config);
        float count = Math.max(1, columns.size());
        float available = Theme.PANEL_W - 14.0F - (14.0F + USER_WIDTH);
        float columnWidth = Math.min(100.0F, available / count);
        float columnStart = 14.0F + USER_WIDTH + Math.max(0.0F, (available - columnWidth * count) / 2.0F);

        for (int i = 0; i < columns.size(); i++) {
            Column column = columns.get(i);
            float cx = columnStart + columnWidth * i + columnWidth / 2.0F;
            Ui.textCentered(fr, column.header, cx, 50.0F, Theme.WHITE, Theme.TEXT_HEADER);
        }

        Ui.roundedRect(14.0F, 68.0F, Theme.PANEL_W - 28.0F, 1.5F, 1, Theme.SEPARATOR, 1.0F);

        if (players.isEmpty() && !state.loading) {
            renderEmptyState(fr);
            return;
        }

        float areaHeight = TABLE_BOTTOM - TABLE_TOP;
        float contentHeight = players.size() * ROW_HEIGHT;
        float maxScroll = Math.max(0.0F, contentHeight - areaHeight);
        if (scroll > maxScroll) scroll = maxScroll;
        if (scroll < 0) scroll = 0;

        enableScissor(0, TABLE_TOP - 6, Theme.PANEL_W, areaHeight + 6);
        for (int i = 0; i < players.size(); i++) {
            float rowY = TABLE_TOP + i * ROW_HEIGHT - scroll;
            if (rowY < TABLE_TOP - ROW_HEIGHT || rowY > TABLE_BOTTOM) {
                continue;
            }
            renderRow(fr, players.get(i), rowY, columns, columnStart, columnWidth, config);
        }
        disableScissor();

        if (contentHeight > areaHeight && maxScroll > 0) {
            float trackX = Theme.PANEL_W - 10.0F;
            float trackH = areaHeight;
            Ui.roundedRect(trackX, TABLE_TOP, 5, trackH, 2, Theme.BG, 1.0F);
            float thumbH = Math.max(20.0F, trackH * (areaHeight / contentHeight));
            float thumbY = TABLE_TOP + (trackH - thumbH) * (scroll / maxScroll);
            Ui.roundedRect(trackX, thumbY, 5, thumbH, 2, Theme.BTN, 1.0F);
        }
    }

    private void renderEmptyState(FontRenderer fr) {
        float scale = Theme.TEXT;
        String[] parts1 = {"Digite ", "/block", ", dê um ", "espaço", " e aperte ", "Tab"};
        int[] colors1 = {Theme.WHITE, Theme.GREEN, Theme.WHITE, Theme.GREEN, Theme.WHITE, Theme.GREEN};

        float total = 0.0F;
        for (String part : parts1) total += Ui.width(fr, part, scale);
        float x = (Theme.PANEL_W - total) / 2.0F;
        float y = 170.0F;
        for (int i = 0; i < parts1.length; i++) {
            Ui.text(fr, parts1[i], x, y, colors1[i], scale);
            x += Ui.width(fr, parts1[i], scale);
        }
        Ui.textCentered(fr, "no chat para usar os stats no Mush.", Theme.PANEL_W / 2.0F, y + 22.0F,
                Theme.WHITE, scale);
    }

    private void renderRow(FontRenderer fr, Player player, float rowY, List<Column> columns,
                           float columnStart, float columnWidth, Config config) {
        float iconSize = 14.0F;
        float y = rowY + (ROW_HEIGHT - iconSize) / 2.0F;
        float textY = y + 2.0F;

        SkinCache.Skin head = SkinCache.head(player.skinHash);
        if (head != null) {
            Ui.image(head, 14.0F, y, iconSize, iconSize);
        } else {
            Ui.roundedRect(14.0F, y, iconSize, iconSize, 2, Theme.BTN, 1.0F);
        }

        boolean marked = config.isMarked(player.username);
        float tx = 14.0F + iconSize + 4.0F;

        if (player.isNicked) {
            String badge = "[nicked]";
            Ui.text(fr, badge, tx, textY, 0xFFFF00, Theme.TEXT);
            tx += Ui.width(fr, badge, Theme.TEXT) + 3.0F;
        } else {
            int levelColor = marked ? Theme.RED : player.stats.levelColor.toInt();
            String badge = "[" + player.stats.level + "]";
            Ui.text(fr, badge, tx, textY, levelColor, Theme.TEXT);
            tx += Ui.width(fr, badge, Theme.TEXT) + 3.0F;
        }

        int nameColor = marked ? Theme.RED : player.usernameColor.toInt();
        Ui.text(fr, player.username, tx, textY, nameColor, Theme.TEXT);
        tx += Ui.width(fr, player.username, Theme.TEXT) + 3.0F;

        if (player.clan != null && !player.clan.isEmpty()) {
            String clan = "[" + player.clan + "]";
            int clanColor = marked ? Theme.RED : player.clanColor.toInt();
            Ui.text(fr, clan, tx, textY, clanColor, Theme.TEXT);
            tx += Ui.width(fr, clan, Theme.TEXT) + 3.0F;
        }

        float indicatorY = y + 2.0F;
        if (player.isPossibleCheater) {
            Ui.icon(Theme.icon("radioactive"), tx, indicatorY, 10.0F);
            tx += 12.0F;
        }
        if (Colors.possibleSniper(player)) {
            Ui.icon(Theme.icon("knife"), tx, indicatorY, 10.0F);
            tx += 12.0F;
        }
        if (Colors.veryLikelySniper(player)) {
            Ui.icon(Theme.icon("knife2"), tx, indicatorY, 10.0F);
            tx += 12.0F;
        }
        if (player.isMuted) {
            Ui.icon(Theme.icon("mute"), tx, indicatorY, 10.0F);
            tx += 12.0F;
        }
        if (config.show_bans && player.bans > 0) {
            Ui.text(fr, String.valueOf(player.bans), tx, textY, Theme.WHITE, Theme.TEXT);
            tx += Ui.width(fr, String.valueOf(player.bans), Theme.TEXT) + 2.0F;
            Ui.icon(Theme.icon("hammer"), tx, indicatorY, 10.0F);
        }

        for (int i = 0; i < columns.size(); i++) {
            Column column = columns.get(i);
            float cx = columnStart + columnWidth * i + columnWidth / 2.0F;
            Ui.textCentered(fr, column.value(player, config), cx, textY, column.color(player, config, marked), Theme.TEXT);
        }
    }

    private static List<Column> buildColumns(final Config config) {
        List<Column> columns = new ArrayList<Column>();

        if (config.show_ws) {
            columns.add(new Column("WS") {
                @Override
                String value(Player player, Config cfg) {
                    return player.stats.winstreak == 0 ? "-" : String.valueOf(player.stats.winstreak);
                }

                @Override
                int color(Player player, Config cfg, boolean marked) {
                    return Colors.ws(player, cfg.marked_players);
                }
            });
        }
        if (config.show_wlr) {
            columns.add(new Column("WLR") {
                @Override
                String value(Player player, Config cfg) {
                    return String.format(java.util.Locale.US, "%.2f", player.stats.winrate);
                }

                @Override
                int color(Player player, Config cfg, boolean marked) {
                    return Colors.wlr(player, cfg.marked_players);
                }
            });
        }
        if (config.show_fkdr && config.statsType().isBedwars()) {
            columns.add(new Column("FKDR") {
                @Override
                String value(Player player, Config cfg) {
                    return String.format(java.util.Locale.US, "%.2f", player.stats.fkdr);
                }

                @Override
                int color(Player player, Config cfg, boolean marked) {
                    return Colors.fkdr(player, cfg.marked_players);
                }
            });
        } else if (config.statsType() == com.dorpew.kc.overlay.data.StatsType.TheBridge) {
            columns.add(new Column("Pontos") {
                @Override
                String value(Player player, Config cfg) {
                    return String.valueOf(player.stats.points);
                }

                @Override
                int color(Player player, Config cfg, boolean marked) {
                    return marked ? Theme.RED : Theme.WHITE;
                }
            });
        }
        if (config.show_kdr) {
            columns.add(new Column("KDR") {
                @Override
                String value(Player player, Config cfg) {
                    return String.format(java.util.Locale.US, "%.2f", player.stats.kdr);
                }

                @Override
                int color(Player player, Config cfg, boolean marked) {
                    return Colors.kdr(player, cfg.marked_players);
                }
            });
        }
        if (config.show_wins) {
            columns.add(new Column("Vitórias") {
                @Override
                String value(Player player, Config cfg) {
                    return String.valueOf(player.stats.wins);
                }

                @Override
                int color(Player player, Config cfg, boolean marked) {
                    return Colors.wins(player, cfg.marked_players);
                }
            });
        }
        if (config.show_losses) {
            columns.add(new Column("Derrotas") {
                @Override
                String value(Player player, Config cfg) {
                    return String.valueOf(player.stats.losses);
                }

                @Override
                int color(Player player, Config cfg, boolean marked) {
                    return Colors.losses(player, cfg.marked_players);
                }
            });
        }

        return columns;
    }

    @Override
    protected void handleClick(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton != 0) return;
        for (Ui.UiButton button : buttons) {
            if (button.mousePressed(mouseX, mouseY)) {
                return;
            }
        }
    }

    @Override
    protected void onScroll(int direction) {
        scroll -= direction * 22.0F;
        if (scroll < 0) scroll = 0;
    }

    private abstract static class Column {
        final String header;

        Column(String header) {
            this.header = header;
        }

        abstract String value(Player player, Config config);

        abstract int color(Player player, Config config, boolean marked);
    }
}
