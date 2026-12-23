package dev.gbppimentel.zzz;

import static dev.gbppimentel.zzz.ArcadeGrid.*;
import java.util.Arrays;

/** Synthetic board images and motion. No device or game data required. */
final class ArcadeDashTest {
    static final long START=105000,NOW=110000;
    static int checks;
    static void check(boolean value,String message){
        if(!value)throw new AssertionError(message);
        checks++;
    }
    static ArcadeGrid board(int x,int y,int d){
        ArcadeGrid b=new ArcadeGrid();
        ArcadeHunt h=b.hunt=new ArcadeHunt();
        h.grid=b;
        b.at=b.prev=id(x,y);
        b.dir=d;
        b.planned=b.changed=NOW;b.command=NOW-400;
        b.steps=60;b.length=b.minBody=20;b.phase=.10;
        h.depth=10;
        Arrays.fill(h.route,d);
        for(int i=1;i<=5;i++){
            int v=id(x-i*DX[d],y-i*DY[d]);
            b.trail[v]=b.steps-i+1;b.cells[v]=SELF;
        }
        return b;
    }
    static void gold(ArcadeGrid b,int tip,long t){
        int d=b.dir;
        for(int i=0;i<N;i++)if(b.hunt.loot[i]!=0){b.hunt.loot[i]=0;b.cells[i]=OPEN;}
        int neck=b.next[tip][d^2];
        b.cells[tip]=b.cells[neck]=BLOCK;
        b.hunt.loot[tip]=ArcadeLoot.TROPHY;
        b.hunt.loot[neck]=ArcadeLoot.BODY;
        b.hunt.gold.update(b,b.hunt.loot,t,false);
        b.hunt.lane.update(b.hunt,t);
    }
    static ArcadeGrid trapped(int d,int side,int gap){
        int x=side==0?27:side==2?1:14;
        int y=side==1?23:side==3?1:12;
        ArcadeGrid b=board(x,y,d);
        for(int n=2;n>=0;n--)
            gold(b,id(x+DX[side]-(gap+n)*DX[d],y+DY[side]-(gap+n)*DY[d]),NOW-165*n);
        return b;
    }
    static int offer(ArcadeGrid b){return new ArcadeDash().offer(b,START,NOW);}
    static void gates(){
        for(int d=0;d<4;d++){
            ArcadeGrid b=board(14,12,d);
            int dest=id(14+DX[d]*8,12+DY[d]*8);
            check(offer(b)==0,"no reward");
            b.cells[dest]=BEAN;
            check(offer(b)==0,"one weak reading");
            b.foodAge[dest]=2;
            check(offer(b)>0,"long approach");
            b.cells[dest]=DIAMOND;b.features[dest]=DIAMOND;
            check(offer(b)>0,"diamond");
            check(new ArcadeDash().offer(b,NOW-80000,NOW)==0,"early only");
            b.planned--;check(offer(b)==0,"no stale plan");b.planned++;
            b.changed-=100;check(offer(b)==0,"stalled");b.changed+=100;
            b.noiseWalls=20;check(offer(b)==0,"unreadable board");b.noiseWalls=0;
            b.them=40;check(offer(b)==0,"crowded board");b.them=0;
            b.motion.covered=true;check(offer(b)==0,"covered");b.motion.covered=false;
            b.hunt.invincible=true;check(offer(b)==0,"star");b.hunt.invincible=false;
            b.turn=(d+1)&3;check(offer(b)==0,"outstanding turn");b.turn=-1;
            b.hunt.route[4]=(d+1)&3;check(offer(b)==0,"turn in lane");b.hunt.route[4]=d;
            int near=id(14+DX[d]*5,12+DY[d]*5);
            b.cells[near]=BEAN;check(offer(b)==0,"early reward");
            b.cells[near]=SPEED;check(offer(b)==0,"speed");
            b.cells[near]=OPEN;b.cells[b.next[near][(d+1)&3]]=BLOCK;
            check(offer(b)==0,"nearby danger");
            for(int q=1;q<4;q+=2){
                int side=(d+q)&3;
                b=trapped(d,side,1);
                b.hunt.depth=0;
                check(ArcadeDash.wallLane(b,NOW)==side,"verify corridor before ranking");
                check(offer(b)==0,"still require fresh route before A-down");
                b.hunt.depth=10;
                int full=offer(b);
                check(full>=650&&full<=780,"parallel y1 "+d+" "+side+" "+full);
                int p=b.at;
                for(int k=0;k<=10;k++){
                    int o=b.next[p][side];
                    for(int v:new int[]{p,o}){
                        b.cells[v]=WALL;check(offer(b)==0,"blocked lane "+k);
                        b.cells[v]=OPEN;b.features[v]=ArcadeItems.HEAD;
                        check(offer(b)==0,"enemy lane "+k);b.features[v]=0;
                    }
                    p=b.next[p][d];
                }
                b.cells[b.next[b.at][side^2]]=BLOCK;check(offer(b)==0,"flank blocked");
                b=trapped(d,side,2);
                check(offer(b)>=225&&offer(b)<full,"shorter pulse for y2");
                int outside=b.next[b.next[b.at][side]][d^2];
                b.cells[outside]=BLOCK;
                check(offer(b)==0,"hazard in the outside lane between heads");
                b.cells[outside]=BEAN;
                check(offer(b)>0,"partial tip can shade the next square");
                b.cells[outside]=OPEN;
                b.length=10;check(offer(b)==0,"short player");b.length=20;
                b.trail[b.next[b.at][d^2]]=0;check(offer(b)==0,"missing seal");
                b=trapped(d,side,5);check(offer(b)==0,"already ahead");
            }
        }
    }

    static void square(int[] px,int x,int y,int c){
        for(int j=y-7;j<=y+7;j++)Arrays.fill(px,j*W+x-7,j*W+x+8,c);
    }
    static void scene(int[] px,double x,double y,int d,int tip){
        Arrays.fill(px,0xff1098c9);
        int sx=(int)Math.round(X0+DXP*x),sy=(int)Math.round(Y0+DYP*y);
        for(int i=0;i<16;i++){
            int xx=sx-(int)Math.round(i*DXP*DX[d]),yy=sy-(int)Math.round(i*DYP*DY[d]);
            if(xx<245||xx>=714||yy<104||yy>514)break;
            square(px,xx,yy,0xfffd7014);
        }
        if(d==3)for(int i=1;i<12;i++)square(px,ax(id(27-i,23)),ay(id(27-i,23)),0xfffd7014);
        int off=(d&1)==0?W:1;
        int k=(sy+DY[d]*2)*W+sx+DX[d]*2;
        for(int j=-2;j<=2;j++)px[k+j*(off==W?1:W)-3*off]=px[k+j*(off==W?1:W)+3*off]=0xffffffff;
        if(tip>=0){
            square(px,ax(tip),ay(tip),0xffffff0d);
            int neck=tip-DX[d]-COL*DY[d];
            square(px,ax(neck),ay(neck),0xffffb909);
        }
    }
    static void frames(int gap,boolean dropped,boolean hazard){
        ArcadeDash dash=new ArcadeDash();
        ArcadeGrid b=board(27,17,3);
        for(int n=2;n>=0;n--)gold(b,id(28,17+gap+n),NOW-165*n);
        int[] px=new int[W*540];
        int base=b.at;
        int begin=b.motion.next(NOW,true,ax(base),Y0+DYP*17.90-1.55,3,base+COL,false);
        check(begin==base,"motion seed");
        b.motion.accept(3);
        int hold=dash.offer(b,1000,NOW);
        check(hold>0&&dash.trapping(),"trap started");
        long up=-1;
        int move=-1;
        for(int dt=30;dt<=1560;dt+=30){
            int actual=(int)(up>0?up:hold);
            double speed=dropped?0:Math.min(Math.max(dt-108,0),actual);
            double y=17.90-(dt-speed)/174.0-speed/85.5;
            int tip=id(28,17+gap-(int)(dt*.00637+.20));
            scene(px,27,y,3,tip);
            if(hazard&&dt>=130)square(px,ax(id(27,11)),ay(id(27,11)),0xff7341fc);
            if(dash.busy()){
                if(dash.tick(b,px,NOW+dt)){
                    check(up<0,"single release");
                    up=dt;dash.released(NOW+dt);
                }
                continue;
            }
            move=b.plan(px,NOW+dt);
            if(b.planned==NOW+dt)break;
        }
        check(up>=0&&up<=hold+30,"bounded release");
        if(hazard)check(up<=235,"hazard ended pulse "+up);
        else if(!dropped)check(up>=hold-135,"unexpected early release "+up+" of "+hold);
        check(!dash.busy()&&b.prev<base,"resumed");
        for(int v=base;v>b.prev;v-=COL)check(b.trail[v]>0,"no missing trail "+v);
        if(!dropped&&!hazard)check(move==0&&b.hunt.depth==2&&b.hunt.route[2]==1,"verified wall hook");
        else check(move!=0,"no hook without a confirmed safe lead");
    }

    static void foodFrames(boolean dropped,boolean hazard){
        ArcadeDash dash=new ArcadeDash();
        ArcadeGrid b=board(10,12,0);
        int base=b.at;
        b.cells[base+8]=BEAN;b.foodAge[base+8]=3;
        int[] px=new int[W*540];
        check(b.motion.next(NOW,true,X0+DXP*9.10+1.55,ay(base),0,base-1,false)==base,"food seed");
        b.motion.accept(0);
        int hold=dash.offer(b,START,NOW);
        check(hold==264&&!dash.trapping(),"food pulse");
        check(dash.offer(b,START,NOW)==0,"one pulse at a time");
        int up=-1;
        for(int dt=30;dt<=950;dt+=30){
            double fast=dropped?0:Math.min(Math.max(dt-108,0),up<0?hold:up);
            double x=9.10+(dt-fast)/185.4+fast/85.5;
            scene(px,x,12,0,-1);
            if(hazard&&dt>=60)square(px,ax(base+4),ay(base),0xff7341fc);
            if(dash.busy()){
                if(dash.tick(b,px,NOW+dt)){
                    check(up<0,"one release per pulse");
                    up=dt;dash.released(NOW+dt);
                }
                continue;
            }
            b.plan(px,NOW+dt);
            if(b.planned==NOW+dt)break;
        }
        check(up>=0&&up<=(hazard?110:hold+30),"release deadline");
        if(!hazard)check(up>=hold,"completed clear pulse");
        check(!dash.busy()&&b.prev>base&&b.prev<=base+6,"recovered before pickup");
        for(int v=base;v<b.prev;v++)check(b.trail[v]>0,"early pulse preserves the body");
    }

    static void parallel(){
        for(int d=0;d<4;d++)for(int side=1;side<4;side+=2)for(int offset=2;offset<=3;offset++){
            ArcadeGrid b=board(14,12,d);
            int out=(d+side)&3;
            int tip=id(14+offset*DX[out],12+offset*DY[out]);
            for(int i=2;i>=0;i--){
                gold(b,tip-i*(DX[d]+COL*DY[d]),NOW-i*174);
                b.hunt.position.update(b.hunt,NOW-i*174);
            }
            ArcadeDash dash=new ArcadeDash();
            check(dash.offer(b,START,NOW)==411&&dash.trapping(),"parallel sprint");
            b.hunt.route[2]=out;check(offer(b)==0,"keep imminent turn");b.hunt.route[2]=d;
            int forward=b.next[b.at][d],flank=b.next[forward][out];
            b.cells[flank]=WALL;check(offer(b)==0,"blocked side");b.cells[flank]=OPEN;
            b.cells[forward]=BLOCK;check(offer(b)==0,"enemy in path");b.cells[forward]=OPEN;
            b.hunt.position.pursuing=false;check(offer(b)==0,"missing lead track");
        }
    }

    static void perimeter(){
        for(int d=0;d<4;d++)for(int side:new int[]{(d+1)&3,(d+3)&3}){
            ArcadeGrid b=board(d==0?7:d==2?21:side==0?0:28,
                    d==1?7:d==3?17:side==1?0:24,d);
            int bank=b.next[b.at][side],tip=b.next[bank][d],neck=b.next[bank][d^2];
            int[] p=new int[W*540];
            for(int u:new int[]{neck,bank,tip}){
                int k=ay(u)*W+ax(u);b.cells[u]=BLOCK;
                for(int y=-6;y<=6;y++)Arrays.fill(p,k+W*y-6,k+W*y+7,u==tip?0xff0000:0xff387d);
            }
            b.features[tip]=ArcadeItems.HEAD;b.hunt.threats.update(b,p,NOW);
            ArcadeDash dash=new ArcadeDash();
            int duration=dash.offer(b,NOW-85000,NOW);
            check(duration>=700&&duration<=1190&&dash.escaping(),"clear escape along the rim "+d);
            int obstacle=b.at;
            for(int i=0;i<9;i++){
                obstacle=b.next[obstacle][d];
                b.cells[obstacle]=BLOCK;
                check(new ArcadeDash().offer(b,NOW-85000,NOW)==0,"no boost through blocked lane");
                b.cells[obstacle]=OPEN;
            }
            b.features[obstacle]=ArcadeItems.SPIKE;
            check(new ArcadeDash().offer(b,NOW-85000,NOW)==0,"mine on rim");
            b.features[obstacle]=0;
            b.cells[b.next[obstacle][side]]=WALL;
            check(new ArcadeDash().offer(b,NOW-85000,NOW)==0,"closed return lane");
        }
    }

    static void interruptions(){
        ArcadeGrid b=board(10,12,0);
        b.cells[b.at+7]=BEAN;b.foodAge[b.at+7]=3;
        ArcadeDash dash=new ArcadeDash();
        check(dash.offer(b,START,NOW)>0,"start");
        check(dash.tick(b,null,NOW+28),"lost frame requests release");
        dash.released(NOW+28);
        check(!dash.tick(b,null,NOW+52)&&dash.busy(),"no duplicate release");
        check(!dash.tick(b,null,NOW+220)&&!dash.busy(),"settled");
        b.changed=b.planned=NOW+707;
        check(dash.offer(b,START,NOW+707)==0,"one millisecond before cooldown expires");
        b.changed=b.planned=NOW+2300;
        check(dash.offer(b,START,NOW+2300)>0,"rearmed");
        check(dash.tick(b,new int[W*540],NOW+2470),"slow capture requests release");
        dash.released(NOW+2470);
        b.hunt=null;
        check(offer(b)==0,"item mode excluded");
    }

    static void leadingYellow(){
        ArcadeGrid g=board(15,1,0);
        ArcadeHunt h=g.hunt;
        int tip=id(14,0);
        gold(g,tip-2,NOW-334);
        gold(g,tip-1,NOW-155);
        g.command=NOW-155;
        h.depth=0;
        int[] px=new int[W*540];
        scene(px,14,1,0,tip);
        g.classify(px);
        g.length=g.minBody=32;
        check(h.decide(g,px,NOW)==0,"continue along the upper lane");
        for(int i=1;i<=4;i++)check(h.route[i]==0,"reserve a straight wall approach");
        ArcadeDash dash=new ArcadeDash();
        check(dash.offer(g,1000,NOW)==780&&dash.trapping(),"use a verified lead instead of turning away");
    }
    static void transit(){
        for(int d=0;d<4;d++){
            ArcadeGrid b=board(14,12,d);
            long start=NOW-28000;
            ArcadeDash test=new ArcadeDash();
            check(test.offer(b,start,NOW)==0,"no rush without a reason");
            b.hunt.stagingGem=true;
            check(test.offer(b,start,NOW)>=190&&test.transiting(),"burst before gem arrival");
            b.hunt.route[4]=(d+1)&3;
            check(new ArcadeDash().offer(b,start,NOW)==0,"short run");
            b.hunt.route[4]=d;
            int v=id(14+3*DX[d],12+3*DY[d]);
            b.risk[v]=14;
            check(new ArcadeDash().offer(b,start,NOW)==0,"rival crossing the runway");
            b.risk[v]=0;b.features[v]=ArcadeItems.SPIKE;
            check(new ArcadeDash().offer(b,start,NOW)==0,"spike");
            b.features[v]=0;b.motion.covered=true;
            check(new ArcadeDash().offer(b,start,NOW)==0,"covered turn");
            b.motion.covered=false;b.changed-=90;
            check(new ArcadeDash().offer(b,start,NOW)==0,"stalled");
        }
    }
    static void pairCrossing(){
        for(int d=0;d<4;d++)for(int turn=1;turn<=3;turn+=2){
            int s=(d+turn)&3;
            for(int gap=3;gap<=4;gap++){
                ArcadeGrid b=board(14,12,d);
                for(int n=2;n>=0;n--)gold(b,id(14+DX[s]-(n+1)*DX[d],
                        12+DY[s]-(n+1)*DY[d]),NOW-n*160);
                int tip=id(14+3*DX[d]-gap*DX[s],12+3*DY[d]-gap*DY[s]);
                int[] px=new int[W*540];
                for(int u:new int[]{tip,b.next[tip][s^2]}){
                    int k=ay(u)*W+ax(u);b.cells[u]=BLOCK;
                    for(int y=-6;y<=6;y++)Arrays.fill(px,k+y*W-6,k+y*W+7,u==tip?0xff0000:0xff387d);
                }
                b.features[tip]=ArcadeItems.HEAD;
                b.hunt.threats.update(b,px,NOW);
                b.hunt.route[2]=s;
                check(b.hunt.threats.tier(tip)==ArcadeThreats.RED,"red at crossing");
                if(gap==3){
                    check(offer(b)==0,"insufficient lead");
                    continue;
                }
                ArcadeDash sprint=new ArcadeDash();
                check(sprint.offer(b,START,NOW)==340&&sprint.escaping(),"brake after crossing");
                int u=b.at;
                for(int i=1;i<=7;i++){
                    u=b.next[u][d];
                    b.cells[u]=BLOCK;check(offer(b)==0,"blocked crossing "+i);b.cells[u]=OPEN;
                    b.features[u]=ArcadeItems.SPIKE;check(offer(b)==0,"spike "+i);b.features[u]=0;
                    if(i>=4&&i<=6){
                        int exit=b.next[u][s];
                        b.cells[exit]=BLOCK;check(offer(b)==0,"no exit "+i);b.cells[exit]=OPEN;
                    }
                }
                b.hunt.route[1]=s;check(offer(b)==0,"not moving into crossing");
            }
        }
    }
    public static void main(String[] args) {
        pairCrossing();
        leadingYellow();transit();
        gates();
        parallel();
        perimeter();
        interruptions();
        foodFrames(false,false);
        foodFrames(true,false);
        foodFrames(false,true);
        frames(1,false,false);
        frames(2,false,false);
        frames(1,true,false);
        frames(1,false,true);
        System.out.println(checks+" acceleration checks passed");
    }
}
