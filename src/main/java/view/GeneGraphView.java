package view;

import interface_adapter.visualize_genes.GeneGraphViewModel;
import interface_adapter.visualize_genes.VisualizeGenesController;
import interface_adapter.visualize_genes.RelatedPapersNavigator;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;

/** Compact graph workspace. Selection details float above the canvas without moving the camera. */
public final class GeneGraphView extends JPanel {
    private static final Color BACKGROUND = new Color(30, 30, 30);
    private static final Color SURFACE = new Color(38, 38, 38);
    private static final Color BORDER = new Color(60, 60, 63);
    private static final Color TEXT = new Color(218, 218, 221);
    private static final Color MUTED = new Color(151, 151, 159);
    private static final Color ACCENT = new Color(179, 161, 237);
    private final GeneGraphViewModel model;
    private final VisualizeGenesController controller;
    private final RelatedPapersNavigator relatedPapersNavigator;
    private final JLabel heading = new JLabel("Gene graph");
    private final JTextArea description = textArea();
    private final JTextArea details = textArea();
    private final JTextArea status = textArea();
    private final JLabel count = new JLabel(" ");
    private final JComboBox<GeneGraphViewModel.Node> selection = new JComboBox<>();
    private final JButton refresh = new JButton("Refresh");
    private final JButton reset = new JButton("Rearrange");
    private final JButton fit = new JButton("Fit");
    private final JButton zoomIn = new JButton("+");
    private final JButton zoomOut = new JButton("−");
    private final JButton motion = new JButton("Motion on");
    private final JButton relatedPapers = new JButton("View related papers");
    private final JPanel detailCard = new JPanel(new BorderLayout(0, 12));
    private final GeneGraphPanel canvas;
    private String username;
    private boolean updating;

    public GeneGraphView(GeneGraphViewModel model, VisualizeGenesController controller) {
        this(model, controller, null);
    }

    public GeneGraphView(GeneGraphViewModel model, VisualizeGenesController controller,
                         RelatedPapersNavigator relatedPapersNavigator) {
        this.model = model;
        this.controller = controller;
        this.relatedPapersNavigator = relatedPapersNavigator;
        canvas = new GeneGraphPanel(this::selectNode);
        setName("graph.panel");
        setLayout(new BorderLayout(0, 0));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(0, 0, 0, 0));
        heading.setFont(font(Font.BOLD, 17));
        heading.setForeground(TEXT);
        heading.setName("graph.title");
        description.setName("graph.description");
        description.setRows(2);
        description.setFont(font(Font.PLAIN, 11));
        description.setForeground(MUTED);
        JPanel top = panel(new BorderLayout(0, 9));
        top.setBorder(new EmptyBorder(17, 20, 10, 20));
        JPanel introduction = panel(new BorderLayout(0, 6));
        introduction.add(heading, BorderLayout.NORTH);
        introduction.add(description, BorderLayout.CENTER);
        top.add(introduction, BorderLayout.NORTH);

        JPanel toolbar = panel(new BorderLayout(8, 0));
        selection.setName("graph.selection");
        selection.setPreferredSize(new Dimension(166, 30));
        selection.setBackground(SURFACE);
        selection.setForeground(TEXT);
        selection.setFont(font(Font.PLAIN, 12));
        selection.setBorder(BorderFactory.createLineBorder(BORDER));
        selection.setUI(new BasicComboBoxUI() {
            @Override public void paintCurrentValueBackground(Graphics graphics, Rectangle bounds, boolean focused) {
                graphics.setColor(SURFACE);
                graphics.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
            @Override public void paintCurrentValue(Graphics graphics, Rectangle bounds, boolean focused) {
                Component label = comboBox.getRenderer().getListCellRendererComponent(
                        listBox, comboBox.getSelectedItem(), -1, false, false);
                label.setBackground(SURFACE);
                label.setForeground(comboBox.isEnabled() && comboBox.getSelectedItem() != null ? TEXT : MUTED);
                currentValuePane.paintComponent(graphics, label, comboBox,
                        bounds.x, bounds.y, bounds.width, bounds.height, true);
            }
            @Override protected JButton createArrowButton() {
                JButton arrow = styledButton(new JButton("⌄"));
                arrow.setPreferredSize(new Dimension(24, 24));
                arrow.setBorder(new EmptyBorder(0, 0, 0, 0));
                return arrow;
            }
        });
        selection.setRenderer((list, value, index, selected, focus) -> {
            JLabel label = new JLabel(value == null ? "Find a gene…" : value.getLabel());
            label.setOpaque(true);
            label.setFont(font(Font.PLAIN, 12));
            label.setBorder(new EmptyBorder(6, 9, 6, 9));
            label.setBackground(selected && index >= 0 ? new Color(66, 57, 86) : SURFACE);
            label.setForeground(value == null ? MUTED : TEXT);
            return label;
        });
        selection.getAccessibleContext().setAccessibleName("Select a gene to inspect its connections");
        toolbar.add(selection, BorderLayout.WEST);
        JPanel actions = panel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        button(actions, motion, "motion", "Pause or resume the settling motion", () -> {
            canvas.setMotionEnabled(!canvas.isMotionEnabled());
            motion.setText(canvas.isMotionEnabled() ? "Motion on" : "Motion off");
            motion.setForeground(canvas.isMotionEnabled() ? ACCENT : MUTED);
        });
        motion.setForeground(ACCENT);
        button(actions, reset, "reset", "Rearrange the network", canvas::resetLayout);
        button(actions, fit, "fit", "Fit the entire graph", canvas::fitToView);
        button(actions, zoomOut, "zoomOut", "Zoom out", () -> canvas.zoom(1 / 1.2));
        button(actions, zoomIn, "zoomIn", "Zoom in", () -> canvas.zoom(1.2));
        button(actions, refresh, "refresh", "Reload the current user's graph", this::refreshGraph);
        toolbar.add(actions, BorderLayout.EAST);
        top.add(toolbar, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        configureDetailCard();
        JLayeredPane stage = new JLayeredPane() {
            @Override public void doLayout() {
                canvas.setBounds(0, 0, getWidth(), getHeight());
                int width = Math.min(230, Math.max(180, getWidth() - 36));
                int height = Math.min(320, Math.max(160, getHeight() - 36));
                detailCard.setBounds(Math.max(0, getWidth() - width - 18),
                        Math.max(0, getHeight() - height - 18), width, height);
            }
        };
        stage.setName("graph.stage");
        stage.setOpaque(true);
        stage.setBackground(BACKGROUND);
        stage.setPreferredSize(new Dimension(720, 490));
        stage.add(canvas, JLayeredPane.DEFAULT_LAYER);
        stage.add(detailCard, JLayeredPane.PALETTE_LAYER);
        add(stage, BorderLayout.CENTER);

        JPanel footer = panel(new BorderLayout(0, 5));
        footer.setBorder(new EmptyBorder(9, 20, 13, 20));
        JPanel summary = panel(new BorderLayout());
        JLabel hint = new JLabel("Drag nodes to arrange · Drag background to pan · Scroll to zoom");
        hint.setFont(font(Font.PLAIN, 10));
        hint.setForeground(MUTED);
        summary.add(hint, BorderLayout.WEST);
        count.setName("graph.count");
        count.setFont(font(Font.PLAIN, 11));
        count.setForeground(MUTED);
        summary.add(count, BorderLayout.EAST);
        footer.add(summary, BorderLayout.NORTH);
        status.setName("graph.status");
        status.setRows(2);
        status.setForeground(new Color(223, 192, 131));
        status.setFont(font(Font.PLAIN, 11));
        footer.add(status, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
        selection.addActionListener(event -> {
            if (!updating) {
                GeneGraphViewModel.Node node = (GeneGraphViewModel.Node) selection.getSelectedItem();
                selectNode(node == null ? null : node.getId());
            }
        });
        model.addListener(this::render);
        render();
    }

    private void configureDetailCard() {
        detailCard.setName("graph.detailCard");
        detailCard.setBackground(SURFACE);
        detailCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(13, 14, 13, 14)));
        JPanel header = panel(new BorderLayout());
        header.setBackground(SURFACE);
        JLabel title = new JLabel("GENE DETAILS");
        title.setFont(font(Font.BOLD, 10));
        title.setForeground(MUTED);
        header.add(title, BorderLayout.WEST);
        JButton close = styledButton(new JButton("×"));
        close.setName("graph.closeDetails");
        close.setToolTipText("Clear selection");
        close.getAccessibleContext().setAccessibleName("Close gene details");
        close.setBorder(new EmptyBorder(0, 5, 0, 5));
        close.addActionListener(event -> selectNode(null));
        header.add(close, BorderLayout.EAST);
        detailCard.add(header, BorderLayout.NORTH);
        details.setName("graph.details");
        details.setFont(font(Font.PLAIN, 12));
        details.setForeground(TEXT);
        details.setBackground(SURFACE);
        details.setOpaque(true);
        JScrollPane scroll = new JScrollPane(details);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setBackground(SURFACE);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        JScrollBar bar = scroll.getVerticalScrollBar();
        bar.setPreferredSize(new Dimension(7, 0));
        bar.setUnitIncrement(16);
        bar.setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() { thumbColor = BORDER; trackColor = SURFACE; }
            @Override protected JButton createDecreaseButton(int orientation) { return zeroButton(); }
            @Override protected JButton createIncreaseButton(int orientation) { return zeroButton(); }
            private JButton zeroButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                return button;
            }
        });
        detailCard.add(scroll, BorderLayout.CENTER);
        styledButton(relatedPapers);
        relatedPapers.setName("graph.relatedPapers");
        relatedPapers.setToolTipText(relatedPapersNavigator == null
                ? "The saved-paper library has not been connected yet." : "View papers linked to this gene");
        relatedPapers.addActionListener(event -> {
            GeneGraphViewModel.Node node = (GeneGraphViewModel.Node) selection.getSelectedItem();
            if (username != null && node != null && relatedPapersNavigator != null) {
                relatedPapersNavigator.openForGene(node.getId(), node.getLabel());
            }
        });
        detailCard.add(relatedPapers, BorderLayout.SOUTH);
        detailCard.setVisible(false);
    }

    /** Called on login/logout. No previous account's graph remains on screen. */
    public void sessionChanged(String name) {
        username = name == null || name.isBlank() ? null : name;
        model.clear();
    }

    /** Load only when the user opens the graph tab. */
    public void activate() {
        if (username != null && !model.isLoaded()) { refreshGraph(); }
    }

    private void refreshGraph() {
        if (username != null) { controller.execute(username); }
    }

    private void render() {
        heading.setText(model.isLoaded() ? model.getTitle() : "Gene graph");
        description.setText(model.isSample() ? "DEMO DATA · " + model.getDescription() : model.getDescription());
        updating = true;
        selection.removeAllItems();
        model.getNodes().forEach(selection::addItem);
        selection.setSelectedIndex(-1);
        updating = false;
        canvas.setGraph(model.getNodes(), model.getEdges());
        selectNode(null);
        boolean hasNodes = !model.getNodes().isEmpty();
        selection.setEnabled(hasNodes);
        reset.setEnabled(hasNodes);
        fit.setEnabled(hasNodes);
        zoomIn.setEnabled(hasNodes);
        zoomOut.setEnabled(hasNodes);
        motion.setEnabled(hasNodes);
        refresh.setEnabled(username != null);
        int genes = model.getNodes().size();
        int relationships = model.getEdges().size();
        count.setText(model.isLoaded() ? genes + (genes == 1 ? " gene · " : " genes · ")
                + relationships + (relationships == 1 ? " relationship" : " relationships") : " ");
        status.setText(model.getStatus());
        if (!model.isLoaded() && model.getStatus().isEmpty()) {
            status.setText(username == null ? "Sign in to view a gene graph." : "Open this tab to load your gene graph.");
        }
        // Routine save feedback stays out of the canvas; failures and stale-data notices remain visible.
        status.setVisible(!model.isLoaded() || !model.getStatus().equals(
                "Graph loaded. A snapshot is saved for this account."));
        revalidate();
        repaint();
    }

    private void selectNode(String id) {
        GeneGraphViewModel.Node selected = model.getNodes().stream()
                .filter(node -> node.getId().equals(id)).findFirst().orElse(null);
        updating = true;
        selection.setSelectedItem(selected);
        updating = false;
        canvas.setSelectedNode(selected == null ? null : selected.getId());
        relatedPapers.setEnabled(username != null && selected != null && relatedPapersNavigator != null);
        detailCard.setVisible(selected != null);
        if (selected == null) {
            details.setText("");
            repaint();
            return;
        }
        StringBuilder text = new StringBuilder(selected.getLabel()).append("\nID: ")
                .append(selected.getId()).append("\n\n").append(selected.getDescription())
                .append("\n\nCONNECTIONS\n");
        int connections = 0;
        for (GeneGraphViewModel.Edge edge : model.getEdges()) {
            if (edge.touches(selected.getId())) {
                text.append("\n").append(label(edge.getSourceId()))
                        .append(edge.isDirected() ? " → " : " — ")
                        .append(label(edge.getTargetId())).append("\n")
                        .append(edge.getLabel()).append("\n");
                connections++;
            }
        }
        if (connections == 0) { text.append("\nNo recorded connections."); }
        details.setText(text.toString());
        details.setCaretPosition(0);
        detailCard.revalidate();
        repaint();
    }

    private String label(String id) {
        return model.getNodes().stream().filter(node -> node.getId().equals(id))
                .map(GeneGraphViewModel.Node::getLabel).findFirst().orElse(id);
    }

    private static Font font(int style, int size) { return new Font(Font.SANS_SERIF, style, size); }

    private static JPanel panel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(BACKGROUND);
        return panel;
    }

    private static JTextArea textArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setForeground(TEXT);
        area.setFont(font(Font.PLAIN, 12));
        return area;
    }

    private static JButton styledButton(JButton button) {
        button.setUI(new BasicButtonUI() {
            @Override protected void paintText(Graphics graphics, JComponent component, Rectangle bounds, String text) {
                if (component.isEnabled()) { super.paintText(graphics, component, bounds, text); }
                else {
                    graphics.setColor(new Color(103, 103, 111));
                    graphics.drawString(text, bounds.x, bounds.y + graphics.getFontMetrics().getAscent());
                }
            }
        });
        button.setFont(font(Font.PLAIN, 11));
        button.setForeground(TEXT);
        button.setBackground(SURFACE);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(6, 9, 6, 9)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static void button(JPanel panel, JButton button, String name, String hint, Runnable action) {
        styledButton(button);
        button.setName("graph." + name);
        button.setToolTipText(hint);
        button.getAccessibleContext().setAccessibleName(hint);
        button.addActionListener(event -> action.run());
        panel.add(button);
    }
}
