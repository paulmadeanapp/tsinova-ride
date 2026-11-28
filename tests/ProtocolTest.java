package org.tsinova.offline;

import java.nio.charset.StandardCharsets;
import java.util.*;

public final class ProtocolTest {
    static byte[] unhex(String s){byte[] b=new byte[s.length()/2];for(int i=0;i<b.length;i++)b[i]=(byte)Integer.parseInt(s.substring(i*2,i*2+2),16);return b;}
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    static void vector(String k,String p,String c)throws Exception {
        check(Arrays.equals(Protocol.crypt(unhex(p),unhex(k),true),unhex(c)),"native-table encryption vector");
        check(Arrays.equals(Protocol.crypt(unhex(c),unhex(k),false),unhex(p)),"native-table decryption vector");
    }
    public static void main(String[] args)throws Exception {
        vector("3132333435363738","4142434445464748","96de603eaed6256f");
        vector("3837363534333231","7b226461223a5b7b","80da2a777325df1a");
        vector("133457799bbcdff1","0123456789abcdef","85e813540f0ab405");
        String name="TSINOVA_000012345678";
        check(Arrays.equals(Protocol.key(name),"12345678".getBytes(StandardCharsets.US_ASCII)),"suffix key");
        String command=Protocol.command("1","1","2","0","1.2.3");
        check(command.equals("{\"lt\":\"1\",\"st\":\"1\",\"ge\":\"2\",\"md\":\"0\",\"ve\":\"1.2.3\"}"),"original exact field order and string types");
        byte[] encoded=Protocol.encode(command,name,true);
        byte[] decrypted=Protocol.crypt(encoded,Protocol.key(name),false);
        check(new String(decrypted,0,command.length(),StandardCharsets.UTF_8).equals(command),"command roundtrip");
        for(int i=command.length();i<decrypted.length;i++)check(decrypted[i]==0,"zero padding");
        check(Protocol.encode("12345678",name,true).length==8,"no extra full padding block");
        check(Protocol.encode("1234567",name,true).length==8,"partial padding block");
        for(byte[] b:Protocol.chunks(encoded))check(b.length<=20,"BLE maximum original payload");
        String sample="{\"da\":[{\"be\":83,\"sp\":\"123\",\"lt\":\"0\",\"st\":\"1\",\"ge\":1,\"po\":0}],\"md\":\"1\",\"ve\":\"1.2.3\",\"su\":\"0000000000\"}";
        byte[] frame=Protocol.encode(sample,name,true);
        int count=0;
        for(int split=1;split<=frame.length;split++) {
            Protocol.Stream stream=new Protocol.Stream(name,true);List<String> messages=new ArrayList<>();
            for(int i=0;i<frame.length;i+=split)messages.addAll(stream.feed(Arrays.copyOfRange(frame,i,Math.min(frame.length,i+split))));
            check(messages.equals(Collections.singletonList(sample)),"fragment size "+split);count++;
        }
        byte[] joined=Arrays.copyOf(frame,frame.length*2);System.arraycopy(frame,0,joined,frame.length,frame.length);
        check(new Protocol.Stream(name,true).feed(joined).equals(Arrays.asList(sample,sample)),"coalesced telemetry frames");
        Protocol.Stream reset=new Protocol.Stream(name,true);reset.feed(Arrays.copyOf(frame,20));
        check(reset.feed(frame).equals(Collections.singletonList(sample)),"resync after truncated frame");
        check(new Protocol.Stream(name,false).feed(sample.getBytes(StandardCharsets.UTF_8)).equals(Collections.singletonList(sample)),"plaintext legacy mode");
        check(new Protocol.Stream(name,true).feed(new byte[0]).isEmpty(),"empty fragment");
        String escaped="{\"da\":[{\"x\":\"quoted } \\\" value\"}],\"md\":\"1\"}";
        check(new Protocol.Stream(name,true).feed(Protocol.encode(escaped,name,true)).equals(Collections.singletonList(escaped)),"quoted braces do not terminate JSON");
        boolean rejected=false;try{Protocol.command("1","1","9","0","v1");}catch(IllegalArgumentException e){rejected=true;}check(rejected,"reject unsupported assistance");
        rejected=false;try{Protocol.key("short");}catch(IllegalArgumentException e){rejected=true;}check(rejected,"reject missing key");
        rejected=false;try{Protocol.command("1","1","1","0","\"injection");}catch(IllegalArgumentException e){rejected=true;}check(rejected,"reject malformed firmware");
        System.out.println("PASS: 3 original-library table vectors, command encoding/padding, "+count+" fragmentation sizes, coalescing, resync, plaintext, quoted braces, invalid values.");
    }
}
