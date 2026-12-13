package SocialMedia.GUIs;

import SocialMedia.Profile;
import SocialMedia.ServerAndClient.UserClient;
import SocialMedia.UserInput;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import java.util.List;

/**
 * The look of The Wall, added in the 2026 remaster: one window, a dark theme with a lavender accent,
 * and the small set of components every screen is built from (buttons, fields, cards, avatars).
 * Plain Swing, so the app still builds with nothing but javac.
 */
public final class Ui {
    public static final Color BG = new Color(0x0F1014);
    public static final Color SURFACE = new Color(0x17181F);
    public static final Color SURFACE_2 = new Color(0x20222C);
    public static final Color BORDER = new Color(0x2B2D3A);
    public static final Color TEXT = new Color(0xECECF3);
    public static final Color MUTED = new Color(0x9A9CB0);
    public static final Color ACCENT = new Color(0xB39DDB);
    public static final Color ACCENT_HOVER = new Color(0xC5B3E6);
    public static final Color ON_ACCENT = new Color(0x17121F);
    public static final Color DANGER = new Color(0xEF8A8A);
    public static final Color SUCCESS = new Color(0x8FD19E);

    private static final Color[] AVATAR_COLORS = {
        new Color(0x7E6BC4), new Color(0x3F88C5), new Color(0x2E9E8B), new Color(0xC9853A),
        new Color(0xB4558A), new Color(0x5E9A4A), new Color(0x5C6BC0), new Color(0xC25B5B),
    };

    private static final String FONT_NAME = pickFont();
    private static JFrame frame;

    private Ui() { }

    private static String pickFont() {
        List<String> installed = Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String f : new String[] {"Inter", "SF Pro Text", "Helvetica Neue", "Segoe UI", "Roboto"}) {
            if (installed.contains(f)) return f;
        }
        return Font.SANS_SERIF;
    }

    public static Font font(int style, float size) {
        return new Font(FONT_NAME, style, Math.round(size));
    }

    /** Sets up the theme once, before the first window opens. Dialogs (JOptionPane) pick it up too. */
    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // Keep the default look; the colors below still apply.
        }
        Font base = font(Font.PLAIN, 14);
        for (String key : new String[] {"Label", "Button", "TextField", "PasswordField", "TextArea", "List",
                "OptionPane", "OptionPane.message", "OptionPane.button", "ToolTip", "ScrollPane", "Panel"}) {
            UIManager.put(key + ".font", base);
        }
        UIManager.put("Panel.background", BG);
        UIManager.put("OptionPane.background", SURFACE);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Button.background", SURFACE_2);
        UIManager.put("Button.foreground", TEXT);
        UIManager.put("Button.select", BORDER);
        UIManager.put("Button.focus", new Color(0, 0, 0, 0));
        UIManager.put("Button.border", BorderFactory.createEmptyBorder(8, 16, 8, 16));
        UIManager.put("TextField.background", SURFACE_2);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("TextField.caretForeground", TEXT);
        UIManager.put("TextField.border", new RoundBorder(BORDER, 10, new Insets(8, 10, 8, 10)));
        UIManager.put("ToolTip.background", SURFACE_2);
        UIManager.put("ToolTip.foreground", TEXT);
    }

    /** The one app window. Every screen replaces its content instead of opening a new window. */
    public static JFrame window() {
        if (frame == null) {
            frame = new JFrame("The Wall");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.getContentPane().setBackground(BG);
            frame.setMinimumSize(new Dimension(860, 520)); // the Friends page needs this much
            frame.setSize(860, 640);
            frame.setLocationRelativeTo(null);
        }
        return frame;
    }

    public static void show(String title, JComponent content) {
        JFrame f = window();
        f.setTitle(title + " · The Wall");
        f.setContentPane(content);
        f.revalidate();
        f.repaint();
        // thewall.offscreen: the README screenshot script draws the window without putting it on screen.
        if (!f.isVisible() && !Boolean.getBoolean("thewall.offscreen")) f.setVisible(true);
    }

    // ---------- layout ----------

    /** A screen: the top bar (when signed in), then the body in a scroll pane. */
    public static JComponent screen(String active, JComponent body) {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        if (active != null) root.add(topBar(active), BorderLayout.NORTH);
        body.setBorder(new EmptyBorder(24, 28, 28, 28));
        root.add(scroll(body), BorderLayout.CENTER);
        return root;
    }

    private static JComponent topBar(String active) {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(BORDER);
                g.fillRect(0, getHeight() - 1, getWidth(), 1);
            }
        };
        bar.setBackground(SURFACE);
        bar.setBorder(new EmptyBorder(10, 20, 10, 16));

        JPanel left = row(10);
        left.add(logo(26));
        JLabel name = label("The Wall", Font.BOLD, 16, TEXT);
        left.add(name);
        left.add(Box.createHorizontalStrut(18));
        left.add(nav("My profile", "profile".equals(active), SocialProfileGUI::createProfileGUI));
        left.add(nav("People", "people".equals(active), UsersListGUI::createUsersListGUI));
        left.add(nav("Friends", "friends".equals(active), FriendsGUI::createFriendsGUI));
        bar.add(left, BorderLayout.WEST);

        JPanel right = row(10);
        Profile me = UserClient.profile;
        if (me != null) {
            right.add(avatar(me, 28));
            right.add(label("@" + me.getUsername(), Font.PLAIN, 13, MUTED));
        }
        JButton logout = button("Log out", Kind.GHOST);
        logout.addActionListener(e -> UserInput.makeLoginScreenVisible());
        right.add(logout);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private static JButton nav(String text, boolean active, Runnable go) {
        JButton b = button(text, active ? Kind.NAV_ACTIVE : Kind.GHOST);
        b.addActionListener(e -> go.run());
        return b;
    }

    public static JScrollPane scroll(JComponent c) {
        JPanel content = new FitWidth();
        content.add(c, BorderLayout.CENTER);
        JScrollPane sp = new JScrollPane(content, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(null);
        sp.getViewport().setBackground(c.getBackground() == null ? BG : c.getBackground());
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getVerticalScrollBar().setUI(new ThinScrollBar());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        sp.getVerticalScrollBar().setOpaque(false);
        return sp;
    }

    /** Keeps a screen as wide as the window. Without it, a narrow window cut off the right side. */
    private static final class FitWidth extends JPanel implements Scrollable {
        FitWidth() {
            super(new BorderLayout());
            setOpaque(false);
        }

        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int orientation, int direction) { return 16; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int orientation, int direction) { return r.height; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() {
            return getParent() != null && getParent().getHeight() > getPreferredSize().height;
        }
    }

    /** A vertical stack whose children fill the width. */
    public static JPanel stack(int gap) {
        JPanel p = new JPanel() {
            @Override public Component add(Component comp) {
                if (getComponentCount() > 0 && gap > 0) super.add(Box.createVerticalStrut(gap));
                if (comp instanceof JComponent) ((JComponent) comp).setAlignmentX(Component.LEFT_ALIGNMENT);
                return super.add(comp);
            }
        };
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        return p;
    }

    public static JPanel row(int gap) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, gap, 0));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0, -gap, 0, 0)); // FlowLayout puts a gap before the first item too
        return p;
    }

    /** A rounded panel on the surface color. */
    public static JPanel card(LayoutManager layout) {
        JPanel p = new JPanel(layout) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setColor(SURFACE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 16, 16));
                g2.setColor(BORDER);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 16, 16));
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(20, 22, 20, 22));
        return p;
    }

    // ---------- text ----------

    public static JLabel label(String text, int style, float size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(color);
        return l;
    }

    public static JLabel heading(String text) {
        return label(text, Font.BOLD, 24, TEXT);
    }

    public static JLabel muted(String text) {
        return label(text, Font.PLAIN, 13, MUTED);
    }

    public static JLabel section(String text) {
        return label(text.toUpperCase(), Font.BOLD, 11, MUTED);
    }

    /** Wrapping, read-only text (for an About Me). */
    public static JTextArea paragraph(String text) {
        JTextArea a = new JTextArea(text == null || text.isBlank() ? "Nothing here yet." : text);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setEditable(false);
        a.setFocusable(false);
        a.setOpaque(false);
        a.setForeground(TEXT);
        a.setFont(font(Font.PLAIN, 14));
        a.setBorder(null);
        return a;
    }

    /** An error or success message under a form. Empty until set. */
    public static JLabel status() {
        JLabel l = label(" ", Font.PLAIN, 13, DANGER);
        return l;
    }

    public static void error(JLabel status, String message) {
        status.setForeground(DANGER);
        status.setText(message);
    }

    public static void success(JLabel status, String message) {
        status.setForeground(SUCCESS);
        status.setText(message);
    }

    // ---------- inputs ----------

    public static <T extends JTextField> T field(T f) {
        f.setBackground(SURFACE_2);
        f.setForeground(TEXT);
        f.setCaretColor(TEXT);
        f.setSelectionColor(new Color(0x4A3F66));
        f.setSelectedTextColor(TEXT);
        f.setFont(font(Font.PLAIN, 14));
        f.setBorder(new RoundBorder(BORDER, 10, new Insets(9, 12, 9, 12)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, f.getPreferredSize().height));
        return f;
    }

    public static JTextArea textArea(JTextArea a, int rows) {
        a.setRows(rows);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setBackground(SURFACE_2);
        a.setForeground(TEXT);
        a.setCaretColor(TEXT);
        a.setFont(font(Font.PLAIN, 14));
        a.setBorder(new RoundBorder(BORDER, 10, new Insets(9, 12, 9, 12)));
        return a;
    }

    /** A label above a field. */
    public static JPanel labeled(String text, JComponent input) {
        JPanel p = stack(6);
        p.add(label(text, Font.BOLD, 13, TEXT));
        p.add(input);
        return p;
    }

    // ---------- buttons ----------

    public enum Kind { PRIMARY, SECONDARY, GHOST, NAV_ACTIVE, DANGER }

    public static JButton button(String text, Kind kind) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                ButtonModel m = getModel();
                Color fill = null;
                Color line = null;
                switch (kind) {
                    case PRIMARY:
                        fill = !isEnabled() ? SURFACE_2 : m.isRollover() ? ACCENT_HOVER : ACCENT;
                        break;
                    case SECONDARY:
                        fill = m.isRollover() && isEnabled() ? BORDER : SURFACE_2;
                        line = BORDER;
                        break;
                    case DANGER:
                        fill = m.isRollover() ? new Color(0x3A2227) : new Color(0x2A1C20);
                        line = new Color(0x5A2E36);
                        break;
                    case NAV_ACTIVE:
                        fill = SURFACE_2;
                        break;
                    default:
                        fill = m.isRollover() && isEnabled() ? SURFACE_2 : null;
                }
                if (fill != null) {
                    g2.setColor(fill);
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 10, 10));
                }
                if (line != null) {
                    g2.setColor(line);
                    g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 10, 10));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setRolloverEnabled(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setFont(font(Font.BOLD, 13));
        b.setForeground(kind == Kind.PRIMARY ? ON_ACCENT : kind == Kind.DANGER ? DANGER
                : kind == Kind.GHOST ? MUTED : TEXT);
        b.setBorder(new EmptyBorder(8, 14, 8, 14));
        if (kind == Kind.GHOST) {
            b.addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { b.setForeground(TEXT); }
                @Override public void mouseExited(MouseEvent e) { b.setForeground(MUTED); }
            });
        }
        return b;
    }

    // ---------- avatars, chips, logo ----------

    public static String initials(Profile p) {
        String n = p.getName() == null || p.getName().isBlank() ? p.getUsername() : p.getName().trim();
        String[] parts = n.split("\\s+");
        String s = parts[0].substring(0, 1);
        if (parts.length > 1) s += parts[parts.length - 1].substring(0, 1);
        return s.toUpperCase();
    }

    public static JComponent avatar(Profile p, int size) {
        // Fibonacci hashing spreads similar usernames over the 8 colors better than hashCode % 8.
        long h = p.getUsername().toLowerCase().hashCode() & 0xFFFFFFFFL;
        Color color = AVATAR_COLORS[(int) (((h * 0x9E3779B9L) & 0xFFFFFFFFL) >>> 29)];
        String text = initials(p);
        JComponent c = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setColor(color);
                g2.fillOval(0, 0, size - 1, size - 1);
                g2.setColor(Color.WHITE);
                g2.setFont(font(Font.BOLD, size * 0.38f));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(text, (size - fm.stringWidth(text)) / 2f, (size - fm.getHeight()) / 2f + fm.getAscent());
                g2.dispose();
            }
        };
        Dimension d = new Dimension(size, size);
        c.setPreferredSize(d);
        c.setMinimumSize(d);
        c.setMaximumSize(d);
        return c;
    }

    public static JComponent chip(String text) {
        JLabel l = new JLabel(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setColor(new Color(0x2A2438));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight()));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setFont(font(Font.PLAIN, 13));
        l.setForeground(ACCENT_HOVER);
        l.setBorder(new EmptyBorder(4, 11, 4, 11));
        return l;
    }

    /** A small badge next to someone in a list: "Friend", "Request sent"... */
    public static JLabel badge(String text, Color color) {
        JLabel l = label(text, Font.BOLD, 12, color);
        l.setBorder(new RoundBorder(color.darker().darker(), 999, new Insets(3, 9, 3, 9)));
        return l;
    }

    public static JComponent logo(int size) {
        JComponent c = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setColor(ACCENT);
                g2.fill(new RoundRectangle2D.Float(0, 0, size - 1, size - 1, size * 0.3f, size * 0.3f));
                // three rows of bricks: "the wall"
                g2.setColor(ON_ACCENT);
                float pad = size * 0.2f, gap = size * 0.07f;
                float h = (size - 2 * pad - 2 * gap) / 3f, w = size - 2 * pad;
                for (int r = 0; r < 3; r++) {
                    float y = pad + r * (h + gap);
                    if (r % 2 == 0) {
                        g2.fill(new RoundRectangle2D.Float(pad, y, w * 0.48f, h, 2, 2));
                        g2.fill(new RoundRectangle2D.Float(pad + w * 0.52f, y, w * 0.48f, h, 2, 2));
                    } else {
                        g2.fill(new RoundRectangle2D.Float(pad, y, w * 0.22f, h, 2, 2));
                        g2.fill(new RoundRectangle2D.Float(pad + w * 0.26f, y, w * 0.48f, h, 2, 2));
                        g2.fill(new RoundRectangle2D.Float(pad + w * 0.78f, y, w * 0.22f, h, 2, 2));
                    }
                }
                g2.dispose();
            }
        };
        Dimension d = new Dimension(size, size);
        c.setPreferredSize(d);
        c.setMaximumSize(d);
        return c;
    }

    /** A person in a list: avatar, name, @username and an optional line under it. */
    public static JPanel personRow(Profile p, String detail) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.add(avatar(p, 38), BorderLayout.WEST);
        JPanel text = stack(2);
        text.add(label(p.getName() == null ? p.getUsername() : p.getName(), Font.BOLD, 14, TEXT));
        text.add(muted("@" + p.getUsername() + (detail == null || detail.isBlank() ? "" : "  ·  " + detail)));
        JPanel middle = new JPanel(new GridBagLayout());
        middle.setOpaque(false);
        middle.add(text);
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(middle, BorderLayout.WEST);
        row.add(holder, BorderLayout.CENTER);
        return row;
    }

    public static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    /** A rounded outline with padding, for fields and badges. */
    public static final class RoundBorder extends AbstractBorder {
        private final Color color;
        private final int radius;
        private final Insets insets;

        public RoundBorder(Color color, int radius, Insets insets) {
            this.color = color;
            this.radius = radius;
            this.insets = insets;
        }

        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = smooth(g);
            boolean focused = c instanceof JTextField && c.hasFocus() || c instanceof JTextArea && c.hasFocus();
            g2.setColor(focused ? ACCENT : color);
            int r = Math.min(radius, h);
            g2.draw(new RoundRectangle2D.Float(x, y, w - 1, h - 1, r, r));
            g2.dispose();
        }

        @Override public Insets getBorderInsets(Component c) {
            return new Insets(insets.top, insets.left, insets.bottom, insets.right);
        }

        // Labels ask through this one; without it the padding is ignored and text gets clipped.
        @Override public Insets getBorderInsets(Component c, Insets i) {
            i.set(insets.top, insets.left, insets.bottom, insets.right);
            return i;
        }
    }

    private static final class ThinScrollBar extends BasicScrollBarUI {
        @Override protected void configureScrollBarColors() {
            thumbColor = BORDER;
            trackColor = BG;
        }

        @Override protected JButton createDecreaseButton(int o) { return zero(); }
        @Override protected JButton createIncreaseButton(int o) { return zero(); }

        private JButton zero() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }

        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(BG);
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = smooth(g);
            g2.setColor(thumbColor);
            g2.fill(new RoundRectangle2D.Float(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 6, 6));
            g2.dispose();
        }
    }
}
