package org.tsinova.offline;

public final class BikeData {
    public final int battery,gear,defaultGear;
    public final double speed;
    public final Integer power;
    public final boolean light;
    public final String firmware,system,faults,json;
    public final long received;
    public BikeData(int battery,double speed,boolean light,int gear,int defaultGear,String firmware,String system,String faults,String json,long received) {
        this(battery,speed,light,gear,defaultGear,firmware,system,faults,json,received,null);
    }
    public BikeData(int battery,double speed,boolean light,int gear,int defaultGear,String firmware,String system,String faults,String json,long received,Integer power) {
        if(battery<0 || battery>100 || !Double.isFinite(speed) || speed<0 || speed>150 || gear<0 || gear>3 || defaultGear<0 || defaultGear>3)throw new IllegalArgumentException("Unexpected bike telemetry values");
        Protocol.command(light?"1":"0","1",""+gear,""+defaultGear,firmware);
        this.battery=battery;this.speed=speed;this.light=light;this.gear=gear;this.defaultGear=defaultGear;
        this.firmware=firmware;this.system=system;this.faults=faults;this.json=json;this.received=received;this.power=power;
    }
    public boolean fresh(long now){return now>=received && now-received<10000;}
}
