package com.alterealidades;

import net.minecraft.world.entity.player.Player;

/** Datos del poder guardados en el jugador (se conservan al morir y al reiniciar). */
public final class PowerData {
    private static final String HAS = "alt_poder";
    private static final String SEL = "alt_sel";
    private static final String CD = "alt_cd";

    private PowerData() {}

    public static boolean has(Player p) { return p.getPersistentData().getBoolean(HAS); }
    public static void grant(Player p) { p.getPersistentData().putBoolean(HAS, true); }
    public static int getSel(Player p) { return p.getPersistentData().getInt(SEL); }
    public static void setSel(Player p, int s) { p.getPersistentData().putInt(SEL, s); }
    public static long getCd(Player p) { return p.getPersistentData().getLong(CD); }
    public static void setCd(Player p, long t) { p.getPersistentData().putLong(CD, t); }

    public static void copy(Player from, Player to) {
        if (from.getPersistentData().getBoolean(HAS)) {
            to.getPersistentData().putBoolean(HAS, true);
            to.getPersistentData().putInt(SEL, from.getPersistentData().getInt(SEL));
        }
    }
}
