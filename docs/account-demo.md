# Account demo — William Chen

This local implementation covers user stories 6.1–6.3: create an account, log in, and log out.
The integrated workspace uses the same account flow. This guide covers the standalone Swing demo.
Comments (5.1–5.4) are now connected to the signed-in screen using sample papers;
see [the comments guide](comments-demo.md). Gene visualization (3.7) is now in the
**Gene graph** tab; see [the graph guide](gene-graph-demo.md).

## Open and run in IntelliJ IDEA

1. Choose **File → Open** and select the folder containing this README and `pom.xml`.
2. Open it as a Maven project. If IntelliJ offers **Load Maven Project**, select it.
3. Set the project SDK to **Java 11** (Temurin 11 is installed on William's Mac).
4. Open `src/main/java/app/AccountDemoMain.java`.
5. Click the green run arrow beside `main` and choose **Run AccountDemoMain**.
6. Use **Create an account**, then log in with that account and try **Log out**.

Use the repository root as the run configuration's working directory so the same account file is used each time.

Terminal alternative, from the repository root:

```sh
mvn test
java -cp "target/classes:$HOME/.m2/repository/org/json/json/20240303/json-20240303.jar" app.AccountDemoMain
```

This terminal command is for macOS/Linux with Maven's default local dependency location.
IntelliJ supplies the dependency classpath automatically. The first Maven run may need
internet access to download build/test libraries. The account/comments/graph demo itself works offline.

## Demonstration for the group meeting

1. Create a new account with a unique username and matching passwords.
2. Observe that signup returns to login with the username filled in.
3. Try a wrong password: the login screen shows an error and clears the password field.
4. Log in with the correct password: the workspace shows the current username.
5. Log out: the application returns to login, remembers only the username, and clears the session.
6. Close and reopen the application; the account remains available, but the user must log in again.
7. Run `mvn test` to show automated verification.

The signed-in screen now contains Paper comments and Gene graph tabs. Both use
sample data. The team's real paper search/library and gene-management data have
not yet been attached.

## Use-case specifications

### Create account

- **Actor:** a person without an account.
- **Precondition:** the account application is open.
- **Trigger:** select **Create an account** from login.
- **Main flow:** enter a username, password, and confirmation; select **Create account**; the application validates the inputs, stores the account, and opens login with the username filled in.
- **Alternatives:** an invalid username, short/long password, mismatched confirmation, duplicate name, or storage error produces a message and keeps the signup screen visible.
- **Postcondition:** the new account is stored; no session is started automatically.

### Log in

- **Actor:** a registered user.
- **Precondition:** the account exists.
- **Trigger:** select **Log in** after entering credentials.
- **Main flow:** validate the credentials; identify the current user; clear the login form; show the signed-in screen.
- **Alternatives:** missing fields, invalid credentials, or a storage error keep the login screen visible with an error. Password fields are cleared.
- **Postcondition:** the application knows the current username.

### Log out

- **Actor:** a signed-in user.
- **Precondition:** a user is signed in.
- **Trigger:** select **Log out**.
- **Main flow:** clear the current user; clear the signed-in screen's state; open login with the previous username and an empty password.
- **Alternative:** repeating logout with no active session is safe.
- **Postcondition:** no user is signed in; the stored account remains intact.

## How the code fits together

Follow one request in this order:

1. `view/LoginView.java`: receives the button click.
2. `interface_adapter/login/LoginController.java`: creates the input data and calls the use case.
3. `use_case/login/LoginInteractor.java`: checks credentials and starts a session through interfaces.
4. `interface_adapter/login/LoginPresenter.java`: updates the view models with the result.
5. The views listen for those updates and refresh; `ViewManager` selects the visible screen.

`app/AccountAppBuilder.java` connects these objects. Signup and logout follow the same pattern.

The inner `entity` and `use_case` packages have no dependency on Swing, files, or the concrete password implementation.
The `PasswordService` interface allows the interactors to be tested without performing real cryptography.

## Storage and current design decisions

- Accounts live in `data/accounts.properties`, relative to the working directory.
- The `data/` directory is ignored by Git.
- Only usernames and salted PBKDF2 password hashes are stored; raw passwords are not saved.
- Session state is kept in memory and is cleared on logout or restart.
- Usernames are case-sensitive, trimmed at the edges, and contain 1–32 letters, digits, dots, underscores, or hyphens.
- Passwords contain 8–128 characters and must match the confirmation.
- This is local storage for one running instance. Accounts do not synchronize across computers.
- Override the path using the Java VM option `-Dcsc207.accounts.file=/absolute/path/accounts.properties`.

These are implementation choices for the demo, not claims that the course mandates this exact account policy.
The account demo uses a local account file. The integrated application uses arXiv and Europe PMC for paper search.

## Original demo integration discussion (November 17)

- Agree on the team's main screen and replace/extend the current signed-in destination.
- Reuse one account/session object across the application; obtain the active username through `getCurrentUsername()`.
- Comments now use the active username for ownership and filtering. Decide how the
  remaining paper and gene features will use the same session.
- The comment demo includes separate private and shared views so the team can
  evaluate both before choosing its final policy.
- Agree on a stable paper identifier for attaching comments.
- For visualization, agree on the gene identifier, label, and relationship endpoint fields with the teammate implementing gene management.
- Review overlapping `entity`, `app`, and navigation classes before merging.
- Preserve teammates' work when integrating; this branch has not changed their feature specifications.

## Validation

The original account verification includes 33 JUnit tests, with additional suites
for comments and graph visualization:
- Interactors are tested independently of real Swing, storage, and cryptography.
- Storage tests check saving/reloading, duplicate protection, and failure handling.
- Password tests check random salts, matching, rejection, and malformed data.
- Swing integration tests exercise actual buttons through signup, failed login, successful login, logout, and restart.
- The Swing tests run without creating an OS window. They generate previews in `target/account-previews/`.

Also perform the manual IntelliJ demonstration above before the meeting.

## Course source credit

Adapted from [CSC207-2026F-UofT/ca-login](https://github.com/CSC207-2026F-UofT/ca-login),
`main` at commit `f8a300c1602a94e3f3c42480efc66e8f0338a8ee`.
See its [Login and Logout lab](https://github.com/CSC207-2026F-UofT/ca-login/blob/f8a300c1602a94e3f3c42480efc66e8f0338a8ee/LAB_INSTRUCTIONS.md).

The signup/login/logout boundary and data classes, controllers, presenter/view-model structure, and listener-based navigation originate from that example. The course's incomplete logout controller/interactor/presenter have been completed here. The account demo wiring, simplified screens, local hashed-password storage, input/error handling, and tests have been adapted or added for this project. The course's change-password use case is outside this assignment and has not been included.
