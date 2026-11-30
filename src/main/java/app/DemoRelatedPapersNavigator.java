package app;

import interface_adapter.visualize_genes.RelatedPapersNavigator;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/** Disposable navigation demonstration; the team's saved-paper use case replaces this adapter. */
public final class DemoRelatedPapersNavigator implements RelatedPapersNavigator {
    private static final Color BACKGROUND = new Color(30, 30, 30);
    private static final Color SURFACE = new Color(38, 38, 38);
    private static final Color BORDER = new Color(60, 60, 63);
    private static final Color TEXT = new Color(218, 218, 221);
    private static final Color MUTED = new Color(151, 151, 159);
    private static final List<ExamplePaper> EXAMPLES = List.of(
            new ExamplePaper("Example paper 01: A and B", List.of("DEMO-A", "DEMO-B"),
                    "A fictional paper tagged with Gene A and Gene B. It appears from either node to show "
                            + "how one paper can belong to more than one gene category."),
            new ExamplePaper("Example paper 02: A and C", List.of("DEMO-A", "DEMO-C"),
                    "A fictional paper tagged with Gene A and Gene C. This example illustrates navigation only; "
                            + "it does not report a biological relationship."),
            new ExamplePaper("Example paper 03: D and E", List.of("DEMO-D", "DEMO-E"),
                    "A fictional paper tagged with Gene D and Gene E. The team's saved-paper feature will "
                            + "supply real titles, abstracts, and gene tags after integration."));
    private final Supplier<String> currentUser;

    public DemoRelatedPapersNavigator(Supplier<String> currentUser) {
        this.currentUser = Objects.requireNonNull(currentUser);
    }

    @Override public void openForGene(String geneId, String geneLabel) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> openForGene(geneId, geneLabel));
            return;
        }
        String username = currentUser.get();
        if (username == null || username.isBlank() || GraphicsEnvironment.isHeadless()) { return; }
        Window owner = KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();
        JDialog dialog = new JDialog(owner, "Example related papers", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setContentPane(buildPreview(geneId, geneLabel));
        dialog.pack();
        dialog.setMinimumSize(new Dimension(620, 420));
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }

    /** Builds the same fictional example screen without opening a native window or writing account data. */
    public JPanel buildPreview(String geneId, String geneLabel) {
        JPanel root = panel(new BorderLayout(0, 16));
        root.setName("relatedPapers.panel");
        root.setBorder(new EmptyBorder(20, 22, 18, 22));
        root.setPreferredSize(new Dimension(740, 480));
        JPanel header = panel(new BorderLayout(0, 10));
        JTextArea gene = textArea("relatedPapers.gene");
        gene.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
        gene.setText((geneLabel == null || geneLabel.isBlank() ? "Selected gene" : geneLabel)
                + "\nGene ID: " + (geneId == null ? "(none)" : geneId));
        gene.setRows(2);
        header.add(gene, BorderLayout.NORTH);
        JTextArea notice = textArea("relatedPapers.notice");
        notice.setForeground(new Color(210, 193, 244));
        notice.setText("DEMO DATA · Fictional papers; this is not your saved library.");
        notice.setRows(2);
        header.add(notice, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        List<ExamplePaper> examples = EXAMPLES.stream().filter(paper -> geneId != null && paper.geneIds.contains(geneId))
                .collect(Collectors.toList());
        DefaultListModel<ExamplePaper> model = new DefaultListModel<>();
        examples.forEach(model::addElement);
        JList<ExamplePaper> papers = new JList<>(model);
        papers.setName("relatedPapers.list");
        papers.setBackground(SURFACE);
        papers.setForeground(TEXT);
        papers.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        papers.setCellRenderer((list, paper, index, selected, focus) -> {
            JTextArea row = textArea(null);
            row.setText(paper.title);
            row.setOpaque(true);
            row.setBackground(selected ? new Color(65, 56, 84) : SURFACE);
            row.setBorder(new EmptyBorder(12, 12, 12, 12));
            row.setRows(2);
            return row;
        });
        papers.getAccessibleContext().setAccessibleName("Fictional papers tagged with the selected gene");
        JTextArea details = textArea("relatedPapers.details");
        details.setBorder(new EmptyBorder(14, 15, 14, 15));
        details.setBackground(SURFACE);
        details.setOpaque(true);
        details.setText("No example papers are tagged with this gene.\n\n"
                + "This is an empty demonstration result, not a search of your saved library.");
        papers.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && papers.getSelectedValue() != null) {
                ExamplePaper paper = papers.getSelectedValue();
                details.setText(paper.title + "\n\n" + paper.summary
                        + "\n\nExample gene tags:\n" + String.join(", ", paper.geneIds));
                details.setCaretPosition(0);
            }
        });
        JPanel content = panel(new BorderLayout(12, 0));
        JScrollPane listScroll = scroll(papers);
        listScroll.setPreferredSize(new Dimension(245, 260));
        content.add(listScroll, BorderLayout.WEST);
        content.add(scroll(details), BorderLayout.CENTER);
        root.add(content, BorderLayout.CENTER);
        if (!model.isEmpty()) { papers.setSelectedIndex(0); }

        JPanel footer = panel(new BorderLayout());
        JLabel count = new JLabel(examples.size() + (examples.size() == 1 ? " example paper" : " example papers"));
        count.setForeground(MUTED);
        count.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        footer.add(count, BorderLayout.WEST);
        JButton close = new JButton("Close");
        close.setName("relatedPapers.close");
        close.setUI(new BasicButtonUI());
        close.setBackground(SURFACE);
        close.setForeground(TEXT);
        close.setFocusPainted(false);
        close.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(7, 18, 7, 18)));
        Action dismiss = new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) {
                Window window = SwingUtilities.getWindowAncestor(root);
                if (window != null) { window.dispose(); }
            }
        };
        close.addActionListener(dismiss);
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "close");
        root.getActionMap().put("close", dismiss);
        footer.add(close, BorderLayout.EAST);
        root.add(footer, BorderLayout.SOUTH);
        return root;
    }

    private static JPanel panel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(BACKGROUND);
        return panel;
    }
    private static JTextArea textArea(String name) {
        JTextArea area = new JTextArea();
        area.setName(name);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setForeground(TEXT);
        area.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        return area;
    }
    private static JScrollPane scroll(Component content) {
        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.getViewport().setBackground(SURFACE);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        return scroll;
    }
    private static final class ExamplePaper {
        private final String title;
        private final List<String> geneIds;
        private final String summary;
        private ExamplePaper(String title, List<String> geneIds, String summary) {
            this.title = title;
            this.geneIds = geneIds;
            this.summary = summary;
        }
    }
}
