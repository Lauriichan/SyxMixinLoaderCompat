package me.lauriichan.songsofsyx.mixinloader.compat.moreoptions;

/**
 * Shared holder for More Options' battle loot multipliers, replacing static methods/fields
 * that More Options originally added to {@code world.battle.Resolver}.
 */
public final class MoreOptionsState {

    private static double playerLootMulti = 1.0;
    private static double enemyLootMulti = 1.0;

    private MoreOptionsState() {
        throw new UnsupportedOperationException();
    }

    public static double getPlayerLootMulti() {
        return playerLootMulti;
    }

    public static void setPlayerLootMulti(double multi) {
        playerLootMulti = multi;
    }

    public static double getEnemyLootMulti() {
        return enemyLootMulti;
    }

    public static void setEnemyLootMulti(double multi) {
        enemyLootMulti = multi;
    }
}
