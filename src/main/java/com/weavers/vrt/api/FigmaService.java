package com.weavers.vrt.api;

import com.weavers.vrt.model.FigmaFile;
import com.weavers.vrt.model.FigmaImageNode;
import feign.Feign;
import feign.jackson.JacksonDecoder;
import feign.jackson.JacksonEncoder;
import feign.okhttp.OkHttpClient;
import feign.slf4j.Slf4jLogger;

/**
 * Service class to handle interactions with the Figma API
 */
public class FigmaService {
    private final FigmaApi figmaApi;
    private final String personalAccessToken;

    public FigmaService(String personalAccessToken) {
        this.personalAccessToken = personalAccessToken;
        this.figmaApi = Feign.builder()
                .client(new OkHttpClient())
                .encoder(new JacksonEncoder())
                .decoder(new JacksonDecoder())
                .logger(new Slf4jLogger(FigmaApi.class))
                .target(FigmaApi.class, "https://api.figma.com");
    }

    /**
     * Fetch a Figma file by its ID
     *
     * @param fileId The ID of the Figma file
     * @return FigmaFile object representing the file structure
     */
    public FigmaFile getFile(String fileId) {
        return figmaApi.getFile(fileId, personalAccessToken);
    }

    /**
     * Get image URLs for specific nodes in a Figma file
     *
     * @param fileId The ID of the Figma file
     * @param nodeIds Comma-separated list of node IDs to export
     * @param scale Scale factor for the exported images (default 1.0)
     * @param format Format of the exported images (png, jpg, svg, pdf)
     * @return FigmaImageNode object containing the image URLs
     */
    public FigmaImageNode getImageNodes(String fileId, String nodeIds, Double scale, String format) {
        if (scale == null) scale = 1.0;
        if (format == null || format.isEmpty()) format = "png";
        return figmaApi.getImageNodes(fileId, personalAccessToken, nodeIds, scale, format);
    }
    
    /**
     * Get image URL for a single node
     *
     * @param fileId The ID of the Figma file
     * @param nodeId The ID of the node to export
     * @param scale Scale factor for the exported image (default 1.0)
     * @param format Format of the exported image (png, jpg, svg, pdf)
     * @return URL of the exported image
     */
    public String getImageUrlForNode(String fileId, String nodeId, Double scale, String format) {
        FigmaImageNode imageNode = getImageNodes(fileId, nodeId, scale, format);
        if (imageNode != null && imageNode.images != null) {
            return imageNode.images.get(nodeId);
        }
        return null;
    }
}