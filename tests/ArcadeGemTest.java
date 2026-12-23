package dev.gbppimentel.zzz;

import java.util.Arrays;
import static dev.gbppimentel.zzz.ArcadeGrid.*;

/** Synthetic host checks. Times in milliseconds, zero-based grid coordinates. */
final class ArcadeGemTest {
    private static int checks;
    private static void expect(boolean ok,String label){
        if(!ok)throw new AssertionError(label);
        checks++;
    }
    private static final ArcadeGrid grid=new ArcadeGrid();
    private static void frame(ArcadeGem gem,long time,int x,int y){
        Arrays.fill(grid.cells,OPEN);Arrays.fill(grid.features,0);
        if(x>=0)grid.cells[id(x,y)]=grid.features[id(x,y)]=DIAMOND;
        gem.update(grid,time);
    }
    public static void main(String[] args)throws Exception{
        ArcadeGem gem=new ArcadeGem();
        grid.at=id(13,18);grid.phase=0;
        expect(gem.current()==-1&&gem.target(1)==-1,"empty");
        // The first sighting and the next visible row were
        // separated by one blank frame. Turning away loses the crossing.
        frame(gem,29740,15,20);
        expect(gem.current()==id(15,20),"first clear position");
        expect(gem.target(0)==id(15,20)&&gem.target(1)==id(15,19),"incoming step");
        expect(gem.target(4)==id(15,19),"project pickup instead of old square");
        frame(gem,29938,-1,0);
        expect(gem.current()==id(15,20)&&gem.target(2)==id(15,19),"one obscured frame");
        frame(gem,30103,15,19);
        expect(gem.target(1)==id(15,19)&&gem.target(4)==id(15,18),"measured crossing");
        expect(gem.target(10)==id(15,17),"two-step projection");
        expect(grid.cells[id(15,18)]==OPEN,"prediction does not mutate cells");
        frame(gem,30268,-1,0);
        frame(gem,30436,-1,0);
        expect(gem.target(1)==-1&&gem.current()==-1,"lost track expires");
        // Rebound at row zero, then a measured downward step.
        frame(gem,31500,14,1);frame(gem,31800,14,0);
        expect(gem.target(1)==id(14,0)&&gem.target(5)==id(14,1),"top rebound");
        frame(gem,32200,14,0);frame(gem,32550,14,0);frame(gem,32740,14,1);
        expect(gem.target(6)==id(14,2),"downward motion");
        // The later wave moved right across row five.
        frame(gem,179900,27,5);frame(gem,180120,28,5);
        expect(gem.target(6)==id(27,5),"right rebound");
        frame(gem,180500,28,5);frame(gem,180900,28,5);frame(gem,181120,27,5);
        expect(gem.target(6)==id(26,5),"leftward motion");
        frame(gem,182200,2,8);frame(gem,182490,3,8);
        expect(gem.target(6)==id(4,8),"rightward motion");
        grid.at=id(3,8);gem.update(grid,182650);
        expect(gem.current()==-1,"already collected");
        frame(gem,183200,6,10);
        grid.cells[id(6,10)]=BLOCK;gem.update(grid,183380);
        expect(gem.current()==-1,"opponent covers diamond");
        frame(gem,183800,-1,0);
        grid.cells[id(2,3)]=grid.cells[id(3,3)]=DIAMOND;
        gem.update(grid,183900);
        expect(gem.current()==-1,"ignore turquoise cluster");
        grid.cells[id(3,3)]=OPEN;gem.update(grid,184100);
        expect(gem.current()==-1,"ignore a single weak reading");
        gem.update(grid,184290);
        expect(gem.current()==id(2,3),"persistent weak readings");
        frame(gem,1,-1,0);
        expect(gem.current()==-1&&gem.target(-1)==-1,"clock reset");
        System.out.println(checks+" gem checks passed.");
    }
}
