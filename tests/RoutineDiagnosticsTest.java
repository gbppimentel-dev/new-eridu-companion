package dev.gbppimentel.zzz;
import java.nio.file.*;import java.io.*;import org.json.*;
public class RoutineDiagnosticsTest{
 static int n;static void check(boolean v){if(!v)throw new AssertionError("diagnostic "+n);n++;}
 public static void main(String[]a)throws Exception{Path dir=Files.createTempDirectory("eridu-diagnostics-");try{
 JSONObject e=new JSONObject().put("at",1000).put("step","UID 1000000001 https://example.com/token").put("rawOCR","PRIVATE").put("cookie","PRIVATE").put("screen",new JSONObject().put("phase","combat").put("targetVisible",false).put("activeAgent","1611").put("frameAgeMs",45).put("uid","PRIVATE"));RoutineDiagnostics.record(dir.toFile(),e);
 String text=Files.readString(dir.resolve("routine-diagnostics.jsonl"));check(!text.contains("1000000001"));check(!text.contains("https://"));check(!text.contains("PRIVATE"));check(text.contains("targetVisible"));
 check(text.contains("\"activeAgent\":\"1611\""));check(text.contains("\"frameAgeMs\":45"));
 for(int i=0;i<1200;i++)RoutineDiagnostics.record(dir.toFile(),new JSONObject().put("at",i).put("message",new String(new char[1000]).replace('\0','x')));
 check(Files.size(dir.resolve("routine-diagnostics.jsonl"))<=RoutineDiagnostics.LIMIT);check(Files.exists(dir.resolve("routine-diagnostics.previous.jsonl")));check(Files.size(dir.resolve("routine-diagnostics.previous.jsonl"))<=RoutineDiagnostics.LIMIT);
 }finally{try(java.util.stream.Stream<Path>s=Files.list(dir)){for(Path p:(Iterable<Path>)s::iterator)Files.delete(p);}Files.delete(dir);}System.out.println(n+" bounded diagnostic/privacy checks passed");}
}
