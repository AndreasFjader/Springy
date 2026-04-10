package com.dev.launcher.scanner;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ProjectScanner {

  private static final String SPRING_BOOT_IDENTIFIER = "spring-boot";
  private static final Set<String> directoriesToIgnore =
      Set.of("target", "build", "src", "node_modules", ".git", ".gitignore", ".idea");

  public static List<Path> findSpringBootProjects(Path rootPath) throws IOException {

    List<Path> projects = new ArrayList<>();
    Files.walkFileTree(
        rootPath,
        new SimpleFileVisitor<>() {

          @Override
          public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
            String name = dir.getFileName().toString();

            if (directoriesToIgnore.contains(name)) {
              return FileVisitResult.SKIP_SUBTREE;
            }

            if (isSpringBootProject(dir)) {
              projects.add(dir);
              return FileVisitResult.SKIP_SUBTREE;
            }

            return FileVisitResult.CONTINUE;
          }
        });

    return projects;
  }

  private static boolean isSpringBootProject(Path dir) {
    Path mavenManifest = dir.resolve("pom.xml");
    Path gradleManifest = dir.resolve("build.gradle");

    return (Files.exists(mavenManifest) && fileContainsSpringBootIdentifier(mavenManifest))
        || (Files.exists(gradleManifest) && fileContainsSpringBootIdentifier(gradleManifest));
  }

  private static boolean fileContainsSpringBootIdentifier(Path path) {
    try {
      return Files.readString(path).contains(SPRING_BOOT_IDENTIFIER);
    } catch (IOException e) {
      return false;
    }
  }
}
