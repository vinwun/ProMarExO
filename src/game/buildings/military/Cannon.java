/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game.buildings.military;

import game.buildings.Building;

public class Cannon extends Unit {

    @Override
    public String getName() {
        return "Kanone";
    }

    @Override
    public String getPluralName() {
        return "Kanonen";
    }

    @Override
    protected double getDefaultHealth() {
        return 20;
    }

    @Override
    protected double getDefaultAttack() {
        return 12;
    }

    @Override
    protected double getDefaultDefence() {
        return 1;
    }

    @Override
    public double getDefaultRange() {
        return 2.5;
    }

    @Override
    public double getPosition() {
        return 2.5;
    }

    @Override
    public int getMaxCooldown() {
        return 7;
    }

    @Override
    public Class<? extends Building> getBuildingClass() {
        return CannonCamp.class;
    }

    @Override
    public Class<? extends Building> getShootCost() {
        return CannonBall.class;
    }
}
