package dev.gbppimentel.zzz;

import java.util.Arrays;
import static dev.gbppimentel.zzz.ArcadeGrid.*;

/** Synthetic observations for the yellow wave and the planner's moving tail. */
final class ArcadePositionTest {
    private static final long START=31000, WAVE=START+112000;
    private static final int CENTER=id(15,13);
    private static int checks;
    private static void check(boolean condition,String label) {
        if(!condition)throw new AssertionError(label);
        checks++;
    }
    private static ArcadeHunt game(){
        ArcadeGrid g=new ArcadeGrid();
        ArcadeHunt h=new ArcadeHunt();
        h.grid=g;g.hunt=h;g.dir=0;g.at=id(8,13);g.steps=100;
        g.length=g.minBody=20;
        h.position.update(h,START);
        return h;
    }
    private static void observe(ArcadeHunt h,long t,int tip,int heading,int length){
        ArcadeGrid g=h.grid;
        for(int i=0;i<N;i++)if(h.loot[i]!=0){
            h.loot[i]=0;
            g.cells[i]=OPEN;
        }
        for(int i=0;i<length;i++){
            h.loot[tip]=i==0?ArcadeLoot.TROPHY:ArcadeLoot.BODY;
            g.cells[tip]=BLOCK;
            tip=g.next[tip][heading^2];
        }
        h.gold.update(g,h.loot,t,h.invincible);
        h.position.update(h,t);
    }
    private static void rivalCorridor(){
        ArcadeHunt h=game();
        ArcadeGrid g=h.grid;
        g.at=id(10,12);
        int red=id(8,13),yellow=id(13,13);
        int[] pixels=new int[W*540];
        for(int v=red-1;v<=red;v++){
            g.cells[v]=BLOCK;
            for(int y=-6;y<=6;y++){
                int z=(ay(v)+y)*W+ax(v);
                Arrays.fill(pixels,z-6,z+7,0xff0000);
            }
        }
        g.features[red]=ArcadeItems.HEAD;
        h.threats.update(g,pixels,WAVE);
        observe(h,WAVE,yellow,2,2);
        check(h.position.corridor(id(10,13),1,1)<0,"keep the lane clear");
        check(h.position.corridor(id(10,11),3,1)>0,"turn away from a meeting");
        check(h.position.corridor(id(10,11),3,5)==0,"near-term meeting only");
        g.cells[id(11,13)]=SELF;
        h.position.update(h,WAVE+100);
        check(h.position.corridor(id(10,11),3,1)==0,"a trail divides the rivals");
        g.cells[id(11,13)]=OPEN;
        g.minBody=g.length=8;
        // The red snake travels right, yellow travels down. Both are
        // three steps from (11,13). The player is too short for a duel.
        observe(h,WAVE+150,id(11,10),1,2);
        check(!h.position.pursuing&&!h.gold.allow(id(11,10)),"no short duel");
        check(h.position.corridor(id(11,12),0,1)<0,"stay out of yellow approach");
        check(h.position.corridor(id(9,13),2,1)<0,"stay out of red approach");
        check(h.position.corridor(id(9,12),2,1)>0,"retreat to open ground");
        g.cells[id(11,11)]=SELF;
        h.position.update(h,WAVE+175);
        check(h.position.corridor(id(9,12),2,1)==0,"crossing disrupted");
        g.cells[id(11,11)]=OPEN;
        observe(h,WAVE+190,id(11,12),1,2);
        check(h.position.corridor(id(9,12),2,1)==0,"mismatched arrival times");
        observe(h,WAVE+200,-1,0,0);
        check(h.position.corridor(id(10,11),3,1)==0,"do not route around a vanished tip");
    }
    private static void rivalsNearYellow(){
        for(int color:new int[]{0xff0000,0xff00ff,0x6d40f5}){
            ArcadeHunt h=game(); ArcadeGrid g=h.grid;
            g.at=id(10,9);
            int tip=id(12,13),rival=id(9,13);
            int[] px=new int[W*540];
            for(int v=rival-1;v<=rival;v++){
                g.cells[v]=BLOCK;
                for(int y=-6;y<=6;y++){
                    int z=(ay(v)+y)*W+ax(v);
                    Arrays.fill(px,z-6,z+7,color);
                }
            }
            g.features[rival]=ArcadeItems.HEAD;
            h.threats.update(g,px,WAVE);
            observe(h,WAVE,tip,2,2);
            check(h.position.yielding(),"nearby rivals");
            check(h.position.separate(id(11,13),0,1)<0,"avoid crossing between rivals");
            check(h.position.separate(id(10,8),3,1)>0,"position beyond both rivals");
            check(h.position.separate(id(10,8),3,4)==0,"short horizon");
            g.cells[id(10,13)]=SELF;
            h.position.update(h,WAVE+100);
            check(!h.position.yielding(),"own tail already divides rivals");
            g.cells[id(10,13)]=OPEN;
            g.at=id(12,11);
            h.position.update(h,WAVE+130);
            check(!h.position.yielding(),"closer player");
            observe(h,WAVE+150,-1,0,0);
            check(!h.position.yielding(),"vanished yellow");
        }
    }
    private static void earlierExit(){
        for(int situation=0;situation<6;situation++){
            ArcadeHunt h=game(); ArcadeGrid g=h.grid;
            int tip=id(14,13),rival=id(7,13);
            int[] px=new int[W*540];
            for(int v=rival-1;v<=rival;v++){
                g.cells[v]=BLOCK;
                for(int y=-6;y<=6;y++){
                    int z=(ay(v)+y)*W+ax(v);
                    Arrays.fill(px,z-6,z+7,0xff0000);
                }
            }
            g.at=id(9,12);g.features[rival]=ArcadeItems.HEAD;
            h.threats.update(g,px,WAVE);
            observe(h,WAVE,situation==1?tip-1:tip+1,situation==1?0:2,2);
            check(!h.position.yielding(),"one frame never proves an approach");
            g.at=id(10,12);
            if(situation==2)g.cells[id(10,13)]=SELF;
            if(situation==3)g.cells[id(10,10)]=SELF;
            if(situation==4){
                for(int x=9;x<=11;x++)g.cells[id(x,9)]=SELF;
                for(int y=10;y<=11;y++)g.cells[id(9,y)]=g.cells[id(11,y)]=SELF;
            }
            long next=WAVE+(situation==5?320:180);
            h.threats.update(g,px,next);
            observe(h,next,tip,situation==1?0:2,2);
            check(h.position.yielding()==(situation==0),"pair eligibility "+situation);
            if(situation==0){
                check(h.position.separate(id(10,11),3,1)>0,"favor two-tile escape");
                check(h.position.separate(id(10,13),1,1)<0,"avoid blocking rivals");
                check(!h.gold.allow(tip),"no new collision permission");
            }
        }
    }
    private static void distantPair(){
        int[] px=new int[W*540];
        int rival=id(6,13),tip=id(18,13),move=id(12,13);
        for(int v=rival-1;v<=rival;v++)for(int y=-6;y<=6;y++){
            int z=(ay(v)+y)*W+ax(v);
            Arrays.fill(px,z-6,z+7,0x6d40f5);
        }
        for(int i=0;i<6;i++){
            ArcadeHunt h=game();
            ArcadeGrid g=h.grid;
            g.at=id(11,12);
            g.cells[rival]=g.cells[rival-1]=BLOCK;
            g.features[rival]=ArcadeItems.HEAD;
            h.threats.update(g,px,WAVE);
            observe(h,WAVE,tip+1,2,2);
            g.at=id(12,12);
            if(i==1)g.cells[move]=SELF;
            if(i==2)g.cells[id(14,13)]=WALL;
            if(i==3)g.dir=3;
            if(i==4)g.motion.covered=true;
            long t=WAVE+(i==5?400:180);
            h.threats.update(g,px,t);
            observe(h,t,tip,2,2);
            check((h.position.value(move,1,1)==5200)==(i==0),"distant pair approach "+i);
            check(!h.position.yielding()&&!h.gold.allow(tip),"no premature exit or contact "+i);
            check(h.position.value(move,1,2)!=5200,"rescore next step "+i);
        }
    }
    private static void leadPair(){
        int[] px=new int[W*540];
        for(int d=0;d<4;d++){
            Arrays.fill(px,0);
            int step=DX[d]+COL*DY[d],side=DX[(d+1)&3]+COL*DY[(d+1)&3];
            int player=id(14,12),tip=player-3*step,rival=player+9*step;
            for(int v:new int[]{rival,rival+step})for(int y=-6;y<=6;y++){
                int z=(ay(v)+y)*W+ax(v);
                Arrays.fill(px,z-6,z+7,0x6d40f5);
            }
            for(int i=0;i<12;i++){
                ArcadeHunt h=game();
                ArcadeGrid g=h.grid;
                g.dir=d;g.at=player-step;
                g.cells[rival]=g.cells[rival+step]=BLOCK;
                g.features[rival]=ArcadeItems.HEAD;
                h.threats.update(g,px,WAVE);
                observe(h,WAVE,tip-step,d,2);
                g.at=player;
                if(i==1)g.cells[player+step]=WALL;
                if(i==2)g.cells[player+2*step]=SELF;
                if(i==3)g.dir=d^2;
                if(i==4)g.motion.covered=true;
                if(i==5)g.cells[player+step+side]=g.cells[player+step-side]=WALL;
                if(i==6)h.invincible=true;
                if(i==7)g.danger[player+step]=1;
                if(i==8)g.cells[player+5*step]=WALL;
                if(i==9)g.minBody=10;
                if(i==10)h.coasting=true;
                long t=WAVE+(i==11?400:180);
                h.threats.update(g,px,t);
                observe(h,t,tip,d,2);
                check((h.position.value(player+step,d,1)==5200)==(i==0),"lead pair "+d+" case "+i);
                check(!h.gold.allow(tip),"lead pair must never grant contact");
                check(h.position.value(player+step,d,2)!=5200,"lead pair expires after one step");
            }
        }
    }
    private static void staging(){
        leadPair();
        distantPair();
        earlierExit();
        rivalsNearYellow();
        rivalCorridor();
        ArcadeHunt h=game();
        ArcadePosition p=h.position;
        p.update(h,START+110499);
        check(!p.waiting&&!p.pursuing&&p.value(CENTER,0,1)==0,"no early staging");
        p.update(h,WAVE);
        check(p.waiting&&!p.pursuing,"central staging before the expected wave");
        int central=p.value(CENTER,0,1);
        check(central>p.value(id(6,13),0,1)&&central>p.value(id(15,22),0,1),"both central axes");
        check(central>p.value(CENTER,0,5)&&p.value(CENTER,0,8)==0,"bounded staging horizon");
        check(h.gold.head()<0&&!h.gold.allow(CENTER)&&h.duels==0,"timing cannot create an opponent");
        p.update(h,START+118300);
        check(!p.waiting&&!p.pursuing&&p.value(CENTER,0,1)==0,"stop waiting after a missed wave");

        h=game();
        int[] pixels=new int[W*540];
        int forward=h.grid.next[h.grid.at][0];
        h.grid.cells[forward]=SELF;
        h.grid.trail[forward]=h.grid.steps-h.grid.length;
        int chosen=h.decide(h.grid,pixels,WAVE);
        check(h.position.waiting&&chosen>=0&&chosen!=0&&h.open(h.grid.next[h.grid.at][chosen]),
                "a central target cannot force immediate entry into the tail");
    }
    private static void approach(int d){
        ArcadeHunt h=game();
        ArcadeGrid g=h.grid;
        ArcadePosition p=h.position;
        int step=DX[d]+COL*DY[d],side=(d+1)&3,lateral=DX[side]+COL*DY[side];
        int ahead=CENTER+3*step,parallel=ahead+lateral;
        g.dir=d;g.at=CENTER+5*step+2*lateral;
        p.update(h,WAVE);
        observe(h,WAVE+100,CENTER-step,d,2);
        observe(h,WAVE+260,CENTER,d,2);
        check(p.pursuing&&!p.waiting,"tracking supersedes staging "+d);
        check(p.value(ahead,d^2,1)>p.value(ahead,d,1),"face the incoming lane "+d);
        check(p.value(parallel,d,1)>p.value(CENTER-3*step+lateral,d,1),"parallel lead over trailing "+d);
        check(p.value(parallel,side^2,1)>p.value(parallel,side,1),"close the side gap "+d);
        check(p.value(parallel,d,1)>p.value(parallel,d,6)&&p.value(parallel,d,8)==0,"bounded pursuit "+d);
        int near=CENTER+step+lateral,lead=CENTER+7*step+lateral;
        check(p.value(lead,d,1)>p.value(near,d,1),"favor an actual lead at arrival "+d);
        int open=p.value(lead,d,1);
        g.cells[CENTER+step]=WALL;
        p.update(h,WAVE+260);
        check(p.value(lead,d,1)<open,"discount obstructed projected lane "+d);
        g.cells[CENTER+step]=OPEN;
        p.update(h,WAVE+260);
        check(!h.open(CENTER)&&!h.open(CENTER-step)&&!h.gold.allow(CENTER),"no side contact "+d);
        observe(h,WAVE+430,-1,d,0);
        check(p.pursuing&&p.value(parallel,d,1)>0,"retain alignment through one missed sighting "+d);
        check(h.gold.head()<0&&!h.gold.allow(CENTER)&&h.gold.score(CENTER,d^2,1,g.length)==0,
                "cached alignment cannot authorize a collision "+d);
        g.cells[CENTER]=BLOCK;
        check(!h.open(CENTER)&&!h.future(CENTER,4,g.length),"a replacement rival stays blocked "+d);
        p.update(h,WAVE+531);
        check(!p.pursuing&&!p.waiting&&p.value(parallel,d,1)==0,"expire the lost track "+d);
    }
    private static void shoulder(int d){
        ArcadeHunt h=game();ArcadeGrid g=h.grid;
        int step=DX[d]+COL*DY[d],side=(d+3)&3,lateral=DX[side]+COL*DY[side];
        int y=CENTER;g.dir=d^2;g.minBody=g.length=24;
        g.at=y+2*step+lateral;
        observe(h,WAVE,y-step,d,2);
        observe(h,WAVE+180,y,d,2);
        int approach=y+step+lateral;
        int score=h.position.value(approach,g.dir,1);
        check(score>2000,"align in adjacent lane "+d);
        check(!h.open(y)&&!h.gold.allow(y),"no contact pass "+d);
        g.cells[approach+lateral]=SELF;
        check(h.position.value(approach,g.dir,1)<score,"remove credit without side exit "+d);
        g.cells[approach+lateral]=OPEN;g.motion.covered=true;
        check(h.position.value(approach,g.dir,1)<score,"drop on lost sight "+d);
        g.motion.covered=false;g.cells[y+step]=WALL;
        h.position.update(h,WAVE+180);
        check(h.position.value(approach,g.dir,1)<score,"do not follow through an obstacle "+d);
        g.cells[y+step]=OPEN;
        observe(h,WAVE+360,-1,d,0);
        check(h.position.value(approach,g.dir,1)<score,"drop adjacent approach when the tip disappears "+d);
    }
    private static void disabled(){
        for(int scenario=0;scenario<4;scenario++){
            ArcadeHunt h=game();ArcadeGrid g=h.grid;
            if(scenario==0)g.length=11;
            if(scenario==1)g.minBody=11;
            if(scenario==2)h.invincible=true;
            if(scenario==3){
                int prior=g.at-1;
                g.motion.next(WAVE,true,ax(prior)+4,ay(prior),0,prior,false);
                g.motion.accelerated(WAVE);
                check(g.motion.periodMs()<155,"speed pickup active");
            }
            h.position.update(h,WAVE);
            check(!h.position.waiting&&h.position.value(CENTER,0,1)==0,"disable central staging "+scenario);
            observe(h,WAVE+100,CENTER,0,2);
            check(!h.position.pursuing&&!h.position.waiting&&h.position.value(CENTER+3,2,1)==0,
                    "disable pursuit "+scenario);
        }
        ArcadeHunt h=game();
        h.grid.minBody=h.grid.length=12;
        observe(h,START+2000,CENTER,0,6);
        check(!h.position.pursuing,"keep a reserve after a larger trade");
        h=game();h.grid.at=id(0,0);
        observe(h,WAVE,CENTER,0,2);
        check(h.position.value(CENTER+3,2,1)==0,"no distant chase bonus");
    }
    private static void departure(){
        ArcadeHunt h=game();ArcadeGrid g=h.grid;
        int tail=g.at+3,size=12;
        g.minBody=g.length=size;
        g.cells[tail]=SELF;g.trail[tail]=g.steps-(size-1);
        for(int growth:new int[]{0,1,5,6}){
            int release=3+growth;
            check(!h.future(tail,release-1,size+growth),"growth delays release "+growth);
            check(h.future(tail,release,size+growth),"departing segment becomes usable "+growth);
        }
        check(!h.open(tail)&&g.cells[tail]==SELF,"prediction leaves the current board intact");
        for(int age=0;age<=size+1;age++){
            g.trail[tail]=g.steps-age;
            check(!h.future(tail,1,size)&&!h.future(tail,2,size),"never enter the current tail in two moves "+age);
        }
        for(int stamp:new int[]{0,g.steps+1,g.steps-size-2}){
            g.trail[tail]=stamp;
            check(!h.future(tail,10,size),"reject missing, future or unrelated trail "+stamp);
        }
        g.trail[tail]=g.steps-size+1;
        for(int feature:new int[]{ArcadeItems.SPIKE,ArcadeItems.HEAD}){
            g.features[tail]=feature;
            check(!h.future(tail,5,size),"hazard on departing segment "+feature);
        }
        g.features[tail]=0;
        for(int item:new int[]{ArcadeLoot.TROPHY,ArcadeLoot.BODY,ArcadeLoot.STAR,ArcadeLoot.BOMB}){
            h.loot[tail]=item;
            check(!h.future(tail,5,size),"overlapping item or opponent "+item);
        }
        h.loot[tail]=0;
        g.cells[tail]=OPEN;g.features[tail]=ArcadeItems.SPIKE;
        check(!h.future(tail,5,size),"spike on otherwise open ground");
        g.cells[g.at]=SELF;g.trail[g.at]=g.steps-size+1;
        check(!h.future(g.at,5,size)&&!h.future(-1,5,size),"current tile and boundary stay closed");
    }
    private static void corridor(){
        ArcadeHunt h=game();ArcadeGrid g=h.grid;
        int a=g.at,tail=a+3;
        g.minBody=g.length=12;
        Arrays.fill(g.cells,WALL);
        for(int i=1;i<=7;i++)g.cells[a+i]=OPEN;
        g.cells[tail]=SELF;g.trail[tail]=g.steps-11;
        check(h.space(a+1,12)==7,"room beyond a departing segment");
        check(h.space(a+1,13)==2&&h.space(a+1,17)==2,"growth closes the same route");
        g.features[tail]=ArcadeItems.SPIKE;
        check(h.space(a+1,12)==2,"a spike prevents traversing the corridor");
        g.features[tail]=0;g.trail[tail]=g.steps-10;
        h.at[0]=a+1;h.parent[0]=-1;h.at[1]=a+2;h.parent[1]=0;
        h.depth=2;
        check(h.escapes(1,11)==1,"a possible trade cannot shorten the observed body early");
        h.depth=3;
        check(h.escapes(1,11)==6,"the exit opens once the observed body clears");
    }
    public static void main(String[] args){
        staging();disabled();
        for(int d=0;d<4;d++){approach(d);shoulder(d);}
        departure();corridor();
        System.out.println(checks+" yellow positioning and tail checks passed");
    }
}
