package dev.gbppimentel.zzz;
import static dev.gbppimentel.zzz.ArcadeGrid.*;

/** Position for the first yellow wave and for the lead side of a moving
 * opponent. A position bonus cannot authorize contact or clear a cell. */
final class ArcadePosition {
 private long first=-1,sighted;
 private int aim=-1,heading=-1;
 boolean waiting,pursuing;
 private int range,pursuer=-1,course=-1,run;
 private int crossing=-1,other=-1,span,otherDir;
 private ArcadeGrid board;
 private double rate,offset;
 private int runway;
 private boolean freshHead;
 // A yellow head and a nearby rival can meet before we arrive.
 // Leave their approach clear for up to three moves. This grants no
 // permission to cross a head, and is rebuilt on every observation.
 private int pairA=-1,pairB=-1,gap;
 boolean yielding(){return pairA>=0;}
 private boolean link(ArcadeHunt h,int a,int b,int n){
  if(n==1)return true;
  for(int v:board.next[a]){
   if(v<0||v==board.at||!board.safe(v)||board.minDistance(v,b)!=n-1||
      h.loot[v]!=0||board.features[v]==ArcadeItems.SPIKE||board.features[v]==ArcadeItems.HEAD)continue;
   if(link(h,v,b,n-1))return true;
  }
  return false;
 }
 private void rivals(ArcadeHunt h,int tip){
  int ours=board.minDistance(board.at,tip);
  if(ours<3||ours>12||h.gold.allow(tip)||h.loot[tip]!=ArcadeLoot.TROPHY)return;
  int shortest=Math.min(5,ours);
  for(int v=0;v<N;v++){
   if(h.threats.tier(v)==0||h.loot[v]!=0||board.cells[v]!=BLOCK||board.features[v]==ArcadeItems.SPIKE)continue;
   int n=board.minDistance(tip,v);
   if(n<1||n>=shortest||!link(h,tip,v,n))continue;
   pairA=tip;pairB=v;shortest=gap=n;
  }
 }
 // Two heads approaching from either side can box us into their lane
 // a few moves before the usual nearby-pair rule fires. Prefer a clear
 // side exit while they still have a direct route to each other.
 private final int[] lastTier=new int[N];
 private int lastTip=-1,exits;
 private long lastPair;
 private void approaching(ArcadeHunt h,int tip,long now){
  ArcadeGrid g=board;
  int ours=g.minDistance(g.at,tip);
  if(lastTip<0||now<=lastPair||now-lastPair>285||g.minDistance(tip,lastTip)>2||
     ours<3||ours>9||h.gold.allow(tip)||h.gold.veering()||h.loot[tip]!=ArcadeLoot.TROPHY)return;
  int shortest=9;
  boolean mapped=false;
  for(int v=0;v<N;v++){
   int tier=h.threats.tier(v);
   if(tier==0||h.loot[v]!=0||g.cells[v]!=BLOCK||g.features[v]==ArcadeItems.SPIKE)continue;
   int n=g.minDistance(tip,v),rival=g.minDistance(g.at,v);
   if(n<3||n>=shortest||rival<2||ours+rival>n+4)continue;
   int old=-1;
   for(int a=0;a<N;a++)if(lastTier[a]==tier&&g.minDistance(a,v)<=2){
    if(old>=0){old=-1;break;}
    old=a;
   }
   if(old<0||g.minDistance(lastTip,old)<=n||!link(h,tip,v,n))continue;
   int sides=0;
   for(int d=0;d<4;d++){
    int z=g.next[g.at][d];
    if(d==(g.dir^2)||!h.open(z)||g.edge(z)<2||g.danger[z]>=5||
       g.minDistance(tip,z)<=ours||g.minDistance(v,z)<=rival||
       h.threats.penalty(z,1)>=750)continue;
    int w=g.next[z][d];
    if(!h.open(w)||g.danger[w]>=5||h.threats.penalty(w,2)>=950)continue;
    sides|=1<<d;
   }
   if(sides==0)continue;
   // Reject small pockets even if a straight escape looks open.
   if(!mapped){h.mapRivals();mapped=true;}
   for(int d=0;d<4;d++)if((sides&(1<<d))!=0){
    int z=g.next[g.at][d];
    if(h.arrival[z]<350||h.territory(z)<17)sides&=~(1<<d);
   }
   if(sides!=0){exits=sides;pairA=tip;pairB=v;shortest=gap=n;}
  }
 }
 // With two rivals still far apart, favor a similar distance
 // from each, before turning away once they close on the same lane.
 // Demand a clear path to each, plenty of room, and at least two
 // exits. The close-pair rule takes over as soon as they draw near.
 private int draw;
 private void converge(ArcadeHunt h,int tip,long now){
  ArcadeGrid g=board;
  int ours=g.minDistance(g.at,tip);
  if(ours<4||ours>11||lastTip<0||g.minDistance(lastTip,tip)>2||now<=lastPair||
     now-lastPair>285||h.gold.veering()||h.gold.allow(tip)||pursuer>=0)return;
  int nearest=17;
  boolean mapped=false;
  for(int v=0;v<N;v++){
   int tier=h.threats.tier(v);
   if(tier==0||h.loot[v]!=0||g.cells[v]!=BLOCK||g.features[v]==ArcadeItems.SPIKE)continue;
   int gap=g.minDistance(tip,v),rival=g.minDistance(g.at,v);
   int offset=ours+rival-gap;
   if(gap<9||gap>=nearest||rival<4||rival>11||offset>6)continue;
   for(int turn=0;turn<4;turn++){
    int d=(g.dir+turn)&3,z=g.next[g.at][d];
    if(d==(g.dir^2)||!h.open(z)||g.edge(z)<3||g.danger[z]!=0||
       h.threats.penalty(z,1)>0||g.risk[z]>0||h.loot[z]!=0)continue;
    int a=g.minDistance(tip,z),b=g.minDistance(v,z);
    if(a<5||b<4||Math.abs(a-b)>3||Math.max(a,b)>10||a+b>gap+Math.max(0,offset-2)||
       offset==0&&Math.abs(a-b)>Math.max(1,Math.abs(ours-rival)))continue;
    if(!link(h,tip,z,a)||!link(h,v,z,b))continue;
    if(!mapped){h.mapRivals();mapped=true;}
    if(h.arrival[z]<480||h.territory(z)<27)continue;
    int ways=0;
    for(int w:g.next[z])if(h.open(w)&&g.danger[w]==0&&h.arrival[w]>=390&&
        h.threats.penalty(w,2)<500)ways++;
    if(ways<2)continue;
    draw=d+1;nearest=gap;break;
   }
  }
 }
 // When the pair is still far apart, yellow frequently turns away
 // from a direct approach. Give it space in the direction of the
 // second rival, leaving a side exit for the next observation.
 private void leadPair(ArcadeHunt h,int tip,long now){
  ArcadeGrid g=board;
  int ours=g.minDistance(g.at,tip);
  if(ours<2||ours>5||lastTip<0||now<=lastPair||now-lastPair>285||
     g.minDistance(lastTip,tip)>2||h.gold.allow(tip)||pursuer>=0||
     h.gold.cost()>4||h.coasting)return;
  boolean mapped=false;
  int nearest=16;
  for(int v=0;v<N;v++){
   int tier=h.threats.tier(v);
   if(tier==0||h.loot[v]!=0||g.cells[v]!=BLOCK||g.features[v]==ArcadeItems.SPIKE)continue;
   int a=g.minDistance(v,tip),b=g.minDistance(v,g.at);
   if(a<7||a>=nearest||b<6||b>11||ours+b>a+2)continue;
   for(int turn=0;turn<4;turn++){
    int d=(g.dir+turn)&3,z=g.next[g.at][d];
    if(d==(g.dir^2)||!h.open(z)||g.cells[z]!=OPEN||g.edge(z)<3||
       g.danger[z]!=0||g.risk[z]!=0||h.loot[z]!=0||h.threats.penalty(z,1)>0||
       g.minDistance(v,z)!=b-1||g.minDistance(tip,z)!=ours+1)continue;
    int w=g.next[z][d];
    if(!h.open(w)||g.danger[w]!=0||g.cells[w]==SPEED||
       h.threats.penalty(w,2)>400||!link(h,v,z,b-1))continue;
    if(!mapped){h.mapRivals();mapped=true;}
    if(h.arrival[z]<410||h.territory(z)<42)continue;
    boolean side=false;
    for(int k=1;k<=3;k+=2){
     int x=g.next[z][(d+k)&3];
     if(h.open(x)&&g.edge(x)>=2&&g.danger[x]==0&&h.arrival[x]>=360&&
        g.minDistance(tip,x)>=ours+1&&h.threats.penalty(x,2)<400)side=true;
    }
    if(!side)continue;
    draw=d+1;nearest=a;break;
   }
  }
 }
 int separate(int v,int d,int eta){
  if(eta==1&&(exits&(1<<d))!=0)return 4900;
  if(pairA<0||v<0||eta>3)return 0;
  int a=board.minDistance(pairA,v),b=board.minDistance(pairB,v);
  if(a+b==gap)return -4900/eta;
  if(Math.min(a,b)<=1)return -2250/eta;
  int prior=board.next[v][d^2];
  if(prior<0||board.edge(v)<3||board.danger[v]>=5||Math.min(a,b)>6)return 0;
  int before=Math.min(board.minDistance(prior,pairA),board.minDistance(prior,pairB));
  return Math.min(a,b)>before?1530/eta:0;
 }

 void update(ArcadeHunt h,long now){
  ArcadeGrid g=h.grid;
  if(first<0)first=now;
  waiting=pursuing=freshHead=false;
  board=g;pursuer=crossing=pairA=pairB=-1;exits=draw=0;
  if(h.invincible||g.motion.periodMs()<155)return;
  int y=h.gold.head(),d=h.gold.course();
  if(h.gold.advanceTile()>=0)y=h.gold.advanceTile();
  // Leaving two rivals a clear lane does not cost any of our length.
  // Keep this separate from the size check for our own head-on duel.
  if(!g.motion.covered&&y>=0&&d>=0&&g.minDistance(g.at,y)<=10&&h.gold.cost()>=2)
   findChase(h,y,d);
  if(!g.motion.covered&&y>=0&&d>=0&&h.gold.cost()>=2&&h.gold.head()==y)rivals(h,y);
  if(g.length<12||g.minBody<12)return;
  if(!g.motion.covered&&y>=0&&d>=0&&h.gold.cost()>=2&&h.gold.head()==y&&
     h.loot[y]==ArcadeLoot.TROPHY){
   if(pairA<0)approaching(h,y,now);
   if(pairA<0)converge(h,y,now);
   if(pairA<0&&draw==0)leadPair(h,y,now);
   lastTip=y;lastPair=now;
   for(int i=0;i<N;i++)lastTier[i]=h.threats.tier(i);
  }else lastTip=-1;
  long elapsed=now-first;
  if(y>=0&&d>=0&&h.gold.cost()>=2&&h.gold.cost()+7<=g.minBody){
   aim=y;heading=d;sighted=now;
   freshHead=h.gold.head()==y&&h.gold.cost()<=4&&h.loot[y]==ArcadeLoot.TROPHY;
   pursuing=true;
  }else if(aim>=0&&now-sighted<=270&&y<0){
   // One occluded observation can preserve the line of approach.
   // The gold reader still needs a fresh tip to permit an actual clash.
   pursuing=true;
  }else if(elapsed>=110500&&elapsed<118300&&sighted<first+108000){
   waiting=true;
  }
  range=pursuing?g.minDistance(g.at,aim):0;
  if(pursuing){
   rate=h.gold.rate()*.001;
   offset=rate*((now-sighted)+Math.max(.10,Math.min(1.15,1.0-g.phase))*g.motion.periodMs());
   rate*=g.motion.periodMs();
   int v=aim;runway=0;
   for(int n=0;n<14;n++){
    v=g.next[v][heading];
    if(v<0||v==g.at||!g.safe(v)||g.features[v]==ArcadeItems.SPIKE||h.loot[v]!=0)break;
    runway++;
   }
  }
 }
 // A red head sometimes follows our flank while yellow approaches.
 // Leave the two a clear lane. This is only a positional preference,
 // never a reason to cross an occupied tile or assume either will die.
 private void findChase(ArcadeHunt h,int tip,int facing){
  int best=100;
  for(int i=0;i<N;i++){
   int tier=h.threats.tier(i);
   if((tier!=ArcadeThreats.RED&&tier!=ArcadeThreats.BLACK)||board.minDistance(board.at,i)>8)continue;
   for(int d=0;d<4;d++){
    int neck=board.next[i][d^2];
    if(neck<0||board.cells[neck]!=BLOCK||h.loot[neck]!=0)continue;
    int v=i;
    for(int n=1;n<=9;n++){
     v=board.next[v][d];
     if(v<0||v==board.at)break;
     if(v==tip){
      if(n>=2&&facing!=d&&n<best){
       pursuer=i;course=d;run=n;otherDir=facing;crossing=-1;best=n;
      }
      break;
     }
     if(!board.safe(v)||h.loot[v]!=0||board.features[v]==ArcadeItems.SPIKE)break;
     if(n>4||(facing&1)==(d&1))continue;
     int w=tip;
     for(int m=1;m<=4;m++){
      w=board.next[w][facing];
      if(w<0||w==board.at||!board.safe(w)||h.loot[w]!=0||board.features[w]==ArcadeItems.SPIKE)break;
      if(w!=v)continue;
      int cost=n+m+Math.abs(n-m);
      if((n==m||n==m+1)&&cost<best){
       pursuer=i;course=d;run=n;other=tip;otherDir=facing;span=m;crossing=v;best=cost;
      }
      break;
     }
    }
   }
  }
 }
 int corridor(int v,int d,int eta){
  if(pursuer<0||eta>4||v<0)return 0;
  int x=v%COL-pursuer%COL,y=v/COL-pursuer/COL;
  int ahead=x*DX[course]+y*DY[course],offset=x*DY[course]-y*DX[course];
  if(crossing>=0){
   int dx=v%COL-other%COL,dy=v/COL-other/COL;
   int along=dx*DX[otherDir]+dy*DY[otherDir],side=dx*DY[otherDir]-dy*DX[otherDir];
   if((ahead>=0&&ahead<=run&&offset==0)||(along>=0&&along<=span&&side==0))return -5100;
   int dist=board.minDistance(v,crossing);
   if(dist<2||dist>5||board.edge(v)<2||board.danger[v]>=5)return 0;
   int exits=0;
   for(int z:board.next[v])if(z>=0&&z!=board.at&&board.safe(z)&&board.danger[z]<5)exits++;
   if(exits<2)return 0;
   int before=board.next[v][d^2];
   return before>=0&&dist>board.minDistance(before,crossing)?2400/eta:0;
  }
  if(ahead<0||ahead>run+1)return 0;
  if(offset==0)return -3900;
  int perpendicular=DX[d]*DY[course]-DY[d]*DX[course];
  if(perpendicular*offset<0||board.edge(v)==0||Math.abs(offset)>3)return 0;
  boolean approaching=otherDir==(course^2);
  if(run<=4||approaching)return perpendicular*offset>0?2350/eta:850/eta;
  return Math.abs(offset)==1&&d==course?1320/eta:0;
 }
 int value(int v,int d,int eta){
  if(draw>0&&eta==1&&d+1==draw&&board.next[board.at][d]==v)return 5200;
  if(eta>7)return 0;
  if(waiting){
   // Timing is more reliable than the spawn position. Maintain several
   // exits from central ground and avoid laying a trail across a corner.
   int dist=Math.abs(v%COL-15)+Math.abs(v/COL-13);
   return Math.max(0,1360-82*dist)*(8-eta)/7;
  }
  if(!pursuing||range>24)return 0;
  int x=v%COL-aim%COL,y=v/COL-aim/COL;
  int forward=x*DX[heading]+y*DY[heading],cross=Math.abs(x*DY[heading]-y*DX[heading]);
  int gap=cross+Math.abs(forward),closing=range-gap;
  int bonus=Math.max(0,980-63*gap+104*closing);
  if(forward>=2&&forward<=8){
   // Get to the far side of a bend before trying to turn into it.
   if(x*DX[d]+y*DY[d]<0&&cross<=4&&d!=(heading^2))bonus+=1450-185*cross;
   if(d==(heading^2)&&cross==0)bonus+=1860;
  }
  // Our turn tile is already ahead of the eyes. The opponent moves
  // during that approach as well as through each following step.
  double advance=offset+rate*eta,lead=forward-advance;
  if(d==heading){
   if(lead<0)bonus/=4;
   else if(lead<=7&&cross>=1&&cross<=3)
    bonus+=2020-135*cross-(int)(Math.abs(4.5-lead)*180);
  }
  if(advance>runway+1)bonus/=3;
  // A quick two-cell rival can turn into the next lane immediately
  // before passing. Stay alongside its approach for one observation
  // when both heads have an open exit. Never continue into the neck.
  if(freshHead&&eta<=2&&d==(heading^2)&&cross==1&&forward>=1&&forward<=4&&runway>=2
     &&board.edge(v)>=2&&board.danger[v]<5&&!board.motion.covered){
   int back=board.next[v][d^2];
   int facing=board.next[v][d];
   int aside=x*DY[heading]-y*DX[heading]>0?(heading+3)&3:(heading+1)&3;
   int escape=board.next[v][aside];
   if(facing>=0&&board.safe(facing)&&escape>=0&&board.safe(escape)
      &&board.danger[escape]<5&&board.features[escape]!=ArcadeItems.SPIKE
      &&back>=0&&board.edge(back)>0)
    bonus+=eta==1?2600:1320;
  }
  return bonus*(8-eta)/7;
 }
}
