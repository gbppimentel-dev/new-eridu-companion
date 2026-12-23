package dev.gbppimentel.zzz;

import java.util.Arrays;
import static dev.gbppimentel.zzz.ArcadeGrid.*;

/**
 * Look for a safe approach to a yellow snake that will have only one way
 * out. A rollout is a steering preference only. ArcadeGold still has to see
 * the real opponent before the planner can enter an occupied square.
 */
final class ArcadeIntercept {
    private static final int LIMIT=6;
    private final int[] mark=new int[N], gain=new int[4], plan=new int[4], depth=new int[4];
    private ArcadeHunt hunt;
    private ArcadeGrid b;
    private int old=-1,oldDir=-1,oldStep,origin=-1;

    // One credit per search branch. Recompute the opener from a new frame.
    int value(int v,int d,int eta){
        return eta==1&&origin>=0&&v>=0&&d>=0&&d<4&&b.next[origin][d]==v?gain[d]:0;
    }

    // Useful for diagnostics. Never execute a stored sequence without new observations.
    int direction(int first,int eta){
        if(first<0||first>=4||eta<1||eta>depth[first])return -1;
        return (plan[first]>>>(2*(eta-1)))&3;
    }

    void update(ArcadeHunt h){
        hunt=h;b=h.grid;origin=-1;
        Arrays.fill(gain,0);Arrays.fill(depth,0);
        int y=h.gold.head(),q=h.gold.dir();
        if(b==null||b.at<0||b.at>=N||b.dir<0||b.dir>3||h.invincible
                ||b.motion.covered||b.motion.periodMs()<150||y<0||q<0
                ||h.loot[y]!=ArcadeLoot.TROPHY||h.gold.cost()<2||h.gold.veering()||h.gold.allow(y)
                ||Math.min(b.minBody,b.length)<Math.max(12,h.gold.cost()+7)
                ||b.danger[y]>=5||h.threats.tier(y)!=0){
            old=-1;return;
        }
        int last=old,prior=oldDir,elapsed=b.steps-oldStep;
        old=y;oldDir=q;oldStep=b.steps;
        if(last<0||elapsed<0||elapsed>2||q==(prior^2)||last==y)return;
        // Require one or two measured advances, including a possible bend.
        int neck=b.next[y][q^2];
        if(neck<0||h.loot[neck]!=ArcadeLoot.BODY
                ||last!=neck&&b.next[last][prior]!=neck)return;
        if(b.minDistance(b.at,y)>2*LIMIT+1)return;
        origin=b.at;
        search(origin,b.dir,y,q,0,0,0);
    }

    private boolean open(int v){
        return v>=0&&mark[v]==0&&b.safe(v)&&v!=origin
                &&b.features[v]!=ArcadeItems.SPIKE&&b.features[v]!=ArcadeItems.HEAD
                &&hunt.threats.tier(v)==0;
    }
    private boolean safe(int v,int eta){
        return open(v)&&b.cells[v]!=SPEED&&hunt.loot[v]==0
                &&hunt.threats.penalty(v,eta)<900&&b.danger[v]<5
                &&(eta>1||b.crossing[v]<23&&b.risk[v]<20);
    }
    // Only solid boundaries can force a turn. A moving rival, a transient
    // wall reading, or a tail about to clear cannot seal a lane.
    private boolean solid(int v,int eta){
        if(v<0||mark[v]>0||b.features[v]==ArcadeItems.SPIKE)return true;
        return b.cells[v]==SELF&&(b.trail[v]==0||b.steps-b.trail[v]+eta+1<b.minBody);
    }
    private boolean exit(int p,int face,int eta){
        for(int d=(face+1)&3,k=0;k<2;k++,d^=2){
            int side=b.next[p][d];
            if(!safe(side,eta))continue;
            for(int choice=0;choice<4;choice++)
                if(choice!=(d^2)&&safe(b.next[side][choice],eta+1))return true;
        }
        return false;
    }

    // A confident first step can replace a straight-line guess. The
    // seal and escape tests still apply to every simulated encounter.
    private void search(int p,int d,int y,int q,int step,int path,int cost){
        int gap=b.minDistance(p,y),eta=step+1;
        if(step>=LIMIT||gap>2*(LIMIT-step)+1)return;
        int best=-1,move=-1,options=0,seals=0;
        for(int z=0;z<4;z++){
            if(z==(q^2))continue;
            int v=b.next[y][z];
            if(v==p||!open(v)){
                if(v!=p&&solid(v,eta))seals++;
                continue;
            }
            options++;
            boolean farther=b.minDistance(v,p)>gap;
            // At close range the yellow snake usually veers away. Ties often
            // follow the player's current heading, then the existing lane.
            int rank=(farther==(gap<=3)?4:0)+(z==d?2:0)+(z==q?1:0);
            if(step==0&&hunt.reaction.ready&&hunt.reaction.next[z]>=.58)rank+=10;
            if(rank>best){best=rank;move=z;}
        }
        if(move<0)return;
        int target=b.next[y][move];
        if(b.cells[target]==SPEED||hunt.loot[target]!=0||hunt.threats.penalty(target,eta)>=1200)return;
        mark[p]=1;mark[y]=-1;
        for(int z=0;z<4;z++){
            if(z==(d^2))continue;
            int v=b.next[p][z];
            if(!safe(v,eta))continue;
            if(eta==1&&(hunt.gold.score(v,z,1,b.minBody)!=0||b.turn>=0&&z!=b.turn))continue;
            int route=path|(z<<(2*step)),first=route&3;
            int tax=cost+(options>1?175:0)+(z==d?0:95)+(move==q?0:90);
            int separation=b.minDistance(v,target);
            if(separation<=1){
                // Same square or opposing heads just about to exchange tiles.
                // Leave a lateral escape before committing to the final step.
                if(eta<2||seals!=2||z!=(move^2)||separation==1&&b.next[v][z]!=target)continue;
                // A faster yellow may reach the meeting tile one frame ahead.
                // Reject a same-cell plan if it could turn out of that lane.
                if(separation==0&&(!solid(b.next[target][(z+1)&3],eta)
                        ||!solid(b.next[target][(z+3)&3],eta)))continue;
                if(!exit(separation==0?p:v,z,eta))continue;
                int score=8650-eta*670-tax;
                if(score>gain[first]){
                    gain[first]=score;plan[first]=route;depth[first]=eta;
                }
            }else if(eta<LIMIT)search(v,z,target,move,eta,route,tax);
        }
        mark[p]=mark[y]=0;
    }
}
