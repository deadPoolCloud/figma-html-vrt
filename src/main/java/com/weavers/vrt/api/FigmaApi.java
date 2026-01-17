package com.weavers.vrt.api;

import com.weavers.vrt.model.FigmaFile;
import com.weavers.vrt.model.FigmaImageNode;
import feign.Headers;
import feign.Param;
import feign.RequestLine;

/**
 * Figma API client interface using Feign
 */
public interface FigmaApi {
    
    /**
     * Get a Figma file by its ID
     * @param fileId The Figma file ID
     * @param personalAccessToken Personal Access Token for authentication
     * @return FigmaFile object
     */
    @RequestLine("GET /v1/files/{fileId}")
    @Headers({
        "X-Figma-Token: {personalAccessToken}",
        "Content-Type: application/json"
    })
    FigmaFile getFile(@Param("fileId") String fileId, @Param("personalAccessToken") String personalAccessToken);
    
    /**
     * Get images for specific nodes in a Figma file
     * @param fileId The Figma file ID
     * @param personalAccessToken Personal Access Token for authentication
     * @param ids Comma-separated list of node IDs
     * @param scale Scale factor for exported images (default 1)
     * @param format Image format (png, jpg, svg, pdf)
     * @return FigmaImageNode object containing image URLs
     */
    @RequestLine("GET /v1/images/{fileId}?ids={ids}&scale={scale}&format={format}")
    @Headers({
        "X-Figma-Token: {personalAccessToken}",
        "Content-Type: application/json"
    })
    FigmaImageNode getImageNodes(
        @Param("fileId") String fileId, 
        @Param("personalAccessToken") String personalAccessToken,
        @Param("ids") String ids,
        @Param("scale") Double scale,
        @Param("format") String format
    );
}