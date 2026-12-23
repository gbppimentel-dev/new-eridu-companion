package dev.gbppimentel.zzz;

import java.util.Arrays;
import static dev.gbppimentel.zzz.ArcadeGrid.*;

/**
 * One tracker per game. A yellow head is an opponent, never stationary food.
 * Project its current lane, find where our head can arrive from the opposite
 * direction, then propagate a temporary approach preference back to this turn.
 * Re-evaluate on every observation. Ordinary obstacle and escape checks still
 * apply, including other enemies on a possible approach.
 */
final class ArcadeGold {
    private static final int H=6, STAGE=4;
    // In the two coherent Thor runs of the yellow snake, 81 advances in
    // 12.72 s were visible. This is a prior, not a fixed chase interval.
    private static final double INITIAL_RATE=6.37;
    private final int[] risk=new int[(H+1)*N], reward=new int[(H+1)*N];
    private final int[] reachable=new int[(H+1)*N], preference=new int[4*(H+1)*N];
    private final int[] alignment=new int[4*(STAGE+1)*N];
    private final int[] track=new int[9],course=new int[9],confidence=new int[9];
    private int pos=-1, heading=-1, step, straight, length, walked, reserve;
    private long last=-1, moved, origin;
    private double speed=INITIAL_RATE;
    private boolean attacking, close, direct, turning, positioning, inferred;

    private int sweep=-1,headingHint=-1;
    int head(){return pos;}
    int advanceTile(){return sweep;}
    int course(){return headingHint>=0?headingHint:heading;}
    boolean veering(){return headingHint>=0&&headingHint!=heading;}
    // The moving tip fills only a slice of its next square at first.
    // This can look like new food. Require a unique, fresh patch and
    // reject stationary or glinting beans, the previous head and the neck.
    private void leadingEdge(ArcadeGrid b,int old,int[] loot){
        sweep=headingHint=-1;
        if(heading<0||old<0||old==pos||b.motion.covered||b.minDistance(old,pos)>2)return;
        for(int d=0;d<4;d++){
            if(d==(heading^2))continue;
            int v=b.next[pos][d];
            if(v<0||v==old||v==b.at||loot[v]!=0||b.cells[v]!=BEAN||b.foodAge[v]!=1
                    ||b.features[v]!=ArcadeItems.NONE)continue;
            if(sweep>=0){sweep=headingHint=-1;return;}
            sweep=v;headingHint=d;
        }
    }
    int dir(){return heading;}
    double rate(){return speed;}
    int cost(){return length;}
    boolean noBoost(){return close;}
    boolean hasApproach(){return attacking;}
    boolean allow(int v){return direct&&v==pos;}

    /** Positive only on the one matching face-to-face step. Use at most once per branch. */
    int score(int v,int d,int eta,int ownLength){
        if(pos<0||v<0||v>=N||eta<1||eta>H)return 0;
        int k=eta*N+v;
        if(attacking&&d==(heading^2)&&ownLength>=reserve){
            if(reward[k]>0)return reward[k];
            // The crossing margin extends a little ahead of the moving tip.
            // An aligned approach can enter it one move before actual contact.
            if(preference[4*k+d]>0)return 0;
        }
        return -risk[k];
    }
    /** For rank only. Never add this to cumulative path value. */
    int setup(int v,int d,int eta){
        if(!attacking||v<0||v>=N||d<0||d>3||eta<1||eta>=H)return 0;
        return preference[4*(eta*N+v)+d];
    }
    /** Short-lived positional value for the search, distinct from a clash.
     * A predicted turn never opens the head tile or waives a safety check. */
    int pressure(int v,int d,int eta){
        if(!positioning||v<0||v>=N||d<0||d>3||eta<1||eta>STAGE)return 0;
        return alignment[4*(eta*N+v)+d];
    }
    void reset(){
        pos=heading=sweep=headingHint=-1;last=-1;length=walked=straight=0;
        close=direct=attacking=turning=positioning=inferred=false;speed=INITIAL_RATE;
    }

    /** Call after marking current yellow cells as blocked, before computing space. */
    void update(ArcadeGrid b,int[] loot,long now,boolean invincible){
        if(b==null||b.at<0||b.at>=N||b.dir<0||b.dir>3||loot==null||loot.length<N||invincible){
            reset();return;
        }
        int tip=-1,count=0;
        for(int i=0;i<N;i++){
            if(loot[i]==ArcadeLoot.BODY)count++;
            if(loot[i]!=ArcadeLoot.TROPHY)continue;
            if(tip>=0){reset();return;}
            tip=i;
        }
        // In particular, don't continue chasing a vanished head through the
        // pink or red snake which just eliminated it.
        if(tip<0||tip==b.at||b.cells[tip]==SELF||b.cells[tip]==WALL
                ||b.features[tip]==ArcadeItems.SPIKE||b.features[tip]==ArcadeItems.HEAD){
            reset();return;
        }
        int dir=-1,previous=-1,cell=tip,segments=1;
        while(segments<=count){
            int next=-1;
            for(int d=0;d<4;d++){
                int v=b.next[cell][d];
                if(v<0||v==previous||loot[v]!=ArcadeLoot.BODY)continue;
                if(next>=0){next=-1;break;}
                next=v;
                if(cell==tip)dir=d^2;
            }
            if(next<0)break;
            segments++;previous=cell;cell=next;
        }
        boolean linked=segments>=2&&segments==count+1&&segments<=12;
        if(!linked)dir=-1;
        // At half-tile crossings the brightest square of a two-cell snake
        // can switch to its neck. Both squares must have continued forward
        // on the same axis. An inferred tip is useful for staging only.
        boolean swap=false;
        if(linked&&segments==2&&length==2&&heading>=0&&dir==(heading^2)
                &&now-last>=75&&now-last<=320&&b.steps>=step){
            int travel=b.minDistance(pos,tip);
            int along=DX[heading]*(tip%COL-pos%COL)+DY[heading]*(tip/COL-pos/COL);
            if(travel==1&&along==1&&b.minDistance(pos,cell)==2
                    &&b.cells[cell]!=SELF&&b.cells[cell]!=WALL
                    &&b.features[cell]!=ArcadeItems.SPIKE&&b.features[cell]!=ArcadeItems.HEAD){
                tip=cell;dir=heading;swap=true;
            }
        }
        int old=pos;
        observe(b,tip,dir,segments,now);
        if(swap)inferred=true;
        else if(old!=pos)inferred=false;
        Arrays.fill(risk,0);
        direct=attacking=positioning=false;
        close=b.minDistance(pos,b.at)<=8;
        reserve=Math.max(12,length+5);
        boolean enough=b.minBody>=reserve&&b.length>=reserve;
        boolean confirmed=(straight>0||turning)&&now-moved<=245;
        // Don't mistake a same-colored explosion, an ambiguous bend, or a
        // recently eaten segment for a chance to charge.
        boolean pursue=linked&&enough&&confirmed&&b.danger[pos]<5;
        boolean credible=pursue&&!inferred;
        double ratio=(b.motion.periodMs()*.001)*speed;
        double lead=Math.max(.10,Math.min(1.15,1.0-b.phase));
        risk[N+pos]=18000;
        for(int d=0;d<4;d++){
            if(heading>=0&&d==(heading^2))continue;
            int v=b.next[pos][d];
            if(v<0)continue;
            risk[N+v]=d==heading?13000:4500;
            risk[2*N+v]=d==heading?5600:1200;
        }
        if(linked&&!swap&&confirmed)leadingEdge(b,old,loot);
        else sweep=headingHint=-1;
        if(heading<0)return;
        if(veering()){
            // A glimpse can cancel the old intercept but never confirm
            // a new one. Reacquire the solid head before committing.
            risk[N+sweep]=18000;
            risk[2*N+sweep]=9700;
            int v=b.next[sweep][headingHint];
            if(v>=0){risk[N+v]=12600;risk[2*N+v]=5900;}
            return;
        }
        int face=heading^2;
        if(pursue){
            Arrays.fill(reward,0);Arrays.fill(preference,0);
            // An incoming tip often turns into our lane exactly one tile
            // away. Steering into it must happen before it passes our turn
            // tile. Never request a reversal or turn toward a receding tip.
            boolean steer=(b.dir&1)!=(face&1)&&b.turn<0&&b.phase<=.45
                    &&ratio*lead<=1.22&&now==moved&&b.danger[b.at]<5;
            direct=credible&&b.next[pos][heading]==b.at&&(b.dir==face||steer);
            if(direct){reward[N+pos]=b.dir==face?19500:15400;attacking=true;return;}
            reachable(b);
        }
        int z=pos;
        int escapes=0;
        for(int side=1;side<=3;side+=2)
            if(clear(b,b.next[pos][(heading+side)&3]))escapes++;
        boolean sheltered=escapes<=1;
        for(int distance=1;distance<=14;distance++){
            z=b.next[z][heading];
            if(!clear(b,z))break;
            int sides=0;
            for(int q=1;q<=3;q+=2)if(!clear(b,b.next[z][(heading+q)&3]))sides++;
            for(int eta=1;eta<=H;eta++){
                int k=eta*N+z;
                // While our head travels into z, the gold tip sweeps a
                // segment. Treat uncertain timing very differently for an
                // opposed approach and a side crossing behind that tip.
                double start=(eta-1+lead)*ratio, end=start+ratio;
                if(distance<start-length-1||distance>end+1.05)continue;
                int penalty=eta==1?13200:eta==2?5900:eta==3?2100:500;
                risk[k]=Math.max(risk[k],penalty);
                if(!credible||eta>(turning?2:Math.min(H,straight+3))||(reachable[k]&(1<<face))==0)continue;
                if(distance<start-.55||distance>end+.45||b.danger[z]>=5)continue;
                // Keep an exit on either the rendezvous or its approach
                // in case the yellow snake changes lanes at the last moment.
                int approach=b.next[z][heading];
                if(approach<0||b.danger[approach]>=5)continue;
                if(sides==2&&!clear(b,b.next[approach][(heading+1)&3])
                        &&!clear(b,b.next[approach][(heading+3)&3]))continue;
                double error=Math.abs(distance-(start+end)*.5);
                int gain=eta==1?16600:eta==2?13100:eta==3?9700:eta==4?6900:4400;
                int value=gain+1200*sides-(int)(1300*error);
                // The visible tip can veer one step before a seemingly
                // perfect rendezvous. Reserve full credit for a constrained
                // approach. A truly adjacent incoming tip is handled above.
                // A wall only at the meeting tile still leaves an early
                // swerve. Check side exits before the meeting as well.
                reward[k]=escapes==0?value+1800:(sheltered&&sides>=1)?value:escapes==1?value/2:value/4;
                attacking=true;
            }
            if(distance<=2){escapes+=2-sides;sheltered&=sides>=1;}
        }
        if(attacking){close=true;approach(b,face);}
        else if(pursue&&moved==now&&!b.motion.covered&&b.minDistance(pos,b.at)<=17)
            position(b,lead,ratio);
    }

    // Project straight movement and one bend in either direction. A forced
    // turn near an obstacle or a lane moving towards the player is more
    // likely than a turn away. Stop every branch at the first blocked square.
    private int forecasts(ArcadeGrid b,int steps){
        int n=0,pivot=pos;
        for(int k=0;k<=steps;k++){
            if(k==steps){
                track[n]=pivot;course[n]=heading;
                confidence[n++]=turning?76:straight>=2?100:90;
                break;
            }
            int forward=b.next[pivot][heading];
            boolean forced=!clear(b,forward);
            if(k<4)for(int side=1;side<=3;side+=2){
                int d=(heading+side)&3,q=pivot;
                for(int j=k;j<steps;j++){
                    q=b.next[q][d];
                    if(!clear(b,q)){q=-1;break;}
                }
                if(q<0)continue;
                int closer=b.minDistance(pivot,b.at)-b.minDistance(q,b.at);
                int weight=forced?100:closer>0?84:closer==0?58:38;
                track[n]=q;course[n]=d;confidence[n++]=weight;
            }
            if(forced)break;
            pivot=forward;
        }
        return n;
    }

    // The best place to meet a fast turn is a few tiles ahead of the tip
    // and facing into its new lane. Stay on the inside if closing directly
    // would be a side crossing. Trailing a faster opponent earns nothing.
    private static int alignmentValue(int v,int d,int tip,int course){
        int x=v%COL-tip%COL,y=v/COL-tip/COL;
        int front=x*DX[course]+y*DY[course];
        int cross=Math.abs(x*DY[course]-y*DX[course]);
        int distance=Math.abs(front)+cross;
        if(distance<2||distance>14||front<-1)return 0;
        boolean facing=d==(course^2),inward=x*DX[d]+y*DY[d]<0;
        if(cross==0){
            if(!facing||front<2)return 0;
            return Math.max(220,1520-112*Math.abs(3-front));
        }
        if(d==course){
            // Parallel with a gap: hold for a possible turn towards us.
            if(cross<2||cross>4||front<0||front>3)return 0;
            return 560-65*cross;
        }
        if(!inward)return 0;
        if(facing&&front>=2&&cross<=2)return 1040-100*(cross-1)-65*Math.abs(front-3);
        if(!facing&&front>=2&&front<=5&&cross<=3)return 1130-125*cross;
        return Math.max(160,680-distance*37);
    }
    private void position(ArcadeGrid b,double lead,double ratio){
        Arrays.fill(alignment,0);
        for(int h=1;h<=STAGE;h++){
            int steps=Math.max(1,(int)Math.round((lead+h-.5)*ratio));
            int branches=forecasts(b,steps);
            if(branches==0)continue;
            for(int v=0;v<N;v++){
                int k=h*N+v;
                if(reachable[k]==0||risk[k]>0||b.cells[v]==SPEED||b.danger[v]>=5||b.crossing[v]>=23
                        ||b.risk[v]>=20||b.features[v]==ArcadeItems.HEAD)continue;
                for(int d=0;d<4;d++){
                    if((reachable[k]&(1<<d))==0)continue;
                    int exits=0;
                    for(int exit=0;exit<4;exit++)
                        if(exit!=(d^2)&&clear(b,b.next[v][exit]))exits++;
                    if(exits<2)continue;
                    int best=0;
                    for(int i=0;i<branches;i++){
                        int value=alignmentValue(v,d,track[i],course[i]);
                        best=Math.max(best,value*confidence[i]/100);
                    }
                    if(best==0)continue;
                    // Cap the aggregate value below an immediate head-on
                    // contact. The next frame will confirm or erase the turn.
                    alignment[4*k+d]=best*(6-h)/5;
                    positioning=true;
                }
            }
        }
    }

    private static boolean clear(ArcadeGrid b,int v){
        return v>=0&&v!=b.at&&b.safe(v)&&b.features[v]!=ArcadeItems.SPIKE;
    }
    private void observe(ArcadeGrid b,int tip,int d,int size,long now){
        long dt=now-last;
        int travel=pos<0?0:b.minDistance(pos,tip);
        boolean fresh=last<0||dt<0||dt>380||b.steps<step||travel>1.1+.009*dt
                ||d<0||heading<0||d==(heading^2);
        turning=false;
        int dx=pos>=0?tip%COL-pos%COL:0,dy=pos>=0?tip/COL-pos/COL:0;
        if(!fresh){
            int progress=dx*DX[d]+dy*DY[d];
            int prior=dx*DX[heading]+dy*DY[heading];
            // A moving corner is confirmed when its displacement is
            // consistent with the old approach and the new visible neck.
            // An endpoint swap or jump is not a change of direction.
            if(d!=heading){
                turning=progress>0&&prior>=0;
                fresh=!turning;
            }else if(progress<0||progress==0&&travel>0)fresh=true;
        }
        if(fresh){
            origin=moved=now;walked=straight=0;speed=INITIAL_RATE;length=size;
        }else{
            int progress=dx*DX[d]+dy*DY[d];
            if(d!=heading||travel!=progress)straight=0;
            else if(travel>0)straight=Math.min(6,straight+1);
            if(travel>0)moved=now;
            length=Math.max(length,size);
            walked+=travel;
            // A single grid crossing is too noisy to estimate velocity.
            // Average several observations and bound jumps or idle intervals.
            if(now-origin>=390){
                double observed=1000.0*walked/(now-origin);
                if(observed>=3&&observed<=14)speed=.45*speed+.55*observed;
                origin=now;walked=0;
            }
        }
        pos=tip;heading=d;last=now;step=b.steps;
    }
    // Reachability includes heading and exact step parity. The main beam
    // search remains responsible for its own simulated trail and escape room.
    private void reachable(ArcadeGrid b){
        Arrays.fill(reachable,0);reachable[b.at]=1<<b.dir;
        for(int h=0;h<H;h++)for(int z=0;z<N;z++){
            int incoming=reachable[h*N+z];
            if(incoming==0)continue;
            for(int d=0;d<4;d++){
                int v=b.next[z][d];
                if((incoming&~(1<<(d^2)))!=0&&clear(b,v))reachable[(h+1)*N+v]|=1<<d;
            }
        }
    }
    private void approach(ArcadeGrid b,int face){
        for(int h=H;h>=2;h--)for(int z=0;z<N;z++){
            int k=h*N+z;
            if(reachable[k]==0)continue;
            for(int d=0;d<4;d++){
                if((reachable[k]&(1<<d))==0)continue;
                int value=Math.max(preference[4*k+d],d==face?reward[k]/2:0);
                if(value==0)continue;
                int u=b.next[z][d^2],index=(h-1)*N+u;
                for(int prev=0;prev<4;prev++){
                    if(prev==(d^2)||(reachable[index]&(1<<prev))==0)continue;
                    int slot=4*index+prev;
                    int gain=value*4/5-(prev==d?0:120)-(prev==face?0:risk[index]/3);
                    preference[slot]=Math.max(preference[slot],gain);
                }
            }
        }
    }
}
