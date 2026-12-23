package dev.gbppimentel.zzz;

import java.util.Arrays;
import static dev.gbppimentel.zzz.ArcadeGrid.*;

/**
 * One per run. Update after advance() using monotonic milliseconds, then
 * query future destinations with eta=1 for the first tile after b.at.
 * Costs are hundredths of a move. The board still owns collision checks.
 */
final class ArcadeThreats {
    static final int UNKNOWN=0, PURPLE=1, PINK=2, RED=3, BLACK=4;
    static final int HORIZON=10;
    private static final int MAX=18;
    // Initial estimates in tiles per second. Measured movement replaces these.
    private static final double[] RATE={5.6,3.95,5.1,7.1,7.6};
    private final int[][] cost=new int[HORIZON+1][N], cut=new int[HORIZON+1][N];
    private final int[] color=new int[N], tip=new int[N], head=new int[N];
    private final boolean[] occupied=new boolean[N];
    // A leading fragment is a source for time-to-arrival only. Counting
    // it as a second head would also create an invalid duel target.
    private final int[] leading=new int[N];
    int arrivalTier(int cell){return head[cell]!=UNKNOWN?head[cell]:leading[cell];}
    private final int[] votes=new int[5], ends=new int[5];
    private final Track[] tracks=new Track[MAX];
    private long last=-1;
    private int step,visible;
    private double tick,lead;

    ArcadeThreats(){
        for(int i=0;i<MAX;i++)tracks[i]=new Track();
    }
    int count(){return visible;}
    boolean pursuing(int cell,int direction){
        for(Track t:tracks)if(t.pos==cell&&t.missing==0&&t.dir==direction&&
            t.advance==direction&&(t.kind==RED||t.kind==BLACK))return true;
        return false;
    }
    int tier(int cell){return cell<0||cell>=N?UNKNOWN:head[cell];}
    int penalty(int cell,int eta){
        if(cell<0||cell>=N)return 12000;
        return eta>HORIZON?0:cost[Math.max(1,eta)][cell];
    }
    int intercept(int cell,int eta){
        if(cell<0||cell>=N||eta<1||eta>HORIZON||cost[eta][cell]>0)return 0;
        return cut[eta][cell];
    }
    private void clear(){
        visible=0;
        Arrays.fill(head,UNKNOWN);
        Arrays.fill(leading,UNKNOWN);
        for(int i=1;i<=HORIZON;i++){
            Arrays.fill(cost[i],0);
            Arrays.fill(cut[i],0);
        }
    }
    void reset(){
        last=-1;
        Arrays.fill(occupied,false);
        clear();
        for(Track t:tracks)t.pos=-1;
    }

    private static final class Track {
        int pos=-1,kind,dir,straight,missing,distance,advance=-1;
        long time,origin;
        double rate;

        void start(int cell,int c,int direction,long now){
            pos=cell;kind=c;dir=direction;time=origin=now;rate=RATE[c];
            straight=missing=distance=0;advance=-1;
        }
        void see(int cell,int neck,long now){
            int dx=cell%COL-pos%COL,dy=cell/COL-pos/COL;
            int travel=Math.abs(dx)+Math.abs(dy);
            int d=dx==0&&dy!=0?(dy>0?1:3):dy==0&&dx!=0?(dx>0?0:2):-1;
            // A new bend can put the old and new tips on different axes.
            int current=neck>=0?neck:d>=0?d:dir;
            // The current tick has already incremented missing. Two means
            // that the previous reading, too, lacked a matching tip.
            advance=missing==1&&travel>=1&&travel<=2&&d==current&&now-time<=285?d:-1;
            if(current!=dir||missing>1||travel>0&&d!=current)straight=0;
            else if(travel>0)straight++;
            distance+=travel;
            long dt=now-origin;
            if(dt>=390){
                double measured=1000.0*distance/dt;
                double nominal=RATE[kind];
                measured=Math.max(.60*nominal,Math.min(1.55*nominal,measured));
                rate=.53*rate+.47*measured;
                origin=now;distance=0;
            }
            dir=current;pos=cell;time=now;missing=0;
        }
    }

    void update(ArcadeGrid board,int[] pixels,long nowMs){
        if(board==null){reset();return;}
        if(last>=0&&(nowMs<last||nowMs-last>750||board.steps<step))reset();
        boolean continuous=last>=0&&nowMs-last>=50&&nowMs-last<=315&&board.steps-step<=2;
        clear();
        last=nowMs;step=board.steps;
        tick=board.motion.periodMs();
        // The controlled head is still approaching the selected turn tile.
        lead=Math.max(.1,Math.min(1.12,1.0-board.phase));
        Arrays.fill(color,0);
        Arrays.fill(tip,0);
        boolean rgb=pixels!=null&&pixels.length==W*540;
        for(int i=0;i<N;i++){
            if(board.cells[i]==SELF||board.features[i]==ArcadeItems.SPIKE)continue;
            if(board.cells[i]!=BLOCK&&board.features[i]!=ArcadeItems.HEAD)continue;
            if(rgb)sample(pixels,i);
        }
        for(Track t:tracks)if(t.pos>=0)t.missing++;
        // Use actual head features before considering an unlabeled endpoint.
        for(int pass=0;pass<2;pass++)for(int i=0;i<N;i++){
            boolean marked=board.features[i]==ArcadeItems.HEAD;
            if(marked!=(pass==0)||board.cells[i]==SELF||board.features[i]==ArcadeItems.SPIKE)continue;
            int kind=color[i],neck=-1,n=0;
            if(!marked&&tip[i]<6)continue;
            // A one-cell spawn can straddle a grid line. The candidate tile
            // can hold just its outline, with the fill in the adjacent tile.
            if(marked&&kind==UNKNOWN){
                int fill=0;
                for(int v:board.next[i])if(v>=0&&tip[v]>15){
                    if(fill!=UNKNOWN&&color[v]!=fill){fill=UNKNOWN;break;}
                    fill=color[v];
                }
                kind=fill;
            }
            boolean duplicate=false;
            for(int d=0;d<4;d++){
                int v=board.next[i][d];
                if(v<0)continue;
                if(kind!=UNKNOWN&&head[v]==kind)duplicate=true;
                if(kind==UNKNOWN?board.cells[v]==BLOCK:color[v]==kind){
                    neck=d^2;n++;
                }
            }
            if(duplicate||!marked&&n!=1)continue;
            if(n!=1)neck=-1;
            // A saturated shoulder can precede the true tip by one tile.
            // Do not invent a second enemy at that endpoint.
            if(!marked&&neck>=0){
                int prev=board.next[i][neck^2];
                if(tip[prev]>tip[i]&&(kind==PURPLE||kind==PINK))continue;
            }
            match(board,i,kind,neck,nowMs);
        }
        for(Track t:tracks)if(t.pos>=0){
            if(t.missing>1||nowMs-t.time>295){t.pos=-1;continue;}
            project(board,t,nowMs);
        }
        // While a head straddles a grid line, its brightest tile can
        // still be behind its leading edge. A newly occupied square
        // beyond that tip blocks the ordinary projection. Check the
        // extension separately, without granting an extra target.
        if(continuous)for(int z=0;z<N;z++){
            if(occupied[z]||board.cells[z]!=BLOCK||head[z]!=0||
                    board.features[z]==ArcadeItems.SPIKE)continue;
            for(int d=0;d<4;d++){
                int neck=board.next[z][d^2];
                if(neck<0||board.cells[neck]!=BLOCK)continue;
                // Two cells can fill between frames. Require a marked
                // head, matching leading color and a continuous old trail
                // before counting such a fragment as an arrival source.
                if(!occupied[neck]){
                    int prior=board.next[neck][d^2];
                    if(head[neck]==UNKNOWN||head[neck]!=color[z]||prior<0||
                       !occupied[prior]||board.cells[prior]!=BLOCK)continue;
                }
                int tier=head[neck];
                if(tier==UNKNOWN&&color[z]==UNKNOWN)continue;
                if(tier==UNKNOWN&&color[neck]!=color[z])continue;
                if(tier!=UNKNOWN&&(color[z]==UNKNOWN||color[z]==tier))leading[z]=tier;
                boolean fast=tier==RED||tier==BLACK||color[z]==RED||color[z]==BLACK;
                int v=board.next[z][d];
                if(free(board,v)){
                    raise(cost[1],v,fast?8900:7200);
                    raise(cost[2],v,4900);
                    int w=board.next[v][d];
                    if(free(board,w)){
                        raise(cost[1],w,fast?4950:1950);
                        raise(cost[2],w,fast?3950:2400);
                        raise(cost[3],w,1600);
                    }
                }
                for(int off=1;off<=3;off+=2){
                    int turn=board.next[z][(d+off)&3];
                    // A head that is partway into z can already reach the
                    // diagonal while we are committing to a second turn.
                    if(leading[z]!=UNKNOWN&&free(board,v)){
                        int corner=board.next[v][(d+off)&3];
                        if(free(board,corner)){
                            raise(cost[1],corner,fast?2450:980);
                            raise(cost[2],corner,fast?3400:1800);
                        }
                    }
                    if(free(board,turn)){
                        raise(cost[1],turn,fast?4300:2900);
                        raise(cost[2],turn,1550);
                    }
                }
            }
        }
        for(int i=0;i<N;i++)occupied[i]=board.cells[i]==BLOCK;
    }

    private void sample(int[] pixels,int cell){
        int mid=ay(cell)*W+ax(cell);
        Arrays.fill(votes,0);Arrays.fill(ends,0);
        for(int y=-5;y<=5;y+=2)for(int x=-5;x<=5;x+=2){
            int c=pixels[mid+x+y*W],red=r(c),green=g(c),blue=b(c);
            int k;boolean end;
            if(blue>225&&red>=88&&red<178&&green>=43&&green<140&&red-green<64){
                k=PURPLE;end=red<=120&&green<79;
            }else if(blue>=225&&red>=158&&green<133&&red-green>=60){
                k=PINK;end=red>240&&green<=22;
            }else if(red>=232&&green<118&&blue<225&&(green<55||blue>=green+57)){
                k=RED;end=green<39&&blue<133;
            }else if(red>=23&&red<57&&green>=23&&green<74&&blue>=49&&blue<114&&blue>=green+20){
                k=BLACK;end=red<45&&green<41&&blue<=85;
            }else continue;
            votes[k]++;
            if(end)ends[k]++;
        }
        int best=UNKNOWN;
        for(int i=1;i<=4;i++)if(votes[i]>votes[best])best=i;
        if(votes[best]>=7){color[cell]=best;tip[cell]=ends[best];}
    }

    private void match(ArcadeGrid board,int cell,int kind,int neck,long now){
        Track best=null,empty=null;
        double low=Double.MAX_VALUE;
        for(Track t:tracks){
            if(t.pos<0){if(empty==null)empty=t;continue;}
            if(t.missing==0||t.kind!=kind)continue;
            long dt=now-t.time;
            double expected=t.rate*dt/1000.0;
            int distance=board.minDistance(cell,t.pos);
            if(distance>1.5+1.6*expected)continue;
            int forward=t.dir<0?0:DX[t.dir]*(cell%COL-t.pos%COL)+DY[t.dir]*(cell/COL-t.pos/COL);
            double score=distance+.4*Math.abs(distance-expected)-.58*forward;
            if(t.dir>=0&&neck==(t.dir^2))score+=2.5;
            if(score<low){low=score;best=t;}
        }
        if(best!=null)best.see(cell,neck,now);
        else if(empty!=null)empty.start(cell,kind,neck,now);
        else return;
        head[cell]=kind;visible++;
    }

    private static boolean free(ArcadeGrid board,int v){
        return v>=0&&v!=board.at&&board.safe(v)&&board.features[v]!=ArcadeItems.SPIKE;
    }
    private static void raise(int[] map,int v,int value){
        if(value>map[v])map[v]=value;
    }
    // Commit only if the tip has advanced along our lane and all segments
    // of that color together leave us a margin. Including disconnected
    // segments is conservative when a snake is turning or two share a color.
    boolean favorableClash(ArcadeGrid b,boolean trapped){
        if(b.at<0||b.dir<0||b.length<8||b.minBody<8||b.turn>=0)return false;
        int front=b.next[b.at][b.dir];
        if(front<0||b.cells[front]==SELF||b.cells[front]==WALL)return false;
        int next=b.next[front][b.dir];
        for(Track t:tracks){
            if(t.pos<0||t.missing!=0||t.dir!=(b.dir^2)||t.straight<1||t.kind==UNKNOWN)continue;
            if(t.pos!=front&&(t.pos!=next||!free(b,front)))continue;
            if(!trapped&&t.kind!=RED&&t.kind!=BLACK)continue;
            if(tip[t.pos]<7||color[t.pos]!=t.kind)continue;
            int neck=b.next[t.pos][b.dir];
            if(neck<0||color[neck]!=t.kind)continue;
            int count=0;
            for(int i=0;i<N;i++)if(color[i]==t.kind)count++;
            int margin=trapped?4:11;
            if(count<3||Math.min(b.length,b.minBody)<count+margin)continue;
            // Don't steer into an ambiguous crossing.
            boolean clear=true;
            for(int side=1;side<4;side+=2){
                int flank=b.next[front][(b.dir+side)&3];
                if(flank>=0&&(b.cells[flank]==BLOCK||tier(flank)!=0))clear=false;
            }
            if(clear)return true;
        }
        return false;
    }
    private void project(ArcadeGrid b,Track t,long now){
        boolean missed=t.missing>0;
        double age=(now-t.time)*.001*t.rate,perMove=tick*.001*t.rate;
        // Keep a single missed reading from opening an immediate false gap.
        raise(cost[1],t.pos,missed?2500:10000);
        raise(cost[2],t.pos,missed?800:5000);
        int forward=t.dir;
        boolean blocked=forward>=0&&!free(b,b.next[t.pos][forward]);
        int max=Math.min(15,(int)Math.ceil((HORIZON+lead)*perMove+age+1));
        int trail=3;
        if(forward>=0){
            int z=b.next[t.pos][forward^2];
            while(z>=0&&trail<10&&color[z]==t.kind&&t.kind!=UNKNOWN){
                trail++;z=b.next[z][forward^2];
            }
        }
        for(int d=0;d<4;d++){
            if(forward>=0&&d==(forward^2))continue;
            boolean straight=d==forward;
            int z=t.pos;
            for(int dist=1;dist<=max;dist++){
                z=b.next[z][d];
                if(!free(b,z))break;
                if(!straight&&dist>4)break;
                boolean hidden=dist==1&&(b.cells[z]==SPEED||b.cells[z]==BEAN||b.cells[z]==DIAMOND);
                for(int eta=1;eta<=HORIZON;eta++){
                    double progress=age+(eta+lead)*perMove;
                    double gap=dist-progress;
                    if(gap<=1.07&&gap>=-trail){
                        int base;
                        if(dist==1&&eta==1)base=straight||blocked||forward<0?7300:4150;
                        else if(straight){
                            base=dist<=2?6200:dist==3?3100:dist==4?1280:dist<=6?460:165;
                        }else base=(blocked||forward<0?2700:1300)/dist;
                        if(gap>.64)base=base*2/3;
                        if(eta>2)base=base*2/eta;
                        // The first step remains occupied by the neck even
                        // when a faster head has already crossed that tile.
                        if(eta>1&&gap<-1.6)base/=2;
                        if(missed)base/=2;
                        raise(cost[eta],z,base);
                    }
                    // A safe cutoff must arrive clearly before a moving tip,
                    // with enough body behind it to cover the crossing.
                    if(straight&&!missed&&t.straight>0&&dist>=3&&dist<=8&&eta<=5
                            &&gap>=1.65&&gap<=3.3
                            &&gap<=perMove*(Math.max(5,b.minBody)-1.5)
                            &&(free(b,b.next[z][(d+1)&3])||free(b,b.next[z][(d+3)&3]))){
                        int gain=(t.kind==RED||t.kind==BLACK?245:190)-13*dist-9*eta;
                        raise(cut[eta],z,gain);
                    }
                }
                // A tip may turn one tile earlier than forecast. Project both
                // elbows, but stop once a wall or a visible body blocks a bend.
                if(dist<=4&&(straight||forward<0||blocked)){
                    for(int side=1;side<=3;side+=2){
                        int w=b.next[z][(d+side)&3];
                        if(!free(b,w))continue;
                        for(int eta=1;eta<=6;eta++){
                            double gap=dist+1-age-(eta+lead)*perMove;
                            if(gap>1.0||gap<-2.8)continue;
                            int risk=(dist==1?970:540)/Math.max(1,eta);
                            raise(cost[eta],w,missed?risk/2:risk);
                        }
                    }
                }
                if(hidden&&dist==1){
                    int v=b.next[z][d];
                    if(straight&&free(b,v))raise(cost[1],v,4800);
                }
            }
        }
    }
}
