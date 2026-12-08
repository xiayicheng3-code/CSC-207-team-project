package interface_adapter.upload_pdf;

/**
 * Listener interface for receiving state change notifications from {@link UploadPdfViewModel}.
 */
public interface UploadPdfViewModelListener {

    /**
     * Invoked when the upload PDF view model state has changed.
     */
    void stateChanged();
}