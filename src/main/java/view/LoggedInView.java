package view;

import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.logged_in.LoggedInViewModelListener;
import interface_adapter.logout.LogoutController;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.ButtonUI;
import javax.swing.plaf.TabbedPaneUI;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import java.awt.*;
import java.util.function.Consumer;

/** The account demo's destination after login, ready for the team's workspace integration. */
public class LoggedInView extends JPanel implements LoggedInViewModelListener {
    private final LoggedInViewModel model;
    private final JLabel username = new JLabel();
    private final JButton logout = new JButton("Log out");
    private LogoutController controller;
    private final Consumer<String> sessionChanged;
    private final JPanel heading;
    private final JComponent content;
    private final Border regularContentBorder;
    private final Color regularBackground = getBackground();
    private final Color regularUsernameColor = username.getForeground();
    private final Color regularContentBackground;
    private final Color regularContentForeground;
    private final ButtonUI regularButtonUI = logout.getUI();
    private final Border regularButtonBorder = logout.getBorder();
    private final Color regularButtonBackground = logout.getBackground();
    private final Color regularButtonForeground = logout.getForeground();
    private final boolean regularButtonOpaque = logout.isOpaque();
    private final boolean regularButtonFocusPainted = logout.isFocusPainted();
    private final TabbedPaneUI regularTabUI;
    private final Color[] regularTabBackgrounds;
    private final Color[] regularTabForegrounds;
    private boolean graphTheme;

    public LoggedInView(LoggedInViewModel model) {
        this(model, null, username -> { });
    }

    public LoggedInView(LoggedInViewModel model, JComponent content, Consumer<String> sessionChanged) {
        this.model = model;
        this.sessionChanged = sessionChanged;
        this.content = content;
        regularContentBackground = content == null ? null : content.getBackground();
        regularContentForeground = content == null ? null : content.getForeground();
        JTabbedPane tabs = content instanceof JTabbedPane ? (JTabbedPane) content : null;
        regularTabUI = tabs == null ? null : tabs.getUI();
        regularTabBackgrounds = new Color[tabs == null ? 0 : tabs.getTabCount()];
        regularTabForegrounds = new Color[regularTabBackgrounds.length];
        for (int i = 0; i < regularTabBackgrounds.length; i++) {
            regularTabBackgrounds[i] = tabs.getBackgroundAt(i);
            regularTabForegrounds[i] = tabs.getForegroundAt(i);
        }
        model.addListener(this);
        setLayout(new BorderLayout());
        JPanel form = AccountViewSupport.form("Research workspace", "You are signed in.");
        username.setName("session.username");
        username.setAlignmentX(Component.LEFT_ALIGNMENT);
        username.setPreferredSize(new Dimension(490, 24));
        username.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        form.add(username);
        form.add(Box.createVerticalStrut(28));
        logout.setName("session.logout");
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.addActionListener(event -> controller.execute());
        form.add(logout);
        form.add(Box.createVerticalGlue());
        if (content == null) {
            heading = null;
            regularContentBorder = null;
            add(form);
        }
        else {
            heading = new JPanel(new BorderLayout(10, 0));
            heading.setBorder(BorderFactory.createEmptyBorder(16, 24, 10, 24));
            heading.add(username, BorderLayout.CENTER);
            heading.add(logout, BorderLayout.EAST);
            add(heading, BorderLayout.NORTH);
            content.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEmptyBorder(0, 24, 20, 24), content.getBorder()));
            regularContentBorder = content.getBorder();
            add(content, BorderLayout.CENTER);
        }
    }

    public void setLogoutController(LogoutController controller) { this.controller = controller; }

    /** Themes only this workspace; account and comment screens keep their original appearance. */
    public void setGraphTheme(boolean dark) {
        if (graphTheme == dark || content == null) { return; }
        graphTheme = dark;
        Color chrome = new Color(0x252525);
        Color text = new Color(0xd6d6d6);
        setBackground(dark ? chrome : regularBackground);
        heading.setBackground(dark ? chrome : regularBackground);
        username.setForeground(dark ? text : regularUsernameColor);
        logout.setUI(dark ? new BasicButtonUI() : regularButtonUI);
        logout.setBackground(dark ? new Color(0x313131) : regularButtonBackground);
        logout.setForeground(dark ? text : regularButtonForeground);
        logout.setOpaque(dark || regularButtonOpaque);
        logout.setFocusPainted(dark ? false : regularButtonFocusPainted);
        logout.setBorder(dark ? BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x484848)),
                BorderFactory.createEmptyBorder(5, 12, 5, 12)) : regularButtonBorder);
        content.setBorder(dark ? BorderFactory.createEmptyBorder() : regularContentBorder);
        content.setBackground(dark ? chrome : regularContentBackground);
        content.setForeground(dark ? text : regularContentForeground);
        if (content instanceof JTabbedPane) {
            JTabbedPane tabs = (JTabbedPane) content;
            tabs.setUI(dark ? new GraphTabsUI() : regularTabUI);
            for (int i = 0; i < tabs.getTabCount(); i++) {
                tabs.setBackgroundAt(i, dark ? chrome : regularTabBackgrounds[i]);
                tabs.setForegroundAt(i, dark ? text : regularTabForegrounds[i]);
            }
        }
        revalidate();
        repaint();
    }

    /** A local tab painter avoids light native macOS gutters around the dark graph. */
    private static final class GraphTabsUI extends BasicTabbedPaneUI {
        @Override protected void installDefaults() {
            super.installDefaults();
            tabInsets = new Insets(10, 16, 10, 16);
            tabAreaInsets = new Insets(0, 12, 0, 12);
            contentBorderInsets = new Insets(0, 0, 0, 0);
            selectedTabPadInsets = new Insets(0, 0, 0, 0);
        }

        @Override protected void paintTabBackground(Graphics graphics, int placement, int index,
                                                     int x, int y, int width, int height, boolean selected) {
            graphics.setColor(new Color(selected ? 0x1e1e1e : 0x252525));
            graphics.fillRect(x, y, width, height);
        }

        @Override protected void paintTabBorder(Graphics graphics, int placement, int index,
                                                 int x, int y, int width, int height, boolean selected) {
            if (selected) {
                graphics.setColor(new Color(0xb3a1ed));
                graphics.fillRect(x + 12, y + height - 2, width - 24, 2);
            }
        }

        @Override protected void paintContentBorder(Graphics graphics, int placement, int selectedIndex) { }

        @Override protected void paintFocusIndicator(Graphics graphics, int placement, Rectangle[] rectangles,
                                                      int index, Rectangle icon, Rectangle text, boolean selected) { }

        @Override protected int getTabLabelShiftX(int placement, int index, boolean selected) { return 0; }
        @Override protected int getTabLabelShiftY(int placement, int index, boolean selected) { return 0; }
    }

    @Override
    public void stateChanged() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::stateChanged);
            return;
        }
        username.setText("Signed in as " + model.getState().getUsername());
        sessionChanged.accept(model.getState().getUsername());
    }
}
