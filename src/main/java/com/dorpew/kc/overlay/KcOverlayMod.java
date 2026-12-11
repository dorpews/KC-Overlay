package com.dorpew.kc.overlay;

import com.dorpew.kc.overlay.config.Config;
import com.dorpew.kc.overlay.gui.GuiOverlay;
import com.dorpew.kc.overlay.handler.ChatHandler;
import com.dorpew.kc.overlay.state.OverlayState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

@Mod(
        modid = KcOverlayMod.MODID,
        name = KcOverlayMod.NAME,
        version = KcOverlayMod.VERSION,
        clientSideOnly = true,
        acceptedMinecraftVersions = "[1.8.9]"
)
public class KcOverlayMod {

    public static final String MODID = "kcoverlay";
    public static final String NAME = "KC Overlay";
    public static final String VERSION = "1.0.0";

    public static final String KEY_CATEGORY = "kc overlay";
    public static final String KEY_DESCRIPTION = "Abrir Mush Stats";

    @Mod.Instance(MODID)
    public static KcOverlayMod instance;

    public static KeyBinding openKey;

    private int tickCounter;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        Config.setBaseDir(event.getModConfigurationDirectory().getParentFile());
        Config.load();
        openKey = new KeyBinding(KEY_DESCRIPTION, Keyboard.KEY_L, KEY_CATEGORY);
        ClientRegistry.registerKeyBinding(openKey);
        MinecraftForge.EVENT_BUS.register(new ChatHandler());
        MinecraftForge.EVENT_BUS.register(this);
        net.minecraftforge.client.ClientCommandHandler.instance.registerCommand(
                new com.dorpew.kc.overlay.command.CommandKcOverlay());
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft minecraft = Minecraft.getMinecraft();

        if (++tickCounter % 20 == 0) {
            if (OverlayState.INSTANCE.waitSeconds > 0) {
                OverlayState.INSTANCE.waitSeconds--;
            }
            com.dorpew.kc.overlay.handler.ChatHandler.syncTabList();
        }

        if (openKey == null) {
            return;
        }

        while (openKey.isPressed()) {
            if (com.dorpew.kc.overlay.util.ServerGate.warnIfBlocked()) {
                break;
            }
            if (minecraft.currentScreen instanceof GuiOverlay) {
                com.dorpew.kc.overlay.handler.ChatHandler.refreshFromTabList();
            } else if (minecraft.currentScreen == null && minecraft.thePlayer != null) {
                com.dorpew.kc.overlay.handler.ChatHandler.refreshFromTabList();
                minecraft.displayGuiScreen(new GuiOverlay());
            }
        }
    }
}
