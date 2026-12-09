package com.drivelabs;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.scene.layout.VBox;
import javafx.scene.control.Button;

public class App extends Application {

    @Override
    public void start(Stage stage) {

        BorderPane screen = new BorderPane();
        
        VBox sidebar = new VBox(15);
        sidebar.getStyleClass().add("sidebar");

        Button dashboardButton = new Button("Dashboard");
        Button sessionsButton = new Button("Sessions");
        Button telemetryButton = new Button("Telemetry");
        Button driversButton = new Button("Drivers");
        
        sidebar.getChildren().addAll(
            dashboardButton,
            sessionsButton,
            telemetryButton,
            driversButton
        );
        
        dashboardButton.setOnAction(event -> {
            selectButton(dashboardButton, dashboardButton, sessionsButton, telemetryButton, driversButton);
            screen.setCenter(createPage("Dashboard"));
        });

        sessionsButton.setOnAction(event -> {
            selectButton(sessionsButton, dashboardButton, sessionsButton, telemetryButton, driversButton);
            screen.setCenter(createPage("Sessions"));
        });

        telemetryButton.setOnAction(event -> {
            selectButton(telemetryButton, dashboardButton, sessionsButton, telemetryButton, driversButton);
            screen.setCenter(createPage("Telemetry"));
        });

        driversButton.setOnAction(event -> {
            selectButton(driversButton, dashboardButton, sessionsButton, telemetryButton, driversButton);
            screen.setCenter(createPage("Drivers"));
        });
        screen.setLeft(sidebar);

        Scene scene = new Scene(screen, 1000, 650);
        scene.getStylesheets().add(
        	    getClass().getResource("/style.css").toExternalForm()
        	);
        
        Label title = new Label("Welcome to DriveLabs");
        screen.setTop(title);
        
        stage.setTitle("DriveLabs");
        stage.setScene(scene);
        
        selectButton(dashboardButton, dashboardButton, sessionsButton, telemetryButton, driversButton);
        screen.setCenter(createPage("Dashboard"));
        
        stage.show();
    }
    public static void main(String[] args) {
        launch(args);
    }
    
    private void selectButton(Button selectedButton, Button... buttons) {

        for (Button button : buttons) {
            button.getStyleClass().remove("selected");
        }

        selectedButton.getStyleClass().add("selected");
    }
    
    private VBox createPage(String pageTitle) {

        VBox page = new VBox(15);

        Label title = new Label(pageTitle);

        page.getChildren().add(title);

        return page;
    }
}