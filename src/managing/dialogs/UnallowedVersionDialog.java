/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package managing.dialogs;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Toolkit;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;

import managing.Helper;
import saving.ConnectTask;
import saving.StartWindow;

public class UnallowedVersionDialog extends JDialog {

    public UnallowedVersionDialog(StartWindow parent, boolean maintenanceWork) {
        super((JDialog) null, maintenanceWork ? "Wartungsarbeiten" : "Version zu alt", true);
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        getContentPane().setBackground(Color.RED);
        setResizable(false);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new FlowLayout(FlowLayout.CENTER, 5, 12));
        setSize((int) (screenSize.width * 0.23), (int) (screenSize.height * (maintenanceWork ? 0.23 : 0.29)));
        setLocationRelativeTo(null);
        JLabel versionMessage = new JLabel(maintenanceWork ? "Wartungsarbeiten" : "Version zu alt");
        versionMessage.setForeground(Color.BLACK);
        versionMessage.setFont(new Font("Arial", Font.BOLD, (int) (screenSize.width * 0.022)));
        JButton update = new JButton("Programm-Update");
        update.setFocusPainted(false);
        update.setFont(new Font("Arial", Font.BOLD, (int) (screenSize.width * 0.02)));
        update.setEnabled(!Helper.updateProgressField);
        update.addActionListener(_ -> {
            setVisible(false);
            new UpdateDialog(parent);
            parent.repaint();
        });
        JButton playWrongVersion = new JButton("Offline spielen");
        playWrongVersion.setFocusPainted(false);
        playWrongVersion.setFont(new Font("Arial", Font.BOLD, (int) (screenSize.width * 0.018)));
        playWrongVersion.addActionListener(_ -> {
            ConnectTask.setOffline("Du spielst eine veraltete Version.\n\n");
            setVisible(false);
            parent.repaint();
        });
        JButton quit = new JButton("Beenden");
        quit.setFocusPainted(false);
        quit.setFont(new Font("Arial", Font.BOLD, (int) (screenSize.width * 0.018)));
        quit.addActionListener(_ -> Helper.exit(0));
        add(versionMessage);
        if (!maintenanceWork) {
            add(update);
        }
        add(playWrongVersion);
        add(quit);
        setVisible(true);
    }
}
