package com.redis.Redis.Demo.publisher;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.redis.Redis.Demo.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.stereotype.Component;

@Component
public class UserPublisher {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    @Qualifier("userTopic")
    private ChannelTopic userTopic;

    @Autowired
    private ObjectMapper objectMapper;
    public void publish(User user) {
        try {
            String json = objectMapper.writeValueAsString(user);
            redisTemplate.convertAndSend(userTopic.getTopic(), json);
        } catch ( JsonProcessingException e) {
            e.printStackTrace();
        }
    }
}
