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

dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.1")
    testImplementation("org.junit.jupiter:junit-jupiter-params:5.10.1")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    testImplementation("io.rest-assured:rest-assured:5.5.0")
    testImplementation("com.google.code.gson:gson:2.10.1")
    testImplementation("org.assertj:assertj-core:3.26.0")

    testImplementation("io.qameta.allure:allure-rest-assured:2.29.0")
    testImplementation("io.qameta.allure:allure-junit5:2.29.0")
}

allure {
    version.set("2.29.0")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    systemProperty("file.encoding", "UTF-8")
    ignoreFailures = true
    testLogging {
        events("passed", "skipped", "failed", "standardOut", "standardError")
    }
}

tasks.register("openAllureReport") {
    dependsOn("allureReport")
    doLast {
        val reportFile = file("build/reports/allure-report/index.html")
        if (reportFile.exists()) {
            try {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().browse(reportFile.toURI())
                } else {
                    ProcessBuilder("cmd", "/c", "start", "", reportFile.absolutePath).start()
                }
                println("Отчёт успешно открыт: ${reportFile.absolutePath}")
            } catch (e: Exception) {
                println("Ошибка при открытии отчёта: ${e.message}")
            }
        } else {
            println("Ошибка: Файл отчёта не найден. Проверьте, что задача allureReport отработала без ошибок.")
        }
    }
}
