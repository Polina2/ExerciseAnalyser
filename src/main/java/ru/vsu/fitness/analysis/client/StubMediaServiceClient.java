package ru.vsu.fitness.analysis.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

@Component
@Slf4j
public class StubMediaServiceClient implements MediaServiceClient{
    private final AtomicInteger frameCounter = new AtomicInteger(0);
    private static final int MAX_FRAMES = 100; // Имитация 100 кадров в потоке

    @Override
    public byte[] getNextFrame(String streamId) {
        int currentFrame = frameCounter.getAndIncrement();
        if (currentFrame >= MAX_FRAMES) {
            log.info("Stream {} finished ({} frames)", streamId, MAX_FRAMES);
            return null; // Сигнал окончания потока
        }

        // Имитация кадра — просто массив байтов с номером кадра
        log.debug("Getting frame {} from stream {}", currentFrame, streamId);
        return ("frame-" + currentFrame).getBytes();
    }

    public void reset() {
        frameCounter.set(0);
    }
}
