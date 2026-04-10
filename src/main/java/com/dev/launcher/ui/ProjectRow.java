package com.dev.launcher.ui;

import com.dev.launcher.CodeEditorUtils;
import java.nio.file.Path;

import com.dev.launcher.scanner.PortExtractor;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.CacheHint;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

public class ProjectRow extends GridPane {

  public ProjectRow(Path projectPath, int port) {

    ColumnConstraints serviceNameColumn = new ColumnConstraints();
    serviceNameColumn.setPrefWidth(300);

    ColumnConstraints portColumn = new ColumnConstraints();
    portColumn.setPrefWidth(100);

    ColumnConstraints openProjectButtonColumn = new ColumnConstraints();
    openProjectButtonColumn.setPrefWidth(300);

    this.getColumnConstraints().addAll(serviceNameColumn, portColumn);

    this.setPadding(new Insets(10));
    this.setAlignment(Pos.CENTER_LEFT);
    this.setStyle("-fx-padding: 10; -fx-border-color: #333; -fx-border-width: 0 0 1 0;");

    Label nameLabel = new Label(projectPath.getFileName().toString());
    nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.6), 5, 0.0, 0, 1);");
    nameLabel.setCache(true);
    nameLabel.setCacheHint(CacheHint.SPEED);

    String portString = "Port: " + (port == PortExtractor.PORT_NOT_FOUND ? "----" : port);
    Label portLabel = new Label(portString);

    Button openButton = new Button("Open in IntelliJ");
    openButton.setOnAction(e -> CodeEditorUtils.openInIntelliJ(projectPath));

    GridPane.setMargin(openButton, new Insets(0, 0, 0, 50));

    this.add(nameLabel, 0, 0);
    this.add(portLabel, 1, 0);
    this.add(openButton, 2, 0);
  }
}
