package io.ecourier.sdk;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Finds types by their source folder. The single Java package does not tell models apart. */
final class SourceTypes {
  private SourceTypes() {}

  static List<Class<?>> in(String folder) throws IOException {
    return in(Path.of("src/main/models", folder, "io/ecourier/sdk"));
  }

  static List<Class<?>> in(Path directory) throws IOException {
    try (var files = Files.list(directory)) {
      return files
          .filter(Files::isRegularFile)
          .map(file -> file.getFileName().toString())
          .filter(
              name ->
                  name.endsWith(".java")
                      && !name.equals("package-info.java")
                      && !name.equals("module-info.java"))
          .map(name -> name.substring(0, name.length() - ".java".length()))
          .sorted()
          .<Class<?>>map(SourceTypes::load)
          .toList();
    }
  }

  private static Class<?> load(String name) {
    try {
      return Class.forName("io.ecourier.sdk." + name);
    } catch (ClassNotFoundException ex) {
      throw new IllegalStateException(ex);
    }
  }
}
