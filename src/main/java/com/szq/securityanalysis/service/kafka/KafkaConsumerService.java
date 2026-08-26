package com.szq.securityanalysis.service.kafka;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.concurrent.TimeoutException;

/**
 * @Author szq
 * @Description TODO
 * @Date 2026/3/23 23:42
 * @Version 1.0.0
 */
@Service
@Slf4j
public class KafkaConsumerService {
    @KafkaListener(topics = "cluster-test", groupId = "${spring.kafka.consumer.group-id}")
    @Retryable(value = {IOException.class, TimeoutException.class}, maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void listen(ConsumerRecord<String, String> record, Acknowledgment acknowledgment) {
        // 获取分区信息
        int partition = record.partition();
        // 获取偏移量
        long offset = record.offset();
        // 获取主题
        String topic = record.topic();
        // 获取消息内容
        String message = record.value();
            
        try {
            // if(message.contains("error")){
            //     throw new RuntimeException("处理失败、触发重试" + message);
            // }
                
            log.info("【接受到消息][线程:{} 主题:{} 分区:{} 偏移量:{} 消息内容：{}]", 
                    Thread.currentThread().getName(), topic, partition, offset, message);
            // System.out.println("Received Message in group my-group: " + message);
            
            // 手动提交偏移量 - 在业务逻辑成功执行后提交
            acknowledgment.acknowledge();
            log.info("✅ 消息已成功处理并提交偏移量，主题: {}, 分区: {}, 偏移量: {}", topic, partition, offset);
            
        } catch (Exception e) {
            log.error("❌ 处理消息时发生异常，主题: {}, 分区: {}, 偏移量: {}, 错误信息: {}", 
                    topic, partition, offset, e.getMessage(), e);
            // 如果处理失败，不提交偏移量，消息将会被重新消费
            throw e; // 抛出异常以触发重试机制
        }
        // 模拟抛出一次一行
        // throw new RuntimeException("MOCK Handle Exception Happened");
    }
}
