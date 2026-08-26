package com.szq.securityanalysis.common.config.kafka;

import org.apache.kafka.clients.producer.Partitioner;
import org.apache.kafka.common.Cluster;

import java.util.Map;

/**
 * @Author szq
 * @Description TODO
 * @Date 2026/4/21 0:01
 * @Version 1.0.0
 */
public class EventPartition implements Partitioner {
    @Override
    public int partition(String topic, Object key, byte[] keyBytes, Object value, byte[] valueBytes, Cluster cluster) {
       //1.获取分区总数
        Integer numPartitions = cluster.partitionCountForTopic(topic);
        //2.从消息key中获取用户ID
        String userId = key.toString();
        // 3. 自定义分区逻辑：计算用户 ID 的哈希值，并对分区数取模
        // 注意：使用 Math.abs 确保分区索引为非负数
        int partition = Math.abs(userId.hashCode()) % numPartitions;

        return partition;
    }

    @Override
    public void close() {

    }

    @Override
    public void configure(Map<String, ?> configs) {

    }
}
