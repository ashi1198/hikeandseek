package com.hikeandseek.routing;

import java.nio.file.Path;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        Graph g = OsmLoader.load(Path.of("data/trails.json"));
        System.out.println("node count:" + g.nodeCount() + "edgeCount:" + g.edgeCount());
        double startLat = 30.4625762, startLon = 78.7012822;
        double goalLat  = 30.5104923, goalLon  = 78.6421752;

        Node start = g.nearest(startLat, startLon);
        Node goal  = g.nearest(goalLat, goalLon);

        double startSnap = GeoUtil.haversine(startLat, startLon, start.lat(), start.lon());
        double goalSnap  = GeoUtil.haversine(goalLat, goalLon, goal.lat(), goal.lon());
        System.out.println("snap distances (m): start=" + startSnap + ", goal=" + goalSnap);

        if (startSnap > 100 || goalSnap > 100) {
            System.out.println("Your point is not near a trail");
            return;
        }
        List<Long>S_Path=AStar.shortestPath(g, start.id(), goal.id());
        if(S_Path.isEmpty()){
            System.out.println("no route");
            return;
        }
        double straight = GeoUtil.haversine(startLat, startLon, goalLat, goalLon);
        System.out.println("path nodes=" + S_Path.size()
                + ", route length(m)=" + g.pathLength(S_Path)
                + ", straight line(m)=" + straight);
        GeoJsonWriter.write(Path.of("out/route.geojson"), GeoJsonWriter.lineString(g, S_Path))  ;
        System.out.println("wrote out/route.geojson");

    }
    }
