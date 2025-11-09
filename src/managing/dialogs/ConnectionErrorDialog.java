/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package managing.dialogs;

import saving.ConnectTask;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Toolkit;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;

public class ConnectionErrorDialog extends JDialog {

    public ConnectionErrorDialog(boolean addOfflineButton) {
        super((JDialog) null, "Verbindung fehlgeschlagen", true);
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        getContentPane().setBackground(Color.RED);
        setResizable(false);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new FlowLayout(FlowLayout.CENTER, 5, 15));
        setSize((int) (screenSize.width * 0.23),
                (int) (screenSize.height * (addOfflineButton ? 0.21 : 0.16)));
        setLocationRelativeTo(null);
        JLabel connectionError = new JLabel("Verbindung fehlgeschlagen");
        connectionError.setForeground(Color.BLACK);
        connectionError.setFont(new Font("Arial", Font.BOLD, (int) (screenSize.width * 0.016)));
        JButton retry = new JButton("Erneut versuchen");
        retry.setFocusPainted(false);
        retry.setFont(new Font("Arial", Font.BOLD, (int) (screenSize.width * 0.017)));
        retry.addActionListener(_ -> setVisible(false));
        add(connectionError);
        add(retry);
        if (addOfflineButton) {
            JButton playOffline = new JButton("Offline spielen (ohne Speicherung)");
            playOffline.setFocusPainted(false);
            playOffline.setFont(new Font("Arial", Font.BOLD, (int) (screenSize.width * 0.011)));
            playOffline.addActionListener(_ -> {
                ConnectTask.setOffline("");
                setVisible(false);
            });
            add(playOffline);
        }
        setVisible(true);
    }
}
