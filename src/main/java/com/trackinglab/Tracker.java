package com.trackinglab;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Tracker {
    
    public static class Track {
        public String id = UUID.randomUUID().toString().substring(0, 4);
        public double x, y;
        public double vx, vy;
        public int missedFrames = 0;
        public int activeFrames = 0;
        public List<double[]> history = new ArrayList<>();

        public Track(double x, double y) {
            this.x = x;
            this.y = y;
        }

        public void predict() {
            x += vx;
            y += vy;
            missedFrames++;
        }

        public void update(double nx, double ny) {
            // Wygładzanie prędkości (prosty filtr)
            double newVx = nx - x;
            double newVy = ny - y;
            
            if (activeFrames > 0) {
                vx = vx * 0.7 + newVx * 0.3;
                vy = vy * 0.7 + newVy * 0.3;
            } else {
                vx = newVx;
                vy = newVy;
            }

            x = nx;
            y = ny;
            missedFrames = 0;
            activeFrames++;
            
            history.add(new double[]{x, y});
            if (history.size() > 100) history.remove(0);
        }
    }

    private List<Track> tracks = new ArrayList<>();
    // Zmniejszamy promień asocjacji, aby nie łapać przypadkowych szumów
    private static final double MAX_DISTANCE = 30.0; 

    public void processDetections(List<BlobDetector.Blob> blobs) {
        for (Track track : tracks) {
            track.predict();
        }

        List<BlobDetector.Blob> unassignedBlobs = new ArrayList<>(blobs);
        
        // Najpierw przypisz do istniejących ścieżek
        for (Track track : tracks) {
            BlobDetector.Blob bestMatch = null;
            double minDist = MAX_DISTANCE;

            for (BlobDetector.Blob blob : unassignedBlobs) {
                double dist = Math.sqrt(Math.pow(track.x - blob.centerX, 2) + Math.pow(track.y - blob.centerY, 2));
                if (dist < minDist) {
                    minDist = dist;
                    bestMatch = blob;
                }
            }

            if (bestMatch != null) {
                track.update(bestMatch.centerX, bestMatch.centerY);
                unassignedBlobs.remove(bestMatch);
            }
        }

        // Nowe ścieżki tylko dla blobów, które nie są szumem (wymagają potwierdzenia w kolejnych klatkach)
        for (BlobDetector.Blob blob : unassignedBlobs) {
            tracks.add(new Track(blob.centerX, blob.centerY));
        }

        // Usuwanie ścieżek:
        // 1. Które zniknęły na zbyt długo
        // 2. Które były zbyt krótkie (prawdopodobnie szum)
        tracks.removeIf(t -> t.missedFrames > 5);
    }

    public List<Track> getTracks() {
        // Zwracamy tylko "pewne" ścieżki (widoczne przez min. 3 klatki)
        List<Track> confirmed = new ArrayList<>();
        for (Track t : tracks) {
            if (t.activeFrames >= 3) confirmed.add(t);
        }
        return confirmed;
    }
}
