/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game.buildings.general.paths;

import java.awt.Color;
import java.util.List;

import game.buildings.Building;

public abstract class Path extends Building {

    @Override
    public int getWidth() {
        return 1;
    }

    @Override
    public int getHeight() {
        return 1;
    }

    @Override
    public String getSingularResourceName() {
        return null;
    }

    @Override
    public String[] getResourceName() {
        return new String[] { "!Warentransport (" + getDefaultDelay() + "s pro Feld)" };
    }

    @Override
    public final Color getColor() {
        return Color.WHITE;
    }

    @Override
    public List<Class<? extends Building>> getInputClasses() {
        return null;
    }

    @Override
    public List<Double> getDefaultNeededInputAmounts() {
        return null;
    }

    @Override
    public int getMaximumOutputAmount() {
        return 0;
    }

    @Override
    public double getBuildingIgnitability() {
        return 0;
    }
}
