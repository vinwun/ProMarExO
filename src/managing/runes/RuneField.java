/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package managing.runes;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.BiConsumer;

import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import game.buildings.mystical.Runestone;
import game.buildings.mystical.Runestone1;
import game.buildings.mystical.Runestone2;
import game.buildings.mystical.Runestone3;
import game.mechanics.Enchant;
import game.mechanics.Rune;
import managing.Drawer;
import managing.Helper;
import managing.Window;

public class RuneField extends JPanel {

    private static Icon upgradeIcon;

    private final Window window;
    private final int minimumY;

    public Rune rune;
    protected JButton upgrade = new JButton();
    protected JButton select = new JButton();

    public RuneField(Window window, Rune rune, int minimumY, boolean showUpgradeButtons,
                     BiConsumer<RuneField, MouseEvent> consumer) {
        this.rune = rune;
        this.window = window;
        this.minimumY = minimumY;
        setSize(getPreferredSize());
        setLayout(null);
        setOpaque(false);
        upgrade.setBounds((int) (getWidth() * 0.1), (int) (getHeight() * 0.05), (int) (getWidth() * 0.08),
                (int) (getHeight() * 1.6 / getEnchantHeight()));
        int iconSize = (int) (Math.min(upgrade.getWidth(), upgrade.getHeight()) * 0.9);
        SwingUtilities.invokeLater(() -> {
            if (upgradeIcon == null) {
                upgradeIcon = new ImageIcon(Drawer.loadImage("upgrade.png").getScaledInstance(iconSize, iconSize, Image.SCALE_SMOOTH));
            }
            upgrade.setIcon(upgradeIcon);
        });
        upgrade.setContentAreaFilled(false);
        upgrade.setFocusable(false);
        upgrade.addActionListener(_ -> {
            rune.upgrade(window.game);
            if (getParent() instanceof RuneSelector) {
                getParent().revalidate();
            } else {
                setSize(getPreferredSize());
                window.runes.runeViewer.revalidate();
                window.runes.runeViewer.updateRuneFieldSizes();
            }
            window.updateRuneUpgradeabilities();
            new Thread(() -> {
                Helper.sleep(10);
                select.setSize(getSize());
            }).start();
        });
        select.setBounds(getBounds());
        select.setContentAreaFilled(false);
        select.setFocusable(false);
        select.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                if (consumer != null) {
                    Component c = getParent().getParent().getParent();
                    c.repaint();
                    consumer.accept(RuneField.this, e);
                    new Thread(() -> {
                        c.repaint();
                        Helper.sleep(20);
                        c.repaint();
                    }).start();
                } else {
                    repaint();
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                repaint();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                repaint();
            }

            private void repaint() {
                getParent().getParent().getParent().repaint();
            }
        });
        updateUpgradeability();
        if (showUpgradeButtons) {
            add(upgrade);
        }
        add(select);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (getParent() instanceof RuneSelector && getParent().getY() + getY() + getHeight() < minimumY) {
            return;
        }
        drawRuneImage(g, rune.getLevel(), 0, 0.05, 0.16, 3.5 / getEnchantHeight());
        // enchants
        int i = 0;
        for (Enchant enchant : rune.enchants.keySet()) {
            g.setColor(Color.BLACK);
            if (window.openedBuilding != null && window.openedBuilding.isPartOf(enchant)) {
                g.setColor(Color.GREEN);
            }
            Drawer.drawStringInWholeArea(g, enchant.getNameWithLevel(rune.enchants.get(enchant)),
                    (int) (getWidth() * 0.2), (int) (getHeight() * (i++ + 1.0) / getEnchantHeight()), (int) (getWidth() * 0.8),
                    (int) (getWidth() * 0.05), false);
        }
        // used runes
        if (getParent() instanceof RuneSelector && rune.building != null) {
            g.setColor(new Color(0, 0, 255, 50));
            g.fillRect(0, 0, getWidth(), getHeight());
        }
        // overlay
        if (getParent() instanceof RuneSelector && getParent().getY() + getY() < window.getHeight() * 0.2) {
            g.setColor(new Color(getParent().getParent().getBackground().getRGB()));
            g.fillRect(0, 0, getWidth(), minimumY + 1 - (getParent().getY() + getY()));
        }
    }

    public void drawRuneImage(Graphics g, int runeLevel, double x, double y, double width, double height) {
        Runestone runestone = runeLevel == 1 ? new Runestone1() : runeLevel == 2 ? new Runestone2() : new Runestone3();
        Drawer.drawProportionalBuilding(g, runestone, getWidth() * x, getHeight() * y, getWidth() * width,
                getHeight() * height);
    }

    public void updateUpgradeability() {
        upgrade.setEnabled(rune.getRunestoneForUpgrade() != null
                && window.game.getCurrentArea().resources.get(rune.getRunestoneForUpgrade()) > 0);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension((int) (window.actionField.getWidth() * 0.9),
                (int) (window.getHeight() * 0.02 * getEnchantHeight()));
    }

    protected int getEnchantHeight() {
        return Math.max(3, rune.getEnchantSize()) + 1;
    }

    public void fillLightGray() {
        Graphics g = getGraphics();
        g.setColor(Color.LIGHT_GRAY);
        g.fillRect(0, 0, getWidth(), getHeight());
    }
}
