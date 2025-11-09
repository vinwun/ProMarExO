/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game.mechanics;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import game.Area;
import game.City;
import game.buildings.Building;

public class Task {

    private final City city;

    public Class<? extends Building> resource;
    public int amount, cooldown, currentCooldown, direction;
    public boolean standingTask;

    public Task(Class<? extends Building> resource, int amount, int direction, boolean standingTask, int cooldown, City city) {
        put(resource, amount, direction, standingTask, cooldown);
        this.city = city;
    }

    public Task(JsonObject taskObject, City city) throws ClassNotFoundException {
        Class<? extends Building> resource = Class.forName(taskObject.get("resource").getAsString()).asSubclass(Building.class);
        int amount = taskObject.get("amount").getAsInt();
        int direction = taskObject.get("direction").getAsInt();
        boolean standingTask = taskObject.get("standingTask").getAsBoolean();
        int cooldown = taskObject.get("cooldown").getAsInt();
        put(resource, amount, direction, standingTask, cooldown);
        if (standingTask) {
            currentCooldown = cooldown;
        }
        this.city = city;
    }

    public Area getPayArea(City city) {
        return direction == 1 ? city.industry : city.jungle;
    }

    public Area getEarnArea(City city) {
        return direction == 1 ? city.jungle : city.industry;
    }

    public void put(Class<? extends Building> resource, int amount, int direction, boolean standingTask, int cooldown) {
        this.resource = resource;
        this.amount = amount;
        this.direction = direction;
        this.standingTask = standingTask;
        this.cooldown = cooldown;
    }

    public void addTask(boolean correctIndex) {
        if (correctIndex) {
            city.TASKS.add(this);
        } else {
            int index = standingTask ? getStandingTaskIndex() : getSingleTaskIndex();
            city.TASKS.add(index, this);
        }
    }

    private void addTaskWithCooldown() {
        for (int i = 0; i < city.TASKS.size(); i++) {
            if (city.TASKS.get(i).standingTask && city.TASKS.get(i).currentCooldown > currentCooldown) {
                city.TASKS.add(i, this);
                break;
            }
        }
        if (!city.TASKS.contains(this)) {
            city.TASKS.add(this);
        }
    }

    public int editTask(boolean standingTask, int cooldown) {
        if (this.standingTask != standingTask) {
            if (!standingTask) {
                cooldown = 0;
            }
            city.TASKS.remove(this);
            int index = standingTask ? getStandingTaskIndex() : getSingleTaskIndex();
            city.TASKS.add(index, this);
        }
        if (this.standingTask && standingTask) {
            city.TASKS.remove(this);
            city.TASKS.add(getStandingTaskIndex(), this);
        }
        return cooldown;
    }

    public void removeTask() {
        city.TASKS.remove(this);
        if (standingTask) {
            currentCooldown = cooldown;
            addTaskWithCooldown();
        }
    }

    private int getSingleTaskIndex() {
        return city.transportationProgress > 0 ? 1 : 0;
    }

    private int getStandingTaskIndex() {
        int index = (int) city.TASKS.stream().filter(t -> !t.standingTask).count();
        if (index == 0 && city.transportationProgress > 0) {
            index = 1;
        }
        return index;
    }

    public static JsonArray getShipTasks(City city) {
        JsonArray taskArray = new JsonArray();
        for (Task task : city.TASKS) {
            JsonObject taskObject = new JsonObject();
            taskObject.addProperty("resource", task.resource.getName());
            taskObject.addProperty("amount", task.amount);
            taskObject.addProperty("direction", task.direction);
            taskObject.addProperty("standingTask", task.standingTask);
            taskObject.addProperty("cooldown", task.cooldown);
            taskArray.add(taskObject);
        }
        return taskArray;
    }

    public static void loadShipTasks(JsonArray shipTasks, City city) throws ClassNotFoundException {
        for (JsonElement shipTask : shipTasks) {
            new Task(shipTask.getAsJsonObject(), city).addTask(true);
        }
    }
}
