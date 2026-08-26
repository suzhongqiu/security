package com.szq.securityanalysis.controller;

import com.szq.securityanalysis.common.utils.DistributedLockUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * @Author szq
 * @Description 分布式锁测试Controller
 * @Date 2026/4/14
 * @Version 1.0.0
 */
@RestController
@RequestMapping("/lock")
@Tag(name = "分布式锁测试接口")
@Slf4j
public class DistributedLockController {

    @Autowired
    private DistributedLockUtil distributedLockUtil;

    // 模拟共享资源
    private static final ConcurrentHashMap<String, Integer> inventory = new ConcurrentHashMap<>();

    static {
        inventory.put("product_001", 100);
        inventory.put("product_002", 50);
    }

    /**
     * 示例1：基本分布式锁使用
     * 模拟库存扣减操作
     */
    @PostMapping("/reduceInventory")
    @Operation(summary = "扣减库存（使用分布式锁）")
    public String reduceInventory(@RequestParam String productId, @RequestParam int quantity) {
        String lockKey = "lock:inventory:" + productId;
        RLock lock = null;
        
        try {
            // 尝试获取锁，最多等待3秒，锁持有时间10秒后自动释放
            lock = distributedLockUtil.getLock(lockKey);
            boolean isLocked = lock.tryLock(3, 10, TimeUnit.SECONDS);
            
            if (isLocked) {
                log.info("成功获取分布式锁, productId: {}", productId);
                
                // 执行业务逻辑
                Integer currentStock = inventory.get(productId);
                if (currentStock == null) {
                    return "商品不存在";
                }
                
                if (currentStock < quantity) {
                    return "库存不足，当前库存: " + currentStock;
                }
                
                // 模拟业务处理时间
                Thread.sleep(100);
                
                int newStock = currentStock - quantity;
                inventory.put(productId, newStock);
                
                log.info("库存扣减成功, productId: {}, 原库存: {}, 扣减数量: {}, 剩余库存: {}", 
                        productId, currentStock, quantity, newStock);
                
                return "库存扣减成功，剩余库存: " + newStock;
            } else {
                log.warn("获取分布式锁失败, productId: {}", productId);
                return "系统繁忙，请稍后重试";
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取锁被中断, productId: {}", productId, e);
            return "操作被中断";
        } finally {
            // 确保锁被释放
            if (lock != null && lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.info("释放分布式锁, productId: {}", productId);
            }
        }
    }

    /**
     * 示例2：使用工具类的简化方式
     */
    @PostMapping("/simpleLock")
    @Operation(summary = "简单分布式锁示例")
    public String simpleLockExample(@RequestParam String businessId) {
        String lockKey = "lock:business:" + businessId;
        
        // 使用工具类尝试获取锁
        boolean locked = distributedLockUtil.tryLock(lockKey, 2, 5, TimeUnit.SECONDS);
        
        if (!locked) {
            return "获取锁失败，业务正在处理中";
        }
        
        try {
            log.info("开始处理业务, businessId: {}", businessId);
            
            // 模拟业务处理
            Thread.sleep(200);
            
            log.info("业务处理完成, businessId: {}", businessId);
            return "业务处理成功";
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("业务处理被中断, businessId: {}", businessId, e);
            return "业务处理被中断";
        } finally {
            // 使用工具类释放锁
            distributedLockUtil.unlock(lockKey);
        }
    }

    /**
     * 示例3：公平锁示例
     * 按照请求顺序获取锁
     */
    @PostMapping("/fairLock")
    @Operation(summary = "公平锁示例")
    public String fairLockExample(@RequestParam String taskId) {
        String lockKey = "lock:fair:task";
        RLock fairLock = distributedLockUtil.getFairLock(lockKey);
        
        try {
            // 尝试获取公平锁
            boolean isLocked = fairLock.tryLock(5, 10, TimeUnit.SECONDS);
            
            if (isLocked) {
                log.info("获取公平锁成功, taskId: {}", taskId);
                
                // 模拟业务处理
                Thread.sleep(300);
                
                return "任务处理完成, taskId: " + taskId;
            } else {
                return "获取公平锁超时";
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("公平锁获取被中断, taskId: {}", taskId, e);
            return "任务处理被中断";
        } finally {
            if (fairLock.isHeldByCurrentThread()) {
                fairLock.unlock();
            }
        }
    }

    /**
     * 示例4：读写锁示例
     * 适合读多写少的场景
     */
    @GetMapping("/readData")
    @Operation(summary = "读锁示例")
    public String readData(@RequestParam String key) {
        String lockKey = "lock:readwrite:" + key;
        RLock readLock = distributedLockUtil.getReadLock(lockKey);
        
        readLock.lock();
        try {
            log.info("获取读锁成功, key: {}", key);
            // 模拟读取数据
            Thread.sleep(50);
            return "读取数据: " + key + " = value";
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("读锁操作被中断, key: {}", key, e);
            return "读取失败";
        } finally {
            readLock.unlock();
        }
    }

    @PostMapping("/writeData")
    @Operation(summary = "写锁示例")
    public String writeData(@RequestParam String key, @RequestParam String value) {
        String lockKey = "lock:readwrite:" + key;
        RLock writeLock = distributedLockUtil.getWriteLock(lockKey);
        
        writeLock.lock();
        try {
            log.info("获取写锁成功, key: {}, value: {}", key, value);
            // 模拟写入数据
            Thread.sleep(100);
            return "写入数据成功: " + key + " = " + value;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("写锁操作被中断, key: {}", key, e);
            return "写入失败";
        } finally {
            writeLock.unlock();
        }
    }

    /**
     * 查询库存
     */
    @GetMapping("/inventory")
    @Operation(summary = "查询库存")
    public Object getInventory() {
        return inventory;
    }

    /**
     * 检查锁状态
     */
    @GetMapping("/lockStatus")
    @Operation(summary = "检查锁状态")
    public boolean checkLockStatus(@RequestParam String lockKey) {
        return distributedLockUtil.isLocked(lockKey);
    }
}
