package com.drivelabs;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.scene.layout.VBox;
import javafx.scene.control.Button;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;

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
            screen.setCenter(createTelemetryPage());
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
    

private VBox createTelemetryPage() {

    VBox page = new VBox(15);

    Label title = new Label("Telemetry Analysis");
    Label lapLabel = new Label("Select Lap:");

    ComboBox<String> lapSelector = new ComboBox<>();

    lapSelector.getItems().addAll(
        "Lap 1 - 2:35.420",
        "Lap 2 - 2:34.582",
        "Lap 3 - 2:36.105"
    );

    lapSelector.setPromptText("Choose a lap");

    NumberAxis xAxis = new NumberAxis();
    xAxis.setLabel("Distance around lap (%)");

    NumberAxis yAxis = new NumberAxis(0, 100, 10);
    yAxis.setLabel("Brake pressure (%)");

    LineChart<Number, Number> brakeChart =
        new LineChart<>(xAxis, yAxis);

    brakeChart.setTitle("Brake Pressure");
    brakeChart.setAnimated(false);
    brakeChart.setCreateSymbols(false);
    brakeChart.setLegendVisible(false);

    brakeChart.setPrefHeight(250);
    brakeChart.setMaxHeight(250);
    
    page.getChildren().addAll(
        title,
        lapLabel,
        lapSelector,
        brakeChart
    );

    return page;
}

}