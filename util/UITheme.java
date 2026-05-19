package util;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.geom.*;

/**
 * Global UI theme constants and factory methods for modern Swing design.
 */
public class UITheme {

    // ── Color Palette ──────────────────────────────────────────────────────────
    public static final Color SIDEBAR_BG      = new Color(0x0f172a);
    public static final Color SIDEBAR_HOVER   = new Color(0x1e293b);
    public static final Color SIDEBAR_ACTIVE  = new Color(0x2563eb);
    public static final Color SIDEBAR_TEXT    = new Color(0x94a3b8);
    public static final Color SIDEBAR_TEXT_ACTIVE = Color.WHITE;
    public static final Color SIDEBAR_SECTION = new Color(0x475569);

    public static final Color CONTENT_BG  = new Color(0xf1f5f9);
    public static final Color CARD_BG     = Color.WHITE;
    public static final Color PRIMARY     = new Color(0x2563eb);
    public static final Color PRIMARY_DARK = new Color(0x1d4ed8);
    public static final Color DANGER      = new Color(0xef4444);
    public static final Color DANGER_DARK = new Color(0xdc2626);
    public static final Color SUCCESS     = new Color(0x22c55e);
    public static final Color WARNING     = new Color(0xf59e0b);
    public static final Color SECONDARY_BTN = new Color(0xf8fafc);
    public static final Color SECONDARY_BTN_BORDER = new Color(0xe2e8f0);

    public static final Color TEXT_PRIMARY   = new Color(0x1e293b);
    public static final Color TEXT_SECONDARY = new Color(0x64748b);
    public static final Color BORDER         = new Color(0xe2e8f0);
    public static final Color TABLE_HEADER_BG = new Color(0xf8fafc);
    public static final Color TABLE_ROW_ODD  = Color.WHITE;
    public static final Color TABLE_ROW_EVEN = new Color(0xfafafa);
    public static final Color TABLE_SELECT   = new Color(0xdbeafe);
    public static final Color INPUT_BG       = new Color(0xf8fafc);
    public static final Color INPUT_BORDER   = new Color(0xe2e8f0);
    public static final Color INPUT_FOCUS    = new Color(0x2563eb);

    // Avatar colors (cycle)
    private static final Color[] AVATAR_COLORS = {
        new Color(0x2563eb), new Color(0x7c3aed), new Color(0xdb2777),
        new Color(0xdc2626), new Color(0xd97706), new Color(0x059669),
        new Color(0x0891b2), new Color(0x4338ca)
    };

    // ── Fonts ──────────────────────────────────────────────────────────────────
    public static Font FONT_TITLE    = new Font("Segoe UI", Font.BOLD,  20);
    public static Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 12);
    public static Font FONT_BOLD     = new Font("Segoe UI", Font.BOLD,  13);
    public static Font FONT_NORMAL   = new Font("Segoe UI", Font.PLAIN, 13);
    public static Font FONT_SMALL    = new Font("Segoe UI", Font.PLAIN, 11);
    public static Font FONT_NAV      = new Font("Segoe UI", Font.PLAIN, 13);
    public static Font FONT_NAV_BOLD = new Font("Segoe UI", Font.BOLD,  13);

    // ── Button Factories ───────────────────────────────────────────────────────
    public static JButton primaryButton(String text) {
        return primaryButton(text, 10);
    }

    public static JButton primaryButton(String text, int radius) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() || getModel().isRollover() ? PRIMARY_DARK : PRIMARY);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), radius, radius));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        styleRoundBtn(btn, Color.WHITE, FONT_BOLD);
        return btn;
    }

    public static JButton outlineButton(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? new Color(0xf1f5f9) : SECONDARY_BTN);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth()-1, getHeight()-1, 10, 10));
                g2.setColor(SECONDARY_BTN_BORDER);
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth()-1, getHeight()-1, 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        styleRoundBtn(btn, TEXT_PRIMARY, FONT_NORMAL);
        return btn;
    }

    public static JButton dangerButton(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? DANGER_DARK : DANGER);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        styleRoundBtn(btn, Color.WHITE, FONT_NORMAL);
        return btn;
    }

    private static void styleRoundBtn(JButton btn, Color fg, Font font) {
        btn.setForeground(fg);
        btn.setFont(font);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        btn.setOpaque(false);
    }

    // ── Input Factories ────────────────────────────────────────────────────────
    public static JTextField searchField(String placeholder) {
        JTextField f = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth()-1, getHeight()-1, 10, 10));
                if (hasFocus()) {
                    g2.setColor(INPUT_FOCUS);
                    g2.setStroke(new BasicStroke(1.5f));
                } else {
                    g2.setColor(INPUT_BORDER);
                    g2.setStroke(new BasicStroke(1f));
                }
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth()-1, getHeight()-1, 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        f.setOpaque(false);
        f.setBackground(INPUT_BG);
        f.setForeground(TEXT_PRIMARY);
        f.setFont(FONT_NORMAL);
        f.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        return f;
    }

    public static JTextField styledInput() {
        JTextField f = searchField("");
        return f;
    }

    // ── Card Panel ─────────────────────────────────────────────────────────────
    public static JPanel card() {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth()-1, getHeight()-1, 12, 12));
                g2.setColor(BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth()-1, getHeight()-1, 12, 12));
                g2.dispose();
            }
        };
        p.setOpaque(false);
        return p;
    }

    // ── Table Styling ──────────────────────────────────────────────────────────
    public static void styleTable(JTable table) {
        table.setFont(FONT_NORMAL);
        table.setRowHeight(48);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDER);
        table.setBackground(CARD_BG);
        table.setSelectionBackground(TABLE_SELECT);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFocusable(false);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(TABLE_HEADER_BG);
        header.setForeground(TEXT_SECONDARY);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        header.setPreferredSize(new Dimension(header.getWidth(), 44));
        header.setReorderingAllowed(false);

        // Alternating rows renderer
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean selected,
                                                           boolean focused, int row, int col) {
                super.getTableCellRendererComponent(t, val, selected, focused, row, col);
                setFont(FONT_NORMAL);
                setForeground(TEXT_PRIMARY);
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                if (selected) {
                    setBackground(TABLE_SELECT);
                } else {
                    setBackground(row % 2 == 0 ? TABLE_ROW_ODD : TABLE_ROW_EVEN);
                }
                return this;
            }
        });
    }

    // ── Avatar ─────────────────────────────────────────────────────────────────
    public static JLabel avatarLabel(String name, int size) {
        String initial = (name != null && !name.isEmpty()) ? name.substring(0, 1).toUpperCase() : "?";
        int colorIdx = Math.abs(name != null ? name.hashCode() : 0) % AVATAR_COLORS.length;
        final Color bg = AVATAR_COLORS[colorIdx];

        JLabel lbl = new JLabel(initial, SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(bg.getRed(), bg.getGreen(), bg.getBlue(), 30));
                g2.fillOval(0, 0, getWidth()-1, getHeight()-1);
                g2.setColor(bg);
                g2.drawOval(0, 0, getWidth()-1, getHeight()-1);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lbl.setForeground(bg);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, size / 2));
        lbl.setPreferredSize(new Dimension(size, size));
        lbl.setOpaque(false);
        return lbl;
    }

    // ── Page Header ────────────────────────────────────────────────────────────
    public static JPanel pageHeader(String title, String subtitle) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.setOpaque(false);
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(FONT_TITLE);
        lblTitle.setForeground(TEXT_PRIMARY);
        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(FONT_SUBTITLE);
        lblSub.setForeground(TEXT_SECONDARY);
        p.add(lblTitle, BorderLayout.CENTER);
        p.add(lblSub, BorderLayout.SOUTH);
        return p;
    }

    // ── Styled ScrollPane ──────────────────────────────────────────────────────
    public static JScrollPane scrollPane(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(CARD_BG);
        sp.setBackground(CARD_BG);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    public static Color getAvatarColor(String name) {
        int idx = Math.abs(name != null ? name.hashCode() : 0) % AVATAR_COLORS.length;
        return AVATAR_COLORS[idx];
    }
}
