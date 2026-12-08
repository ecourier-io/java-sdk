# Contributing

Use a JDK 21 compiler and Gradle 9.2.1. From the project root, run `gradle check`. It compiles for Java 17, checks formatting and documentation, runs Error Prone and Checkstyle, and runs the JUnit tests. Use `gradle spotlessApply` to apply the formatter. Set `TEST_JAVA_HOME` to another supported JDK to run the tests and installed-package examples with that runtime.

The tests start HTTP servers on 127.0.0.1. The installed-package test resolves the artifact from a local Maven repository into an empty Gradle project. The shared conformance fixtures are available to maintainers separately. A public checkout reports them as skipped.

The Gradle source roots group transport, resources, models and webhook handling by purpose. They share one Java package so library internals can use package-private visibility.

## Maintainer verification

Before merging, run the same check with the fixture directory and lock file, using their absolute paths.

```sh
CONFORMANCE_DIR=/path/to/definition CONFORMANCE_LOCK=/path/to/lock gradle check
```

The runner checks the lock and runs each fixture as a named JUnit test. A must-fail test passes when the fixture fails at the expected location. Before releasing, repeat this command on each supported runtime available to you. CI exercises Java 17, 21, 25 and 27.

## Release

1. Confirm the lock file holds a commit and a published platform release. Both are required for an SDK release.
2. Write release notes covering caller-visible changes and any security fixes. Include the commit and the platform release the SDK was built against. The footer of the eCourier portal shows the running platform release to staff.
3. Confirm the Maven Central namespace, publishing credentials and signing key are configured. Enable GitHub private vulnerability reporting.
4. Publish a GitHub release with a tag of the form `v1.2.3`. The workflow runs the checks across the supported runtimes and publishes the signed binary, sources, documentation and POM with the tag's version. The working tree uses the placeholder version `0.0.0`.
