package com.redis.Redis.Demo.eventReceiver;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.redis.Redis.Demo.models.User;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;
import java.io.*;

@Component
public class UserSubscriber implements MessageListener {


    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void onMessage(Message message, byte[] pattern) {
        //    User user = objectMapper.readValue(message.getBody(), User.class);
        System.out.println("Received new user via Pub/Sub: " + message.toString());
    }
}
