package dev.gbppimentel.zzz;

import static dev.gbppimentel.zzz.ArcadeGrid.*;
import java.util.Arrays;

/** Synthetic enemy positions, side exits and braking distances. */
final class ArcadeEvadeTest {
    private static int checks;
    private static final int[] px=new int[W*540];
    private static final int[] colors={0,0x7047fe,0xff00ff,0xff0000,0x23223d};
    private static void check(boolean ok,String message){
        if(!ok)throw new AssertionError(message);
        checks++;
    }
    private static ArcadeGrid board(int d){
        ArcadeGrid b=new ArcadeGrid();
        b.hunt=new ArcadeHunt();b.hunt.grid=b;
        b.at=b.prev=id(14,12);b.dir=d;b.phase=.04;
        b.length=b.minBody=18;b.steps=40;
        b.hunt.depth=12;b.hunt.route[1]=d;b.hunt.route[2]=(d+1)&3;
        Arrays.fill(px,0x1098c9);
        return b;
    }
    private static void paint(int v,int color){
        int center=ay(v)*W+ax(v);
        for(int j=-6;j<=6;j++)Arrays.fill(px,center+j*W-6,center+j*W+7,color);
    }
    private static int pos(ArcadeGrid b,int forward,int side){
        int d=b.dir,q=(d+1)&3;
        return id(b.at%COL+DX[d]*forward+DX[q]*side,b.at/COL+DY[d]*forward+DY[q]*side);
    }
    private static void opponent(ArcadeGrid b,int kind,int forward,int side,int heading){
        int v=pos(b,forward,side),neck=b.next[v][heading^2];
        b.features[v]=ArcadeItems.HEAD;b.cells[v]=b.cells[neck]=BLOCK;
        paint(v,colors[kind]);paint(neck,0x111115);
    }
    private static int distance(ArcadeGrid b){
        b.hunt.threats.update(b,px,3000);
        return ArcadeEvade.distance(b);
    }
    private static void directions(){
        for(int d=0;d<4;d++)for(int side:new int[]{-1,1}){
            for(int kind:new int[]{ArcadeThreats.PINK,ArcadeThreats.RED,ArcadeThreats.BLACK}){
                ArcadeGrid b=board(d);
                opponent(b,kind,-2,side,d);
                check(distance(b)==10,"parallel "+d+" "+side+" "+kind);
                b=board(d);opponent(b,kind,-1,2*side,(d+4-side)&3);
                check(distance(b)==10,"inward closing turn "+d+" "+side);
                b=board(d);opponent(b,kind,-1,side,(d+side)&3);
                check(distance(b)==0,"heading away");
                b=board(d);opponent(b,kind,-2,side,d^2);
                check(distance(b)==0,"receding");
                b=board(d);opponent(b,kind,1,side,d);
                check(distance(b)==0,"rival ahead");
                b=board(d);opponent(b,kind,-3,side,d);
                check(distance(b)==0,"already enough lead");
            }
            ArcadeGrid b=board(d);opponent(b,ArcadeThreats.PURPLE,-2,side,d);
            check(distance(b)==0,"purple");
            b=board(d);opponent(b,ArcadeThreats.RED,-1,side,d);
            opponent(b,ArcadeThreats.BLACK,3,-2*side,(d+side)&3);
            check(distance(b)==0,"crossing ahead");
            b=board(d);opponent(b,ArcadeThreats.RED,-1,side,d);
            int[] saved=b.cells.clone();
            check(distance(b)==10&&Arrays.equals(saved,b.cells),"no board edits");
            b.motion.covered=true;check(ArcadeEvade.distance(b)==0,"covered");b.motion.covered=false;
            b.hunt.invincible=true;check(ArcadeEvade.distance(b)==0,"rainbow");b.hunt.invincible=false;
            b.turn=(d+1)&3;check(ArcadeEvade.distance(b)==0,"queued turn");b.turn=-1;
            b.hunt.route[1]=d^2;check(ArcadeEvade.distance(b)==0,"different first exit");b.hunt.route[1]=d;
            b.phase=.53;check(ArcadeEvade.distance(b)==0,"late decision");b.phase=.03;
            for(int n=1;n<=10;n++){
                int v=pos(b,n,0);
                for(int kind:new int[]{BLOCK,BEAN,SPEED,DIAMOND,WALL,SELF}){
                    b.cells[v]=kind;
                    int length=ArcadeEvade.distance(b);
                    check(n<=6?length==0:length==n-2,"braking room at "+n+" type "+kind+" got "+length);
                }
                b.cells[v]=OPEN;b.features[v]=ArcadeItems.SPIKE;
                check(ArcadeEvade.distance(b)<n,"spike "+n);b.features[v]=0;
                b.hunt.loot[v]=ArcadeLoot.STAR;
                check(ArcadeEvade.distance(b)<n,"star "+n);b.hunt.loot[v]=0;
            }
            for(int n=3;n<=10;n++)b.cells[pos(b,n,-1)]=b.cells[pos(b,n,1)]=WALL;
            check(ArcadeEvade.distance(b)==0,"tunnel with no exit");
        }
    }
    private static void pressure(){
        ArcadeGrid b=board(0);
        b.at=id(11,21);
        opponent(b,ArcadeThreats.RED,-1,-2,1);
        opponent(b,ArcadeThreats.RED,-3,1,1);
        check(distance(b)==10,"opposite flanks");
        b=board(3);b.at=id(9,8);
        opponent(b,ArcadeThreats.PINK,-2,2,3);
        b.cells[pos(b,-1,2)]=BLOCK;
        check(distance(b)==0,"ambiguous neck alone");
        opponent(b,ArcadeThreats.RED,-4,1,0);
        opponent(b,ArcadeThreats.PINK,3,4,1);
        check(distance(b)==7,"second rear tip confirms pressure");
        check(ArcadeEvade.distance(null)==0&&ArcadeEvade.distance(new ArcadeGrid())==0,"no active planner");
    }
    private static void lateEscape(){
        for(int d=0;d<4;d++)for(int side:new int[]{-3,3}){
            for(int mode=0;mode<=8;mode++){
                ArcadeGrid b=board(d);b.planned=b.changed=145000;
                ArcadeHunt h=b.hunt;Arrays.fill(h.route,d);h.margin[d]=20;
                opponent(b,mode==1?ArcadeThreats.PINK:mode==8?ArcadeThreats.BLACK:ArcadeThreats.RED,-2,side,d);
                if(mode==2)h.exposure[d]=1000;
                if(mode==3)h.margin[d]=8;
                if(mode==4)h.route[4]=(d+1)&3;
                if(mode==5)b.cells[pos(b,3,0)]=WALL;
                if(mode==6)h.position.pursuing=true;
                if(mode==7)h.coasting=true;
                h.threats.update(b,px,145000);
                ArcadeDash dash=new ArcadeDash();
                int pulse=dash.offer(b,1000,145000);
                check((mode==0||mode==8)?pulse>=190&&pulse<=342&&dash.transiting():pulse==0,
                    "late pursuit "+d+" "+mode+" pulse "+pulse);
            }
        }
    }
    public static void main(String[] args){
        lateEscape();
        directions();
        pressure();
        System.out.println(checks+" defensive lane checks passed");
    }
}
