package com.szq.securityanalysis.common.config.kafka;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.*;
import org.springframework.util.backoff.BackOff;
import org.springframework.util.backoff.FixedBackOff;

/**
 * @Author szq
 * @Description TODO
 * @Date 2026/3/25 23:49
 * @Version 1.0.0
 */
@Configuration
@Slf4j
public class KafkaConfiguration {

    @Bean
    @Primary
    public ErrorHandler kafkaErrorHandler(KafkaTemplate<?, ?> template) {

        log.warn("kafkaErrorHandler begin to Handle");

        // <1> 创建日志记录的恢复器（替代死信队列）
        ConsumerRecordRecoverer recoverer = (record, exception) -> {
            log.error("消息处理失败，已达到最大重试次数。主题: {}, 分区: {}, 偏移量: {}, 消息内容: {}",
                    record.topic(), record.partition(), record.offset(), record.value(), exception);
        };
        
        // <2> 创建 FixedBackOff 对象   设置重试间隔 10秒 次数为 3次
        BackOff backOff = new FixedBackOff(10 * 1000L, 3L);
        
        // <3> 创建 SeekToCurrentErrorHandler 对象
        return new SeekToCurrentErrorHandler(recoverer, backOff);
    }

    //SeekToCurrentBatchErrorHandler 暂时不支持死信队列的机制。

    @Bean
    @Primary
    public BatchErrorHandler kafkaBatchErrorHandler() {
        // 创建 SeekToCurrentBatchErrorHandler 对象
        SeekToCurrentBatchErrorHandler batchErrorHandler = new SeekToCurrentBatchErrorHandler();
        // 创建 FixedBackOff 对象
        BackOff backOff = new FixedBackOff(10 * 1000L, 3L);
        batchErrorHandler.setBackOff(backOff);
        // 返回
        return batchErrorHandler;
    }
}
