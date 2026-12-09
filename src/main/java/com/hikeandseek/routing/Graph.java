package com.hikeandseek.routing;


import java.util.*;

public class Graph {
     private final  Map<Long,Node> nodes = new HashMap<>();
     private final Map<Long,List<Edge>> adj=new HashMap<>();
    public void addNode(Node n) {
        nodes.put(n.id(),n);
    }
    public boolean addEdge(long a, long b) {
        Node na= nodes.get(a), nb=nodes.get(b);
        if(na==null || nb==null) return false;
        double d = GeoUtil.haversine(na.lat(),na.lon(),nb.lat(),nb.lon());
        adj.computeIfAbsent(b,k-> new ArrayList<>()).add(new Edge(a,d));
        adj.computeIfAbsent(a,k-> new ArrayList<>()).add(new Edge(b,d));
        return true;
    }
    boolean addEdge(long a, long b, double length) {   // package-private, mainly for tests
        if (!nodes.containsKey(a) || !nodes.containsKey(b)) return false;
        adj.computeIfAbsent(a, k -> new ArrayList<>()).add(new Edge(b, length));
        adj.computeIfAbsent(b, k -> new ArrayList<>()).add(new Edge(a, length));
        return true;
    }
    public Node getNode(long id) {
        return nodes.get(id);
    }
    public List<Edge> neighbors(long id) {
        return adj.getOrDefault(id,List.of());
    }
    public int nodeCount() {
        return adj.size();
    }
    public int edgeCount() { return adj.values().stream().mapToInt(List:: size).sum()/2; }
    public Node nearest(double lat, double lon) {
        Node best = null ;
        double bestD= Double.MAX_VALUE;
        for(long id : adj.keySet()){
            Node n = nodes.get(id);
            double d = GeoUtil.haversine(lat,lon,n.lat(),n.lon());
            if(d<bestD) {
                bestD=d;
                best=n;
            }
        }
        return best;
    }
    public void forEachEdge(java.util.function.BiConsumer<Node, Node> action) {
        for (Map.Entry<Long, List<Edge>> entry : adj.entrySet()) {
            Node a = nodes.get(entry.getKey());
            for (Edge e : entry.getValue()) {
                if (entry.getKey() < e.to()) {              // each edge is stored twice; take it once
                    action.accept(a, nodes.get(e.to()));
                }
            }
        }
    }
    public double pathLength(List<Long> path) {
        double sum  = 0 ;
        for(int i =0 ; i< path.size()-1 ; i++){
            Node a =  nodes.get(path.get(i)),b = nodes.get(path.get(i+1));
            sum+= GeoUtil.haversine(a.lat(),a.lon(),b.lat(),b.lon());
        }
        return sum;
    }
}