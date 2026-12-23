package dev.gbppimentel.zzz;

import static dev.gbppimentel.zzz.ArcadeGrid.*;

/** Predict the moving diamond's position at each candidate pickup time.
 * This is a scoring hint. It never changes the observed board or opens a tile.
 */
final class ArcadeGem {
    // In the Thor recordings a new diamond first changed tile after about
    // 250 ms, then advanced one tile per second. The first wave went up,
    // later waves also moved horizontally. Prefer observed motion immediately.
    private static final int STEP=1000, FIRST=250;
    private int tile=-1,dir,readings;
    private long time,seen,crossing;
    private boolean credible,measured;
    private double period,lead;

    int current(){return credible?tile:-1;}

    int target(int eta){
        if(!credible||eta<0)return -1;
        long arrival=time+Math.round((eta+lead)*period);
        if(arrival<crossing)return tile;
        int stride=(dir&1)==0?1:COL,limit=stride==1?COL-1:ROW-1;
        int from=stride==1?tile%COL:tile/COL;
        long steps=1+(arrival-crossing)/STEP;
        // Bounce at the border without indexing a cell outside the grid.
        int pos=(int)(((dir<2?from:2*limit-from)+steps)%(2*limit));
        if(pos>limit)pos=2*limit-pos;
        return tile+(pos-from)*stride;
    }

    private boolean visible(ArcadeGrid g,int v){
        return v>=0&&g.cells[v]==DIAMOND&&g.features[v]!=ArcadeItems.SPIKE
                &&g.features[v]!=ArcadeItems.HEAD;
    }

    void update(ArcadeGrid g,long now){
        if(g==null||now<time||now-seen>560){
            tile=-1;credible=false;
            if(g==null)return;
        }
        time=now;period=g.motion.periodMs();
        lead=Math.max(.10,Math.min(1.15,1.0-g.phase));
        int count=0,cell=-1,exact=-1,strong=0;
        for(int v=0;v<N;v++){
            if(!visible(g,v))continue;
            count++;cell=v;
            if(g.features[v]==ArcadeItems.DIAMOND){strong++;exact=v;}
        }
        // Score flashes can paint several turquoise squares at once.
        // Resolve them only with a unique feature or an existing track.
        if(strong==1)cell=exact;
        else if(count>1){
            cell=visible(g,tile)?tile:-1;
            if(credible&&now>=crossing-180){
                int next=g.next[tile][dir];
                if(visible(g,next))cell=next;
            }
        }
        if(cell<0){
            // One lost observation must not reverse an approach. A body
            // over the last diamond or a collected pickup ends it at once.
            if(!credible||now-seen>280||tile==g.at||!g.safe(tile)
                    ||g.features[tile]==ArcadeItems.SPIKE||g.features[tile]==ArcadeItems.HEAD){
                tile=-1;credible=false;
            }
            return;
        }
        if(cell==g.at){
            tile=-1;credible=false;return;
        }
        if(tile<0||g.minDistance(tile,cell)>1){
            dir=cell/COL==0?1:3;
            crossing=now+FIRST;
            readings=0;measured=credible=false;
        }else if(cell!=tile){
            dir=cell==tile+1?0:cell==tile+COL?1:cell==tile-1?2:3;
            long midpoint=seen+(now-seen)/2;
            if(measured&&Math.abs(midpoint-crossing)<300)
                midpoint=(midpoint+2*crossing)/3;
            crossing=midpoint+STEP;
            measured=true;
        }else if(now>crossing+120){
            // Reacquiring mid-step can invalidate the initial phase guess.
            crossing=now+FIRST;
        }
        tile=cell;seen=now;readings++;
        credible=strong==1||readings>=2;
    }
}
