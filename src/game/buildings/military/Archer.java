/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game.buildings.military;

import game.buildings.Building;

public class Archer extends Unit {

    @Override
    public String getName() {
        return "Bogenschütze";
    }

    @Override
    public String getPluralName() {
        return "Bogenschützen";
    }

    @Override
    protected double getDefaultHealth() {
        return 2;
    }

    @Override
    protected double getDefaultAttack() {
        return 3;
    }

    @Override
    protected double getDefaultDefence() {
        return 0;
    }

    @Override
    public double getDefaultRange() {
        return 1.8;
    }

    @Override
    public double getPosition() {
        return 2;
    }

    @Override
    public int getMaxCooldown() {
        return 2;
    }

    @Override
    public Class<? extends Building> getBuildingClass() {
        return ArcherCamp.class;
    }

    @Override
    public Class<? extends Building> getShootCost() {
        return Arrow.class;
    }
}
