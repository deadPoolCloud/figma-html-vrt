package com.weavers.vrt.model;

import java.util.Map;

/**
 * Represents a Figma file response from the Figma API
 */
public class FigmaFile {
    public Document document;
    public Map<String, Component> components;
    public Map<String, Schema> schema;
    public String name;
    
    public static class Document {
        public String id;
        public String name;
        public String type;
        public float[] absoluteBoundingBox;
        public int width;
        public int height;
    }
    
    public static class Component {
        public String key;
        public String name;
        public String description;
        public String componentSetId;
        public String documentationLinks;
    }
    
    public static class Schema {
        public int version;
    }
}