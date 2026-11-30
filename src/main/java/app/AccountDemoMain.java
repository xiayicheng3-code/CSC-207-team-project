package app;

import data_access.FileUserDataAccessObject;
import data_access.FileCommentDataAccessObject;
import data_access.Pbkdf2PasswordService;
import data_access.DemoGeneGraphDataAccessObject;
import data_access.FileGeneGraphCache;
import use_case.AccountStorageException;
import use_case.comments.CommentStorageException;
import javax.swing.*;
import java.nio.file.Path;

/** Run this class to demonstrate accounts, paper comments, and a sample gene graph. */
public final class AccountDemoMain {
    private AccountDemoMain() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                Path storage = Path.of(System.getProperty("csc207.accounts.file", "data/accounts.properties"));
                FileUserDataAccessObject users = new FileUserDataAccessObject(storage);
                Path commentsFile = Path.of(System.getProperty("csc207.comments.file", "data/comments.json"));
                FileCommentDataAccessObject comments = new FileCommentDataAccessObject(commentsFile);
                Path graphFile = Path.of(System.getProperty("csc207.graph.cache", "data/gene-graphs.json"));
                new AccountAppBuilder(users, new Pbkdf2PasswordService(), comments,
                        new DemoGeneGraphDataAccessObject(), new FileGeneGraphCache(graphFile),
                        new DemoRelatedPapersNavigator(users::getCurrentUsername)).build().setVisible(true);
            }
            catch (AccountStorageException | CommentStorageException exception) {
                JOptionPane.showMessageDialog(null,
                        "Saved accounts or comments could not be opened. Check the files and try again.",
                        "Could not open saved data", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
