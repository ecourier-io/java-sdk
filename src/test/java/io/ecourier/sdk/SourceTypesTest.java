package io.ecourier.sdk;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SourceTypesTest {
  @Test
  void discoversOnlyTypeSourceFiles(@TempDir Path directory) throws IOException {
    Files.createFile(directory.resolve("CompanyData.java"));
    Files.createFile(directory.resolve(".DS_Store"));
    Files.createFile(directory.resolve("package-info.java"));
    Files.createDirectory(directory.resolve("Generated.java"));
    assertEquals(List.of(CompanyData.class), SourceTypes.in(directory));
  }
}
