package com.redis.Redis.Demo.Tinder;



import com.google.common.hash.BloomFilter;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProfileService {

    // Simulated data store
    private static final List<Profile> MOCK_PROFILES = List.of(
            new Profile("P1", 28.6139, 77.2090),  // Delhi
            new Profile("P2", 28.6135, 77.2085),
            new Profile("P3", 28.7041, 77.1025),  // Nearby
            new Profile("P4", 19.0760, 72.8777)   // Mumbai
    );

    public List<Profile> getNearbyProfiles(double lat, double lon, double radiusKm) {
        List<Profile> nearby = new ArrayList<>();
        for (Profile p : MOCK_PROFILES) {
            if (distance(lat, lon, p.getLatitude(), p.getLongitude()) <= radiusKm) {
                nearby.add(p);
            }
        }
        return nearby;
    }

    private double distance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Radius of Earth in km
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat/2) * Math.sin(dLat/2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon/2) * Math.sin(dLon/2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
        return R * c;
    }

    public List<Profile> filterUnseenProfiles(List<Profile> all, BloomFilter<String> bloom) {
        List<Profile> unseen = new ArrayList<>();
        for (Profile p : all) {
            if (!bloom.mightContain(p.getId())) {
                unseen.add(p);
                bloom.put(p.getId());
            }
        }
        return unseen;
    }
}

