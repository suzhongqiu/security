package com.szq.securityanalysis.common.config.kafka;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author szq
 * @Description TODO
 * @Date 2026/4/20 23:57
 * @Version 1.0.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class KafkaMessage {
    private String id;

    private String type;

    private String message;
}
