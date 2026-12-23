package dev.gbppimentel.zzz;
import java.util.StringJoiner;

/** Exercise the actual controller decision logic with synthetic menu observations. */
public final class PresetGridTest {
 private static int checks;
 private static void require(boolean ok,String reason){
  if(!ok)throw new AssertionError(reason);
 }
 private static void check(boolean ok,String reason){require(ok,reason);checks++;}
 private static PresetGrid.Frame frame(int row,int col,int targetRow,int targetCol,boolean full){
  return new PresetGrid.Frame(row,col,targetRow,targetCol,full);
 }

 private static int[] scrollbar(int start,boolean obstructed){
  int[] pixels=new int[480*270];
  for(int y=start;y<start+61;y++)pixels[y*480+469]=0xff7e7e7e;
  if(obstructed)for(int y=120;y<=158;y++)pixels[y*480+469]=0xff5087bb;
  return pixels;
 }
 private static void border(int[] px,int slot,int color){
  int x=37+(slot%2)*204,y=Math.round((116+(slot/2)*283)/4f);
  for(int i=9;i<193;i++)if(i%6!=0)px[y*480+x+i]=px[(y+69)*480+x+i]=color;
  for(int i=8;i<62;i++)if(i%5!=0)px[(y+i)*480+x]=px[(y+i)*480+x+201]=color;
 }
 private static void focusChecks(){
  check(PresetGrid.focus(null)<0,"Missing image");
  for(int slot=0;slot<6;slot++){
   int[] px=new int[480*270];
   border(px,slot,0xff908d0e);
   check(PresetGrid.focus(px)==slot,"Pulsing outline "+slot);
   border(px,(slot+1)%6,0xffe2f210);
   check(PresetGrid.focus(px)<0,"Competing outlines "+slot);
   border(px,slot,0xff888888);
   check(PresetGrid.focus(px)==(slot+1)%6,"Grey card "+slot);
  }
  int[] fragment=new int[480*270];
  border(fragment,0,0xffcad810);
  java.util.Arrays.fill(fragment,29*480,30*480,0);
  check(PresetGrid.focus(fragment)<0,"Missing top edge");
 }
 private static void scrollPositions(){
  int[] starts={36,56,75,95,114,134,153,173};
  for(int i=0;i<starts.length;i++){
   check(PresetGrid.viewport(scrollbar(starts[i],false))==i,"Wrong visible rows at scroll "+i);
   check(PresetGrid.viewport(scrollbar(starts[i],true))==i,"Floating overlay at scroll "+i);
  }
  check(PresetGrid.viewport(null)==-1,"No image");
  check(PresetGrid.viewport(new int[480*270])==-1,"No scrollbar");
  check(PresetGrid.viewport(scrollbar(46,false))==-1,"Scrollbar mid-animation must not imply a row");
 }

 // Three rows are visible. Once focus reaches the bottom of the viewport,
 // DOWN can change the absolute row without moving the outline on screen.
 private static final class Menu {
  final PresetGrid grid=new PresetGrid();
  final int wanted,side;
  final StringJoiner inputs=new StringJoiner(" ");
  int row,col,top,reads;
  boolean jump,reversed,reachedEnd;
  Menu(int start,int column,int wanted,int side){
   row=start;col=column;top=Math.max(0,start-2);
   this.wanted=wanted;this.side=side;
  }
  PresetGrid.Frame read(){
   boolean visible=wanted>=top&&wanted<top+3;
   // All unrelated presets are also full, so 3/3 alone cannot select one.
   return frame(row,col,visible?wanted:-1,visible?side:-1,true);
  }
  String position(){return "focus "+row+","+col+" target "+wanted+","+side;}
  String run(){
   for(int tick=0;tick<120;tick++){
    reachedEnd|=row==9;
    String key=grid.observe(read());
    reads++;
    if("WAIT".equals(key))continue;
    if("STOP".equals(key))return key;
    inputs.add(key);
    require(reads>=2,"Input on an unsettled observation at "+position());
    if("A".equals(key)){
     require(row==wanted&&col==side,"Applied another preset at "+position());
     return key;
    }
    if(row==wanted)require("LEFT".equals(key)||"RIGHT".equals(key),"Skipped the target row at "+position());
    // One stale frame after every input simulates a slow cursor or scroll.
    require("WAIT".equals(grid.observe(read())),"Repeated a key before movement at "+position());
    switch(key){
     case "DOWN":
      if(jump&&row==wanted-1){row+=2;jump=false;}
      else row++;
      break;
     case "UP":if(row==wanted+1)reversed=true;row--;break;
     case "RIGHT":col++;break;
     case "LEFT":col--;break;
     default:throw new AssertionError("Unsafe preset input "+key);
    }
    require(row>=0&&row<10&&col>=0&&col<2,"Input beyond grid at "+position());
    if(row<top)top=row;
    if(row>top+2)top=row-2;
    reads=0;
   }
   throw new AssertionError("Unbounded navigation at "+position());
  }
 }

 private static void gridCoverage(){
  for(int[] start:new int[][]{{0,0},{0,1},{5,0},{9,1}}){
   for(int row=0;row<10;row++)for(int col=0;col<2;col++){
    Menu m=new Menu(start[0],start[1],row,col);
    check("A".equals(m.run()),"Skipped a full target at "+m.position());
   }
  }
  for(int col=0;col<2;col++){
   // Move from row 2 to 4 with row 3 now visible immediately above focus.
   Menu m=new Menu(0,0,3,col);
   m.jump=true;
   check("A".equals(m.run())&&!m.jump&&m.reversed,"Did not return to skipped row in column "+col);
  }
  // The fourth row enters at the same screen y as the third. Read both
  // columns before moving again, then select only after RIGHT is observed.
  Menu fourth=new Menu(0,0,3,1);
  check("A".equals(fourth.run())&&fourth.inputs.toString().equals("DOWN DOWN DOWN RIGHT A"),
        "Unexpected scroll route "+fourth.inputs);
  Menu above=new Menu(5,1,0,0);
  check("A".equals(above.run())&&above.reachedEnd,"Lost earlier rows after a lower starting position");
  Menu absent=new Menu(0,0,-1,-1);
  check("STOP".equals(absent.run())&&absent.reachedEnd,"A full unrelated preset cannot replace Angels");
 }

 private static void unacknowledgedMovement(){
  for(boolean horizontal:new boolean[]{false,true}){
   PresetGrid grid=new PresetGrid();
   PresetGrid.Frame before=horizontal?frame(0,0,0,1,true):frame(0,0,-1,-1,true);
   check("WAIT".equals(grid.observe(before)),"First observation must settle");
   check((horizontal?"RIGHT":"DOWN").equals(grid.observe(before)),"Expected a single cursor move");
   boolean stopped=false;
   for(int n=0;n<8;n++){
    String key=grid.observe(before);
    if("STOP".equals(key)){stopped=true;break;}
    require("WAIT".equals(key),"Unacknowledged movement caused a blind "+key);
   }
   check(stopped,"No acknowledgement must stop within eight frames");
  }
  PresetGrid grid=new PresetGrid();
  grid.observe(frame(2,0,-1,-1,true));
  check("DOWN".equals(grid.observe(frame(2,0,-1,-1,true))),"Scroll requested");
  for(int n=0;n<2;n++){
   // A change of column and a matching label do not acknowledge DOWN.
   check("WAIT".equals(grid.observe(frame(2,1,2,1,true))),"Wrong axis acknowledged movement");
  }
  check("WAIT".equals(grid.observe(frame(3,0,3,0,true))),"Acknowledge the scroll first");
  check("A".equals(grid.observe(frame(3,0,3,0,true))),"Apply after the correct scroll settles");
  check("STOP".equals(grid.observe(frame(3,0,3,0,true))),"Never apply twice");
 }

 private static void unstableTarget(){
  // Never combine unrelated glimpses of the name and the full-squad count.
  PresetGrid grid=new PresetGrid();
  check("WAIT".equals(grid.observe(frame(4,1,4,1,true))),"One matching read");
  check("WAIT".equals(grid.observe(null)),"Missing frame");
  check("WAIT".equals(grid.observe(frame(4,1,4,1,true))),"Stale evidence survived a missing frame");
  check("WAIT".equals(grid.observe(frame(4,1,4,1,false))),"Partial squad during selection");
  check("WAIT".equals(grid.observe(frame(4,1,4,1,true))),"Count must settle again");
  check("A".equals(grid.observe(frame(4,1,4,1,true))),"Two complete reads allow selection");
  grid=new PresetGrid();
  check("WAIT".equals(grid.observe(frame(3,0,3,0,true))),"Transient name");
  check("WAIT".equals(grid.observe(frame(3,0,3,1,true))),"Target changed columns");
  check("RIGHT".equals(grid.observe(frame(3,0,3,1,true))),"Reacquire target in the other column");
  grid=new PresetGrid();
  for(int i=0;i<8;i++){
   String key=grid.observe(frame(6,1,6,1,false));
   require("WAIT".equals(key)||"STOP".equals(key),"Incomplete Angels must never be applied");
   if("STOP".equals(key))break;
  }
 }

 public static void main(String[] args){
  focusChecks();
  scrollPositions();
  gridCoverage();
  unacknowledgedMovement();
  unstableTarget();
  System.out.println(checks+" preset navigation checks passed");
 }
}
