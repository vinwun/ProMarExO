/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package managing;

import java.awt.AWTEvent;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.MouseInfo;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.AWTEventListener;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Timer;
import java.util.TimerTask;
import java.util.function.BiConsumer;

import javax.swing.FocusManager;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;

import game.Area;
import game.City;
import game.Field;
import game.Game;
import game.buildings.Building;
import game.buildings.general.Warehouse;
import game.buildings.general.paths.Path;
import game.buildings.military.UnitBuilding;
import game.buildings.mystical.Runestone1;
import game.buildings.obstacles.Obstacle;
import game.buildings.resource.IronIngot;
import game.buildings.resource.Ship;
import game.buildings.resource.Stone;
import game.mechanics.Rune;
import managing.dialogs.UpdateDialog;
import saving.ConnectTask;
import saving.GameSaving;
import managing.actionField.BuildingBar;
import managing.actionField.Campaign;
import managing.actionField.CardOpenButton;
import managing.actionField.CardOpenIconButton;
import managing.actionField.Leaderboards;
import managing.actionField.Messaging;
import managing.actionField.Resources;
import managing.actionField.Runes;
import managing.actionField.Scenarios;
import managing.actionField.ShipTransport;
import managing.actionField.Trading;
import managing.runes.RuneField;

public class Window extends JFrame {

    public Game game;
    public BuildingBar buildingBar;
    public Resources resources;
    public Runes runes;
    public Campaign campaign;
    public Trading trading;
    public Messaging messaging;
    public Leaderboards leaderboards;
    public Scenarios scenarios;
    public ShipTransport shipTransport;
    public CardOpenButton openBuildingBar, openResourceBar, openRunes, openCampaign;
    public CardOpenIconButton openTrading, openMessaging, openLeaderboards, openScenarios, openShipTransport;
    public Building openedBuilding;
    public int buildingBarScrollAmount, campaignScrollAmount, drawJungleUnlockMessageTime, mouseX, mouseY;
    public JToggleButton destroyBuilding, copyBuilding;
    public JPanel gameField, actionField, buildingInfoBar;
    public Class<? extends Building> buildingDestroyedWithShift;
    public boolean shiftPressed, controlPressed;
    public long lastMousePress = System.currentTimeMillis();
    public Point lastMousePressPos;
    public Controls controls;
    public MusicSettings musicSettings;
    public JPanel openedCard, openedMainCard;
    public JLabel uppestLabel;
    public JButton openOwnCity;
    protected String lastMainCard = "BUILDING_BAR";
    protected JButton continuePlaying, openControls, openMusicSettings, exitGame, openNews, updateGame,
            manualProduction, showWarehouse;
    private int windowDeactivatedTime, windowAfkTime;
    private boolean inPauseMenu, unbreakableBuildingMessageOpened;
    private JButton changeBuildingSupplyStatus, chooseBuildingRune;
    private RuneField openedBuildingRuneField;
    private JButton destroyObstacle;

    private final Drawer drawer;
    private final JPanel continuePlayingFog;

    public Window(Game game) {
        setTitle("ProMarExO");
        setSize(Toolkit.getDefaultToolkit().getScreenSize());
        setLocationRelativeTo(null);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        addKeyListener(new KeyHandler());
        GraphicsEnvironment env = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice gd = env.getDefaultScreenDevice();
        if (gd.isFullScreenSupported()) {
            setUndecorated(true);
        }
        setResizable(false);
        uppestLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g = (Graphics2D) graphics;
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (game != null && game.getBuildingToPlace() != null && !Tutorial.isActive()) {
                    Area area = game.getCurrentArea();
                    game.getBuildingToPlace().drawPartlyTransparent(g, area.zoom, area.xIncrease + game.buildingToPlaceX,
                            area.yIncrease + game.buildingToPlaceY);
                }
                if (!Tutorial.isActive()) {
                    Helper.drawScreenshotText(g, this);
                }
            }
        };
        uppestLabel.setSize(getWidth(), getHeight());
        add(uppestLabel);
        this.game = game;
        Point mousePos = MouseInfo.getPointerInfo().getLocation();
        mouseX = mousePos.x;
        mouseY = mousePos.y;
        openOwnCity = new JButton("zurück");
        openOwnCity.setBounds((int) (getWidth() * 0.2), (int) (getHeight() * 0.9), (int) (getWidth() * 0.3),
                (int) (getHeight() * 0.07));
        openOwnCity.setBorder(null);
        openOwnCity.setFont(new Font("Arial", Font.BOLD, (int) (getWidth() * 0.02)));
        openOwnCity.setFocusable(false);
        openOwnCity.setBackground(Color.BLACK);
        openOwnCity.setForeground(Color.WHITE);
        openOwnCity.setVisible(false);
        openOwnCity.addActionListener(_ -> openOwnCity());
        add(openOwnCity);
        openControls = new JButton("Steuerung");
        openControls.setBounds((int) (getWidth() * 0.35), (int) (getHeight() * 0.37), (int) (getWidth() * 0.3),
                (int) (getHeight() * 0.07));
        openControls.setBorder(null);
        openControls.setFont(new Font("Arial", Font.BOLD, (int) (getWidth() * 0.02)));
        openControls.setFocusable(false);
        openControls.setBackground(Color.BLACK);
        openControls.setForeground(Color.WHITE);
        openControls.setVisible(false);
        openControls.addActionListener(_ -> {
            new Thread(() -> {
                Helper.sleep(20);
                controls.requestFocus();
            }).start();
            controls.setVisible(true);
        });
        controls = new Controls(this);
        add(openControls);
        openMusicSettings = new JButton("Musik & Sounds");
        openMusicSettings.setBounds((int) (getWidth() * 0.35), (int) (getHeight() * 0.45), (int) (getWidth() * 0.3),
                (int) (getHeight() * 0.07));
        openMusicSettings.setBorder(null);
        openMusicSettings.setFont(new Font("Arial", Font.BOLD, (int) (getWidth() * 0.02)));
        openMusicSettings.setFocusable(false);
        openMusicSettings.setBackground(Color.BLACK);
        openMusicSettings.setForeground(Color.WHITE);
        openMusicSettings.setVisible(false);
        openMusicSettings.addActionListener(_ -> musicSettings.setVisible(true));
        musicSettings = new MusicSettings(this);
        add(openMusicSettings);
        exitGame = new JButton("Spiel beenden");
        exitGame.setBounds((int) (getWidth() * 0.35), (int) (getHeight() * 0.53), (int) (getWidth() * 0.3),
                (int) (getHeight() * 0.07));
        exitGame.setBorder(null);
        exitGame.setFont(new Font("Arial", Font.BOLD, (int) (getWidth() * 0.02)));
        exitGame.setFocusable(false);
        exitGame.setBackground(Color.BLACK);
        exitGame.setForeground(Color.WHITE);
        exitGame.setVisible(false);
        exitGame.addActionListener(_ -> game.gameSaving.saveAndExit(true));
        add(exitGame);
        openNews = new JButton("News öffnen");
        openNews.setBounds((int) (getWidth() * 0.38), (int) (getHeight() * 0.61), (int) (getWidth() * 0.24),
                (int) (getHeight() * 0.06));
        openNews.setBorder(null);
        openNews.setFont(new Font("Arial", Font.BOLD, (int) (getWidth() * 0.02)));
        openNews.setFocusable(false);
        openNews.setBackground(Color.BLACK);
        openNews.setForeground(Color.WHITE);
        openNews.setVisible(false);
        openNews.addActionListener(_ -> Helper.openNews());
        add(openNews);
        updateGame = new JButton("Programm-Update");
        updateGame.setBounds((int) (getWidth() * 0.38), (int) (getHeight() * 0.68), (int) (getWidth() * 0.24),
                (int) (getHeight() * 0.06));
        updateGame.setBorder(null);
        updateGame.setFont(new Font("Arial", Font.BOLD, (int) (getWidth() * 0.02)));
        updateGame.setFocusable(false);
        updateGame.setBackground(Color.BLACK);
        updateGame.setForeground(Color.WHITE);
        updateGame.setVisible(false);
        updateGame.addActionListener(_ -> {
            new Thread(() -> game.gameSaving.save(false, false)).start();
            new UpdateDialog(this);
        });
        add(updateGame);
        continuePlayingFog = new JPanel();
        continuePlayingFog.setSize(getWidth(), getHeight());
        continuePlayingFog.setVisible(false);
        add(continuePlayingFog);
        continuePlaying = new JButton();
        continuePlaying.setBounds(0, 0, getWidth(), getHeight());
        continuePlaying.setBorder(null);
        continuePlaying.setContentAreaFilled(false);
        continuePlaying.setFocusable(false);
        continuePlaying.setVisible(false);
        continuePlaying.addActionListener(_ -> changePauseMenuVisibility());
        add(continuePlaying);
        gameField = new JPanel();
        gameField.setBounds(0, 0, (int) (getWidth() * 0.7), getHeight());
        gameField.setLayout(null);
        gameField.setOpaque(false);
        destroyBuilding = new JToggleButton();
        SwingUtilities.invokeLater(() ->
                destroyBuilding.setIcon(new ImageIcon(Drawer.loadImage("destroyBuilding.png")
                        .getScaledInstance((int) (gameField.getWidth() * 0.07), (int) (gameField.getWidth() * 0.07), Image.SCALE_SMOOTH))));
        destroyBuilding.setSize((int) (gameField.getWidth() * 0.07), (int) (gameField.getWidth() * 0.07));
        destroyBuilding.setFocusable(false);
        destroyBuilding.setBackground(Color.GRAY);
        destroyBuilding.addActionListener(_ -> {
            if (game.gameSaving.isRealPlayerAccount() && !Tutorial.destroyBuildingDone) {
                Tutorial.destroyBuilding.start();
            }
            game.setBuildingToPlace(null);
            copyBuilding.setSelected(false);
        });
        gameField.add(destroyBuilding);
        copyBuilding = new JToggleButton();
        SwingUtilities.invokeLater(() -> copyBuilding.setIcon(new ImageIcon(Drawer.loadImage("copyBuilding.png")
                .getScaledInstance((int) (gameField.getWidth() * 0.07), (int) (gameField.getWidth() * 0.07), Image.SCALE_SMOOTH))));
        copyBuilding.setLocation((int) (gameField.getWidth() * 0.07), 0);
        copyBuilding.setSize((int) (gameField.getWidth() * 0.07), (int) (gameField.getWidth() * 0.07));
        copyBuilding.setFocusable(false);
        copyBuilding.setBackground(Color.GRAY);
        copyBuilding.addActionListener(_ -> {
            if (game.gameSaving.isRealPlayerAccount() && !Tutorial.copyBuildingDone) {
                Tutorial.copyBuilding.start();
            }
            game.setBuildingToPlace(null);
            destroyBuilding.setSelected(false);
        });
        gameField.add(copyBuilding);
        add(gameField);
        addActionField();
        buildingBar.chooseBuildableBuildings();
        openBuildingBar.setVisible(false);
        addListeners();
        drawer = new Drawer(this);
        drawer.setSize(getWidth(), getHeight());
        add(drawer);
        startRepaintLoop();
        drawer.refreshGame();
        game.setWindow(this);
        campaign.updateSliders();
    }

    private void addActionField() {
        actionField = new JPanel();
        actionField.setBounds(gameField.getWidth(), 0, getWidth() - gameField.getWidth(), getHeight());
        actionField.setLayout(new CardLayout());
        actionField.setOpaque(false);
        // cards
        buildingBar = new BuildingBar(this, actionField.getSize());
        openedMainCard = openedCard = buildingBar;
        actionField.add(buildingBar, "BUILDING_BAR");
        resources = new Resources(this, actionField.getSize());
        actionField.add(resources, "RESOURCE_BAR");
        runes = new Runes(this, actionField.getSize());
        actionField.add(runes, "RUNES");
        campaign = new Campaign(this, actionField.getSize());
        actionField.add(campaign, "CAMPAIGN");
        trading = new Trading(this, actionField.getSize());
        actionField.add(trading, "TRADING");
        messaging = new Messaging(this, actionField.getSize());
        actionField.add(messaging, "MESSAGING");
        leaderboards = new Leaderboards(this, actionField.getSize());
        actionField.add(leaderboards, "LEADERBOARDS");
        scenarios = new Scenarios(this, actionField.getSize());
        actionField.add(scenarios, "SCENARIOS");
        shipTransport = new ShipTransport(this, actionField.getSize());
        actionField.add(shipTransport, "SHIP_TRANSPORT");
        // card changer
        ActionListener windowChangeListener = e -> openCard((JButton) e.getSource());
        openBuildingBar = new CardOpenButton("Bau-Menü", actionField, 0.1, 0.005, windowChangeListener,
                game -> game.currentCity != game.visitingCity);
        openResourceBar = new CardOpenButton("Lagerhaus", actionField, 0.1, 0.038, windowChangeListener, _ -> true);
        openRunes = new CardOpenButton("Runen", actionField, 0.55, 0.005, windowChangeListener,
                game -> !game.currentCity.runes.isEmpty() || game.currentCity.resourcesCollected.get(Runestone1.class) != 0);
        openCampaign = new CardOpenButton("Kampagne", actionField, 0.55, 0.038, windowChangeListener,
                game -> game.isCurrentlyInIndustry() && game.currentCity != game.visitingCity);
        openTrading = new CardOpenIconButton("trading.png", this, windowChangeListener,
                game -> game.currentCity.resourcesCollected.get(Stone.class) != 0 && game.gameSaving.isRealPlayerAccount()
                        && game.currentCity == game.mainCity);
        openMessaging = new CardOpenIconButton("messaging.png", this, windowChangeListener,
                game -> game.currentCity.resourcesCollected.get(Stone.class) != 0 && !game.gameSaving.isUnsavedAccount()
                        && game.currentCity != game.visitingCity);
        openLeaderboards = new CardOpenIconButton("leaderboards.png", this, windowChangeListener,
                game -> game.gameSaving.isAdminAccount() || game.mainCity.wave >= 1);
        openScenarios = new CardOpenIconButton("scenarios.png", this, windowChangeListener,
                game -> (game.gameSaving.isAdminAccount() || game.mainCity.wave >= 10)
                        && game.currentCity != game.visitingCity);
        openShipTransport = new CardOpenIconButton("shipTransport.png", this, windowChangeListener,
                game -> game.currentCity.isJungleUnlocked());
        setCardOpenIconButtonLocations();
        buildingBar.add(openBuildingBar);
        buildingBar.add(openResourceBar);
        buildingBar.add(openRunes);
        buildingBar.add(openCampaign);
        gameField.add(openTrading);
        gameField.add(openMessaging);
        gameField.add(openLeaderboards);
        gameField.add(openScenarios);
        gameField.add(openShipTransport);
        // buildingInfoBar
        changeBuildingSupplyStatus = new JButton("Nicht beliefern");
        changeBuildingSupplyStatus.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.04)));
        changeBuildingSupplyStatus.setBounds((int) (actionField.getWidth() * 0.05), (int) (actionField.getHeight() * 0.34),
                (int) (actionField.getWidth() * 0.38), (int) (actionField.getHeight() * 0.05));
        changeBuildingSupplyStatus.setForeground(Color.BLACK);
        changeBuildingSupplyStatus.setBackground(Color.DARK_GRAY.brighter());
        changeBuildingSupplyStatus.setFocusable(false);
        changeBuildingSupplyStatus.addActionListener(_ -> {
            if (game.currentCity != game.visitingCity) {
                if (shiftPressed) {
                    boolean supply = !openedBuilding.isSupplied();
                    for (Building building : game.getCurrentArea().buildings) {
                        if (building.getClass() == openedBuilding.getClass()) {
                            building.setSupplied(supply);
                        }
                    }
                    changeBuildingSupplyStatus.setText(supply ? "Nicht beliefern" : "Wieder beliefern");
                } else {
                    openedBuilding.setSupplied(!openedBuilding.isSupplied());
                    changeBuildingSupplyStatus.setText(openedBuilding.isSupplied() ? "Nicht beliefern" : "Wieder beliefern");
                }
            }
        });
        chooseBuildingRune = new JButton("Keine Rune ausgewählt");
        chooseBuildingRune.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.05)));
        chooseBuildingRune.setBounds((int) (actionField.getWidth() * 0.05), (int) (actionField.getHeight() * 0.88),
                (int) (actionField.getWidth() * 0.9), (int) (actionField.getHeight() * 0.08));
        chooseBuildingRune.setForeground(Color.BLACK);
        chooseBuildingRune.setContentAreaFilled(false);
        chooseBuildingRune.setFocusable(false);
        chooseBuildingRune.addActionListener(_ -> {
            Building openedBuildingSave = openedBuilding;
            openCard(openRunes);
            openedBuilding = openedBuildingSave;
        });
        destroyObstacle = new JButton();
        destroyObstacle.setBounds((int) (actionField.getWidth() * 0.1), (int) (actionField.getHeight() * 0.5),
                (int) (actionField.getWidth() * 0.8), (int) (actionField.getHeight() * 0.15));
        destroyObstacle.setFocusPainted(false);
        destroyObstacle.setContentAreaFilled(false);
        destroyObstacle.setFocusable(false);
        destroyObstacle.setOpaque(false);
        destroyObstacle.addActionListener(_ -> ((Obstacle) openedBuilding).destroy());
        buildingInfoBar = new JPanel();
        buildingInfoBar.setSize(actionField.getSize());
        buildingInfoBar.setLayout(null);
        buildingInfoBar.setOpaque(false);
        buildingInfoBar.add(changeBuildingSupplyStatus);
        buildingInfoBar.add(chooseBuildingRune);
        buildingInfoBar.add(destroyObstacle);
        showWarehouse = new JButton("Ressourcen anzeigen");
        showWarehouse.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.05)));
        showWarehouse.setBounds((int) (actionField.getWidth() * 0.2), (int) (actionField.getHeight() * 0.23),
                (int) (actionField.getWidth() * 0.6), (int) (actionField.getHeight() * 0.07));
        showWarehouse.setForeground(Color.BLACK);
        showWarehouse.setBackground(Color.DARK_GRAY.brighter());
        showWarehouse.setFocusable(false);
        showWarehouse.addActionListener(_ -> openCard(openResourceBar));
        buildingInfoBar.add(showWarehouse);
        manualProduction = new JButton();
        manualProduction.setBounds((int) (actionField.getWidth() * 0.4), (int) (actionField.getHeight() * 0.32),
                (int) (actionField.getWidth() * 0.2), (int) (actionField.getHeight() * 0.1));
        manualProduction.setFocusable(false);
        manualProduction.setContentAreaFilled(false);
        manualProduction.addActionListener(_ -> {
            if (game.currentCity != game.visitingCity) {
                if (openedBuilding instanceof UnitBuilding) {
                    ((UnitBuilding) openedBuilding).trainUnit();
                } else if (openedBuilding instanceof Ship) {
                    ((Ship) openedBuilding).produceShip();
                }
            }
        });
        buildingInfoBar.add(manualProduction);
        actionField.add(buildingInfoBar, "BUILDING_INFO_BAR");
        add(actionField);
    }

    public void setCardOpenIconButtonLocations() {
        double x = 0.65;
        CardOpenIconButton[] cardOpenIconButtons = { openTrading, openMessaging, openLeaderboards, openScenarios,
                openShipTransport };
        for (CardOpenIconButton cardOpenIconButton : cardOpenIconButtons) {
            if (cardOpenIconButton != null && cardOpenIconButton.isVisible()) {
                cardOpenIconButton.setLocation((int) (getWidth() * x), (int) (getHeight() * 0.02));
                x -= 0.05;
            }
        }
    }

    public void openCard(JButton button) {
        openBuildingBar.setVisible(true);
        openResourceBar.setVisible(true);
        openRunes.setVisible(true);
        openCampaign.setVisible(true);
        openTrading.setEnabled(true);
        openMessaging.setEnabled(true);
        openLeaderboards.setEnabled(true);
        openScenarios.setEnabled(true);
        openShipTransport.setEnabled(true);
        if (button == openBuildingBar) {
            lastMainCard = "BUILDING_BAR";
            openedCard = buildingBar;
            buildingBar.startUnitTutorialIfPossible();
        } else if (button == openResourceBar) {
            lastMainCard = "RESOURCE_BAR";
            openedCard = resources;
        } else if (button == openRunes) {
            runes.runeViewer.sort();
            runes.add(runes.runeViewer);
            lastMainCard = "RUNES";
            openedCard = runes;
        } else if (button == openCampaign) {
            lastMainCard = "CAMPAIGN";
            openedCard = campaign;
        } else if (button == openTrading) {
            lastMainCard = "TRADING";
            openedCard = trading;
        } else if (button == openMessaging) {
            lastMainCard = "MESSAGING";
            openedCard = messaging;
        } else if (button == openLeaderboards) {
            lastMainCard = "LEADERBOARDS";
            openedCard = leaderboards;
            if (!ConnectTask.isPlayingOnline()) {
                leaderboards.setActionButtonVisibilities();
            }
        } else if (button == openScenarios) {
            lastMainCard = "SCENARIOS";
            openedCard = scenarios;
        } else if (button == openShipTransport) {
            lastMainCard = "SHIP_TRANSPORT";
            openedCard = shipTransport;
        }
        if (button instanceof CardOpenButton) {
            button.setVisible(false);
        } else if (button instanceof CardOpenIconButton) {
            button.setEnabled(false);
        }
        openedCard.add(openBuildingBar);
        openedCard.add(openResourceBar);
        openedCard.add(openRunes);
        openedCard.add(openCampaign);
        openedBuilding = null;
        openedMainCard = openedCard;
        showLastMainCard();
    }

    private void reloadArea() {
        updateRuneUpgradeabilities();
        buildingBar.setBuildingTypeChooserVisibilitiesAndLocation();
        if (openedCard == buildingInfoBar) {
            closeBuilding();
        }
        resources.setResourceFieldVisibilitiesAndSize();
        buildingBar.chooseBuildableBuildings();
        buildingBarScrollAmount = 0;
    }

    private void addListeners() {
        addMouseWheelListener((e) -> {
            e.consume();
            windowAfkTime = 0;
            Point mousePos = MouseInfo.getPointerInfo().getLocation();
            if (mousePos.getX() < actionField.getX() && !Tutorial.isActive()) {
                game.getCurrentArea().processMouseWheelEvent(e, mousePos);
            } else {
                if (buildingBar.isShowing()) {
                    int newScrollAmount = buildingBarScrollAmount + e.getWheelRotation();
                    if (newScrollAmount >= 0 && newScrollAmount <= buildingBar.getBuildableBuildingAmount() - 8) {
                        buildingBarScrollAmount = newScrollAmount;
                    }
                } else if (campaign.isShowing()) {
                    int newScrollAmount = campaignScrollAmount + e.getWheelRotation();
                    if (newScrollAmount >= 0 && newScrollAmount <= campaign.sliders.size() - 8) {
                        campaignScrollAmount = newScrollAmount;
                        campaign.changeSliderVisibility();
                    }
                }
            }
        });
        Toolkit.getDefaultToolkit().addAWTEventListener(new AWTEventListener() {
            boolean mousePressedInActionField;

            public void eventDispatched(AWTEvent awtEvent) {
                windowAfkTime = 0;
                if (awtEvent instanceof MouseEvent e && game != null) {
                    boolean leftButton = SwingUtilities.isLeftMouseButton(e);
                    if (e.getID() == MouseEvent.MOUSE_DRAGGED) {
                        if (leftButton && !shiftPressed && !inPauseMenu && !trading.isTrading() && !mousePressedInActionField
                                && !Tutorial.isActive()) {
                            game.getCurrentArea().dragMouse(e.getXOnScreen() - mouseX, e.getYOnScreen() - mouseY);
                        }
                    } else if (e.getID() == MouseEvent.MOUSE_PRESSED) {
                        mousePressedInActionField = mouseX >= gameField.getWidth();
                        lastMousePress = System.currentTimeMillis();
                        lastMousePressPos = MouseInfo.getPointerInfo().getLocation();
                    } else if (e.getID() == MouseEvent.MOUSE_RELEASED) {
                        if (isRealMouseClick() && (!Tutorial.isActive() || game.getBuildingToPlace() == null)) {
                            if (SwingUtilities.isRightMouseButton(e)) {
                                game.setBuildingToPlace(null);
                                destroyBuilding.setSelected(false);
                                copyBuilding.setSelected(false);
                            }
                        }
                    }
                    if (e.getID() == MouseEvent.MOUSE_DRAGGED || e.getID() == MouseEvent.MOUSE_PRESSED) {
                        if (!trading.isTrading() && leftButton && shiftPressed && !inPauseMenu && !Tutorial.isActive()) {
                            performLeftClick();
                        }
                    }
                    mouseX = e.getXOnScreen();
                    mouseY = e.getYOnScreen();
                }
            }
        }, AWTEvent.MOUSE_MOTION_EVENT_MASK + AWTEvent.MOUSE_EVENT_MASK);
        addMouseListener(new MouseAdapter() {
            // default mouse adapter so building doesnt get placed when mouse over button
            @Override
            public void mouseReleased(MouseEvent e) {
                if (isRealMouseClick() || (shiftPressed && !Tutorial.isActive())) {
                    if (SwingUtilities.isLeftMouseButton(e)) {
                        performLeftClick();
                    }
                }
                buildingDestroyedWithShift = null;
                runes.runeViewer.removeFocus();
            }
        });
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent windowEvent) {
                Helper.exit(1);
            }
        });
    }

    private boolean isRealMouseClick() {
        return System.currentTimeMillis() - lastMousePress < 130 || (System.currentTimeMillis() - lastMousePress < 300
                && lastMousePressPos.distance(MouseInfo.getPointerInfo().getLocation()) < (getWidth() + getHeight()) * 0.01);
    }

    protected void performLeftClick() {
        if (MouseInfo.getPointerInfo().getLocation().x > getWidth() * 0.7) {
            return;
        }
        if (game.getBuildingToPlace() != null) {
            game.placeBuildingToPlace(shiftPressed);
        } else {
            Field field = game.getCurrentArea().getFieldAtMouseCoords();
            if (field != null) {
                if (field.hasBuilding()) {
                    Building selectedBuilding = field.getBuilding();
                    if (destroyBuilding.isSelected()) {
                        if (!selectedBuilding.canBeBroken() && game.isCurrentlyInIndustry()) {
                            if (!unbreakableBuildingMessageOpened) {
                                unbreakableBuildingMessageOpened = true;
                                Helper.showMessageDialog(this,
                                        (selectedBuilding instanceof Path ? "Straße" : "Lagerhaus") + " aktuell nicht abreißbar");
                                shiftPressed = false;
                                unbreakableBuildingMessageOpened = false;
                            }
                            return;
                        }
                        if ((buildingDestroyedWithShift == null || buildingDestroyedWithShift == selectedBuilding.getClass())
                                && !selectedBuilding.isOnFire() && !(selectedBuilding instanceof Obstacle)) {
                            buildingDestroyedWithShift = selectedBuilding.getClass();
                            game.getCurrentArea().buildings.remove(selectedBuilding);
                            selectedBuilding.remove();
                        }
                    } else if (copyBuilding.isSelected()) {
                        if (buildingBar.canBeBuiltMoreOften(selectedBuilding.getClass())) {
                            buildingBar.placeBuilding(selectedBuilding.getClass());
                            copyBuilding.setSelected(false);
                        }
                    } else {
                        openedBuilding = selectedBuilding;
                        changeBuildingSupplyStatus.setText(openedBuilding.isSupplied() ? "Nicht beliefern" : "Wieder beliefern");
                        openBuilding();
                    }
                } else if (game.currentCity != game.visitingCity) {
                    if (game.isCurrentlyInJungle()
                            && game.currentCity.jungleTerritories.get(field.x / 5).get(field.y / 5).canBeBought()) {
                        game.currentCity.jungleTerritories.get(field.x / 5).get(field.y / 5).buy();
                    }
                }
            } else {
                double x = mouseX / game.getCurrentArea().zoom - game.getCurrentArea().xIncrease;
                double y = mouseY / game.getCurrentArea().zoom - game.getCurrentArea().yIncrease;
                if (game.isCurrentlyInIndustry()) {
                    if (x > -10 && x < -1 && y > 0.5 && y < 6.5) {
                        if (game.currentCity.isJungleUnlocked()) {
                            openCampaign.setEnabled(false);
                            if (openedCard == campaign) {
                                openBuildingBar.doClick();
                            }
                            game.openContinent();
                            reloadArea();
                        } else if (drawJungleUnlockMessageTime == 0) {
                            drawJungleUnlockMessageTime = 100;
                        }
                    }
                } else if (game.isCurrentlyInJungle()) {
                    if (x < -39 && x > -49 && y > 0.5 && y < 5.5) {
                        game.openMainArea();
                        openCampaign.setEnabledByPredicate(game);
                        reloadArea();
                    }
                }
            }
        }
    }

    public void closeBuilding() {
        openedBuilding = null;
        showLastMainCard();
        openTrading.setEnabled(openedMainCard != trading);
        openMessaging.setEnabled(openedMainCard != messaging);
        openLeaderboards.setEnabled(openedMainCard != leaderboards);
        openScenarios.setEnabled(openedMainCard != scenarios);
        openShipTransport.setEnabled(openedMainCard != shipTransport);
        openedCard = openedMainCard;
        openedBuilding = null;
        Tutorial.stopIfActiveAtBuildingClose();
    }

    public void openBuilding() {
        manualProduction.setVisible(openedBuilding instanceof UnitBuilding || openedBuilding instanceof Ship);
        showWarehouse.setVisible(openedBuilding instanceof Warehouse);
        chooseBuildingRune
                .setEnabled(!game.currentCity.runes.isEmpty() || game.currentCity.resourcesCollected.get(Runestone1.class) > 0);
        chooseBuildingRune.setVisible(!(openedBuilding instanceof Path) && !(openedBuilding instanceof Obstacle)
                && openedBuilding.rune == null && (game.currentCity.resourcesCollected.get(IronIngot.class) > 0 || chooseBuildingRune.isEnabled()));
        changeBuildingSupplyStatus.setVisible(game.currentCity.resourcesCollected.containsKey(openedBuilding.getClass())
                && openedBuilding.getInputClasses() != null);
        destroyObstacle.setVisible(openedBuilding instanceof Obstacle);
        openTrading.setEnabled(true);
        openMessaging.setEnabled(true);
        openLeaderboards.setEnabled(true);
        openScenarios.setEnabled(true);
        openShipTransport.setEnabled(true);
        if (openedBuildingRuneField != null) {
            buildingInfoBar.remove(openedBuildingRuneField);
        }
        if (openedBuilding.rune != null) {
            openedBuildingRuneField = new RuneField(this, openedBuilding.rune, 0, game.currentCity != game.visitingCity,
                    getOpenedBuildingRuneFieldClickListener());
            openedBuildingRuneField.setLocation(chooseBuildingRune.getLocation());
            buildingInfoBar.add(openedBuildingRuneField);
        }
        openedCard = buildingInfoBar;
        ((CardLayout) actionField.getLayout()).show(actionField, "BUILDING_INFO_BAR");
    }

    private BiConsumer<RuneField, MouseEvent> getOpenedBuildingRuneFieldClickListener() {
        return (runeField, e) -> {
            if (SwingUtilities.isRightMouseButton(e) && game.currentCity != game.visitingCity) {
                openedBuilding.rune.building = null;
                openedBuilding.rune = null;
                chooseBuildingRune.setVisible(true);
                buildingInfoBar.remove(runeField);
            }
            if (SwingUtilities.isLeftMouseButton(e)) {
                Building openedBuildingSave = openedBuilding;
                openCard(openRunes);
                openedBuilding = openedBuildingSave;
            }
        };
    }

    protected void changePauseMenuVisibility() {
        inPauseMenu = !inPauseMenu;
        continuePlaying.setVisible(inPauseMenu);
        continuePlayingFog.setBackground(new Color(100, 100, 100, Tutorial.isActive() ? 200 : 150));
        continuePlayingFog.setVisible(inPauseMenu);
        openControls.setVisible(inPauseMenu);
        openMusicSettings.setVisible(inPauseMenu);
        exitGame.setVisible(inPauseMenu);
        openNews.setVisible(inPauseMenu);
        updateGame.setVisible(inPauseMenu && !GameSaving.isNewestVersion());
        Tutorial.setContinueTutorialVisibility(!inPauseMenu);
    }

    private void startRepaintLoop() {
        new Timer().scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                try {
                    if (!trading.isTrading()) {
                        if (game.getBuildingToPlace() != null) {
                            game.setBuildingToPlaceLocation();
                        }
                        drawer.repaint();
                        if (game != null && game.getBuildingToPlace() != null) {
                            uppestLabel.repaint();
                        }
                        if (!Tutorial.isActive()) {
                            changeCursor();
                        }
                    }
                    if (drawJungleUnlockMessageTime > 0) {
                        drawJungleUnlockMessageTime--;
                    }
                } catch (Exception e) {
                    if (game != null) {
                        Helper.processExceptionAndExit("7.0", e, game.gameSaving.getPlayer(), false);
                        game.gameSaving.saveAndExit(false);
                    }
                }
            }
        }, 0, 50);
    }

    public void loadCurrentCity() {
        closeBuilding();
        buildingBar.setBuildingTypeChooserVisibilitiesAndLocation();
        buildingBar.chooseBuildableBuildings();
        resources.setResourceFieldVisibilitiesAndSize();
        runes.runeViewer.removeAllRuneFields();
        for (Rune rune : game.currentCity.runes) {
            runes.runeViewer.addRune(rune);
        }
        runes.runeViewer.updateVisibilitiesAndSize();
        runes.runeViewer.sort();
        shipTransport.setTaskButtonVisibilities(true);
        runes.setEnchantRuneEnabledByPredicate(game);
        shipTransport.setEnchantRuneEnabledByPredicate(game);
        openBuildingBar.setEnabledByPredicate(game);
        openResourceBar.setEnabledByPredicate(game);
        openRunes.setEnabledByPredicate(game);
        openCampaign.setEnabledByPredicate(game);
        openTrading.setVisibilityByPredicate();
        openMessaging.setVisibilityByPredicate();
        openScenarios.setVisibilityByPredicate();
        destroyBuilding.setVisible(game.currentCity != game.visitingCity);
        destroyBuilding.setEnabled(game.currentCity != game.visitingCity);
        destroyBuilding.setSelected(false);
        copyBuilding.setVisible(game.currentCity != game.visitingCity);
        copyBuilding.setEnabled(game.currentCity != game.visitingCity);
        copyBuilding.setSelected(false);
        game.setBuildingToPlace(null);
    }

    public void visitCity(boolean openJungle, String name) {
        game.visitingCity = new City(game, false);
        boolean inScenario = game.currentCity == game.scenarioCity;
        if (game.loadVisitingCity(name)) {
            if (inScenario) {
                scenarios.setContinueScenarioEnabled();
            }
            if (openJungle) {
                game.openContinent();
                reloadArea();
            }
            if (openedCard != resources && openedCard != runes && openedCard != leaderboards && openedCard != shipTransport) {
                openCard(openResourceBar);
            }
            loadCurrentCity();
            if (game.visitingCity.industry.zoom == -1) {
                game.visitingCity.setDefaultView();
            }
            openOwnCity.setVisible(true);
        } else {
            game.visitingCity = null;
        }
    }

    public void openOwnCity() {
        if (game.currentCity == game.visitingCity) {
            game.visitingCity = new City(game, false);
        } else if (game.currentCity == game.scenarioCity) {
            scenarios.setContinueScenarioEnabled();
        }
        game.currentCity = game.mainCity;
        loadCurrentCity();
        openOwnCity.setVisible(false);
    }

    private void changeCursor() {
        Point mousePos = MouseInfo.getPointerInfo().getLocation();
        if ((destroyBuilding.isSelected() || copyBuilding.isSelected()) && mousePos.x < gameField.getWidth()
                && getContentPane().getCursor().equals(Cursor.getDefaultCursor())) {
            removeCursor();
        } else if ((!destroyBuilding.isSelected() && !copyBuilding.isSelected() || mousePos.x >= gameField.getWidth())
                && getContentPane().getCursor().getName().equals("transparent")) {
            resetCursor();
        }
    }

    protected void removeCursor() {
        Toolkit tk = Toolkit.getDefaultToolkit();
        getContentPane().setCursor(tk.createCustomCursor(tk.getImage(""), new Point(), "transparent"));
    }

    protected void resetCursor() {
        getContentPane().setCursor(Cursor.getDefaultCursor());
    }

    private void increaseWindowDeactivatedTime() {
        windowDeactivatedTime++;
        if (windowDeactivatedTime > 60) {
            if (!inPauseMenu) {
                showLastMainCard();
                changePauseMenuVisibility();
            }
        }
    }

    private void resetWindowDeactivatedTime() {
        windowDeactivatedTime = 0;
    }

    private void increaseWindowAfkTime() {
        windowAfkTime++;
        if (windowAfkTime > 1800) { // 30 min
            if (!inPauseMenu) {
                showLastMainCard();
                changePauseMenuVisibility();
            }
        }
    }

    public void lookForForcedESC() {
        java.awt.Window activeWindow = FocusManager.getCurrentManager().getActiveWindow();
        if ((activeWindow != null && activeWindow.getParent() instanceof Window) // looks for JOptionPane
                || (trading != null && trading.isWindowActive()) || controls.isActive()
                || musicSettings.isActive() || isActive()) { // looks for window or any own dialog
            resetWindowDeactivatedTime();
        } else {
            increaseWindowDeactivatedTime();
        }
        increaseWindowAfkTime();
    }

    public void showLastMainCard() {
        openedCard = openedMainCard;
        ((CardLayout) actionField.getLayout()).show(actionField, lastMainCard);
        if (openedMainCard == buildingBar) {
            buildingBar.startUnitTutorialIfPossible();
        }
    }

    public void updateRuneUpgradeabilities() {
        runes.setEnchantRuneEnabledByPredicate(game);
        runes.runeViewer.updateUpgradeabilities();
        if (openedBuildingRuneField != null) {
            openedBuildingRuneField.updateUpgradeability();
        }
    }

    public boolean isInPauseMenu() {
        return inPauseMenu;
    }
}
