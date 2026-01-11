package com.weavers.vrt.comparator;
//package com.yourcompany.vrt.comparator;

import java.awt.image.BufferedImage;

public class ImageComparator {

    public static class ComparisonResult {
        public final int mismatchedPixels;
        public final BufferedImage diffImage;

        public ComparisonResult(int mismatchedPixels, BufferedImage diffImage) {
            this.mismatchedPixels = mismatchedPixels;
            this.diffImage = diffImage;
        }
    }

    public ComparisonResult compare(BufferedImage baseline, BufferedImage current) {
        int width = baseline.getWidth();
        int height = baseline.getHeight();

        if (current.getWidth() != width || current.getHeight() != height) {
            throw new IllegalArgumentException(
                    String.format("Size mismatch: baseline (%dx%d) vs current (%dx%d)",
                            width, height, current.getWidth(), current.getHeight())
            );
        }

        BufferedImage diff = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        int mismatches = 0;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb1 = baseline.getRGB(x, y);
                int rgb2 = current.getRGB(x, y);

                if (rgb1 != rgb2) {
                    mismatches++;
                    diff.setRGB(x, y, 0xFF0000); // Red
                } else {
                    diff.setRGB(x, y, 0xFFFFFF); // White background
                }
            }
        }

        return new ComparisonResult(mismatches, diff);
    }
}