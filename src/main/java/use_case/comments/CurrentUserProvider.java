package use_case.comments;

/**
 * Supplies the actual session; UI input cannot choose the comment's author.
 */
public interface CurrentUserProvider {
    /**
     * Returns the username of the currently authenticated user.
     *
     * @return current user's username, or {@code null} if no user is signed in
     */
    String getCurrentUsername();
}
