package dev.gbppimentel.zzz;

import java.util.*;

/** Only the active heading identifies the rewards. Other visible cards are navigation hints. */
final class PatrolStage {
 static final String[] NAMES={
  "Attendant And Bodyguard","Swiftspine And Splitclaw","Tower And Cannon","Pilot And The Rebel Mech",
  "Dragon Taming Chariot","Deceits And Bulwarks","Iron Law And Outlaws","Words And Weapons",
  "Gunslinger Vs Guardian","Monster Duet","Hunter And Beast","Sharp Fang And Blunt Axe",
  "Madman And Follower","Hunter And Hound","Fist And Gun","Monster And Weirdo"
 };
 private static final Map<String,String> titles=new HashMap<>();
 static {for(String name:NAMES)titles.put(key(name),name);}
 static String key(String raw){
  if(raw==null)return "";
  return raw.toLowerCase(Locale.ROOT).replace("&","and").replaceAll("[^a-z0-9]","").replace("biunt","blunt");
 }
 static String title(String raw){
  String k=key(raw);
  if(titles.containsKey(k))return titles.get(k);
  // A new game update may have a scanned name before it has local artwork.
  // Never accept a fragment or two neighboring titles joined by OCR.
  if(k.length()<6||k.length()>48)return "";
  for(String known:titles.keySet())if(known.contains(k)||k.contains(known))return "";
  return k;
 }
 static String label(String name){return titles.getOrDefault(key(name),"Scanned Disc Stage");}

 // The Go buttons can all be visible at once. Only the large outline moves
 // with the D-pad. Never reuse a screen coordinate across scrolls.
 static int[] outline(List<int[]> boxes,boolean handbook){
  int[] focus=null;
  for(int[] box:boxes){
   int w=box[2]-box[0],h=box[3]-box[1];
   boolean match=handbook
    ?box[0]>450&&box[2]>1600&&box[2]<1760&&box[1]>=290&&box[3]<=960&&w>900&&h>=145&&h<=260
    :box[0]>=100&&box[2]<=1820&&Math.abs(box[1]-708)<=16&&Math.abs(box[3]-884)<=16&&Math.abs(w-380)<=16;
   if(match){if(focus!=null)return null;focus=box;}
  }
  return focus;
 }
 static String focusedRow(int[] box,Map<Integer,String> rows){
  if(box==null)return "";
  String found="";
  for(Map.Entry<Integer,String> row:rows.entrySet()){
   int y=row.getKey();
   if(y<box[1]+85||y>box[3]+4)continue;
   if(!found.isEmpty())return "";
   found=title(row.getValue());
   if(found.isEmpty())return "";
  }
  return found;
 }
 static String direction(List<String> order,String current,String target,String before,String after){
  if(current.isEmpty()||target.isEmpty()||current.equals(target))return "";
  if(before.equals(target)&&!after.equals(target))return "LEFT";
  if(after.equals(target)&&!before.equals(target))return "RIGHT";
  int from=order.indexOf(current),to=order.indexOf(target);
  if(from<0||to<0||from!=order.lastIndexOf(current)||to!=order.lastIndexOf(target))return "";
  return from<to?"RIGHT":"LEFT";
 }
 final String heading,card,left,right;
 final int x;
 final boolean select,next;
 PatrolStage(String heading,String card,String left,String right,int x,boolean select,boolean next){
  this.heading=title(heading);this.card=title(card);this.left=title(left);this.right=title(right);
  this.x=x;this.select=select;this.next=next;
 }
 boolean same(PatrolStage other){
  return other!=null&&next&&other.next&&x>=0&&Math.abs(x-other.x)<=6&&!heading.isEmpty()&&heading.equals(other.heading)
   &&!card.isEmpty()&&card.equals(other.card)&&select==other.select;
 }
 boolean selected(String wanted){return next&&x>=0&&!heading.isEmpty()&&heading.equals(wanted)&&card.equals(wanted);}
 String action(PatrolStage previous,List<String> order,String wanted){
  if(!same(previous)||wanted.isEmpty()||!order.contains(wanted)||!order.contains(heading)||!order.contains(card))return "";
  if(selected(wanted))return "VERIFIED";
  if(wanted.equals(card))return select?"A":"";
  return direction(order,card,wanted,left,right);
 }
}
