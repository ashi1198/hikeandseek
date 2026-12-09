package com.hikeandseek.routing;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Path;
import java.util.*;

public class OsmLoader {

    public static Graph load(Path file) throws Exception {            // (1) added
        Graph g = new Graph();                                         // (2) added
        List<JsonNode> ways = new ArrayList<>();
        JsonNode root = new ObjectMapper().readTree(file.toFile());
        int skipped=0;
        for (JsonNode el : root.get("elements")) {
            if (!el.has("type") || !el.has("id")) {
                if (skipped++ == 0) System.out.println("first element without type or id: " + el);
                continue;
            }
            String type = el.get("type").asText();
            if (type.equals("node") && el.has("lat") && el.has("lon")) {
                g.addNode(new Node(
                        el.get("id").asLong(),
                        el.get("lat").asDouble(),
                        el.get("lon").asDouble()));
            } else if (type.equals("way")) {
                ways.add(el);
            }
        }

        int missing = 0;
        for (JsonNode way : ways) {
            JsonNode ids = way.get("nodes");
            if (ids == null) continue;
            for (int i = 0; i < ids.size() - 1; i++) {
                boolean ok = g.addEdge(ids.get(i).asLong(), ids.get(i + 1).asLong());
                if (!ok) missing++;
            }
        }
        System.out.println("ways=" + ways.size() + ", missing=" + missing + ", skipped=" + skipped);
        return g;
    }                                                                  // closes the method

}