package com.hms.config;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.MapPropertySource;

/** Load .env without overriding process variables, then adapt the Flask database URL. */
public class EnvironmentConfig implements ApplicationContextInitializer<ConfigurableApplicationContext> {
    @Override public void initialize(ConfigurableApplicationContext context) {
        var env = context.getEnvironment();
        Map<String, Object> values = new LinkedHashMap<>();
        String configured = env.getProperty("HMS_ENV_FILE", ".env");
        Path path = Path.of(configured);
        if (Files.exists(path)) {
            try {
                for (String raw : Files.readAllLines(path)) {
                    String line = raw.strip();
                    if (line.startsWith("export ")) line = line.substring(7).strip();
                    int equal = line.indexOf('=');
                    if (equal < 1 || line.startsWith("#")) continue;
                    String key = line.substring(0, equal).strip();
                    String value = line.substring(equal + 1).strip();
                    if (value.length() >= 2 && ((value.startsWith("\"") && value.endsWith("\"")) ||
                            (value.startsWith("'") && value.endsWith("'")))) {
                        value = value.substring(1, value.length() - 1);
                    } else {
                        int comment = value.indexOf(" #");
                        if (comment >= 0) value = value.substring(0, comment).stripTrailing();
                    }
                    if (!env.containsProperty(key)) values.put(key, value);
                }
            } catch (java.io.IOException e) { throw new IllegalStateException("Cannot read HMS_ENV_FILE", e); }
        }
        env.getPropertySources().addLast(new MapPropertySource("flaskDotenv", values));
        String rawUrl = env.getProperty("DATABASE_URL", "mysql://root:@localhost/hmdbms_final");
        if (!env.containsProperty("HMS_JDBC_URL")) {
            Map<String, Object> database = databaseProperties(rawUrl);
            env.getPropertySources().addFirst(new MapPropertySource("flaskDatabase", database));
        }
    }

    public static Map<String, Object> databaseProperties(String value) {
        if (value.startsWith("jdbc:")) return Map.of("HMS_JDBC_URL", value);
        URI uri = URI.create(value.replaceFirst("^mysql\\+mysqldb:", "mysql:"));
        String scheme = uri.getScheme();
        if (!Set.of("mysql", "mariadb").contains(scheme)) {
            throw new IllegalArgumentException("DATABASE_URL must use mysql://, mariadb://, or jdbc:");
        }
        String[] credentials = Optional.ofNullable(uri.getRawUserInfo()).orElse("root:").split(":", 2);
        String user = decode(credentials[0]);
        String password = credentials.length > 1 ? decode(credentials[1]) : "";
        String host = uri.getHost();
        if (host == null) throw new IllegalArgumentException("DATABASE_URL is missing a valid host");
        String url = "jdbc:" + scheme + "://" + host + (uri.getPort() < 0 ? "" : ":" + uri.getPort()) + uri.getRawPath();
        if (uri.getRawQuery() != null) url += "?" + uri.getRawQuery();
        return Map.of("HMS_JDBC_URL", url, "HMS_DB_USERNAME", user, "HMS_DB_PASSWORD", password);
    }
    private static String decode(String value) {
        return URLDecoder.decode(value.replace("+", "%2B"), StandardCharsets.UTF_8);
    }
}
