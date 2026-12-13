package com.pycoder.taczintetra.logic;

/** 计算 N 次独立射击对应的 M 个弹丸，不截断组合弹丸数。 */
public final class ShotCountCalculator {
    private ShotCountCalculator() {
    }

    public static int totalProjectiles(int independentShots, int pelletsPerRound) {
        if (independentShots <= 0 || pelletsPerRound <= 0) {
            return 0;
        }
        long total = (long) independentShots * pelletsPerRound;
        return Math.toIntExact(total);
    }
}
