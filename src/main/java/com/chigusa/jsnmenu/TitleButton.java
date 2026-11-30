package com.chigusa.jsnmenu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

/** タイトル画面の「シングルプレイ」の上に、大きな「サーバーに参加」ボタンを足す（ほかのボタンは1段下げる） */
@EventBusSubscriber(modid = JsnMenu.MODID, value = Dist.CLIENT)
public final class TitleButton {
    private static boolean listed;

    @SubscribeEvent
    public static void onInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof TitleScreen screen)) return;
        String address = JsnMenu.ADDRESS.get().trim();
        if (address.isEmpty()) return;
        String name = JsnMenu.NAME.get().isBlank() ? address : JsnMenu.NAME.get();
        if (JsnMenu.ADD_TO_LIST.get() && !listed) {
            listed = true;
            addToList(name, address);
        }

        int w = screen.width, top = screen.height / 4 + 48;
        // 「シングルプレイ」から下のボタンを1段（24）下げる
        for (GuiEventListener l : event.getListenersList()) {
            if (l instanceof AbstractWidget wd && wd.getY() >= top - 2) wd.setY(wd.getY() + 24);
        }
        Button join = Button.builder(Component.literal("▶ " + JsnMenu.BUTTON.get()), b -> connect(screen, name, address))
                .bounds(w / 2 - 100, top, 200, 20).build();
        join.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(name + "（" + address + "）に入る")));
        event.addListener(join);
    }

    private static void connect(TitleScreen screen, String name, String address) {
        Minecraft mc = Minecraft.getInstance();
        ServerData data = new ServerData(name, address, ServerData.Type.OTHER);
        ConnectScreen.startConnecting(screen, mc, ServerAddress.parseString(address), data, false, null);
    }

    /** マルチプレイの一覧に、まだなければ入れる */
    private static void addToList(String name, String address) {
        try {
            ServerList list = new ServerList(Minecraft.getInstance());
            list.load();
            for (int i = 0; i < list.size(); i++) if (list.get(i).ip.equalsIgnoreCase(address)) return;
            list.add(new ServerData(name, address, ServerData.Type.OTHER), false);
            list.save();
        } catch (Exception ignored) {
        }
    }

    private TitleButton() {}
}
