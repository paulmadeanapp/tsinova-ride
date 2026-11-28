package org.tsinova.offline;

public final class PowerIndicatorTest {
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    private static BikeData sample(Integer power){return new BikeData(78,20,false,3,3,"33","1","1","{}",1000,power);}
    public static void main(String[] args){
        check(PowerIndicator.parse(0)==0,"zero is a real reading, not missing");
        check(PowerIndicator.parse(57)==57&&PowerIndicator.parse(" 84 ")==84&&PowerIndicator.parse(100.0)==100,"numeric and string telemetry");
        check(PowerIndicator.parse(145)==145,"retain above-scale raw readings without clamping or inventing watts");
        for(Object v:new Object[]{null,"", "null", "bad",true,-1,12.5,Double.NaN,Double.POSITIVE_INFINITY,2147483648L})
            check(PowerIndicator.parse(v)==null,"optional invalid power is unavailable: "+v);
        BikeData absent=sample(null),zero=sample(0),partial=sample(57),full=sample(100);
        check(absent.power==null&&zero.power==0&&partial.power==57&&full.power==100,"one assistance level can carry distinct power readings");
        check(absent.battery==full.battery&&absent.speed==full.speed&&absent.gear==full.gear,"power does not change battery/speed/assistance fields");
        check(new BikeData(78,20,false,3,3,"33","1","1","{}",1000).power==null,"legacy constructor has unknown power rather than fabricated zero");
        check(partial.fresh(10999)&&!partial.fresh(11000),"power shares existing telemetry freshness");
        PendingCommand command=new PendingCommand(null,3,500,0);
        check(command.confirms(absent,1)&&command.confirms(partial,1),"power availability/value does not affect command confirmation");
        int[][] segments={{0,0},{1,0},{4,0},{5,1},{14,1},{15,2},{49,5},{50,5},{89,9},{90,9},{94,9},{95,10},{97,10},{100,10},{145,10},{Integer.MAX_VALUE,10},{-1,0}};
        for(int[] entry:segments)check(PowerIndicator.litSegments(entry[0])==entry[1],"segment rounding for "+entry[0]);
        check(PowerIndicator.litSegments(null)==0,"unavailable data leaves all segments unlit");
        System.out.println("PASS: optional PO parsing, absent versus zero, malformed-value tolerance, raw readings above 100, variable PO at fixed S assistance, legacy compatibility, freshness, unaffected command confirmation and 10-segment rounding boundaries.");
    }
}
