/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game.buildings.military;

import game.buildings.Building;

public class SpearUnit extends Unit {

    @Override
    public String getName() {
        return "Speerkämpfer";
    }

    @Override
    public String getPluralName() {
        return getName();
    }

    @Override
    protected double getDefaultHealth() {
        return 7;
    }

    @Override
    protected double getDefaultAttack() {
        return 2;
    }

    @Override
    protected double getDefaultDefence() {
        return 0;
    }

    @Override
    public double getDefaultRange() {
        return 0;
    }

    @Override
    public double getPosition() {
        return 1.1;
    }

    @Override
    public int getMaxCooldown() {
        return 3;
    }

    @Override
    public Class<? extends Building> getBuildingClass() {
        return SpearCamp.class;
    }
}
