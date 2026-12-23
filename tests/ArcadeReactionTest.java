package dev.gbppimentel.zzz;
import static dev.gbppimentel.zzz.ArcadeGrid.*;
import java.util.Arrays;

final class ArcadeReactionTest {
    static int checks;
    static void check(boolean ok,String message){
        if(!ok)throw new AssertionError(message);
        checks++;
    }
    static void distribution(){
        ArcadeGrid b=new ArcadeGrid();
        ArcadeReaction r=new ArcadeReaction();
        double[] pr=new double[4],copy=new double[4];
        int y=id(14,12);
        for(int d=0;d<4;d++){
            int side=(d+1)&3;
            int step=DX[d]+COL*DY[d];
            b.at=y+6*step;
            for(int mask=0;mask<16;mask++){
                Arrays.fill(b.cells,OPEN);
                for(int a=0;a<4;a++)if((mask&(1<<a))!=0)b.cells[b.next[y][a]]=BLOCK;
                int choice=r.forecast(b,b.at,d^2,y,d,pr);
                double sum=0;
                for(int a=0;a<4;a++){
                    check((pr[a]>0)==(a!=(d^2)&&(mask&(1<<a))==0),"legal distribution");
                    sum+=pr[a];
                }
                check(Math.abs(sum-(choice<0?0:1))<1e-9,"sum");
                if(choice>=0)check(pr[choice]>0,"best legal");
            }
            Arrays.fill(b.cells,OPEN);
            r.forecast(b,b.at,side,y,d,pr);
            r.forecast(b,b.at,side^2,y,d,copy);
            check(pr[side]>copy[side]&&pr[side^2]<copy[side^2],"respond to steering");
            b.at=y+2*step;
            r.forecast(b,b.at,d^2,y,d,pr);
            b.at=y+8*step;
            r.forecast(b,b.at,d^2,y,d,copy);
            check(copy[d]>pr[d],"less direct at close range");
            int v=b.next[y][side];
            b.cells[v]=BEAN;r.forecast(b,b.at,d^2,y,d,pr);
            check(pr[side]>copy[side],"visible food");
            b.features[v]=ArcadeItems.SPIKE;r.forecast(b,b.at,d^2,y,d,pr);
            check(pr[side]==0,"never predict through spike");
            b.features[v]=0;
        }
    }
    static void observe(ArcadeHunt h,int y,int d,long t){
        ArcadeGrid b=h.grid;
        Arrays.fill(b.cells,OPEN);Arrays.fill(h.loot,0);b.cells[b.at]=SELF;
        int neck=b.next[y][d^2];
        b.cells[y]=b.cells[neck]=BLOCK;
        h.loot[y]=ArcadeLoot.TROPHY;h.loot[neck]=ArcadeLoot.BODY;
        h.gold.update(b,h.loot,t,false);
        h.reaction.update(h,t);
    }
    static void gates(){
        for(int d=0;d<4;d++)for(int mode=0;mode<7;mode++){
            ArcadeGrid g=new ArcadeGrid();ArcadeHunt h=g.hunt=new ArcadeHunt();h.grid=g;
            int y=id(14,12),step=DX[d]+COL*DY[d];
            g.at=y+6*step;g.dir=d^2;g.minBody=g.length=27;
            observe(h,y-step,d,10000);check(!h.reaction.ready,"first sighting");
            if(mode==1)g.motion.covered=true;
            if(mode==2)h.coasting=true;
            if(mode==3)h.invincible=true;
            if(mode==4)g.at=y+step;
            observe(h,mode==5?y-step:y,d,mode==6?10500:10170);
            check(h.reaction.ready==(mode==0),"observation "+mode);
            int[] prior=g.cells.clone();boolean hit=h.gold.allow(y);
            h.position.pursuing=true;Arrays.fill(h.reach,3);Arrays.fill(h.margin,32);
            Arrays.fill(h.arrival,2000);
            h.reaction.compare(h);
            check(Arrays.equals(prior,g.cells)&&hit==h.gold.allow(y),"collision checks unchanged");
            check(h.reaction.value(1,1,3)==0,"two plies only");
            int sum=0;
            for(int a=0;a<4;a++)for(int c=0;c<4;c++)sum+=Math.abs(h.reaction.value(a,c,2));
            check(mode==0?sum>0:sum==0,"active branches only");
            h.reaction.update(h,10170);
            check(!h.reaction.ready&&h.reaction.value(d,d,1)==0,"drop repeated sample");
        }
    }
    public static void main(String[] args){
        distribution();gates();
        System.out.println(checks+" reaction checks passed");
    }
}
