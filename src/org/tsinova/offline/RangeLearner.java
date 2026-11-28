package org.tsinova.offline;

import java.util.Locale;

/** Empirical battery/distance model, with a 50 km prior and no trip-counter dependency. */
public final class RangeLearner {
    public static final double START_KM=50;
    private static final class Bucket {
        double km,percent,evidence;int windows;
        void add(double distance,int drop){
            if(percent+drop>100){double keep=Math.max(0,(100.0-drop)/percent);km*=keep;percent*=keep;}
            km+=distance;percent+=drop;evidence=Math.min(100000,evidence+drop);windows=Math.min(100000,windows+1);
        }
        double full(){
            double prior=Math.max(0,20-evidence/2);
            return percent<=0?START_KM:Math.max(5,Math.min(300,(START_KM*prior+km*100)/(prior+percent)));
        }
    }
    private final Bucket[] buckets={new Bucket(),new Bucket(),new Bucket(),new Bucket()};
    private int previousBattery=-1,anchorBattery=-1,previousGear=0,windowGear=0;
    private long previousTime=-1,started=0,settleUntil=0;
    private double previousSpeed,windowKm;
    public RangeLearner(){}
    public RangeLearner(String stored){
        if(stored==null||stored.isEmpty())return;
        try{
            String[] parts=stored.split("\\|",-1);if(parts.length!=5||!parts[0].equals("1"))return;
            Bucket[] loaded=new Bucket[4];
            for(int i=0;i<4;i++){
                String[] values=parts[i+1].split(",",-1);if(values.length!=4)throw new IllegalArgumentException();
                Bucket b=new Bucket();b.km=Double.parseDouble(values[0]);b.percent=Double.parseDouble(values[1]);b.evidence=Double.parseDouble(values[2]);b.windows=Integer.parseInt(values[3]);
                if(!Double.isFinite(b.km)||!Double.isFinite(b.percent)||!Double.isFinite(b.evidence)||b.km<0||b.percent<0||b.percent>100.001||b.evidence<0||b.evidence>100000||b.windows<0||b.windows>100000||b.percent==0&&b.km!=0||b.percent>0&&(b.km*100/b.percent<4.999||b.km*100/b.percent>300.001))throw new IllegalArgumentException();
                loaded[i]=b;
            }
            System.arraycopy(loaded,0,buckets,0,4);
        }catch(Exception ignored){/* Corrupt history cannot invent an estimate. Keep the clean prior. */}
    }
    public String encode(){StringBuilder out=new StringBuilder("1");for(Bucket b:buckets)out.append('|').append(b.km).append(',').append(b.percent).append(',').append(b.evidence).append(',').append(b.windows);return out.toString();}
    private void begin(int battery,double speed,int gear,long now){previousBattery=battery;anchorBattery=battery;previousSpeed=speed;previousGear=gear;windowGear=gear;previousTime=now;started=now;windowKm=0;}
    public void gap(){previousTime=-1;previousBattery=-1;anchorBattery=-1;windowKm=0;}
    /** True only when a complete, credible learning window has changed the model. */
    public boolean sample(int battery,double speed,int gear,long now){
        if(battery<0||battery>100||!Double.isFinite(speed)||speed<0||speed>150||gear<0||gear>3){gap();return false;}
        if(previousTime>=0&&now<=previousTime)return false;
        if(previousTime<0||now-previousTime>5000){begin(battery,speed,gear,now);return false;}
        if(battery>previousBattery||previousBattery-battery>2){begin(battery,speed,gear,now);settleUntil=now+60000;return false;}
        if(now<settleUntil||gear==0||previousGear==0||(speed<1&&previousSpeed<1&&battery!=previousBattery)){begin(battery,speed,gear,now);return false;}
        windowKm+=(previousSpeed+speed)/2*(now-previousTime)/3600000.0;
        if(gear!=windowGear)windowGear=-1;
        previousSpeed=speed;previousBattery=battery;previousGear=gear;previousTime=now;
        int drop=anchorBattery-battery;
        if(drop<10||windowKm<1||now-started<300000)return false;
        double candidate=windowKm*100/drop;
        boolean accepted=candidate>=5&&candidate<=300;
        if(accepted){buckets[0].add(windowKm,drop);if(windowGear>=1&&windowGear<=3)buckets[windowGear].add(windowKm,drop);}
        begin(battery,speed,gear,now);return accepted;
    }
    private Bucket model(int gear){return gear>=1&&gear<=3&&buckets[gear].windows>=2&&buckets[gear].evidence>=20?buckets[gear]:buckets[0];}
    public double fullChargeKm(int gear){return model(gear).full();}
    public double remainingKm(int battery,int gear){return battery<0||battery>100?Double.NaN:fullChargeKm(gear)*battery/100.0;}
    public String stage(int gear){Bucket b=model(gear);return b.windows==0?"Starting estimate":b.windows>=3&&b.evidence>=30?"Learned estimate":"Learning";}
    public int windows(){return buckets[0].windows;}
    public double evidence(){return buckets[0].evidence;}
    public String summary(int gear){return String.format(Locale.US,"%s\nFull-charge estimate: %.1f km\nAccepted battery use: %.0f percentage points\nAccepted riding windows: %d\nModel: %s",stage(gear),fullChargeKm(gear),buckets[0].evidence,buckets[0].windows,model(gear)==buckets[0]?"usual riding":"current assistance level");}
}
