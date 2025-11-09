/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package managing;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollBar;

public class MusicSettings extends JDialog {

    private final JScrollBar musicScrollBar;

    public MusicSettings(Window window) {
        super(window, true);
        setTitle("Musik & Sounds");
        setSize(Toolkit.getDefaultToolkit().getScreenSize());
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(new Color(220, 220, 220));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        GraphicsEnvironment env = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice gd = env.getDefaultScreenDevice();
        if (gd.isFullScreenSupported()) {
            setUndecorated(true);
        }
        setResizable(false);
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                requestFocus();
            }
        });
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    setVisible(false);
                } else if (e.getKeyCode() == KeyEvent.VK_F4 && e.isAltDown()) {
                    Helper.exit(1);
                }
                if (e.getKeyCode() == KeyEvent.VK_F2) {
                    Helper.takeScreenshot(window.game.gameSaving.getPlayer(), MusicSettings.this);
                }
            }
        });
        musicScrollBar = new JScrollBar(JScrollBar.HORIZONTAL, Music.musicVolume, 5, 0, 205);
        musicScrollBar.setBounds((int) (getWidth() * 0.2), (int) (getHeight() * 0.32), (int) (getWidth() * 0.6),
                (int) (getHeight() * 0.03));
        musicScrollBar.setBackground(Color.LIGHT_GRAY);
        musicScrollBar.addAdjustmentListener(_ -> {
            Music.musicVolume = musicScrollBar.getValue();
            Music.setMusicGain();
            repaint();
        });
        add(musicScrollBar);
        JButton changeActivationStatus = new JButton("Musik & Sounds deaktivieren");
        changeActivationStatus.setBounds((int) (getWidth() * 0.35), (int) (getHeight() * 0.5), (int) (getWidth() * 0.3),
                (int) (getHeight() * 0.07));
        changeActivationStatus.setBorder(null);
        changeActivationStatus.setFont(new Font("Arial", Font.BOLD, (int) (getWidth() * 0.02)));
        changeActivationStatus.setFocusable(false);
        changeActivationStatus.setBackground(Color.BLACK);
        changeActivationStatus.setForeground(Color.WHITE);
        changeActivationStatus.addActionListener(_ -> {
            Music.allowMusicAndSounds = !Music.allowMusicAndSounds;
            musicScrollBar.setVisible(Music.allowMusicAndSounds);
            changeActivationStatus.setText("Musik & Sounds " + (Music.allowMusicAndSounds ? "deaktivieren" : "aktivieren"));
            repaint();
            if (!Music.allowMusicAndSounds) {
                Music.stopMusic();
            }
        });
        if (!Music.allowMusicAndSounds) {
            musicScrollBar.setVisible(false);
            changeActivationStatus.setText("Musik & Sounds aktivieren");
        }
        add(changeActivationStatus);
        MusicSettingDrawer musicSetting = new MusicSettingDrawer();
        musicSetting.setBounds(getBounds());
        add(musicSetting);
    }

    private class MusicSettingDrawer extends JLabel {

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Color.BLACK);
            g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.04)));
            Drawer.drawStringInMiddleOf(g, "Musik & Sounds", getWidth() * 0.5, getHeight() * 0.1);
            g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.03)));
            if (Music.allowMusicAndSounds) {
                Drawer.drawStringInMiddleOf(g, "Musik-Lautstärke: " + musicScrollBar.getValue() + "%", getWidth() * 0.5,
                        getHeight() * 0.3);
            } else {
                Drawer.drawStringInMiddleOf(g, "Musik & Sounds deaktiviert", getWidth() * 0.5, getHeight() * 0.33);
            }
            Helper.drawScreenshotText(g, MusicSettings.this);
        }
    }
}
