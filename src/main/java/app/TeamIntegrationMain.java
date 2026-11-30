package app;

import data_access.FileCommentDataAccessObject;
import data_access.FileGeneGraphCache;
import data_access.FileUserDataAccessObject;
import data_access.GeneDataAccessObject;
import data_access.Pbkdf2PasswordService;
import data_access.TeamGeneGraphDataAccessObject;
import use_case.AccountStorageException;
import use_case.comments.CommentStorageException;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Local integration entry point: shared account session, team search, comments, and gene adapter. */
public final class TeamIntegrationMain {
    private TeamIntegrationMain() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                FileUserDataAccessObject users = new FileUserDataAccessObject(Path.of(
                        System.getProperty("csc207.accounts.file", "data/accounts.properties")));
                FileCommentDataAccessObject comments = new FileCommentDataAccessObject(Path.of(
                        System.getProperty("csc207.comments.file", "data/comments.json")));

                // Keep separate account collections until the teammate's gene-management assembly is ready.
                // The current team DAO is in memory; no records or relationships are invented here.
                Map<String, GeneDataAccessObject> genesByUser = new ConcurrentHashMap<>();
                TeamGeneGraphDataAccessObject graph = new TeamGeneGraphDataAccessObject(
                        username -> genesByUser.computeIfAbsent(username,
                                ignored -> new GeneDataAccessObject()).getAllGenes(),
                        username -> List.of());
                FileGeneGraphCache graphCache = new FileGeneGraphCache(Path.of(
                        System.getProperty("csc207.team.graph.cache", "data/team-gene-graphs.json")));

                new AccountAppBuilder(users, new Pbkdf2PasswordService(), comments, graph, graphCache,
                        null, SearchPaperApp::createSearchPaperUseCaseView).build().setVisible(true);
            }
            catch (AccountStorageException | CommentStorageException exception) {
                JOptionPane.showMessageDialog(null,
                        "Saved accounts or comments could not be opened. Check the files and try again.",
                        "Could not open saved data", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
