package com.weavers.vrt.model;

import java.util.Map;

/**
 * Represents a response from the Figma Images API
 */
public class FigmaImageNode {
    public Map<String, String> images;
    public String err;
}