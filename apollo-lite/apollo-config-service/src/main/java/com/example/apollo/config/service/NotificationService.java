package com.example.apollo.config.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final StringRedisTemplate redisTemplate;

    private final Map<String, Set<Runnable>> listeners = new ConcurrentHashMap<>();

    public void subscribe(String namespaceKey, Runnable callback) {
        listeners.computeIfAbsent(namespaceKey, k -> new CopyOnWriteArraySet<>()).add(callback);
    }

    public void unsubscribe(String namespaceKey, Runnable callback) {
        Set<Runnable> set = listeners.get(namespaceKey);
        if (set != null) {
            set.remove(callback);
        }
    }

    /**
     * Notify only local listeners (used by Redis subscriber to avoid re-broadcast loop).
     */
    public void notifyLocal(String namespaceKey) {
        Set<Runnable> set = listeners.get(namespaceKey);
        if (set != null) {
            for (Runnable r : set) {
                try { r.run(); } catch (Exception ignored) {}
            }
        }
    }

    /**
     * Notify local listeners and broadcast to other instances via Redis.
     */
    public void notifyAndBroadcast(String namespaceKey) {
        notifyLocal(namespaceKey);
        redisTemplate.convertAndSend("apollo-lite:release", namespaceKey);
    }
}
