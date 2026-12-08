package interface_adapter.remove_paper;

/**
 * State for the RemovePaper View Model, storing the status message.
 */
public class RemovePaperState {
    private String message = "";

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
