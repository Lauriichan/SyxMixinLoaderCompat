package me.lauriichan.songsofsyx.mixinloader.compat;

import java.util.List;

public final class CompatConstant {

    public static final String ID = "lauriichan.mixinloadercompat";

    public static final String MODSDK_ID = "4rg0n.mod_sdk_v0";
    public static final String MORE_OPTIONS_ID = "4rg0n_and_vizardalpha_and_senso.more_options";
    public static final String BETTER_RESOURCE_TOOLTIPS_ID = "duny.better_resource_tooltips";
    public static final String EXTRA_INFO_ID = "emithewitch_and_mialbowy.extra_info";
    public static final String SYXMP_ID = "zacker.syxmp";
    public static final String INDUSTRY_INSIGHTS_ID = "thalassicus.industry_insights";
    public static final String BALANCED_ECONOMY_ID = "thalassicus.balanced_economy";
    public static final String EXTENDED_BOOSTABLES_ID = "glorfy.extended_boostables";

    public static final List<String> COMPAT_IDS = List.of(new String[] {
        MODSDK_ID,
        MORE_OPTIONS_ID,
        BETTER_RESOURCE_TOOLTIPS_ID,
        EXTRA_INFO_ID,
        SYXMP_ID,
        INDUSTRY_INSIGHTS_ID,
        BALANCED_ECONOMY_ID,
        EXTENDED_BOOSTABLES_ID
    });

    private CompatConstant() {
        throw new UnsupportedOperationException();
    }

}
