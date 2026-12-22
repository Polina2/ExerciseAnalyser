package ru.vsu.fitness.analysis.client;

public interface MediaServiceClient {
    byte[] getNextFrame(String streamId);
}
