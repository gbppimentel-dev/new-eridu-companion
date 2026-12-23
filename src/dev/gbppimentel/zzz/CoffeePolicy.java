package dev.gbppimentel.zzz;
/** Bounded coffee conversation and payment guards, independent of account records. */
final class CoffeePolicy {
 static String item(String upper,String lower){return DailyPolicy.clean(upper+" "+lower).replace(" ","");}
 // Keep the receipt in charge of the coffee step, even while a nested
 // navigation helper is waiting for a different UI. This never sends input.
 static boolean takeReceipt(boolean coffeeStep,boolean verified){return coffeeStep&&verified;}
 static final class CityGate {
  private long since=-1,last=-1;
  boolean ready(boolean city,long at){
   if(!city){since=last=-1;return false;}
   if(since<0||at<=last||at-last>8000)since=at;
   last=at;
   return at-since>=2400;
  }
 }
 // The tracked quest decides which part of the area grid opens. Scan
 // left, then right through the area columns. Up and Down wrap within
 // the same column. Never choose a tile
 // by index. Only a stable, visible area label can authorize selection.
 static final class AreaSearch {
  enum Move { WAIT, LEFT, RIGHT, FOUND, END }
  private String previous="",anchor="";
  private int presses,blocked,stable,leg;
  private boolean previousTarget;
  // Navigation can tolerate an unrelated caption blinking. The focus must
  // stay fixed, and at least two labels in the same tiles must still agree.
  // Target signatures intentionally have no separators and must match exactly.
  static boolean samePage(String a,String b){
   if(a.equals(b))return true;
   String[] x=a.split("[|]",-1),y=b.split("[|]",-1);
   if(x.length!=10||y.length!=10||!x[0].equals(y[0]))return false;
   int matches=0,readable=0;
   for(int i=1;i<x.length;i++){
    if(!x[i].matches(".*[a-z]{3}.*")&&!y[i].matches(".*[a-z]{3}.*"))continue;
    readable++;
    if(x[i].equals(y[i]))matches++;
   }
   return matches>=2&&matches*2>readable;
  }
  Move read(String grid,boolean target,boolean fresh){
   if(!fresh||grid==null||grid.isEmpty()){previous="";stable=0;return Move.WAIT;}
   if(previousTarget!=target||!(target?grid.equals(previous):samePage(grid,previous))){
    previous=grid;previousTarget=target;stable=1;return Move.WAIT;
   }
   if(++stable<2)return Move.WAIT;
   stable=0;previous="";
   if(target)return Move.FOUND;
   blocked=samePage(grid,anchor)?blocked+1:0;
   if(blocked>=2||presses>=12){
    if(leg==1)return Move.END;
    leg=1;presses=blocked=0;
   }
   anchor=grid;presses++;
   return leg==0?Move.LEFT:Move.RIGHT;
  }
 }
 enum ReceiptAction { WAIT, CONFIRM, ADVANCE, VERIFY, STOP }
 // Called only after the complete receipt was verified. A fresh frame is
 // required for every input, including after a slow or missed confirmation.
 static ReceiptAction receiptAction(boolean verified,boolean popup,boolean city,boolean dialogue,long age,int confirms,int advances){
  if(age<0||age>8000)return ReceiptAction.WAIT;
  if(verified)return confirms<4?ReceiptAction.CONFIRM:ReceiptAction.STOP;
  if(popup)return ReceiptAction.WAIT;
  if(city)return ReceiptAction.VERIFY;
  if(dialogue)return advances<4?ReceiptAction.ADVANCE:ReceiptAction.STOP;
  return ReceiptAction.WAIT;
 }
 static boolean special(String text){String s=" "+DailyPolicy.clean(text)+" ";return s.contains(" tin master special ")||s.contains(" tin master s special ");}
 static boolean served(String body){String s=DailyPolicy.clean(body);return s.contains("coffee")&&s.contains("come back tomorrow")&&s.contains("for your health");}
 static boolean price(String body){String s=DailyPolicy.clean(body);return !DailyPolicy.forbidden(body)&&java.util.regex.Pattern.compile("(?:^| )(?:(?:2 ?000)|(?:2 ?500)|free)(?: |$)").matcher(s).find();}
 static boolean advance(boolean world,boolean speaker,int total,int repeats){return !world&&speaker&&total<6&&repeats<2;}
}
