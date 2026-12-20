package me.lauriichan.songsofsyx.mixinloader.compat.extrainfo;

import init.sprite.UI.CustomIcons;

public final class ExtraInfoUI {

    private static CustomIcons cIcons;

    private ExtraInfoUI() {
        throw new UnsupportedOperationException();
    }

    public static void setCIcons(CustomIcons icons) {
        cIcons = icons;
    }

    public static CustomIcons cIcons() {
        return cIcons;
    }
}
