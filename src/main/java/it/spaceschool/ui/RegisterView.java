package it.spaceschool.ui;

import it.spaceschool.model.Student;
import it.spaceschool.service.CourseService;
import it.spaceschool.service.StudentService;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.UnaryOperator;

public class RegisterView {

    private final VBox root = new VBox(14);

    public RegisterView(AppShell shell, CourseService courseService, StudentService studentService) {

        // selected file path (needs to be mutable inside lambdas)
        AtomicReference<String> motivationPath = new AtomicReference<>(null);

        Label title = new Label("Registrazione");
        title.getStyleClass().add("title");

        TextField txtUsername = new TextField();
        txtUsername.setPromptText("Username");
        txtUsername.getStyleClass().add("input");

        TextField txtFullName = new TextField();
        txtFullName.setPromptText("Full name");
        txtFullName.getStyleClass().add("input");

        TextField txtEmail = new TextField();
        txtEmail.setPromptText("Email");
        txtEmail.getStyleClass().add("input");

        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Password");
        txtPassword.getStyleClass().add("input");

        TextField txtBirthDate = new TextField();
        txtBirthDate.setPromptText("Birth date (DD/MM/YYYY)");
        txtBirthDate.getStyleClass().add("input");
        enforceBirthDateDDMMYYYY(txtBirthDate);

        Button btnUpload = new Button("Upload motivation letter (PDF)");
        btnUpload.getStyleClass().add("secondary-btn");

        Label lblFile = new Label("No file selected");
        lblFile.getStyleClass().add("hint");

        Button btnSubmit = new Button("Submit");
        btnSubmit.getStyleClass().add("primary-btn");

        Button btnBack = new Button("← Back");
        btnBack.getStyleClass().add("primary-btn");

        Label msg = new Label();
        msg.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        btnUpload.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Select motivation letter (PDF)");
            chooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("PDF files", "*.pdf")
            );

            File file = chooser.showOpenDialog(null);
            if (file != null) {
                motivationPath.set(file.getAbsolutePath());
                lblFile.setText("Selected: " + file.getName());
                msg.setText("");
            }
        });

        btnBack.setOnAction(e ->
                shell.setContent(new HomeView(shell, courseService, studentService).getRoot())
        );

        btnSubmit.setOnAction(e -> {
            msg.setText("");

            try {
                String username = txtUsername.getText().trim();
                String fullName = txtFullName.getText().trim();
                String email = txtEmail.getText().trim();
                String password = txtPassword.getText().trim();
                String birthDate = txtBirthDate.getText().trim();

                if (username.isBlank() || fullName.isBlank() || email.isBlank()
                        || password.isBlank() || birthDate.isBlank()) {
                    msg.setText("❌ Please fill in all fields.");
                    return;
                }

                String path = motivationPath.get();
                if (path == null || path.isBlank()) {
                    msg.setText("❌ Please upload the motivation letter (PDF).");
                    return;
                }

                Student s = new Student(username, fullName, email, password);
                s.setBirthDate(birthDate);
                s.setMotivationLetterPath(path);

                studentService.register(s);

                msg.setText("✅ User registered successfully!");

            } catch (Exception ex) {
                msg.setText("❌ " + ex.getMessage());
            }
        });

        root.setAlignment(Pos.CENTER);
        root.getChildren().addAll(
                title,
                txtUsername,
                txtFullName,
                txtEmail,
                txtPassword,
                txtBirthDate,
                btnUpload,
                lblFile,
                btnSubmit,
                btnBack,
                msg
        );
    }

    /**
     * Forces format DD/MM/YYYY.
     * User types only digits; slashes are inserted automatically.
     * Max 8 digits (DDMMYYYY) -> shown as 10 chars with slashes.
     */
    private void enforceBirthDateDDMMYYYY(TextField tf) {
        UnaryOperator<TextFormatter.Change> filter = change -> {
            String controlNewText = change.getControlNewText();

            String digits = controlNewText.replaceAll("[^0-9]", "");
            if (digits.length() > 8) return null;

            StringBuilder formatted = new StringBuilder();
            for (int i = 0; i < digits.length(); i++) {
                formatted.append(digits.charAt(i));
                if (i == 1 || i == 3) formatted.append("/");
            }

            change.setRange(0, change.getControlText().length());
            change.setText(formatted.toString());
            return change;
        };

        tf.setTextFormatter(new TextFormatter<>(filter));
    }

    public Parent getRoot() {
        return root;
    }
}