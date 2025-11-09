/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package managing;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.AbstractButton;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import game.Area;
import managing.actionField.BuildingBar;
import managing.actionField.Messaging;

public class Tutorial extends JPanel {

    public static boolean destroyBuildingDone, copyBuildingDone, unitDone, fireDone;
    public static Tutorial[] start = new Tutorial[13];
    public static Tutorial destroyBuilding, copyBuilding, unit1, unit2, unit3, fire1, fire2;
    protected static Tutorial activeTutorial;
    private static Icon continueTutorial1, continueTutorial2;
    private static final double Y_INCREASE = 0.0378;

    private final Window window;
    private final Rectangle visibleLocation, clickLocation;
    private final int textX, textY;
    private final String[] text;
    private final JButton continueTutorial;

    private boolean clickOnFields;
    private Tutorial followingTutorial;

    /**
     * called if only a specific component should be clickable and visible (or the whole screen if window == c)
     */

    private Tutorial(Tutorial previous, Window window, Component c, double textX, double textY, String... text) {
        this(previous, window, getGlobalBounds(c), getGlobalBounds(c), textX, textY, text);
    }

    /**
     * called if specific game fields should be clicked
     */

    public Tutorial(Tutorial previous, Window window, Rectangle fieldBounds, double textX, double textY,
                    boolean fullClickBounds, String... text) {
        this(previous, window, getFieldVisibleBounds(window, fieldBounds),
                (fullClickBounds ? getFieldVisibleBounds(window, fieldBounds) : getFieldClickBounds(window, fieldBounds)),
                textX, textY, text);
        clickOnFields = true;
    }

    private Tutorial(Tutorial previous, Window window, Rectangle visibleLocation, Rectangle clickLocation, double textX,
                     double textY, String... text) {
        if (previous != null) {
            previous.followingTutorial = this;
        }
        this.window = window;
        this.visibleLocation = visibleLocation;
        this.clickLocation = clickLocation;
        this.textX = (int) (window.getWidth() * textX);
        this.textY = (int) (window.getHeight() * textY);
        this.text = text;
        setBounds(window.getBounds());
        setOpaque(false);
        setLayout(null);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                performClickAction(e);
            }
        });
        addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if ((e.getKeyCode() == KeyEvent.VK_SPACE || e.getKeyCode() == KeyEvent.VK_ENTER) && clickLocation == null) {
                    stop();
                }
            }
        });
        continueTutorial = new JButton();
        if (clickLocation == null) {
            continueTutorial.setBounds((int) (getWidth() * (textX + 0.1)),
                    (int) (getHeight() * textY + getWidth() * ((2.87 + (double) Math.max(5, text.length + 1) / 2) * Y_INCREASE)),
                    (int) (getWidth() * 0.07), (int) (getWidth() * 0.03));
            SwingUtilities.invokeLater(() -> {
                if (continueTutorial1 == null) {
                    continueTutorial1 = new ImageIcon(
                            Drawer.loadImage("continueTutorial1.png").getScaledInstance((int) (continueTutorial.getWidth() * 0.8),
                                    (int) (continueTutorial.getHeight() * 0.8), java.awt.Image.SCALE_SMOOTH));
                    continueTutorial2 = new ImageIcon(
                            Drawer.loadImage("continueTutorial2.png").getScaledInstance((int) (continueTutorial.getWidth() * 0.8),
                                    (int) (continueTutorial.getHeight() * 0.8), java.awt.Image.SCALE_SMOOTH));
                }
                continueTutorial.setIcon(continueTutorial1);
            });
            continueTutorial.setContentAreaFilled(false);
            continueTutorial.setFocusable(false);
            continueTutorial.setBorder(null);
            continueTutorial.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    continueTutorial.setIcon(continueTutorial2);
                    if (Tutorial.this == destroyBuilding || Tutorial.this == copyBuilding) {
                        window.resetCursor();
                    }
                }

                public void mouseExited(MouseEvent e) {
                    continueTutorial.setIcon(continueTutorial1);
                    if ((Tutorial.this == destroyBuilding || Tutorial.this == copyBuilding)
                            && (window.destroyBuilding.isSelected() || window.copyBuilding.isSelected())) {
                        window.removeCursor();
                    }
                }
            });
            continueTutorial.addActionListener(_ -> stop());
            add(continueTutorial);
        }
    }

    private void performClickAction(MouseEvent e) {
        if (!window.isInPauseMenu()) {
            if (clickOnFields) {
                if (e.getY() > clickLocation.y && e.getY() < clickLocation.y + clickLocation.height
                        && e.getX() > clickLocation.x && e.getX() < clickLocation.x + clickLocation.width
                        && SwingUtilities.isLeftMouseButton(e)) {
                    window.lastMousePress = System.currentTimeMillis();
                    window.getMouseListeners()[0].mouseReleased(e);
                    stop();
                }
            } else if (clickLocation != null) {
                if (e.getY() > clickLocation.y && e.getY() < clickLocation.y + clickLocation.height
                        && e.getX() > clickLocation.x && e.getX() < clickLocation.x + clickLocation.width) {
                    Component c;
                    if (e.getX() > window.actionField.getX()) {
                        c = window.openedCard;
                        Point p = c.getLocationOnScreen();
                        c = c.getComponentAt((int) (e.getX() - p.getX()), (int) (e.getY() - p.getY()));
                    } else {
                        c = window.gameField;
                        c = c.getComponentAt(e.getX(), e.getY());
                    }
                    if (c instanceof AbstractButton && c.isShowing()) {
                        ((AbstractButton) c).doClick();
                        stop();
                    }
                }
            } else if (SwingUtilities.isRightMouseButton(e)
                    && (activeTutorial == destroyBuilding || activeTutorial == copyBuilding)) {
                window.destroyBuilding.setSelected(false);
                window.copyBuilding.setSelected(false);
                window.resetCursor();
            }
        } else {
            List<JButton> buttons = new ArrayList<>();
            for (Component c : window.exitGame.getParent().getComponents()) {
                if (c.getBounds().contains(e.getX(), e.getY())) {
                    if (c instanceof JButton) {
                        buttons.add((JButton) c);
                    }
                }
            }
            if (buttons.size() > 1) {
                buttons.remove(window.continuePlaying);
            }
            if (!buttons.isEmpty()) {
                buttons.getFirst().doClick();
            }
        }
    }

    public void start() {
        activeTutorial = this;
        window.add(this, 0);
        if (this == destroyBuilding || this == copyBuilding) {
            window.removeCursor();
        } else {
            window.destroyBuilding.setSelected(false);
            window.copyBuilding.setSelected(false);
            window.resetCursor();
        }
        if (this != start[2] && this != start[11]) {
            window.game.setBuildingToPlace(null);
        }
        if (this == destroyBuilding) {
            destroyBuildingDone = true;
        } else if (this == copyBuilding) {
            copyBuildingDone = true;
        } else if (this == fire1) {
            fireDone = true;
        } else if (this == unit1) {
            unitDone = true;
        }
    }

    public void stop() {
        window.remove(this);
        activeTutorial = null;
        if (followingTutorial != null) {
            followingTutorial.start();
            if (this == fire1) {
                window.openCard(window.openBuildingBar);
                window.buildingBar.openBuildingType(BuildingBar.GENERAL);
            }
        }
        if (this == start[start.length - 1]) {
            Music.backgroundMusicPaused = true;
            Music.stopMusic();
            Music.currentBackgroundMusic = Music.backgroundMusics.get(4);
            Music.currentBackgroundMusic.play();
            Music.backgroundMusicPaused = false;
        }
        int startIndex = getStartTutorialIndex();
        if (startIndex >= 0) {
            window.game.setStartTutorialProgress(startIndex);
        }
    }

    private int getStartTutorialIndex() {
        if (this == start[0] || this == start[1]) {
            return 1;
        } else if (this == start[2] || this == start[3] || this == start[4] || this == start[5]) {
            return 3;
        } else if (this == start[6] || this == start[7] || this == start[8]) {
            return 7;
        } else if (this == start[9] || this == start[10]) {
            return 10;
        } else if (this == start[11]) {
            return 12;
        } else if (this == start[12]) {
            return 13;
        }
        return -1;
    }

    public static void createTutorials(Window window) {
        BuildingBar buildingBar = window.buildingBar;
        start[0] = new Tutorial(null, window, window.getBounds(), null, 0.4, 0.35, "Willkommen im Tutorial",
                "von ProMarExO. Hier", "erlernst du die Grundlagen", "für einen erfolgreichen", "Wirtschaftsaufbau.");
        start[1] = new Tutorial(start[0], window, buildingBar.getGlobalButtonBounds(0),
                buildingBar.getGlobalButtonBounds(0), 0.4, 0.4, "Baue eine Holzfällerhütte.",
                "Diese ist im Bau-Menü durch", "den Holzstapel dargestellt.");
        start[2] = new Tutorial(start[1], window, new Rectangle(9, 4, 3, 2), 0.05, 0.35, false, "Platziere die Holzfällerhütte",
                "neben die Straße,", "damit die Holzstämme", "nach der Produktion", "ins Lagerhaus transportiert",
                "werden können.");
        start[3] = new Tutorial(start[2], window, new Rectangle(9, 4, 3, 2), 0.05, 0.4, true, "Informiere dich über die",
                "Produktion der Holzfällerhütte,", "indem du auf sie klickst.");
        start[4] = new Tutorial(start[3], window, window.actionField.getBounds(), null, 0.4, 0.38,
                "Die Holzfällerhütte produziert", "jede 6 Sekunden automatisch", "einen Holzstamm und kann",
                "bis zu 25 Holzstämme lagern.", "Wenn der Lagerplatz voll ist,", "stoppt die Produktion.");
        start[5] = new Tutorial(start[4], window, window.actionField.getBounds(), null, 0.4, 0.45,
                "Sobald der Warentransport", "verfügbar ist, kann bis zu", "20% des Lagerplatzes", "auf einmal abtransportiert",
                "werden. Je kürzer der Lieferweg,", "desto häufiger ist dies möglich.");
        start[6] = new Tutorial(start[5], window, window.actionField.getBounds(), new Rectangle(), 0.4, 0.45, "",
                "Verlasse die Holzfällerhütte", "indem du die ESC-Taste drückst.");
        start[7] = new Tutorial(start[6], window, window.openResourceBar, 0.4, 0.38, "Öffne das Lagerhaus,",
                "um nachzuschauen,", "ob die Holzfällerhütte", "bereits Waren geliefert hat.");
        start[8] = new Tutorial(start[7], window, window.actionField.getBounds(), null, 0.4, 0.45,
                "Der Holzfäller hat bereits", "einige Waren produziert", "und ins Lagerhaus geliefert.");
        start[9] = new Tutorial(start[8], window, window.openBuildingBar, 0.4, 0.38, "Errichte ein Sägewerk,",
                "um die Holzstämme", "zu Brettern zu zersägen.", "Öffne dazu das Bau-Menu.");
        start[10] = new Tutorial(start[9], window, buildingBar.getGlobalButtonBounds(1),
                buildingBar.getGlobalButtonBounds(1), 0.4, 0.3, "Um ein Sägewerk zu bauen,", "werden 10 Holzstämme",
                "aus dem Lagerhaus benötigt.", "Dieses produziert aus jeweils",
                "2 Holzstämmen ein Holzbrett.", "Baue ein Sägewerk.");
        start[11] = new Tutorial(start[10], window, new Rectangle(8, 0, 3, 3), 0.05, 0.38, false, "Platziere das Sägewerk",
                "gegenüber von", "der Holzfällerhütte,", "damit die Holzstämme", "über einen kurzen Weg",
                "geliefert werden können.", "Ein direkter Warenaustausch", "ohne Weg ist nicht möglich.");
        start[12] = new Tutorial(start[11], window, window.getBounds(), null, 0.4, 0.45, "Mit dem Produzieren neuer",
                "Ressourcen schaltest du dir", "weitere Gebäude frei.", "Dein Reich wartet auf dich.",
                "Führe deine Wirtschaft", "zum Erfolg!");
        destroyBuilding = new Tutorial(null, window, window.getBounds(), null, 0.05, 0.35, "Mit dem Hammer",
                "kannst du Gebäude abreißen.", "Du bekommst keine Ressourcen", "zurückerstattet. Mit Rechtsklick",
                "oder der ESC-Taste kannst", "du es wieder deaktivieren.");
        copyBuilding = new Tutorial(null, window, window.getBounds(), null, 0.05, 0.35, "Mit der Pipette kannst",
                "du Gebäude kopieren.", "Mit Rechtsklick oder", "der ESC-Taste kannst", "du es wieder deaktivieren.");
        unit1 = new Tutorial(null, window, buildingBar.getGlobalButtonBounds(1), null, 0.4, 0.2,
                "Du hast ein Einheitengebäude", "freigeschaltet. In diesem", "kannst du Keuler ausbilden.",
                "Je mehr Keuler du hast,", "desto mehr kostet es,", "weitere auszubilden.");
        unit2 = new Tutorial(unit1, window, getGlobalBounds(window.openCampaign), null, 0.4, 0.2,
                "In der Kampagne kannst du", "mit deinen Einheiten Gegner", "besiegen und somit dein",
                "bebaubares Gebiet vergrößern.");
        unit3 = new Tutorial(unit2, window, buildingBar.getGlobalButtonBounds(1), null, 0.4, 0.2,
                "Innerhalb eines Kampfes wird", "nach Ablaufen des Cooldowns", "eine gegnerische Einheit",
                "innerhalb der Reichweite", "angegriffen. Dabei", "kann ein Teil des Schadens", "von Verteidigungspunkten",
                "abgehalten werden.", "Wenn eine Einheit keine", "Leben mehr hat, stirbt sie.", "Nach dem Kampf haben alle",
                "Einheiten wieder volle Leben.");
        fire1 = new Tutorial(null, window, window.getBounds(), null, 0.05, 0.35, "In deiner Stadt ist ein",
                "Feuer ausgebrochen. Es", "kann sich auf benachbarte", "Gebäude ausbreiten.");
        fire2 = new Tutorial(fire1, window, buildingBar.getGlobalButtonBounds(1), null, 0.05, 0.35,
                "Mit einer Feuerwehrwache", "kannst du das Feuer löschen.", "Diese benötigt dafür einen Weg",
                "zum brennenden Gebäude.");
    }

    private static Rectangle getFieldVisibleBounds(Window window, Rectangle fieldBounds) {
        Area area = window.game.getCurrentArea();
        Rectangle r = new Rectangle();
        r.setLocation((int) (area.zoom * (fieldBounds.x + area.xIncrease)),
                (int) (area.zoom * (fieldBounds.y + area.yIncrease)));
        r.setSize((int) (area.zoom * fieldBounds.width), (int) (area.zoom * fieldBounds.height));
        return r;
    }

    private static Rectangle getFieldClickBounds(Window window, Rectangle fieldBounds) {
        Area area = window.game.getCurrentArea();
        Rectangle r = new Rectangle();
        r.setLocation((int) (area.zoom * (0.05 + fieldBounds.x + (fieldBounds.width - 1) / 2.0 + area.xIncrease)),
                (int) (area.zoom * (0.05 + fieldBounds.y + (fieldBounds.height - 1) / 2.0 + area.yIncrease)));
        r.setSize((int) (area.zoom * 0.9), (int) (area.zoom * 0.9));
        return r;
    }

    private static Rectangle getGlobalBounds(Component c) {
        Point p = new Point();
        SwingUtilities.convertPointToScreen(p, c);
        return new Rectangle(p.x, p.y, c.getWidth(), c.getHeight());
    }

    public static boolean isActive() {
        return activeTutorial != null;
    }

    public static void setContinueTutorialVisibility(boolean visible) {
        if (isActive()) {
            activeTutorial.continueTutorial.setVisible(visible);
        }
    }

    public static void continueTutorialIfButtonShown() {
        if (isActive() && activeTutorial.continueTutorial.isShowing()) {
            activeTutorial.window.buildingBar.removeLastBuilding();
            activeTutorial.stop();
        }
    }

    public boolean needsEsc() {
        return new Rectangle().equals(clickLocation);
    }

    public static void stopIfActiveAtBuildingClose() {
        if (Tutorial.isActive() && activeTutorial != unit1) {
            Tutorial.activeTutorial.stop();
        }
    }

    public static boolean isTransportationPaused() {
        return activeTutorial == start[3] || activeTutorial == start[4];
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (!window.isInPauseMenu()) {
            g.setColor(new Color(100, 100, 100, 200));
            Rectangle loc = visibleLocation;
            g.fillRect(0, 0, getWidth(), loc.y);
            g.fillRect(0, loc.y + loc.height, getWidth(), getHeight() - (loc.y + loc.height));
            g.fillRect(0, loc.y, loc.x, loc.height);
            g.fillRect(loc.x + loc.width, loc.y, getWidth() - (loc.x + loc.width), loc.height);
            g.drawImage(Messaging.start, textX, textY, (int) (getWidth() * 0.27), (int) (getWidth() * Y_INCREASE * 3.01),
                    null);
            int yIncreases = 3;
            for (int i = 0; i < (text.length - 3) / 2; i++) {
                g.drawImage(Messaging.getMid(text[i].length() % 4), textX, textY + (int) (getWidth() * yIncreases * Y_INCREASE),
                        (int) (getWidth() * 0.27), (int) (getWidth() * Y_INCREASE * 1.01), null);
                yIncreases++;
            }
            g.drawImage(Messaging.end, textX, textY + (int) (getWidth() * yIncreases * Y_INCREASE), (int) (getWidth() * 0.27),
                    (int) (getWidth() * Y_INCREASE * 3.01), null);
            g.setColor(Color.BLACK);
            for (int i = 0; i < text.length; i++) {
                g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.015)));
                Drawer.drawStringInMiddleOf(g, text[i], textX + getWidth() * 0.135,
                        (int) (textY + getWidth() * (2.4 + i / 2.0) * Y_INCREASE));
            }
            if (window.game.getBuildingToPlace() != null) {
                Area area = window.game.getCurrentArea();
                window.game.getBuildingToPlace().drawPartlyTransparent(g, area.zoom,
                        area.xIncrease + window.game.buildingToPlaceX, area.yIncrease + window.game.buildingToPlaceY);
            }
            Helper.drawScreenshotText(g, this);
        }
        Drawer.drawCopyAndDestroyBuildingCursorIfSelected(g, window);
    }
}
