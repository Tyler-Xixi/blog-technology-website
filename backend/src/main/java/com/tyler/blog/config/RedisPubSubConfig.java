package com.tyler.blog.config;

import com.tyler.blog.service.impl.ArticleLogServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.PatternTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

@Configuration
public class RedisPubSubConfig {

    public static final String ARTICLE_LOG_CHANNEL = "article:log:channel";

    @Bean
    public RedisMessageListenerContainer redisMessageListenerContainer(
            RedisConnectionFactory connectionFactory,
            ArticleLogServiceImpl articleLogService) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener((message, pattern) -> {
            articleLogService.handleMessage(message.getBody());
        }, new PatternTopic(ARTICLE_LOG_CHANNEL));
        return container;
    }
}
