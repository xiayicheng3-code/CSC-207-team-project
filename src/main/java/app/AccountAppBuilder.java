package app;

import data_access.FileUserDataAccessObject;
import entity.UserFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.login.*;
import interface_adapter.logout.*;
import interface_adapter.signup.*;
import interface_adapter.visualize_genes.RelatedPapersNavigator;
import use_case.PasswordService;
import use_case.comments.CommentDataAccessInterface;
import use_case.login.LoginInteractor;
import use_case.logout.LogoutInteractor;
import use_case.signup.SignupInteractor;
import use_case.visualize_genes.GeneGraphCacheInterface;
import use_case.visualize_genes.GeneGraphDataAccessInterface;
import view.*;
import javax.swing.*;
import java.awt.*;

/** Wires the account use cases, following the course AppBuilder example. */
public final class AccountAppBuilder {
    private final JPanel screens = new JPanel(new CardLayout());

    public AccountAppBuilder(FileUserDataAccessObject users, PasswordService passwords) {
        this(users, passwords, null);
    }

    public AccountAppBuilder(FileUserDataAccessObject users, PasswordService passwords,
                             CommentDataAccessInterface comments) {
        this(users, passwords, comments, null, null);
    }

    public AccountAppBuilder(FileUserDataAccessObject users, PasswordService passwords,
                             CommentDataAccessInterface comments, GeneGraphDataAccessInterface graphSource,
                             GeneGraphCacheInterface graphCache) {
        this(users, passwords, comments, graphSource, graphCache, null);
    }

    public AccountAppBuilder(FileUserDataAccessObject users, PasswordService passwords,
                             CommentDataAccessInterface comments, GeneGraphDataAccessInterface graphSource,
                             GeneGraphCacheInterface graphCache, RelatedPapersNavigator relatedPapersNavigator) {
        ViewManagerModel navigation = new ViewManagerModel();
        new ViewManager(screens, (CardLayout) screens.getLayout(), navigation);
        LoginViewModel loginModel = new LoginViewModel();
        SignupViewModel signupModel = new SignupViewModel();
        LoggedInViewModel signedInModel = new LoggedInViewModel();

        LoginView login = new LoginView(loginModel, () -> {
            loginModel.setState(new LoginState());
            loginModel.notifyStateChanged();
            signupModel.setState(new SignupState());
            signupModel.notifyStateChanged();
            navigation.setState(SignupViewModel.VIEW_NAME);
            navigation.notifyViewChanged();
        });
        SignupView signup = new SignupView(signupModel);
        CommentsView commentsView = comments == null ? null : CommentsModule.create(
                comments, users::getCurrentUsername, CommentsModule.demoPapers(), null);
        LoggedInView signedIn;
        if (graphSource != null && commentsView != null) {
            GeneGraphView graphView = GeneGraphModule.create(graphSource, graphCache,
                    users::getCurrentUsername, relatedPapersNavigator);
            JTabbedPane workspace = new JTabbedPane();
            workspace.setName("workspace.tabs");
            workspace.addTab("Paper comments", commentsView);
            workspace.addTab("Gene graph", graphView);
            signedIn = new LoggedInView(signedInModel, workspace, username -> {
                workspace.setSelectedIndex(0);
                commentsView.sessionChanged(username);
                graphView.sessionChanged(username);
            });
            LoggedInView workspaceView = signedIn;
            workspace.addChangeListener(event -> {
                boolean graphSelected = workspace.getSelectedComponent() == graphView;
                // Finish notifying the old tab UI before replacing its event listeners.
                SwingUtilities.invokeLater(() -> workspaceView.setGraphTheme(
                        workspace.getSelectedComponent() == graphView));
                if (graphSelected) { graphView.activate(); }
            });
        }
        else {
            signedIn = commentsView == null ? new LoggedInView(signedInModel)
                    : new LoggedInView(signedInModel, commentsView, commentsView::sessionChanged);
        }

        login.setLoginController(new LoginController(new LoginInteractor(users,
                new LoginPresenter(navigation, signedInModel, loginModel), passwords)));
        signup.setSignupController(new SignupController(new SignupInteractor(users,
                new SignupPresenter(navigation, signupModel, loginModel), new UserFactory(), passwords)));
        signedIn.setLogoutController(new LogoutController(new LogoutInteractor(users,
                new LogoutPresenter(navigation, signedInModel, loginModel))));

        login.setName("screen.login");
        signup.setName("screen.signup");
        signedIn.setName("screen.session");
        screens.add(login, LoginViewModel.VIEW_NAME);
        screens.add(signup, SignupViewModel.VIEW_NAME);
        screens.add(signedIn, LoggedInViewModel.VIEW_NAME);
        screens.setPreferredSize(comments == null ? new Dimension(620, 480) : new Dimension(850, 790));
        navigation.setState(LoginViewModel.VIEW_NAME);
        navigation.notifyViewChanged();
    }

    /** Also lets tests exercise real Swing forms without creating an OS window. */
    public JPanel buildPanel() { return screens; }

    public JFrame build() {
        JFrame frame = new JFrame("Research Paper Manager");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setContentPane(screens);
        frame.pack();
        frame.setMinimumSize(frame.getSize());
        frame.setLocationRelativeTo(null);
        return frame;
    }
}
