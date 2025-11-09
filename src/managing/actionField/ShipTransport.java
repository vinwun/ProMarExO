/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package managing.actionField;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import game.Area;
import game.City;
import game.Game;
import game.buildings.Building;
import game.mechanics.Task;
import managing.Drawer;
import managing.Helper;
import managing.Window;
import managing.resources.ResourceField;
import managing.resources.ResourceViewer;

public class ShipTransport extends JPanel {

    private static final int VIEWING_TASKS = 0, CREATING_TASK = 1, SELECTING_RESOURCE = 2;
    private static final BufferedImage LONG_ARROW = Drawer.loadImage("longArrow.png"),
            LONG_ARROW_PROGRESS = Drawer.loadImage("longArrowProgress.png");

    private final Window window;
    private final JButton createTask, create, cancel, changeDirection, changeTaskType;
    private final JTextField cooldownSeconds, cooldownMinutes;
    private final List<JButton> taskButtons = new ArrayList<>();

    private ResourceField resourceField;
    private ResourceViewer resourceViewer;
    private Task editingTask;
    private int scrollAmount, panel, direction = 1;
    private boolean standingTask;

    private City getCurrentCity() {
        return window.game.currentCity;
    }

    private List<Task> getCurrentCityTasks() {
        return window.game.currentCity.TASKS;
    }

    private int getCurrentCityTasksAmount() {
        return window.game.currentCity.TASKS.size();
    }

    public ShipTransport(Window window, Dimension size) {
        this.window = window;
        setSize(size);
        setLayout(null);
        setOpaque(false);
        addMouseWheelListener(e -> {
            int scrollsChange = e.getWheelRotation() * (window.controlPressed ? 10 : 1);
            if (scrollAmount > 0 || scrollAmount < getCurrentCityTasksAmount() - 8) {
                scrollAmount = scrollAmount + scrollsChange;
            }
            if (scrollAmount > getCurrentCityTasksAmount() - 8) {
                scrollAmount = getCurrentCityTasksAmount() - 8;
            }
            if (scrollAmount < 0) {
                scrollAmount = 0;
            }
        });
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                window.requestFocus();
            }
        });
        resourceField = new ResourceField(window, null, (int) (getWidth() * 0.24), (int) (getHeight() * 0.15),
                ResourceField.TEXT_FIELD, (_, e) -> {
            if (SwingUtilities.isRightMouseButton(e)) {
                resourceField.clear();
            } else {
                panel = SELECTING_RESOURCE;
                resourceViewer.setResourceFieldVisibilitiesAndSize(
                        (rf2, game) -> game.currentCity.resourcesCollected.get(rf2.getBuildingClass()) != 0);
                changeComponentVisibilities();
            }
        });
        cooldownMinutes = createCooldownTextField("0", 0.3);
        cooldownSeconds = createCooldownTextField("00", 0.5);
        create = createButton("Auftrag erstellen", 0.84, _ -> createTask());
        createTask = createButton("Auftrag erstellen", 0.2, _-> {
            if (window.game.currentCity == window.game.visitingCity) {
                return;
            }
            create.setText("Auftrag erstellen");
            direction = 1;
            standingTask = false;
            setChangeTaskTypeText();
            resourceField.clear();
            cooldownMinutes.setText("0");
            cooldownSeconds.setText("00");
            panel = CREATING_TASK;
            changeComponentVisibilities();
        });
        resourceField.setLocation((int) (getWidth() * 0.1), (int) (getHeight() * 0.4));
        resourceField.setSize(resourceField.getPreferredSize());
        add(resourceField);
        for (int i = 0; i < 8; i++) {
            JButton taskButton = new JButton();
            taskButton.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.2)));
            taskButton.setBounds((int) (getWidth() * 0.05), (int) (getHeight() * (0.3 + 0.08 * i)), (int) (getWidth() * 0.9),
                    (int) (getHeight() * 0.08));
            taskButton.setContentAreaFilled(false);
            taskButton.setFocusable(false);
            taskButton.setVisible(false);
            int i2 = i;
            taskButton.addMouseListener(new MouseAdapter() {
                public void mousePressed(MouseEvent e) {
                    handleTaskButtonClick(e, i2 + scrollAmount);
                }
            });
            add(taskButton);
            taskButtons.add(taskButton);
        }
        cancel = createButton("Abbrechen", 0.92, _ -> {
            panel--;
            if (panel == VIEWING_TASKS) {
                editingTask = null;
            }
            changeComponentVisibilities();
        });
        changeTaskType = new JButton("Einzelauftrag");
        changeTaskType.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.07)));
        changeTaskType.setBounds((int) (getWidth() * 0.4), (int) (getHeight() * 0.445), (int) (getWidth() * 0.5),
                (int) (getHeight() * 0.06));
        changeTaskType.setBackground(Color.LIGHT_GRAY);
        changeTaskType.setForeground(Color.BLACK);
        changeTaskType.setFocusable(false);
        changeTaskType.addActionListener(_ -> {
            standingTask = !standingTask;
            setChangeTaskTypeText();
            changeComponentVisibilities();
        });
        add(changeTaskType);
        changeDirection = new JButton();
        changeDirection.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.2)));
        changeDirection.setBounds((int) (getWidth() * 0.34), (int) (getHeight() * 0.25), (int) (getWidth() * 0.32),
                (int) (getHeight() * 0.06));
        changeDirection.setContentAreaFilled(false);
        changeDirection.setFocusable(false);
        changeDirection.addActionListener(_ -> direction *= -1);
        add(changeDirection);
        resourceViewer = new ResourceViewer(window, Color.GRAY, 0, (int) (getHeight() * 0.2), (int) (getHeight() * 0.7),
                ResourceField.INVISIBLE, (rf, _) -> {
            panel = CREATING_TASK;
            resourceField.setBuildingClass(rf.getBuildingClass());
            changeComponentVisibilities();
        });
        add(resourceViewer);
        changeComponentVisibilities();
    }

    private void createTask() {
        if (resourceField.getBuildingClass() == null) {
            Helper.showMessageDialog(window, "Wähle eine Ressource aus.");
            return;
        } else if (resourceField.getAmount() == 0) {
            Helper.showMessageDialog(window, "Gib an, wie viele Ressourcen geliefert werden sollen.");
            return;
        } else if (standingTask && (cooldownMinutes.getText().isEmpty() || cooldownSeconds.getText().isEmpty())) {
            Helper.showMessageDialog(window, "Gib einen gültigen Cooldown an.");
            return;
        }
        int cooldown = 0;
        if (!cooldownMinutes.getText().isEmpty()) {
            cooldown += 60 * Integer.parseInt(cooldownMinutes.getText());
        }
        if (!cooldownSeconds.getText().isEmpty()) {
            cooldown += Integer.parseInt(cooldownSeconds.getText());
        }
        if (editingTask == null) {
            new Task(resourceField.getBuildingClass(), resourceField.getAmount(), direction, standingTask, cooldown, window.game.currentCity).addTask(false);
            if (getCurrentCityTasksAmount() <= taskButtons.size()) {
                taskButtons.get(getCurrentCityTasksAmount() - 1).setVisible(true);
            }
        } else {
            cooldown = editingTask.editTask(standingTask, cooldown);
            editingTask.put(resourceField.getBuildingClass(), resourceField.getAmount(), direction, standingTask, cooldown);
        }
        panel = VIEWING_TASKS;
        editingTask = null;
        changeComponentVisibilities();
    }

    private void handleTaskButtonClick(MouseEvent e, int index) {
        if (window.game.currentCity == window.game.visitingCity)
            return;
        if (SwingUtilities.isRightMouseButton(e)) {
            if (index == 0 && getCurrentCity().transportationProgress > 0) {
                Task task = getCurrentCityTasks().get(index);
                Area payArea = task.getPayArea(window.game.currentCity);
                payArea.resources.put(task.resource, payArea.resources.get(task.resource) + task.amount);
                getCurrentCity().transportationProgress = 0;
            }
            if (scrollAmount > 0 && getCurrentCityTasksAmount() <= scrollAmount + 8) {
                scrollAmount--;
            }
            getCurrentCityTasks().remove(index);
            changeComponentVisibilities();
        } else if (SwingUtilities.isLeftMouseButton(e)) {
            if (index == 0 && getCurrentCity().transportationProgress > 0) {
                Helper.showMessageDialog(window, "Du kannst einen bereits laufenden Auftrag nicht bearbeiten.");
                return;
            }
            editingTask = getCurrentCityTasks().get(index);
            create.setText("Auftrag ändern");
            resourceField.clear();
            resourceField.setBuildingClass(editingTask.resource);
            resourceField.setAmount(editingTask.amount);
            cooldownMinutes.setText(String.valueOf(editingTask.cooldown / 60));
            direction = editingTask.direction;
            standingTask = editingTask.standingTask;
            if (editingTask.cooldown % 60 < 10) {
                cooldownSeconds.setText("0" + editingTask.cooldown % 60);
            } else {
                cooldownSeconds.setText(String.valueOf(editingTask.cooldown % 60));
            }
            setChangeTaskTypeText();
            panel = CREATING_TASK;
            changeComponentVisibilities();
        }
    }

    private void setChangeTaskTypeText() {
        if (standingTask) {
            changeTaskType.setText("Dauerauftrag");
        } else {
            changeTaskType.setText("Einzelauftrag");
        }
    }

    private JTextField createCooldownTextField(String defaultText, double x) {
        JTextField textField = new JTextField(defaultText);
        textField.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.1)));
        textField.setBounds((int) (getWidth() * x), (int) (getHeight() * 0.67), (int) (getWidth() * 0.15),
                (int) (getHeight() * 0.06));
        textField.setHorizontalAlignment(JTextField.CENTER);
        textField.setBackground(Color.LIGHT_GRAY);
        textField.setForeground(Color.BLACK);
        textField.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent evt) {
                if (textField.getText().equals(defaultText)) {
                    textField.setText("");
                }
            }

            public void focusLost(FocusEvent e) {
                if (textField.getText().isEmpty()) {
                    textField.setText(defaultText);
                }
                if (Helper.isNumber(textField.getText()) && Integer.parseInt(textField.getText()) < 10) {
                    if (defaultText.equals("00")) {
                        textField.setText("0" + Integer.parseInt(textField.getText()));
                    } else {
                        textField.setText(String.valueOf(Integer.parseInt(textField.getText())));
                    }
                }
            }
        });
        textField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void changedUpdate(DocumentEvent e) {
                checkForTooBigNumber();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                checkForTooBigNumber();
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                checkForTooBigNumber();
            }

            public void checkForTooBigNumber() {
                if (!textField.getText().isEmpty()) {
                    int amount;
                    try {
                        amount = Integer.parseInt(textField.getText());
                    } catch (Exception e) {
                        setTextAfterTime("");
                        return;
                    }
                    if ((amount == 0 && textField.getText().length() > 2) || amount < 0) {
                        setTextAfterTime(defaultText);
                    } else if (amount > 59) {
                        setTextAfterTime("59");
                    }
                }
            }

            private void setTextAfterTime(String text) {
                new Thread(() -> {
                    Helper.sleep(10);
                    textField.getDocument().removeDocumentListener(this);
                    textField.setText(text);
                    textField.getDocument().addDocumentListener(this);
                }).start();
            }
        });
        textField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    window.requestFocus();
                }
            }
        });
        add(textField);
        return textField;
    }

    private JButton createButton(String text, double y, ActionListener l) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.07)));
        btn.setBounds((int) (getWidth() * 0.15), (int) (getHeight() * y), (int) (getWidth() * 0.7),
                (int) (getHeight() * 0.06));
        btn.setForeground(Color.BLACK);
        btn.setBackground(Color.DARK_GRAY.brighter());
        btn.setFocusable(false);
        btn.addActionListener(l);
        add(btn);
        return btn;
    }

    private void changeComponentVisibilities() {
        setTaskButtonVisibilities(false);
        createTask.setVisible(panel == VIEWING_TASKS);
        create.setVisible(panel == CREATING_TASK);
        cancel.setVisible(panel == CREATING_TASK || panel == SELECTING_RESOURCE);
        changeTaskType.setVisible(panel == CREATING_TASK);
        changeDirection.setVisible(panel == CREATING_TASK);
        cooldownMinutes.setVisible(panel == CREATING_TASK && standingTask);
        cooldownSeconds.setVisible(panel == CREATING_TASK && standingTask);
        resourceField.setVisible(panel == CREATING_TASK);
        resourceViewer.setVisible(panel == SELECTING_RESOURCE);
        window.requestFocus();
    }

    public void setTaskButtonVisibilities(boolean resetScrollAmount) {
        for (int i = 0; i < taskButtons.size(); i++) {
            taskButtons.get(i).setVisible(panel == VIEWING_TASKS && getCurrentCityTasksAmount() > i);
        }
        if (resetScrollAmount) {
            scrollAmount = 0;
        }
    }

    public void transport() {
        City currentCity = window.game.currentCity;
        for (Task task : getCurrentCityTasks()) {
            if (task.standingTask && task.currentCooldown > 0) {
                task.currentCooldown--;
            }
        }
        if (getCurrentCityTasks().isEmpty() || (getCurrentCityTasks().getFirst().standingTask && getCurrentCityTasks().getFirst().currentCooldown != 0)
                || currentCity.getTotalShipTransport() == 0)
            return;
        if (getCurrentCity().transportationProgress == 0 && !startFirstPossibleTask()) {
            return;
        }
        Task task = getCurrentCityTasks().getFirst();
        getCurrentCity().transportationProgress += getTransportationSpeed(task.amount) * currentCity.getTotalShipTransport();
        if (getCurrentCity().transportationProgress >= 100) {
            getCurrentCity().transportationProgress = 0;
            // get resources
            Area earnArea = task.getEarnArea(currentCity);
            earnArea.resources.put(task.resource, earnArea.resources.get(task.resource) + task.amount);
            task.removeTask();
            changeComponentVisibilities();
        }
    }

    // returns whether a task was started
    private boolean startFirstPossibleTask() {
        for (Task task : getCurrentCityTasks()) {
            Area payArea = task.getPayArea(window.game.currentCity);
            if (payArea.resources.get(task.resource) >= task.amount && task != editingTask) {
                if (task.standingTask && task.currentCooldown != 0) {
                    return false;// there is no task with resources available and without cooldown
                } else {
                    // put task to process to index 0
                    getCurrentCityTasks().remove(task);
                    getCurrentCityTasks().addFirst(task);
                    // pay resources
                    payArea.resources.put(task.resource, payArea.resources.get(task.resource) - task.amount);
                    return true;
                }
            }
        }
        return false;
    }

    private double getTimeSave(int amount) {
        return Helper.round(100 - 100 / getTransportationSpeed(amount) / amount, 1);
    }

    private double getTransportationSpeed(int amount) {
        return (1 + Math.sqrt(amount - 1) / 30) / amount;
    }

    public void setEnchantRuneEnabledByPredicate(Game game) {
        createTask.setEnabled(game.currentCity != game.visitingCity);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.BLACK);
        g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.1)));
        Drawer.drawStringInMiddleOf(g, "Schiffe", getWidth() * 0.5, getHeight() * 0.13);
        if (panel == VIEWING_TASKS) {
            g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.05)));
            Drawer.drawStringInMiddleOf(g, "Warentransport: "
                            + Helper.toRoundedString(window.game.currentCity.getTotalShipTransport(), 1) + " Güter / min",
                    getWidth() * 0.5, getHeight() * 0.16);
            for (int i = 0; i < taskButtons.size() && taskButtons.get(i).isVisible()
                    && getCurrentCityTasksAmount() > i + scrollAmount; i++) {
                Task task = getCurrentCityTasks().get(i + scrollAmount);
                double resourcePosition = 0.47;
                if (task.standingTask) {
                    resourcePosition = 0.35;
                    if (task.currentCooldown > 0) {
                        g.setColor(new Color(200, 0, 0));
                    }
                    g.drawString(Helper.getTimeString(task.cooldown), (int) (getWidth() * (resourcePosition + 0.14)),
                            (int) (getHeight() * (0.335 + i * 0.08)));
                    g.setColor(Color.BLACK);
                    Drawer.drawStringRight(g, "/ ", (int) (getWidth() * (resourcePosition + 0.14)),
                            (int) (getHeight() * (0.335 + i * 0.08)));
                }
                if (task.getPayArea(window.game.currentCity).resources.get(task.resource) < task.amount &&
                        (i + scrollAmount != 0 || getCurrentCity().transportationProgress == 0)) {
                    g.setColor(new Color(255, 0, 0));
                }
                Drawer.drawStringRight(g, String.valueOf(task.amount), getWidth() * resourcePosition,
                        getHeight() * (0.335 + i * 0.08));
                Drawer.drawProportionalBuilding(g, Building.createOf(task.resource), (int) (getWidth() * (resourcePosition + 0.01)),
                        (int) (getHeight() * (0.305 + i * 0.08)), (int) (getWidth() * 0.1), (int) (getHeight() * 0.037));
                g.drawImage(LONG_ARROW, (int) (getWidth() * 0.26), (int) (getHeight() * (0.335 + i * 0.08)),
                        (int) (getWidth() * 0.48), (int) (getHeight() * 0.02), null);
                double progress = getCurrentCity().transportationProgress / 100;
                if (i == 0 && scrollAmount == 0 && getCurrentCity().transportationProgress > 0
                        && (int) (LONG_ARROW_PROGRESS.getWidth() * progress) > 0) {
                    BufferedImage progressPart = LONG_ARROW_PROGRESS.getSubimage(0, 0,
                            (int) (LONG_ARROW_PROGRESS.getWidth() * progress), LONG_ARROW_PROGRESS.getHeight());
                    g.drawImage(progressPart, (int) (getWidth() * 0.26), (int) (getHeight() * (0.335 + i * 0.08)),
                            (int) (getWidth() * 0.48 * progress), (int) (getHeight() * 0.02), null);
                }
                g.drawImage(Drawer.CITY, (int) (getWidth() * (0.4 - task.direction * 0.345)),
                        (int) (getHeight() * (0.315 + i * 0.08)), (int) (getWidth() * 0.2), (int) (getHeight() * 0.053), null);
                g.drawImage(Drawer.JUNGLE, (int) (getWidth() * (0.4 + task.direction * 0.345)),
                        (int) (getHeight() * (0.31 + i * 0.08)), (int) (getWidth() * 0.2), (int) (getHeight() * 0.067), null);
                g.setColor(Color.BLACK);
                g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.05)));
                Drawer.drawStringInMiddleOf(g, task.standingTask ? "Dauerauftrag" : "Einzelauftrag", getWidth() * 0.5,
                        getHeight() * (0.373 + i * 0.08));
            }
            if (scrollAmount < getCurrentCityTasksAmount() - 8) {
                g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.15)));
                Drawer.drawStringInMiddleOf(g, "...", getWidth() * 0.5, getHeight() * 0.97);
            }
        } else if (panel == CREATING_TASK) {
            g.setColor(Color.LIGHT_GRAY);
            g.fillRect(changeDirection.getX(), changeDirection.getY(), changeDirection.getWidth(),
                    changeDirection.getHeight());
            g.setColor(Color.BLACK);
            g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.2)));
            g.drawString("⟶", (int) (getWidth() * 0.35), (int) (getHeight() * 0.313));
            g.drawImage(Drawer.CITY, (int) (getWidth() * (0.35 - direction * 0.32)), (int) (getHeight() * 0.23),
                    (int) (getWidth() * 0.3), (int) (getHeight() * 0.08), null);
            g.drawImage(Drawer.JUNGLE, (int) (getWidth() * (0.35 + direction * 0.32)), (int) (getHeight() * 0.23),
                    (int) (getWidth() * 0.3), (int) (getHeight() * 0.1), null);
            g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.06)));
            g.drawString("Ressource:", (int) (getWidth() * 0.06), (int) (getHeight() * 0.38));
            if (standingTask) {
                g.drawString("Cooldown:", (int) (getWidth() * 0.32), (int) (getHeight() * 0.65));
                g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.09)));
                g.drawString(":", (int) (getWidth() * 0.46), (int) (getHeight() * 0.72));
                g.drawString("min", (int) (getWidth() * 0.66), (int) (getHeight() * 0.72));
            }
            if (resourceField.getAmount() > 0) {
                g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.06)));
                Drawer.drawStringInMiddleOf(g, "Zeitersparnis: " + getTimeSave(resourceField.getAmount()) + "%",
                        getWidth() * 0.5, getHeight() * 0.6);
            }
        } else if (panel == SELECTING_RESOURCE) {
            g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.05)));
            Drawer.drawStringInMiddleOf(g, "Ressource auswählen", getWidth() * 0.5, getHeight() * 0.18);
        }
    }
}
