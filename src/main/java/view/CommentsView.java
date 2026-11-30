package view;

import entity.CommentVisibility;
import interface_adapter.comments.CommentsController;
import interface_adapter.comments.CommentsViewModel;
import interface_adapter.comments.PaperDetails;
import use_case.comments.CommentOutputData;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/** Paper comments and private notes, with distinct saved visibility and author-only editing. */
public final class CommentsView extends JPanel {
    private final CommentsViewModel model;
    private final CommentsController controller;
    private final Predicate<String> confirm;
    private final JComboBox<PaperDetails> papers;
    private final JComboBox<CommentVisibility> visibility = new JComboBox<>(CommentVisibility.values());
    private final JTextArea abstractText = new JTextArea();
    private final JLabel privacy = new JLabel();
    private final DefaultListModel<CommentOutputData.Entry> rows = new DefaultListModel<>();
    private final JList<CommentOutputData.Entry> list = new JList<>(rows);
    private final JTextArea editor = new JTextArea(4, 40);
    private final JLabel editing = new JLabel("New comment");
    private final JLabel count = new JLabel("No comments yet.");
    private final JLabel status = new JLabel(" ");
    private final JButton add = new JButton("Add");
    private final JButton save = new JButton("Save changes");
    private final JButton delete = new JButton("Delete");
    private final JButton fresh = new JButton("New");
    private final JButton refresh = new JButton("Refresh");
    private boolean updating;
    private String currentUser = "";
    private String baseline = "";
    private CommentOutputData.Entry selected;
    private PaperDetails currentPaper;
    private CommentVisibility currentVisibility = CommentVisibility.PRIVATE;

    public CommentsView(CommentsViewModel model, CommentsController controller, List<PaperDetails> papers) {
        this(model, controller, papers, null);
    }

    /** The confirmation callback lets tests verify cancel/delete without a native dialog. */
    public CommentsView(CommentsViewModel model, CommentsController controller,
                        List<PaperDetails> paperChoices, Predicate<String> confirm) {
        this.model = model;
        this.controller = controller;
        this.confirm = confirm == null ? message -> JOptionPane.showConfirmDialog(this, message,
                "Paper comments", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION : confirm;
        this.papers = new JComboBox<>(paperChoices.toArray(new PaperDetails[0]));
        currentPaper = (PaperDetails) papers.getSelectedItem();
        setName("comments.panel");
        setLayout(new BorderLayout(0, 12));
        setBorder(new EmptyBorder(12, 0, 0, 0));
        buildHeader();
        buildList();
        buildEditor();
        bindActions();
        model.addListener(this::stateChanged);
        updatePaperDescription();
        updatePrivacyDescription();
        updateControls();
    }

    private void buildHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Paper comments");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 21f));
        title.setAlignmentX(LEFT_ALIGNMENT);
        header.add(title);
        header.add(Box.createVerticalStrut(10));
        papers.setName("comments.paper");
        papers.setAlignmentX(LEFT_ALIGNMENT);
        papers.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        header.add(papers);
        header.add(Box.createVerticalStrut(8));
        abstractText.setName("comments.abstract");
        abstractText.setEditable(false);
        abstractText.setLineWrap(true);
        abstractText.setWrapStyleWord(true);
        abstractText.setOpaque(false);
        abstractText.setFont(getFont());
        abstractText.setRows(3);
        abstractText.setAlignmentX(LEFT_ALIGNMENT);
        JScrollPane abstractScroll = new JScrollPane(abstractText,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        abstractScroll.setName("comments.abstractScroll");
        abstractScroll.setAlignmentX(LEFT_ALIGNMENT);
        abstractScroll.setPreferredSize(new Dimension(720, 64));
        abstractScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        abstractScroll.setMinimumSize(new Dimension(0, 64));
        abstractScroll.setBorder(BorderFactory.createEmptyBorder());
        abstractScroll.getViewport().setOpaque(false);
        abstractScroll.setOpaque(false);
        header.add(abstractScroll);
        JPanel mode = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        mode.setAlignmentX(LEFT_ALIGNMENT);
        mode.add(new JLabel("View:  "));
        visibility.setName("comments.visibility");
        visibility.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                setText(value == CommentVisibility.PRIVATE ? "Private notes" : "Shared comments");
                return this;
            }
        });
        mode.add(visibility);
        header.add(mode);
        header.add(Box.createVerticalStrut(8));
        privacy.setAlignmentX(LEFT_ALIGNMENT);
        privacy.setName("comments.privacy");
        privacy.setPreferredSize(new Dimension(720, 24));
        privacy.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        header.add(privacy);
        add(header, BorderLayout.NORTH);
    }

    private void buildList() {
        JPanel center = new JPanel(new BorderLayout(0, 5));
        count.setName("comments.count");
        center.add(count, BorderLayout.NORTH);
        list.setName("comments.list");
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setFixedCellWidth(1);
        list.setFixedCellHeight(82);
        list.setCellRenderer(new CommentRenderer());
        JScrollPane scroll = new JScrollPane(list);
        scroll.setPreferredSize(new Dimension(720, 185));
        center.add(scroll, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private void buildEditor() {
        JPanel bottom = new JPanel(new BorderLayout(0, 7));
        editing.setName("comments.editing");
        bottom.add(editing, BorderLayout.NORTH);
        editor.setName("comments.text");
        editor.setLineWrap(true);
        editor.setWrapStyleWord(true);
        editor.setFont(getFont());
        editor.setBorder(new EmptyBorder(7, 7, 7, 7));
        bottom.add(new JScrollPane(editor), BorderLayout.CENTER);
        JPanel footer = new JPanel(new BorderLayout(0, 6));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton[] actions = {fresh, add, save, delete, refresh};
        String[] names = {"new", "add", "edit", "delete", "refresh"};
        for (int i = 0; i < actions.length; i++) {
            actions[i].setName("comments." + names[i]);
            buttons.add(actions[i]);
        }
        footer.add(buttons, BorderLayout.NORTH);
        status.setName("comments.status");
        status.setPreferredSize(new Dimension(720, 28));
        footer.add(status, BorderLayout.SOUTH);
        bottom.add(footer, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);
    }

    private void bindActions() {
        papers.addActionListener(event -> changeContext());
        visibility.addActionListener(event -> changeContext());
        list.addListSelectionListener(event -> {
            if (event.getValueIsAdjusting() || updating) { return; }
            CommentOutputData.Entry next = list.getSelectedValue();
            if (!discardDraft()) {
                updating = true;
                list.setSelectedValue(selected, true);
                updating = false;
                return;
            }
            select(next);
        });
        fresh.addActionListener(event -> {
            if (discardDraft()) {
                updating = true;
                list.clearSelection();
                updating = false;
                select(null);
            }
        });
        refresh.addActionListener(event -> {
            if (discardDraft()) { load(); }
        });
        add.addActionListener(event ->
                controller.add(currentPaper.getId(), currentVisibility, editor.getText()));
        save.addActionListener(event -> {
            if (selected != null) {
                controller.edit(currentPaper.getId(), currentVisibility, selected.getId(), editor.getText());
            }
        });
        delete.addActionListener(event -> {
            if (selected != null && confirm.test("Delete this comment? This cannot be undone.")) {
                controller.delete(currentPaper.getId(), currentVisibility, selected.getId());
            }
        });
    }

    private boolean discardDraft() {
        return baseline.equals(editor.getText()) || confirm.test("Discard your unsaved comment changes?");
    }

    private void changeContext() {
        if (updating) { return; }
        if (!discardDraft()) {
            updating = true;
            papers.setSelectedItem(currentPaper);
            visibility.setSelectedItem(currentVisibility);
            updating = false;
            return;
        }
        currentPaper = (PaperDetails) papers.getSelectedItem();
        currentVisibility = (CommentVisibility) visibility.getSelectedItem();
        updatePaperDescription();
        updatePrivacyDescription();
        model.clear();
        load();
    }

    private void updatePaperDescription() {
        abstractText.setText(currentPaper == null ? "Select a paper to use comments."
                : currentPaper.getAbstractText());
        abstractText.setCaretPosition(0);
    }

    private void updatePrivacyDescription() {
        privacy.setText(currentVisibility == CommentVisibility.PRIVATE
                ? "Only you can see notes in this view."
                : "All signed-in accounts on this computer can read this view.");
    }

    /**
     * Opens a paper supplied by another screen. Call on Swing's event thread.
     * A cancelled context change leaves the paper choices, selection, and draft untouched.
     */
    public boolean openPaper(PaperDetails paper) {
        if (currentUser.isBlank() || paper == null) { return false; }
        boolean samePaper = currentPaper != null && currentPaper.getId().equals(paper.getId());
        if (!samePaper && !discardDraft()) { return false; }

        updating = true;
        try {
            int existing = -1;
            for (int index = 0; index < papers.getItemCount(); index++) {
                if (papers.getItemAt(index).getId().equals(paper.getId())) {
                    existing = index;
                    break;
                }
            }
            if (existing >= 0) {
                papers.removeItemAt(existing);
                papers.insertItemAt(paper, existing);
            }
            else { papers.addItem(paper); }
            papers.setSelectedItem(paper);
            currentPaper = paper;
        }
        finally { updating = false; }
        updatePaperDescription();
        if (!samePaper) {
            model.clear();
            load();
        }
        updateControls();
        return true;
    }

    /** Clears session-specific paper navigation and drafts without requesting confirmation. */
    public void clearPaperChoices() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::clearPaperChoices);
            return;
        }
        updating = true;
        try {
            papers.removeAllItems();
            currentPaper = null;
            visibility.setSelectedItem(CommentVisibility.PRIVATE);
            currentVisibility = CommentVisibility.PRIVATE;
        }
        finally { updating = false; }
        model.clear();
        updatePaperDescription();
        updatePrivacyDescription();
        updateControls();
    }

    /** Called on login/logout so no previous user's list or draft remains on screen. */
    public void sessionChanged(String username) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> sessionChanged(username));
            return;
        }
        currentUser = username == null ? "" : username;
        updating = true;
        visibility.setSelectedItem(CommentVisibility.PRIVATE);
        currentVisibility = CommentVisibility.PRIVATE;
        if (papers.getItemCount() > 0) { papers.setSelectedIndex(0); }
        currentPaper = (PaperDetails) papers.getSelectedItem();
        updating = false;
        model.clear();
        updatePaperDescription();
        updatePrivacyDescription();
        updateControls();
        load();
    }

    private void load() {
        if (!currentUser.isEmpty() && currentPaper != null) {
            controller.view(currentPaper.getId(), currentVisibility);
        }
    }

    private void stateChanged() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::stateChanged);
            return;
        }
        if (model.getError() != null) {
            status.setForeground(new Color(155, 35, 35));
            status.setText(model.getError());
            return;
        }
        CommentOutputData output = model.getOutput();
        updating = true;
        rows.clear();
        if (output != null && Objects.equals(output.getViewer(), currentUser)
                && currentPaper != null && output.getPaperId().equals(currentPaper.getId())
                && output.getVisibility() == currentVisibility) {
            for (CommentOutputData.Entry entry : output.getEntries()) { rows.addElement(entry); }
            for (int i = 0; i < rows.size(); i++) {
                if (rows.get(i).getId().equals(output.getSelectedId())) { list.setSelectedIndex(i); }
            }
        }
        updating = false;
        select(list.getSelectedValue());
        count.setText(rows.isEmpty() ? "No comments in this view yet."
                : rows.size() + (rows.size() == 1 ? " comment" : " comments"));
        status.setForeground(new Color(35, 100, 55));
        status.setText(output == null || output.getMessage().isEmpty() ? " " : output.getMessage());
    }

    private void select(CommentOutputData.Entry entry) {
        selected = entry;
        baseline = entry == null ? "" : entry.getText();
        editor.setText(baseline);
        editor.setCaretPosition(0);
        editing.setText(entry == null ? "New comment (up to 2000 characters)"
                : entry.isEditable() ? "Editing your comment" : "Comment by " + entry.getAuthor() + " (read only)");
        updateControls();
    }

    private void updateControls() {
        boolean available = !currentUser.isEmpty() && currentPaper != null;
        papers.setEnabled(!currentUser.isEmpty());
        visibility.setEnabled(available);
        list.setEnabled(available);
        editor.setEditable(available && (selected == null || selected.isEditable()));
        add.setEnabled(available && selected == null);
        save.setEnabled(available && selected != null && selected.isEditable());
        delete.setEnabled(save.isEnabled());
        fresh.setEnabled(available);
        refresh.setEnabled(available);
    }

    private static final class CommentRenderer implements ListCellRenderer<CommentOutputData.Entry> {
        private static final DateTimeFormatter FORMAT =
                DateTimeFormatter.ofPattern("MMM d, HH:mm").withZone(ZoneId.systemDefault());
        private final JTextArea textArea = new JTextArea();

        @Override
        public Component getListCellRendererComponent(JList<? extends CommentOutputData.Entry> list,
                CommentOutputData.Entry entry, int index, boolean selected, boolean focus) {
            textArea.setBorder(new EmptyBorder(9, 10, 9, 10));
            textArea.setFont(list.getFont().deriveFont(Font.PLAIN));
            textArea.setLineWrap(true);
            textArea.setWrapStyleWord(true);
            textArea.setEditable(false);
            textArea.setBackground(selected ? list.getSelectionBackground() : list.getBackground());
            textArea.setForeground(selected ? list.getSelectionForeground() : list.getForeground());
            String edited = entry.getUpdatedAt().equals(entry.getCreatedAt()) ? "" : " · edited";
            String author = entry.getAuthor() + (entry.isEditable() ? " (you)" : "");
            String text = entry.getText().replaceAll("\\s+", " ");
            String excerpt = text.length() > 180 ? text.substring(0, 180) + "…" : text;
            textArea.setText(author + " · " + FORMAT.format(entry.getUpdatedAt()) + edited + "\n" + excerpt);
            return textArea;
        }
    }
}
