package org.tsinova.offline;

/** Optional raw bike telemetry. Unknown units; the former app used a 0-100 gauge. */
public final class PowerIndicator {
    private PowerIndicator(){}
    /** Nearest ten, with ties up; clamp only the graphical bar, never the raw reading. */
    public static int litSegments(Integer raw){
        if(raw==null)return 0;
        int bounded=Math.max(0,Math.min(100,raw));
        return (bounded+5)/10;
    }
    public static Integer parse(Object value){
        if(value==null)return null;
        try{
            double number=Double.parseDouble(value.toString().trim());
            // Retain whole-number readings above 100 for investigation; do not invent a clamp or watts conversion.
            if(!Double.isFinite(number)||number<0||number>Integer.MAX_VALUE||number!=Math.rint(number))return null;
            return (int)number;
        }catch(NumberFormatException ignored){return null;}
    }
}
