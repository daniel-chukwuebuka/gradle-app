# Java Application using Gradle

A small Java 17 application built and tested with Gradle, with a GitHub Actions CI/CD pipeline that builds the app, runs the tests and publishes a Docker image to GitHub Container Registry.

## Project Structure

```
gradle-app/
├── .github/workflows/ci.yml   <- CI/CD pipeline
├── app/
│   ├── build.gradle           <- build and dependency configuration
│   └── src/
│       ├── main/java/com/example/App.java
│       └── test/java/com/example/AppTest.java
├── gradle/                    <- Gradle wrapper files
├── Dockerfile                 <- packages the app as a container image
├── gradlew / gradlew.bat      <- Gradle wrapper scripts
└── settings.gradle
```

## Prerequisites

- JDK 17
- Gradle 8 or newer (or use the included wrapper, `gradlew`)

```bash
java -version
gradle -v
```

## The Application

`App.java` builds a greeting using the Apache Commons Lang library:

```java
package com.example;

import org.apache.commons.lang3.StringUtils;

public class App {
    public String greeting(String name) {
        return "Hello, " + StringUtils.capitalize(name) + "!";
    }

    public static void main(String[] args) {
        System.out.println(new App().greeting("devops"));
    }
}
```

`AppTest.java` checks the greeting with JUnit 5:

```java
@Test
void greetingWorks() {
    assertEquals("Hello, Devops!", new App().greeting("devops"));
}
```

## Automating the Build with Gradle

```bash
gradle clean build      # compile, test and package
gradle test             # run the unit tests
gradle run              # run the application
```

Expected output of `gradle run`:

```
Hello, Devops!
```

![Build](screenshots/01-build.png)
![Run](screenshots/02-run.png)
![Tests](screenshots/03-test.png)

## Dependency Management

Dependencies are declared in `app/build.gradle`. Gradle downloads them from Maven Central and resolves the libraries they depend on, so nothing has to be copied by hand.

```groovy
dependencies {
    implementation 'com.google.guava:guava:33.2.1-jre'
    implementation 'org.apache.commons:commons-lang3:3.14.0'

    testImplementation 'org.junit.jupiter:junit-jupiter:5.10.2'
    testRuntimeOnly 'org.junit.platform:junit-platform-launcher'
}
```

View the resolved dependency tree:

```bash
gradle :app:dependencies --configuration runtimeClasspath
```

![Dependencies](screenshots/04-dependencies.png)

## CI/CD Pipeline (GitHub Actions)

The workflow in `.github/workflows/ci.yml` runs on every push to `main` and on pull requests.

| Job | What it does |
|-----|--------------|
| `build` | Checks out the code, sets up JDK 17, runs `./gradlew build` (compile and tests) and uploads the app distribution as an artifact |
| `deliver` | Runs only on `main` after `build` passes. Builds the Docker image and pushes it to GitHub Container Registry (`ghcr.io`) |

![Pipeline](screenshots/05-pipeline.png)

## Docker Image

The `Dockerfile` uses a multi-stage build. The first stage compiles the app with Gradle, and the second stage copies only the result into a small Java runtime image.

```dockerfile
FROM gradle:8-jdk17 AS build
WORKDIR /src
COPY . .
RUN gradle installDist --no-daemon

FROM eclipse-temurin:17-jre
COPY --from=build /src/app/build/install/app /opt/app
ENTRYPOINT ["/opt/app/bin/app"]
```

Build and run it locally:

```bash
docker build -t gradle-app .
docker run --rm gradle-app
```

## Problems I ran into and how I fixed them

| Problem | Cause | Fix |
|---------|-------|-----|
| `java` not recognized after installing the JDK | The terminal was opened before the install, so PATH was stale | Opened a new terminal and set `JAVA_HOME` and PATH for the session |
| `winget` could not find Gradle | Gradle is not available under that package name | Installed Gradle with Chocolatey |
| `gradlew` timed out downloading Gradle | Unstable internet connection | Used the installed Gradle (`gradle build`) instead of the wrapper |
| `configuration 'runtimeClasspath' not found` | The code lives in the `app` subproject | Used `gradle :app:dependencies` |
| `JAVA_HOME is not set` | New terminal session without Java on PATH | Set `JAVA_HOME` and PATH again |

## Core DevOps Principles Shown

- **Automation:** one command builds, tests and packages the app
- **Dependency management:** libraries are declared once and resolved automatically
- **Continuous integration:** every push is built and tested automatically
- **Continuous delivery:** every successful build on `main` produces a Docker image
- **Reproducibility:** pinned versions and a containerised build give the same result on any machine
