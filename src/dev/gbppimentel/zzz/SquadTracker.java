package dev.gbppimentel.zzz;

import org.json.*;
import java.util.*;

/** Monitor any visible squad, independent of the farming and weekly presets. */
final class SquadTracker {
 private static final long KEEP_MS=4500, MAX_SAMPLE_GAP=900;
 private final String[] candidate=new String[3];
 private final int[] count=new int[3];
 private final Map<String,Long> members=new LinkedHashMap<>();
 private final Map<String,String> forms=new HashMap<>();
 private final String[] formCandidate=new String[3];
 private final int[] formCount=new int[3];
 private long lastAt=-1;

 void clear(){
  Arrays.fill(candidate,null);Arrays.fill(count,0);members.clear();forms.clear();Arrays.fill(formCount,0);lastAt=-1;
 }
 JSONArray snapshot()throws Exception{return publish(Collections.emptyMap());}
 private JSONArray publish(Map<String,Integer> slots)throws Exception{
  JSONArray out=new JSONArray();
  for(String id:members.keySet()){
   JSONObject item=new JSONObject().put("id",id).put("slot",slots.getOrDefault(id,-1));
   if(forms.containsKey(id))item.put("form",forms.get(id));
   out.put(item);
  }
  return out;
 }
 JSONArray update(JSONArray raw,long now)throws Exception{
  if(lastAt>=0&&now<=lastAt)return snapshot();
  if(lastAt>=0&&now-lastAt>MAX_SAMPLE_GAP){Arrays.fill(count,0);Arrays.fill(candidate,null);Arrays.fill(formCount,0);}
  lastAt=now;
  String[] current=new String[3],appearance=new String[3];
  Set<String> seen=new HashSet<>(),duplicates=new HashSet<>();
  for(int i=0;i<raw.length();i++){
   JSONObject a=raw.getJSONObject(i);
   int slot=a.optInt("slot",-1);String id=a.optString("id","");
   if(slot<0||slot>2||id.isEmpty())continue;
   if(!seen.add(id))duplicates.add(id);
   current[slot]=id;
   appearance[slot]=a.optString("form","");
  }
  Map<String,Integer> confirmed=new LinkedHashMap<>();
  for(int slot=0;slot<3;slot++){
   String id=current[slot];
   if(duplicates.contains(id))id=null;
   count[slot]=id==null?0:id.equals(candidate[slot])?count[slot]+1:1;
   // A transformation changes only the card. Keep the confirmed field
   // position while rejecting single-frame guesses about the new look.
   String form=appearance[slot];
   formCount[slot]=id==null||form.isEmpty()?0:id.equals(candidate[slot])&&form.equals(formCandidate[slot])?formCount[slot]+1:1;
   formCandidate[slot]=form;
   candidate[slot]=id;
   if(count[slot]>=3){
    confirmed.put(id,slot);
    if(formCount[slot]>=3)forms.put(id,form);
   }
  }
  // Bridge short occlusions, but never carry an unconfirmed On Field label.
  // A new trial or story member can replace an old guess without all three
  // portraits having to be visible together.
  members.entrySet().removeIf(e->now-e.getValue()>KEEP_MS);
  for(String id:confirmed.keySet())members.put(id,now);
  while(members.size()>3){
   String oldest=null;
   for(String id:members.keySet()){
    if(confirmed.containsKey(id))continue;
    if(oldest==null||seen.contains(oldest)&&!seen.contains(id)
       ||seen.contains(oldest)==seen.contains(id)&&members.get(id)<members.get(oldest))oldest=id;
   }
   members.remove(oldest);
  }
  forms.keySet().retainAll(members.keySet());
  return publish(confirmed);
 }
}
