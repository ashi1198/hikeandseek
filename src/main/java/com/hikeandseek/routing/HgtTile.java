package com.hikeandseek.routing;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;

import static java.lang.Math.floor;

public class HgtTile {
    // TODO 1: fields: short[] data; int n; int latBase; int lonBase
    private final short[] data;
    private final int n ;
    private final int latBase;
    private final int lonBase;
    public HgtTile(Path file, int latBase, int lonBase) throws Exception {
        this(readShorts(file), latBase, lonBase);

    }
    private static  short[] readShorts(Path file) throws Exception {
     byte[]  filebytes= Files.readAllBytes(file);
     if(filebytes.length %2 !=0){
         throw new IllegalArgumentException("odd number of bytes:" + filebytes.length);
     }
     short[] data = new short[filebytes.length/2];
     ByteBuffer.wrap(filebytes).asShortBuffer().get(data);
     return data;
    }
    HgtTile(short[] data, int latBase, int lonBase) {
        int n = (int) Math.round(Math.sqrt(data.length));
        if (n * n != data.length) {
            throw new IllegalArgumentException("not a square tile");
        }
        this.data = data;        // this.data is the field; data is the parameter
        this.n = n;
        this.latBase = latBase;
        this.lonBase = lonBase;
    }   // package-private, for tests

    public int size()  { return n ; }
    double heightAt(int row, int col)  {
        short val =  data[row*n + col]  ;
        if(val==-32768){
            return Double.NaN;
        }
        return (double)val;
    }
    public double latOf(int row)              { return latBase + 1 - (double) row / (n-1) ;}
    public double lonOf(int col)              { return lonBase + (double) col / (n-1); }
    public double rowOf(double lat)           { return (latBase + 1 - lat)* (n-1);}
    public double colOf(double lon)           { return (lon- lonBase) * (n-1);}
    public double elevation(double lat, double lon) {
        if (lat < latBase || lat > latBase + 1 || lon < lonBase || lon > lonBase + 1) {
            return Double.NaN;
        }
        double r = rowOf(lat);
        double c = colOf(lon);
        int r0 = Math.clamp((long) Math.floor(r), 0, n - 2);
        int c0 = Math.clamp((long) Math.floor(c), 0, n - 2);
        double fr = r - r0;      // how far down between row r0 and r0+1 (0 to 1)
        double fc = c - c0;      // how far right between col c0 and c0+1 (0 to 1)

        double h00 = heightAt(r0, c0);            // top-left
        double h01 = heightAt(r0, c0 + 1);        // top-right
        double h10 = heightAt(r0 + 1, c0);        // bottom-left
        double h11 = heightAt(r0 + 1, c0 + 1);    // bottom-right

        return h00 * (1 - fr) * (1 - fc)
                + h01 * (1 - fr) * fc
                + h10 * fr * (1 - fc)
                + h11 * fr * fc;
    }
}