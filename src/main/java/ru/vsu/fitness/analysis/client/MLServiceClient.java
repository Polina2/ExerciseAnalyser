package ru.vsu.fitness.analysis.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import ru.vsu.fitness.analysis.dto.PoseDetectionRequest;
import ru.vsu.fitness.analysis.dto.PoseDetectionResponse;

@FeignClient(name = "ml-service", url = "${ml-service.url}")
public interface MLServiceClient {
    @PostMapping("/api/v1/pose/detect")
    PoseDetectionResponse detectPose(@RequestBody PoseDetectionRequest request);
}
