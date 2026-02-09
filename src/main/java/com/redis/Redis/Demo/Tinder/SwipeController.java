package com.redis.Redis.Demo.Tinder;

import com.google.common.hash.BloomFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SwipeController {

    @Autowired
    private ProfileService profileService;

    @Autowired
    private BloomFilterService bloomFilterService;

    @GetMapping("/nearby")
    public List<Profile> getNearbyProfiles(
            @RequestParam String userId,
            @RequestParam double lat,
            @RequestParam double lon) {

        BloomFilter<String> filter = bloomFilterService.loadOrCreate(userId);

        List<Profile> allNearby = profileService.getNearbyProfiles(lat, lon, 10.0);
        List<Profile> unseen = profileService.filterUnseenProfiles(allNearby, filter);

        bloomFilterService.save(userId, filter);
        return unseen;
    }
}

