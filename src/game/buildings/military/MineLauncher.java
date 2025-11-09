/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game.buildings.military;

import java.util.Arrays;
import java.util.List;

import game.buildings.Building;

public class MineLauncher extends Unit {

    public static final double MIN_RANGE = 1.5;


    @Override
    public String getName() {
        return "Minenwerfer";
    }

    @Override
    public String getPluralName() {
        return getName();
    }

    @Override
    protected double getDefaultHealth() {
        return 20;
    }

    @Override
    protected double getDefaultAttack() {
        return 5;
    }

    @Override
    public List<Double> getAreaAttackLayout() {
        return Arrays.asList(1d, 1d, 1d, 1d, 1d, 1d, 1d);
    }

    @Override
    protected double getDefaultDefence() {
        return 1;
    }

    @Override
    public double getDefaultRange() {
        return 3.5;
    }

    @Override
    public double getPosition() {
        return 3.5;
    }

    @Override
    public int getMaxCooldown() {
        return 8;
    }

    @Override
    public Class<? extends Building> getBuildingClass() {
        return MineLauncherCamp.class;
    }

    @Override
    public Class<? extends Building> getShootCost() {
        return Grenade.class;
    }
}
