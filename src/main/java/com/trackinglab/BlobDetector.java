package com.trackinglab;

import java.util.*;

public class BlobDetector {
    
    public static class Blob {
        public List<int[]> pixels = new ArrayList<>();
        public double centerX, centerY;
        public double stdX, stdY;

        public void calculateStats() {
            if (pixels.isEmpty()) return;
            double sumX = 0, sumY = 0;
            for (int[] p : pixels) {
                sumX += p[0];
                sumY += p[1];
            }
            centerX = sumX / pixels.size();
            centerY = sumY / pixels.size();

            double varX = 0, varY = 0;
            for (int[] p : pixels) {
                varX += Math.pow(p[0] - centerX, 2);
                varY += Math.pow(p[1] - centerY, 2);
            }
            stdX = Math.sqrt(varX / pixels.size());
            stdY = Math.sqrt(varY / pixels.size());
        }
    }

    public static List<Blob> detectBlobs(boolean[][] binary) {
        int height = binary.length;
        int width = binary[0].length;
        int[][] labels = new int[height][width];
        int nextLabel = 1;
        Map<Integer, Integer> parent = new HashMap<>();

        // First pass (8-sąsiedztwo dla lepszej spójności)
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (binary[y][x]) {
                    List<Integer> neighborLabels = new ArrayList<>();
                    if (x > 0 && labels[y][x-1] > 0) neighborLabels.add(labels[y][x-1]);
                    if (y > 0 && labels[y-1][x] > 0) neighborLabels.add(labels[y-1][x]);
                    if (y > 0 && x > 0 && labels[y-1][x-1] > 0) neighborLabels.add(labels[y-1][x-1]);
                    if (y > 0 && x < width - 1 && labels[y-1][x+1] > 0) neighborLabels.add(labels[y-1][x+1]);

                    if (neighborLabels.isEmpty()) {
                        labels[y][x] = nextLabel;
                        parent.put(nextLabel, nextLabel);
                        nextLabel++;
                    } else {
                        int minLabel = Collections.min(neighborLabels);
                        labels[y][x] = minLabel;
                        for (int label : neighborLabels) {
                            union(label, minLabel, parent);
                        }
                    }
                }
            }
        }

        // Second pass & grouping
        Map<Integer, Blob> blobsMap = new HashMap<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (labels[y][x] > 0) {
                    int root = find(labels[y][x], parent);
                    blobsMap.computeIfAbsent(root, k -> new Blob()).pixels.add(new int[]{x, y});
                }
            }
        }

        List<Blob> result = new ArrayList<>();
        for (Blob blob : blobsMap.values()) {
            // Zwiększamy próg wielkości bloba, aby odsiać pojedyncze piksele szumu
            if (blob.pixels.size() >= 4) { 
                blob.calculateStats();
                result.add(blob);
            }
        }
        return result;
    }

    private static int find(int i, Map<Integer, Integer> parent) {
        while (parent.get(i) != i) {
            i = parent.get(i);
        }
        return i;
    }

    private static void union(int i, int j, Map<Integer, Integer> parent) {
        int rootI = find(i, parent);
        int rootJ = find(j, parent);
        if (rootI != rootJ) {
            parent.put(rootI, rootJ);
        }
    }
}
