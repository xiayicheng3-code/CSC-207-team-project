package interface_adapter.view_saved_papers;

import java.util.List;

/**
 * State for the ViewSavedPapers View Model, storing saved paper URLs and a status message.
 */
public class ViewSavedPapersState {
    private List<String> savedUrls = List.of();
    private String message = "";

    public List<String> getSavedUrls() {
        return savedUrls;
    }

    public void setSavedUrls(List<String> savedUrls) {
        this.savedUrls = List.copyOf(savedUrls);
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
