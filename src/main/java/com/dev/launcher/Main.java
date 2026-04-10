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
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

public class Main extends Application {

  private VBox projectListContainer;

  public static void main(String[] args) {
    launch(args);
  }

  @Override
  public void start(Stage primaryStage) {
    primaryStage.setTitle("Quinyx microservice launcher");

    Button selectDirButton = new Button("Select Directory");
    selectDirButton.setMinWidth(200);

    projectListContainer = new VBox();
    ScrollPane scrollPane = new ScrollPane(projectListContainer);
    scrollPane.setFitToWidth(true);
    scrollPane.setStyle("-fx-background-color:transparent;");

    selectDirButton.setOnAction(
        e -> {
          DirectoryChooser dc = new DirectoryChooser();
          File selected = dc.showDialog(primaryStage);
          if (selected != null) {
            refreshList(selected.toPath());
          }
        });

    VBox layout = new VBox(20, selectDirButton, scrollPane);
    layout.setPadding(new Insets(25));

    Scene scene = new Scene(layout, 800, 600);
    scene
        .getStylesheets()
        .add(Objects.requireNonNull(getClass().getResource("/styles/main.css")).toExternalForm());
    primaryStage.setScene(scene);
    primaryStage.show();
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
