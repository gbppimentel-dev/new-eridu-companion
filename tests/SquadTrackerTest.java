package dev.gbppimentel.zzz;
import org.json.*;
public final class SquadTrackerTest {
 static JSONArray squad(String a,String b,String c)throws Exception{return new JSONArray().put(new JSONObject().put("id",a).put("slot",0)).put(new JSONObject().put("id",b).put("slot",1)).put(new JSONObject().put("id",c).put("slot",2));}
 static String active(JSONArray a)throws Exception{for(int i=0;i<a.length();i++)if(a.getJSONObject(i).getInt("slot")==0)return a.getJSONObject(i).getString("id");return "";}
 public static void main(String[] args)throws Exception{int n=0;SquadTracker t=new SquadTracker();JSONArray a=squad("1211","1611","1101");if(t.update(a,100).length()!=0||t.update(a,200).length()!=0)throw new AssertionError("Unstable matches must not be shown");n++;if(t.update(a,300).length()!=3)throw new AssertionError("Repeated complete squad");n++;
 long now=300;for(String[] team:new String[][]{{"1101","1211","1611"},{"1611","1101","1211"},{"1211","1101","1611"},{"1501","1511","1491"},{"1491","1501","1511"},{"1511","1491","1501"}}){JSONArray b=squad(team[0],team[1],team[2]);JSONArray switching=t.update(b,now+=100);if(switching.length()!=3||!active(switching).isEmpty())throw new AssertionError("Retain full squad but no stale on-field label during switch");t.update(b,now+=100);JSONArray confirmed=t.update(b,now+=100);if(confirmed.length()!=3||!active(confirmed).equals(team[0]))throw new AssertionError("Confirm arbitrary squad/order");n++;}
 JSONArray hidden=t.update(new JSONArray(),now+=100);if(hidden.length()!=3||!active(hidden).isEmpty())throw new AssertionError("Occlusion retains all three without on-field claim");n++;t.update(a,now+=100);t.update(squad("1101","1211","1611"),now+=100);if(!active(t.update(a,now+=100)).isEmpty())throw new AssertionError("Alternating matches cannot become current");n++;
 t.clear();
 JSONArray story=squad("1601","",""),wrong=squad("1201","","");
 t.update(wrong,now+=100);t.update(wrong,now+=100);
 if(t.update(story,now+=100).length()!=0)throw new AssertionError("Transient misread leaked into story squad");n++;
 t.update(story,now+=100);
 if(!active(t.update(story,now+=100)).equals("1601")||t.snapshot().length()!=1)throw new AssertionError("Solo guest");n++;
 JSONArray partial=squad("1651","1601","");
 t.update(partial,now+=100);t.update(partial,now+=100);
 if(!active(t.update(partial,now+=100)).equals("1651")||t.snapshot().length()!=2)throw new AssertionError("Partial guest swap");n++;
 if(!active(t.update(squad("1651","1651",""),now+=100)).isEmpty())throw new AssertionError("Duplicate portrait");n++;
 t.update(story,now+=100);t.update(story,now+=100);
 if(!active(t.update(story,now+=1100)).isEmpty())throw new AssertionError("Missed frames must reset confirmation");n++;
 if(t.update(new JSONArray(),now+=5000).length()!=0)throw new AssertionError("Stale squad");n++;
 JSONArray lind=squad("1601","1661","1611"),transformed=squad("1601","1661","1611"),bench=squad("1611","1601","1661");
 lind.getJSONObject(0).put("form","1602");transformed.getJSONObject(0).put("form","1603");bench.getJSONObject(1).put("form","1602");
 for(int i=0;i<3;i++)t.update(lind,now+=100);
 JSONArray glitch=t.update(transformed,now+=100);
 if(!active(glitch).equals("1601")||!glitch.getJSONObject(0).getString("form").equals("1602"))throw new AssertionError("Ignore a single conflicting form");n++;
 t.update(transformed,now+=100);
 JSONArray changed=t.update(transformed,now+=100);
 if(changed.length()!=3||!active(changed).equals("1601")||!changed.getJSONObject(0).getString("form").equals("1603"))throw new AssertionError("Transform in place");n++;
 for(int i=0;i<3;i++)changed=t.update(bench,now+=100);
 if(!active(changed).equals("1611")||changed.getJSONObject(0).getInt("slot")!=1||!t.snapshot().getJSONObject(0).getString("form").equals("1602"))throw new AssertionError("Reserve and snapshot keep Lindverne");n++;
 t.clear();for(int i=0;i<3;i++)t.update(story,now+=100);
 if(t.snapshot().getJSONObject(0).has("form"))throw new AssertionError("A prior encounter cannot leak a form");n++;
 System.out.println(n+" temporal squad checks passed");}
}
