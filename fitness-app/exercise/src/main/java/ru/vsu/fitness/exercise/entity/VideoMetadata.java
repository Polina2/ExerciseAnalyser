package ru.vsu.fitness.exercise.entity;

import lombok.*;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class VideoMetadata {
    private UUID videoId;
    private String url;
    private Integer durationSeconds;
    private String format;
    private Long sizeBytes;
}