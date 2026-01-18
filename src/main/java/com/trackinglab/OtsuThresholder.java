package com.trackinglab;

public class OtsuThresholder {
    
    public static int calculateThreshold(int[][] frame) {
        int[] histogram = new int[256];
        int totalPixels = 0;
        
        for (int[] row : frame) {
            for (int pixel : row) {
                histogram[pixel]++;
                totalPixels++;
            }
        }

        double sum = 0;
        for (int i = 0; i < 256; i++) {
            sum += i * histogram[i];
        }

        double sumB = 0;
        int wB = 0;
        int wF = 0;
        double varMax = 0;
        int threshold = 0;

        for (int i = 0; i < 256; i++) {
            wB += histogram[i];
            if (wB == 0) continue;
            wF = totalPixels - wB;
            if (wF == 0) break;

            sumB += (double) (i * histogram[i]);
            double mB = sumB / wB;
            double mF = (sum - sumB) / wF;

            double varBetween = (double) wB * (double) wF * (mB - mF) * (mB - mF);

            if (varBetween > varMax) {
                varMax = varBetween;
                threshold = i;
            }
        }
        
        // ZADANIE: Zmodyfikować uzyskiwany próg.
        // Dodajemy offset, aby wyeliminować szum, który "przecieka" przez standardowe Otsu
        return threshold + 30; 
    }

    public static boolean[][] applyThreshold(int[][] frame, int threshold) {
        int height = frame.length;
        int width = frame[0].length;
        boolean[][] binary = new boolean[height][width];
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                binary[y][x] = frame[y][x] >= threshold;
            }
        }
        return binary;
    }
}
