package dev.gbppimentel.zzz;

import java.util.Arrays;

/** Snake Duel board at 960x540. All input comes from the visible image. */
final class ArcadeGrid {
 static final int W=960, COL=29,ROW=25,N=COL*ROW;
 static final int[] DX={1,0,-1,0},DY={0,1,0,-1};
 static final int OPEN=0,SELF=1,BLOCK=2,BEAN=3,SPEED=4,WALL=5,DIAMOND=6;
 static final double X0=250.5,Y0=109.5,DXP=16.36,DYP=16.50;
 final int[] cells=new int[N],distance=new int[N],queue=new int[N],danger=new int[N];
 final int[][] next=new int[N][4];
 int length,beans,walls,them,dir=-1,turn=-1,turnAt=-1,at=-1,prev=-1;
 long changed,command;
 double ex=-1,ey=-1,prevX,prevY,phase;
 final int[] trail=new int[N];
 int steps=0,minBody=5,noiseWalls,shortReadings,shortMax;
 final ArcadeMotion motion=new ArcadeMotion();
 final ArcadeStar starEyes=new ArcadeStar();
 int item=-1;
 int picked;
 final int[] foodAge=new int[N];
 ArcadeHunt hunt;
 final int[] features=new int[N];
 int[] seenEnemy=new int[N],risk=new int[N],crossing=new int[N];
 int minDistance(int u,int v){return Math.abs(u%COL-v%COL)+Math.abs(u/COL-v/COL);}
 int edge(int i){return Math.min(Math.min(i%COL,28-i%COL),Math.min(i/COL,24-i/COL));}
 void advance(){
  if(prev>=0){
   int diff=Math.abs(at%COL-prev%COL)+Math.abs(at/COL-prev/COL);
   if(diff>0&&diff<6){
    int pos=prev;
    for(int j=0;j<diff;j++){
     trail[pos]=++steps;
     if(next[pos][dir]<0)break;
     pos=next[pos][dir];
    }
   }
  }
  minBody=Math.max(minBody,Math.min(minBody+1,length-1));
  if(hunt==null){
   if(length>=3&&length+3<minBody&&walls<14)minBody--;
  }else if(!hunt.invincible&&!motion.covered&&motion.periodMs()>=150&&noiseWalls<14
           &&length>=4&&length+3<minBody&&dir>=0&&at>=0&&next[at][dir^2]>=0
           &&cells[next[at][dir^2]]==SELF){
   // A clash can cost many segments. Count only non-mine visual noise
   // and wait for repeated length readings with a visible orange neck.
   shortMax=Math.max(shortMax,length);
   if(++shortReadings>=5){
    int loss=2;
    // Large head-on losses can leave a long false tail. Shorten the
    // estimate faster only if every extra tile to release is visible
    // as clear on the current frame, before overlaying our old trail.
    if(minBody-shortMax>=11&&!hunt.coasting&&hunt.starUntil<=planned){
     int clear=0;
     for(int v=0;v<N;v++){
      int age=steps-trail[v];
      if(trail[v]>0&&age>=minBody-7&&age<minBody-3&&cells[v]==OPEN&&
         features[v]==ArcadeItems.NONE)clear++;
     }
     if(clear==4)loss=6;
    }
    minBody=Math.max(shortMax+1,minBody-loss);
   }
  }else{shortReadings=shortMax=0;}
  for(int z=0;z<N;z++){
   if(cells[z]==BEAN)foodAge[z]++;else foodAge[z]=0;
   if(trail[z]>0&&steps-trail[z]<minBody-1)cells[z]=SELF;
  }
 }
 ArcadeGrid(){
  for(int i=0;i<N;i++)for(int d=0;d<4;d++)next[i][d]=id(i%COL+DX[d],i/COL+DY[d]);
 }
 static int id(int a,int b){return a>=0&&b>=0&&a<COL&&b<ROW?b*COL+a:-1;}
 static int ax(int i){return (int)Math.round(X0+DXP*(i%COL));}
 static int ay(int i){return (int)Math.round(Y0+DYP*(i/COL));}
 static int r(int p){return p>>16&255;}static int g(int p){return p>>8&255;}static int b(int p){return p&255;}
 static boolean red(int p){return r(p)>194&&g(p)<228&&b(p)<222&&r(p)>b(p)+23&&r(p)>g(p)+19;}
 static boolean white(int p){return r(p)>228&&b(p)>216&&g(p)>220&&g(p)<=r(p)+12;}
 int find(int[] p,long time){
  int best=0,bx=0,by=0,axis=-1;
  // Two white slits, about six pixels apart, flanked by warm pixels.
  for(int j=101;j<=515;j++)for(int i=242;i<=717;i++){
   int u=j*W+i;
   if(!white(p[u]))continue;
   for(int ori=0;ori<2;ori++){
    int step=ori==0?W:1,l=ori==0?1:W;
    if(!red(p[u+3*step])||!red(p[u-3*step]))continue;
    if(!white(p[u+6*step])&&!white(p[u+7*step]))continue;
    int q=u+3*step;
    int score=0;
    for(int m=-2;m<=2;m++){
     int v=q+m*l;
     if(white(p[v-3*step])||white(p[v-4*step]))score+=2;
     if(white(p[v+3*step])||white(p[v+4*step]))score+=2;
     if(red(p[v-6*step]))score++;
     if(red(p[v+6*step]))score++;
     if(red(p[v]))score++;
    }
    int x=i+(ori==1?3:0),y=j+(ori==0?3:0);
    if(hunt!=null&&!motion.fits(time,x,y,ori))continue;
    if(ex>=0&&Math.abs(ex-x)+Math.abs(ey-y)>Math.max(26,(time-changed)*.21+8)){
     if(hunt==null||time-changed<90||score<22||orangeFacing(p,x,y,ori)<0)continue;
     score+=10;
    }
    if(score>best){best=score;bx=x;by=y;axis=ori;}
   }
  }
  if(hunt!=null&&(best<22||time<hunt.starUntil)){
   int sd=starEyes.find(p,ex,ey,time-changed);
   if(sd>=0&&motion.fits(time,starEyes.x,starEyes.y,sd&1)&&(ex<0||Math.abs(ex-starEyes.x)+Math.abs(ey-starEyes.y)<=Math.max(24,15+(time-changed)*.14))){
    if(starEyes.rainbow)hunt.confirmedUntil=time+220;
    if(ex<0||Math.abs(ex-starEyes.x)+Math.abs(ey-starEyes.y)>=2)changed=time;
    prevX=ex;prevY=ey;ex=starEyes.x;ey=starEyes.y;
    if(dir!=sd){dir=sd;turn=-1;}
    return sd;
   }
  }
  // A star can tint the whole body. Reacquire the pair of white slits near the previous head.
  if(best<22&&hunt!=null&&(time<hunt.starUntil||time<hunt.confirmedUntil)&&ex>0&&time-changed<480){
   int radius=Math.min(45,10+(int)(time-changed)/7);
   for(int j=Math.max(101,(int)ey-radius);j<=Math.min(515,(int)ey+radius);j++)
    for(int i=Math.max(242,(int)ex-radius);i<=Math.min(717,(int)ex+radius);i++){
     int u=j*W+i;
     if(!white(p[u]))continue;
     for(int ori=0;ori<2;ori++){
      int stride=ori==0?W:1,along=ori==0?1:W;
      if(!white(p[u+6*stride])&&!white(p[u+7*stride]))continue;
      int q=u+3*stride,strength=0;
      for(int offset=-2;offset<=2;offset++){
       int v=q+offset*along,center=p[v];
       if(white(center)||Math.max(r(center),Math.max(g(center),b(center)))-Math.min(r(center),Math.min(g(center),b(center)))<48)continue;
       if(white(p[v-3*stride])&&(white(p[v+3*stride])||white(p[v+4*stride])))strength+=6;
       if(!white(p[v-6*stride])&&!white(p[v+6*stride]))strength++;
      }
      if(strength>=28&&strength>best&&motion.fits(time,i+(ori==1?3:0),j+(ori==0?3:0),ori)){best=strength;bx=i+(ori==1?3:0);by=j+(ori==0?3:0);axis=ori;}
     }
    }
  }
  if(best<22)return -1;
  int d=axis;
  if(dir>=0&&(dir&1)==axis)d=dir;
  else if(turn>=0&&(turn&1)==axis)d=turn;
  else{
   int inc=axis==0?1:W,idx=by*W+bx;
   if(red(p[idx+11*inc])||r(p[idx+11*inc])>220&&g(p[idx+11*inc])<160)d+=2;
   if(ex>=0&&Math.abs(axis==0?bx-ex:by-ey)>=3)d=(axis==0?bx-ex:by-ey)>0?axis:axis+2;
  }
  if(ex<0||Math.abs(ex-bx)+Math.abs(ey-by)>=2)changed=time;
  prevX=ex;prevY=ey;ex=bx;ey=by;
  if(d!=dir){dir=d;turn=-1;}
  return d;
 }
 void classify(int[] p){
  length=beans=walls=them=noiseWalls=0;item=-1;Arrays.fill(danger,0);ArcadeItems.analyze(p,features);
  for(int z=0;z<N;z++){
   int k=ay(z)*W+ax(z);
   int warm=0,gold=0,sky=0,green=0,dark=0,grey=0,foe=0,crystal=0;
   for(int j=-4;j<=4;j+=2)for(int i=-4;i<=4;i+=2){
    int v=p[k+j*W+i],r=r(v),g=g(v),b=b(v);
    if(r>200&&g>=56&&g<154&&b<95)warm++;
    if(r>214&&g>=157&&b<165&&r>b+60)gold++;
    if(r<135&&g>125&&b>142&&g-b<25)sky++;
    if(g>170&&g>b+34&&g>r+35)green++;
    if(g>=200&&g>=b+15&&g<b+33&&r<105&&b>185)crystal++;
    if(r<80&&g<90&&b<116)dark++;
    if(Math.max(b,Math.max(r,g))-Math.min(r,Math.min(g,b))<45&&g<210)grey++;
    if((r>210&&g<56&&b<115)||(b>160&&r>85&&g<151&&b>g+55)||(r>175&&g<115&&b>110))foe++;
   }
   int type=OPEN;
   if(warm>=9){type=SELF;length++;}
   else if(gold>=4&&foe<4){type=BEAN;beans++;}
   else if(crystal>=2){type=DIAMOND;beans++;}
   else if(green>=4){type=SPEED;}
   else if(foe>=4||dark>=8){type=BLOCK;them++;}
   else if(grey>9||sky<9){type=WALL;walls++;if(features[z]!=ArcadeItems.SPIKE)noiseWalls++;}
   int feature=features[z];
   if(feature==ArcadeItems.SPIKE){type=WALL;}
   else if(feature==ArcadeItems.HEAD&&type!=SELF){type=BLOCK;}
   else if(type!=SELF&&type!=BLOCK){
    if(feature==ArcadeItems.BEAN||feature==ArcadeItems.DIAMOND||feature==ArcadeItems.SPEED)type=feature;
    if(feature==ArcadeItems.POWER)type=SPEED;
   }
   cells[z]=type;if(type==SPEED&&feature==SPEED)item=z;
  }
  Arrays.fill(risk,0);Arrays.fill(crossing,0);
  for(int i=0;i<N;i++)if(cells[i]==BLOCK){
   boolean fresh=seenEnemy[i]==0||steps-seenEnemy[i]>3;
   seenEnemy[i]=steps;
   for(int d=0;d<4;d++){
    int a=next[i][d],back=next[i][d^2];
    if(a<0||!safe(a))continue;
    if(back>=0&&cells[back]==BLOCK){
     int z=a;for(int j=0;j<4&&safe(z);j++,z=next[z][d])crossing[z]=Math.max(crossing[z],40-j*9);
    }
    if(fresh||features[i]==ArcadeItems.HEAD||back>=0&&cells[back]==BLOCK){
     int v=next[a][d];risk[a]+=fresh?24:11;
     if(v>=0&&safe(v)){
      risk[v]+=fresh?14:6;
      int w=next[v][d];if(w>=0&&fresh)risk[w]+=3;
     }
    }
   }
   for(int u:next[i])if(u>=0){
    danger[u]+=5;
    for(int v:next[u])if(v>=0)danger[v]++;
   }
  }
 }
 static boolean blocked(int type){return type==SELF||type==BLOCK||type==WALL;}
 boolean safe(int i){return i>=0&&!blocked(cells[i]);}
 double route(int dest,int d){
  if(!safe(dest))return -1e7;
  Arrays.fill(distance,-1);
  queue[0]=dest;distance[dest]=1;int end=1,space=0,exits=0;
  double gem=50;
  int local=0,clear=0;
  for(int j=0;j<end;j++){
   int k=queue[j],dist=distance[k];
   if(dist<=5)space++;
   if(dist<=4&&danger[k]==0)local++;
   if(dist<=7&&danger[k]<=3)clear++;
   if(item==-1&&k%COL>=10&&k%COL<=18&&k/COL>=8&&k/COL<=16)gem=Math.min(gem,dist);
   if(cells[k]==SPEED)gem=Math.min(gem,dist-29+Math.min(8,danger[k]*.6));
   if(cells[k]==DIAMOND)gem=Math.min(gem,dist-16+Math.min(6,danger[k]*.7));
   for(int v:next[k]){
    if(v<0||v==at||!safe(v)||distance[v]>=0)continue;
    if(j==0)exits++;
    queue[end++]=v;distance[v]=dist+1;
   }
  }
  double value= -gem*1.7 + Math.min(space,28)*.08 + (d==dir?1:0);
  if(local<5)value-=(5-local)*.6;
  if(clear<10)value-=(10-clear)*1.6;
  if(space<10)value-=(10-space)*.85;
  if(cells[dest]==BEAN||cells[dest]==DIAMOND)value+=2;
  if(cells[dest]==SPEED)value+=14;
  if(gem>=50){
   value-=.28*(Math.abs(dest%COL-14)+Math.abs(dest/COL-12));
   if(d==dir)value+=.8;
  }
  value-=Math.min(24,danger[dest]*1.95);
  value-=Math.min(40,risk[dest]);
  if(exits<=1&&edge(dest)==0&&d!=dir)value-=8;
  if(seenEnemy[dest]>0&&steps-seenEnemy[dest]<3)value-=9;
  if(cells[dest]==SPEED&&danger[dest]>0)value-=23;
  if(end<Math.min(150,Math.max(18,2*length)))value-=60+1.5*Math.max(length-end,0);
  if(item<0&&edge(dest)<=4)value-=(5-edge(dest))*6;
  if(item>=0&&safe(dest)){
   if(minDistance(dest,item)<minDistance(at,item))value+=3;
   if(item==dest)value+=20;
  }
  if(exits==0)value-=1000;
  // A long single-file path between the wall and the tail leaves no room to turn.
  int tunnel=0,cursor=dest,prior=at;
  while(tunnel<9){
   int onward=-1;
   for(int candidate:next[cursor])if(candidate!=prior&&candidate!=at&&safe(candidate)){
    if(onward>=0){onward=-2;break;}
    onward=candidate;
   }
   if(onward<0)break;
   tunnel++;prior=cursor;cursor=onward;
  }
  if(tunnel>=2)value-=Math.min(58,6*tunnel);
  if(d!=dir&&edge(dest)==0&&edge(at)>0&&exits<=1)value-=13;
  if(d!=dir&&edge(dest)==0&&safe(next[at][dir])&&edge(at)>0)value-=4;
  if(exits==1)value-=2;
  if(d!=dir&&safe(next[at][dir])&&danger[next[at][dir]]<3&&edge(dest)<2)value-=1.5;
  if(d!=dir&&safe(next[at][dir])&&danger[next[at][dir]]<3&&danger[dest]>=3)value-=3.5;
  if(d!=dir&&danger[dest]>0&&safe(next[at][dir])&&risk[next[at][dir]]==0)value-=4;
  int ahead=next[dest][d];if(!safe(ahead))value-=.85;
  else if(length>=13&&danger[ahead]==0&&risk[ahead]==0)value+=1.1;
  if(dest%COL==0||dest%COL==28||dest/COL==0||dest/COL==24)value-=.6;
  return value;
 }
 long planned;
 int anticipate(int[] px,long time){
  if(prev<0||dir<0||turn!=-1||planned==0||time-planned<145||time-planned>380)return -1;
  int here=next[prev][dir];
  if(here<0)return -1;
  int beyond=next[here][dir];
  if(beyond>=0&&safe(beyond)&&next[beyond][dir]>=0)return -1;
  if(beyond>=0&&cells[beyond]==BEAN&&time-planned<250)return -1;
  at=here;
  classify(px);
  if(walls>74||length<3)return -1;
  advance();
  int a=(dir+1)&3,b=(dir+3)&3;
  if(!safe(next[here][a])&&!safe(next[here][b]))return -1;
  int chosen=route(next[here][a],a)>route(next[here][b],b)?a:b;
  prev=here;turn=chosen;turnAt=here;command=time;planned=time;
  return chosen;
 }
 // A score animation can satisfy the two-white-marks test. Only
 // override the normal distance gate for an unmistakable orange face,
 // a connected neck on one side and clear space on the other.
 int orangeFacing(int[] px,int x,int y,int axis){
  if(x<242||x>717||y<101||y>514||axis<0||axis>1)return -1;
  int c=y*W+x,u=axis==0?1:W,v=axis==0?W:1;
  int fill=0,pos=0,neg=0,upper=0,lower=0;
  for(int i=-2;i<=2;i++){
   int a=c+i*u;
   if(white(px[a-3*v])||white(px[a-4*v]))upper++;
   if(white(px[a+3*v])||white(px[a+4*v]))lower++;
   for(int j=-1;j<=1;j++)if(orange(px[a+j*v]))fill++;
   for(int j=10;j<=14;j+=2){
    if(orange(px[c+j*u+i*v]))pos++;
    if(orange(px[c-j*u+i*v]))neg++;
   }
  }
  if(upper<4||lower<4||fill<13||ArcadeStar.crossed(px,x,y,axis))return -1;
  return pos>=12&&neg<3?axis+2:neg>=12&&pos<3?axis:-1;
 }
 private boolean orange(int c){
  return r(c)>230&&g(c)>=51&&g(c)<151&&b(c)<87;
 }
 private boolean runway(int v){
  return safe(v)&&features[v]!=ArcadeItems.SPIKE&&features[v]!=ArcadeItems.HEAD
     &&(trail[v]<=0||steps-trail[v]>=minBody)&&danger[v]<5;
 }
 // If the tracker lost the pivot during a pickup or duel, steer away
 // from the rim as soon as the head reappears. Either possible turn
 // tile must have an exit. A queued turn must never be overwritten.
 int stalled(int[] px,long time){
  if(hunt==null||time-command<180||dir<0)return -1;
  boolean rainbow=time<hunt.confirmedUntil&&starEyes.rainbow&&ex==starEyes.x&&ey==starEyes.y;
  boolean lost=planned>0&&time-planned>305&&time-command>280;
  if(!rainbow&&(!lost||orangeFacing(px,(int)ex,(int)ey,dir&1)!=dir))return -1;
  int here=id((int)Math.round((ex-X0-1.55*DX[dir])/DXP),(int)Math.round((ey-Y0-1.55*DY[dir])/DYP));
  if(here<0)return -1;
  int front=next[here][dir];
  boolean boundary=lost&&front>=0&&next[front][dir]<0;
  if(!boundary&&(front>=0||rainbow&&!lost)&&time-changed<96)return -1;
  classify(px);
  if(walls>74||!boundary&&front>=0&&cells[front]!=WALL&&cells[front]!=SELF&&cells[front]!=BLOCK)return -1;
  int chosen=-1,best=-1;
  for(int side=1;side<4;side+=2){
   int d=(dir+side)&3,v=next[here][d];
   if(!runway(v))continue;
   if(boundary){
    int other=next[front][d];
    if(!runway(other)||!runway(next[other][d]))continue;
   }
   int length=0;
   for(int k=v;runway(k)&&length<6;k=next[k][d])length++;
   int merit=length*4+edge(v);
   if(merit>best){chosen=d;best=merit;}
  }
  if(chosen<0)return -1;
  hunt.intent="Turning Away From A Wall";
  hunt.depth=0;prev=-1;
  turnAt=at=here;turn=chosen;command=time;
  return chosen;
 }
 // When the star runs into the rim, the flash can cover the eyes
 // for the remainder of the power-up. Read the multicolor trail
 // along the last verified line. Require a second view of the same
 // endpoint and leave the normal steering clock alone while live.
 int bandAt=-1,bandCourse=-1,nearBand=-1,nearDir=-1;
 long nearTime;
 long bandTime,bandRead,bandCommand;
 private int tint(int[] p,int z){
  if(z<0)return 0;
  int mask=0,n=0,k=ay(z)*W+ax(z);
  for(int y=-4;y<=4;y+=2)for(int x=-4;x<=4;x+=2){
   int c=p[k+y*W+x],r=r(c),g=g(c),b=b(c);
   if(r>=229&&g>=178&&b>=35&&b<=181)mask|=1;
   else if(r>=223&&g>=65&&b>=145)mask|=2;
   else if(r>=39&&g>=192&&b>=237)mask|=4;
   else if(r>=36&&g>=232&&b>=46&&b<=225)mask|=8;
   else if(g>=48&&g<=176&&b>=224&&r>=60)mask|=16;
   else continue;
   n++;
  }
  return n>=14?mask:0;
 }
 // Score text may interrupt tracking halfway through a star. When
 // two readings show the same multicolor trail reaching the last
 // few tiles, bank before hitting the wall. A decision must be safe
 // for both adjacent possible turn tiles and across a delayed input.
 int bank(int[] p,long now,int d,int edgeTile,int distance){
  if(distance<4||now-planned>2450||now-hunt.pickedStar>8500||
      now-command<400||distance>6+(now-planned)/95)return -1;
  int z=edgeTile;
  for(int gap=0;gap<=4;gap++,z=next[z][d^2]){
   if(tint(p,z)==0)continue;
   if(gap<2||distance-gap<2||distance-gap>1+(now-planned)/95)return -1;
   int colors=0,filled=0,u=z;
   for(int n=0;n<8&&u>=0;n++,u=next[u][d^2]){
    int mask=tint(p,u);
    if(mask==0){if(n<3)return -1;continue;}
    filled++;colors|=mask;
   }
   if(filled<5||Integer.bitCount(colors)<3||(colors&7)==0)return -1;
   if(nearBand<0||nearDir!=d||now-nearTime>225||nearBand!=z&&next[nearBand][d]!=z){
    nearTime=now;nearBand=z;nearDir=d;return -1;
   }
   if(now-nearTime<48)return -1;
   classify(p);
   if(walls>=75)return -1;
   int chosen=-1,best=0;
   for(int off=1;off<=3;off+=2){
    int side=(d+off)&3,score=7,base=z;
    for(int k=0;k<=2;k++,base=next[base][d]){
     int v=base;
     for(int i=1;i<=score;i++){
      v=next[v][side];
      if(!runway(v)||cells[v]==SPEED||tint(p,v)!=0||
          !ArcadeItems.clearOfHeadOrSpike(p,v)){score=i-1;break;}
     }
    }
    if(score>=4&&score>best){best=score;chosen=side;}
   }
   if(chosen<0)return -1;
   bandCommand=now;nearBand=bandAt=-1;
   hunt.depth=0;hunt.intent="Turning Away From A Wall";
   prev=-1;turnAt=z;turn=chosen;command=now;
   return chosen;
  }
  return -1;
 }
 int ribbon(int[] p,long now){
  if(hunt==null||hunt.pickedStar<=0||hunt.confirmedUntil<hunt.pickedStar
        ||now-hunt.pickedStar>10900||planned==0||now-planned<335||now-command<320
        ||now-bandRead<48||now-bandCommand<460||at<0)return -1;
  bandRead=now;
  int d=motion.course();
  if(d<0)return -1;
  int here=at,run=0;
  while(next[here][d]>=0){here=next[here][d];run++;}
  if(run>=4){
   int side=bank(p,now,d,here,run);
   if(side>=0)return side;
  }
  if(run>1+(now-planned)/100)return -1;
  int colors=0,filled=0,u=here;
  for(int n=0;n<7&&u>=0;n++,u=next[u][d^2]){
   int bits=tint(p,u);
   if(bits==0){if(n==0)return -1;continue;}
   filled++;colors|=bits;
  }
  if(filled<4||Integer.bitCount(colors)<3||(colors&7)==0)return -1;
  if(here!=bandAt||bandCourse!=d||now-bandTime>220){
   bandAt=here;bandCourse=d;bandTime=now;return -1;
  }
  if(now-bandTime<48)return -1;
  classify(p);
  if(walls>=75)return -1;
  int best=0,chosen=-1;
  for(int off=1;off<=3;off+=2){
   int side=(d+off)&3,v=here,score=0;
   for(int j=1;j<=7;j++){
    v=next[v][side];
    if(v<0||features[v]==ArcadeItems.SPIKE||features[v]==ArcadeItems.HEAD
        ||trail[v]>0&&steps-trail[v]<minBody||!ArcadeItems.clearOfHeadOrSpike(p,v))break;
    // The pulse paints two squares on either side of the endpoint.
    // Only use the last clear reading beneath that pulse and require
    // fresh free space immediately beyond it.
    boolean pulse=j<=2&&hunt.lastClear(v,planned,motion.covered)&&cells[v]!=BLOCK&&cells[v]!=SELF;
    if(!pulse&&(!safe(v)||tint(p,v)!=0))break;
    score++;
   }
   if(score>=3&&score>best){best=score;chosen=side;}
  }
  if(chosen<0)return -1;
  bandAt=-1;bandCommand=now;
  hunt.depth=0;hunt.intent="Clearing The Star Effect";
  prev=-1;turnAt=here;turn=chosen;command=now;
  return chosen;
 }
 int turnMillis(int d){
  // At the outer wall there is no second approach tile if a direction
  // misses the game's input sample. Keep the same button down a little
  // longer, only at normal speed with a visible, early pivot.
  return hunt!=null&&at>=0&&at<N&&dir>=0&&dir<4&&d>=0&&d<4&&(dir&1)!=(d&1)
    &&!motion.covered&&motion.periodMs()>=166&&phase<.22
    &&next[at][dir]<0&&safe(next[at][d])?83:60;
 }
 // Even a good fallback path can become unsafe while the eyes are
 // hidden. Replan when a rival has moved next to the pivot or can
 // cross the destination before the next observation.
 boolean clearForecast(int[] px,int dest){
  if(!safe(dest)||!ArcadeItems.clearOfHeadOrSpike(px,dest))return false;
  if(hunt.invincible)return true;
  if(ArcadeLoot.yellowFill(px,dest)||ArcadeLoot.yellowFill(px,at))return false;
  if(hunt.threats.penalty(dest,2)>=650||danger[dest]>=5||crossing[dest]>=22)return false;
  // The stored board is one or two turns old. A fast tip can bend
  // diagonally onto either end of this move during a pickup flash.
  for(int end=0;end<2;end++){
   int center=end==0?at:dest;
   for(int y=-2;y<=2;y++)for(int x=Math.abs(y)-2;x<=2-Math.abs(y);x++){
    int v=id(center%COL+x,center/COL+y);
    if(v<0)continue;
    if(hunt.threats.tier(v)!=0||!ArcadeItems.clearOfHeadOrSpike(px,v))return false;
   }
  }
  return true;
 }
 int plan(int[] px,long time){
  boolean eyes=find(px,time)>=0;
  if(hunt!=null&&(eyes||time-changed<265)&&ArcadeStar.crossed(px,ex,ey,dir)){
   hunt.depth=0;return -1;
  }
  if(hunt!=null){
   motion.support(px,time,hunt.invincible&&time<hunt.starUntil&&time-hunt.confirmedUntil<=420);
   int z=motion.next(time,eyes,ex,ey,dir,prev,hunt.depth>=2);
   if(z<0){
    int recovery=ribbon(px,time);
    return recovery>=0?recovery:eyes?stalled(px,time):-1;
   }
   if(motion.corrected>=0){
    if(trail[motion.corrected]==steps&&steps>0)steps--;
    prev=motion.corrected;
   }
   at=z;dir=motion.heading;phase=motion.phase;turn=turnAt=-1;

   if(features[at]==ArcadeItems.SPEED&&cells[at]==SPEED&&hunt.loot[at]==0)motion.accelerated(time);
   if(motion.covered&&hunt.depth>=2){
    int follow=hunt.route[2];
    int dest=next[at][follow];
    // Recheck the destination even when the eyes are behind a score.
    // An enemy can cross the stored route between observations.
    if(follow!=(dir^2)&&(!hunt.invincible||hunt.followStar(time))&&clearForecast(px,dest)){
     advance();prev=at;planned=time;
     for(int i=1;i<hunt.depth;i++)hunt.route[i]=hunt.route[i+1];
     hunt.depth--;motion.accept(follow);

     if(follow==dir)return -1;
     turn=follow;turnAt=at;command=time;return follow;
    }
   }
  }else{
   if(!eyes)return anticipate(px,time);
   double tx=(ex-1.35*DX[dir]-X0)/DXP,ty=(ey-1.35*DY[dir]-Y0)/DYP;
   double f=tx*DX[dir]+ty*DY[dir];
   int arrival=(int)Math.floor(f+1.01);
   phase=f-arrival+1;
   int x=DX[dir]!=0?arrival*DX[dir]:(int)Math.round(tx);
   int y=DY[dir]!=0?arrival*DY[dir]:(int)Math.round(ty);
   at=id(x,y);
   if(at<0||prev==at||phase>.86)return anticipate(px,time);
   if(turn>=0&&time-command<330&&turnAt==at)return -1;
   if(turn>=0&&time-command<78)return -1;
  }
  if(cells[at]==SPEED)picked++;
  classify(px);
  advance();
  prev=at;planned=time;
  // Never send a guessed turn when every neighbor is blocked or a
  // flash hides the board. Reacquire from the actual heading.
  if(hunt!=null){
   int decision=hunt.decide(this,px,time);
   if(decision<0||walls>=75){hunt.depth=0;motion.accept(dir);return -1;}
   motion.accept(decision);
   if(decision==dir)return -1;
   turn=decision;turnAt=at;command=time;return decision;
  }
  double best=-2e7;int chosen=-1;
  for(int k=0;k<4;k++){
   if(k==(dir^2))continue;
   double v=route(next[at][k],k);
   if(v>best){best=v;chosen=k;}
  }

  if(chosen==dir&&safe(next[at][dir])){
   int a=next[at][dir],b=next[a][dir];
   if((cells[at]==BEAN||cells[at]==DIAMOND)&&(b<0||!safe(b)||next[b][dir]<0)){
    int l=(dir+3)&3,r=(dir+1)&3;
    double lv=route(next[at][l],l),rv=route(next[at][r],r);
    if(Math.max(lv,rv)>-115)chosen=lv>rv?l:r;
   }
  }
  if(chosen==dir)return -1;
  turn=chosen;turnAt=at;command=time;return chosen;
 }
}
