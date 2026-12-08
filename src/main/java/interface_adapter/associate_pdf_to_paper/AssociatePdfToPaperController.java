package interface_adapter.associate_pdf_to_paper;

import use_case.associate_pdf_to_paper.AssociatePdfToPaperInputBoundary;
import use_case.associate_pdf_to_paper.AssociatePdfToPaperInputData;

/**
 * Controller for associating a PDF file with a paper.
 */
public class AssociatePdfToPaperController {
    private final AssociatePdfToPaperInputBoundary associatePdfToPaperUseCaseInteractor;

    /**
     * Creates a controller backed by the given associate-PDF interactor.
     *
     * @param associatePdfToPaperUseCaseInteractor the interactor handling the association use case
     */
    public AssociatePdfToPaperController(AssociatePdfToPaperInputBoundary associatePdfToPaperUseCaseInteractor) {
        this.associatePdfToPaperUseCaseInteractor = associatePdfToPaperUseCaseInteractor;
    }

    /**
     * Associates the specified PDF with the paper identified by its URL.
     *
     * @param paperUrl the URL identifying the target paper
     * @param pdfId the identifier of the PDF to associate
     */
    public void execute(String paperUrl, String pdfId) {
        final AssociatePdfToPaperInputData inputData = new AssociatePdfToPaperInputData(paperUrl, pdfId);
        associatePdfToPaperUseCaseInteractor.execute(inputData);
    }

    /**
     * Checks whether associating the given PDF would replace an existing PDF on the paper.
     *
     * @param paperUrl the URL identifying the target paper
     * @param pdfId the identifier of the PDF to associate
     * @return {@code true} if an existing PDF would be replaced, {@code false} otherwise
     */
    public boolean willReplacePdf(String paperUrl, String pdfId) {
        return associatePdfToPaperUseCaseInteractor.willReplacePdf(
                new AssociatePdfToPaperInputData(paperUrl, pdfId));
    }
}