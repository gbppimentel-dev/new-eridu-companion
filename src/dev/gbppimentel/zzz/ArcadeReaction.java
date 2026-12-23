package dev.gbppimentel.zzz;
import static dev.gbppimentel.zzz.ArcadeGrid.*;
import java.util.Arrays;

/**
 * Conditional logit over legal yellow moves. Fit to 1,730 visible single-tile
 * advances in 30 complete games. Features use only the current observation.
 * The second distribution conditions on each proposed player turn separately.
 * These probabilities rank paths. They never change occupancy or permit a hit.
 */
final class ArcadeReaction {
    static final int F=41;
    private static final double[] WTS={
        0.496,0.325,-0.567,-0.090,
        0.966,0.318,-0.026,-0.148,-0.368,-0.074,0.362,-0.432,0.024,-0.604,0.095,-0.144,0.053,
        0.112,0.252,0.240,-0.070,-0.376,-0.331,
        -0.575,-0.275,0.027,0.295,-0.257,-0.209,-0.326,0.308,
        1.468,0.632,0.308,0.343,0.073,0.064,
        -0.326,-0.380,-0.318,-0.259
    };
    private final double[] x=new double[F];
    private boolean clear(ArcadeGrid g,int v,int p,int y){
        return v>=0&&v!=p&&v!=y&&v!=g.at&&g.safe(v)&&g.features[v]!=ArcadeItems.SPIKE&&g.features[v]!=ArcadeItems.HEAD;
    }
    private int side(int a,int b,int d){
        return (a%COL-b%COL)*DX[d]+(a/COL-b/COL)*DY[d];
    }
    private static int bit(boolean b){return b?1:0;}
    private double[] features(ArcadeGrid g,int p,int d,int y,int q,int z){
        int v=g.next[y][z],gap=g.minDistance(y,p),forward=side(p,y,z),cross=Math.abs(side(p,y,(z+1)&3));
        int approach=side(y,p,d);
        int n=0,run=0,food=0,exits=0,free=0,rival=0;
        boolean straight=q==z;
        for(int k=0;k<4;k++){
            int w=g.next[v][k];
            if(!clear(g,w,p,y)){
                if(w>=0&&g.cells[w]==BLOCK&&w!=y)rival++;
                continue;
            }
            exits++;
            for(int a:g.next[w])if(a!=v&&clear(g,a,p,y))free++;
        }
        for(int w=v;run<7&&clear(g,w,p,y);w=g.next[w][z]){
            run++;
            if(food==0&&(g.cells[w]==BEAN||g.cells[w]==DIAMOND))food=run;
        }
        int out=g.next[v][z],edge=g.edge(v);
        int parallel=d==z?1:d==(z^2)?-1:0;
        int lateral=(z+1)&3;
        // Heading, relative bearing and distance-dependent pursuit.
        x[n++]=bit(straight);
        x[n++]=bit(z==d);
        x[n++]=bit(z==(d^2));
        x[n++]=bit(z==((q+1)&3));
        x[n++]=bit(forward>0);
        x[n++]=bit(forward==0);
        x[n++]=bit(forward>cross);
        x[n++]=bit(forward>0&&gap<=3);
        x[n++]=bit(forward>0&&gap<=5);
        x[n++]=bit(forward>0&&gap<=2);
        x[n++]=bit(forward>0&&cross==0);
        x[n++]=bit(forward>0&&cross==0&&gap<=3);
        x[n++]=bit(forward>0&&gap<=3&&approach>0);
        x[n++]=bit(forward>0&&gap<=4&&approach<=0);
        x[n++]=bit(forward>0&&gap<=6&&straight);
        x[n++]=bit(forward>0&&gap<=5&&parallel<0);
        x[n++]=bit(gap<=5&&parallel>0);
        // Alignment with projected player positions, including a late dodge.
        x[n++]=bit(forward+parallel>0);
        x[n++]=bit(forward+parallel*2>0);
        x[n++]=bit(forward+parallel*3>0);
        x[n++]=bit(forward-parallel>0);
        x[n++]=bit(forward+parallel>0&&gap<=3);
        x[n++]=bit(forward+parallel==1&&side(p,y,lateral)+DX[d]*DX[lateral]+DY[d]*DY[lateral]==0);
        // Clearance, food, edges, and adjacent bodies.
        x[n++]=bit(run==1);
        x[n++]=bit(run==2);
        x[n++]=bit(run>=4);
        x[n++]=bit(run>=6);
        x[n++]=bit(exits==0);
        x[n++]=bit(exits==1);
        x[n++]=bit(exits>=3);
        x[n++]=free*.2;
        x[n++]=bit(food==1);
        x[n++]=bit(food>0&&food<=3);
        x[n++]=bit(food>0);
        x[n++]=bit(edge==0);
        x[n++]=bit(edge==1);
        x[n++]=bit(edge>=4);
        x[n++]=bit(rival>0);
        x[n++]=bit(out>=0&&g.cells[out]==SELF);
        x[n++]=bit(out>=0&&g.cells[out]==BLOCK);
        x[n++]=bit(gap<=3&&straight);
        return x;
    }
    private double logit(ArcadeGrid g,int p,int d,int y,int q,int z){
        double[] f=features(g,p,d,y,q,z);
        double value=0;
        for(int k=0;k<F;k++)value+=f[k]*WTS[k];
        return value;
    }

    final double[] next=new double[4];
    private final double[] second=new double[4];
    private final int[] firstRisk=new int[4],bend=new int[16];
    private int previous=-1;
    private long last;
    int best=-1;
    boolean ready;

    int forecast(ArcadeGrid g,int p,int d,int y,int q,double[] output){
        double sum=0;
        int pick=-1;
        for(int z=0;z<4;z++){
            int v=g.next[y][z];
            output[z]=0;
            if(z==(q^2)||!clear(g,v,p,y))continue;
            output[z]=Math.exp(logit(g,p,d,y,q,z)); sum+=output[z];
            if(pick<0||output[z]>output[pick])pick=z;
        }
        if(sum>0)for(int z=0;z<4;z++)output[z]/=sum;
        return pick;
    }
    void update(ArcadeHunt h,long now){
        ready=false;best=-1;
        Arrays.fill(firstRisk,0);Arrays.fill(bend,0);Arrays.fill(next,0);
        ArcadeGrid g=h.grid;
        int y=h.gold.head(),q=h.gold.dir();
        if(y<0||q<0||g.motion.covered||g.motion.periodMs()<150||h.coasting||h.invincible||
            h.loot[y]!=ArcadeLoot.TROPHY||h.gold.cost()<2||h.gold.veering()||h.gold.allow(y)){
            previous=-1;return;
        }
        boolean recent=previous>=0&&now>last&&now-last<=290&&g.minDistance(previous,y)<=2&&previous!=y;
        previous=y;last=now;
        if(!recent||g.minDistance(g.at,y)>13||g.at==y)return;
        best=forecast(g,g.at,g.dir,y,q,next);
        ready=best>=0;
    }

    // Two plies, at most three yellow moves and three player turns per ply.
    // Prefer a lane ahead of a predicted dodge, with a clear second exit.
    // Maintain separation if another rival is already on a collision course.
    void compare(ArcadeHunt h){
        if(!ready)return;
        ArcadeGrid g=h.grid;
        int y=h.gold.head(),gap=g.minDistance(g.at,y);
        if(gap>10||h.position.yielding()||h.gold.advanceTile()>=0)return;
        boolean press=h.position.pursuing&&g.minBody>=Math.max(14,h.gold.cost()+8);
        for(int d=0;d<4;d++){
            int v=g.next[g.at][d];
            if(d==(g.dir^2)||!h.open(v)||h.gold.score(v,d,1,g.minBody)>0||h.loot[v]!=0)continue;
            boolean room=press&&h.margin[d]>=14&&g.edge(v)>=2&&h.exposure[d]==0&&
                h.race[d]<1100&&h.threats.penalty(v,1)<600&&g.danger[v]==0&&h.arrival[v]>=320;
            for(int a=0;a<4;a++){
                if(next[a]<.025)continue;
                int u=g.next[y][a];
                if(u==v){
                    firstRisk[d]+=(int)(next[a]*5800);
                    continue;
                }
                if(forecast(g,v,d,u,a,second)<0)continue;
                for(int c=0;c<4;c++){
                    double prob=next[a]*second[c];
                    if(prob<.02)continue;
                    int w=g.next[u][c];
                    if(w==v)firstRisk[d]+=(int)(prob*3900);
                    for(int e=0;e<4;e++){
                        int z=g.next[v][e],k=4*d+e;
                        if(e==(d^2)||!h.open(z))continue;
                        if(z==w||z==u){
                            bend[k]-=(int)(prob*(z==w?5100:3900));
                            continue;
                        }
                        if(!room||h.reach[z]<2||g.edge(z)<2||g.danger[z]>0||h.arrival[z]<380||
                            h.threats.penalty(z,2)>=600||h.loot[z]!=0)continue;
                        int ahead=side(z,w,c),offset=Math.abs(side(z,w,(c+1)&3));
                        if(ahead<1||ahead>5||offset<1||offset>3)continue;
                        int exits=0;
                        for(int b:g.next[z])if(b!=v&&h.open(b)&&g.danger[b]==0&&h.arrival[b]>=400)exits++;
                        if(exits<2)continue;
                        // The parallel approach holds the exit. Favor moving
                        // along the rival's lane over turning into its tail.
                        int gain=2250-320*Math.abs(ahead-3)-400*(offset-1);
                        if(e==c)gain+=800;
                        if(e==(c^2)&&ahead<=2)gain/=3;
                        bend[k]+=(int)(prob*gain);
                    }
                }
            }
        }
    }
    int value(int first,int d,int eta){
        if(!ready||first<0||first>3||d<0||d>3)return 0;
        return eta==1?-firstRisk[first]:eta==2?bend[first*4+d]:0;
    }
}
