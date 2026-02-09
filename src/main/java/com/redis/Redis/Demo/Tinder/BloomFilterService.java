package com.redis.Redis.Demo.Tinder;

import com.google.common.hash.BloomFilter;
import com.google.common.hash.Funnels;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service
public class BloomFilterService {

    // The use of expected and FPP is that expected sets the size of the bloom filter, and it depends on number of objects we are allowing the user to check with. For example if we are allowing a user to swipe 1000 profiles a day then we can set expected to 1000. Then false positive probability (FPP) will help to calculate the number of hash functions will be applied on each key i.e. one hash function is equal to one bit flipped. So it will always be more than 1 to avoid the collision. Refer this for more - https://chatgpt.com/c/6842db75-67bc-8002-8fac-a5d20b18b474

    // 1. Load Existing bloom filter. 2. Acc to the (lng, ltd) and the current pagination offset if using load the profiles. 3. Now filter out those profiles that are seen using the bloom filter. 4. Save the bloom filter 5. Return the profiles.


    private static final int EXPECTED = 1000;
    private static final double FPP = 0.01;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    public BloomFilter<String> loadOrCreate(String userId) {
        String key = "bloom:" + userId;
        String encoded = redisTemplate.opsForValue().get(key);

        if (encoded != null) {
            try {
                byte[] data = Base64.getDecoder().decode(encoded);
                try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(data))) {
                    return (BloomFilter<String>) ois.readObject();
                }
            } catch (Exception e) {
                throw new RuntimeException("Failed to load bloom filter", e);
            }
        }

        return BloomFilter.create(Funnels.stringFunnel(StandardCharsets.UTF_8), EXPECTED, FPP);
    }

    public void save(String userId, BloomFilter<String> filter) {
        String key = "bloom:" + userId;
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(filter);
            String encoded = Base64.getEncoder().encodeToString(baos.toByteArray());
            redisTemplate.opsForValue().set(key, encoded);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save bloom filter", e);
        }
    }
}

