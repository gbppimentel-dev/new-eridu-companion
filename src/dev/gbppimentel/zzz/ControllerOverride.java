package dev.gbppimentel.zzz;

/** Deliberate physical takeover; ordinary bumps never cancel a routine. */
final class ControllerOverride {
 static final long HOLD_MS=1000;
 private boolean left,right,stopped;
 private long together=-1;
 synchronized void reset(){left=right=stopped=false;together=-1;}
 synchronized boolean requested(long now){if(together>=0&&now-together>=HOLD_MS)stopped=true;return stopped;}
 synchronized boolean event(int type,int code,int value,boolean own,long now,boolean active){
  if(!active){reset();return false;}
  if(!own&&type==0&&code==3){left=right=false;together=-1;return stopped;}
  // Check before a release too: input streams need not emit key-repeat events.
  requested(now);
  if(own)return stopped;
  if(type!=1||(code!=317&&code!=318)||(value!=0&&value!=1))return stopped;
  if(code==317)left=value==1;else right=value==1;
  if(left&&right){if(together<0)together=now;}else together=-1;
  return stopped;
 }
}
