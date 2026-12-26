package com.familygrid.desktop;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.border.Border;

/**
 * Shared FamilyGrid brand palette and Swing component styling.
 */
public final class Theme {

    public static final Color NAVY = new Color(0x17, 0x25, 0x54);
    public static final Color NAVY_DARK = new Color(0x10, 0x1A, 0x3D);
    public static final Color TEAL = new Color(0x0F, 0x76, 0x6E);
    public static final Color TEAL_LIGHT = new Color(0xCC, 0xF2, 0xEE);
    public static final Color CORAL = new Color(0xF9, 0x73, 0x60);
    public static final Color CREAM = new Color(0xFF, 0xF7, 0xED);
    public static final Color WHITE = Color.WHITE;
    public static final Color TEXT_MUTED = new Color(0x47, 0x55, 0x69);
    public static final Color DIVIDER = new Color(0xEF, 0xE2, 0xD3);

    public static final Font FONT_HERO = new Font("SansSerif", Font.BOLD, 24);
    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 18);
    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 12);

    private Theme() {
    }

    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DIVIDER, 1, true),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        );
    }

    public static JButton primaryButton(String text) {
        return styledButton(text, TEAL, WHITE);
    }

    public static JButton navyButton(String text) {
        return styledButton(text, NAVY, WHITE);
    }

    public static JButton dangerButton(String text) {
        return styledButton(text, CORAL, WHITE);
    }

    public static JButton secondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_SUBTITLE);
        btn.setForeground(NAVY);
        btn.setBackground(WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(NAVY, 1, true),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)
        ));
        return btn;
    }

    private static JButton styledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_SUBTITLE);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        return btn;
    }

    public static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_TITLE);
        label.setForeground(NAVY);
        return label;
    }
}
