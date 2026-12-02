package com.hikeandseek.routing;
import java.util.*;

public class AStar {
    record QItem(long id, double f) {}

    public static List<Long> shortestPath(Graph g, long start, long goal) {
        Node startNode=g.getNode(start), goalNode= g.getNode(goal);
        if(startNode==null || goalNode==null)
        {
            return List.of();
        }
        Map<Long,Double> gScore= new HashMap<>();
        Map<Long,Long> cameFrom = new HashMap<>();
        Set<Long> closed = new HashSet<>();
        PriorityQueue<QItem> open = new PriorityQueue<>(Comparator.comparingDouble(QItem::f));
        gScore.put(start,0.0);
        open.add(new QItem(start,h(startNode,goalNode)));
        while(!open.isEmpty()){
           long cur = open.poll().id();
           if(cur==goal) return reconstruct(cameFrom,cur);
           if(!closed.add(cur)) continue;
           double gCur = gScore.get(cur);
           for(Edge e : g.neighbors(cur)){
               if(closed.contains(e.to())) continue;
               double tentative = gCur + e.length();
               if(tentative < gScore.getOrDefault(e.to(),Double.MAX_VALUE)){
                   gScore.put(e.to(),tentative);
                   cameFrom.put(e.to(),cur);
                   open.add(new QItem(e.to(),tentative+h(g.getNode(e.to()),goalNode)));
               }

           }
        }
        return List.of();
    }
    private  static  double h ( Node a , Node goal){
        return GeoUtil.haversine(a.lat(),a.lon(),goal.lat(),goal.lon());
    }
    private static List<Long> reconstruct(Map<Long,Long> cameFrom , long cur){
        LinkedList<Long>path = new LinkedList<>();
        path.addFirst(cur);
        while(cameFrom.containsKey(cur)){
            cur=cameFrom.get(cur);
            path.addFirst(cur);
        }
        return path;
    }
}