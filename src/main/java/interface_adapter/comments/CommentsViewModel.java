package interface_adapter.comments;

import use_case.comments.CommentOutputData;
import java.util.ArrayList;
import java.util.List;

public final class CommentsViewModel {
    private final List<Runnable> listeners = new ArrayList<>();
    private CommentOutputData output;
    private String error;

    public CommentOutputData getOutput() { return output; }
    public String getError() { return error; }
    public void addListener(Runnable listener) { listeners.add(listener); }

    public void show(CommentOutputData output) {
        this.output = output;
        this.error = null;
        notifyListeners();
    }
    public void fail(String error) {
        this.error = error;
        notifyListeners();
    }
    public void clear() {
        output = null;
        error = null;
        notifyListeners();
    }
    private void notifyListeners() {
        for (Runnable listener : listeners) { listener.run(); }
    }
}
