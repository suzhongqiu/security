package com.szq.securityanalysis.common.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @Author szq
 * @Description Redisson配置类
 * @Date 2026/4/18
 * @Version 1.0.0
 */
@Configuration
public class RedissonConfig {

    @Value("${spring.redis.cluster.nodes:}")
    private String clusterNodes;

    @Value("${spring.redis.password:}")
    private String password;

    @Value("${spring.redis.timeout:3000}")
    private int timeout;

    @Value("${spring.redis.cluster.max-redirects:3}")
    private int maxRedirects;

    /**
     * 创建Redisson客户端
     * @return RedissonClient
     */
    @Bean(destroyMethod = "shutdown")
    public RedissonClient redissonClient() {
        Config config = new Config();
        
        // 集群模式配置
        if (clusterNodes != null && !clusterNodes.isEmpty()) {
            String[] nodes = clusterNodes.split(",");
            for (int i = 0; i < nodes.length; i++) {
                // 确保地址格式正确
                if (!nodes[i].startsWith("redis://")) {
                    nodes[i] = "redis://" + nodes[i];
                }
            }
            
            config.useClusterServers()
                    .addNodeAddress(nodes)
                    .setPassword(password.isEmpty() ? null : password)
                    .setTimeout(timeout)
                    .setRetryAttempts(maxRedirects);
        } else {
            // 单机模式配置（默认）
            config.useSingleServer()
                    .setAddress("redis://127.0.0.1:6379")
                    .setPassword(password.isEmpty() ? null : password)
                    .setTimeout(timeout);
        }
        
        return Redisson.create(config);
    }
}
