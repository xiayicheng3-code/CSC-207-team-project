package use_case.open_pdf;

/**
 * Output boundary for the open PDF use case.
 */
public interface OpenPdfOutputBoundary {

    /**
     * Prepares the success view with the resolved PDF details.
     *
     * @param outputData the output data containing the PDF file name and path
     */
    void prepareSuccessView(OpenPdfOutputData outputData);

    /**
     * Prepares the failure view with an error message.
     *
     * @param errorMessage the explanation of why the PDF could not be opened
     */
    void prepareFailView(String errorMessage);
}