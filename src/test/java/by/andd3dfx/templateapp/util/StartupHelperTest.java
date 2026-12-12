package by.andd3dfx.templateapp.util;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.StandardEnvironment;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StartupHelperTest {

    private MemoryAppender memoryAppender;
    private Logger logger;

    @BeforeEach
    public void attachAppender() {
        memoryAppender = new MemoryAppender();
        memoryAppender.setContext((LoggerContext) LoggerFactory.getILoggerFactory());
        logger = (Logger) LoggerFactory.getLogger(StartupHelper.class);
        logger.addAppender(memoryAppender);
        memoryAppender.start();
    }

    @AfterEach
    public void detachAppender() {
        logger.detachAppender(memoryAppender);
        memoryAppender.stop();
    }

    @Test
    void logApplicationStartup() {
        final StandardEnvironment env = new StandardEnvironment();

        StartupHelper.logApplicationStartup(env);

        List<ILoggingEvent> loggedEvents = memoryAppender.getLoggedEvents();
        assertEquals(1, loggedEvents.size());
        assertEquals(loggedEvents.get(0).getMessage(), "\n"
                + "----------------------------------------------------------\n"
                + "\tApplication '{}' is running! Access URLs:\n"
                + "\tLocal: \t\t{}://localhost:{}{}\n"
                + "\tExternal: \t{}://{}:{}{}\n"
                + "\tProfile(s): \t{}\n"
                + "----------------------------------------------------------");
    }
}
