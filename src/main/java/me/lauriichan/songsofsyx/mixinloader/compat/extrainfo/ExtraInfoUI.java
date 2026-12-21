package me.lauriichan.songsofsyx.mixinloader.compat.extrainfo;

import init.sprite.UI.CustomIcons;

/**
 * Shared holder for Extra Info's {@code CustomIcons} instance, replacing the static
 * {@code UI.c_icons()} method that Extra Info originally added to {@code init.sprite.UI.UI}.
 */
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
