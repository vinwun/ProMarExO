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
import game.buildings.resource.Stone;

public class Catapult extends Unit {

    @Override
    public String getName() {
        return "Katapult";
    }

    @Override
    public String getPluralName() {
        return "Katapulte";
    }

    @Override
    protected double getDefaultHealth() {
        return 10;
    }

    @Override
    protected double getDefaultAttack() {
        return 5;
    }

    @Override
    public List<Double> getAreaAttackLayout() {
        return Arrays.asList(0.6d, 0.8d, 1d, 0.8d, 0.6d);
    }

    @Override
    protected double getDefaultDefence() {
        return 0;
    }

    @Override
    public double getDefaultRange() {
        return 3;
    }

    @Override
    public double getPosition() {
        return 3.5;
    }

    @Override
    public int getMaxCooldown() {
        return 5;
    }

    @Override
    public Class<? extends Building> getBuildingClass() {
        return CatapultCamp.class;
    }

    @Override
    public Class<? extends Building> getShootCost() {
        return Stone.class;
    }
}
