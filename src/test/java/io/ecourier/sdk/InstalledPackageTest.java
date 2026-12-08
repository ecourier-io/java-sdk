package io.ecourier.sdk;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.jar.JarFile;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class InstalledPackageTest {
  @TempDir static Path project;
  private static Path jar;
  private static final String VERSION = System.getProperty("ecourier.packageVersion");

  @BeforeAll
  static void install() throws Exception {
    Files.writeString(project.resolve("settings.gradle"), "rootProject.name = 'consumer'");
    Files.writeString(
        project.resolve("build.gradle"),
        """
 repositories { maven { url = uri(providers.gradleProperty('repository').get()) } }
 configurations { sdk }
 dependencies { sdk "io.ecourier:ecourier:" + providers.gradleProperty('sdkVersion').get() }
 tasks.register('installSdk', Copy) {
     from configurations.sdk
     into layout.projectDirectory.dir('lib')
 }
 """);
    Path gradle =
        Path.of(
            System.getProperty("ecourier.gradleHome"), "bin", windows() ? "gradle.bat" : "gradle");
    var command =
        new ArrayList<>(
            List.of(
                gradle.toString(),
                "--offline",
                "--no-daemon",
                "--max-workers=1",
                "installSdk",
                "-Prepository=" + System.getProperty("ecourier.packageRepository"),
                "-PsdkVersion=" + VERSION));
    if (windows()) {
      command.addAll(0, List.of("cmd", "/c"));
    }
    run(command);
    jar = project.resolve("lib/ecourier-" + VERSION + ".jar");
    assertTrue(Files.isRegularFile(jar));
  }

  @Test
  void installedClientSendsItsPublishedVersion() throws Exception {
    var agent = new java.util.concurrent.atomic.AtomicReference<String>();
    try (var api =
        new LocalApi(
            exchange -> {
              agent.set(exchange.getRequestHeaders().getFirst("User-Agent"));
              LocalApi.reply(exchange, 200, "ok");
            })) {
      compile(
          "Consumer",
          """
 import io.ecourier.sdk.EcourierClient;
 import io.ecourier.sdk.EcourierClientOptions;
 class Consumer {
   public static void main(String[] args) {
     var options = EcourierClientOptions.builder().baseUrl(args[0]).build();
     var reply = new EcourierClient("local", options).request("GET", "/smoke");
     if (reply.statusCode() != 200) throw new AssertionError(reply.statusCode());
   }
 }
 """);
      run(
          List.of(
              tool("java"),
              "-cp",
              jar + java.io.File.pathSeparator + project,
              "Consumer",
              api.url()));
      assertTrue(agent.get().startsWith("ecourier-java-sdk/" + VERSION + " "));
    }
  }

  @Test
  void installedArtifactContainsItsPublicDocumentation() throws Exception {
    try (var contents = new JarFile(jar.toFile())) {
      assertNotNull(contents.getEntry("README.md"));
      assertNotNull(contents.getEntry("LICENSE"));
      assertNotNull(contents.getEntry("io/ecourier/sdk/EcourierClient.class"));
    }
  }

  @Test
  void readmeExamplesCompileAgainstInstalledArtifact() throws Exception {
    String readme = Files.readString(Path.of(System.getProperty("ecourier.readme")));
    var matcher = Pattern.compile("(?ms)^```java\\R(.*?)^```$").matcher(readme);
    var imports = new StringBuilder();
    var methods = new StringBuilder();
    while (matcher.find()) {
      String block = matcher.group(1);
      if (block.startsWith("import ")) {
        imports.append(block);
      } else {
        methods.append(block);
      }
    }
    assertFalse(methods.isEmpty());
    compile("ReadmeExamples", imports + "\nclass ReadmeExamples {\n" + methods + "\n}");
  }

  private static boolean windows() {
    return System.getProperty("os.name").toLowerCase(Locale.ROOT).startsWith("windows");
  }

  private static String tool(String name) {
    return Path.of(System.getProperty("java.home"), "bin", windows() ? name + ".exe" : name)
        .toString();
  }

  private static void compile(String name, String source) throws Exception {
    Path file = project.resolve(name + ".java");
    Files.writeString(file, source);
    run(
        List.of(
            tool("javac"),
            "--release",
            "17",
            "-Xlint:all",
            "-Werror",
            "-classpath",
            jar.toString(),
            "-d",
            project.toString(),
            file.toString()));
  }

  private static void run(List<String> command) throws Exception {
    Path log = Files.createTempFile(project, "output-", ".log");
    var builder =
        new ProcessBuilder(command)
            .directory(project.toFile())
            .redirectErrorStream(true)
            .redirectOutput(log.toFile());
    builder.environment().put("JAVA_HOME", System.getProperty("ecourier.buildJdk"));
    var process = builder.start();
    if (!process.waitFor(90, TimeUnit.SECONDS)) {
      process.destroyForcibly();
      throw new IOException("Consumer process timed out");
    }
    assertEquals(0, process.exitValue(), () -> output(log));
  }

  private static String output(Path file) {
    try {
      return Files.readString(file, StandardCharsets.UTF_8);
    } catch (IOException ex) {
      return ex.toString();
    }
  }
}
