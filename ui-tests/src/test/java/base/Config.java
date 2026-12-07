package base;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public final class Config {

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream is = Config.class.getClassLoader()
                .getResourceAsStream("config.properties");
             Reader reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {
            if (is == null) {
                throw new IllegalStateException("Файл config.properties не найден в resources");
            }
            PROPERTIES.load(reader);
        } catch (Exception e) {
            throw new IllegalStateException("Не удалось прочитать config.properties", e);
        }
    }

    private static String get(String key) {
        String value = PROPERTIES.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Параметр '" + key + "' не задан в config.properties");
        }
        return value.trim();
    }

    public static final String BASE_URL = get("base.url");
    public static final String API_URL = get("api.url");
    public static final int ELEMENT_TIMEOUT = Integer.parseInt(get("element.timeout"));
    public static final String LOGGING_MODE = get("logging.mode");
    public static final String ADMIN_LOGIN = get("admin.login");
    public static final String ADMIN_PASSWORD = get("admin.password");
    public static final String START_PRODUCT_NAME = get("start.product.name");
    public static final String START_PRODUCT_PRICE = get("start.product.price");

    /** Вывод всех параметров, кроме credentials */
    public static void printConfiguration() {
        System.out.println("========== КОНФИГУРАЦИЯ ПРОЕКТА ==========");
        System.out.println("URL стенда:                " + BASE_URL);
        System.out.println("URL API:                   " + API_URL);
        System.out.println("Тайм-аут поиска элементов: " + ELEMENT_TIMEOUT + " мс");
        System.out.println("Режим логирования:         " + LOGGING_MODE);
        System.out.println("Стартовый товар:           '" + START_PRODUCT_NAME
                + "', цена " + START_PRODUCT_PRICE);
        System.out.println("==========================================");
    }

    private Config() { }
}
