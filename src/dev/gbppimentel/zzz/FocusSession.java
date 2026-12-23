package dev.gbppimentel.zzz;

/** A focus change arms one return, never a periodic press. Times use uptime. */
final class FocusSession {
 static final int IDLE_MS=4000;
 private final int display,gameId,videoId;
 private boolean lower,attempted;
 private long due;

 FocusSession(int display,int gameId,int videoId){
  this.display=display;this.gameId=gameId;this.videoId=videoId;
 }
 boolean matches(int game,int video){
  return display>0&&game>=0&&video>=0&&game==gameId&&video==videoId;
 }
 boolean check(int focused,long now){
  if(focused!=display){
   lower=false;attempted=false;
   return false;
  }
  if(!lower){lower=true;due=now+IDLE_MS;}
  return !attempted&&now>=due;
 }
 boolean ready(int focused,long now,long remaining){
  if(!check(focused,now))return false;
  if(remaining!=0){
   due=now+(remaining<0?1000:Math.min(IDLE_MS,Math.max(250,remaining)));
   return false;
  }
  attempted=true;
  return true;
 }
}
