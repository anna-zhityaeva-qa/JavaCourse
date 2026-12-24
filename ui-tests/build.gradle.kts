import java.awt.Desktop

plugins {
    java
    id("io.qameta.allure")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

repositories {
    mavenCentral()
}

sourceSets {
    test {
        java {
            exclude("**/_selenide_old/**")
        }
    }
}

dependencies {
    // JUnit 5
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.1")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    // Selenide
    testImplementation("com.codeborne:selenide:7.4.1")

    // Allure
    testImplementation("io.qameta.allure:allure-selenide:2.29.0")
    testImplementation("io.qameta.allure:allure-junit5:2.29.0")

    // AssertJ
    testImplementation("org.assertj:assertj-core:3.26.0")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    systemProperty("file.encoding", "UTF-8")
    testLogging {
        events("passed", "skipped", "failed")
    }
}

// Фильтр по тегам:  ./gradlew :ui-tests:test -Dtag=smoke
(project.findProperty("tag") as String?)?.takeIf { it.isNotBlank() }?.let { tagName ->
    tasks.withType<Test>().configureEach {
        useJUnitPlatform {
            includeTags(tagName)
        }
    }
}

tasks.register("openAllureReport") {
    dependsOn("allureReport")
    doLast {
        val reportFile = file("build/reports/allure-report/index.html")

        if (reportFile.exists()) {
            try {
                if (Desktop.isDesktopSupported()) {
                    println("Отчёт успешно открыт: ${reportFile.absolutePath}")
                    Desktop.getDesktop().browse(reportFile.toURI())
                } else {
                    val pb = ProcessBuilder("cmd", "/c", "start", reportFile.absolutePath)
                    pb.start()
                    println("Запущена команда открытия отчёта: ${reportFile.absolutePath}")
                }
            } catch (e: Exception) {
                println("Ошибка при открытии отчёта: ${e.message}")
                e.printStackTrace()
            }
        } else {
            println("Файл отчёта не найден. Сначала: ./gradlew :ui-tests:test")
        }
    }
}