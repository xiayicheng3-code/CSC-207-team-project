package interface_adapter.gene;

import use_case.gene.GeneInteractionOutputBoundary;
import use_case.gene.GeneInteractionOutputData;

/**
 * Presenter for gene interaction use cases.
 */
public class GeneInteractionPresenter
        implements GeneInteractionOutputBoundary {

    private final GeneInteractionViewModel viewModel;

    /**
     * Creates a presenter that updates the given gene interaction view model.
     *
     * @param viewModel the view model updated with interaction results
     */
    public GeneInteractionPresenter(
            GeneInteractionViewModel viewModel) {

        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(
            GeneInteractionOutputData outputData) {

        GeneInteractionState state =
                new GeneInteractionState(
                        outputData.getInteractions(),
                        outputData.getMessage(),
                        "");

        viewModel.setState(state);
        viewModel.firePropertyChanged();

        if (outputData.isDataChanged()) {
            viewModel.fireInteractionDataChanged();
        }
    }

    @Override
    public void prepareFailView(String errorMessage) {

        GeneInteractionState oldState =
                viewModel.getState();

        GeneInteractionState newState =
                new GeneInteractionState(
                        oldState.getInteractions(),
                        "",
                        errorMessage);

        viewModel.setState(newState);
        viewModel.firePropertyChanged();
    }
}