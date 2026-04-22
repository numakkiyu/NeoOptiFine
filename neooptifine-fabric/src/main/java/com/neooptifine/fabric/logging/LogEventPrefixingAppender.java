package com.neooptifine.fabric.logging;

import com.neooptifine.util.EmbeddedBackendLoggerNames;
import java.util.Objects;
import org.apache.logging.log4j.core.Appender;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.impl.LocationAware;
import org.apache.logging.log4j.core.impl.Log4jLogEvent;

final class LogEventPrefixingAppender extends AbstractAppender {
    private final Appender delegate;

    LogEventPrefixingAppender(String name, Appender delegate) {
        super(name, null, delegate.getLayout(), delegate.ignoreExceptions());
        this.delegate = delegate;
    }

    @Override
    public boolean requiresLocation() {
        return delegate instanceof LocationAware locationAware && locationAware.requiresLocation();
    }

    @Override
    public void append(LogEvent event) {
        if (event == null) {
            return;
        }

        String rewrittenLoggerName = EmbeddedBackendLoggerNames.rewriteDisplayLoggerName(event.getLoggerName());
        if (Objects.equals(rewrittenLoggerName, event.getLoggerName())) {
            delegate.append(event);
            return;
        }

        delegate.append(new Log4jLogEvent.Builder(event).setLoggerName(rewrittenLoggerName).build());
    }
}
