package survivalblock.lmsb;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SuppressWarnings("StringConcatenationArgumentToLogCall")
public class LMSB {
    public static final String MOD_ID = "lmsb";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static void info(String thing, Object... args) {
        LOGGER.info("[Let Me Search, Bro] " + thing, args);
    }

    public static void warn(String thing, Object... args) {
        LOGGER.warn("[Let Me Search, Bro] " + thing, args);
    }

    public static void error(String thing, Throwable throwable) {
        LOGGER.error("[Let Me Search, Bro] " + thing, throwable);
    }
}
