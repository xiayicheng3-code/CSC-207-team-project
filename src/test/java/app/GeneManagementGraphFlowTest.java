package app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import data_access.FileUserDataAccessObject;
import data_access.Pbkdf2PasswordService;
import entity.User;
import java.awt.Component;
import java.awt.Container;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.text.JTextComponent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GeneManagementGraphFlowTest {
  private static final String PASSWORD = "example-password";
  @TempDir Path directory;
  private JPanel root;

  @BeforeEach
  void openWorkspace() throws Exception {
    Path accounts = directory.resolve("accounts.properties");
    FileUserDataAccessObject users = new FileUserDataAccessObject(accounts);
    Pbkdf2PasswordService passwords = new Pbkdf2PasswordService();
    for (String name : List.of("Alice", "Bob")) {
      users.save(new User(name, passwords.hash(PASSWORD)));
    }
    SwingUtilities.invokeAndWait(
        () ->
            root =
                TeamIntegrationMain.createWorkspace(
                        accounts,
                        directory.resolve("comments.json"),
                        directory.resolve("graphs.json"))
                    .buildPanel());
  }

  @Test
  void invalidGeneAndRelationshipKeepTheDraftAndLeaveTheGraphUnchanged() throws Exception {
    login("Alice");
    SwingUtilities.invokeAndWait(
        () -> {
          openTab("Manage genes");
          addGene("Alpha");
          addGene("Beta");
          assertEquals("Gene added successfully.", managementStatus());

          select("genes.left", "Beta");
          select("genes.right", "Alpha");
          write("genes.relationship", "draft link");
          addGene("Alpha");

          assertEquals("A gene with this name already exists.", managementStatus());
          assertEquals("Alpha", ((JTextComponent) component("genes.name")).getText());
          assertEquals(2, combo("genes.left").getItemCount());
          assertEquals("draft link", ((JTextComponent) component("genes.relationship")).getText());

          write("genes.relationship", "  ");
          click("genes.saveRelationship");
          assertEquals("Relationship name cannot be empty.", managementStatus());
          assertEquals("Beta", combo("genes.left").getSelectedItem().toString());
          assertEquals("Alpha", combo("genes.right").getSelectedItem().toString());
          assertEquals("  ", ((JTextComponent) component("genes.relationship")).getText());
          openTab("Gene graph");
          click("graph.refresh");
          assertEquals("2 genes · 0 relationships", ((JLabel) component("graph.count")).getText());
          click("session.logout");
        });
  }

  @Test
  void refreshShowsTheSignedInUsersNewRelationship() throws Exception {
    login("Alice");
    SwingUtilities.invokeAndWait(
        () -> {
          openTab("Manage genes");
          addGene("Alpha");
          addGene("Beta");
          openTab("Gene graph");
          assertEquals(2, combo("graph.selection").getItemCount());
          assertTrue(detailsFor("Alpha").contains("No recorded connections."));

          openTab("Manage genes");
          select("genes.left", "Beta");
          select("genes.right", "Alpha");
          write("genes.relationship", "test link");
          ((JCheckBox) component("genes.directed")).setSelected(true);
          click("genes.saveRelationship");
          openTab("Gene graph");
          assertTrue(detailsFor("Alpha").contains("No recorded connections."));
          click("graph.refresh");
          assertAliceRelationship();
          click("session.logout");
        });

    login("Bob");
    SwingUtilities.invokeAndWait(
        () -> {
          openTab("Manage genes");
          assertEquals(0, combo("genes.left").getItemCount());
          openTab("Gene graph");
          assertEquals(0, combo("graph.selection").getItemCount());
          openTab("Manage genes");
          addGene("Gamma");
          openTab("Gene graph");
          click("graph.refresh");
          assertEquals(1, combo("graph.selection").getItemCount());
          assertEquals("1 gene · 0 relationships", ((JLabel) component("graph.count")).getText());
          assertTrue(detailsFor("Gamma").contains("No recorded connections."));
          click("session.logout");
        });

    login("Alice");
    SwingUtilities.invokeAndWait(
        () -> {
          openTab("Manage genes");
          assertEquals(2, combo("genes.left").getItemCount());
          select("genes.left", "Alpha");
          select("genes.right", "Beta");
          openTab("Gene graph");
          click("graph.refresh");
          assertAliceRelationship();
          click("session.logout");
        });
  }

  private void assertAliceRelationship() {
    assertEquals(2, combo("graph.selection").getItemCount());
    assertEquals("2 genes · 1 relationship", ((JLabel) component("graph.count")).getText());
    String details = detailsFor("Alpha");
    assertTrue(details.contains("Beta → Alpha\ntest link"), details);
  }

  private String detailsFor(String gene) {
    select("graph.selection", gene);
    return ((JTextComponent) component("graph.details")).getText();
  }

  private void login(String username) throws Exception {
    CountDownLatch signedIn = new CountDownLatch(1);
    SwingUtilities.invokeAndWait(
        () -> {
          JButton submit = (JButton) component("login.submit");
          submit.addPropertyChangeListener(
              "enabled",
              event -> {
                if (Boolean.TRUE.equals(event.getNewValue())) {
                  signedIn.countDown();
                }
              });
          write("login.username", username);
          write("login.password", PASSWORD);
          click("login.submit");
        });
    assertTrue(signedIn.await(10, TimeUnit.SECONDS), "Login timed out for " + username);
    SwingUtilities.invokeAndWait(
        () -> {
          assertTrue(component("screen.session").isVisible());
          assertEquals(
              "Signed in as " + username, ((JLabel) component("session.username")).getText());
        });
  }

  private void openTab(String title) {
    JTabbedPane tabs = (JTabbedPane) component("workspace.tabs");
    int index = tabs.indexOfTab(title);
    assertTrue(index >= 0, title);
    tabs.setSelectedIndex(index);
  }

  private void addGene(String name) {
    write("genes.name", name);
    click("genes.add");
  }

  private String managementStatus() {
    return ((JLabel) component("genes.status")).getText();
  }

  private void write(String field, String value) {
    ((JTextComponent) component(field)).setText(value);
  }

  private void click(String name) {
    JButton button = (JButton) component(name);
    assertTrue(button.isEnabled(), name);
    button.doClick(0);
  }

  private JComboBox<?> combo(String name) {
    return (JComboBox<?>) component(name);
  }

  private void select(String name, String label) {
    JComboBox<?> choices = combo(name);
    for (int i = 0; i < choices.getItemCount(); i++) {
      if (label.equals(choices.getItemAt(i).toString())) {
        choices.setSelectedIndex(i);
        return;
      }
    }
    fail(label + " missing from " + name);
  }

  private Component component(String name) {
    Component result = find(root, name);
    assertNotNull(result, name);
    return result;
  }

  private static Component find(Component parent, String name) {
    if (name.equals(parent.getName())) {
      return parent;
    }
    if (parent instanceof Container) {
      for (Component child : ((Container) parent).getComponents()) {
        Component match = find(child, name);
        if (match != null) {
          return match;
        }
      }
    }
    return null;
  }
}
