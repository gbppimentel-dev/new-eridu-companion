package dev.gbppimentel.zzz;

import java.util.Arrays;
import static dev.gbppimentel.zzz.ArcadeGrid.*;

/**
 * Last check on a requested turn. Keep the scoring planner's decision unless
 * a materially safer exit exists. Time is measured from the predicted turn
 * tile, and the hazard map is rebuilt for every observation.
 */
final class ArcadeEscape {
    private static final int LOOK=5, VETO=650, BAD=50000;
    private final int[] queue=new int[N],seen=new int[N],eta=new int[N];
    private final int[] path=new int[LOOK+1],moves=new int[LOOK+1],late=new int[N];
    private final int[][] exit=new int[4][LOOK+1];
    private final int[] loss=new int[4],depth=new int[4];
    private ArcadeGrid g;
    private ArcadeHunt h;
    private ArcadeGold gold;
    private int stamp,body,proposed,root,plannedLoss,retreat;
    private boolean confirmed;

    int filter(ArcadeHunt hunt,int wanted){return filter(hunt,wanted,false);}

    int filter(ArcadeHunt hunt,int wanted,ArcadeGold gold){
        this.gold=gold;
        return check(hunt,wanted,false);
    }

    /** confirmedClash is supplied only for a move authorized by the gold reader. */
    int filter(ArcadeHunt hunt,int wanted,boolean confirmedClash){
        gold=null;
        return check(hunt,wanted,confirmedClash);
    }
    private int check(ArcadeHunt hunt,int wanted,boolean confirmedClash){
        h=hunt;g=hunt.grid;
        if(g==null||g.at<0||g.at>=N||g.dir<0||g.dir>=4)return -1;
        body=Math.max(5,Math.max(g.minBody,g.length));
        proposed=wanted;plannedLoss=0;confirmed=false;root=-1;
        path[0]=g.at;moves[0]=g.dir;
        Arrays.fill(loss,BAD);
        Arrays.fill(depth,0);
        markFastApproaches();
        retreat=edgeEscape();
        confirmed=confirmedClash;
        int first=legal(wanted)?g.next[g.at][wanted]:-1;
        confirmed=first>=0&&(confirmedClash||
                gold!=null&&gold.score(first,wanted,1,body)>0&&h.threats.penalty(first,1)<1000||
                h.invincible&&g.cells[first]==BLOCK);
        if(first>=0){
            evaluate(wanted);
            // A known winning contact is worth accepting a short runway.
            if(loss[wanted]<VETO||confirmed&&loss[wanted]<4600)return finish(wanted);
        }
        int best=first<0?-1:wanted;
        for(int j=0;j<3;j++){
            int d=(g.dir+(j==2?3:j))&3;
            if(d==wanted||!legal(d))continue;
            evaluate(d);
            if(best<0||loss[d]<loss[best]||loss[d]==loss[best]&&h.exitRank[d]>h.exitRank[best])best=d;
        }
        // Marginal forecast differences should not cause an oscillating steer.
        if(first>=0&&loss[wanted]-loss[best]<220)best=wanted;
        return finish(best);
    }

    private int finish(int d){
        if(d<0){h.depth=0;return -1;}
        // If an effect hides the eyes, anticipate() must follow the escape,
        // not the second turn from a discarded branch of the scoring search.
        if(d!=proposed||plannedLoss>=VETO&&plannedLoss-loss[d]>=220){
            h.depth=depth[d];
            System.arraycopy(exit[d],1,h.route,1,h.depth);
        }
        return d;
    }
    private boolean legal(int d){
        if(d<0||d>3||d==(g.dir^2))return false;
        int v=g.next[g.at][d];
        return h.open(v)&&(!yellow(v)||d==proposed&&confirmed||
                gold!=null&&gold.allow(v)&&gold.score(v,d,1,body)>0);
    }
    // Hunt opens an incoming tip only for its authorized head-on step.
    // A turn from the side or a later blind continuation has no such pass.
    private boolean yellow(int v){
        return !h.invincible&&(h.loot[v]==ArcadeLoot.TROPHY||h.loot[v]==ArcadeLoot.BODY);
    }
    private void markFastApproaches(){
        Arrays.fill(late,0);
        if(h.invincible)return;
        for(int i=0;i<N;i++){
            int tier=h.threats.arrivalTier(i);
            if(tier==0&&g.features[i]!=ArcadeItems.HEAD)continue;
            boolean fast=tier==ArcadeThreats.RED||tier==ArcadeThreats.BLACK;
            for(int d=0;d<4;d++){
                int v=g.next[i][d];
                if(!h.open(v))continue;
                late[v]=Math.max(late[v],fast?6600:3600);
                if(!fast&&tier!=ArcadeThreats.PINK)continue;
                int next=g.next[v][d],neck=g.next[i][d^2];
                if(h.open(next))late[next]=Math.max(late[next],neck>=0&&g.cells[neck]==BLOCK?(fast?5100:3500):1850);
                // Pink can cover two cells while our head approaches the
                // pivot and then reaches its chosen destination.
                for(int side=1;side<=3;side+=2){
                    int elbow=g.next[v][(d+side)&3];
                    if(h.open(elbow))late[elbow]=Math.max(late[elbow],fast?3600:2380);
                }
            }
        }
    }
    // A parallel wall and our own body can turn an apparently open lane
    // into a trap. If another head is closing that lane, retain an outside
    // return path before the head seals it (a recorded lane).
    private int edgeEscape(){
        if(h.invincible||body<10||g.edge(g.at)!=1)return -1;
        int ahead=g.next[g.at][g.dir];
        if(ahead<0||g.edge(ahead)!=1)return -1;
        int out=(g.dir+1)&3;
        if(g.edge(g.next[g.at][out])!=0)out^=2;
        int turn=g.next[g.at][out],back=g.dir^2;
        if(!h.open(turn)||yellow(turn)||risk(turn,1)>=1550)return -1;
        int v=turn;
        for(int t=2;t<=4;t++){
            v=g.next[v][back];
            if(!h.open(v)||yellow(v)||risk(v,t)>=1450)return -1;
        }
        int barrier=0,z=g.at;
        for(int i=0;i<=5&&z>=0;i++,z=g.next[z][g.dir]){
            int inside=g.next[z][out^2],outside=g.next[z][out];
            if(i>=2&&barrier>=2&&(tip(z)||tip(outside)||tip(inside)))return out;
            if(i<3&&inside>=0){
                int bank=g.next[inside][out^2];
                if(g.cells[inside]==SELF||bank>=0&&g.cells[bank]==SELF)barrier++;
            }
        }
        return -1;
    }
    // A flood can count the way back through a narrow entrance as an exit.
    // In a live round a rival followed us into that entrance while our own
    // trail capped the far end. Check both banks beyond the short search.
    private boolean closingPocket(int d){
        if(h.invincible||body<12)return false;
        int v=g.at,left=(d+1)&3,right=left^2;
        int boxed=0,bank=0;
        for(int step=1;step<=12;step++){
            v=g.next[v][d];
            if(v<0)return false;
            if(!h.open(v)){
                if(boxed<3||g.cells[v]!=SELF||released(v,step,body))return false;
                for(int i=0;i<N;i++)if(tip(i)&&g.minDistance(i,g.at)<=6)return true;
                return false;
            }
            int a=sideBlock(v,left,step),b=sideBlock(v,right,step);
            int side=a==SELF&&b==BLOCK?1:b==SELF&&a==BLOCK?2:0;
            if(side==0){
                // A wide opening before the body cap still permits a turn.
                if(step>3)return false;
                boxed=bank=0;
            }else{
                boxed=side==bank?boxed+1:1;
                bank=side;
            }
        }
        return false;
    }
    private int sideBlock(int v,int d,int when){
        for(int k=1;k<=2;k++){
            v=g.next[v][d];
            if(v<0)return WALL;
            if(!h.open(v)&&!released(v,when+k,body))return g.cells[v];
        }
        return OPEN;
    }
    // A faster rival can seal the last turn beside a wall even when it
    // starts several cells behind (4666-2). Leave while the crossing is
    // still clear. Do not push a turn into an adjacent head or a mine.
    private boolean losingRace(){
        if(h.invincible||g.motion.periodMs()<150||h.threats.count()==0)return false;
        for(int offset=1;offset<4;offset+=2){
            int side=(g.dir+offset)&3,u=g.next[g.at][side];
            if(!h.open(u)||yellow(u)||risk(u,1)>=1550)continue;
            int v=g.next[u][side];
            if(!h.open(v)||yellow(v)||risk(v,2)>=1300)continue;
            v=g.next[v][side];
            if(!h.open(v)||yellow(v)||risk(v,3)>=1000)continue;
            int back=g.dir^2,rival=u;
            for(int gap=1;gap<=6;gap++){
                rival=g.next[rival][back];
                if(rival<0)break;
                int kind=h.threats.tier(rival);
                if(kind!=ArcadeThreats.RED&&kind!=ArcadeThreats.BLACK)continue;
                int neck=g.next[rival][back];
                if(gap<4||neck<0||g.cells[neck]!=BLOCK)break;
                int wall=0,z=g.at;
                for(int j=1;j<=12;j++){
                    z=g.next[z][g.dir];
                    if(!h.open(z)){
                        if(wall>=4)return true;
                        break;
                    }
                    int opposite=g.next[z][side^2];
                    if(opposite<0||!h.open(opposite)&&!released(opposite,j+1,body))wall++;
                }
                break;
            }
        }
        return false;
    }
    private boolean tip(int v){
        return v>=0&&(h.threats.tier(v)!=0||g.features[v]==ArcadeItems.HEAD);
    }
    private boolean pickup(int v){
        int c=g.cells[v];
        return c==BEAN||c==DIAMOND||c==SPEED||h.loot[v]==ArcadeLoot.TROPHY;
    }
    private int growth(int v){return g.cells[v]==DIAMOND?5:g.cells[v]==BEAN?1:0;}
    private boolean released(int v,int when,int len){
        return v>=0&&g.cells[v]==SELF&&h.future(v,when,len);
    }
    private boolean enter(int v,int when,int len){
        if(v<0||v==g.at||yellow(v))return false;
        for(int j=1;j<when;j++)if(path[j]==v)return false;
        return h.open(v)||released(v,when,len);
    }
    private int risk(int v,int when){
        if(h.invincible)return 0;
        int p=h.threats.penalty(v,when);
        if(when==1){
            // The yellow tracker does not contribute to threats. A red or
            // black head arriving at the same encounter is still a threat.
            if(confirmed&&root==proposed&&gold==null)return 0;
            p=Math.max(p,late[v]);
            if(g.risk[v]>=24&&g.crossing[v]>=30&&g.danger[v]>=5)p=Math.max(p,1460);
            if(pickup(v)&&g.risk[v]>=14&&g.crossing[v]>0)p=Math.max(p,1100);
            if(g.edge(v)==0&&g.danger[v]>=5)p=Math.max(p,990);
            return p;
        }
        // Future bends become less predictable after the first two cells.
        if(when==2)return Math.max(p*3/4,late[v]/3);
        return p*2/(when+1);
    }
    private void evaluate(int d){
        root=d;
        int v=g.next[g.at][d],len=body+growth(v);
        path[1]=v;moves[1]=d;
        int p=risk(v,1);
        int duel=gold!=null&&!h.invincible?gold.score(v,d,1,body):0;
        int traded=duel>0?gold.cost():0;
        if(!(confirmed&&d==proposed))p=Math.max(p,-duel);
        int next=g.next[v][d];
        boolean shortRun=!enter(next,2,len);
        path[2]=next;
        boolean hit=h.invincible&&g.cells[v]==BLOCK||confirmed&&d==proposed;
        int follow=h.depth>=2?h.route[2]:-1;
        boolean liningUp=gold!=null&&d==proposed&&g.phase<.45&&follow>=0&&follow<4&&follow!=(d^2)
                &&gold.setup(v,d,1)>=1500&&enter(g.next[v][follow],2,len);
        if(!hit){
            if(!liningUp)p=Math.max(p,h.exposure[d]);
            if(shortRun&&!liningUp){
                if(pickup(v)||pickup(g.at))p=Math.max(p,2350);
                else if(d!=g.dir||g.edge(v)==0)p=Math.max(p,1180);
            }else if(!shortRun&&pickup(v)&&!enter(g.next[next][d],3,len)){
                p=Math.max(p,920);
            }
            if(d!=g.dir&&g.phase>.54){
                int missed=g.next[g.at][g.dir];
                if(h.open(missed)&&!h.open(g.next[missed][d]))p=Math.max(p,830);
            }
            if((v%COL==0||v%COL==COL-1)&&(v/COL==0||v/COL==ROW-1))p=Math.max(p,1680);
            if(retreat>=0&&d!=retreat&&!liningUp)p=Math.max(p,3100);
            if(!liningUp&&closingPocket(d))p=Math.max(p,2950);
            if(!liningUp&&d==g.dir&&losingRace())p=Math.max(p,2450);
        }
        p=Math.max(p,spaceLoss(1,len,traded));
        explore(1,len,p,d==proposed&&h.depth>=1&&h.route[1]==d,traded);
    }

    // Enumerate non-reversing escape continuations independently of the beam.
    // One safe continuation suffices. Never use an unverified pickup as proof
    // of future invulnerability, or reuse a simulated segment as empty space.
    private void explore(int t,int len,int worst,boolean planned,int traded){
        if(worst>=loss[root])return;
        int u=path[t],d=moves[t];
        if(t==LOOK){
            // A five-cell passage can end against our own fresh body. A
            // possible crossing by a rival is preferable to this certain
            // collision, even when both directions have a high risk score.
            int loss=sealed(t,len)?16600:spaceLoss(t,len,traded);
            record(t,Math.max(worst,loss),planned);
            return;
        }
        boolean any=false;
        int preferred=planned&&h.depth>t?h.route[t+1]:d;
        if(t==1&&root==retreat&&root!=proposed)preferred=g.dir^2;
        for(int n=-1;n<3;n++){
            int turn=n<0?preferred:(d+(n==2?3:n))&3;
            if(n>=0&&turn==preferred)continue;
            boolean follow=planned&&h.depth>t&&preferred==turn;
            if(turn<0||turn>3||turn==(d^2)){
                if(follow)plannedLoss=BAD;
                continue;
            }
            int v=g.next[u][turn];
            if(!enter(v,t+1,len)){
                if(follow)plannedLoss=BAD;
                continue;
            }
            any=true;
            int value=Math.max(worst,risk(v,t+1));
            // Match Hunt's one trade per branch. Continuing through the
            // projected lane after contact is different from crossing it
            // before the hit. The visible opponent itself remains blocked.
            int cost=traded;
            if(cost==0&&gold!=null&&!h.invincible){
                int duel=gold.score(v,turn,t+1,len);
                if(duel>0)cost=gold.cost();
                else value=Math.max(value,-duel);
            }
            if(t<=2&&turn!=d&&d!=moves[t-1]&&pickup(u))value=Math.max(value,900);
            if(follow&&t<=2)plannedLoss=Math.max(plannedLoss,value);
            path[t+1]=v;moves[t+1]=turn;
            explore(t+1,len+growth(v),value,follow,cost);
            if(loss[root]<=worst)return;
        }
        if(!any)record(t,Math.max(worst,(sealed(t,len)?16600:9000)+(LOOK-t)*960),planned);
    }
    private boolean sealed(int t,int len){
        if(h.invincible)return false;
        for(int v:g.next[path[t]]){
            if(v<0||v==g.at||g.features[v]==ArcadeItems.SPIKE)continue;
            boolean ours=false;
            for(int j=1;j<t;j++)if(path[j]==v){ours=true;break;}
            if(ours)continue;
            // An untracked obstruction or an opponent might clear. Only
            // a fresh dated segment reliably seals the last square.
            if(g.cells[v]!=SELF||g.trail[v]<=0||g.trail[v]>g.steps
                    ||g.steps-g.trail[v]+t+1>=len-1)return false;
        }
        return true;
    }
    private void record(int t,int value,boolean planned){
        if(planned)plannedLoss=Math.max(plannedLoss,value);
        if(value>=loss[root])return;
        loss[root]=value;depth[root]=t;
        System.arraycopy(moves,1,exit[root],1,t);
    }

    private int spaceLoss(int t,int len,int traded){
        // Flood after laying down this path. Only an old, timestamped tail
        // may open the exit of a pocket, and growth delays its release.
        // Score room using the post-trade size, but never release our
        // physical tail early based on a hit that has not happened yet.
        if(++stamp==0){Arrays.fill(seen,0);stamp=1;}
        for(int j=0;j<=t;j++)seen[path[j]]=stamp;
        int remaining=Math.max(5,len-traded);
        int limit=Math.min(N,Math.max(16,remaining*2+4));
        int end=1;queue[0]=path[t];eta[path[t]]=t;
        for(int i=0;i<end;i++){
            int u=queue[i],when=eta[u]+1;
            for(int v:g.next[u]){
                if(v<0||seen[v]==stamp||yellow(v)||!h.open(v)&&!released(v,when,len))continue;
                if(when<=4&&risk(v,when)>=3150)continue;
                seen[v]=stamp;eta[v]=when;queue[end++]=v;
                if(end>=limit)return 0;
            }
        }
        if(end<=3)return 8350;
        if(end<remaining+2)return 4900+Math.min(2300,90*(remaining+2-end));
        if(end<Math.max(10,remaining+remaining/3))return 1140;
        return 0;
    }
}
