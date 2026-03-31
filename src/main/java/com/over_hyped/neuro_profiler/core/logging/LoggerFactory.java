package com.over_hyped.neuro_profiler.core.logging;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class LoggerFactory {

    public static Logger getLogger(Class<?> clazz) {
        return new Slf4jLogger(clazz);
    }
}