package org.tsinova.offline;

import java.nio.charset.StandardCharsets;
import java.util.*;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

/** Wire format recovered from the owner's TSINOVA 1.0.8 APK. */
public final class Protocol {
    public static final UUID SERVICE = uuid("ff00"), NOTIFY = uuid("ff01"), WRITE = uuid("ff02"), CCCD = uuid("2902");
    private static UUID uuid(String s) { return UUID.fromString("0000"+s+"-0000-1000-8000-00805f9b34fb"); }
    public static byte[] key(String advertisedName) {
        if (advertisedName == null || advertisedName.length() < 8) throw new IllegalArgumentException("Bike Bluetooth name must have at least 8 characters.");
        String suffix = advertisedName.substring(advertisedName.length()-8);
        if (!suffix.matches("[\\x20-\\x7e]{8}")) throw new IllegalArgumentException("The Bluetooth key suffix must be 8 ASCII characters.");
        return suffix.getBytes(StandardCharsets.US_ASCII);
    }
    public static byte[] crypt(byte[] bytes, byte[] key, boolean encrypt) throws Exception {
        if (bytes.length % 8 != 0) throw new IllegalArgumentException("DES blocks must be 8 bytes.");
        Cipher cipher = Cipher.getInstance("DES/ECB/NoPadding");
        cipher.init(encrypt ? Cipher.ENCRYPT_MODE : Cipher.DECRYPT_MODE, new SecretKeySpec(key,"DES"));
        return cipher.doFinal(bytes);
    }
    public static String command(String lt, String st, String ge, String md, String ve) {
        if (!lt.matches("[01]") || !st.matches("[01]") || !ge.matches("[0-3]") || !md.matches("[0-3]")) throw new IllegalArgumentException("Unsupported bike control value.");
        if (ve == null || ve.isEmpty() || ve.length()>96 || !ve.matches("[A-Za-z0-9._ -]+")) throw new IllegalArgumentException("Missing or unsupported firmware version. Export diagnostics.");
        return "{\"lt\":\""+lt+"\",\"st\":\""+st+"\",\"ge\":\""+ge+"\",\"md\":\""+md+"\",\"ve\":\""+ve+"\"}";
    }
    public static byte[] encode(String json, String name, boolean encrypted) throws Exception {
        byte[] data=json.getBytes(StandardCharsets.UTF_8);
        if (data.length>248) throw new IllegalArgumentException("Command exceeds original native library's byte-length limit.");
        return encrypted ? crypt(Arrays.copyOf(data,(data.length+7)/8*8),key(name),true) : data;
    }
    public static List<byte[]> chunks(byte[] data) {
        List<byte[]> result=new ArrayList<>();
        for(int i=0;i<data.length;i+=20) result.add(Arrays.copyOfRange(data,i,Math.min(i+20,data.length)));
        return result;
    }
    /** Reassembles fragmented DES blocks before JSON parsing; accepts coalesced frames. */
    public static final class Stream {
        private byte[] pending=new byte[0];
        private final byte[] key;
        private final boolean encrypted;
        public Stream(String name,boolean encrypted) {this.encrypted=encrypted;this.key=encrypted?Protocol.key(name):null;}
        public List<String> feed(byte[] packet) throws Exception {
            List<String> result=new ArrayList<>();
            if(packet==null || packet.length==0)return result;
            // Original service restarts on a notification whose decoded prefix is {"da".
            if(pending.length>0 && packet.length>=8) {
                byte[] first=encrypted?crypt(Arrays.copyOf(packet,8),key,false):packet;
                if(new String(first,StandardCharsets.UTF_8).startsWith("{\"da\"")) pending=new byte[0];
            }
            if(pending.length+packet.length>8192) {pending=new byte[0];throw new IllegalArgumentException("Receive buffer overflow; reconnect to resynchronise.");}
            byte[] joined=Arrays.copyOf(pending,pending.length+packet.length);
            System.arraycopy(packet,0,joined,pending.length,packet.length);pending=joined;
            while(pending.length>0) {
                int length=encrypted?pending.length/8*8:pending.length;
                if(length==0) break;
                byte[] plain=encrypted?crypt(Arrays.copyOf(pending,length),key,false):Arrays.copyOf(pending,length);
                int start=0;while(start<plain.length && (plain[start]==0 || plain[start]==10 || plain[start]==13 || plain[start]==32))start++;
                if(start==plain.length) {pending=Arrays.copyOfRange(pending,length,pending.length);continue;}
                if(plain[start]!='{') break; // wait for next original-style frame prefix
                int depth=0,end=-1;boolean quoted=false,escape=false;
                for(int i=start;i<plain.length;i++) {
                    int c=plain[i]&255;
                    if(quoted) {if(escape)escape=false;else if(c=='\\')escape=true;else if(c=='"')quoted=false;}
                    else if(c=='"')quoted=true;
                    else if(c=='{')depth++;
                    else if(c=='}' && --depth==0){end=i+1;break;}
                }
                if(end<0)break;
                result.add(new String(plain,start,end-start,StandardCharsets.UTF_8));
                int consumed=encrypted?(end+7)/8*8:end;
                pending=Arrays.copyOfRange(pending,consumed,pending.length);
            }
            return result;
        }
    }
    private Protocol() {}
}
