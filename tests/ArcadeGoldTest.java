package dev.gbppimentel.zzz;

import static dev.gbppimentel.zzz.ArcadeGrid.*;
import java.util.Arrays;

/** Synthetic heading, intercept timing and safety checks for the yellow snake. */
final class ArcadeGoldTest {
    private final ArcadeGrid b=new ArcadeGrid();
    private final ArcadeGold gold=new ArcadeGold();
    private final int[] loot=new int[N];
    private int checks;
    private void expect(boolean ok,String name){
        if(!ok)throw new AssertionError(name);
        checks++;
    }
    private void set(int x,int y,int dir,int size){
        gold.reset();
        b.at=id(x,y);b.dir=dir;b.length=b.minBody=size;b.phase=.5;
        b.steps=0;b.turn=-1;b.motion.covered=false;
        Arrays.fill(b.features,0);Arrays.fill(b.danger,0);
        Arrays.fill(b.crossing,0);Arrays.fill(b.risk,0);
        Arrays.fill(b.cells,OPEN);b.cells[b.at]=SELF;
        Arrays.fill(loot,0);
    }
    private void place(int head,int d,int size){
        for(int i=0;i<N;i++)if(loot[i]!=0){loot[i]=0;b.cells[i]=OPEN;}
        for(int i=0;i<size;i++){
            loot[head]=i==0?ArcadeLoot.TROPHY:ArcadeLoot.BODY;
            b.cells[head]=BLOCK;
            head=b.next[head][d^2];
        }
    }
    private void see(int head,int d,int size,long now){
        place(head,d,size);
        gold.update(b,loot,now,false);
    }
    private void approach(int head,int d){
        see(b.next[head][d^2],d,2,1000);
        see(head,d,2,1130);
    }
    private void directions(){
        for(int d=0;d<4;d++){
            int x=14,y=12,h=id(x,y),face=d^2;
            set(x+7*DX[d],y+7*DY[d],face,24);
            int v=id(x+4*DX[d],y+4*DY[d]);
            int first=b.next[b.at][face];
            see(b.next[h][face],d,2,1000);
            expect(gold.score(v,face,3,24)<=0,"single frame gives no reward");
            see(h,d,2,1130);
            expect(gold.head()==h&&gold.dir()==d&&gold.cost()==2,"heading and length "+d);
            expect(gold.score(v,face,3,24)>0,"opposed rendezvous "+d);
            expect(gold.setup(first,face,1)>0,"early approach "+d);
            expect(gold.setup(first,d,1)==0,"impossible reversal "+d);
            expect(gold.score(v,d,3,24)<0,"no tail attack "+d);
            expect(gold.score(v,(d+1)&3,3,24)<0,"no crossing "+d);
            expect(gold.score(v,face,1,24)<=0,"not reachable in one "+d);
            expect(gold.score(v,face,6,24)<=0,"too late "+d);
            expect(gold.score(v,face,3,3)<=0,"simulated length "+d);
            expect(!gold.allow(h)&&gold.noBoost(),"no static head chase "+d);
            set(x+DX[d],y+DY[d],face,24);
            approach(h,d);
            expect(gold.allow(h)&&gold.score(h,face,1,24)>0,"already face-to-face "+d);
            expect(!gold.allow(b.next[h][face])&&gold.score(h,d,1,24)<0,"neck protected "+d);
            expect(gold.score(h,face,2,24)<=0,"no extending current contact "+d);
        }
    }
    private void guards(){
        int h=id(10,12),v=id(14,12);
        set(17,12,2,8);approach(h,0);
        expect(gold.score(v,2,3,24)<=0,"short actual length");
        set(17,12,0,22);approach(h,0);
        expect(gold.score(v,2,3,22)<=0,"no instant reversal");
        set(17,12,2,22);b.cells[h+2]=WALL;approach(h,0);
        expect(gold.score(v,2,3,22)<=0,"wall blocks opponent");
        set(17,12,2,22);b.features[h+2]=ArcadeItems.SPIKE;approach(h,0);
        expect(gold.score(v,2,3,22)<=0,"mine blocks opponent");
        set(17,12,2,22);b.cells[v+1]=SELF;approach(h,0);
        expect(gold.score(v,2,3,22)<=0,"own trail blocks approach");
        set(17,12,2,22);b.danger[v]=5;approach(h,0);
        expect(gold.score(v,2,3,22)<=0,"crowded rendezvous");
        set(17,12,2,22);approach(h,0);
        gold.update(b,loot,1150,true);
        expect(gold.head()==-1&&gold.score(v,2,3,22)==0,"invincibility uses regular path");
        set(17,12,2,22);approach(h,0);
        Arrays.fill(loot,0);b.features[h]=ArcadeItems.HEAD;
        gold.update(b,loot,1200,false);
        expect(gold.head()==-1&&!gold.noBoost()&&gold.score(v,2,3,22)==0,"pink eliminated yellow");
        expect(gold.setup(v+2,2,1)==0,"no phantom target");
        set(17,12,2,22);approach(h,0);b.features[h]=ArcadeItems.HEAD;
        gold.update(b,loot,1200,false);
        expect(gold.head()==-1,"conflicting detection");
        set(17,12,2,22);approach(h,0);see(h,0,2,1480);
        expect(gold.score(v,2,3,22)<=0,"still image");
        set(17,12,2,22);see(h-1,0,2,1000);see(h,0,2,1900);
        expect(gold.score(v,2,3,22)<=0,"reset on time gap");
        set(17,12,2,22);see(h-5,0,2,1000);see(h,0,2,1080);
        expect(gold.score(v,2,3,22)<=0,"teleport");
        set(17,12,2,22);approach(h,0);see(h+COL,1,2,1270);
        expect(gold.dir()==1&&gold.score(v,2,3,22)<=0,"stale lane after turn");
        set(17,12,2,22);approach(h,0);see(h+1,0,1,1270);
        expect(gold.dir()==-1&&gold.score(v,2,3,22)<=0,"missing tail");
        set(17,12,2,22);approach(h,0);loot[h+COL]=ArcadeLoot.BODY;
        gold.update(b,loot,1210,false);
        expect(gold.dir()==-1,"forked body");
        set(17,12,2,22);approach(h,0);
        loot[h-1+COL]=ArcadeLoot.BODY;
        gold.update(b,loot,1210,false);
        expect(gold.dir()==0&&gold.cost()==3,"bent tail");
        set(23,12,2,12);see(id(15,12),0,10,1000);see(id(16,12),0,10,1130);
        expect(gold.score(id(20,12),2,3,12)<=0,"too little reserve after full trade");
        set(17,12,2,22);approach(h,0);
        expect(gold.score(-1,2,1,11)==0&&gold.score(N,2,1,11)==0&&gold.setup(0,-1,1)==0,"bounds");
        gold.reset();
        expect(gold.head()<0&&!gold.noBoost()&&!gold.allow(-1),"reset");
    }
    private void lane(){
        // Yellow travels right along the upper wall. Moving up from the
        // parallel lane, then turning left, meets its head three moves later.
        set(15,1,0,24);
        int h=id(10,0),corner=id(15,0),clash=id(13,0);
        approach(h,0);
        expect(gold.setup(corner,3,1)>0,"enter approaching wall lane");
        expect(gold.setup(corner,2,1)==0,"no sideways step through corner");
        expect(gold.score(clash,2,3,24)>0,"turn back into wall duel");
        expect(gold.score(clash,3,3,24)<0,"avoid lateral arrival in same place");
        set(15,1,0,24);
        b.cells[corner]=WALL;approach(h,0);
        expect(gold.setup(corner,3,1)==0&&gold.score(clash,2,3,24)<=0,"wall prevents turn");
        set(14,12,2,24);b.phase=.26;
        approach(id(10,12),0);
        expect(gold.score(id(13,12),2,1,24)>=0,"don't flee in the alignment step");
        expect(gold.score(id(13,12),3,1,24)<0,"avoid crossing from the side");
        expect(gold.score(id(12,12),2,2,24)>0,"two-step meet");
        b.phase=.82;approach(id(10,12),0);
        int aligned=gold.score(id(12,12),2,2,24);
        expect(aligned>0,"ahead of crossing");
        b.phase=.12;
        gold.update(b,loot,1150,false);
        expect(gold.score(id(12,12),2,2,24)<aligned,"phase alters alignment quality");
    }
    private void rate(){
        set(22,12,2,25);
        for(int i=0;i<=12;i++)see(id(4+i,12),0,2,1000+100L*i);
        expect(gold.rate()>9.5&&gold.rate()<10.1,"fast rate converges");
        set(22,12,2,25);
        for(int i=0;i<=12;i++)see(id(4+i,12),0,2,1000+190L*i);
        expect(gold.rate()>5&&gold.rate()<5.7,"slow rate converges");
        set(22,12,2,25);
        for(int i=0;i<=12;i++)see(id(4+i,12),0,2,1000+130L*i+(i%2)*19);
        expect(gold.rate()>7.1&&gold.rate()<8.4,"jitter tolerance");
    }
    private void corners(){
        // A leftward opponent turns north into the player’s lane.
        set(12,17,1,18);b.phase=.2;
        see(id(13,19),2,2,1000);
        b.at=id(13,17);b.dir=0;
        int h=id(13,18);
        see(h,3,2,1167);
        expect(gold.allow(h)&&gold.score(h,1,1,18)>0,"first observed turn into our lane");
        expect(gold.score(h,0,1,18)<0,"only opposite direction earns a duel");
        expect(gold.score(h,1,1,8)<0,"no underlength trade on corner");
        for(int scenario=0;scenario<4;scenario++){
            set(13,17,0,18);b.phase=.2;
            see(id(13,19),2,2,1000);
            if(scenario==0)b.phase=.7;
            if(scenario==1)b.turn=3;
            if(scenario==2)b.dir=3;
            if(scenario==3)b.danger[b.at]=5;
            see(h,3,2,1167);
            expect(!gold.allow(h),"unsafe corner "+scenario);
            b.turn=-1;
        }
        // The next example advances two cells over a bend in a single
        // capture interval. The visible neck resolves which way it turned.
        set(6,17,1,23);b.phase=.2;
        see(id(8,17),1,3,1000);
        b.at=id(6,18);
        see(id(7,18),2,3,1197);
        expect(gold.dir()==2&&gold.allow(id(7,18)),"diagonal turn into our lane");
        expect(gold.score(id(7,18),0,1,23)>0,"steer right into approaching left head");
        set(19,11,0,24);b.phase=.2;
        see(id(23,13),3,2,1000);see(id(18,11),0,2,1164);
        expect(!gold.allow(id(18,11)),"ignore impossible seven-cell jump");
        set(11,14,0,18);b.phase=.2;
        see(id(16,14),2,4,1000);see(id(15,14),0,2,1168);see(id(12,14),2,2,1362);
        expect(!gold.allow(id(12,14)),"reversed endpoints are not a stationary duel");
    }
    private void swapped(){
        // Both swaps occur along the previous axis of travel.
        // The previous head position lies behind both cells.
        set(22,9,1,18);b.phase=.2;
        see(id(7,11),0,2,1000);see(id(8,11),0,2,1201);
        see(id(9,11),2,2,1368);
        expect(gold.head()==id(10,11)&&gold.dir()==0,"horizontal neck label repaired");
        see(id(12,11),0,2,1718);see(id(13,11),0,2,1885);
        see(id(13,10),3,2,2103);see(id(13,9),1,2,2277);
        expect(gold.head()==id(13,8)&&gold.dir()==3,"vertical neck label repaired");
        see(id(13,8),3,2,2417);
        expect(gold.head()==id(13,8)&&gold.dir()==3,"stationary confirmation keeps heading");
        set(11,11,2,18);b.phase=.2;
        see(id(7,11),0,2,1000);see(id(8,11),0,2,1201);
        see(id(9,11),2,2,1368);
        expect(!gold.allow(id(10,11))&&gold.score(id(10,11),2,1,18)<0,"no inferred clash");
        see(id(10,11),0,2,1503);
        expect(!gold.allow(id(10,11)),"duplicates do not authorize a clash");
        set(17,11,2,18);b.phase=.2;
        see(id(8,11),0,2,1000);see(id(8,11),2,2,1170);
        expect(gold.head()==id(8,11)&&!gold.allow(id(8,11)),"ambiguous flip cannot advance tip");
    }
    private void positioning(){
        for(int d=0;d<4;d++){
            int turn=(d+1)&3;
            int x=14+8*DX[d]-4*DX[turn],y=12+8*DY[d]-4*DY[turn];
            int tip=id(14,12);
            set(x,y,d^2,20);b.phase=.2;
            approach(tip,d);
            int in=b.next[b.at][turn],out=b.next[b.at][turn^2];
            int gain=gold.pressure(in,turn,1);
            expect(gain>0&&gain>gold.pressure(out,turn^2,1),"close across lanes "+d);
            expect(gold.score(in,turn,1,20)==0&&gold.setup(in,turn,1)==0,"positioning is not contact");
            expect(gold.pressure(in,turn^2,1)==0,"heading must be reachable");
            expect(gold.pressure(in,turn,5)==0,"do not pay indefinitely");
            b.danger[in]=5;approach(tip,d);
            expect(gold.pressure(in,turn,1)==0,"no staging next to another rival");
            b.danger[in]=0;b.features[in]=ArcadeItems.SPIKE;approach(tip,d);
            expect(gold.pressure(in,turn,1)==0,"no staging on mine");
            b.features[in]=0;b.motion.covered=true;approach(tip,d);
            expect(gold.pressure(in,turn,1)==0,"no speculative chase under cover");
            b.motion.covered=false;b.length=b.minBody=8;approach(tip,d);
            expect(gold.pressure(in,turn,1)==0,"too short for pressure");
            gold.reset();expect(gold.pressure(in,turn,1)==0,"reset pressure");
        }
        int tip=id(10,12),in=id(10,7);
        set(10,6,0,24);
        b.cells[tip+1]=WALL;
        approach(tip,0);
        expect(gold.pressure(in,1,1)>=800,"prepare for wall-forced turn");
        expect(gold.pressure(in,1,1)>gold.pressure(b.at+1,0,1),"prefer opposing lane over shoulder");
        expect(!gold.allow(tip)&&gold.score(in,1,1,24)==0,"turn prediction never authorizes contact");
        b.cells[in]=SPEED;approach(tip,0);
        expect(gold.pressure(in,1,1)==0,"no bonus for an item changing speed or rivals");
        b.cells[in]=OPEN;
        b.cells[in-1]=b.cells[in+1]=WALL;approach(tip,0);
        expect(gold.pressure(in,1,1)==0,"avoid entering a narrow corridor");
        b.cells[in-1]=b.cells[in+1]=OPEN;
        b.cells[tip+COL]=b.cells[tip-COL]=WALL;approach(tip,0);
        expect(gold.pressure(in,1,1)==0,"no anticipation through a sealed box");
    }
    private static void paint(int[] pixels,int v,int color){
        int center=ay(v)*W+ax(v);
        for(int y=-7;y<=7;y++)Arrays.fill(pixels,center+y*W-7,center+y*W+8,color);
    }
    private void leadingTile(){
        for(int d=0;d<4;d++)for(int side:new int[]{(d+1)&3,(d+3)&3})for(int trial=0;trial<6;trial++){
            int tip=id(14,12);
            set(14+DX[d],12+DY[d],d^2,25);
            Arrays.fill(b.foodAge,0);
            int patch=b.next[tip][side],other=b.next[tip][side^2];
            see(b.next[tip][d^2],d,2,1000);
            b.cells[patch]=BEAN;b.foodAge[patch]=trial==1?2:1;
            if(trial==2)b.features[patch]=ArcadeItems.BEAN;
            if(trial==3){b.cells[other]=BEAN;b.foodAge[other]=1;}
            if(trial==4)b.motion.covered=true;
            if(trial==5)b.features[patch]=ArcadeItems.SPIKE;
            see(tip,d,2,1160);
            expect(gold.veering()==(trial==0),"only a single fresh unmarked patch "+trial);
            expect(gold.course()==(trial==0?side:d),"predicted turn direction");
            if(trial==0){
                expect(gold.advanceTile()==patch,"avoid emerging head");
                expect(!gold.allow(tip)&&!gold.allow(patch),"no direct hit during bend");
                expect(gold.score(patch,side^2,1,25)<0,"crossing a new bend is unsafe");
                expect(gold.head()==tip&&gold.dir()==d,"retain confirmed observation");
            }
            gold.reset();
            expect(gold.advanceTile()<0&&!gold.veering(),"drop the hint on loss");
        }
    }
    private void folded(){
        int[] p=new int[W*540];
        int z=id(8,20);
        paint(p,z,0xffffb503);paint(p,z+1,0xffffd504);
        paint(p,z+COL,0xffffff05);paint(p,z+COL+1,0xfffefd0a);
        ArcadeLoot.analyze(p,loot);
        for(int v:new int[]{z,z+1,z+COL,z+COL+1}){
            expect(loot[v]!=ArcadeLoot.STAR,"folded yellow must not look like a star");
            expect(ArcadeLoot.yellowFill(p,v),"do not count solid segments as beans");
        }
        ArcadeGrid g=new ArcadeGrid();g.dir=0;g.at=z-3;g.length=g.minBody=25;
        g.classify(p);
        ArcadeHunt h=new ArcadeHunt();
        h.decide(g,p,5000);
        for(int v:new int[]{z,z+1,z+COL,z+COL+1})
            expect(!g.safe(v)&&h.val[v]==0,"unconfirmed square is neither food nor a clash");
    }
    private void escapeRoutes(){
        folded();
        for(int d=0;d<4;d++){
            int tip=id(14,12),toward=d^2,side=(d+1)&3;
            set(14+2*DX[d],12+2*DY[d],toward,22);
            int target=b.next[tip][d];
            b.phase=.06;
            approach(tip,d);
            int exposed=gold.score(target,toward,1,b.length);
            expect(exposed>0,"open lane has some value "+d);
            b.cells[b.next[tip][side]]=SELF;
            gold.update(b,loot,1140,false);
            expect(gold.score(target,toward,1,b.length)>exposed,"prefer constrained contact "+d);
            int[] pixels=new int[960*540];
            Arrays.fill(pixels,0xff1ec6d9);
            int neck=b.next[tip][toward],adj=b.next[tip][side];
            paint(pixels,tip,0xffffff0d);paint(pixels,neck,0xffffb909);
            int k=ay(adj)*960+ax(adj);
            for(int y=-6;y<=6;y++)for(int x=-6;x<=6;x++)
                if(Math.abs(x)+Math.abs(y)<=6)pixels[k+960*y+x]=0xffffaf10;
            pixels[k-960*4]=pixels[k-960*3]=0xffffffff;
            ArcadeLoot.analyze(pixels,loot);
            expect(loot[tip]==ArcadeLoot.TROPHY&&loot[neck]==ArcadeLoot.BODY
                    &&loot[adj]==0,"distinguish a glinting bean "+d);
            paint(pixels,adj,0xffffb909);
            ArcadeLoot.analyze(pixels,loot);
            expect(loot[tip]==ArcadeLoot.BODY&&loot[neck]==ArcadeLoot.BODY
                    &&loot[adj]==ArcadeLoot.BODY,"block an ambiguous yellow fork "+d);
            gold.update(b,loot,1330,false);
            expect(gold.head()<0&&!gold.allow(tip),"a fork cannot authorize contact "+d);
        }
    }
    private void search(){
        int[] pixels=new int[W*540];
        for(int delta=1;delta<=7;delta++){
            set(10+delta,12,2,24);
            ArcadeHunt hunt=new ArcadeHunt();
            int tip=id(10,12);
            place(tip-1,0,2);hunt.gold.update(b,loot,1000,false);
            place(tip,0,2);
            paint(pixels,tip,0xffffff0d);paint(pixels,tip-1,0xffffb909);
            int choice=hunt.decide(b,pixels,1130);
            expect(choice==2,"planner holds head-on approach at gap "+delta);
            if(delta<=2)expect(hunt.duels==1,"recognize contacts in beam "+delta);
        }
        set(15,1,0,24);b.phase=.2;
        ArcadeHunt wall=new ArcadeHunt();
        int tip=id(10,0);
        place(tip-1,0,2);wall.gold.update(b,loot,1000,false);
        place(tip,0,2);
        Arrays.fill(pixels,0);
        paint(pixels,tip,0xffffff0d);paint(pixels,tip-1,0xffffb909);
        int action=wall.decide(b,pixels,1130);
        int v=b.at,contact=-1;
        for(int h=1;h<=wall.depth;h++){
            int d=wall.route[h];
            v=b.next[v][d];
            if(wall.gold.score(v,d,h,b.length)>0){contact=h;break;}
        }
        expect(action==wall.route[1]&&contact>1&&v/COL==0&&wall.route[contact]==2,
                "planner turns onto opposing lane before predicted wall contact");
        set(12,17,1,18);b.phase=.2;
        ArcadeHunt corner=new ArcadeHunt();
        place(id(13,19),2,2);
        corner.gold.update(b,loot,1000,false);
        b.at=id(13,17);b.dir=0;b.cells[b.at]=SELF;
        place(id(13,18),3,2);
        Arrays.fill(pixels,0);
        paint(pixels,id(13,18),0xffffff0d);paint(pixels,id(13,19),0xffffb909);
        int turn=corner.decide(b,pixels,1167);
        expect(corner.gold.allow(id(13,18))&&!corner.permitContact(b),"see open corner without committing");
        expect(turn!=1&&corner.duels==0,"yellow has two ways to leave a body segment on the turn");
        b.features[id(14,18)]=ArcadeItems.SPIKE;
        expect(!corner.permitContact(b),"one exit remains open");
        b.cells[id(12,18)]=SELF;b.steps=54;b.trail[id(12,18)]=52;
        expect(corner.permitContact(b),"sealed lateral exits permit the turn");
        b.motion.covered=true;
        expect(!corner.permitContact(b),"do not steer under cover");
        set(10,6,0,24);
        ArcadeHunt bend=new ArcadeHunt();
        tip=id(10,12);
        b.cells[tip+1]=WALL;
        place(tip-1,0,2);bend.gold.update(b,loot,1000,false);
        place(tip,0,2);
        Arrays.fill(pixels,0);
        paint(pixels,tip,0xffffff0d);paint(pixels,tip-1,0xffffb909);
        expect(bend.decide(b,pixels,1130)==1&&bend.duels==0,
                "planner enters forced turn lane without claiming a duel");
    }
    public static void main(String[] args){
        ArcadeGoldTest test=new ArcadeGoldTest();
        test.directions();test.guards();test.lane();test.rate();test.corners();
        test.swapped();test.positioning();test.search();test.escapeRoutes();test.leadingTile();
        System.out.println(test.checks+" yellow intercept checks passed");
    }
}
