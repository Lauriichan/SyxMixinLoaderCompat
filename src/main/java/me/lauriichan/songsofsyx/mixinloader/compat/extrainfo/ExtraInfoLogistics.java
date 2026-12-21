package me.lauriichan.songsofsyx.mixinloader.compat.extrainfo;

/**
 * Shared holder for Extra Info's logistics summary tables ({@code SUM_RES} and {@code SUM_EMP}),
 * replacing static fields that Extra Info originally added to {@code StatsEnv}.
 */
public final class ExtraInfoLogistics {

    public static final int RESOURCE_LIMIT = 1000;
    public static final int[][] SUM_RES = new int[RESOURCE_LIMIT][16];
    public static final int[][] SUM_EMP = new int[RESOURCE_LIMIT][16];
    public static int interval = 0;
    public static boolean firstRun = true;

    private ExtraInfoLogistics() {
        throw new UnsupportedOperationException();
    }
}
