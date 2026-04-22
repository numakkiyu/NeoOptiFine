package com.neooptifine.fabric.logging;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.Appender;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.config.AbstractConfiguration;
import org.apache.logging.log4j.core.config.AppenderRef;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.config.LoggerConfig;

public final class EmbeddedBackendLogPrefixInstaller {
    private static final AtomicBoolean INSTALLED = new AtomicBoolean(false);
    private static final String APPENDER_SUFFIX = ".neooptifine_prefixed";
    private static final Set<String> TARGET_APPENDERS = Set.of(
        "SysOut",
        "LatestFile",
        "ServerGuiConsole",
        "DebugFile"
    );

    private EmbeddedBackendLogPrefixInstaller() {
    }

    public static void install() {
        if (!INSTALLED.compareAndSet(false, true)) {
            return;
        }

        Object contextHandle = LogManager.getContext(false);
        if (!(contextHandle instanceof LoggerContext context)) {
            return;
        }

        if (!(context.getConfiguration() instanceof AbstractConfiguration configuration)) {
            return;
        }

        Map<String, String> wrapperNames = createAppenderWrappers(configuration);
        if (wrapperNames.isEmpty()) {
            return;
        }

        rebindLogger(configuration.getRootLogger(), configuration, wrapperNames);
        for (LoggerConfig loggerConfig : configuration.getLoggers().values()) {
            rebindLogger(loggerConfig, configuration, wrapperNames);
        }
        context.updateLoggers();
    }

    private static Map<String, String> createAppenderWrappers(AbstractConfiguration configuration) {
        Map<String, String> wrapperNames = new LinkedHashMap<>();
        for (String appenderName : TARGET_APPENDERS) {
            Appender delegate = configuration.getAppender(appenderName);
            if (delegate == null) {
                continue;
            }

            String wrapperName = appenderName + APPENDER_SUFFIX;
            if (configuration.getAppender(wrapperName) == null) {
                LogEventPrefixingAppender wrapper = new LogEventPrefixingAppender(wrapperName, delegate);
                wrapper.start();
                configuration.addAppender(wrapper);
            }
            wrapperNames.put(appenderName, wrapperName);
        }
        return wrapperNames;
    }

    private static void rebindLogger(
        LoggerConfig loggerConfig,
        Configuration configuration,
        Map<String, String> wrapperNames
    ) {
        Map<String, Appender> boundAppenders = new LinkedHashMap<>(loggerConfig.getAppenders());
        if (boundAppenders.isEmpty()) {
            return;
        }

        Map<String, AppenderRef> refsByName = new LinkedHashMap<>();
        for (AppenderRef ref : loggerConfig.getAppenderRefs()) {
            refsByName.put(ref.getRef(), ref);
        }

        for (Map.Entry<String, String> entry : wrapperNames.entrySet()) {
            String originalName = entry.getKey();
            if (!boundAppenders.containsKey(originalName)) {
                continue;
            }

            Appender wrapper = configuration.getAppender(entry.getValue());
            if (wrapper == null) {
                continue;
            }

            loggerConfig.removeAppender(originalName);
            AppenderRef ref = refsByName.get(originalName);
            loggerConfig.addAppender(wrapper, ref == null ? null : ref.getLevel(), ref == null ? null : ref.getFilter());
        }
    }
}
