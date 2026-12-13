package com.pycoder.taczintetra.logic;

/** 根据枪管弹丸倍率计算组合弹丸数量。 */
@FunctionalInterface
public interface ProjectileStrategy {
    ProjectileStrategy DEFAULT = (shots, barrel) -> barrel == null
            ? 0 : ShotCountCalculator.totalProjectiles(shots, barrel.pelletsPerRound());

    int projectileCount(int independentShots, GunBarrelDefinition barrel);
}
