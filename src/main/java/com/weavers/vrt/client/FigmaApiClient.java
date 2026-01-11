package com.weavers.vrt.client;

//package com.yourcompany.vrt.client;

import com.fasterxml.jackson.databind.ObjectMapper;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class FigmaApiClient {

    private final String token;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public FigmaApiClient(String token) {
        this.token = token;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.objectMapper = new ObjectMapper();
    }

    public BufferedImage downloadImage(String fileKey, String nodeId) {
        try {
            String url = String.format("https://api.figma.com/v1/images/%s?ids=%s&scale=2&format=png", fileKey, nodeId);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("X-Figma-Token", token)
                    .timeout(Duration.ofSeconds(30))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new RuntimeException("Figma API error: " + response.body());
            }

            FigmaResponse figmaResponse = objectMapper.readValue(response.body(), FigmaResponse.class);
            if (figmaResponse.err != null) {
                throw new RuntimeException("Figma error: " + figmaResponse.err);
            }

            String imageUrl = figmaResponse.images.get(nodeId);
            if (imageUrl == null) {
                throw new RuntimeException("No image URL for node: " + nodeId);
            }

            HttpRequest imageRequest = HttpRequest.newBuilder()
                    .uri(URI.create(imageUrl))
                    .timeout(Duration.ofSeconds(30))
                    .GET()
                    .build();

            HttpResponse<InputStream> imageResponse = httpClient.send(imageRequest, HttpResponse.BodyHandlers.ofInputStream());
            return ImageIO.read(imageResponse.body());

        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Failed to download Figma image", e);
        }
    }

}