package com.dorpew.kc.overlay.command;

import com.dorpew.kc.overlay.gui.GuiOverlay;
import com.dorpew.kc.overlay.handler.ChatHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;

public class CommandKcOverlay extends CommandBase {

    @Override
    public String getCommandName() {
        return "kcoverlay";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/kcoverlay [refresh|jogador]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canCommandSenderUseCommand(ICommandSender sender) {
        return true;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) throws CommandException {
        if (com.dorpew.kc.overlay.util.ServerGate.isBlocked()) {
            sender.addChatMessage(new net.minecraft.util.ChatComponentText(
                    com.dorpew.kc.overlay.util.ServerGate.blockedMessage()));
            return;
        }
        if (args.length == 0) {
            Minecraft.getMinecraft().addScheduledTask(new Runnable() {
                @Override
                public void run() {
                    ChatHandler.refreshFromTabList();
                    Minecraft.getMinecraft().displayGuiScreen(new GuiOverlay());
                }
            });
            return;
        }

        String first = args[0];
        if (first.equalsIgnoreCase("refresh") || first.equalsIgnoreCase("atualizar")) {
            ChatHandler.refreshFromTabList();
            return;
        }

        ChatHandler.addPlayerByName(first);
    }
}
