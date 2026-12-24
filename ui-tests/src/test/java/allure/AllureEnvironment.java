package allure;

import base.Config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Пишет в allure-results два файла, которые Allure подхватывает автоматически:
 *  - environment.properties -> блок "Environment" в отчёте
 *  - categories.json        -> группировка падений по причинам
 */
public final class AllureEnvironment {

    private static final Path RESULTS = Paths.get("build", "allure-results");

    private AllureEnvironment() {
    }

    public static void write() {
        try {
            Files.createDirectories(RESULTS);
            Files.writeString(RESULTS.resolve("environment.properties"), environment(), StandardCharsets.UTF_8);
            Files.writeString(RESULTS.resolve("categories.json"), categories(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("[AllureEnvironment] не удалось записать: " + e.getMessage());
        }
    }

    private static String environment() {
        return """
                BaseUrl=%s
                Browser=%s
                Headless=%s
                TimeoutMs=%d
                Java=%s
                OS=%s %s
                Stand=%s
                """.formatted(
                Config.BASE_URL,
                Config.BROWSER,
                Config.HEADLESS,
                Config.ELEMENT_TIMEOUT,
                System.getProperty("java.version"),
                System.getProperty("os.name"),
                System.getProperty("os.arch"),
                System.getenv().getOrDefault("STAND", "local")
        );
    }

    private static String categories() {
        return """
                [
                  {
                    "name": "🐞 Известный баг приложения",
                    "matchedStatuses": ["failed"],
                    "messageRegex": ".*БАГ ПРИЛОЖЕНИЯ.*"
                  },
                  {
                    "name": "⏱️ Таймаут ожидания элемента",
                    "matchedStatuses": ["failed"],
                    "messageRegex": ".*(TimeoutException|Element not found|should have|Expected).*"
                  },
                  {
                    "name": "🔌 Проблема окружения / сети",
                    "matchedStatuses": ["broken"],
                    "messageRegex": ".*(ECONNREFUSED|ERR_CONNECTION|ERR_NAME_NOT_RESOLVED|SocketTimeout).*"
                  },
                  {
                    "name": "🧹 Упала очистка тестовых данных",
                    "matchedStatuses": ["failed"],
                    "traceRegex": ".*cleanup.*"
                  },
                  {
                    "name": "✅ Прочее",
                    "matchedStatuses": ["failed", "broken"]
                  }
                ]
                """;
    }
}