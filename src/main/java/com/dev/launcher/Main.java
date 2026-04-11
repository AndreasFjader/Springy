package com.dev.launcher;

import com.dev.launcher.scanner.PortExtractor;
import com.dev.launcher.scanner.ProjectScanner;
import com.dev.launcher.ui.ProjectRow;
import java.io.File;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

public class Main extends Application {

  private VBox projectListContainer;

  Button selectDirButton;
  Button refreshButton;

  public static void main(String[] args) {
    launch(args);
  }

  @Override
  public void start(Stage primaryStage) {
    primaryStage.setTitle("Quinyx microservice launcher");

    setupButtons(primaryStage);

    SplitPane splitPane = new SplitPane();
    splitPane.setOrientation(Orientation.HORIZONTAL);
    splitPane.getStyleClass().add("split-pane");

    StackPane controlWrapper = new StackPane();
    controlWrapper.setPadding(new Insets(15, 7.5, 15, 15));
    controlWrapper.getStyleClass().add("control-wrapper");
    controlWrapper.setMinWidth(310);
    controlWrapper.setMaxWidth(310);
    controlWrapper.setPrefWidth(310);

    StackPane dashboardWrapper = new StackPane();
    dashboardWrapper.setPadding(new Insets(15, 15, 15, 7.5));
    dashboardWrapper.getStyleClass().add("dashboard-wrapper");

    VBox controlPanel = createControlPanel();
    VBox dashboardPanel = createDashboardPanel();

    controlWrapper.getChildren().add(controlPanel);
    dashboardWrapper.getChildren().add(dashboardPanel);

    splitPane.getItems().addAll(controlWrapper, dashboardWrapper);
    splitPane.setDividerPositions(0.25f);

    Scene scene = new Scene(splitPane, 800, 600);
    scene
        .getStylesheets()
        .add(Objects.requireNonNull(getClass().getResource("/styles/main.css")).toExternalForm());
    primaryStage.setScene(scene);
    primaryStage.show();
  }

  private void setupButtons(Stage parentWindow) {
    selectDirButton = new Button("Select Directory");
    selectDirButton.setMinWidth(200);
    selectDirButton.setOnAction(
        e -> {
          DirectoryChooser dc = new DirectoryChooser();
          File selected = dc.showDialog(parentWindow);
          if (selected != null) {
            refreshList(selected.toPath());
          }
        });

    refreshButton = new Button("Refresh all");
    refreshButton.setMinWidth(200);
  }

  private VBox createDashboardPanel() {
    VBox dashboardPanel = new VBox(15);
    dashboardPanel.setPadding(new Insets(20));
    dashboardPanel.getStylesheets().add("dashboard-panel");

    Label title = new Label("DASHBOARD");
    title.getStyleClass().add("dashboard-panel-title");

    TextField filterField = new TextField();
    filterField.setPromptText("Filter projects...");
    filterField.getStyleClass().add("dashboard-panel-filter-field");

    projectListContainer = new VBox();
    ScrollPane scrollPane = new ScrollPane(projectListContainer);
    scrollPane.setFitToWidth(true);
    scrollPane.setStyle("-fx-background-color:transparent;");
    VBox.setVgrow(scrollPane, Priority.ALWAYS);

    dashboardPanel.getChildren().addAll(title, filterField, scrollPane);

    return dashboardPanel;
  }

  private VBox createControlPanel() {
    VBox controlPanel = new VBox(15);
    controlPanel.setPadding(new Insets(20));
    controlPanel.getStyleClass().add("control-panel");
    controlPanel.setMinWidth(280);
    controlPanel.setPrefWidth(280);
    controlPanel.setMaxWidth(280);

    Label title = new Label("CONTROL PANEL");
    title.getStyleClass().add("control-panel-title");

    Label actionsHeader = new Label("ACTIONS");
    actionsHeader.getStyleClass().add("control-panel-inner-headers");

    VBox actionsGroup = new VBox(10, actionsHeader, selectDirButton, refreshButton);
    actionsGroup.setAlignment(Pos.CENTER_LEFT);
    actionsGroup.getStyleClass().add("control-panel-actions-group");

    Label settingsHeader = new Label("SETTINGS");
    settingsHeader.getStyleClass().add("control-panel-inner-headers");

    VBox settingsGroup = new VBox(10, settingsHeader);
    settingsGroup.setAlignment(Pos.CENTER_LEFT);
    settingsGroup.getStyleClass().add("control-panel-settings-group");

    Label monorepoPathLabel = new Label("Monorepo: (Not selected)");
    monorepoPathLabel.getStyleClass().add("control-panel-monorepo-path");
    monorepoPathLabel.setWrapText(true);

    Label scanStatusLabel = new Label("Scan Status: Idle");
    scanStatusLabel.getStyleClass().add("control-panel-scan-status");

    VBox statusGroup = new VBox(5, monorepoPathLabel, scanStatusLabel);

    Region spacer = new Region();
    VBox.setVgrow(spacer, Priority.ALWAYS);

    controlPanel
        .getChildren()
        .addAll(
            title,
            new Separator(),
            actionsGroup,
            new Separator(),
            settingsGroup,
            spacer,
            statusGroup);

    return controlPanel;
  }

  private void refreshList(Path rootPath) {
    projectListContainer.getChildren().clear();

    ProgressIndicator loaderIndicator = new ProgressIndicator();
    loaderIndicator.setMaxSize(50, 50);

    projectListContainer.setAlignment(Pos.CENTER);
    projectListContainer.getChildren().add(loaderIndicator);

    Thread.ofVirtual()
        .start(
            () -> {
              try {
                List<Path> projects = ProjectScanner.findSpringBootProjects(rootPath);
                projects.sort(sortPathByNameAscending());

                Platform.runLater(
                    () -> {
                      projectListContainer.getChildren().remove(loaderIndicator);
                      projectListContainer.setAlignment(Pos.TOP_LEFT);

                      if (projects.isEmpty()) {
                        projectListContainer
                            .getChildren()
                            .add(new Label("No Spring Boot projects found."));
                      } else {
                        for (Path path : projects) {
                          projectListContainer
                              .getChildren()
                              .add(new ProjectRow(path, PortExtractor.findSpecifiedPort(path)));
                        }
                      }
                    });
              } catch (Exception e) {
                Platform.runLater(
                    () -> {
                      projectListContainer.getChildren().remove(loaderIndicator);
                      projectListContainer.getChildren().add(new Label("Error: " + e.getMessage()));
                    });
              }
            });
  }

  private static Comparator<Path> sortPathByNameAscending() {
    return Comparator.comparing(p -> p.getFileName().toString());
  }
}
