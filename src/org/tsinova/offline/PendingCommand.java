package org.tsinova.offline;

/** Confirmation follows the property requested, never an unrelated system flag. */
public final class PendingCommand {
    public final Boolean light;
    public final Integer gear;
    public final long sent,baselineSequence;
    public PendingCommand(Boolean light,Integer gear,long sent,long sequence){
        if((light==null)==(gear==null)||gear!=null&&(gear<0||gear>3))throw new IllegalArgumentException("Exactly one supported control is required");
        this.light=light;this.gear=gear;this.sent=sent;this.baselineSequence=sequence;
    }
    public boolean confirms(BikeData data,long sequence){return sequence>baselineSequence && (light!=null?data.light==light:data.gear==gear);}
    public boolean expired(long now){return now-sent>=6000;}
    public String describe(){return light!=null?"Light "+(light?"on":"off"):"Assist "+(gear==0?"N":gear==3?"S":""+gear);}
}
