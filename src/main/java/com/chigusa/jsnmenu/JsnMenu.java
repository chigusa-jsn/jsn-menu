package com.chigusa.jsnmenu;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * jsn-Menu：タイトル画面に「サーバーに参加」ボタンを足す。
 * 設定は config/jsn_menu-client.toml（サーバーのアドレス・名前・ボタンの文字）。
 */
@Mod(JsnMenu.MODID)
public final class JsnMenu {
    public static final String MODID = "jsn_menu";

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.ConfigValue<String> ADDRESS, NAME, BUTTON;
    public static final ModConfigSpec.BooleanValue ADD_TO_LIST, HIDE_SINGLE, HIDE_MULTI, HIDE_REALMS, HIDE_MODS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        ADDRESS = b.comment("サーバーのアドレス（例: play.example.com や 123.45.67.89:25565）。空ならボタンは出ない")
                .define("serverAddress", "");
        NAME = b.comment("サーバーの名前（マルチプレイの一覧に出る名前）")
                .define("serverName", "jsnサーバー");
        BUTTON = b.comment("ボタンの文字")
                .define("buttonText", "サーバーに参加");
        ADD_TO_LIST = b.comment("マルチプレイのサーバー一覧にも自動で入れる")
                .define("addToServerList", true);
        HIDE_SINGLE = b.comment("「シングルプレイ」ボタンを隠す").define("hideSingleplayer", true);
        HIDE_MULTI = b.comment("「マルチプレイ」ボタンを隠す").define("hideMultiplayer", true);
        HIDE_REALMS = b.comment("「Minecraft Realms」ボタンを隠す").define("hideRealms", true);
        HIDE_MODS = b.comment("「Mod」ボタンを隠す").define("hideMods", false);
        SPEC = b.build();
    }

    public JsnMenu(IEventBus bus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, SPEC);
    }
}
