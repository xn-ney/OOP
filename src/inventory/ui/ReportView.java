package inventory.ui;

// ---------- imports ----------
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class ReportView {

    // ---------- UI components ----------
    private final TextArea reportArea;
    private final Button pdfBtn;
    private final VBox content;

    public ReportView(Runnable onClose) {
        // --- header ---
        Label titleLabel = new Label("Inventory Report");
        titleLabel.getStyleClass().add("overlay-title");

        Button closeBtn = new Button("✕");
        closeBtn.getStyleClass().add("overlay-close-btn");
        closeBtn.setOnAction(e -> onClose.run());

        HBox header = new HBox(10);
        header.getStyleClass().add("overlay-header");
        HBox.setHgrow(titleLabel, Priority.ALWAYS);
        header.getChildren().addAll(titleLabel, closeBtn);

        // --- report text area ---
        reportArea = new TextArea();
        reportArea.getStyleClass().add("report-area");
        reportArea.setEditable(false);
        VBox.setVgrow(reportArea, Priority.ALWAYS);

        // --- buttons ---
        pdfBtn = new Button("Export PDF");
        pdfBtn.getStyleClass().addAll("btn", "btn-primary");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox btnBar = new HBox(10);
        btnBar.getStyleClass().add("overlay-footer");
        btnBar.getChildren().addAll(spacer, pdfBtn, closeBtn);

        // --- body ---
        VBox body = new VBox(14);
        body.getStyleClass().add("overlay-body");
        VBox.setVgrow(body, Priority.ALWAYS);
        body.getChildren().add(reportArea);

        // --- assemble ---
        content = new VBox();
        VBox.setVgrow(content, Priority.ALWAYS);
        content.getChildren().addAll(header, body, btnBar);
    }

    // ---------- accessors ----------
    public VBox getContent() { return content; }
    public void setReportText(String text) { reportArea.setText(text); }
    public Button getPdfBtn() { return pdfBtn; }
}
