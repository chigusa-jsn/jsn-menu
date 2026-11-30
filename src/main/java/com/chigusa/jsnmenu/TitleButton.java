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

        int w = screen.width;
        // 真ん中の列の大きいボタン（シングルプレイ〜Mod）を集めて、隠すものは隠す
        java.util.List<AbstractWidget> column = new java.util.ArrayList<>();
        for (GuiEventListener l : event.getListenersList()) {
            if (!(l instanceof AbstractWidget wd) || wd.getWidth() != 200 || wd.getX() != w / 2 - 100) continue;
            String key = key(wd);
            boolean hide = (key.equals("menu.singleplayer") && JsnMenu.HIDE_SINGLE.get())
                    || (key.equals("menu.multiplayer") && JsnMenu.HIDE_MULTI.get())
                    || (key.equals("menu.online") && JsnMenu.HIDE_REALMS.get())
                    || (key.equals("fml.menu.mods") && JsnMenu.HIDE_MODS.get());
            if (hide) {
                wd.visible = false;
                wd.active = false;
            }
            column.add(wd);
        }
        column.sort(java.util.Comparator.comparingInt(AbstractWidget::getY));
        int top = column.isEmpty() ? screen.height / 4 + 48 : column.get(0).getY();
        Button join = Button.builder(Component.literal("▶ " + JsnMenu.BUTTON.get()), b -> connect(screen, name, address))
                .bounds(w / 2 - 100, top, 200, 20).build();
        join.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(name + "（" + address + "）に入る")));
        // 参加ボタンをいちばん上に、残ったボタンをその下に詰めて並べる
        int y = top + 24;
        for (AbstractWidget wd : column) {
            if (!wd.visible) continue;
            wd.setY(y);
            y += 24;
        }
        event.addListener(join);
    }

    private static String key(AbstractWidget wd) {
        return wd.getMessage().getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents t ? t.getKey() : "";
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
