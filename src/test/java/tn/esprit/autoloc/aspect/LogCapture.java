package tn.esprit.autoloc.aspect;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * Garde en mémoire les messages journalisés par une classe pendant un test.
 */
class LogCapture extends Handler implements AutoCloseable {

    private final Logger logger;
    private final List<String> messages = new ArrayList<>();

    LogCapture(Class<?> classe) {
        logger = Logger.getLogger(classe.getName());
        logger.addHandler(this);
    }

    List<String> getMessages() {
        return messages;
    }

    @Override
    public void publish(LogRecord logRecord) {
        messages.add(logRecord.getMessage());
    }

    @Override
    public void flush() {
        // rien à vider : les messages sont gardés en mémoire
    }

    @Override
    public void close() {
        logger.removeHandler(this);
    }
}
