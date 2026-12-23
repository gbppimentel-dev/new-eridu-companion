package dev.gbppimentel.zzz;

import java.util.Arrays;
import static dev.gbppimentel.zzz.ArcadeGrid.*;

/** Synthetic checks for forced turns, blocked lanes and planner integration. */
final class ArcadeInterceptTest {
    private final ArcadeGrid b=new ArcadeGrid();
    private final ArcadeHunt h=new ArcadeHunt();
    private final ArcadeIntercept probe=new ArcadeIntercept();
    private int checks;
    private long time;
    private ArcadeInterceptTest(){h.grid=b;b.steps=100;}
    private void expect(boolean ok,String message){
        if(!ok)throw new AssertionError(message);
        checks++;
    }
    private void clear(){
        Arrays.fill(b.features,0);Arrays.fill(b.cells,OPEN);Arrays.fill(h.loot,0);
        Arrays.fill(b.danger,0);Arrays.fill(b.risk,0);Arrays.fill(b.crossing,0);
        Arrays.fill(b.trail,0);
        b.length=b.minBody=27;b.motion.covered=h.invincible=false;
        b.dir=0;b.turn=-1;b.phase=.1;b.steps++;
    }
    private void mine(int x,int y){
        b.cells[id(x,y)]=WALL;b.features[id(x,y)]=ArcadeItems.SPIKE;
    }
    private void place(int pos,int tip,int dir){
        b.at=pos;b.cells[pos]=SELF;
        int neck=b.next[tip][dir^2];
        b.cells[tip]=b.cells[neck]=BLOCK;
        h.loot[tip]=ArcadeLoot.TROPHY;h.loot[neck]=ArcadeLoot.BODY;
    }
    private void sample(){
        h.gold.update(b,h.loot,time+=175,h.invincible);
        probe.update(h);
    }
    private void layout(boolean wall,boolean previous){
        clear();
        if(wall){
            for(int x=27;x<=28;x++)for(int y=14;y<=15;y++)mine(x,y);
            int x=previous?25:26;
            for(int j=22;j<x;j++)b.cells[id(j,10)]=SELF;
            place(id(x,10),id(x,13),previous?1:0);
        }else{
            for(int x=16;x<=17;x++)for(int y=21;y<=22;y++)mine(x,y);
            for(int j=11;j<19;j++)b.cells[id(j,19)]=SELF;
            b.cells[id(15,20)]=BEAN;
            place(id(previous?18:19,19),id(15,previous?22:21),previous?0:3);
        }
    }
    private int get(int d){return probe.value(b.next[b.at][d],d,1);}
    private void checkPlan(boolean wall){
        String expected=wall?"RRD":"DLL";
        int d=wall?0:1;
        expect(get(d)>0,"missing lane "+expected);
        for(int i=0;i<4;i++)if(i!=d)expect(get(i)<get(d),"ambiguous opener "+expected);
        int v=b.at;
        for(int i=1;i<=3;i++){
            int move=probe.direction(d,i);
            expect(move=="RDLU".indexOf(expected.charAt(i-1)),"unexpected route "+expected+" at step "+i);
            v=b.next[v][move];
            expect(v>=0&&b.safe(v),"blocked lane "+expected);
            if(i>1)expect(probe.value(v,move,i)==0,"single credit per path");
        }
        expect(probe.direction(d,4)==-1,"end of prediction");
        expect(!h.gold.allow(h.gold.head()),"a rollout cannot authorize a clash");
    }
    private void prepare(boolean wall){
        layout(wall,true);sample();layout(wall,false);
    }
    private void synthetic(){
        for(int i=0;i<2;i++){
            boolean wall=i==1;
            prepare(wall);sample();checkPlan(wall);
            sample();expect(get(wall?0:1)==0,"stale frame");
        }
        prepare(false);b.features[id(19,20)]=ArcadeItems.SPIKE;sample();
        expect(get(1)==0,"no mine crossing");
        prepare(false);b.cells[id(19,20)]=SPEED;sample();
        expect(get(1)==0,"no unmodeled speed changes");
        prepare(false);b.danger[id(19,20)]=5;sample();
        expect(get(1)==0,"no fresh rival conflict");
        prepare(false);b.length=8;sample();expect(get(1)==0,"short player");
        prepare(false);b.motion.covered=true;sample();expect(get(1)==0,"no blind chase");
        prepare(false);h.invincible=true;sample();expect(get(1)==0,"no star chase");
        prepare(false);b.turn=0;sample();expect(get(1)==0,"pending turn");
        prepare(false);Arrays.fill(h.loot,0);sample();expect(get(1)==0,"vanished opponent");
        prepare(false);b.cells[id(17,19)]=OPEN;sample();
        expect(probe.direction(1,2)!=2,"do not aim left into an unsealed lane");
        prepare(false);b.trail[id(17,19)]=b.steps-b.minBody+1;sample();
        expect(probe.direction(1,2)!=2,"retreating tail is not a wall");
        prepare(false);b.cells[id(18,21)]=BLOCK;sample();expect(get(1)==0,"no escape on bend");
        prepare(true);b.cells[id(27,11)]=BLOCK;sample();expect(get(0)==0,"no escape at wall");
        prepare(true);b.cells[id(28,14)]=BLOCK;b.features[id(28,14)]=0;sample();
        expect(get(0)==0,"rival is not a permanent wall");
        expect(probe.value(-1,2,1)==0&&probe.value(0,-1,1)==0&&probe.value(0,0,2)==0,"invalid query");
    }
    private void integrated(){
        int[] pixels=new int[W*540];
        for(int i=0;i<2;i++){
            boolean wall=i==1;
            layout(wall,true);sample();h.intercept.update(h);
            layout(wall,false);Arrays.fill(pixels,0);
            for(int v=0;v<N;v++)if(h.loot[v]!=0){
                int center=ay(v)*W+ax(v);
                for(int y=-7;y<=7;y++)Arrays.fill(pixels,center+y*W-7,center+y*W+8,
                        h.loot[v]==ArcadeLoot.TROPHY?0xffffff0d:0xffffb909);
            }
            int choice=h.decide(b,pixels,time+=175);
            expect(choice==(wall?0:1),"planner opener in "+(wall?"edge":"trail")+" lane, found "+choice);
            expect(h.intercept.value(b.next[b.at][choice],choice,1)>0,"lane preference reaches the planner");
            expect(h.duels==0,"no false duel");
        }
    }
    public static void main(String[] args){
        ArcadeInterceptTest test=new ArcadeInterceptTest();
        test.synthetic();test.integrated();
        System.out.println(test.checks+" forced-lane checks passed");
    }
}
