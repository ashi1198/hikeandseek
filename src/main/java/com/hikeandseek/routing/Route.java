// Route.java
package com.hikeandseek.routing;
import java.util.List;

public record Route(List<LatLon> points, double meters, double seconds, double ascent) {
    public static Route empty() { return new Route(List.of(), 0, 0, 0); }
}