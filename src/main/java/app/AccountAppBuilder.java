package app;

import data_access.FileUserDataAccessObject;
import entity.UserFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.comments.PaperDetails;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import interface_adapter.logout.LogoutController;
import interface_adapter.logout.LogoutPresenter;
import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupPresenter;
import interface_adapter.signup.SignupState;
import interface_adapter.signup.SignupViewModel;
import interface_adapter.visualize_genes.RelatedPapersNavigator;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import use_case.PasswordService;
import use_case.comments.CommentDataAccessInterface;
import use_case.login.LoginInteractor;
import use_case.logout.LogoutInteractor;
import use_case.signup.SignupInteractor;
import use_case.visualize_genes.GeneGraphCacheInterface;
import use_case.visualize_genes.GeneGraphDataAccessInterface;
import view.CommentsView;
import view.GeneGraphView;
import view.GeneManagementView;
import view.LoggedInView;
import view.LoginView;
import view.SearchPaperView;
import view.SignupView;
import view.ViewManager;

/** Wires the account use cases, following the course AppBuilder example. */
public final class AccountAppBuilder {
  private final JPanel screens = new JPanel(new CardLayout());

  public AccountAppBuilder(FileUserDataAccessObject users, PasswordService passwords) {
    this(users, passwords, null);
  }

  public AccountAppBuilder(
      FileUserDataAccessObject users,
      PasswordService passwords,
      CommentDataAccessInterface comments) {
    this(users, passwords, comments, null, null);
  }

  public AccountAppBuilder(
      FileUserDataAccessObject users,
      PasswordService passwords,
      CommentDataAccessInterface comments,
      GeneGraphDataAccessInterface graphSource,
      GeneGraphCacheInterface graphCache) {
    this(users, passwords, comments, graphSource, graphCache, null);
  }

  public AccountAppBuilder(
      FileUserDataAccessObject users,
      PasswordService passwords,
      CommentDataAccessInterface comments,
      GeneGraphDataAccessInterface graphSource,
      GeneGraphCacheInterface graphCache,
      RelatedPapersNavigator relatedPapersNavigator) {
    this(users, passwords, comments, graphSource, graphCache, relatedPapersNavigator, null);
  }

  /** A fresh search module per session keeps pending results out of the next user's workspace. */
  public AccountAppBuilder(
      FileUserDataAccessObject users,
      PasswordService passwords,
      CommentDataAccessInterface comments,
      GeneGraphDataAccessInterface graphSource,
      GeneGraphCacheInterface graphCache,
      RelatedPapersNavigator relatedPapersNavigator,
      Supplier<SearchPaperView> searchFactory) {
    this(users, passwords, comments, graphSource, graphCache, relatedPapersNavigator, searchFactory, null);
  }

  AccountAppBuilder(
      FileUserDataAccessObject users,
      PasswordService passwords,
      CommentDataAccessInterface comments,
      GeneGraphDataAccessInterface graphSource,
      GeneGraphCacheInterface graphCache,
      RelatedPapersNavigator relatedPapersNavigator,
      Supplier<SearchPaperView> searchFactory,
      Function<String, GeneManagementView> managementForUser) {
    ViewManagerModel navigation = new ViewManagerModel();
    new ViewManager(screens, (CardLayout) screens.getLayout(), navigation);
    LoginViewModel loginModel = new LoginViewModel();
    SignupViewModel signupModel = new SignupViewModel();
    LoggedInViewModel signedInModel = new LoggedInViewModel();

    LoginView login =
        new LoginView(
            loginModel,
            () -> {
              loginModel.setState(new LoginState());
              loginModel.notifyStateChanged();
              signupModel.setState(new SignupState());
              signupModel.notifyStateChanged();
              navigation.setState(SignupViewModel.VIEW_NAME);
              navigation.notifyViewChanged();
            });
    SignupView signup = new SignupView(signupModel);
    CommentsView commentsView =
        comments == null
            ? null
            : CommentsModule.create(
                comments,
                users::getCurrentUsername,
                searchFactory == null ? CommentsModule.demoPapers() : List.of(),
                null);
    LoggedInView signedIn;
    if (commentsView != null && (graphSource != null || searchFactory != null)) {
      GeneGraphView graphView =
          graphSource == null
              ? null
              : GeneGraphModule.create(
                  graphSource, graphCache, users::getCurrentUsername, relatedPapersNavigator);
      JTabbedPane workspace = new JTabbedPane();
      workspace.setName("workspace.tabs");
      if (searchFactory != null) {
        workspace.addTab("Search papers", new JPanel());
      }
      workspace.addTab("Paper comments", commentsView);
      int managementTab = workspace.getTabCount();
      if (managementForUser != null) {
        workspace.addTab("Manage genes", new JPanel());
      }
      if (graphView != null) {
        workspace.addTab("Gene graph", graphView);
      }
      signedIn =
          new LoggedInView(
              signedInModel,
              workspace,
              username -> {
                if (managementForUser != null) {
                  JPanel management = username == null || username.isBlank()
                      ? new JPanel() : managementForUser.apply(username);
                  workspace.setComponentAt(managementTab, management);
                }
                if (searchFactory != null) {
                  commentsView.clearPaperChoices();
                  workspace.setComponentAt(
                      0, searchForSession(username, users, searchFactory, commentsView, workspace));
                }
                workspace.setSelectedIndex(0);
                commentsView.sessionChanged(username);
                if (graphView != null) {
                  graphView.sessionChanged(username);
                }
              });
      workspace.addChangeListener(
          event -> {
            boolean graphSelected =
                graphView != null && workspace.getSelectedComponent() == graphView;
            // Finish notifying the old tab UI before replacing its event listeners.
            SwingUtilities.invokeLater(
                () ->
                    signedIn.setGraphTheme(
                        graphView != null && workspace.getSelectedComponent() == graphView));
            if (graphSelected) {
              graphView.activate();
            }
          });
    } else {
      signedIn =
          commentsView == null
              ? new LoggedInView(signedInModel)
              : new LoggedInView(signedInModel, commentsView, commentsView::sessionChanged);
    }

    login.setLoginController(
        new LoginController(
            new LoginInteractor(
                users, new LoginPresenter(navigation, signedInModel, loginModel), passwords)));
    signup.setSignupController(
        new SignupController(
            new SignupInteractor(
                users,
                new SignupPresenter(navigation, signupModel, loginModel),
                new UserFactory(),
                passwords)));
    signedIn.setLogoutController(
        new LogoutController(
            new LogoutInteractor(
                users, new LogoutPresenter(navigation, signedInModel, loginModel))));

    login.setName("screen.login");
    signup.setName("screen.signup");
    signedIn.setName("screen.session");
    screens.add(login, LoginViewModel.VIEW_NAME);
    screens.add(signup, SignupViewModel.VIEW_NAME);
    screens.add(signedIn, LoggedInViewModel.VIEW_NAME);
    screens.setPreferredSize(
        searchFactory != null
            ? new Dimension(1120, 820)
            : comments == null ? new Dimension(620, 480) : new Dimension(850, 790));
    navigation.setState(LoginViewModel.VIEW_NAME);
    navigation.notifyViewChanged();
  }

  private static JPanel searchForSession(
      String username,
      FileUserDataAccessObject users,
      Supplier<SearchPaperView> searchFactory,
      CommentsView comments,
      JTabbedPane workspace) {
    if (username == null || username.isBlank()) {
      return new JPanel();
    }
    SearchPaperView search = searchFactory.get();
    search.setCommentsNavigator(
        paper -> {
          // An earlier session's search may finish after the next user logs in.
          if (!username.equals(users.getCurrentUsername())) {
            return;
          }
          PaperDetails details =
              new PaperDetails(paper.getLink(), paper.getTitle(), paper.getPaperAbstract());
          if (comments.openPaper(details)) {
            workspace.setSelectedComponent(comments);
          }
        });
    return search;
  }

  /** Also lets tests exercise real Swing forms without creating an OS window. */
  public JPanel buildPanel() {
    return screens;
  }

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
