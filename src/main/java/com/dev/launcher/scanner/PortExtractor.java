package com.dev.launcher.scanner;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class PortExtractor {

  private PortExtractor() {
    throw new IllegalStateException("Utility class");
  }

  public static final int PORT_NOT_FOUND = -1;

  /**
   * Extracts the port from the test.yml file in the project's config directory. Currently, it does
   * not support other environments.
   */
  public static int findSpecifiedPort(Path projectPath) {
    Path resources = projectPath.resolve("config").resolve("test.yml");

    if (Files.exists(resources)) {
      return resolvePort(resources);
    }

    return PORT_NOT_FOUND;
  }

  /** Resolves the port from a .yml file. */
  private static int resolvePort(Path projectPath) {
    try {
      List<String> lines = Files.readAllLines(projectPath);
      boolean inServerBlock = false;

      for (var line : lines) {
        String trimmedLine = line.trim();
        if (trimmedLine.startsWith("server:")) {
          inServerBlock = true;
          continue;
        }

        if (inServerBlock && trimmedLine.startsWith("port:")) {
          String[] portString = trimmedLine.split(":");

          if (portString.length != 2) {
            continue; // TODO: Error handling?
          }

          String port = portString[1].trim().split("#")[0].trim();

          return Integer.parseInt(port);
        }

        if (!line.startsWith(" ") && !line.isEmpty() && !trimmedLine.startsWith("server:")) {
          inServerBlock = false;
        }
      }

    } catch (IOException e) {
      return PORT_NOT_FOUND;
    }

    return PORT_NOT_FOUND;
  }
}
