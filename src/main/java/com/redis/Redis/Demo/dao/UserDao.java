package com.redis.Redis.Demo.dao;

import com.redis.Redis.Demo.models.User;
import com.redis.Redis.Demo.publisher.UserPublisher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Repository
public class UserDao {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    private static final String KEY = "USER";

    @Autowired
    private UserPublisher publisher;

    //save user

    public User save(User user) {

        redisTemplate.opsForHash().put(KEY, user.getUserId(), user);
        publisher.publish(user);  // <-- this line triggers the pub/sub
        return user;
    }

    public User gerUser(String userId) {
      return (User)  redisTemplate.opsForHash().get(KEY, userId);
    }

    //find all

    public Map<Object, Object> findAll() {
        return redisTemplate.opsForHash().entries(KEY);
    }

    public void delete(String userId) {
        redisTemplate.opsForHash().delete(KEY, userId);
    }

}
