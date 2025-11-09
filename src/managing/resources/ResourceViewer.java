/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package managing.resources;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;

import javax.swing.JPanel;

import game.Game;
import game.buildings.Building;
import managing.Window;

public class ResourceViewer extends JPanel {

    private final Map<Class<? extends Building>, ResourceField> resourceFields = new LinkedHashMap<>();
    private final Window window;

    private long lastVisibleFields;

    public ResourceViewer(Window window, Color backgroundColor, int x, int y, int height, int numberType,
                          BiConsumer<ResourceField, MouseEvent> selectConsumer) {
        setBounds(x, y, window.actionField.getWidth(), height);
        setBackground(backgroundColor);
        this.window = window;
        for (Class<? extends Building> buildingClass : window.game.currentCity.resourcesCollected.keySet()) {
            ResourceField resourceField = new ResourceField(window, buildingClass, (int) (getWidth() * 0.11),
                    (int) (getHeight() * 0.1), numberType, selectConsumer);
            resourceFields.put(resourceField.getBuildingClass(), resourceField);
            add(resourceField);
        }
    }

    private void resizeResourceFields() {
        long visibleFields = resourceFields.values().stream().filter(Component::isVisible).count();
        if (visibleFields != lastVisibleFields) {
            lastVisibleFields = visibleFields;
            double size = visibleFields <= 16 ? 2
                    : visibleFields <= 25 ? 1.7 : visibleFields <= 36 ? 1.4 : visibleFields <= 40 ? 1.2 : 1;
            for (ResourceField resourceField : resourceFields.values()) {
                resourceField.setPreferredSize(new Dimension((int) (getWidth() * 0.11 * size), (int) (getHeight() * 0.1 * size)));
            }
            revalidate();
        }
    }

    public void setResourceFieldVisibilitiesAndSize(BiFunction<ResourceField, Game, Boolean> visibilityPredicate) {
        for (ResourceField resourceField : resourceFields.values()) {
            resourceField.setVisible(visibilityPredicate.apply(resourceField, window.game));
        }
        resizeResourceFields();
        if (getParent() != null) {
            getParent().repaint();
        }
    }

    public void removeResourceField(ResourceField resourceField) {
        resourceFields.get(resourceField.getBuildingClass()).setVisible(false);
        resizeResourceFields();
        getParent().repaint();
    }

    public void addResourceField(Class<? extends Building> buildingClass) {
        resourceFields.get(buildingClass).setVisible(true);
        resizeResourceFields();
        getParent().repaint();
    }

    public void addResourceField(Class<? extends Building> buildingClass, int amount) {
        addResourceField(buildingClass);
        resourceFields.get(buildingClass).setAmount(amount);
    }

    public boolean hasAnyResourceField() {
        return resourceFields.keySet().stream().anyMatch(bC -> resourceFields.get(bC).isVisible());
    }

    public void getResourcesBack() {
        for (ResourceField resourceField : resourceFields.values()) {
            resourceField.getResourcesBack();
        }
    }

    public Map<Class<? extends Building>, Integer> getResources() {
        Map<Class<? extends Building>, Integer> resources = new LinkedHashMap<>();
        for (Class<? extends Building> buildingClass : resourceFields.keySet()) {
            int amount = resourceFields.get(buildingClass).getAmount();
            if (amount > 0) {
                resources.put(buildingClass, amount);
            }
        }
        return resources;
    }

    public void removeAllResourceFields() {
        for (ResourceField resourceField : resourceFields.values()) {
            resourceField.setVisible(false);
        }
    }

    public boolean isResourceFieldVisible(Class<? extends Building> buildingClass) {
        return resourceFields.get(buildingClass).isVisible();
    }
}
