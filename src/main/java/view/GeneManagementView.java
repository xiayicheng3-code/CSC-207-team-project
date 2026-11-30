package view;

import interface_adapter.gene.GeneController;
import interface_adapter.gene.GeneState;
import interface_adapter.gene.GeneViewModel;
import use_case.gene.GeneOutputData.GeneInfo;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.util.Set;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

/** Edits the collection used by the signed-in user's gene graph. */
public final class GeneManagementView extends JPanel {
    private final GeneController controller;
    private final GeneViewModel model;
    private final JTextField name = new JTextField(24);
    private final JComboBox<GeneOption> left = new JComboBox<>();
    private final JComboBox<GeneOption> right = new JComboBox<>();
    private final JTextField relationship = new JTextField(24);
    private final JCheckBox directed = new JCheckBox("Directed from left gene to right gene");
    private final JButton saveRelationship = new JButton("Save relationship");
    private final JLabel status = new JLabel(" ");

    public GeneManagementView(GeneController controller, GeneViewModel model) {
        super(new BorderLayout());
        this.controller = controller;
        this.model = model;
        JPanel form = AccountViewSupport.form("Manage genes",
                "Your account keeps these genes and relationships while the app is open.");
        AccountViewSupport.field(form, "Gene name", name, "genes.name");
        JButton addGene = new JButton("Add gene");
        addGene.setName("genes.add");
        form.add(addGene);
        form.add(Box.createVerticalStrut(20));
        addPicker(form, "Left gene", left, "genes.left");
        addPicker(form, "Right gene", right, "genes.right");
        AccountViewSupport.field(form, "Relationship name", relationship, "genes.relationship");
        directed.setName("genes.directed");
        form.add(directed);
        form.add(Box.createVerticalStrut(8));
        saveRelationship.setName("genes.saveRelationship");
        form.add(saveRelationship);
        form.add(Box.createVerticalStrut(10));
        status.setName("genes.status");
        form.add(status);
        add(new JScrollPane(form), BorderLayout.CENTER);

        model.addPropertyChangeListener(event -> {
            if (GeneViewModel.STATE_PROPERTY.equals(event.getPropertyName())) {
                render(model.getState());
            }
        });
        controller.getAllGenes();
        addGene.addActionListener(event -> addGene());
        name.addActionListener(event -> addGene());
        saveRelationship.addActionListener(event -> saveRelationship());
    }

    private static void addPicker(JPanel form, String label, JComboBox<GeneOption> picker, String componentName) {
        JLabel heading = new JLabel(label);
        heading.setLabelFor(picker);
        form.add(heading);
        picker.setName(componentName);
        picker.setAlignmentX(Component.LEFT_ALIGNMENT);
        picker.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        form.add(picker);
        form.add(Box.createVerticalStrut(12));
    }

    private void render(GeneState state) {
        if (!state.getErrorMessage().isEmpty()) {
            status.setText(state.getErrorMessage());
            return;
        }
        GeneOption previousLeft = (GeneOption) left.getSelectedItem();
        GeneOption previousRight = (GeneOption) right.getSelectedItem();
        left.removeAllItems();
        right.removeAllItems();
        for (GeneInfo gene : state.getGenes()) {
            GeneOption option = new GeneOption(gene);
            left.addItem(option);
            right.addItem(option);
            if (previousLeft != null && option.id.equals(previousLeft.id)) {
                left.setSelectedItem(option);
            }
            if (previousRight != null && option.id.equals(previousRight.id)) {
                right.setSelectedItem(option);
            }
        }
        if (previousRight == null && right.getItemCount() > 1) {
            right.setSelectedIndex(1);
        }
        saveRelationship.setEnabled(left.getItemCount() > 0);
        status.setText(state.getMessage().isEmpty() ? " " : state.getMessage());
    }

    private void addGene() {
        controller.addGene(name.getText().strip(), Set.of());
        if (model.getState().getErrorMessage().isEmpty()) {
            right.setSelectedIndex(right.getItemCount() - 1);
            name.setText("");
        }
    }

    private void saveRelationship() {
        GeneOption source = (GeneOption) left.getSelectedItem();
        GeneOption target = (GeneOption) right.getSelectedItem();
        controller.addRelationship(source == null ? null : source.id, target == null ? null : target.id,
                relationship.getText().strip(), directed.isSelected());
        if (model.getState().getErrorMessage().isEmpty()) {
            relationship.setText("");
        }
    }

    /** Show names in the form and use stable IDs when saving a relationship. */
    private static final class GeneOption {
        private final String id;
        private final String name;

        private GeneOption(GeneInfo gene) {
            this.id = gene.getId();
            this.name = gene.getName();
        }

        @Override
        public String toString() {
            return name;
        }
    }
}
