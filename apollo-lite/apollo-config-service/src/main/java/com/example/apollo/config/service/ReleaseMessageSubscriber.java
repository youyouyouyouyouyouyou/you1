package com.example.apollo.config.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReleaseMessageSubscriber implements MessageListener {

    private final RedisMessageListenerContainer container;
    private final NotificationService notificationService;

    @PostConstruct
    public void init() {
        container.addMessageListener(this, new ChannelTopic("apollo-lite:release"));
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String namespaceKey = new String(message.getBody());
        notificationService.notifyLocal(namespaceKey);
    }
}
