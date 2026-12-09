package com.hikeandseek.routing;
import java.util.List;

public record Route(List<LatLon> points, double meters, double seconds, double ascent,
                    double trailMeters, int waterCrossings, double cost) {

    public static Route empty() { return new Route(List.of(), 0, 0, 0, 0, 0, 0); }

    public double trailShare() { return meters == 0 ? 0 : trailMeters / meters; }
}