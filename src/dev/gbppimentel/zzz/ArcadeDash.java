package dev.gbppimentel.zzz;

import static dev.gbppimentel.zzz.ArcadeGrid.*;

/** Straight acceleration for a single High Score round.
 * The caller owns A and must release it on lost focus, cancellation and exit.
 * This class never presses a direction or authorizes a collision.
 */
final class ArcadeDash {
    private static final int FOOD_MS=190, SETTLE_MS=162;
    private long started,releaseAt,upAt,lastFrame,lastRead,lastYellow,ready;
    private int origin,dir,side,limit,advanced;
    private boolean active,holding,crossing;
    boolean transiting(){return active&&crossing;}

    boolean busy(){return active;}
    boolean trapping(){return active&&(side>=0||side==-3);}
    boolean escaping(){return active&&(side==-2||side==-4);}

    /** Call only after plan(), on a frame with no direction request. */
    int offer(ArcadeGrid b,long start,long time) {
        if(active||start<=0||time-start<1100||time<ready||b==null||b.hunt==null
                ||b.at<0||b.at>=N||b.prev!=b.at||b.planned!=time
                ||b.dir<0||b.dir>3||b.turn>=0
                ||b.motion.covered||b.motion.periodMs()<169||b.phase<-.10||b.phase>.18
                ||time-b.changed>55||b.walls>=46||b.noiseWalls>=13
                ||b.length<4||b.hunt.invincible||time<b.hunt.starUntil
                ||time<b.hunt.confirmedUntil
                ||b.hunt.grid!=b||b.hunt.depth<1||b.hunt.route[1]!=b.dir)return 0;
        if(b.hunt.gold.veering())return 0;
        crossing=false;
        int hold=trap(b,time);
        if(hold==0)hold=parallel(b);
        if(hold==0)hold=passCrossing(b);
        if(hold==0&&time-start>53000&&b.hunt.gold.head()<0&&(hold=breakAway(b))>0){
            side=-4;
        }else if(hold==0&&time-start>53000&&b.hunt.gold.head()<0
                &&(limit=ArcadeEvade.distance(b))>0){
            side=-2;
            hold=FOOD_MS+77*(limit-5);
        }else if(hold==0&&time-b.command>=145&&b.phase<=.14&&(limit=transit(b,time-start))>0){
            side=-2;crossing=true;
            hold=FOOD_MS+76*(limit-5);
        }else if(hold==0) {
            if(time-start>69300||time-b.command<245||b.phase>.14
                    ||b.hunt.gold.head()>=0||!food(b))return 0;
            limit=foodLane(b);
            hold=FOOD_MS+74*(limit-5);
            side=-1;
        }
        dir=b.dir;
        origin=b.at;
        started=lastFrame=lastRead=lastYellow=time;
        releaseAt=time+hold;
        active=holding=true;
        advanced=0;
        return hold;
    }

    private static boolean clear(ArcadeGrid b,int z) {
        return z>=0&&b.cells[z]==OPEN&&b.features[z]!=ArcadeItems.HEAD
                &&b.features[z]!=ArcadeItems.SPIKE&&b.hunt.loot[z]==0;
    }

    // A yellow tip straddling two squares can tint the first square
    // ahead of it. Ignore only this low-confidence bean classification.
    private static boolean outsideOpen(ArcadeGrid b,int z,int offset) {
        return clear(b,z)||offset==1&&z>=0&&b.cells[z]==BEAN
                &&b.features[z]==ArcadeItems.NONE&&b.hunt.loot[z]==0;
    }

    // Extend a verified sprint only while the same route stays clear.
    // Brake at least two cells before a reward, an obstacle or a turn.
    private static int foodLane(ArcadeGrid b){
        int u=b.at,run=0;
        for(int i=1;i<=Math.min(10,b.hunt.depth);i++){
            u=b.next[u][b.dir];
            if(b.hunt.route[i]!=b.dir||!clear(b,u)||b.edge(u)<2
                    ||b.danger[u]>0||b.risk[u]>0||b.crossing[u]>0)break;
            if(i>5){
                int v=b.next[u][b.dir];
                if(!clear(b,v)||b.danger[v]>0)break;
                boolean clear=true;
                for(int j=0;j<N;j++)if((b.cells[j]==BLOCK||b.features[j]==ArcadeItems.HEAD)
                        &&b.minDistance(u,j)<6){clear=false;break;}
                if(!clear)break;
            }
            run=i;
        }
        return Math.max(5,run);
    }

    // Five completely empty steps, with a visible food goal just beyond
    // them on the chosen route. Leave room to reconsider before a pickup.
    private static boolean food(ArcadeGrid b) {
        ArcadeHunt h=b.hunt;
        if(h.depth<6||b.them>34||h.race[b.dir]>200||!clear(b,b.at))return false;
        int u=b.at;
        for(int i=1;i<=h.depth;i++){
            int d=h.route[i];
            if(d<0||d>3)return false;
            u=b.next[u][d];
            if(u<0||h.loot[u]!=0||b.features[u]==ArcadeItems.SPIKE||b.features[u]==ArcadeItems.HEAD)return false;
            if(i>5&&(b.cells[u]==BEAN||b.cells[u]==DIAMOND)){
                if(b.danger[u]>=5||b.next[u][d]<0)return false;
                return b.cells[u]==BEAN ? b.foodAge[u]>=2 : b.features[u]==DIAMOND;
            }
            if(!clear(b,u))return false;
            if(i>5)continue;
            if(d!=b.dir||b.edge(u)<2||b.risk[u]>0||b.crossing[u]>0||b.danger[u]>0
                    ||h.threats.penalty(u,i)>0||h.threats.penalty(u,Math.max(1,i-1))>0)return false;
            if(!clear(b,b.next[u][(d+1)&3])&&!clear(b,b.next[u][(d+3)&3]))return false;
            for(int v=0;v<N;v++){
                if((b.cells[v]==BLOCK||b.features[v]==ArcadeItems.HEAD)
                        &&b.minDistance(u,v)<5)return false;
            }
        }
        return false;
    }

    // Move across an open straight while there's still braking room.
    // This can beat a rival to the turn before it reaches our flank.
    // Use the shorter of the retained straight and the verified lane.
    private int transit(ArcadeGrid b,long elapsed){
        ArcadeHunt h=b.hunt;
        if(elapsed<12500||h.depth<6||h.gold.head()>=0||h.coasting||
                !clear(b,b.at)||h.race[b.dir]>500||b.edge(b.at)<1)return 0;
        boolean need=h.gem.current()>=0||h.stagingGem||
                elapsed<76500&&h.drive==b.dir&&h.target[b.next[b.at][b.dir]]>0;
        boolean pressure=false,fast=false;
        for(int v=0;v<N;v++)if(h.threats.tier(v)!=0){
            int gap=along(b.at,v,b.dir);
            int range=b.minDistance(v,b.at);
            if(gap>=0&&gap<=6&&range<=8)pressure=true;
            int tier=h.threats.tier(v);
            if((tier==ArcadeThreats.RED||tier==ArcadeThreats.BLACK)&&range<=9&&gap>=-2&&gap<=7
               &&(h.threats.pursuing(v,b.dir)||gap>=0&&range<=6))fast=true;
        }
        // Late waves still need an escape from fast pursuers. Only sprint
        // on the chosen straight with an unopposed exit. Shorten the burst
        // so steering resumes sooner as new blocks fill the board.
        boolean escape=elapsed>106000||!pressure&&!need;
        if(escape){
            if(elapsed<53000||!fast||h.position.pursuing||h.exposure[b.dir]>0||h.margin[b.dir]<12)return 0;
        }
        int run=0,v=b.at,spread=0;
        for(int n=1;n<=Math.min(h.depth,escape?7:11);n++){
            if(h.route[n]!=b.dir)break;
            v=b.next[v][b.dir];
            if(!clear(b,v)||b.risk[v]>=14||b.danger[v]>=5||b.crossing[v]>=22||b.edge(v)<2)break;
            if(ArcadeEvade.contested(b,v,n))break;
            int exits=0;
            for(int off=1;off<=3;off+=2){
                int turn=(b.dir+off)&3,u=b.next[v][turn];
                if(clear(b,u)&&b.danger[u]<5&&clear(b,b.next[u][turn]))exits++;
            }
            if(exits>0)spread++;else spread=0;
            if(n>=5&&spread>=2&&clear(b,b.next[v][b.dir]))run=n;
        }
        return run;
    }
    // A faster snake in the next lane can pin us to the wall until
    // the corner. A straight acceleration is useful only if there is
    // enough runway to pass, brake and turn toward the interior.
    private int breakAway(ArcadeGrid b){
        int d=b.dir;
        if(b.edge(b.at)!=0||!clear(b,b.at)||b.hunt.depth<3||b.hunt.route[2]!=d)return 0;
        int side=(d+1)&3;
        if(b.next[b.at][side]<0)side^=2;
        int bank=b.next[b.at][side];
        if(bank<0||b.next[b.at][side^2]>=0||b.cells[bank]!=BLOCK)return 0;
        int tip=bank,gap=-1;
        for(int n=0;n<=2&&tip>=0;n++,tip=b.next[tip][d]){
            if(b.cells[tip]!=BLOCK||b.hunt.loot[tip]!=0||b.features[tip]==ArcadeItems.SPIKE)break;
            int kind=b.hunt.threats.tier(tip);
            if(kind==ArcadeThreats.PINK||kind==ArcadeThreats.RED||kind==ArcadeThreats.BLACK){
                int neck=b.next[tip][d^2];
                if(neck>=0&&b.cells[neck]==BLOCK&&clear(b,b.next[tip][d]))gap=n;
                break;
            }
        }
        if(gap<0)return 0;
        int u=b.at,run=0,safeExits=0;
        for(int k=1;k<=17;k++){
            u=b.next[u][d];
            if(!clear(b,u)||b.next[u][d]<0)break;
            int inner=b.next[u][side];
            if(k>gap+1&&(!clear(b,inner)||!clear(b,b.next[inner][side])))break;
            if(k>=5){
                if(!clear(b,b.next[u][d])||!clear(b,b.next[inner][side]))break;
                for(int v=0;v<N;v++){
                    if(v==tip||b.hunt.threats.tier(v)==0&&b.features[v]!=ArcadeItems.HEAD)continue;
                    if(b.minDistance(v,u)<3+k*3/4)return 0;
                }
                if(++safeExits>=3)run=k;
            }
        }
        if(run<10+2*gap)return 0;
        limit=run;
        return Math.min(1190,FOOD_MS+80*(run-5));
    }

    private static int along(int a,int b,int d){
        return (a%COL-b%COL)*DX[d]+(a/COL-b/COL)*DY[d];
    }
    // Sprint beside a moving tip with two or three clear lanes between
    // center lines. Buy a lead before the bend. Contact still requires
    // a subsequent fresh observation at normal speed.
    private int parallel(ArcadeGrid b){
        ArcadeHunt h=b.hunt;
        int y=h.gold.head(),d=b.dir;
        if(y<0||h.gold.dir()!=d||!h.position.pursuing||h.depth<3
          ||h.route[2]!=d||b.danger[y]>=5||b.minBody<15||b.length<15)return 0;
        int neck=b.next[y][d^2];
        if(neck<0||h.loot[neck]!=ArcadeLoot.BODY)return 0;
        int lead=along(b.at,y,d),gap=Math.abs(along(b.at,y,(d+1)&3));
        if(gap<1||gap>3||lead<0||lead>2)return 0;
        if(gap==1){
            int outer=(d+1)&3;
            if(along(y,b.at,outer)<0)outer^=2;
            if(lead<1||b.next[y][outer]<0)return 0;
            int barrier=b.next[y][outer^2];
            if(barrier<0||b.cells[barrier]!=SELF||b.trail[barrier]<=0)return 0;
        }
        int n=lead==0?8:lead==1?7:6;
        int u=b.at;
        for(int i=1;i<=n;i++){
            u=b.next[u][d];
            if(!clear(b,u)||b.edge(u)<1||b.danger[u]>=5||b.risk[u]>=14
               ||b.crossing[u]>=22||h.threats.penalty(u,Math.max(1,i-2))>=450)return 0;
            int left=b.next[u][(d+1)&3],right=b.next[u][(d+3)&3];
            if(!clear(b,left)||!clear(b,right))return 0;
            if(i>=n-2&&b.edge(u)<2)return 0;
        }
        side=-3;limit=n;
        return 180+77*(n-5);
    }

    // When yellow follows our flank, walking can leave us boxed in
    // by a second head cutting across both lanes. Only take a lead
    // when there is a full braking lane and two open turns beyond it.
    private int passCrossing(ArcadeGrid b){
        ArcadeHunt h=b.hunt;
        int p=b.at,d=b.dir,y=h.gold.head(),s=(d+1)&3;
        if(y<0||h.gold.dir()!=d||h.loot[y]!=ArcadeLoot.TROPHY||
                h.gold.cost()<2||b.length<15||b.minBody<15||!clear(b,p))return 0;
        if(along(y,p,s)<0)s^=2;
        int trail=along(p,y,d),offset=along(y,p,s),neck=b.next[y][d^2];
        if(trail<1||trail>2||offset<1||offset>2||neck<0||
                h.loot[neck]!=ArcadeLoot.BODY)return 0;
        int crossingHead=-1;
        for(int u=0;u<N;u++){
            int type=h.threats.tier(u);
            if(type!=ArcadeThreats.RED&&type!=ArcadeThreats.BLACK&&type!=ArcadeThreats.PINK)continue;
            int ahead=along(u,p,d),lateral=along(p,u,s);
            if(ahead<1||ahead>4||lateral<3||lateral>6)continue;
            int rear=b.next[u][s^2];
            if(rear<0||b.cells[rear]!=BLOCK||b.features[rear]==ArcadeItems.SPIKE||
                    !clear(b,b.next[u][s]))continue;
            int pace=type==ArcadeThreats.BLACK?118:type==ArcadeThreats.RED?132:162;
            // Head marker leads our eyes by a tile. Include the observed
            // command delay and reserve time for the turn after crossing.
            int rival=pace*lateral,finish=110+88*(ahead+1);
            if(rival<finish+55||rival>185*(ahead+2))continue;
            crossingHead=u;
            break;
        }
        if(crossingHead<0)return 0;
        int u=p;
        for(int i=1;i<=7;i++){
            u=b.next[u][d];
            if(!clear(b,u)||b.danger[u]>=5||b.edge(u)<1)return 0;
            if(i>=4&&i<=6){
                if(b.edge(u)<2)return 0;
                for(int turn=1;turn<=3;turn+=2){
                    int a=b.next[u][(d+turn)&3];
                    if(!clear(b,a)||!clear(b,b.next[a][(d+turn)&3]))return 0;
                }
            }
            for(int v=0;v<N;v++){
                if(v==y||v==crossingHead||
                        h.threats.tier(v)==0&&b.features[v]!=ArcadeItems.HEAD)continue;
                if(118*b.minDistance(v,u)<=190+88*i)return 0;
            }
        }
        side=-4;limit=7;
        return 340;
    }

    private static boolean lane(int inside,int outside,int side,ArcadeGrid b){
        return outside>=0&&b.next[outside][side]<0&&b.next[inside][side]==outside;
    }
    // Yellow travels parallel along the wall. Stay one tile inside it,
    // long enough for Lane to see a real lead and decide on its own hook.
    // Validate before the search as well as at A-down. A projected
    // walking pace otherwise makes the lead disappear in the beam.
    static int wallLane(ArcadeGrid b,long time){
        if(b==null||b.hunt==null||b.at<0||b.dir<0||b.dir>3||b.turn>=0||
                b.motion.covered||b.phase<-.10||b.phase>.18||b.motion.periodMs()<169||
                b.hunt.invincible||b.hunt.coasting||b.hunt.gold.veering()||
                b.hunt.position.yielding())return -1;
        ArcadeHunt h=b.hunt;
        int tip=h.gold.head(),d=b.dir;
        if(tip<0||h.gold.dir()!=d||time-b.command<125||h.loot[tip]!=ArcadeLoot.TROPHY
                ||Math.min(b.length,b.minBody)<Math.max(14,h.gold.cost()+8)
                ||b.danger[tip]>=5)return -1;
        int neck=b.next[tip][d^2];
        if(neck<0||h.loot[neck]!=ArcadeLoot.BODY)return -1;
        int gap=along(b.at,tip,d);
        if(gap<1||gap>4)return -1;
        int wall=-1;
        for(int q=1;q<=3;q+=2){
            int s=(d+q)&3;
            if(lane(b.at,b.next[b.at][s],s,b)&&b.next[tip][s]<0)wall=s;
        }
        if(wall<0)return -1;
        int inner=b.next[tip][wall^2];
        for(int k=0;k<gap;k++){
            if(inner<0||b.cells[inner]!=SELF||b.trail[inner]==0
                    ||b.steps-b.trail[inner]+6>=b.minBody)return -1;
            if(k>0&&!outsideOpen(b,b.next[inner][wall],k))return -1;
            inner=b.next[inner][d];
        }
        if(inner!=b.at)return -1;
        int runway=14-gap*2;
        if(!corridor(b,b.at,d,wall,runway))return -1;
        return wall;
    }
    private int trap(ArcadeGrid b,long time){
        ArcadeHunt h=b.hunt;
        if(h.depth<4)return 0;
        for(int i=1;i<=4;i++)if(h.route[i]!=b.dir)return 0;
        int wall=wallLane(b,time);
        if(wall<0)return 0;
        int gap=along(b.at,h.gold.head(),b.dir);
        side=wall;limit=14-gap*2;
        // A yields roughly 11.7 cells/s. The visible turn tile leads
        // the eyes by one. Allow for the remaining lag after release.
        double gain=1000./85.5-Math.max(5,Math.min(7.3,h.gold.rate()));
        return (int)Math.round(Math.min(780-165*(gap-1),Math.max(225,1000*(5.33-gap)/gain)));
    }

    private static boolean corridor(ArcadeGrid b,int inner,int d,int side,int steps){
        for(int k=0;k<=steps;k++){
            if(inner<0)return false;
            int outer=b.next[inner][side];
            if(!lane(inner,outer,side,b)||!clear(b,inner)||!clear(b,outer))return false;
            int flank=b.next[inner][side^2];
            if(flank<0||b.cells[flank]==BLOCK||b.features[flank]==ArcadeItems.HEAD
                    ||b.features[flank]==ArcadeItems.SPIKE)return false;
            if(b.danger[inner]>=5||b.danger[outer]>=5)return false;
            for(int dt=-2;dt<=0;dt++){
                int eta=Math.max(1,k+dt);
                if(b.hunt.threats.penalty(inner,eta)>=450||b.hunt.threats.penalty(outer,eta)>=450)return false;
            }
            inner=b.next[inner][d];
        }
        return true;
    }

    /** Call immediately after A-up, even if a board guard ended the pulse. */
    void released(long time){
        if(!holding)return;
        holding=false;
        upAt=time;
        ready=time+(side<0?680:3800);
    }

    /** While busy, call on every verified frame instead of board.plan().
     * True requests immediate A-up. Continue observing through the display
     * delay. The next ordinary decision requires fresh moving eyes.
     */
    boolean tick(ArcadeGrid b,int[] px,long time){
        if(!active)return false;
        if(!holding&&time-upAt>=SETTLE_MS){
            if(b!=null&&time-upAt<350)b.motion.afterBoost(time,dir);
            active=false;
            return false;
        }
        if(holding&&(time>=releaseAt||time-lastFrame>100||time<lastFrame))return true;
        lastFrame=time;
        if(b==null||b.hunt==null||px==null||px.length!=W*540)return holding;
        b.hunt.depth=0;
        if(b.find(px,time)!=dir||time-b.changed>75||ArcadeStar.crossed(px,b.ex,b.ey,b.dir))return holding;
        double x=(b.ex-X0-DX[dir]*1.55)/DXP-origin%COL;
        double y=(b.ey-Y0-DY[dir]*1.55)/DYP-origin/COL;
        if(Math.abs(x*DY[dir]-y*DX[dir])>.33)return holding;
        double progress=x*DX[dir]+y*DY[dir];
        // A partially entered cell can already contain the orange head.
        // Track the nearest occupied cell as it moves along the lane.
        int steps=(int)Math.round(progress);
        if(steps>limit||steps-advanced>2||steps<advanced-1||progress< -1.2)return holding;
        boolean moved=steps>advanced;
        if(!moved&&time-lastRead<80)return false;
        lastRead=time;
        b.classify(px);
        if(b.walls>=55||b.noiseWalls>=18)return holding;
        if(moved){
            int current=id(origin%COL+steps*DX[dir],origin/COL+steps*DY[dir]);
            if(current<0)return holding;
            b.at=current;
            b.advance();b.prev=b.at;b.planned=time;
            advanced=steps;
        }
        ArcadeHunt h=b.hunt;
        ArcadeLoot.analyze(px,h.loot);
        int next=b.next[b.at][dir];
        int occupied=advanced;
        if(next>=0&&b.cells[next]==SELF&&progress-advanced>.31){
            next=b.next[next][dir];occupied++;
        }
        if(side<0){
            if(side==-4){
                // The known parallel body is allowed beside us, never
                // in front. Stop on any turn across the sprint corridor.
                for(int i=occupied+1;i<=limit;i++){
                    if(!clear(b,next))return holding;
                    next=b.next[next][dir];
                }
                return false;
            }
            if(side==-3){
                int tip=-1;
                for(int i=0;i<N;i++)if(h.loot[i]==ArcadeLoot.TROPHY)tip=i;
                if(tip<0||Math.abs(along(b.at,tip,(dir+1)&3))<1)return holding;
                int neck=b.next[tip][dir^2];
                if(neck<0||h.loot[neck]!=ArcadeLoot.BODY)return holding;
                if(along(origin,tip,dir)+progress>=2.1)return holding;
            }
            for(int i=occupied+1;i<=limit;i++){
                if(!clear(b,next)||b.danger[next]>=(side==-2?5:1)||b.risk[next]>=(side==-2?14:1))return holding;
                if(side==-2&&(b.crossing[next]>=22||h.loot[next]!=0))return holding;
                next=b.next[next][dir];
            }
            return false;
        }
        // Continue updating the two existing readers at game cadence, so
        // the hook is based on real observations across the whole pulse.
        int tip=-1;
        for(int i=0;i<N;i++)if(h.loot[i]==ArcadeLoot.TROPHY||h.loot[i]==ArcadeLoot.BODY){
            if(h.loot[i]==ArcadeLoot.TROPHY)tip=i;
            if(b.cells[i]!=SELF&&b.cells[i]!=WALL)b.cells[i]=BLOCK;
        }
        if(tip>=0){
            b.phase=0;
            h.gold.update(b,h.loot,time,false);
            h.threats.update(b,px,time);
            h.lane.update(h,time);
            if(h.gold.dir()!=dir||b.next[tip][side]>=0)return holding;
            lastYellow=time;
            // A newly spawned obstacle behind us can split the outside
            // lane before the hook. The opponent itself stays blocked.
            if(holding){
                int gap=along(b.at,tip,dir);
                if(gap<0||gap>6)return true;
                int outside=tip;
                for(int i=1;i<=gap;i++){
                    outside=b.next[outside][dir];
                    if(!outsideOpen(b,outside,i))return true;
                }
            }
            if(holding&&time-started>215&&along(origin,tip,dir)+progress>=4.33)return true;
        }else if(time-lastYellow>125)return holding;
        if(holding&&(advanced>=limit-3||!corridor(b,next,dir,side,limit-occupied-1)))return true;
        return false;
    }
}
