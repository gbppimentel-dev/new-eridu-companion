package dev.gbppimentel.zzz;
import static dev.gbppimentel.zzz.ArcadeGrid.*;

/** Cross the line of a pursuer before it can turn an outside lane into a
 * second wall. Crossing too late puts our head into its side instead. */
final class ArcadeCutoff {
 // After stepping into the pursuer's lane, getting one cell beyond
 // that lane matters more than turning back for a nearby target.
 // Keep the bonus local to this game and only for the next two turns.
 private int course,expected,step,remaining;
 private long last;
 void begin(ArcadeHunt h,int d,long time){
  ArcadeGrid b=h.grid;
  course=d;expected=b.next[b.at][d];step=b.steps+1;
  last=time;remaining=2;
 }
 // Called once per fresh plan after compareRoutes and compareInterior.
 // This only changes the ranking. The beam and escape filter still
 // decide whether to continue, and a changed heading ends the bonus.
 int preference(ArcadeHunt h,long time){
  if(remaining==0)return 0;
  int pending=remaining;remaining=0;
  ArcadeGrid b=h.grid;
  if(b==null||expected<0||b.at!=expected||b.dir!=course||b.steps!=step||
     b.turn>=0||time-last<100||time-last>285||
     h.invincible||h.coasting||b.motion.covered||b.motion.periodMs()<165||
     b.phase<-.13||b.phase>.28||b.walls>48||b.noiseWalls>12||
     b.length<14||b.minBody<14||h.gold.head()>=0||h.position.waiting||h.position.pursuing||
     h.exposure[course]!=0||h.margin[course]<14||h.race[course]>1100)return 0;
  int z=b.at;
  for(int n=1;n<=3;n++){
   z=b.next[z][course];
   if(!h.open(z)||b.cells[z]!=OPEN||b.features[z]!=ArcadeItems.NONE||h.loot[z]!=0||
      b.edge(z)<1||b.risk[z]>=14||b.crossing[z]>=22||b.danger[z]>=5||
      h.arrival[z]<n*100+125||h.threats.penalty(z,n)>=600)return 0;
   if(n>2)continue;
   int exits=0;
   for(int s=1;s<=3;s+=2){
    int v=b.next[z][(course+s)&3];
    if(h.open(v)&&b.danger[v]<5&&h.arrival[v]>=(n+1)*100+60&&
       h.threats.penalty(v,n+1)<650)exits++;
   }
   if(exits==0)return 0;
  }
  int first=b.next[b.at][course],len=Math.max(b.length,b.minBody);
  if(h.space(first,len)<2*len+8)return 0;
  remaining=pending-1;expected=first;step++;last=time;
  return pending==2?1900:900;
 }
 static int choose(ArcadeHunt h){
  ArcadeGrid b=h.grid;
  if(b==null||b.at<0||b.dir<0||b.turn>=0||h.invincible||h.coasting
   ||b.minBody<14||b.length<14||b.motion.covered||b.motion.periodMs()<165
   ||b.phase<-.13||b.phase>.28||b.walls>48||b.noiseWalls>12
   ||h.gold.head()>=0&&b.minDistance(b.at,h.gold.head())<8)return -1;
  for(int offset=1;offset<=3;offset+=2){
   int d=(b.dir+offset)&3,v=b.next[b.at][d];
   if(!h.open(v)||b.edge(v)<3||b.risk[v]>=14||b.crossing[v]>=22||b.danger[v]>=5)continue;
   int head=v;
   for(int gap=1;gap<=8;gap++){
    head=b.next[head][b.dir^2];
    if(head<0)break;
    if(h.open(head))continue;
    int tier=h.threats.tier(head);
    if(gap<4||tier!=ArcadeThreats.RED&&tier!=ArcadeThreats.BLACK&&tier!=ArcadeThreats.PINK)break;
    int neck=b.next[head][b.dir^2];
    if(neck<0||b.cells[neck]!=BLOCK||b.features[neck]==ArcadeItems.SPIKE||h.loot[neck]!=0)break;
    if(tier==ArcadeThreats.BLACK&&gap<5||b.cells[head]!=BLOCK)break;
    // On a long straight a pursuer can funnel us into a corner before
    // our usual crossing window. Only leave early on confirmed motion,
    // near the far edge and with room to bank back into the interior.
    if(gap>6){
     int rim=(b.dir==0?COL-1-b.at%COL:b.dir==1?ROW-1-b.at/COL:b.dir==2?b.at%COL:b.at/COL);
     if(rim>8||rim<4||h.gold.head()>=0||h.position.waiting||h.position.pursuing
        ||!h.threats.pursuing(head,b.dir)||b.edge(v)<4||h.sweep(v)>=225)break;
     int exit=v;
     for(int j=1;j<4&&exit>=0;j++)exit=b.next[exit][d];
     if(exit<0||b.edge(exit)<4)break;
    }
    // The current line is clear and the next three moves must lead
    // into a wider area. Stop chasing after an ambiguous crossing.
    if(!corridor(h,d,head))break;
    if(h.space(v,b.minBody)<2*b.minBody+8)break;
    return d;
   }
  }
  return -1;
 }
 private static boolean corridor(ArcadeHunt h,int d,int rival){
  ArcadeGrid b=h.grid;
  int z=b.at;
  for(int j=1;j<=4;j++){
   z=b.next[z][d];
   if(!h.open(z)||b.cells[z]!=OPEN||h.loot[z]!=0||b.features[z]!=ArcadeItems.NONE
     ||b.danger[z]>=5||h.threats.penalty(z,j)>=(j==1?810:700))return false;
   if(j>=2&&(!h.open(b.next[z][b.dir])||!h.open(b.next[z][b.dir^2])))return false;
   for(int i=0;i<N;i++){
    if(i==rival||h.threats.tier(i)==0&&b.features[i]!=ArcadeItems.HEAD)continue;
    if(b.minDistance(z,i)<j+4)return false;
   }
  }
  return true;
 }
}
