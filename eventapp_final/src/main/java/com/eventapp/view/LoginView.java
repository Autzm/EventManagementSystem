package com.eventapp.view;

import com.eventapp.AppRouter;
import com.eventapp.model.User;
import com.eventapp.service.AuthService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class LoginView extends BorderPane {

    public LoginView() {
        setPadding(new Insets(28));
        getStyleClass().add("login-root");

        VBox wrapper = new VBox();
        wrapper.setAlignment(Pos.CENTER);

        VBox card = new VBox(16);
        card.getStyleClass().add("login-card");
        card.setMaxWidth(700);
        card.setPadding(new Insets(36));

        // ── Icon + Title ────────────────────────────────────────────────────
        StackPane iconCircle = new StackPane();
        iconCircle.getStyleClass().add("login-icon-circle-blue");
        iconCircle.setPrefSize(70, 70);
        Label iconText = new Label("E");
        iconText.getStyleClass().add("login-icon-letter");
        iconCircle.getChildren().add(iconText);

        Label title    = new Label("Event Management System");
        title.getStyleClass().add("login-title");
        Label subtitle = new Label("Sign in to your account");
        subtitle.getStyleClass().add("login-subtitle");

        // ── Email ───────────────────────────────────────────────────────────
        Label emailLabel = new Label("Email Address");
        emailLabel.getStyleClass().add("field-label");
        TextField emailField = new TextField();
        emailField.getStyleClass().add("input-field");
        emailField.setPromptText("your@email.com");

        // ── Password ────────────────────────────────────────────────────────
        Label passwordLabel = new Label("Password");
        passwordLabel.getStyleClass().add("field-label");
        PasswordField passwordField = new PasswordField();
        passwordField.getStyleClass().add("input-field");
        passwordField.setPromptText("Enter your password");

        // ── Password strength hint (shown only in register mode) ────────────
        Label pwHint = new Label("Min 8 characters, 1 uppercase letter, 1 number.");
        pwHint.getStyleClass().add("footer-text");
        pwHint.setVisible(false);
        pwHint.setManaged(false);

        // ── Role selector (register mode only) ─────────────────────────────
        Label registerRoleLabel = new Label("Register as");
        registerRoleLabel.getStyleClass().add("field-label");
        registerRoleLabel.setVisible(false);
        registerRoleLabel.setManaged(false);

        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll("audience", "volunteer");
        roleCombo.setValue("audience");
        roleCombo.setMaxWidth(Double.MAX_VALUE);
        roleCombo.setVisible(false);
        roleCombo.setManaged(false);

        // ── Message label ───────────────────────────────────────────────────
        Label messageLabel = new Label();
        messageLabel.getStyleClass().add("message-label");
        messageLabel.setWrapText(true);

        // ── Buttons ─────────────────────────────────────────────────────────
        Button loginButton = new Button("Sign In");
        loginButton.getStyleClass().addAll("login-button", "blue-button");
        loginButton.setMaxWidth(Double.MAX_VALUE);

        Button registerToggleButton = new Button("Register New Account");
        registerToggleButton.getStyleClass().add("secondary-button");
        registerToggleButton.setMaxWidth(Double.MAX_VALUE);

        Button registerSubmitButton = new Button("Create Account");
        registerSubmitButton.getStyleClass().addAll("login-button", "green-button");
        registerSubmitButton.setMaxWidth(Double.MAX_VALUE);
        registerSubmitButton.setVisible(false);
        registerSubmitButton.setManaged(false);

        Button backToLoginButton = new Button("← Back to Sign In");
        backToLoginButton.getStyleClass().add("back-button");
        backToLoginButton.setVisible(false);
        backToLoginButton.setManaged(false);

        // ── Footer ──────────────────────────────────────────────────────────
        Label footerText = new Label("Demo: audience@event.com / audience1  |  admin@event.com / admin123");
        footerText.getStyleClass().add("footer-text");

        // ── Toggle to register mode ─────────────────────────────────────────
        registerToggleButton.setOnAction(e -> {
            setVisible(true,  registerRoleLabel, roleCombo, registerSubmitButton, backToLoginButton, pwHint);
            setVisible(false, loginButton, registerToggleButton);
            emailField.clear();
            passwordField.clear();
            subtitle.setText("Create a new account");
            messageLabel.setText("");
        });

        // ── Toggle back to login mode ───────────────────────────────────────
        backToLoginButton.setOnAction(e -> {
            setVisible(false, registerRoleLabel, roleCombo, registerSubmitButton, backToLoginButton, pwHint);
            setVisible(true,  loginButton, registerToggleButton);
            emailField.clear();
            passwordField.clear();
            subtitle.setText("Sign in to your account");
            messageLabel.setText("");
        });

        // ── Login action ────────────────────────────────────────────────────
        loginButton.setOnAction(e -> {
            String email    = emailField.getText().trim();
            String password = passwordField.getText().trim();

            if (email.isEmpty() || password.isEmpty()) {
                setMsg(messageLabel, "Please enter your email and password.", true);
                return;
            }

            User user = AuthService.login(email, password);

            if (user == null) {
                setMsg(messageLabel, "Invalid email or password.", true);
                return;
            }

            // Volunteer pending approval check
            if ("volunteer".equals(user.role) && !user.approved) {
                setMsg(messageLabel,
                        "Your volunteer account is pending admin approval. Please wait.", true);
                return;
            }

            AppRouter.currentUser = user;
            AppRouter.showDashboard();
        });

        // ── Register action ─────────────────────────────────────────────────
        registerSubmitButton.setOnAction(e -> {
            String email    = emailField.getText().trim();
            String password = passwordField.getText().trim();
            String role     = roleCombo.getValue();

            if (email.isEmpty() || password.isEmpty()) {
                setMsg(messageLabel, "Please fill in all fields.", true);
                return;
            }

            String error = AuthService.register(email, password, role);

            if (error == null) {
                // Success — tailor message based on role
                if ("volunteer".equals(role)) {
                    setMsg(messageLabel,
                            "Volunteer account created! Please wait for admin approval before signing in.",
                            false);
                } else {
                    setMsg(messageLabel, "Account created! You can now sign in.", false);
                }
                emailField.clear();
                passwordField.clear();
            } else {
                setMsg(messageLabel, error, true);
            }
        });

        card.getChildren().addAll(
                iconCircle,
                title,
                subtitle,
                emailLabel,
                emailField,
                passwordLabel,
                passwordField,
                pwHint,
                registerRoleLabel,
                roleCombo,
                loginButton,
                registerSubmitButton,
                registerToggleButton,
                backToLoginButton,
                footerText,
                messageLabel
        );

        wrapper.getChildren().add(card);
        setCenter(wrapper);
    }

    // Show/hide a group of nodes together (both visible and managed)
    private void setVisible(boolean visible, javafx.scene.Node... nodes) {
        for (javafx.scene.Node n : nodes) {
            n.setVisible(visible);
            n.setManaged(visible);
        }
    }

    private void setMsg(Label label, String text, boolean isError) {
        label.setText(text);
        label.getStyleClass().removeAll("error-message", "success-message");
        label.getStyleClass().add(isError ? "error-message" : "success-message");
    }
}
