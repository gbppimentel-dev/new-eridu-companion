package dev.gbppimentel.zzz;

import java.util.Arrays;
import static dev.gbppimentel.zzz.ArcadeGrid.*;

/** Synthetic moving bomb observations in milliseconds and zero-based tiles. */
final class ArcadeOrbTest {
    private static int checks;
    private static void expect(boolean ok,String label){
        if(!ok)throw new AssertionError(label);
        checks++;
    }
    private static final int[] loot=new int[N];
    private static void frame(ArcadeOrb orb,long time,int x,int y){
        Arrays.fill(loot,ArcadeLoot.NONE);
        if(x>=0){
            int start=id(x,y);
            loot[start]=loot[start+1]=loot[start+COL]=loot[start+COL+1]=ArcadeLoot.BOMB;
        }
        orb.update(loot,time);
    }
    private static void flash(){
        for(int off=0;off<4;off++)for(int n=1;n<=2;n++)for(int mode=0;mode<11;mode++){
            ArcadeGrid g=new ArcadeGrid();
            ArcadeOrb orb=new ArcadeOrb();
            frame(orb,100,11,12);
            frame(orb,300,11,12);
            if(mode!=1)frame(orb,1050,12,11);
            Arrays.fill(loot,ArcadeLoot.NONE);
            int p=id(mode==2?17:12,11);
            int[] square={p,p+1,p+COL+1,p+COL};
            for(int i=0;i<4;i++)loot[square[(off+i)&3]]=
                    i==0?ArcadeLoot.TROPHY:i<=n?ArcadeLoot.BODY:ArcadeLoot.BOMB;
            int tip=square[off];
            if(mode==3)g.features[tip]=ArcadeItems.HEAD;
            if(mode==4)g.features[tip]=ArcadeItems.SPIKE;
            if(mode==5)g.cells[tip]=SELF;
            if(mode==6)g.motion.covered=true;
            if(mode==7)loot[p+COL*2]=ArcadeLoot.BODY;
            if(mode==8)loot[square[(off+3)&3]]=ArcadeLoot.NONE;
            int[] before=loot.clone();
            boolean ok=orb.recoverFlash(g,loot,mode==9?2400:1600,mode==10);
            expect(ok==(mode==0),"glint "+mode+" "+off+" "+n);
            if(!ok)expect(Arrays.equals(loot,before),"preserve uncertain observations");
            else for(int v:square)expect(loot[v]==ArcadeLoot.BOMB,"restored full square");
        }
    }
    public static void main(String[] args){
        flash();
        ArcadeOrb orb=new ArcadeOrb();
        expect(!orb.active()&&orb.predict(0)==-1,"empty board");
        frame(orb,100,10,12);
        frame(orb,300,10,12);
        expect(!orb.active(),"stationary observations");
        frame(orb,300,11,11);
        expect(!orb.active(),"same frame cannot establish motion");
        frame(orb,1050,11,11);
        expect(orb.active()&&orb.predict(0)==id(11,11),"confirmed diagonal step");
        expect(orb.predict(1400)==id(12,10),"moving toward intercept");
        expect(orb.predict(-1)==-1&&orb.predict(4001)==-1,"reject unsupported horizons");

        int ahead=orb.predict(1600);
        frame(orb,1650,-1,0);
        expect(orb.active()&&orb.predict(1000)==ahead,"advance through hidden frame");
        frame(orb,2050,2,3);
        expect(orb.predict(600)==ahead,"ignore implausible jump");
        frame(orb,2690,-1,0);
        expect(orb.active(),"short loss at timeout boundary");
        frame(orb,2691,-1,0);
        expect(!orb.active()&&orb.predict(0)==-1,"bad sightings do not prolong tracking");

        frame(orb,3000,COL-3,1);
        expect(!orb.active(),"reacquisition needs a second frame");
        frame(orb,4370,COL-2,0);
        expect(orb.predict(0)==id(COL-2,0),"top right corner");
        expect(orb.predict(1370)==id(COL-3,1),"reflect both axes");
        frame(orb,4570,COL-2,0);
        expect(orb.predict(1370)==id(COL-3,1),"rebound after repeated edge reading");
        int corner=id(COL-2,ROW-2);
        for(int v=0;v<N;v++){
            boolean inside=v%COL>=COL-2&&v/COL>=ROW-2;
            expect(ArcadeOrb.contains(corner,v)==inside,"bottom right footprint "+v);
        }
        expect(!ArcadeOrb.contains(-1,corner)&&!ArcadeOrb.contains(corner,-1),"invalid tiles");
        expect(!ArcadeOrb.contains(id(COL-1,3),id(0,4)),"footprint cannot wrap rows");
        frame(orb,10,-1,0);
        expect(!orb.active()&&orb.predict(100)==-1,"new round resets motion");

        frame(orb,250,8,8);
        frame(orb,300,9,7);
        expect(!orb.active(),"too little elapsed time");
        Arrays.fill(loot,ArcadeLoot.NONE);
        loot[id(10,6)]=loot[id(11,6)]=loot[id(11,7)]=ArcadeLoot.BOMB;
        loot[id(10,7)]=ArcadeLoot.STAR;
        orb.update(loot,700);
        expect(!orb.active(),"partial square with star overlap");
        frame(orb,3000,COL-1,4);
        frame(orb,3700,COL-1,5);
        expect(!orb.active(),"wrapped squares are invalid");
        System.out.println(checks+" moving bomb checks passed.");
    }
}
