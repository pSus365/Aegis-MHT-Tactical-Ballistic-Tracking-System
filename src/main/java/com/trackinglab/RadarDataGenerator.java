package com.trackinglab;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RadarDataGenerator {
    private final int width;
    private final int height;
    private final Random random = new Random();
    private final List<SimulatedObject> objects = new ArrayList<>();
    private double speedMultiplier = 1.0;

    public RadarDataGenerator(int width, int height) {
        this.width = width;
        this.height = height;
        // Początkowe obiekty
        addObject(false); // Mały
        addObject(true);  // Duży
    }

    public void addObject(boolean isLarge) {
        double x = random.nextInt(width);
        double y = random.nextInt(height);
        double vx = (random.nextDouble() - 0.5) * 2;
        double vy = (random.nextDouble() - 0.5) * 2;
        int radius = isLarge ? 6 : 2;
        int intensity = isLarge ? 255 : 180;
        objects.add(new SimulatedObject(x, y, vx, vy, radius, intensity));
    }

    public void adjustSpeed(double delta) {
        speedMultiplier = Math.max(0.1, speedMultiplier + delta);
    }

    public void teleportObjects() {
        for (SimulatedObject obj : objects) {
            obj.x = random.nextInt(width);
            obj.y = random.nextInt(height);
        }
    }

    public int[][] generateFrame() {
        int[][] frame = new int[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                frame[y][x] = random.nextInt(40);
            }
        }

        for (SimulatedObject obj : objects) {
            obj.update(width, height, speedMultiplier);
            drawObject(frame, obj);
        }
        return frame;
    }

    private void drawObject(int[][] frame, SimulatedObject obj) {
        int centerX = (int) obj.x;
        int centerY = (int) obj.y;
        int r = obj.radius;
        
        for (int dy = -r; dy <= r; dy++) {
            for (int dx = -r; dx <= r; dx++) {
                int nx = centerX + dx;
                int ny = centerY + dy;
                if (nx >= 0 && nx < width && ny >= 0 && ny < height) {
                    double dist = Math.sqrt(dx * dx + dy * dy);
                    if (dist <= r) {
                        int val = (int) (obj.intensity * (1 - dist / (r + 1)));
                        frame[ny][nx] = Math.max(frame[ny][nx], val);
                    }
                }
            }
        }
    }

    public double getSpeedMultiplier() { return speedMultiplier; }
    public int getObjectCount() { return objects.size(); }

    public static class SimulatedObject {
        double x, y, vx, vy;
        int radius;
        int intensity;

        SimulatedObject(double x, double y, double vx, double vy, int radius, int intensity) {
            this.x = x; this.y = y; this.vx = vx; this.vy = vy;
            this.radius = radius; this.intensity = intensity;
        }

        void update(int w, int h, double multiplier) {
            x += vx * multiplier;
            y += vy * multiplier;
            if (x < 0 || x >= w) vx = -vx;
            if (y < 0 || y >= h) vy = -vy;
        }
    }
}
