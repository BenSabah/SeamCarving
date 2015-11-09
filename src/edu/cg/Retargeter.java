package edu.cg;

import java.awt.image.BufferedImage;

public class Retargeter {

    private static final int LARGE_NUMBER = Integer.MAX_VALUE / 4;
    private static final int RED_COLOR = ImageProc.calcRGB(255, 255, 0, 0);

    private final BufferedImage img;
    private final int width;
    private final int height;
    private final int k;
    private final boolean isVertical;
    private final int[] grayScaleMatrix;
    private final int[] costMatrix;
    private final int[] seamOrderMatrix;
    private final int[] helperMatrix;
    private final int[] seamCols;
    private int widthOfRelevance;

    // Does all necessary pre-processing, including the calculation of the seam
    // order matrix. k is the amount of seams to pre-process isVertical tells
    // whether the resizing is vertical or horizontal
    public Retargeter(BufferedImage img, int k, boolean isVertical) {
        this.isVertical = isVertical;
        this.img = (isVertical) ? ImageProc.rotatePictureCW(img) : img;
        this.width = this.img.getWidth();
        this.height = this.img.getHeight();
        this.k = Math.min(Math.max(0, k), Math.max(0, this.width - 2));
        this.widthOfRelevance = this.width;

        int size = this.width * this.height;
        this.helperMatrix = new int[size];
        this.costMatrix = new int[size];
        this.seamOrderMatrix = new int[size];
        this.seamCols = new int[this.height];

        if (this.k > 0) {
            startHelperMatrix();
            this.grayScaleMatrix = ImageProc.toGrayScaleFlat(this.img);
            computeCosts(false);
            calculateSeamsOrderMatrix();
        } else {
            this.grayScaleMatrix = new int[0];
        }
    }

    private void startHelperMatrix() {
        for (int y = 0; y < height; y++) {
            int row = y * width;
            for (int x = 0; x < width; x++) {
                helperMatrix[row + x] = x;
            }
        }
    }

    // Does the actual resizing of the image
    public BufferedImage retarget(int newSize) {
        if (newSize <= 0) {
            throw new IllegalArgumentException("Target size must be positive: " + newSize);
        }

        if (newSize == width) {
            return (isVertical) ? ImageProc.rotatePictureCCW(img) : ImageProc.copyImage(img);
        }

        // Handle multi-pass stretching when requested increase exceeds available seams.
        if (newSize > width && (newSize - width) > k && k > 0) {
            BufferedImage current = retarget(width + k);
            if (isVertical) {
                return ImageProc.retargetVertical(current, newSize);
            }
            return ImageProc.retargetHorizontal(current, newSize);
        }

        int[] srcPixels = img.getRGB(0, 0, width, height, null, 0, width);
        int[] dstPixels = new int[newSize * height];

        if (newSize < width) {
            int colsToCopy = Math.min(newSize, widthOfRelevance);
            for (int y = 0; y < height; y++) {
                int srcRow = y * width;
                int dstRow = y * newSize;
                for (int x = 0; x < colsToCopy; x++) {
                    int origX = (k > 0) ? helperMatrix[srcRow + x] : x;
                    dstPixels[dstRow + x] = srcPixels[srcRow + origX];
                }
                // Fallback if caller requested shrinking beyond available seams (width - 2).
                for (int x = colsToCopy; x < newSize; x++) {
                    dstPixels[dstRow + x] = srcPixels[srcRow + Math.min(x, width - 1)];
                }
            }
        } else {
            int seamsToInsert = newSize - width;
            for (int y = 0; y < height; y++) {
                int srcRow = y * width;
                int dstRow = y * newSize;
                int targetX = 0;
                for (int x = 0; x < width && targetX < newSize; x++) {
                    int pixel = srcPixels[srcRow + x];
                    int order = seamOrderMatrix[srcRow + x];
                    if (order > 0 && order <= seamsToInsert && targetX + 1 < newSize) {
                        dstPixels[dstRow + targetX++] = pixel;
                    }
                    dstPixels[dstRow + targetX++] = pixel;
                }
                while (targetX < newSize) {
                    dstPixels[dstRow + targetX++] = srcPixels[srcRow + width - 1];
                }
            }
        }

        BufferedImage res = ImageProc.createImage(newSize, height, ImageProc.safeImageType(img), dstPixels);

        // If vertical we need to rotate it back to the original orientation.
        return (isVertical) ? ImageProc.rotatePictureCCW(res) : res;
    }

    // Colors the seams pending for removal/duplication
    public BufferedImage showSeams(int newSize) {
        int gap = Math.abs(width - newSize);
        gap = Math.min(gap, k);

        int[] srcPixels = img.getRGB(0, 0, width, height, null, 0, width);
        int[] dstPixels = new int[srcPixels.length];

        for (int i = 0; i < srcPixels.length; i++) {
            int val = seamOrderMatrix[i];
            dstPixels[i] = (val != 0 && val <= gap) ? RED_COLOR : srcPixels[i];
        }

        BufferedImage res = ImageProc.createImage(width, height, ImageProc.safeImageType(img), dstPixels);
        return (isVertical) ? ImageProc.rotatePictureCCW(res) : res;
    }

    // Calculates the Forward Energy cumulative cost matrix for [0, widthOfRelevance).
    // When incremental is true, skips columns strictly left of the dirty region caused by the last removed seam.
    private void computeCosts(boolean incremental) {
        int w = widthOfRelevance;
        if (w <= 0) {
            return;
        }

        // Set left and right borders to LARGE_NUMBER sentinel.
        for (int y = 0; y < height; y++) {
            int row = y * width;
            costMatrix[row] = LARGE_NUMBER;
            costMatrix[row + w - 1] = LARGE_NUMBER;
        }

        int startCol = incremental ? Math.max(1, seamCols[0] - 1) : 1;
        // First row energies.
        for (int x = startCol; x < w - 1; x++) {
            costMatrix[x] = Math.abs(grayScaleMatrix[x - 1] - grayScaleMatrix[x + 1]);
        }

        // Remaining rows using Forward Energy DP.
        for (int y = 1; y < height; y++) {
            int row = y * width;
            int prevRow = row - width;
            if (incremental) {
                startCol = Math.max(1, Math.min(startCol - 1, seamCols[y] - 1));
            }
            for (int x = startCol; x < w - 1; x++) {
                int leftGray = grayScaleMatrix[row + x - 1];
                int rightGray = grayScaleMatrix[row + x + 1];
                int upGray = grayScaleMatrix[prevRow + x];

                int center = Math.abs(rightGray - leftGray);
                int left = center + Math.abs(upGray - leftGray);
                int right = center + Math.abs(upGray - rightGray);

                int cCost = costMatrix[prevRow + x] + center;
                int lCost = costMatrix[prevRow + x - 1] + left;
                int rCost = costMatrix[prevRow + x + 1] + right;

                costMatrix[row + x] = threeWayMin(cCost, lCost, rCost);
            }
        }
    }

    // Calculates the order in which seams are extracted
    private void calculateSeamsOrderMatrix() {
        for (int i = 1; i <= k; i++) {
            if (widthOfRelevance <= 2) {
                break;
            }

            int bottomRow = (height - 1) * width;
            int curIndex = indexOfMinInt(bottomRow);
            seamCols[height - 1] = curIndex;
            seamOrderMatrix[bottomRow + helperMatrix[bottomRow + curIndex]] = i;
            pullPixels(curIndex, bottomRow);

            for (int y = height - 2; y >= 0; y--) {
                int row = y * width;
                int leftVal = (curIndex > 1) ? costMatrix[row + curIndex - 1] : LARGE_NUMBER;
                int centerVal = costMatrix[row + curIndex];
                int rightVal = (curIndex < widthOfRelevance - 2) ? costMatrix[row + curIndex + 1] : LARGE_NUMBER;

                int min = threeWayMin(leftVal, centerVal, rightVal);
                if (min == leftVal && curIndex > 1) {
                    curIndex--;
                } else if (min == rightVal && min != centerVal && curIndex < widthOfRelevance - 2) {
                    curIndex++;
                }

                seamCols[y] = curIndex;
                seamOrderMatrix[row + helperMatrix[row + curIndex]] = i;
                pullPixels(curIndex, row);
            }

            widthOfRelevance--;
            computeCosts(true);
        }
    }

    // Removes pixel at xPoint from the row by shifting remaining elements left.
    private void pullPixels(int xPoint, int rowOffset) {
        int count = widthOfRelevance - xPoint - 1;
        if (count > 0) {
            System.arraycopy(grayScaleMatrix, rowOffset + xPoint + 1, grayScaleMatrix, rowOffset + xPoint, count);
            System.arraycopy(helperMatrix, rowOffset + xPoint + 1, helperMatrix, rowOffset + xPoint, count);
        }
    }

    // For debugging purposes.
    public int[][] getCostMatrix() {
        return to2D(costMatrix);
    }

    // For debugging purposes.
    public int[][] getSeamOrderMatrix() {
        return to2D(seamOrderMatrix);
    }

    private int[][] to2D(int[] flat) {
        int[][] out = new int[height][width];
        for (int y = 0; y < height; y++) {
            System.arraycopy(flat, y * width, out[y], 0, width);
        }
        return out;
    }

    private int threeWayMin(int a, int b, int c) {
        return Math.min(Math.min(a, b), c);
    }

    // Returns the index of the lowest cost within the active interior range [1, widthOfRelevance - 1).
    private int indexOfMinInt(int rowOffset) {
        int minIdx = 1;
        int minVal = costMatrix[rowOffset + 1];
        for (int x = 2; x < widthOfRelevance - 1; x++) {
            int val = costMatrix[rowOffset + x];
            if (val < minVal) {
                minVal = val;
                minIdx = x;
            }
        }
        return minIdx;
    }
}
