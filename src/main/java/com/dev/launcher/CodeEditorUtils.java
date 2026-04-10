package com.dev.launcher;

import com.dev.launcher.os.SystemOS;
import java.io.IOException;
import java.nio.file.Path;

public class CodeEditorUtils {
  public static void openInIntelliJ(Path projectPath) {
    try {
      ProcessBuilder builder = new ProcessBuilder(buildEditorCommand(projectPath));
      builder.start();
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  private static String[] buildEditorCommand(Path pathToOpen) {
    if (SystemOS.isWindows()) {
      return new String[] {"cmd", "/c", "idea", pathToOpen.toAbsolutePath().toString()};
    }
    if (SystemOS.isMac()) {
      return new String[] {"idea", pathToOpen.toAbsolutePath().toString()};
    }
    if (SystemOS.isLinux()) {
      return new String[] {"idea", pathToOpen.toAbsolutePath().toString()};
    }

    return new String[0];
  }
}
