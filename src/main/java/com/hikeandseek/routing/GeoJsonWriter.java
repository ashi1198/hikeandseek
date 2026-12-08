package com.hikeandseek.routing;

import java.nio.file.*;
import java.util.List;

public final class GeoJsonWriter {

    public static String lineString(Graph g, List<Long> path) {
        StringBuilder sb = new StringBuilder(
                "{\"type\":\"Feature\",\"properties\":{},\"geometry\":{\"type\":\"LineString\",\"coordinates\":[");
        for (int i = 0; i < path.size(); i++) {
            Node n = g.getNode(path.get(i));
            if (i > 0) sb.append(',');
            sb.append('[').append(n.lon()).append(',').append(n.lat()).append(']');
        }
        return sb.append("]}}").toString();
    }
    public static String lineString(List<LatLon> points) {
        StringBuilder sb = new StringBuilder(
                "{\"type\":\"Feature\",\"properties\":{},\"geometry\":{\"type\":\"LineString\",\"coordinates\":[");
        for (int i = 0; i < points.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append('[').append(points.get(i).lon()).append(',').append(points.get(i).lat()).append(']');
        }
        return sb.append("]}}").toString();
    }
    public static void write(Path file, String json) throws Exception {
        if (file.getParent() != null) Files.createDirectories(file.getParent());
        Files.writeString(file, json);
    }
}