package com.dev.launcher.os;

public class SystemOS {

  public static boolean isWindows() {
    return System.getProperty("os.name").toLowerCase().contains("win");
  }

  public static boolean isMac() {
    return System.getProperty("os.name").toLowerCase().contains("mac");
  }

  public static boolean isLinux() {
    return System.getProperty("os.name").toLowerCase().contains("nux");
  }
}
