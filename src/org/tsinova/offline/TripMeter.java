package org.tsinova.offline;

/** Per-bike trip, using trapezoidal speed integration and excluding data gaps. */
public final class TripMeter {
    private double km,previousSpeed;
    private long previousTime=-1;
    public TripMeter(double km){this.km=Double.isFinite(km)&&km>=0?km:0;}
    public void sample(double speed,long now){
        if(!Double.isFinite(speed)||speed<0||speed>150)return;
        if(previousTime>=0 && now>previousTime && now-previousTime<=5000)km+=(previousSpeed+speed)/2*(now-previousTime)/3600000.0;
        if(now>=previousTime){previousSpeed=speed;previousTime=now;}
    }
    public double km(){return km;}
    public void reset(){km=0;previousTime=-1;}
    public void gap(){previousTime=-1;}
    public static double range(double fullChargeKm,int battery){
        return Double.isFinite(fullChargeKm)&&fullChargeKm>0&&battery>=0&&battery<=100?fullChargeKm*battery/100.0:Double.NaN;
    }
}
