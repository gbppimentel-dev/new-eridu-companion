package dev.gbppimentel.zzz;

import static dev.gbppimentel.zzz.ArcadeGrid.*;

/** A yellow snake can turn away from a duel onto the lane leading to the
 * wall. Avoid following into the bend if a clean turn remains available. */
final class ArcadeFlank {
 static int risk(ArcadeHunt h,int d){
  ArcadeGrid b=h.grid;
  int y=h.gold.head(),heading=h.gold.dir();
  if(y<0||heading<0||h.invincible||h.coasting||h.gold.allow(y)||b.motion.covered
    ||b.minBody<12||b.motion.periodMs()<150||h.loot[y]!=ArcadeLoot.TROPHY
    ||h.gold.cost()<2||b.edge(b.at)>5)return 0;
  int v=b.next[b.at][d];
  if(!h.open(v)||h.gold.score(v,d,1,b.minBody)>0||h.gold.setup(v,d,1)>0
      ||h.intercept.value(v,d,1)>0)return 0;
  int x=y%COL-b.at%COL,j=y/COL-b.at/COL;
  int lead=x*DX[d]+j*DY[d],flank=Math.abs(j*DX[d]-x*DY[d]);
  // Do not turn away from an aligned attack. Watch the adjacent lane
  // when both heads can reach the same tile before another input.
  if(lead<0||flank<1||flank>2||lead+flank>6)return 0;
  int wall=d==0?COL-1-b.at%COL:d==2?b.at%COL:d==1?ROW-1-b.at/COL:b.at/COL;
  if(wall>5&&lead+flank>3&&(b.edge(b.at)>3||lead+flank>4||heading!=(d^2)))return 0;
  int side=j*DX[d]-x*DY[d]>0?(d+1)&3:(d+3)&3;
  // If the adjacent lane already offers a verified head-on, preserve
  // all existing scores so this rule cannot change a winning clash.
  if(h.gold.score(b.next[b.at][side],side,1,b.minBody)>0)return 0;
  int first=b.next[y][side^2];
  boolean corner=heading==d&&wall==lead&&flank==1&&lead<=5;
  if(!corner&&first!=v&&!h.open(first))return 0;
  if(lead==0&&heading!=(side^2))return 0;
  if(heading==side||heading==d&&lead>=2&&b.next[y][d]>=0&&h.open(b.next[y][d]))return 0;

  int away=side^2;
  int out=b.next[b.at][away];
  if(away==(b.dir^2)||!h.open(out)||h.loot[out]!=0||b.cells[out]!=OPEN||
     b.risk[out]>12||b.danger[out]>=5||h.margin[away]<12||h.exposure[away]>0||
     h.race[away]>=1600||h.threats.penalty(out,1)>=650||h.arrival[out]<=270)return 0;
  int second=b.next[out][away];
  if(!h.open(second)){
   second=b.next[out][d^2];
   if(!h.open(second))second=b.next[out][d];
   if(h.reach[out]<2)return 0;
  }
  if(!h.open(second)||b.edge(second)<1||h.loot[second]!=0||b.cells[second]!=OPEN||
    h.threats.penalty(second,2)>=650||h.arrival[second]<=360)return 0;
  return lead+flank<=3?3300:wall<=3?2700:1850;
 }
}
