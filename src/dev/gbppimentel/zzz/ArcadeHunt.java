package dev.gbppimentel.zzz;

import java.util.Arrays;
import static dev.gbppimentel.zzz.ArcadeGrid.*;

/** Active score search. Reevaluate a bounded tree of routes from each observed tile.
 * Every branch has its own simulated length, trail and one-use pickup history.
 */
final class ArcadeHunt {
 static final int H=13,WIDTH=58,MAX=1+H*WIDTH*3;
 final ArcadeCrossing crossingPlan=new ArcadeCrossing();
 final ArcadeReserve reserve=new ArcadeReserve();
 final ArcadeGem gem=new ArcadeGem();
 final ArcadeOrb orb=new ArcadeOrb();
 final int[] bomb=new int[H+1];
 boolean trackingBomb;
 final int[] diamond=new int[H+1];
 final ArcadeEdge edge=new ArcadeEdge();
 final ArcadePosition position=new ArcadePosition();
 final ArcadeGold gold=new ArcadeGold();
 final ArcadeLane lane=new ArcadeLane();
 final ArcadeCutoff cutoff=new ArcadeCutoff();
 final ArcadeIntercept intercept=new ArcadeIntercept();
 final ArcadeReaction reaction=new ArcadeReaction();
 final ArcadePursuit chase=new ArcadePursuit();
 final ArcadeEscape escape=new ArcadeEscape();
 int protectedTurns,duels;
 final ArcadeThreats threats=new ArcadeThreats();
 final int[] loot=new int[N],val=new int[N],target=new int[N],reach=new int[N],times=new int[N];
 final double[] exitRank=new double[4];
 final boolean[] aligned=new boolean[MAX];
 final boolean[] collected=new boolean[MAX];
 final int[] picked=new int[MAX],firstExit=new int[MAX],alternative=new int[4];
 final int[] at=new int[MAX],via=new int[MAX],parent=new int[MAX],len=new int[MAX];
 final double[] value=new double[MAX],rank=new double[MAX],weight=new double[H+1];
 final int[] q=new int[N],seen=new int[N],rows=new int[N],conflicts=new int[N*4];
 final int[] a=new int[WIDTH],b=new int[WIDTH],route=new int[H+1];
 int mark,depth;
 final int[] room=new int[N],clearance=new int[N];

 final int[] starSeen=new int[N];
 private final long[] emptyAt=new long[N];
 private long lastScanned;
 // A score popup can briefly turn every available exit into WALL.
 // Keep the last clear tile only during a freshly observed star, never
 // across a spike, a recorded trail, or a second obscured observation.
 boolean lastClear(int v,long planned,boolean covered){
  // A forecast advances planned without observing the board. Retain
  // only cells clear in the last scan, across at most two hidden steps.
  return v>=0&&lastScanned>0&&emptyAt[v]==lastScanned&&
      (planned==lastScanned||covered&&planned>lastScanned&&planned-lastScanned<=390);
 }
 // The star often remains visible for roughly nine seconds. Extend the
 // attack only when the eyes are still reporting a rainbow. Stop chasing
 // first, then reject all crossings well before the earliest observed fade.
 void starState(ArcadeGrid g,long t,int head){
  long age=t-pickedStar;
  boolean picked=pickedStar>0&&age>=0;
  boolean visual=picked&&t<confirmedUntil&&!g.motion.covered&&g.length<=Math.max(2,g.minBody/3)
    &&g.walls<50&&g.noiseWalls<18&&g.minBody>=5;
  boolean cooling=picked&&age>=5650&&age<11600&&(!visual||age>=7700);
  coasting=picked&&age>=4500&&age<10700&&(!visual||age>=6750);
  if(coasting&&cooling&&t>confirmedUntil+330&&g.length>=Math.max(5,g.minBody-2)
    &&g.motion.periodMs()>165&&!g.motion.covered&&red(head)&&g.walls<50)recovered++;
  else recovered=0;
  if(recovered>=3)coasting=false;
  invincible=!cooling&&t<starUntil&&g.length<=Math.max(2,g.minBody/3)&&(!red(head)||t<confirmedUntil)&&g.walls<50;
 }
 boolean followStar(long now){
  return invincible&&now<starUntil&&(pickedStar<=0||now-pickedStar<5650||
    now-pickedStar<7700&&now<confirmedUntil);
 }
 void starFlash(ArcadeGrid g,int[] px,long t){
  lastScanned=t;
  for(int z=0;z<N;z++){
   long last=emptyAt[z];emptyAt[z]=0;
   if(g.features[z]==ArcadeItems.SPIKE||g.features[z]==ArcadeItems.HEAD||loot[z]!=0)continue;
   if(g.cells[z]==OPEN||g.cells[z]==BEAN||g.cells[z]==DIAMOND){emptyAt[z]=t;continue;}
   if(g.cells[z]!=WALL||!invincible||coasting||t>confirmedUntil+110||last==0
      ||t<=last||t-last>260||g.minDistance(g.at,z)>3||!ArcadeItems.clearOfHeadOrSpike(px,z))continue;
   if(g.trail[z]>0&&g.steps-g.trail[z]<g.minBody+1)continue;
   boolean spike=false;
   for(int u:g.next[z])if(u>=0&&g.features[u]==ArcadeItems.SPIKE)spike=true;
   if(!spike)g.cells[z]=OPEN;
  }
 }
 int recovered;
 long pickedStar,pickedBomb;
 long start=-1;
 boolean stagingGem;
 long starUntil,confirmedUntil,prevTurn;
 boolean invincible,coasting;
 ArcadeGrid grid;
 ArcadeHunt(){weight[0]=1;for(int k=1;k<=H;k++)weight[k]=weight[k-1]*.902;}
 int distance(int z,int cell){return Math.abs(z%COL-cell%COL)+Math.abs(z/COL-cell/COL);}
 boolean open(int z){
  return z>=0&&z!=grid.at&&(grid.safe(z)||invincible&&grid.cells[z]==BLOCK)
          &&grid.features[z]!=ArcadeItems.SPIKE;
 }
 // Only the future search may cross our departing tail. Recheck the
 // real square when it comes within two moves. Never anticipate a duel
 // shrinking us, and delay release for every simulated pickup.
 boolean future(int z,int when,int size){
  if(open(z))return true;
  return when>=3&&z>=0&&z!=grid.at&&grid.cells[z]==SELF&&grid.trail[z]>0
   &&grid.trail[z]<=grid.steps&&grid.steps-grid.trail[z]+when>=size+2
   &&grid.steps-grid.trail[z]<=size+1&&grid.features[z]!=ArcadeItems.SPIKE
   &&grid.features[z]!=ArcadeItems.HEAD&&loot[z]==0;
 }
 // Flood from each possible first move; entering a pocket with a visible
 // collectible is unsafe if there is nowhere to take the longer body.
 int space(int z,int body){
  if(!open(z))return 0;
  ++mark;int count=1;q[0]=z;seen[z]=mark;times[z]=1;
  for(int j=0;j<count&&count<Math.max(45,2*body+10);j++){
   int t=times[q[j]]+1;
   for(int v:grid.next[q[j]])if(future(v,t,body)&&seen[v]!=mark){seen[v]=mark;times[v]=t;q[count++]=v;}
  }
  return count;
 }
 // Estimate how much of a lane we actually control. A static flood thinks
 // a corner is safe even when the only exit is about to be cut off.
 final int[] arrival=new int[N],margin=new int[4],race=new int[4];
 void mapRivals(){
  Arrays.fill(arrival,10000);
  if(invincible)return;
  for(int group=0;group<3;group++){
   ++mark;int count=0;
   for(int v=0;v<N;v++){
    int tier=threats.arrivalTier(v);
    if(tier==0&&grid.features[v]!=ArcadeItems.HEAD)continue;
    int speed=tier==ArcadeThreats.PURPLE?0:tier==ArcadeThreats.PINK?1:2;
    if(group==speed){q[count++]=v;seen[v]=mark;times[v]=0;}
   }
   int period=(int)Math.round((group==0?132:group==1?103:73)*185.4/grid.motion.periodMs());
   for(int i=0;i<count;i++){
    int u=q[i],eta=times[u]+period;
    if(eta>1000)continue;
    for(int v:grid.next[u]){
     if(!open(v)||seen[v]==mark)continue;
     q[count++]=v;seen[v]=mark;times[v]=eta;
     arrival[v]=Math.min(arrival[v],eta);
    }
   }
  }
 }
 int territory(int start){
  if(!open(start))return 0;
  ++mark;int count=1;q[0]=start;seen[start]=mark;times[start]=1;
  int lead=(int)(90-grid.phase*80);
  for(int i=0;i<count;i++){
   int u=q[i],eta=times[u]+1;
   if(eta>7)continue;
   for(int v:grid.next[u]){
    if(!open(v)||seen[v]==mark||arrival[v]<eta*100+lead-18)continue;
    seen[v]=mark;q[count++]=v;times[v]=eta;
    if(count>=52)return count;
   }
  }
  return count;
 }
 // Count the space around each candidate. A bend towards our own
 // spine can be several turns from closing, even while the lane
 // immediately in front is clear. Prefer the wider side of that bend.
 void measureRoom(){
  Arrays.fill(room,0);
  Arrays.fill(clearance,0);
  if(invincible||grid.minBody<11)return;
  for(int v=0;v<N;v++){
   if(!open(v))continue;
   int width=0,arms=0;
   for(int d=0;d<4;d++){
    int u=v;
    for(int j=1;j<=5;j++){
     u=grid.next[u][d];
     if(!open(u))break;
     width++;
     if(j==3)arms++;
     if(j<=3){
      if(open(grid.next[u][(d+1)&3]))width++;
      if(open(grid.next[u][(d+3)&3]))width++;
     }
    }
   }
   room[v]=width+3*arms;
   if(arms<2)clearance[v]=185*(2-arms);
  }
 }
 // Working back from the interior identifies outer lanes whose only
 // way back passes through a rival's reach. A large flood along the
 // rim alone cannot distinguish them from an open approach.
 final int[] inward=new int[N];
 boolean routeInward;
 void mapInterior(){
  routeInward=!invincible&&!coasting&&grid.minBody>=11&&gold.head()<0
        &&!position.pursuing&&threats.count()>0;
  if(!routeInward)return;
  Arrays.fill(inward,15);
  int n=0;
  for(int v=0;v<N;v++){
   if(!open(v)||grid.edge(v)<5||room[v]<30||arrival[v]<=240)continue;
   q[n++]=v;inward[v]=0;
  }
  if(n==0){routeInward=false;return;}
  for(int i=0;i<n;i++){
   int u=q[i];
   if(inward[u]>=13)continue;
   for(int v:grid.next[u]){
    if(!open(v)||inward[v]!=15||arrival[v]<=160||grid.danger[v]>=5)continue;
    inward[v]=inward[u]+1;q[n++]=v;
   }
  }
  for(int v:grid.next[grid.at])if(open(v))inward[grid.at]=Math.min(inward[grid.at],1+inward[v]);
 }
 int rimCost(int from,int v,int h){
  if(!routeInward||h>8||grid.edge(v)>=7||grid.cells[v]==SELF)return 0;
  int distance=7-grid.edge(v);
  int delay=Math.max(0,inward[v]-Math.max(0,5-grid.edge(v)));
  int pressure=arrival[v]<(h+5)*100?3:arrival[v]<1000?2:1;
  int cost=distance*(pressure==3?130:pressure==2?79:31)+Math.min(5,delay)*pressure*64;
  if(from!=grid.at&&inward[v]>inward[from])cost+=90*pressure;
  if(grid.edge(v)==0&&pressure>=2)cost+=650;
  int x=Math.min(v%COL,COL-1-v%COL),y=Math.min(v/COL,ROW-1-v/COL);
  // A wide corridor can shrink by two exits in one step when our
  // body splits a corner. Bank towards the wider side before a rival
  // reaches the mouth, even if a bean is waiting near the wall.
  if(x<9&&y<8)cost+=(9-x)*(8-y)*(pressure==3?52:24);
  if(grid.edge(v)<3&&inward[v]>=9)cost+=730;
  if(inward[v]<inward[from]&&grid.edge(v)>grid.edge(from))cost/=3;
  return cost*(9-h)/8;
 }
 // A flood counts the open tiles inside our own spiral even if a
 // single turn will close its mouth. Measure the arc of the fresh,
 // continuous trail around each possible next tile before committing.
 final int[] coil=new int[4],exposure=new int[4];
 int sweep(int pivot){
  int u=grid.at,x=u%COL-pivot%COL,y=u/COL-pivot/COL;
  double arc=0,peak=0;
  for(int i=0;i<grid.minBody-2&&grid.steps-i>0;i++){
   int last=-1;
   for(int v:grid.next[u])if(v>=0&&grid.trail[v]==grid.steps-i&&grid.cells[v]==SELF
       &&grid.features[v]!=ArcadeItems.SPIKE){last=v;break;}
   if(last<0||last==pivot)break;
   int dx=last%COL-pivot%COL,dy=last/COL-pivot/COL;
   arc+=Math.atan2(x*dy-y*dx,x*dx+y*dy);
   peak=Math.max(peak,Math.abs(arc));
   x=dx;y=dy;u=last;
  }
  return (int)Math.round(Math.toDegrees(peak));
 }
 // Keep a second turn available as our body folds back alongside us.
 // Count the segments that will still occupy this neighborhood when a
 // candidate reaches it, including the route being simulated.
 int crowd(int v,int when,int size,int p){
  int packed=0;
  for(int j=0;j<nearCount[v];j++){
   int z=nearBody[v*24+j],age=grid.steps-grid.trail[z];
   if(grid.trail[z]>0&&age>=0&&age+when<size)packed++;
  }
  for(int n=0;p>=0&&n<10;n++,p=parent[p])if(distance(v,at[p])<=3)packed++;
  return packed;
 }
 final int[] nearCount=new int[N],nearBody=new int[24*N];
 boolean roomToTurn;
 void neighborhood(){
  roomToTurn=false;
  if(invincible||grid.minBody<12||position.pursuing||gold.head()>=0||grid.motion.covered)return;
  for(int z=0;z<N;z++)if((threats.arrivalTier(z)!=0||grid.features[z]==ArcadeItems.HEAD)
      &&distance(z,grid.at)<=4)return;
  roomToTurn=true;
  Arrays.fill(nearCount,0);
  for(int z=0;z<N;z++)if(grid.cells[z]==SELF&&grid.trail[z]>0&&grid.steps-grid.trail[z]<grid.minBody){
   for(int y=-3;y<=3;y++)for(int x=Math.abs(y)-3;x<=3-Math.abs(y);x++){
    if(x==0&&y==0)continue;
    int v=id(z%COL+x,z/COL+y);
    if(v>=0)nearBody[v*24+nearCount[v]++]=z;
   }
  }
 }
 // Break out of a crowded quarter early. At the rim the last
 // apparent turn can disappear if a second enemy approaches from
 // the other side. Count how many different ways we can clear a
 // 3-cell radius, including bends, before the nearest rival arrives.
 final int[] buffer=new int[N];
 long crowdedUntil;
 void refuge(long now){
  if(grid.them>=12||threats.count()>=2)crowdedUntil=now+1800;
  Arrays.fill(buffer,0);
  if(now-start<33600||now>crowdedUntil||invincible)return;
  boolean hunting=gold.head()>=0;
  for(int v=0;v<N;v++){
   if(!open(v))continue;
   int lanes=0,wide=0;
   for(int d=0;d<4;d++){
    int p=grid.next[v][d];
    if(!open(p)||arrival[p]<195)continue;
    int width=0;
    for(int j=0;j<4;j++){
     if(j==(d^2))continue;
     int w=grid.next[p][j];
     if(open(w)&&arrival[w]>275&&open(grid.next[w][j]))width++;
    }
    if(width>0)lanes++;
    if(width>=2)wide++;
   }
   int wall=Math.max(0,5-grid.edge(v));
   int cut=arrival[v]<=300?1250:arrival[v]<=460?650:arrival[v]<=630?285:0;
   int escape=Math.max(0,3-lanes)*370+Math.max(0,2-wide)*175;
   // A yellow interception can deliberately run along a wall. Keep
   // the exit check there when another rival could close the gap.
   buffer[v]=hunting?(lanes<2?escape+cut:0):wall*wall*48+cut+escape;
  }
 }
 // An empty corner can contain dozens of reachable cells but no
 // clean way back out. Compare the far end of each reachable region
 // before a second snake can claim the mouth. Do not require a turn
 // into danger just because an alternative has more interior tiles.
 final int[] exits=new int[4];
 int interiorExits(int d){
  int first=grid.next[grid.at][d];
  if(d==(grid.dir^2)||!open(first)||grid.danger[first]>=5
     ||arrival[first]<185||threats.penalty(first,1)>=950)return 0;
  ++mark;int count=1,inner=0;
  q[0]=first;seen[first]=mark;times[first]=1;
  for(int i=0;i<count;i++){
   int u=q[i],step=times[u];
   if(step>=4&&room[u]>=35&&grid.edge(u)>=5&&reach[u]>=3&&arrival[u]>(step+2)*100){
    inner++;
    if(inner>=24)return inner;
   }
   if(step>=9)continue;
   for(int v:grid.next[u]){
    if(!open(v)||seen[v]==mark||arrival[v]<(step+2)*100||
       step<=3&&threats.penalty(v,step+1)>=1150)continue;
    q[count++]=v;seen[v]=mark;times[v]=step+1;
   }
  }
  return inner;
 }
 void compareInterior(){
  Arrays.fill(exits,0);
  if(invincible||coasting||grid.minBody<12||grid.edge(grid.at)>9
      ||threats.count()==0||gold.head()>=0)return;
  int best=0;
  for(int d=0;d<4;d++){
   exits[d]=interiorExits(d);
   if(margin[d]>=14&&race[d]<1100)best=Math.max(exits[d],best);
  }
  if(best<7)return;
  for(int d=0;d<4;d++){
   int v=grid.next[grid.at][d];
   if(!open(v)||exits[d]>=best||d==(grid.dir^2))continue;
   int gap=best-exits[d];
   race[d]+=gap*(exits[d]<5?230:105);
   if(exits[d]==0&&gap>=10&&grid.edge(v)<6)
    exposure[d]=Math.max(exposure[d],2100);
  }
 }
 void compareRoutes(){
  Arrays.fill(coil,0);Arrays.fill(exposure,0);
  if(invincible)return;
  for(int d=0;d<4;d++){
   int v=grid.next[grid.at][d];
   if(d==(grid.dir^2)||!open(v))continue;
   if(grid.minBody>=16)coil[d]=sweep(v);
  }
  for(int d=0;d<4;d++){
   if(d==(grid.dir^2)||!open(grid.next[grid.at][d]))continue;
   int arc=coil[d],forward=grid.next[grid.at][d],beyond=grid.next[forward][d];
   // A steering input takes roughly one cell to appear. Avoid an
   // approach whose only safe outcome depends on turning at the last
   // possible instant in front of a fast crossing.
   boolean late=beyond>=0&&arrival[beyond]>0&&arrival[beyond]<=285&&
       (threats.penalty(beyond,2)>=750||arrival[beyond]<=215);
   boolean pinned=grid.edge(forward)<=2&&grid.edge(forward)<grid.edge(grid.at)
       &&inward[forward]>=8&&routeInward;
   for(int a=0;a<4;a++){
    int v=grid.next[grid.at][a];
    if(a==d||margin[a]<9||threats.penalty(v,1)>=950||grid.danger[v]>=5||reach[v]<2)continue;
    if(late&&margin[a]>=12&&arrival[v]>340&&open(grid.next[v][a])&&arrival[grid.next[v][a]]>300)
     exposure[d]=Math.max(exposure[d],1950);
    if(pinned&&margin[a]>=15&&inward[v]<inward[forward]&&grid.edge(v)>grid.edge(forward))
     exposure[d]=Math.max(exposure[d],2650);
    // Once most of a U is behind us, a fast head can seal the mouth
    // while the center still looks reachable. Unwind a quarter turn
    // early if the opposite side is wider and not contested.
    if(arc>=225&&arc-coil[a]>=120&&margin[a]>=Math.max(18,margin[d]+6)
        &&arrival[forward]<850&&arrival[v]>360&&reach[v]>=3&&grid.edge(v)>=3)
     exposure[d]=Math.max(exposure[d],2350);
    if(arc>=295&&arc-coil[a]>=45&&margin[a]>=Math.min(20,margin[d]/2)){
     exposure[d]=Math.max(exposure[d],Math.min(8600,2450+(arc-295)*88));
    }
    if(margin[d]<=5&&margin[a]>=Math.max(10,margin[d]+6)&&grid.minBody>=10)
     exposure[d]=Math.max(exposure[d],7950);
   }
  }
 }
 void compareExits(){
  mapRivals();
  int best=0;
  for(int d=0;d<4;d++){
   int u=grid.next[grid.at][d];
   margin[d]=d==(grid.dir^2)?0:territory(u);
   if(u>=0&&threats.penalty(u,1)<1200)best=Math.max(best,margin[d]);
  }
  for(int d=0;d<4;d++){
   int cells=margin[d],gain=best-cells;
   race[d]=0;
   if(invincible||gain<3||cells>=36)continue;
   // Leave a closing lane while a turn into open ground is still legal.
   race[d]=Math.min(gain,16)*(cells<4?920:cells<9?450:cells<15?210:cells<20?95:cells<27?52:18);
  }
 }
 String intent="Reading The Board";
 int clashes;
 String directionLabel(int chosen,int original){
  if(chosen<0||chosen!=original||race[original]>1800)return "Finding An Exit";
  int v=grid.at;
  for(int i=1;i<=Math.min(depth,8);i++){
   v=grid.next[v][route[i]];
   if(v<0)break;
   if(gold.score(v,route[i],i,grid.minBody)>0)return "Intercepting Yellow Snake";
   if(i==2&&reaction.value(chosen,route[i],i)>850)return "Covering Yellow’s Turn";
   if(position.separate(v,route[i],i)>0)return "Leaving Yellow In A Rival’s Path";
   if(!position.yielding()&&intercept.value(v,route[i],i)>0)return "Closing The Yellow Lane";
   if(!position.yielding()&&lane.value(v,route[i],i)>0)return "Setting Up A Wall Intercept";
   if(!position.yielding()&&i<=3&&gold.pressure(v,route[i],i)>0)return "Lining Up With Yellow";
   if(position.corridor(v,route[i],i)>400)return "Leaving Yellow In A Rival’s Path";
   if(position.waiting&&position.value(v,route[i],i)>300)return "Preparing For Yellow";
   if(!position.yielding()&&position.pursuing&&position.value(v,route[i],i)>800)return "Moving Ahead Of Yellow";
   if(invincible&&grid.cells[v]==BLOCK)return "Star Active · Chasing Rivals";
   if(loot[v]==ArcadeLoot.STAR)return "Heading For A Star";
   if(loot[v]==ArcadeLoot.BOMB)return "Heading For A Bomb";
   if(trackingBomb&&ArcadeOrb.contains(bomb[i],v))return "Heading For A Bomb";
   if(grid.cells[v]==DIAMOND)return "Chasing A Diamond";
   if(grid.cells[v]==BEAN)return "Collecting Beans";
   if(threats.intercept(v,i)>0)return "Cutting Off A Rival";
  }
  return invincible?"Star Active":"Moving To Open Space";
 }
 // Stay on a clear line toward food when successive observations
 // disagree about the last bend of a long route. Every tile is still
 // rescored for the current board. A close threat cancels this bias.
 int drive=-1,carry=-1,lastObserved=-1;
 long observedAt;
 void lineUp(ArcadeGrid b,long t){
  drive=carry=-1;
  boolean sequential=lastObserved>=0&&t>observedAt&&t-observedAt<=270&&b.next[lastObserved][b.dir]==b.at;
  lastObserved=b.at;observedAt=t;
  if(invincible||coasting||position.pursuing||position.waiting||gold.head()>=0
     ||b.minBody>=39||b.motion.covered||b.turn>=0||b.motion.periodMs()<163)return;
  if(sequential&&depth>=2&&route[1]==b.dir&&route[2]>=0&&route[2]<4){
   int d=route[2],u=b.next[b.at][d];
   if(open(u)&&b.edge(u)>=2&&margin[d]>=14&&arrival[u]>600&&b.risk[u]==0
      &&reach[u]>=3&&target[u]>0&&threats.penalty(u,1)<450)carry=d;
  }
  int v=b.at,d=b.dir;
  if(margin[d]<15||race[d]>500)return;
  for(int k=1;k<=6;k++){
   v=b.next[v][d];
   if(!open(v)||b.edge(v)<2||b.cells[v]==SPEED||b.risk[v]>0||b.danger[v]>0
      ||arrival[v]<(k+2)*100||threats.penalty(v,k)>=500||target[v]<=0)return;
   if(k>=4&&reach[v]>=3){drive=d;return;}
  }
 }
 void goals(long t){
  int foes=grid.them;
  Arrays.fill(val,0);Arrays.fill(target,0);
  int n=0;
  for(int z=0;z<N;z++){
   int kind=grid.cells[z];
   if(kind==BLOCK){
    if(invincible&&!coasting&&grid.edge(z)>=4)
     val[z]=(grid.features[z]==ArcadeItems.HEAD||threats.tier(z)!=0)?5100:1850;
   }
   if(!open(z)){reach[z]=kind==SELF?2:0;continue;}
   if(kind==BEAN)val[z]=grid.features[z]==ArcadeItems.BEAN||grid.foodAge[z]>=2?1290:880;
   if(kind==DIAMOND)val[z]=grid.features[z]==ArcadeItems.DIAMOND?9300:3650;
   if(kind==BEAN&&grid.minBody<32)val[z]+=grid.minBody<13?3950:grid.minBody<18?1900:920;
   // Long-lived food on a clear lane is worth moving toward before
   // rivals reach it. Apply this only to a repeatedly verified bean.
   if(kind==BEAN&&grid.features[z]==ArcadeItems.BEAN&&grid.foodAge[z]>=12
      &&grid.minBody<37&&grid.danger[z]==0&&grid.risk[z]==0)
    val[z]+=Math.min(3400,(grid.foodAge[z]-10)*150);
   if(loot[z]==ArcadeLoot.STAR)val[z]=foes>15?10300:foes>5?7050:2520;
   if(loot[z]==ArcadeLoot.BOMB)val[z]=foes>28?11700:foes>12?7600:foes>3?2350:420;
   // Keep a clean head-on approach to a yellow rival when possible.
   // A bomb would remove it before we reach the interception.
   if(gold.head()>=0&&grid.minBody>=14&&!invincible){
    if(loot[z]==ArcadeLoot.BOMB)val[z]=0;
    if(loot[z]==ArcadeLoot.STAR)val[z]=Math.min(val[z],700);
   }
   if(loot[z]==ArcadeLoot.TROPHY)val[z]=invincible&&!coasting?11200:0;
   if((coasting||position.pursuing)&&(kind==BEAN||kind==DIAMOND))val[z]/=6;
   if(t-pickedStar<=1600&&loot[z]==ArcadeLoot.STAR||t-pickedBomb<=1600&&loot[z]==ArcadeLoot.BOMB)val[z]=0;
   if(trackingBomb&&(loot[z]==ArcadeLoot.BOMB||ArcadeOrb.contains(bomb[0],z)))val[z]=0;
   if(val[z]>0&&(kind!=DIAMOND||gem.current()<0))rows[n++]=z;
   int exits=0;
   for(int k:grid.next[z])if(open(k))exits++;
   reach[z]=exits;
  }
  // Use the reachable crossing, rather than steering toward a square
  // the diamond is expected to leave before we get there.
  if(gem.current()>=0&&diamond[1]>=0&&!coasting&&!position.pursuing){
   int eta=Math.max(1,Math.min(H,distance(grid.at,gem.current())));
   int predicted=diamond[eta];
   if(!open(predicted))predicted=gem.current();
   if(open(predicted)&&val[predicted]==0)rows[n++]=predicted;
   else if(open(predicted)&&grid.cells[predicted]==DIAMOND)rows[n++]=predicted;
  }
  int goal=-1;
  if(trackingBomb){
   int predicted=bomb[Math.max(1,Math.min(H,distance(grid.at,bomb[0])))];
   for(int k=0;k<4;k++){
    int v=predicted+(k&1)+COL*(k>>1);
    if(open(v)&&grid.danger[v]<5&&(goal<0||distance(grid.at,v)<distance(grid.at,goal)))goal=v;
   }
   if(goal>=0){
    int i=0;
    while(i<n&&rows[i]!=goal)i++;
    if(i==n)rows[n++]=goal;
   }
  }
  // Discount remote rewards across obstacles using actual traversable paths.
  for(int j=0;j<n;j++){
   int start=rows[j];
   ++mark;int size=1;q[0]=start;seen[start]=mark;times[start]=0;
   int base=(val[start]==0||grid.cells[start]==DIAMOND&&val[start]>=7000)?8100:val[start]>=6800?10600:val[start]>=4000?5800:val[start]>=2000?4900:3900;
   if(start==goal)base=12500;
   for(int i=0;i<size;i++){
    int z=q[i],cost=times[z];
    target[z]=Math.max(target[z],base-cost*(base>6800?185:105));
    if(cost>=48)continue;
    for(int v:grid.next[z])if(open(v)&&seen[v]!=mark){
     times[v]=cost+1;seen[v]=mark;q[size++]=v;
    }
   }
  }
 }
 // A remote goal can stay outside a 13-turn route indefinitely when
 // corner and crowd costs swamp the difference in final distance. Reward
 // actual progress on the traversable path, up to the first pickup only.
 // Retreating from the same target carries the opposite cost.
 int approach(int from,int to,int h){
  if(h>10||grid.minBody>=43||invincible||coasting||position.waiting
     ||gold.head()>=0||position.pursuing||target[to]<=0||grid.cells[to]==SELF)return 0;
  int base=target[from];
  if(from==grid.at){
   base=0;
   for(int v:grid.next[from])if(open(v))base=Math.max(base,target[v]-105);
  }
  if(base<=0)return 0;
  int gain=Math.max(-165,Math.min(165,target[to]-base));
  if(gain>0&&(grid.danger[to]>=5||threats.penalty(to,h)>=700))return 0;
  return (grid.minBody<26?3:2)*gain;
 }
 boolean visited(int parentNode,int z,int n){
  for(int j=parentNode;j>=0&&n-->0;j=parent[j])if(at[j]==z)return true;
  return false;
 }
 int escapes(int node,int body){
  ++mark;int z=at[node],count=1;q[0]=z;
  int size=Math.max(body,grid.minBody);times[z]=depth;
  int limit=Math.min(146,Math.max(52,size*2+8));
  for(int j=node;j>=0&&body-->0;j=parent[j])seen[at[j]]=mark;
  for(int j=0;j<count&&count<limit;j++)
   for(int v:grid.next[q[j]])if(future(v,times[q[j]]+1,size)&&seen[v]!=mark){
    seen[v]=mark;times[v]=times[q[j]]+1;q[count++]=v;
   }
  return count;
 }
 // When turning at the last instant, the other head can already be
 // leaving the cell. A body segment remains there for several frames.
 // Require both lateral exits to be closed for a new turn into the tip.
 boolean permitContact(ArcadeGrid g){
  int y=gold.head(),d=gold.dir();
  if(y<0||d<0||!gold.allow(y)||g.motion.covered)return false;
  if(g.dir==(d^2))return true;
  for(int side=1;side<=3;side+=2){
   int v=g.next[y][(d+side)&3];
   if(v>=0&&g.features[v]!=ArcadeItems.SPIKE&&
     !(g.cells[v]==SELF&&g.trail[v]>0&&g.steps-g.trail[v]+3<g.minBody))return false;
  }
  return true;
 }
 int decide(ArcadeGrid g,int[] px,long t){
  grid=g;
  Arrays.fill(exitRank,Double.NEGATIVE_INFINITY);
  int taken=loot[g.at];
  if(taken==ArcadeLoot.STAR&&(pickedStar==0||t-pickedStar>1600)){starUntil=t+8100;pickedStar=t;}
  if(taken==ArcadeLoot.BOMB&&t-pickedBomb>1600){pickedBomb=t;}
  ArcadeLoot.analyze(px,loot);
  orb.recoverFlash(g,loot,t,gold.head()>=0);
  for(int i=0;i<N;i++){
   if(loot[i]!=ArcadeLoot.STAR){starSeen[i]=0;continue;}
   if(++starSeen[i]<2)loot[i]=ArcadeLoot.NONE;
  }
  // Only attack through enemy segments when the observed player has
  // actually changed color after passing a star.
  int head=px[ay(g.at)*W+ax(g.at)];
  if(t<confirmedUntil&&t>=starUntil)starUntil=t+1000;
  starState(g,t,head);
  if(invincible)for(int z=0;z<N;z++)
   if(g.trail[z]>0&&g.steps-g.trail[z]<g.minBody)g.cells[z]=SELF;
  for(int z=0;z<N;z++){
   int feature=loot[z];
   if(invincible&&g.cells[z]==SELF){loot[z]=0;continue;}
   if(feature==ArcadeLoot.BODY){g.cells[z]=BLOCK;continue;}
   if(g.cells[z]==SELF||g.features[z]==ArcadeItems.SPIKE)continue;
   if(feature==ArcadeLoot.STAR||feature==ArcadeLoot.BOMB)g.cells[z]=SPEED;
   if(feature==ArcadeLoot.TROPHY)g.cells[z]=BLOCK;
  }
  starFlash(g,px,t);
  gold.update(g,loot,t,invincible);
  // At a bend the visible head can lose its connected neck for a
  // frame. Never award food for a solid yellow segment. Do this after
  // tracking so a partial leading edge can still inform the intercept.
  if(!invincible)for(int i=0;i<N;i++){
   if(g.cells[i]==BEAN&&loot[i]==0&&g.features[i]==ArcadeItems.NONE&&ArcadeLoot.yellowFill(px,i))
    g.cells[i]=BLOCK;
  }
  if(permitContact(g))g.cells[gold.head()]=OPEN;
  if(gold.advanceTile()>=0)g.cells[gold.advanceTile()]=BLOCK;
  threats.update(g,px,t);
  position.update(this,t);
  reaction.update(this,t);
  intercept.update(this);
  int rival=gold.head();
  if(rival>=0&&gold.allow(rival)&&g.cells[rival]==OPEN){
   int d=gold.dir()^2;
   if(d!=(g.dir^2)&&g.next[g.at][d]==rival&&gold.score(rival,d,1,g.minBody)>0
       &&threats.penalty(rival,1)<1000&&!invincible){
    duels++;intent="Intercepting Yellow Snake";depth=1;route[1]=d;
    if(d!=g.dir)prevTurn=t;
    return d;
   }
  }
  int wallTurn=lane.update(this,t);
  if(wallTurn>=0){
   depth=1;route[1]=wallTurn;intent="Closing The Yellow Lane";
   if((wallTurn&1)!=(gold.dir()&1)){
    depth=2;route[2]=gold.dir()^2;
   }
   if(wallTurn!=g.dir)prevTurn=t;
   return wallTurn;
  }
  // The star's flash can hide the first turn and make a free lane
  // look occupied. Continue across it when there is demonstrably space.
  if(pickedStar>0&&t-pickedStar<640&&g.edge(g.at)<=2&&g.dir>=0){
   int open=0,p=g.at;
   for(int k=0;k<4;k++){
    p=g.next[p][g.dir];
    if(p<0||!g.safe(p)||g.features[p]==ArcadeItems.SPIKE||g.features[p]==ArcadeItems.HEAD
       ||g.cells[p]==SPEED||loot[p]!=0||!invincible&&threats.penalty(p,k+1)>1500)break;
    open++;
   }
   if(open>=3){
    depth=open;
    for(int i=1;i<=open;i++)route[i]=g.dir;
    intent="Clearing The Star Pickup";
    return g.dir;
   }
  }
  int cross=ArcadeCutoff.choose(this);
  if(cross>=0){
   cutoff.begin(this,cross,t);
   depth=3;route[1]=route[2]=route[3]=cross;
   intent="Crossing Ahead Of A Rival";prevTurn=t;
   return cross;
  }
  if(start<0)start=t;
  gem.update(g,t);
  stagingGem=t-start>=26700&&t-start<30000&&gem.current()<0&&!invincible;
  orb.update(loot,t);
  trackingBomb=orb.active()&&!invincible&&!coasting&&!position.pursuing&&gold.head()<0
      &&g.them>=6&&t-pickedBomb>1700;
  if(trackingBomb){
   double lead=Math.max(.10,Math.min(1.15,1.0-g.phase));
   bomb[0]=orb.predict(0);
   for(int eta=1;eta<=H;eta++)bomb[eta]=orb.predict((eta+lead)*g.motion.periodMs());
  }
  boolean glint=trackingBomb&&ArcadeOrb.contains(bomb[0],gem.current());
  for(int eta=1;eta<=H;eta++)diamond[eta]=glint?-1:gem.target(eta);
  goals(t);
  compareExits();
  measureRoom();
  mapInterior();
  compareRoutes();
  compareInterior();
  reserve.compare(this);
  chase.compare(this);
  reserve.unwind(this,t);
  crossingPlan.compare(this);
  if(gold.head()>=0)for(int d=0;d<4;d++)exposure[d]=Math.max(exposure[d],ArcadeFlank.risk(this,d));
  reaction.compare(this);
  refuge(t);
  neighborhood();
  lineUp(g,t);
  int clearanceBonus=cutoff.preference(this,t);
  // When parallel with a wall-bound yellow, rank the straight lane
  // using the available acceleration before assuming a walking pace.
  boolean sprint=g.hunt==this&&ArcadeDash.wallLane(g,t)>=0;
  int shore=routeInward&&g.edge(g.at)<=3&&inward[g.at]>=10&&margin[g.dir]<15?-1:edge.attempt(this,t);
  if(shore>=0){
   if(shore!=g.dir)prevTurn=t;
   intent="Collecting A Wall Bean";
   return shore;
  }
  // A straight, winning clash can prevent a forced turn into the wall.
  // No blind continuation while contact has temporarily stopped movement.
  if(!invincible&&gold.head()<0&&threats.favorableClash(g,
          Math.max(Math.max(margin[0],margin[1]),Math.max(margin[2],margin[3]))<10)){
   intent="Meeting A Smaller Rival";
   depth=1;route[1]=g.dir;clashes++;
   return g.dir;
  }
  int body=Math.max(5,Math.max(g.length,g.minBody));
  int[] openSpace=new int[4];
  for(int d=0;d<4;d++)openSpace[d]=space(g.next[g.at][d],body);
  int[] prev=a,out=b;
  int n=1,alloc=1;
  // Reserve a slot for each initial direction so distant hazards do not
  // become inescapable when a tempting pickup dominates the first levels.
  prev[0]=0;at[0]=g.at;via[0]=g.dir;len[0]=body;parent[0]=-1;value[0]=rank[0]=0;
  int best=0;depth=0;
  for(int h=1;h<=H;h++){
   int used=0,start=alloc;
   Arrays.fill(conflicts,0);
   Arrays.fill(alternative,0);
   for(int k=0;k<n;k++){
    int p=prev[k],u=at[p];
    for(int j=0;j<3;j++){
     int d=(via[p]+(j==2?3:j))&3;
     int v=g.next[u][d];
     int physical=len[p]+((picked[p]&4)>0?gold.cost():0);
     if(!future(v,h,physical)||visited(p,v,physical))continue;
     if(h==1&&openSpace[d]<2)continue;
     int kind=g.cells[v],bonus=val[v];
     int flag=loot[v]==ArcadeLoot.STAR?1:loot[v]==ArcadeLoot.BOMB?2:loot[v]==ArcadeLoot.TROPHY?4:0;
     if(gem.current()>=0&&kind==DIAMOND)bonus=0;
     if(v==diamond[h]&&(kind==OPEN||kind==DIAMOND)&&loot[v]==0&&!coasting&&!position.pursuing){
      kind=DIAMOND;flag=8;bonus=9400;
     }
     if(trackingBomb&&ArcadeOrb.contains(bomb[h],v)&&kind!=SELF&&
        (loot[v]==0||loot[v]==ArcadeLoot.BOMB)&&g.danger[v]<5){
      flag=2;bonus=g.them>=25?17400:g.them>=12?13000:6900;
     }
     if(bonus>0&&(visited(p,v,H+1)||(picked[p]&flag)!=0))bonus=0;
     int nextLength=len[p]+(bonus==0||flag==2?0:kind==DIAMOND?5:kind==BEAN?1:0);
     int duel=(picked[p]&4)==0?gold.score(v,d,h,len[p]):0;
     if(gold.allow(v)&&duel<=0)continue;
     if(duel>0){flag|=4;nextLength-=gold.cost();}
     double score=duel;
     if(h==1&&d==g.dir&&duel==0)score+=clearanceBonus;
     if(sprint&&h<=4&&duel==0&&d==g.dir&&v==g.at+h*(DX[d]+COL*DY[d]))
      score+=5700;
     if(stagingGem&&duel==0&&h<=9){
      int before=distance(u,id(14,12)),after=distance(v,id(14,12));
      score+=(Math.max(4,before)-Math.max(4,after))*385;
     }
     if(duel==0&&!collected[p]){
      score+=approach(u,v,h);
      if(h==1&&d==carry)score+=540;
      if(h<=4&&d==drive&&d==via[p]&&target[v]>0&&arrival[v]>(h+2)*100)
       score+=h==1?400:155;
     }
     if(duel==0){
      score-=rimCost(u,v,h);
      if(h<=9)score-=buffer[v]*(10-h)/9;
     }
     if(duel==0&&(picked[p]&7)==0&&!invincible)score+=position.corridor(v,d,h);
     // A pickup obscures the head for several moves. Don't plan
     // an immediate reversal into the path of a pursuer behind us.
     if(h<=7&&!invincible&&duel==0&&d!=via[p]&&arrival[v]<100*(h+4)){
      int previous=p;
      for(int behind=0;behind<3&&previous>=0;behind++,previous=parent[previous]){
       int z=at[previous];
       if(g.cells[z]==BEAN||g.cells[z]==DIAMOND){
        score-=d==(via[previous]^2)?4300:960;break;
       }
      }
     }
     if(h<=8&&roomToTurn&&duel==0){
      int count=crowd(v,h,body,p);
      if(count>=5)score-=(count-4)*(count-4)*(g.edge(v)<=3?145:78);
     }
     if(kind==SELF)score-=145;
     if(duel==0&&!invincible&&body>=14&&kind!=SELF){
      double factor=position.pursuing?.15:body>=30?1.0:body>=20?.70:.45;
      score-=factor*(Math.max(0,40-room[v])*12+clearance[v]);
     }
     // Score a projected interception only while the whole path still
     // matches. A branch sharing its first move can turn away at step two.
     int first=h==1?d:firstExit[p];
     if(h<=2&&duel==0&&!invincible&&(picked[p]&7)==0)
      score+=reaction.value(first,d,h);
     // A yellow may turn out before reaching a projected rendezvous.
     // Discount only speculative contacts. Keep a verified direct clash.
     if(h==1&&duel>0&&d!=g.dir&&reaction.ready&&!gold.allow(v)&&gold.advanceTile()<0&&
        reaction.next[gold.dir()]<.32)score-=duel*.64;
     boolean matches=duel==0&&(picked[p]&7)==0&&!invincible&&!position.yielding()&&(h==1||aligned[p])
        &&intercept.direction(first,h)==d;
     int pending=matches?intercept.value(g.next[g.at][first],first,1):0;
     if(matches&&intercept.direction(first,h+1)<0){score+=pending;pending=0;}
     if(duel==0&&(picked[p]&7)==0&&!invincible)
      score+=position.yielding()?position.separate(v,d,h):
       Math.max(position.value(v,d,h),Math.max(gold.pressure(v,d,h),lane.value(v,d,h)));
     if(!invincible){
      int danger=threats.penalty(v,h);
      if(duel<=0&&body>=12&&h<=6&&arrival[v]<(h+2)*100){
       // A fast head can seal a corner in two moves even when its
       // direction is ambiguous. Prefer a path it cannot reach first.
       int lead=Math.max(0,100*(h+2)-arrival[v]);
       score-=Math.min(880,lead*3)*(h<=3?1:.5);
      }
      score-=Math.min(22000,danger)*(h<3?1:h<=5?.67:.26);
      if(h==1&&duel<=0)score-=race[d]+exposure[d];
      if(h<=6&&duel<=0&&g.edge(v)<4&&arrival[v]<(h+4)*100){
       int proximity=Math.max(0,Math.min(4,h+4-arrival[v]/100));
       score-=proximity*(4-g.edge(v))*46;
      }
      if(h<=4)score-=Math.min(2900,(g.risk[v]*15+g.crossing[v]*19+g.danger[v]*12))/h;
      if(h==1&&g.danger[v]>=5)score-=1750;
      if(h<=5&&danger<750)score+=threats.intercept(v,h)*(body>9?1.75:1.1);
     }
     // Tight reversals leave little time for the controller if growth
     // text covers the eyes. Prefer a wider bend even when a bean is close.
     if(d!=via[p]&&parent[p]>=0&&via[p]!=via[parent[p]])score-=120;
     // End a run of covered tiles with room for a delayed D-pad turn.
     // Going straight into our own trail can leave less than one frame
     // of margin when an earlier pickup hid the pivot.
     if(h<=6&&duel==0&&!invincible){
      int ahead=g.next[v][d];
      if(ahead<0||g.cells[ahead]==SELF&&!future(ahead,h+1,Math.max(body,len[p]))||visited(p,ahead,len[p])){
       int branch=p;
       for(int back=1;branch>=0&&back<=4;back++,branch=parent[branch]){
        int u0=at[branch];
        if(g.cells[u0]==BEAN||g.cells[u0]==DIAMOND||g.cells[u0]==SPEED||loot[u0]!=0){
         score-=back>2?430:1700;break;
        }
       }
       if(ahead>=0&&g.cells[ahead]==SELF)score-=310;
      }
     }
     if(h<=3&&g.edge(v)==0){
      if(bonus>0)score-=76;
      if(d!=via[p])score-=85;
     }
     // A score popup can hide the eyes for two turns. Approach edge
     // rewards parallel to the wall instead of planning a blind turn.
     if(g.safe(v)&&g.next[v][d]<0&&bonus>0)score-=2400;
     if(h<=3&&g.edge(v)==0&&g.next[v][d]<0&&!invincible&&duel==0)score-=gold.head()<0?1650:160;
     if((v%COL==0||v%COL==28)&&(v/COL==0||v/COL==24))score-=arrival[v]<1000?990:325;
     if(g.edge(v)==1&&bonus>0&&g.next[v][d]>=0&&g.edge(g.next[v][d])==0)score-=85;
     if(h==1){
      // A power-up may disappear into the head of an incoming snake.
      // Count it once and avoid being boxed in at the rendezvous.
      int adjacent=0;
      for(int side:g.next[v])if(side>=0&&(g.cells[side]==BLOCK||g.cells[side]==WALL))adjacent++;
      if(!invincible&&g.danger[v]>0&&adjacent>1)score-=4000;
      if(!invincible&&g.danger[v]>=5&&d!=g.dir)score-=1700;
      if(openSpace[d]<nextLength+2)score-=56000;
      else if(openSpace[d]<nextLength*2+3)score-=5600;
      if(d!=g.dir&&t-prevTurn<240)score-=122;
      if(g.safe(g.next[u][g.dir])&&d!=g.dir&&g.danger[v]>0&&g.danger[g.next[u][g.dir]]==0)score-=310;
     }
     if(kind==SPEED&&loot[v]==0&&flag!=2)score-=g.features[v]==ArcadeItems.SPEED?7400:1650;
     if(!invincible&&loot[v]==ArcadeLoot.BOMB&&gold.head()>=0&&body>=14)score-=980;
     if(h<5&&v>=0&&g.edge(v)<=1&&g.danger[v]>0)score-=500;
     if(reach[v]<2)score-=5600;
     if(reach[v]==2)score-=46;
     if(g.edge(v)==0)score-=20;
     if(!invincible){
      // Open routes in two axes are particularly important once the
      // snake is longer than the narrowest dimension of a corner.
      int mx=Math.min(v%COL,COL-1-v%COL),my=Math.min(v/COL,ROW-1-v/COL);
      if(duel<=0&&g.edge(v)<5){
       score-=(5-g.edge(v))*24;
       if(mx<8&&my<8)score-=(8-mx)*(8-my)*(arrival[v]<1000?(body>=12?33:9):3);
      }
      if(h<=5&&arrival[v]<100*(h+3)&&duel<=0&&body>10&&reach[v]<=2)score-=420;
     }
     if(body>=16&&g.edge(v)<=1&&!invincible)score-=23;
     if(h<=4&&g.edge(v)<=1&&reach[v]<3&&!invincible)score-=74;
     if(d!=via[p])score-=18;
     if(body<23&&!invincible&&g.them<32&&!position.pursuing&&h<=7&&kind==OPEN
       &&d==g.dir&&d==via[p]&&g.edge(v)>1&&g.danger[v]==0&&g.risk[v]==0&&target[v]>0)
      score+=26;
     // A flash at the far boundary can conceal the last possible turn.
     // Bank inward before arriving there during a star, even mid-chase.
     if(invincible&&g.edge(v)<5){
      score-=(5-g.edge(v))*670;
      if(kind==BLOCK&&g.edge(v)<4)score-=2450;
      if(g.next[v][d]<0)score-=8100;
     }
     // A takedown obscures the eyes. Keep a runway after contact
     // instead of chaining tight turns underneath score text.
     if(invincible&&d!=via[p]&&h<=6){
      int u0=p;
      for(int gap=0;gap<3&&u0>0;gap++,u0=parent[u0]){
       if(g.cells[at[u0]]==BLOCK){score-=(3-gap)*510;break;}
      }
     }
     if(coasting){
      if(d!=via[p]&&h<=4)score-=340;
      if(g.edge(v)<5)score-=(5-g.edge(v))*135;
      if(kind==BLOCK||kind==SPEED||g.danger[v]>=5)score-=580;
      if(h<=4&&reach[v]<3)score-=310;
     }
     if(g.trail[v]>0&&g.steps-g.trail[v]<body+12)score-=38;
     if(bonus>0)score+=bonus;
     int node=alloc++;
     picked[node]=picked[p]|flag;
     parent[node]=p;at[node]=v;via[node]=d;len[node]=nextLength;
     value[node]=value[p]+score*weight[h];
     rank[node]=value[node]+weight[h]*target[v]*.64+reach[v]*5;
     if((picked[node]&4)==0)rank[node]+=gold.setup(v,d,h);
     collected[node]=collected[p]||bonus>0;
     aligned[node]=matches;
     rank[node]+=pending*weight[h];
     firstExit[node]=first;
     if(alternative[first]==0||rank[alternative[first]]<rank[node])alternative[first]=node;
     int tag=v*4+d;
     if(conflicts[tag]!=0&&rank[conflicts[tag]]>=rank[node])continue;
     conflicts[tag]=node;
    }
   }
   // Rank the final winner at each pose. An earlier, lower-ranked
   // duplicate should never take a slot from a different exit.
   for(int node=start;node<alloc;node++){
    if(node!=alternative[firstExit[node]]&&conflicts[at[node]*4+via[node]]!=node)continue;
    if(used==WIDTH&&rank[node]<=rank[out[used-1]])continue;
    int pos=Math.min(used,WIDTH-1);
    while(pos>0&&rank[out[pos-1]]<rank[node]){out[pos]=out[pos-1];pos--;}
    out[pos]=node;if(used<WIDTH)used++;
   }
   if(used==0)break;
   for(int d=0;d<4;d++)if(alternative[d]>0){
    boolean represented=false;
    for(int i=0;i<used;i++)if(firstExit[out[i]]==d){represented=true;break;}
    if(!represented)for(int i=used-1;i>0;i--){
     if(out[i]==alternative[firstExit[out[i]]])continue;
     out[i]=alternative[d];break;
    }
   }
   best=out[0];depth=h;
   int[] temp=prev;prev=out;out=temp;n=used;
  }
  if(depth==0){intent="Finding An Exit";return escape.filter(this,-1,gold);}
  // A narrow escape matters more than a star surrounded by blocked cells.
  double top=Double.NEGATIVE_INFINITY;
  for(int i=0;i<n;i++){
   int node=prev[i];
   double r=rank[node];
   int first=firstExit[node];
   if(r<=exitRank[first])continue;
   int cells=escapes(node,len[node]+((picked[node]&4)>0?gold.cost():0));
   if(cells<Math.min(83,len[node]+3))r-=14000;
   else if(len[node]>=22&&cells<Math.min(145,len[node]*2+4))r-=4600;
   exitRank[first]=Math.max(exitRank[first],r);
   if(r>top){top=r;best=node;}
  }
  for(int i=depth;i>0;i--){route[i]=via[best];best=parent[best];}
  int original=route[1];
  int chosen=escape.filter(this,original,gold);
  intent=directionLabel(chosen,original);
  if(chosen<0)return -1;
  if(chosen!=original)protectedTurns++;
  if(gold.score(g.next[g.at][chosen],chosen,1,body)>0){
   duels++;
   // Contact can stop both heads. Require another observation before
   // steering away from the lane, even if a score covers the eyes.
   depth=1;route[1]=chosen;intent="Intercepting Yellow Snake";
  }
  if(chosen!=g.dir)prevTurn=t;
  return chosen;
 }
}
