package com.szq.securityanalysis.common.utils;

import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * @Author szq
 * @Description Redisson分布式锁工具类
 * @Date 2026/4/14
 * @Version 1.0.0
 */
@Component
@Slf4j
public class DistributedLockUtil {

    @Autowired
    private RedissonClient redissonClient;

    /**
     * 获取锁
     * @param lockKey 锁的key
     * @return RLock
     */
    public RLock getLock(String lockKey) {
        return redissonClient.getLock(lockKey);
    }

    /**
     * 获取公平锁
     * @param lockKey 锁的key
     * @return RLock
     */
    public RLock getFairLock(String lockKey) {
        return redissonClient.getFairLock(lockKey);
    }

    /**
     * 获取读写锁（读锁）
     * @param lockKey 锁的key
     * @return RLock
     */
    public RLock getReadLock(String lockKey) {
        return redissonClient.getReadWriteLock(lockKey).readLock();
    }

    /**
     * 获取读写锁（写锁）
     * @param lockKey 锁的key
     * @return RLock
     */
    public RLock getWriteLock(String lockKey) {
        return redissonClient.getReadWriteLock(lockKey).writeLock();
    }

    /**
     * 尝试获取锁（非阻塞）
     * @param lockKey 锁的key
     * @return 是否获取成功
     */
    public boolean tryLock(String lockKey) {
        RLock lock = getLock(lockKey);
        return lock.tryLock();
    }

    /**
     * 尝试获取锁（带超时时间）
     * @param lockKey 锁的key
     * @param waitTime 等待时间
     * @param leaseTime 锁持有时间
     * @param unit 时间单位
     * @return 是否获取成功
     */
    public boolean tryLock(String lockKey, long waitTime, long leaseTime, TimeUnit unit) {
        RLock lock = getLock(lockKey);
        try {
            return lock.tryLock(waitTime, leaseTime, unit);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取分布式锁被中断, lockKey: {}", lockKey, e);
            return false;
        }
    }

    /**
     * 锁定（阻塞直到获取锁）
     * @param lockKey 锁的key
     */
    public void lock(String lockKey) {
        RLock lock = getLock(lockKey);
        lock.lock();
    }

    /**
     * 锁定（带超时时间）
     * @param lockKey 锁的key
     * @param leaseTime 锁持有时间
     * @param unit 时间单位
     */
    public void lock(String lockKey, long leaseTime, TimeUnit unit) {
        RLock lock = getLock(lockKey);
        lock.lock(leaseTime, unit);
    }

    /**
     * 释放锁
     * @param lockKey 锁的key
     */
    public void unlock(String lockKey) {
        RLock lock = getLock(lockKey);
        if (lock.isHeldByCurrentThread()) {
            lock.unlock();
            log.debug("释放分布式锁成功, lockKey: {}", lockKey);
        } else {
            log.warn("当前线程不持有该锁, lockKey: {}", lockKey);
        }
    }

    /**
     * 释放锁
     * @param lock 锁对象
     */
    public void unlock(RLock lock) {
        if (lock != null && lock.isHeldByCurrentThread()) {
            lock.unlock();
            log.debug("释放分布式锁成功");
        }
    }

    /**
     * 检查锁是否被持有
     * @param lockKey 锁的key
     * @return 是否被持有
     */
    public boolean isLocked(String lockKey) {
        RLock lock = getLock(lockKey);
        return lock.isLocked();
    }

    /**
     * 检查锁是否由当前线程持有
     * @param lockKey 锁的key
     * @return 是否由当前线程持有
     */
    public boolean isHeldByCurrentThread(String lockKey) {
        RLock lock = getLock(lockKey);
        return lock.isHeldByCurrentThread();
    }
}
