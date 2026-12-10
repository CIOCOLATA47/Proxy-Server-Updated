package ru.fiw.proxyserver.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.fiw.proxyserver.Config;
import ru.fiw.proxyserver.GuiProxy;
import ru.fiw.proxyserver.ProxyServer;

import java.util.List;

@Mixin(JoinMultiplayerScreen.class)
public class MultiplayerScreenOpen {

    private static final int BTN_W = 120;
    private static final int BTN_H = 20;
    private static final int GAP = 4;
    private static final int MARGIN = 5;

    @Inject(method = "init()V", at = @At("TAIL"))
    public void multiplayerGuiOpen(CallbackInfo ci) {
        String playerName = Minecraft.getInstance().getUser().getName();
        if (!playerName.equals(Config.lastPlayerName)) {
            Config.lastPlayerName = playerName;
            if (Config.accounts.containsKey(playerName)) {
                ProxyServer.proxy = Config.accounts.get(playerName);
            } else if (Config.accounts.containsKey("")) {
                ProxyServer.proxy = Config.accounts.get("");
            }
        }

        JoinMultiplayerScreen ms = (JoinMultiplayerScreen) (Object) this;
        ScreenAccessor si = (ScreenAccessor) ms;

        if (ProxyServer.proxyMenuButton != null) {
            si.getRenderables().remove(ProxyServer.proxyMenuButton);
            si.getNarratables().remove(ProxyServer.proxyMenuButton);
            si.getChildren().remove(ProxyServer.proxyMenuButton);
        }

        List<GuiEventListener> children = si.getChildren();
        int[] pos = findFreePosition(ms, children);

        ProxyServer.proxyMenuButton = Button.builder(
                Component.literal("Proxy: " + ProxyServer.getLastUsedProxyIp()),
                (button) -> Minecraft.getInstance().setScreenAndShow(new GuiProxy(ms))
        ).bounds(pos[0], pos[1], BTN_W, BTN_H).build();

        si.getRenderables().add(ProxyServer.proxyMenuButton);
        si.getNarratables().add(ProxyServer.proxyMenuButton);
        si.getChildren().add(ProxyServer.proxyMenuButton);
    }

    private static int[] findFreePosition(JoinMultiplayerScreen ms, List<GuiEventListener> children) {
        int step = BTN_H + GAP;
        int maxY = ms.height - BTN_H - MARGIN;
        int maxX = ms.width - BTN_W - MARGIN;

        int x = MARGIN;
        int y = MARGIN;

        while (true) {
            boolean collided = false;

            for (GuiEventListener child : children) {
                if (!(child instanceof AbstractWidget w)) continue;
                if (!w.isVisible()) continue;

                int wx = w.getX();
                int wy = w.getY();
                int ww = w.getWidth();
                int wh = w.getHeight();

                boolean xOverlap = x < wx + ww && x + BTN_W > wx;
                boolean yOverlap = y < wy + wh && y + BTN_H > wy;

                if (xOverlap && yOverlap) {
                    collided = true;
                    y = wy + wh + GAP;
                    break;
                }
            }

            if (!collided) {
                if (y <= maxY && x <= maxX) {
                    return new int[]{x, y};
                }
            }

            if (y > maxY) {
                x += (BTN_W + GAP);
                y = MARGIN;

                if (x > maxX) {
                    return new int[]{MARGIN, MARGIN};
                }
            }
        }
    }
}