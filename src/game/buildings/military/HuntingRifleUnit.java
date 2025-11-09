/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game.buildings.military;

import game.buildings.Building;

public class HuntingRifleUnit extends Unit {

    @Override
    public String getName() {
        return "Jagdgewehrschütze";
    }

    @Override
    public String getPluralName() {
        return "Jagdgewehrschützen";
    }

    @Override
    protected double getDefaultHealth() {
        return 10;
    }

    @Override
    protected double getDefaultAttack() {
        return 11;
    }

    @Override
    protected double getDefaultDefence() {
        return 0;
    }

    @Override
    public double getDefaultRange() {
        return 2.5;
    }

    @Override
    public double getPosition() {
        return 3;
    }

    @Override
    public int getMaxCooldown() {
        return 4;
    }

    @Override
    public Class<? extends Building> getBuildingClass() {
        return HuntingRifleCamp.class;
    }

    @Override
    public Class<? extends Building> getShootCost() {
        return Bullet.class;
    }
}
