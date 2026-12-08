package use_case.open_pdf;

/**
 * Output data for the open PDF use case.
 */
public class OpenPdfOutputData {
    private final String fileName;
    private final String filePath;

    /**
     * Creates output data for an opened PDF file.
     *
     * @param fileName the display file name of the PDF
     * @param filePath the resolved path to the PDF file
     */
    public OpenPdfOutputData(String fileName, String filePath) {
        this.fileName = fileName;
        this.filePath = filePath;
    }

    public String getFileName() {
        return fileName;
    }

    public String getFilePath() {
        return filePath;
    }
}