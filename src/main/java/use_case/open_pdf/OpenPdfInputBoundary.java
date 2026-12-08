package use_case.open_pdf;

/**
 * Input boundary for opening a stored PDF file.
 */
public interface OpenPdfInputBoundary {

    /**
     * Executes the open PDF use case for the given input data.
     *
     * @param inputData the input data identifying the PDF to open
     */
    void execute(OpenPdfInputData inputData);
}