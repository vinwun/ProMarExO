/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game.buildings.military;

import java.util.List;

import game.buildings.Building;
import managing.Helper;

public abstract class Unit {

    private int cooldown = getMaxCooldown();
    private double health = getDefaultHealth();
    private UnitBuilding unitBuilding;

    public abstract String getName();

    public abstract String getPluralName();

    protected abstract double getDefaultHealth();

    protected abstract double getDefaultAttack();

    public List<Double> getAreaAttackLayout() {
        return null;
    }

    protected abstract double getDefaultDefence();

    public abstract double getDefaultRange();

    public abstract double getPosition();

    public abstract int getMaxCooldown();

    public abstract Class<? extends Building> getBuildingClass();

    public final double getHealth() {
        return health;
    }

    public double getAttack() {
        return getDefaultAttack() * (unitBuilding == null ? 1 : unitBuilding.getRuneUnitAttackMultiplier());
    }

    public double getDefence() {
        return getDefaultDefence() + (unitBuilding == null ? 0 : unitBuilding.getRuneUnitDefenceIncrease());
    }

    public final double getRange() {
        return getDefaultRange() + (unitBuilding == null ? 0 : unitBuilding.getRuneUnitRangeIncrease());
    }

    public Class<? extends Building> getShootCost() {
        return null;
    }

    /**
     * @return true if cooldown is over
     */

    public boolean reduceCooldown() {
        cooldown--;
        if (cooldown == 0) {
            cooldown = getMaxCooldown();
            return true;
        }
        return false;
    }

    /**
     * @return true if unit is dead
     */

    public final boolean dealDamage(double damage) {
        health -= Math.max(0, damage - getDefence());
        return health < 0.0001;
    }

    public static Unit createOf(Class<? extends Unit> unitClass) {
        try {
            return unitClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            Helper.logError(Unit.class, e);
            return new ClubUnit();
        }
    }

    public static Unit createOf(Class<? extends Unit> unitClass, UnitBuilding unitBuilding) {
        Unit unit = createOf(unitClass);
        if (unitBuilding != null) {
            unit.health *= unitBuilding.getRuneUnitHealthMultiplier();
            unit.unitBuilding = unitBuilding;
        }
        return unit;
    }
}
