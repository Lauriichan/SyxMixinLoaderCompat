package me.lauriichan.songsofsyx.mixinloader.compat.extrainfo;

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
