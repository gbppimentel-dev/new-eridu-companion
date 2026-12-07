package dev.gbppimentel.zzz;
import java.math.BigInteger;import java.util.Locale;
/** Require physical gamepad capabilities; Odin's virtual mouse shares its name prefix. */
final class ControllerDevicePolicy {
 static BigInteger bits(String value){BigInteger bits=BigInteger.ZERO;for(String word:value.trim().split("\\s+")){if(word.isEmpty()||word.length()>16)throw new IllegalArgumentException();bits=bits.shiftLeft(64).or(new BigInteger(word,16));}return bits;}
 static int score(String name,String keys,String axes){try{BigInteger k=bits(keys),a=bits(axes);if(!k.testBit(304)||!k.testBit(305)||!a.testBit(0)||!a.testBit(1))return 0;}catch(RuntimeException malformed){return 0;}String n=name.toLowerCase(Locale.ROOT);return n.contains("odin")?100:n.contains("ayn")?90:n.contains("gamepad")?70:n.contains("controller")?60:0;}
}
