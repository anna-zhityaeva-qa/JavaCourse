package base;

public final class Config {

    private Config() {
    }

    public static final String BASE_URL            = env("BASE_URL",            "http://localhost:8080");
    public static final String ADMIN_LOGIN         = env("ADMIN_LOGIN",         "admin");
    public static final String ADMIN_PASSWORD      = env("ADMIN_PASSWORD",      "secret123");
    public static final String START_PRODUCT_PRICE = env("START_PRODUCT_PRICE", "999");

    public static final int     ELEMENT_TIMEOUT = intEnv("ELEMENT_TIMEOUT", 10_000);
    public static final boolean HEADLESS        = boolEnv("HEADLESS",        false);
    public static final String  BROWSER         = env("BROWSER",             "chrome");

    // ---------- helpers ----------

    private static String env(String key, String def) {
        String v = System.getenv(key);
        return (v == null || v.isBlank()) ? def : v.trim();
    }

    private static int intEnv(String key, int def) {
        String v = System.getenv(key);
        if (v == null || v.isBlank()) return def;
        try {
            return Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static boolean boolEnv(String key, boolean def) {
        String v = System.getenv(key);
        return (v == null || v.isBlank()) ? def : Boolean.parseBoolean(v.trim());
    }

    public static void printConfiguration() {
        System.out.printf("""
                ==================== CONFIG ====================
                 baseUrl   = %s
                 browser   = %s
                 headless  = %s
                 timeout   = %d ms
                 admin     = %s
                ================================================%n""",
                BASE_URL, BROWSER, HEADLESS, ELEMENT_TIMEOUT, ADMIN_LOGIN);
    }

    
}