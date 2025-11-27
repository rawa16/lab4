package com.example.login;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.List;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {

        // Read parameters from the command line:
        // args[0] = maximum number of failed attempts (n)
        // args[1] = block duration in seconds (t)
        List<String> args = getParameters().getRaw();
        if (args.size() < 2) {
            System.err.println("Usage: java ... Main <maxAttempts> <blockSeconds>");
            System.exit(1);
        }

        int maxAttempts = Integer.parseInt(args.get(0));
        int blockSeconds = Integer.parseInt(args.get(1));

        System.out.println("DEBUG MAIN -> maxAttempts = " + maxAttempts + ", blockSeconds = " + blockSeconds);

        // Load the login screen
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("login.fxml"));
        Scene scene = new Scene(loader.load());

        // Pass n and t to the controller
        LoginController controller = loader.getController();
        controller.setLimits(maxAttempts, blockSeconds);

        primaryStage.setTitle("Login System");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        // Must pass args so getParameters() will work
        launch(args);
    }
}
