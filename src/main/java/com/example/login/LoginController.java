package com.example.login;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    // List of valid users loaded from users.txt
    private final ArrayList<User> validUsers = new ArrayList<>();

    // Parameters received from Main
    private int limitAttempts;
    private int lockDuration;    // in seconds

    // Count of password mistakes per valid user
    private final Map<String, Integer> attemptsPerUser = new HashMap<>();

    // Lock time per user
    private final Map<String, Long> blockUntilPerUser = new HashMap<>();

    @FXML
    public void initialize() {
        errorLabel.setText("");

        // Clear error message when user starts typing again
        usernameField.setOnKeyTyped(e -> errorLabel.setText(""));
        passwordField.setOnKeyTyped(e -> errorLabel.setText(""));

        loadUsers();
    }

    // Receives limits from Main class
    public void setLimits(int attempts, int seconds) {
        this.limitAttempts = attempts;
        this.lockDuration = seconds;
    }

    // Load users from users.txt file
    private void loadUsers() {
        try (InputStream is = getClass().getResourceAsStream("/com/example/login/users.txt")) {

            if (is == null) {
                errorLabel.setText("Users file not found");
                return;
            }

            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            String line;

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split("\\s+");
                if (parts.length != 2) continue;

                try {
                    validUsers.add(new User(parts[0], parts[1]));
                } catch (IllegalArgumentException e) {
                    // Ignore invalid lines in file
                }
            }

        } catch (Exception e) {
            errorLabel.setText("Error loading users");
        }
    }

    @FXML
    void onLogin(ActionEvent event) {

        String user = usernameField.getText().trim();
        String pass = passwordField.getText();

        Thread t = new Thread(() -> {

            long now = System.currentTimeMillis();

            // If user is currently locked, do not allow login attempt
            synchronized (this) {
                Long blockUntil = blockUntilPerUser.get(user);
                if (blockUntil != null && now < blockUntil) {
                    long secondsLeft = (blockUntil - now + 999) / 1000;
                    Platform.runLater(() ->
                            errorLabel.setText("Too many attempts. Locked for ~" + secondsLeft + " seconds."));
                    return;
                }
            }


            try {
                new User(user, pass);
            } catch (IllegalArgumentException e) {

                String msg = e.getMessage();
                Platform.runLater(() -> errorLabel.setText(msg));

                // Invalid email or too long username - do NOT count as failed attempt
                if (msg.equals("Please enter a valid Email as username") ||
                        msg.equals("Username is too long, try something shorter")) {
                    return;
                }

                //  email format is valid, but password format is invalid
                // Count this only if the user actually exists in the system
                if (isExistingUser(user)) {
                    handleFailure(user);
                }

                return;
            }

            // email and password format are valid
            boolean userExists = false;
            boolean passwordMatches = false;

            for (User u : validUsers) {
                if (u.getName().equals(user)) {
                    userExists = true;
                    if (u.getPassword().equals(pass)) {
                        passwordMatches = true;
                    }
                    break;
                }
            }

            // Successful login
            if (userExists && passwordMatches) {
                synchronized (this) {
                    attemptsPerUser.remove(user);
                    blockUntilPerUser.remove(user);
                }
                Platform.runLater(this::showWelcome);
                return;
            }

            // Valid email but user does not exist
            if (!userExists) {
                Platform.runLater(() ->
                        errorLabel.setText("INCORRECT USERNAME"));
                return;
            }

            // User exists but password is incorrect
            Platform.runLater(() ->
                    errorLabel.setText("INCORRECT PASSWORD TRY AGAIN"));

            handleFailure(user);
        });

        t.setDaemon(true);
        t.start();
    }

    // Checks if email exists in users list
    private boolean isExistingUser(String user) {
        for (User u : validUsers) {
            if (u.getName().equals(user)) {
                return true;
            }
        }
        return false;
    }

    // Open welcome screen after successful login
    private void showWelcome() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/login/welcome.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            errorLabel.setText("Error loading screen");
        }
    }

    // Handles password failure count and locking mechanism
    private void handleFailure(String user) {

        Thread t = new Thread(() -> {

            int current;
            boolean reachedLimit;

            synchronized (this) {
                current = attemptsPerUser.getOrDefault(user, 0) + 1;
                attemptsPerUser.put(user, current);

                // Debug output for testing
                System.out.println("DEBUG -> password attempts for '" + user + "' = " + current);

                reachedLimit = (current >= limitAttempts);
                if (reachedLimit) {
                    long blockUntil = System.currentTimeMillis() + lockDuration * 1000L;
                    blockUntilPerUser.put(user, blockUntil);
                }
            }

            if (!reachedLimit) return;

            // User reached maximum password attempts
            Platform.runLater(() ->
                    errorLabel.setText("Too many attempts. Locked for " + lockDuration + " seconds."));

            try {
                Thread.sleep(lockDuration * 1000L);
            } catch (InterruptedException ignored) {}

            synchronized (this) {
                attemptsPerUser.put(user, 0);
                blockUntilPerUser.remove(user);
            }

            Platform.runLater(() -> errorLabel.setText(""));
        });

        t.setDaemon(true);
        t.start();
    }
}
