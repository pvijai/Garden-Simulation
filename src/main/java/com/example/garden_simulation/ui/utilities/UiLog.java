package com.example.garden_simulation.ui.utilities;

import javafx.application.Platform;
import javafx.scene.control.TextArea;
import org.apache.logging.log4j.core.Filter;
import org.apache.logging.log4j.core.Layout;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.config.Property;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;

/// This class helps show the system log in the UI while keeping it constantly up to date
public class UiLog extends AbstractAppender {

    private final TextArea target;

    public UiLog(String name,
                         Filter filter,
                         Layout<? extends Serializable> layout,
                         boolean ignoreExceptions,
                         TextArea target) {
        super(name, filter, layout, ignoreExceptions, Property.EMPTY_ARRAY);
        this.target = target;
    }

    /// Appends a new log event to the log in the UI
    @Override
    public void append(LogEvent event) {
        String msg;
        String time = java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")
                .format(java.time.Instant.ofEpochMilli(event.getTimeMillis())
                        .atZone(java.time.ZoneId.systemDefault()));

        if (getLayout() != null) {
            msg = new String(getLayout().toByteArray(event), StandardCharsets.UTF_8);
            msg = "[" + time + "] " + msg;

        } else {
            msg = String.format(
                    "[%s] %-5s %s",
                    time,
                    event.getLevel(),
                    event.getMessage().getFormattedMessage()
            );
        }

        // Make sure we update the UI on the JavaFX thread
        String finalMsg = msg;
        Platform.runLater(() -> {
            target.appendText(finalMsg + System.lineSeparator());
            target.positionCaret(target.getText().length());
        });
    }
}
