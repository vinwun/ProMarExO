/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game.buildings.mystical;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import game.buildings.Building;
import game.buildings.resource.Concrete;
import game.buildings.resource.Diamonds;
import game.buildings.resource.Windows;
import managing.Drawer;

public class Runestone3 extends Runestone {

    private static final BufferedImage IMAGE = Drawer.loadImage("runestone3.png");

    @Override
    public int getWidth() {
        return 4;
    }

    @Override
    public int getDefaultDelay() {
        return 2000;
    }

    @Override
    public String getBuildingName() {
        return "Lvl. 3 Runensteinfabrik";
    }

    @Override
    public String getSingularResourceName() {
        return " Lvl.3 Runenstein";
    }

    @Override
    public String[] getResourceName() {
        return new String[] { "Lvl.3 ", " Runensteine" };
    }

    @Override
    public Color getColor() {
        return new Color(30, 215, 215);
    }

    @Override
    public BufferedImage getImage() {
        return IMAGE;
    }

    @Override
    public List<Class<? extends Building>> getBuildingClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(Concrete.class);
        classes.add(Windows.class);
        return classes;
    }

    @Override
    public List<Integer> getBuildingAmounts() {
        List<Integer> amounts = new ArrayList<>();
        amounts.add(20);
        amounts.add(5);
        return amounts;
    }

    @Override
    public List<Class<? extends Building>> getInputClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(Runestone2.class);
        classes.add(Diamonds.class);
        return classes;
    }

}
