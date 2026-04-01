package com.szq.securityanalysis.common.handler;

import org.apache.commons.logging.LogFactory;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.core.log.LogAccessor;
import org.springframework.kafka.listener.ErrorHandler;
import org.springframework.util.ObjectUtils;

/**
 * @Author szq
 * @Description TODO
 * @Date 2026/3/25 23:56
 * @Version 1.0.0
 */
public class LoggingErrorHandler implements ErrorHandler {

    private static final LogAccessor LOGGER = new LogAccessor(LogFactory.getLog(LoggingErrorHandler.class));

    @Override
    public void handle(Exception thrownException, ConsumerRecord<?, ?> record) {
        LOGGER.error(thrownException, () -> "Error while processing: " + ObjectUtils.nullSafeToString(record));
    }

}
