package view;

import entity.Gene;
import use_case.gene.GeneManagementInteractor;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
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
    private final GeneManagementInteractor management;
    private final JTextField name = new JTextField(24);
    private final JComboBox<GeneOption> left = new JComboBox<>();
    private final JComboBox<GeneOption> right = new JComboBox<>();
    private final JTextField relationship = new JTextField(24);
    private final JCheckBox directed = new JCheckBox("Directed from left gene to right gene");
    private final JButton saveRelationship = new JButton("Save relationship");
    private final JLabel status = new JLabel(" ");

    public GeneManagementView(GeneManagementInteractor management) {
        super(new BorderLayout());
        this.management = management;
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

        for (Gene gene : management.getGenes()) {
            addOption(gene);
        }
        saveRelationship.setEnabled(left.getItemCount() > 0);
        if (right.getItemCount() > 1) {
            right.setSelectedIndex(1);
        }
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

    private void addOption(Gene gene) {
        GeneOption option = new GeneOption(gene);
        left.addItem(option);
        right.addItem(option);
    }

    private void addGene() {
        try {
            Gene gene = management.addGene(name.getText());
            addOption(gene);
            right.setSelectedIndex(right.getItemCount() - 1);
            saveRelationship.setEnabled(true);
            name.setText("");
            status.setText("Gene added to your collection.");
        } catch (IllegalArgumentException exception) {
            status.setText(exception.getMessage());
        }
    }

    private void saveRelationship() {
        GeneOption source = (GeneOption) left.getSelectedItem();
        GeneOption target = (GeneOption) right.getSelectedItem();
        if (source == null || target == null) {
            status.setText("Choose both genes from your collection.");
            return;
        }
        try {
            management.addRelationship(source.id, target.id, relationship.getText(), directed.isSelected());
            relationship.setText("");
            status.setText("Relationship saved. Refresh the gene graph to see it.");
        } catch (IllegalArgumentException exception) {
            status.setText(exception.getMessage());
        }
    }

    /** Show names in the form and use stable IDs when saving a relationship. */
    private static final class GeneOption {
        private final String id;
        private final String name;

        private GeneOption(Gene gene) {
            this.id = gene.getId();
            this.name = gene.getName();
        }

        @Override
        public String toString() {
            return name;
        }
    }
}
