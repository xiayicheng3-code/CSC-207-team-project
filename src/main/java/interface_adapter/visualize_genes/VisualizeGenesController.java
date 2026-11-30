package interface_adapter.visualize_genes;

import use_case.visualize_genes.VisualizeGenesInputBoundary;
import use_case.visualize_genes.VisualizeGenesInputData;

public final class VisualizeGenesController {
    private final VisualizeGenesInputBoundary interactor;
    public VisualizeGenesController(VisualizeGenesInputBoundary interactor) {
        this.interactor = interactor;
    }
    public void execute(String username) { interactor.execute(new VisualizeGenesInputData(username)); }
}
