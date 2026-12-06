package com.hikeandseek.routing;

import java.nio.file.Path;

public class ElevationCheck {
    public static void main(String[] args) throws Exception {
        HgtTile t = new HgtTile(Path.of("data/N30E078.hgt"), 30, 78);
        System.out.println("size: " + t.size());                                      // 3601
        System.out.println("trail start: " + t.elevation(30.4625762, 78.7012822));
        System.out.println("trail end:   " + t.elevation(30.5104923, 78.6421752));
    }
}