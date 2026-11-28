package org.tsinova.offline;

public final class RangeLearnerTest {
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    private static void near(double a,double b,String message){check(Math.abs(a-b)<1e-6,message+": "+a+" != "+b);}
    /** One percent per minute, with a report every five seconds. */
    private static long ride(RangeLearner model,int start,int drop,double speed,int gear,long at){
        model.sample(start,speed,gear,at);
        for(int second=5;second<=drop*60;second+=5)model.sample(start-second/60,speed,gear,at+second*1000L);
        return at+drop*60000L;
    }
    public static void main(String[] args){
        RangeLearner learner=new RangeLearner();near(learner.fullChargeKm(1),50,"full-charge starting prior");near(learner.remainingKm(60,1),30,"prior scales with actual battery");near(learner.remainingKm(0,1),0,"empty battery");check(learner.stage(1).equals("Starting estimate"),"honest initial label");
        ride(learner,100,9,36,1,0);check(learner.windows()==0,"no learning from a nine-point drop");
        learner.gap();long now=ride(learner,91,10,36,1,1000000);check(learner.windows()==1,"accept 10-point continuous riding window");check(learner.fullChargeKm(1)>50&&learner.fullChargeKm(1)<60,"gradual adjustment toward observed 60 km");check(learner.stage(1).equals("Learning"),"learning label with little evidence");
        for(int b=81;b>=61;b-=10)now=ride(learner,b,10,36,1,now);
        near(learner.fullChargeKm(1),60,"prior yields to repeated consistent observations");check(learner.stage(1).equals("Learned estimate"),"enough windows for learned label");
        RangeLearner restored=new RangeLearner(learner.encode());near(restored.fullChargeKm(1),60,"persist learned model across restart");check(restored.windows()==4,"persist evidence counters");
        check(new RangeLearner("corrupt").windows()==0,"corrupt history falls back to prior");near(new RangeLearner("1|NaN,10,10,1|0,0,0,0|0,0,0,0|0,0,0,0").fullChargeKm(1),50,"nonfinite history rejected");
        RangeLearner otherBike=new RangeLearner();near(otherBike.fullChargeKm(1),50,"independent bike starts without another bike's history");
        RangeLearner gap=new RangeLearner();ride(gap,100,9,36,1,0);gap.gap();ride(gap,70,9,36,1,1000000);check(gap.windows()==0,"do not join partial windows across disconnection");
        RangeLearner missing=new RangeLearner();ride(missing,100,9,36,1,0);ride(missing,70,9,36,1,1000000);check(missing.windows()==0,"do not count drain across telemetry gap");
        RangeLearner charging=new RangeLearner();ride(charging,80,9,36,1,0);ride(charging,100,9,36,1,545000);check(charging.windows()==0,"charging/rebound resets partial evidence");
        RangeLearner jump=new RangeLearner();ride(jump,100,9,36,1,0);ride(jump,60,9,36,1,545000);check(jump.windows()==0,"abrupt drop cannot become range evidence");
        RangeLearner parked=new RangeLearner();ride(parked,100,30,0,1,0);check(parked.windows()==0,"parked battery drain is not ride learning");
        RangeLearner noAssist=new RangeLearner();ride(noAssist,100,20,36,0,0);check(noAssist.windows()==0,"unassisted riding does not inflate powered range");
        RangeLearner fast=new RangeLearner();fast.sample(100,36,1,0);for(int t=5000;t<=50000;t+=5000)fast.sample(100-t/5000,36,1,t);check(fast.windows()==0,"reject learning from an implausibly short window");
        RangeLearner modes=new RangeLearner();now=ride(modes,100,40,36,1,0);modes.gap();ride(modes,100,40,12,3,now+100000);near(modes.fullChargeKm(1),60,"easy-mode consumption kept separately");near(modes.fullChargeKm(3),20,"maximum-mode consumption kept separately");
        RangeLearner withReset=new RangeLearner();TripMeter trip=new TripMeter(0);for(int second=0;second<=600;second+=5){if(second==300)trip.reset();trip.sample(36,second*1000L);withReset.sample(100-second/60,36,1,second*1000L);}check(withReset.windows()==1,"trip reset does not erase learning window");
        RangeLearner invalid=new RangeLearner();ride(invalid,100,9,36,1,0);invalid.sample(91,Double.NaN,1,545000);ride(invalid,91,9,36,1,550000);check(invalid.windows()==0,"invalid samples break partial evidence");
        RangeLearner high=new RangeLearner();high.sample(100,150,1,0);for(int t=5;t<=1800;t+=5)high.sample(100-t/180,150,1,t*1000L);check(high.windows()==0,"reject implausible 750 km extrapolation");
        System.out.println("PASS: 50 km seed, battery scaling, gradual learning, mode-specific estimates, persistence, charging/jumps/gaps/invalid samples, no-assist/parked exclusions and trip reset independence.");
    }
}
