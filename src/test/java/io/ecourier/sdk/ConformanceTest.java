package io.ecourier.sdk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

class ConformanceTest {
  private static final java.util.Map<String, String> SKIPPED_FIXTURES = java.util.Map.of();

  @TestFactory
  List<DynamicTest> fixtures() throws Exception {
    String location = System.getenv("CONFORMANCE_DIR");
    if (location == null) {
      return List.of(
          DynamicTest.dynamicTest(
              "Fixtures require CONFORMANCE_DIR",
              () -> assumeTrue(false, "Conformance fixtures were not run")));
    }
    Path root = Path.of(location);
    pin(root);
    Path suite = root.resolve("conformance");
    var cases =
        FixtureData.YAML.readTree(suite.resolve("must-fail.yaml").toFile()).required("cases");
    var tests = new ArrayList<DynamicTest>();
    discover(root, suite.resolve("fixtures"), null, tests);
    discover(root, suite.resolve("must-fail"), cases, tests);
    return tests;
  }

  private static void discover(Path root, Path dir, JsonNode cases, List<DynamicTest> tests)
      throws IOException {
    try (Stream<Path> walk = Files.walk(dir)) {
      List<Path> paths = walk.filter(file -> file.toString().endsWith(".yaml")).sorted().toList();
      if (paths.isEmpty()) {
        throw new IOException("No fixtures under " + dir);
      }
      for (Path path : paths) {
        String name =
            dir.relativize(path).toString().replace('\\', '/').replaceFirst("\\.yaml$", "");
        String label = (cases == null ? "fixture " : "must-fail ") + name;
        tests.add(
            DynamicTest.dynamicTest(
                label,
                () -> {
                  JsonNode data = FixtureData.YAML.readTree(path.toFile());
                  if (cases == null) {
                    org.junit.jupiter.api.Assumptions.assumeFalse(
                        SKIPPED_FIXTURES.containsKey(name), () -> SKIPPED_FIXTURES.get(name));
                    FixtureCall.run(root, data);
                  } else {
                    String at = cases.required(name).required("at").textValue();
                    AssertionError failure =
                        assertThrows(FixtureData.Mismatch.class, () -> FixtureCall.run(root, data));
                    assertEquals(at, failure.getMessage());
                  }
                }));
      }
    }
  }

  private static void pin(Path root) throws Exception {
    String location = System.getenv("CONFORMANCE_LOCK");
    if (location == null) {
      throw new IOException("CONFORMANCE_LOCK is required");
    }
    JsonNode commit = FixtureData.JSON.readTree(Path.of(location).toFile()).required("commit");
    if (commit.isNull()) {
      System.out.println("Running unpinned conformance fixtures");
      return;
    }
    assertEquals(commit.asText(), git(root, "rev-parse", "HEAD"));
    assertEquals("", git(root, "status", "--porcelain"));
  }

  private static String git(Path root, String... args) throws Exception {
    var command = new ArrayList<>(List.of("git", "-C", root.toString()));
    command.addAll(List.of(args));
    Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
    String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
    assertEquals(0, process.waitFor(), output);
    return output.strip();
  }
}
