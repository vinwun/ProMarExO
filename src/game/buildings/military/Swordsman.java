/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game.buildings.military;

import game.buildings.Building;

public class Swordsman extends Unit {

    @Override
    public String getName() {
        return "Schwertkämpfer";
    }

    @Override
    public String getPluralName() {
        return getName();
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
    protected double getDefaultDefence() {
        return 1;
    }

    @Override
    public double getDefaultRange() {
        return 0;
    }

    @Override
    public double getPosition() {
        return 0.5;
    }

    @Override
    public int getMaxCooldown() {
        return 4;
    }

    @Override
    public Class<? extends Building> getBuildingClass() {
        return SwordsmanCamp.class;
    }
}
