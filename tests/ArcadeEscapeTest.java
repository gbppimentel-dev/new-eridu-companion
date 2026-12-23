package dev.gbppimentel.zzz;

import java.util.Arrays;
import java.util.Random;
import static dev.gbppimentel.zzz.ArcadeGrid.*;

/** Host-only deterministic regression boards for the last-turn check. */
final class ArcadeEscapeTest {
    static final ArcadeEscape escape=new ArcadeEscape();
    static final ArcadeHunt hunt=new ArcadeHunt();
    static int checks;
    static void expect(boolean ok,String what){
        if(!ok)throw new AssertionError(what);
        checks++;
    }
    static ArcadeGrid scenario(int x,int y){
        ArcadeGrid g=new ArcadeGrid();
        g.at=id(x,y);g.dir=0;g.length=g.minBody=7;g.steps=50;g.phase=.3;
        for(int j=0;j<7;j++)g.cells[g.at-j]=SELF;
        hunt.grid=g;hunt.invincible=false;hunt.depth=0;
        Arrays.fill(hunt.loot,0);hunt.threats.reset();
        return g;
    }
    static int steer(int d){return escape.filter(hunt,d);}
    static void basic(){
        ArcadeGrid g=scenario(10,12);
        g.cells[g.at+COL]=BEAN;
        expect(steer(1)==1,"preserve ordinary pickup");
        expect(steer(0)==0,"do not take over scoring");
        expect(steer(2)!=2,"no reversal");
        g.cells[g.at+1]=WALL;g.cells[g.at+COL]=BLOCK;
        expect(steer(0)==3,"only legal escape");
        g.cells[g.at-COL]=SELF;
        expect(steer(0)==-1,"trapped");
        g=scenario(27,8);
        expect(steer(0)!=0,"turn before outer edge");
        g=scenario(27,0);
        expect(steer(0)==1,"outer corner");
        g=scenario(26,12);
        g.cells[g.at+1]=BEAN;
        expect(steer(0)!=0,"leave room for pickup overlay");
        g=scenario(14,0);g.cells[g.at+1]=BEAN;
        expect(steer(0)==0,"parallel edge bean");
        g=scenario(10,12);g.cells[g.at-2*COL]=WALL;
        expect(steer(3)!=3,"avoid back-to-back turns against wall");
    }
    static void corridor(){
        ArcadeGrid g=scenario(10,12);
        for(int i=1;i<=3;i++)g.cells[g.at+i+COL]=g.cells[g.at+i-COL]=WALL;
        g.cells[g.at+4]=SELF;
        expect(steer(0)!=0,"closed three-cell pocket");
        g.trail[g.at+4]=g.steps-4;
        expect(steer(0)!=0,"hold one uncertain tail frame");
        g.trail[g.at+4]=g.steps-5;
        expect(steer(0)==0,"old tail vacates in time");
        g.cells[g.at+2]=DIAMOND;
        expect(steer(0)!=0,"growth delays tail release");
        g.cells[g.at+2]=OPEN;g.trail[g.at+4]=g.steps-1;
        expect(steer(0)!=0,"fresh body cannot vacate in time");
    }
    static void edgePinch(){
        // A nearby opponent can seal the return lane within four steps.
        ArcadeGrid g=scenario(16,23);
        Arrays.fill(g.cells,OPEN);
        g.dir=2;g.length=g.minBody=16;
        for(int x=13;x<=19;x++)g.cells[id(x,21)]=SELF;
        for(int x=16;x<=19;x++)g.cells[id(x,23)]=SELF;
        g.cells[id(19,22)]=SELF;
        int pink=id(11,23);
        g.cells[pink]=g.cells[pink-COL]=BLOCK;g.features[pink]=ArcadeItems.HEAD;
        hunt.threats.update(g,null,2000);
        Arrays.fill(hunt.route,2);hunt.depth=13;
        expect(steer(2)==1,"take lower return lane before pink closes it");
        expect(hunt.depth>=2&&hunt.route[2]==0,"return away from the approach");
        g.cells[id(18,24)]=WALL;
        expect(steer(2)!=1,"do not rely on a blocked return lane");
    }
    static void closingPocket(){
        // Our trail forms the bottom and right sides of the pocket.
        // Pink is above us and red is turning behind us.
        ArcadeGrid g=scenario(2,12);
        int[] pixels=new int[W*540];
        Arrays.fill(g.cells,OPEN);
        g.dir=3;g.minBody=24;g.length=25;g.phase=.14;
        for(int x=2;x<=10;x++)g.cells[id(x,14)]=SELF;
        for(int y=6;y<=14;y++)g.cells[id(10,y)]=SELF;
        g.cells[id(2,13)]=SELF;g.cells[g.at]=SELF;
        for(int x=5;x<=9;x++)for(int y=9;y<=10;y++){
            int v=id(x,y);
            g.cells[v]=BLOCK;paint(pixels,v,0xffc240ff);
        }
        for(int x=3;x<=11;x++){
            int v=id(x,15);
            g.cells[v]=BLOCK;paint(pixels,v,0xffec4fd1);
        }
        for(int x=4;x<=6;x++){
            int v=id(x,8);
            g.cells[v]=BLOCK;paint(pixels,v,0xffc240ff);
        }
        int pink=id(4,8),red=id(2,15);
        g.cells[red]=BLOCK;paint(pixels,red,0xffff0044);paint(pixels,pink,0xffff00ff);
        g.features[red]=g.features[pink]=ArcadeItems.HEAD;
        hunt.threats.update(g,pixels,2000);
        hunt.depth=13;
        for(int i=0;i<13;i++)hunt.route[i+1]="RDLU".indexOf("RRDRRRUULLLLU".charAt(i));
        int d=steer(0);
        expect(d==2||d==3,"avoid being sealed between pink and our trail");
        expect(hunt.depth>=2&&hunt.route[1]==d,"cache the pocket escape");
        g.cells[id(10,12)]=OPEN;
        expect(steer(0)==0,"allow an open lane through the trail");
        g.cells[id(10,12)]=SELF;
        for(int x=5;x<=9;x++)for(int y=9;y<=10;y++)g.cells[id(x,y)]=OPEN;
        expect(steer(0)==0,"a full open bank allows a turn away from the trail");
    }
    static void parallelChase(){
        // The final clear crossing is four columns ahead of red.
        // Red will catch up by the right edge.
        ArcadeGrid g=scenario(19,9);
        g.length=g.minBody=30;g.phase=.03;
        for(int x=21;x<=27;x++)g.cells[id(x,10)]=BLOCK;
        for(int x=19;x<=21;x++)g.cells[id(x,11)]=BLOCK;
        for(int x=23;x<=24;x++)for(int y=6;y<=7;y++)g.cells[id(x,y)]=WALL;
        int[] px=new int[W*540];
        for(int x=12;x<=15;x++){
            g.cells[id(x,8)]=BLOCK;
            paint(px,id(x,8),x==15?0xffff0044:0xffec4fd1);
        }
        int red=id(15,8);g.features[red]=ArcadeItems.HEAD;
        hunt.threats.update(g,px,2000);
        hunt.depth=13;
        for(int i=0;i<13;i++)hunt.route[i+1]="RDLU".indexOf("RUUUURRDDDDRR".charAt(i));
        int choice=steer(0);
        expect(choice==3,"cross while the faster head is still four cells behind, chose "+choice+
                " tier "+hunt.threats.tier(red)+" penalty "+hunt.threats.penalty(id(19,8),1));
        expect(hunt.depth>=2&&hunt.route[2]==3,"continue across the threatened lane");
        g.cells[id(19,7)]=WALL;
        expect(steer(0)==0,"do not cut toward a blocked escape");
        g.cells[id(19,7)]=OPEN;
        for(int x=21;x<=27;x++)g.cells[id(x,10)]=OPEN;
        expect(steer(0)==0,"normal scoring if the opposing bank is open");
    }
    static void edgeGold(){
        ArcadeGrid g=scenario(14,1);
        Arrays.fill(g.cells,OPEN);
        g.cells[g.at]=SELF;
        g.length=g.minBody=24;
        ArcadeGold gold=new ArcadeGold();
        for(int x=8;x<=10;x++){
            Arrays.fill(hunt.loot,0);
            hunt.loot[id(x,0)]=ArcadeLoot.TROPHY;
            hunt.loot[id(x-1,0)]=ArcadeLoot.BODY;
            g.cells[id(x,0)]=g.cells[id(x-1,0)]=BLOCK;
            if(x>8)g.cells[id(x-2,0)]=OPEN;
            gold.update(g,hunt.loot,1000+(x-8)*140L,false);
        }
        int top=id(14,0);
        hunt.depth=2;hunt.route[1]=3;hunt.route[2]=2;
        expect(gold.setup(top,3,1)>=1500,"gold reader confirms early turn");
        expect(escape.filter(hunt,3,gold)==3,"align above for face-to-face gold");
        g.phase=.7;
        expect(escape.filter(hunt,3,gold)!=3,"late edge approach still guarded");
        g.phase=.3;hunt.depth=2;hunt.route[1]=3;hunt.route[2]=2;
        g.cells[top-1]=WALL;
        expect(escape.filter(hunt,3,gold)!=3,"skip gold setup if follow-up is blocked");
    }
    static void goldGaps(){
        int[] pixels=new int[W*540];
        for(int gap:new int[]{4,6,7,8}){
            ArcadeGrid g=scenario(10+gap,1);
            Arrays.fill(g.cells,OPEN);g.cells[g.at]=SELF;
            g.length=g.minBody=24;g.phase=.3;
            ArcadeHunt scoring=new ArcadeHunt();
            int[] loot=new int[N];
            loot[9]=ArcadeLoot.TROPHY;loot[8]=ArcadeLoot.BODY;
            g.cells[9]=g.cells[8]=BLOCK;
            scoring.gold.update(g,loot,1000,false);
            g.cells[8]=OPEN;g.cells[10]=BLOCK;
            for(int v=9;v<=10;v++){
                int k=ay(v)*W+ax(v);
                for(int r=-7;r<=7;r++)Arrays.fill(pixels,k+W*r-7,k+W*r+8,v==10?0xffffff0d:0xffffb909);
            }
            int chosen=scoring.decide(g,pixels,1130);
            int at=g.at,face=-1;
            for(int j=1;j<=scoring.depth;j++){
                int d=scoring.route[j];
                at=g.next[at][d];
                if(scoring.gold.score(at,d,j,g.length)>0){face=d;break;}
            }
            expect(chosen==scoring.route[1]&&face==2,"preserve upper edge intercept gap "+gap);
        }
    }
    static void contact(){
        ArcadeGrid g=scenario(10,12);
        int[] rgb=new int[W*540];
        for(int i=0;i<3;i++){
            int v=g.at+1-(1+i)*COL;
            g.cells[v]=BLOCK;
            int at=ay(v)*W+ax(v);
            for(int y=-6;y<=6;y++)Arrays.fill(rgb,at+y*W-6,at+y*W+7,0xff0000);
        }
        g.features[g.at+1-COL]=ArcadeItems.HEAD;
        g.cells[g.at+1]=DIAMOND;
        hunt.threats.update(g,rgb,2000);
        hunt.depth=4;Arrays.fill(hunt.route,0);
        int dodge=steer(0);
        expect(dodge==1,"fast red crossing over diamond");
        expect(hunt.depth>=2&&hunt.route[1]==dodge&&hunt.route[2]!=3,"replace cached blind route");
        g=scenario(10,12);
        g.cells[g.at+1]=BLOCK;g.features[g.at+1]=ArcadeItems.HEAD;
        hunt.invincible=true;
        expect(steer(0)==0,"verified star attack");
        hunt.invincible=false;
        expect(steer(0)!=0,"enemy blocked without protection");
        g=scenario(14,12);g.length=g.minBody=14;
        ArcadeGold gold=new ArcadeGold();
        for(int distance=3;distance>=2;distance--){
            Arrays.fill(hunt.loot,0);
            int z=g.at+distance;
            hunt.loot[z]=ArcadeLoot.TROPHY;
            hunt.loot[z+1]=hunt.loot[z+2]=ArcadeLoot.BODY;
            g.cells[z]=g.cells[z+1]=g.cells[z+2]=BLOCK;
            gold.update(g,hunt.loot,4000+(3-distance)*185,false);
        }
        expect(gold.score(g.at+1,0,1,g.length)>0,"confirmed gold rendezvous");
        expect(escape.filter(hunt,0,gold)==0,"keep favorable gold contact");
        g.cells[g.at+1+COL]=g.cells[g.at+1-COL]=WALL;
        expect(escape.filter(hunt,0,gold)!=0,"no gold in a sealed pocket");
    }
    static void followThrough(){
        // The x7 meeting ends yellow's projected lane. Continuing to x6
        // and then exiting upwards is safe. A second penalty at x6 would
        // make the cached route abandon the meeting one move too early.
        ArcadeGrid g=scenario(9,12);
        Arrays.fill(g.cells,OPEN);
        g.cells[g.at]=SELF;g.dir=2;g.length=g.minBody=24;g.phase=.2;
        ArcadeGold gold=new ArcadeGold();
        for(int x=4;x<=5;x++){
            Arrays.fill(hunt.loot,0);
            hunt.loot[id(x,12)]=ArcadeLoot.TROPHY;
            hunt.loot[id(x-1,12)]=ArcadeLoot.BODY;
            g.cells[id(x-2,12)]=OPEN;
            g.cells[id(x,12)]=g.cells[id(x-1,12)]=BLOCK;
            g.cells[id(7,11)]=g.cells[id(7,13)]=WALL;
            gold.update(g,hunt.loot,1000+(x-4)*150L,false);
        }
        expect(gold.score(id(7,12),2,2,24)>0,"face-to-face hit on second tile");
        expect(gold.score(id(6,12),2,3,24)<0,"unopposed lane would still be hazardous");
        hunt.depth=5;
        hunt.route[1]=hunt.route[2]=hunt.route[3]=2;
        hunt.route[4]=hunt.route[5]=3;
        expect(escape.filter(hunt,2,gold)==2,"stay on aligned approach");
        expect(hunt.depth>=3&&hunt.route[2]==2&&hunt.route[3]==2,"keep follow-through after projected hit");

        // Hunt opens the visible head for a single, directed first step.
        // It must remain closed to a covered third step from the side.
        g=scenario(11,12);Arrays.fill(g.cells,OPEN);
        g.cells[g.at]=SELF;g.dir=2;g.length=g.minBody=24;g.phase=.2;
        gold.reset();
        for(int x=9;x<=10;x++){
            Arrays.fill(hunt.loot,0);
            hunt.loot[id(x,12)]=ArcadeLoot.TROPHY;
            hunt.loot[id(x-1,12)]=ArcadeLoot.BODY;
            g.cells[id(x-2,12)]=OPEN;
            g.cells[id(x,12)]=g.cells[id(x-1,12)]=BLOCK;
            gold.update(g,hunt.loot,2000+(x-9)*150L,false);
        }
        int head=id(10,12);
        expect(gold.allow(head),"authorized immediate direct hit");
        g.cells[head]=OPEN;
        hunt.depth=5;
        hunt.route[1]=3;hunt.route[2]=2;
        hunt.route[3]=hunt.route[4]=hunt.route[5]=1;
        expect(escape.filter(hunt,3,gold)==3,"preserve legal escape away from direct hit");
        expect(hunt.depth>=3&&(hunt.route[2]!=2||hunt.route[3]!=1),"avoid blind side entry to yellow head");
    }
    static void paint(int[] px,int v,int color){
        int k=ay(v)*W+ax(v);
        for(int r=-7;r<=7;r++)Arrays.fill(px,k+W*r-7,k+W*r+8,color);
    }
    static void contested(){
        ArcadeGrid g=scenario(10,12);
        g.length=g.minBody=24;g.phase=.2;
        ArcadeGold gold=new ArcadeGold();
        for(int x=13;x>=12;x--){
            Arrays.fill(hunt.loot,0);
            hunt.loot[id(x,12)]=ArcadeLoot.TROPHY;
            hunt.loot[id(x+1,12)]=ArcadeLoot.BODY;
            g.cells[id(x+2,12)]=OPEN;
            g.cells[id(x,12)]=g.cells[id(x+1,12)]=BLOCK;
            gold.update(g,hunt.loot,2000+(13-x)*150L,false);
        }
        expect(gold.score(g.at+1,0,1,24)>0,"first turn yellow opportunity");
        expect(escape.filter(hunt,0,gold)==0,"uncontested yellow contact");
        int[] px=new int[W*540];
        for(int y=8;y<=10;y++){
            int v=id(11,y);
            g.cells[v]=BLOCK;paint(px,v,0xffff0000);
        }
        g.features[id(11,10)]=ArcadeItems.HEAD;
        hunt.threats.update(g,px,2150);
        expect(hunt.threats.penalty(g.at+1,1)>=4600,"independent fast head arriving at rendezvous");
        expect(escape.filter(hunt,0,gold)==1,"skip yellow when the red tip arrives simultaneously");
    }
    static void movingLane(){
        int[] px=new int[W*540];
        for(int d=0;d<4;d++){
            ArcadeGrid g=scenario(14,12);g.dir=d;g.phase=.2;
            ArcadeHunt h=new ArcadeHunt();
            g.minBody=14;
            for(int i=0;i<4;i++){
                int own=id(14+(i-3)*DX[d],12+(i-3)*DY[d]);
                int tip=id(14+(5-i)*DX[d],12+(5-i)*DY[d]);
                Arrays.fill(px,0xff6ac8e5);
                paint(px,tip,0xffffff0d);
                paint(px,g.next[tip][d],0xffffb909);
                int segment=own;
                for(int j=0;j<14;j++){
                    paint(px,segment,0xffff6800);
                    int behind=g.next[segment][d^2];
                    if(behind<0||g.edge(segment)<=1)behind=g.next[segment][(d+1)&3];
                    segment=behind;
                }
                g.at=own;g.classify(px);g.advance();
                int chosen=h.decide(g,px,3500+i*185L);
                if(i>0){
                    expect(h.gold.dir()==(d^2),"read moving yellow heading "+d);
                    expect(chosen==d,"sustain aligned approach "+d+" step "+i);
                }
                if(i==3)expect(h.duels>0&&h.depth==1,"fresh observation required after contact "+d);
                g.prev=own;
            }
        }
    }
    static void pocketEnd(){
        for(int side:new int[]{1,3})for(int n=1;n<=5;n++){
            ArcadeGrid g=scenario(20,12);
            g.length=g.minBody=26;
            int blocked=side^2,p=g.at;
            g.cells[g.next[p][blocked]]=WALL;
            for(int j=1;j<=n;j++){
                p=g.next[p][side];
                for(int d:new int[]{0,2}){
                    int v=g.next[p][d];
                    g.cells[v]=SELF;g.trail[v]=g.steps-j;
                }
            }
            int end=g.next[p][side];
            g.cells[end]=SELF;g.trail[end]=g.steps-n-1;
            // The free path has a crossing warning, but the parallel
            // passage ends with no exit even on the fifth decision.
            g.risk[g.at+1]=24;g.crossing[g.at+1]=30;g.danger[g.at+1]=5;
            expect(steer(side)==0,"avoid sealed passage "+n+"/"+side);
        }
    }
    static void randomChecks(){
        Random random=new Random(234);
        ArcadeGrid g=scenario(10,12);
        int iter=3500;
        for(int k=0;k<iter;k++){
            Arrays.fill(g.cells,OPEN);Arrays.fill(g.features,0);
            g.at=random.nextInt(N);g.dir=random.nextInt(4);
            g.length=g.minBody=5+random.nextInt(110);
            int pos=g.at;
            for(int i=0;i<g.length&&pos>=0;i++){
                g.cells[pos]=SELF;pos=g.next[pos][g.dir^2];
            }
            for(int j=0;j<114;j++){
                int v=random.nextInt(N);
                if(g.cells[v]!=OPEN)continue;
                g.cells[v]=j<68?WALL:j<77?BEAN:j<82?DIAMOND:BLOCK;
                if(j>=108)g.features[v]=ArcadeItems.HEAD;
            }
            hunt.depth=0;hunt.threats.reset();hunt.threats.update(g,null,2000);
            int wanted=(g.dir+random.nextInt(3)+3)&3;
            int decision=steer(wanted);
            boolean legal=false;
            for(int d=0;d<4;d++)if(d!=(g.dir^2)&&hunt.open(g.next[g.at][d]))legal=true;
            expect(!legal?decision==-1:decision>=0&&decision!=(g.dir^2)&&hunt.open(g.next[g.at][decision]),"legality");
            expect(steer(wanted)==decision,"deterministic response");
        }
    }
    public static void main(String[] args){
        basic();corridor();contact();edgePinch();closingPocket();parallelChase();
        edgeGold();goldGaps();followThrough();contested();movingLane();
        pocketEnd();randomChecks();
        System.out.println(checks+" escape checks passed");
    }
}
