package persistence;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.HashMap;
import java.util.Map;

public final class PersistenceManager {

    private static final String UNIT_NAME = "uno";

    private static volatile EntityManagerFactory factory;

    private PersistenceManager() {
    }

    public static EntityManagerFactory factory() {
        EntityManagerFactory local = factory;
        if (local == null) {
            synchronized (PersistenceManager.class) {
                local = factory;
                if (local == null) {
                    local = Persistence.createEntityManagerFactory(UNIT_NAME, envOverrides());
                    factory = local;
                }
            }
        }
        return local;
    }

    private static Map<String, String> envOverrides() {
        Map<String, String> overrides = new HashMap<>();
        putIfPresent(overrides, "jakarta.persistence.jdbc.url", System.getenv("UNO_DB_URL"));
        putIfPresent(overrides, "jakarta.persistence.jdbc.user", System.getenv("UNO_DB_USER"));
        putIfPresent(overrides, "jakarta.persistence.jdbc.password", System.getenv("UNO_DB_PASSWORD"));
        return overrides;
    }

    private static void putIfPresent(Map<String, String> map, String key, String value) {
        if (value != null && !value.isEmpty()) {
            map.put(key, value);
        }
    }

    public static synchronized void close() {
        if (factory != null && factory.isOpen()) {
            factory.close();
        }
        factory = null;
    }
}
