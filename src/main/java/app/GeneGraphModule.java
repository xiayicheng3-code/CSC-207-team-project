package app;

import interface_adapter.visualize_genes.GeneGraphViewModel;
import interface_adapter.visualize_genes.VisualizeGenesController;
import interface_adapter.visualize_genes.VisualizeGenesPresenter;
import interface_adapter.visualize_genes.RelatedPapersNavigator;
import use_case.visualize_genes.GeneGraphCacheInterface;
import use_case.visualize_genes.GeneGraphDataAccessInterface;
import use_case.visualize_genes.VisualizeGenesInteractor;
import view.GeneGraphView;
import java.util.function.Supplier;

/** Replace the source adapter with the teammate's saved genes/relationships during integration. */
public final class GeneGraphModule {
    private GeneGraphModule() { }

    public static GeneGraphView create(GeneGraphDataAccessInterface source, GeneGraphCacheInterface cache,
                                       Supplier<String> currentUser) {
        return create(source, cache, currentUser, null);
    }

    public static GeneGraphView create(GeneGraphDataAccessInterface source, GeneGraphCacheInterface cache,
                                       Supplier<String> currentUser, RelatedPapersNavigator navigator) {
        GeneGraphViewModel model = new GeneGraphViewModel();
        VisualizeGenesPresenter presenter = new VisualizeGenesPresenter(model, currentUser);
        VisualizeGenesController controller = new VisualizeGenesController(
                new VisualizeGenesInteractor(source, cache, presenter));
        return new GeneGraphView(model, controller, navigator);
    }
}
