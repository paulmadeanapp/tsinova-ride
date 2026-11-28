package org.tsinova.offline;

import java.io.*;
import java.nio.file.*;

public final class ControllerTest {
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    private static void near(double a,double b,String message){check(Math.abs(a-b)<1e-9,message+": "+a+" != "+b);}
    private static BikeData sample(boolean light,int gear,String system,long time){return new BikeData(78,20,light,gear,1,"1.2.3",system,"0000000000","{}",time);}
    public static void main(String[] args)throws Exception {
        TripMeter trip=new TripMeter(12);
        trip.sample(36,1000);trip.sample(36,2000);near(trip.km(),12.01,"one second at 36 km/h");
        trip.sample(0,3000);near(trip.km(),12.015,"trapezoidal deceleration");
        trip.sample(36,20000);near(trip.km(),12.015,"excluded 17-second telemetry gap");
        trip.sample(36,10000);near(trip.km(),12.015,"out-of-order sample ignored");
        trip.sample(Double.NaN,21000);trip.sample(200,21000);near(trip.km(),12.015,"invalid speeds ignored");
        trip.sample(36,21000);near(trip.km(),12.025,"valid sample after invalid reports");
        trip.gap();trip.sample(36,22000);near(trip.km(),12.025,"no distance inferred across reconnect");
        trip.reset();trip.sample(36,23000);near(trip.km(),0,"reset excludes preceding sample");trip.sample(36,24000);near(trip.km(),.01,"records after reset");
        near(new TripMeter(trip.km()).km(),.01,"restored trip");
        near(TripMeter.range(54,78),42.12,"configured full-charge range estimate");
        near(TripMeter.range(54,0),0,"empty battery range");
        check(Double.isNaN(TripMeter.range(0,78)),"no fabricated range when unset");
        check(Double.isNaN(TripMeter.range(54,101)),"invalid range percentage");
        PendingCommand gear=new PendingCommand(null,2,1000,7);
        check(!gear.confirms(sample(true,2,"1",1000),7),"a pre-command frame cannot confirm");
        check(!gear.confirms(sample(true,1,"1",2000),8),"wrong reported assistance stays pending");
        check(gear.confirms(sample(false,2,"0",2000),8),"assist confirms independently of light/system flag");
        PendingCommand light=new PendingCommand(true,null,1000,7);
        check(light.confirms(sample(true,0,"0",2000),8),"light confirms independently of gear/system flag");
        check(!light.confirms(sample(false,3,"1",2000),9),"wrong lamp state stays pending");
        check(!gear.expired(6999)&&gear.expired(7000),"six-second unconfirmed-command timeout");
        check(sample(false,1,"1",1000).fresh(10999),"fresh within ten seconds");
        check(!sample(false,1,"1",1000).fresh(11000),"stale at ten seconds");
        check(!sample(false,1,"1",1000).fresh(999),"future timestamp rejected");
        boolean rejected=false;try{new BikeData(101,0,false,1,1,"v1","1","?","{}",0);}catch(IllegalArgumentException e){rejected=true;}check(rejected,"invalid telemetry cannot unlock controls");
        Path folder=Files.createTempDirectory("tsinova-log-test");File file=folder.resolve("connection.log").toFile();
        PersistentLog first=new PersistentLog(file,100);first.append("SESSION ONE\n");first.append("BIKE RESPONSE\n");
        PersistentLog second=new PersistentLog(file,100);check(second.snapshot().contains("SESSION ONE")&&second.snapshot().contains("BIKE RESPONSE"),"diagnostics survive app restart");
        for(int i=0;i<200;i++)second.append("event "+i+"\n");
        PersistentLog third=new PersistentLog(file,100);check(third.snapshot().contains("event 199"),"latest event retained after rotation");check(third.snapshot().length()<=100,"bounded diagnostics memory");check(file.length()<=300,"bounded log disk size");
        Files.delete(file.toPath());Files.delete(folder);
        System.out.println("PASS: trip integration/reset/gaps, range estimates, observed control confirmation and timeouts, telemetry freshness, persistent diagnostics and bounded rotation.");
    }
}
