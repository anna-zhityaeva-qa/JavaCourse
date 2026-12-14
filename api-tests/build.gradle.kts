plugins {
    java
}

group = "com.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    // 1. Selenium WebDriver
    testImplementation("org.seleniumhq.selenium:selenium-java:4.15.0")

    // 2. JUnit 5 (Jupiter) — агрегатор одной строкой
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.1")

    // 3. Gson (если нужен)
    testImplementation("com.google.code.gson:gson:2.10.1")

    // 4. AssertJ (если нужен)
    testImplementation("org.assertj:assertj-core:3.26.0")
}

tasks.withType<Test> {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
        showStandardStreams = true
    }
}