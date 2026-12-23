package dev.gbppimentel.zzz;

/** One acknowledged controller move at a time. Only a full, focused Angels may be applied. */
final class PresetGrid {
 static final int ROWS=10,VISIBLE=3;
 static final class Frame {
  final int row,column,targetRow,targetColumn;
  final boolean full;
  Frame(int row,int column,int targetRow,int targetColumn,boolean full){
   this.row=row;this.column=column;this.targetRow=targetRow;this.targetColumn=targetColumn;this.full=full;
  }
  boolean valid(){
   return row>=0&&row<ROWS&&column>=0&&column<=1&&
    (targetRow==-1&&targetColumn==-1||targetRow>=0&&targetRow<ROWS&&targetColumn>=0&&targetColumn<=1&&Math.abs(targetRow-row)<VISIBLE);
  }
  boolean same(Frame f){
   return f!=null&&row==f.row&&column==f.column&&targetRow==f.targetRow&&targetColumn==f.targetColumn&&full==f.full;
  }
 }

 // The animated outline can separate into several components while it
 // pulses. Check four independent straight edges, omitting rounded corners.
 static int focus(int[] px){
  if(px==null||px.length!=480*270)return -1;
  int result=-1;
  for(int i=0;i<VISIBLE*2;i++){
   int x=37+(i%2)*204,y=Math.round((116+(i/2)*283)/4f);
   if(edge(px,x+9,y,184,1)&&edge(px,x+9,y+69,184,1)&&
      edge(px,x,y+8,54,480)&&edge(px,x+201,y+8,54,480)){
    if(result>=0)return -1;
    result=i;
   }
  }
  return result;
 }
 private static boolean edge(int[] px,int x,int y,int n,int step){
  int hits=0,across=step==1?480:1;
  for(int i=0,pos=y*480+x;i<n;i++,pos+=step){
   for(int delta=-1;delta<=1;delta++){
    int c=px[pos+delta*across],r=c>>16&255,g=c>>8&255,b=c&255;
    if(r>60&&g>60&&r*10>=g*6&&g*10>=r*7&&b*2<Math.min(r,g)){hits++;break;}
   }
  }
  return hits*10>=n*6;
 }

 // The yellow outline stays at the bottom on consecutive scrolls. Fit the
 // scrollbar thumb instead of using its screen y coordinate as a row number.
 // Partial occlusion (e.g. a floating video) is OK if the fit is unique.
 static int viewport(int[] px){
  if(px==null||px.length!=480*270)return -1;
  int[] hits=new int[ROWS-VISIBLE+1],errors=new int[hits.length];
  for(int y=36;y<=233;y++){
   if(y>=120&&y<=158)continue;
   int rgb=px[y*480+469],r=(rgb>>16)&255,g=(rgb>>8)&255,b=rgb&255;
   boolean thumb=Math.abs(r-126)<=6&&Math.abs(g-126)<=6&&Math.abs(b-126)<=6;
   for(int page=0;page<hits.length;page++){
    int start=36+Math.round(page*137f/(ROWS-VISIBLE));
    boolean inside=y>=start&&y<start+61;
    if(inside&&thumb)hits[page]++;
    if(inside!=thumb)errors[page]++;
   }
  }
  int best=-1,runner=999,score=999;
  for(int i=0;i<hits.length;i++){
   if(errors[i]<score){runner=score;best=i;score=errors[i];}
   else runner=Math.min(runner,errors[i]);
  }
  return best>=0&&hits[best]>=18&&score<=10&&runner-score>=5?best:-1;
 }

 private Frame previous,origin;
 private String pending="";
 private boolean upwards,finished;
 private int waiting,moves;
 private String stop(){finished=true;return "STOP";}
 private boolean moved(Frame f){
  if(origin==null)return true;
  switch(pending){
   case "UP":return f.column==origin.column&&f.row<origin.row;
   case "DOWN":return f.column==origin.column&&f.row>origin.row;
   case "LEFT":return f.row==origin.row&&f.column==0;
   case "RIGHT":return f.row==origin.row&&f.column==1;
   default:return false;
  }
 }
 String observe(Frame f){
  if(finished||++waiting>=8)return stop();
  if(f==null||!f.valid()||!moved(f)){previous=null;return "WAIT";}
  if(!f.same(previous)){previous=f;return "WAIT";}
  String key;
  if(f.targetRow>=0){
   // If a physical input repeated, the target may now be above us.
   if(f.row!=f.targetRow)key=f.row<f.targetRow?"DOWN":"UP";
   else if(f.column!=f.targetColumn)key=f.column<f.targetColumn?"RIGHT":"LEFT";
   else if(!f.full)return stop();
   else{finished=true;return "A";}
  }else{
   if(f.row==ROWS-1)upwards=true;
   if(upwards&&f.row==0)return stop();
   key=upwards?"UP":"DOWN";
  }
  if(++moves>2*ROWS+4)return stop();
  pending=key;origin=f;previous=null;waiting=0;return key;
 }
}
