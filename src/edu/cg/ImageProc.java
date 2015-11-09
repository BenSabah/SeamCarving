/*
 * This class defines some static methods of image processing.
 */

package edu.cg;

import java.awt.image.BufferedImage;

public class ImageProc {

    static int safeImageType(BufferedImage img) {
        int type = img.getType();
        return (type == BufferedImage.TYPE_CUSTOM) ? BufferedImage.TYPE_INT_ARGB : type;
    }

    static BufferedImage createImage(int width, int height, int type, int[] pixels) {
        BufferedImage res = new BufferedImage(width, height, type);
        res.setRGB(0, 0, width, height, pixels, 0, width);
        return res;
    }

    static BufferedImage copyImage(BufferedImage src) {
        int w = src.getWidth();
        int h = src.getHeight();
        int[] pixels = src.getRGB(0, 0, w, h, null, 0, w);
        return createImage(w, h, safeImageType(src), pixels);
    }

    // Creates a reduced size image from the original image by taking every
    // <factor>-th pixel in x and y direction
    public static BufferedImage scaleDown(BufferedImage img, int factor) {
        if (factor <= 0)
            throw new IllegalArgumentException("Factor must be positive: " + factor);
        int width = img.getWidth();
        int height = img.getHeight();
        int newWidth = Math.max(1, width / factor);
        int newHeight = Math.max(1, height / factor);
        int[] src = img.getRGB(0, 0, width, height, null, 0, width);
        int[] dst = new int[newWidth * newHeight];
        for (int y = 0; y < newHeight; y++) {
            int srcRow = y * factor * width;
            int dstRow = y * newWidth;
            for (int x = 0; x < newWidth; x++) {
                dst[dstRow + x] = src[srcRow + x * factor];
            }
        }
        return createImage(newWidth, newHeight, safeImageType(img), dst);
    }

    // Runs the seam carving algorithm to resize an image horizontally (change
    // width)
    public static BufferedImage retargetHorizontal(BufferedImage img, int width) {
        return new Retargeter(img, Math.abs(img.getWidth() - width), false).retarget(width);
    }

    // Runs the seam carving algorithm to resize an image vertically (change
    // height)
    public static BufferedImage retargetVertical(BufferedImage img, int height) {
        return new Retargeter(img, Math.abs(img.getHeight() - height), true).retarget(height);
    }

    // Runs the horizontal seam carving algorithm to present the seams for
    // removal/duplication
    public static BufferedImage showSeamsHorizontal(BufferedImage img, int width) {
        return new Retargeter(img, Math.abs(img.getWidth() - width), false).showSeams(width);
    }

    // Runs the vertical seam carving algorithm to present the seams for
    // removal/duplication
    public static BufferedImage showSeamsVertical(BufferedImage img, int height) {
        return new Retargeter(img, Math.abs(img.getHeight() - height), true).showSeams(height);
    }

    // Converts an image to gray scale
    public static BufferedImage grayScale(BufferedImage img) {
        int width = img.getWidth();
        int height = img.getHeight();
        int[] src = img.getRGB(0, 0, width, height, null, 0, width);
        int[] dst = new int[src.length];

        for (int i = 0; i < src.length; i++) {
            int rgb = src[i];
            int val = luminance(rgb);
            dst[i] = calcRGB(getA(rgb), val, val, val);
        }
        return createImage(width, height, safeImageType(img), dst);
    }

    // Calculates the magnitude of gradient at each pixel
    public static BufferedImage gradientMagnitude(BufferedImage img) {
        int width = img.getWidth();
        int height = img.getHeight();
        int[] src = img.getRGB(0, 0, width, height, null, 0, width);
        int[] dst = new int[src.length];

        for (int y = 0; y < height; y++) {
            int row = y * width;
            for (int x = 0; x < width; x++) {
                int idx = row + x;
                int rgb = src[idx];
                if (x == 0 || y == 0) {
                    dst[idx] = calcRGB(getA(rgb), 0, 0, 0);
                    continue;
                }
                int current = luminance(rgb);
                int above = luminance(src[idx - width]);
                int left = luminance(src[idx - 1]);
                int dx = left - current;
                int dy = above - current;
                int val = (int) Math.sqrt(dx * dx + dy * dy);
                if (val > 255) {
                    val = 255;
                }
                dst[idx] = calcRGB(getA(rgb), val, val, val);
            }
        }

        return createImage(width, height, safeImageType(img), dst);
    }

    static int luminance(int rgb) {
        return (int) (getR(rgb) * 0.2989 + getG(rgb) * 0.587 + getB(rgb) * 0.114);
    }

    static int getA(int rgb) {
        return (rgb >> 24) & 0xff;
    }

    static int getR(int rgb) {
        return (rgb >> 16) & 0xff;
    }

    static int getG(int rgb) {
        return (rgb >> 8) & 0xff;
    }

    static int getB(int rgb) {
        return rgb & 0xff;
    }

    static int calcRGB(int a, int r, int g, int b) {
        return ((a & 0xff) << 24) | ((r & 0xff) << 16) | ((g & 0xff) << 8) | (b & 0xff);
    }

    static int[] toGrayScaleFlat(BufferedImage img) {
        int width = img.getWidth();
        int height = img.getHeight();
        int[] src = img.getRGB(0, 0, width, height, null, 0, width);
        int[] res = new int[src.length];
        for (int i = 0; i < src.length; i++) {
            res[i] = luminance(src[i]);
        }
        return res;
    }

    static BufferedImage rotatePictureCCW(BufferedImage img) {
        int width = img.getWidth();
        int height = img.getHeight();
        int[] src = img.getRGB(0, 0, width, height, null, 0, width);
        int[] dst = new int[src.length];

        for (int y = 0; y < height; y++) {
            int srcRow = y * width;
            for (int x = 0; x < width; x++) {
                int dstX = y;
                int dstY = width - x - 1;
                dst[dstY * height + dstX] = src[srcRow + x];
            }
        }
        return createImage(height, width, safeImageType(img), dst);
    }

    static BufferedImage rotatePictureCW(BufferedImage img) {
        int width = img.getWidth();
        int height = img.getHeight();
        int[] src = img.getRGB(0, 0, width, height, null, 0, width);
        int[] dst = new int[src.length];

        for (int y = 0; y < height; y++) {
            int srcRow = y * width;
            int dstX = height - y - 1;
            for (int x = 0; x < width; x++) {
                int dstY = x;
                dst[dstY * height + dstX] = src[srcRow + x];
            }
        }
        return createImage(height, width, safeImageType(img), dst);
    }

}
