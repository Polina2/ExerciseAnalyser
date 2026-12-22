package ru.vsu.fitness.analysis.cache;

import org.springframework.stereotype.Component;
import ru.vsu.fitness.analysis.entity.PoseData;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PoseCache {
    private final Map<UUID, PoseData> cache = new ConcurrentHashMap<>();

    public void store(UUID poseId, PoseData pose) {
        cache.put(poseId, pose);
    }

    public PoseData get(UUID poseId) {
        return cache.get(poseId);
    }

    public void clear() {
        cache.clear();
    }
}
