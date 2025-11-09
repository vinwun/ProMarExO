/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game.buildings.military;

import java.awt.Color;

import game.City;
import game.buildings.Building;

public abstract class UnitBuilding extends Building {

    public abstract Class<? extends Unit> getUnitClass();

    @Override
    public int getDefaultDelay() {
        return 0;
    }

    @Override
    public String getSingularResourceName() {
        return null;
    }

    @Override
    public String[] getResourceName() {
        return new String[] { "" };
    }

    @Override
    public final Color getColor() {
        return new Color(200, 200, 200);
    }

    @Override
    public int getMaximumOutputAmount() {
        return 0;
    }

    public void trainUnit() {
        if (checkAndConsumeInstantProductionCosts(getResourceMultiplier())) {
            game.getBuildingCity(this).units.merge(getUnitClass(), 1, Integer::sum);
        }
    }

    public double getResourceMultiplier() {
        City city = game.getBuildingCity(this);
        if (city == null) {
            city = game.currentCity;
        }
        return Math.pow(1.1, city.units.get(getUnitClass())) / getRuneUnitCostsDivisor();
    }
}
