package view;

import interface_adapter.ViewManagerModel;
import interface_adapter.ViewManagerModelListener;
import java.awt.CardLayout;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Shows one account screen at a time.
 */
public class ViewManager implements ViewManagerModelListener {
    private final JPanel views;
    private final CardLayout layout;
    private final ViewManagerModel model;

    /**
     * Creates a view manager that switches cards in the given container when the active view changes.
     *
     * @param views the container panel holding registered view cards
     * @param layout the {@link CardLayout} controlling which view card is visible
     * @param model the view manager model broadcasting active view changes
     */
    public ViewManager(JPanel views, CardLayout layout, ViewManagerModel model) {
        this.views = views;
        this.layout = layout;
        this.model = model;
        model.addListener(this);
    }

    @Override
    public void viewChanged() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::viewChanged);
            return;
        }
        layout.show(views, model.getCurrentViewName());
    }
}
