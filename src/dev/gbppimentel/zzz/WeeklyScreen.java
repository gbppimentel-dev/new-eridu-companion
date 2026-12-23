package dev.gbppimentel.zzz;
import android.graphics.Bitmap;
/** Fixed-caption and controller-focus evidence for weekly menus and squad selection. */
final class WeeklyScreen {
 boolean huntMenu,resultClear,resultExit,squad,squadReady,squadReadable,presets,presetFull;int presetColumn=-1;String presetName="";int waypointX=-1;
 boolean farmSquadReady,ariaAfterSunna;int presetTop=-1;
 PresetGrid.Frame grid;
 // At 1920 × 1080 all six visible names are on a fixed two-column grid.
 // Require the pencil at the end of the word so "Angels Team" or "Angels 2"
 // cannot match a cropped prefix. Never include the pencil or RS in name OCR.
 static boolean angelsLabel(Bitmap full,OcrEngine o,int row,int column){
  int x=170+816*column,y=134+283*row;
  int[] mark=new int[20*32];full.getPixels(mark,0,20,x+122,y+6,20,32);
  int left=0,right=0,lY=0,rY=0;
  for(int i=0;i<mark.length;i++){
   int c=mark[i];
   if((c>>16&255)<175||(c>>8&255)<175||(c&255)<175)continue;
   if(i%20<10){left++;lY+=i/20;}else{right++;rY+=i/20;}
  }
  if(left<12||right<12||lY/(double)left-rY/(double)right<4)return false;
  return WeeklyPolicy.angelsTitle(o.readLine(full,x,y,118,46))||
         WeeklyPolicy.angelsTitle(o.brightLine(full,x,y,118,46));
 }
 static PresetGrid.Frame farmGrid(Bitmap full,OcrEngine o,DailyScreen f,int[] px){
  int page=PresetGrid.viewport(px);
  if(page<0)return null;
  int slot=PresetGrid.focus(px);
  int row=-1,col=-1;
  for(int[] b:f.focusBoxes){
   int r=Math.round((b[1]-116)/283f),c=b[0]<600?0:1;
   if(r<0||r>=PresetGrid.VISIBLE||Math.abs(b[0]-(148+816*c))>14||
      Math.abs(b[1]-(116+283*r))>12||Math.abs(b[3]-b[1]-278)>16||Math.abs(b[2]-b[0]-810)>48)continue;
   if(row>=0)return null;
   row=r;col=c;
  }
  if(slot<0||row>=0&&row*2+col!=slot)return null;
  row=slot/2;col=slot%2;
  int target=-1,side=-1;
  for(int r=0;r<PresetGrid.VISIBLE;r++)for(int c=0;c<2;c++){
   if(!angelsLabel(full,o,r,c))continue;
   if(target>=0)return null;
   target=page+r;side=c;
  }
  int x=774+816*col,y=135+283*row;
  int count=WeeklyPolicy.remaining(o.readLine(full,x,y,78,44));
  if(count<0)count=WeeklyPolicy.remaining(o.brightLine(full,x,y,78,44));
  return new PresetGrid.Frame(page+row,col,target,side,count==3);
 }
 static String squadLabel(Bitmap full,OcrEngine o,int x){
  // A wide crop of Sunna's yellow tile can read blank or include the
  // element icon. Nangong Yu needs more room than the weekly name crop.
  for(int width:new int[]{180,140,204,270}){
   String name=WeeklyPolicy.squadLabel(o.readLine(full,x,895,width,39));
   if(!name.isEmpty())return name;
   name=WeeklyPolicy.squadLabel(o.brightLine(full,x,895,width,39));
   if(!name.isEmpty())return name;
  }
  return "";
 }
 boolean board,claim,milestone,huntTop,huntList,huntSetup,huntChallenge,challengeClaim,receipt,paid,next;int tile=-1,remaining=-1;String boss="";
 static double bright(int[] px,int x,int y,int w,int h,boolean green){int n=0,total=0;for(int yy=y/4;yy<(y+h)/4;yy++)for(int xx=x/4;xx<(x+w)/4;xx++){int c=px[yy*480+xx],r=c>>16&255,g=c>>8&255,b=c&255;total++;if(green?WeeklyPolicy.activeClaim(c):r>175&&g>175&&b>175)n++;}return total==0?0:(double)n/total;}
 WeeklyScreen(Bitmap full,OcrEngine o,DailyScreen f,int[] px){

  String title=DailyPolicy.clean(o.readLine(full,130,155,940,62));
  board=title.contains("three tile streak")||f.has("special points rewards","mission objective");
  if(board){
   tile=WeeklyPolicy.focusedTile(px);
   for(int[] b:f.focusBoxes){int w=b[2]-b[0],h=b[3]-b[1];if(b[0]>=100&&b[2]<=1075&&b[1]>=225&&b[3]<=940&&w>260&&w<350&&h>185&&h<245){int col=Math.round(((b[0]+b[2])/2-275)/315f),row=Math.round(((b[1]+b[3])/2-350)/230f);if(col>=0&&col<3&&row>=0&&row<3)tile=row*3+col;}}
   String button=DailyPolicy.clean(o.readLine(full,1190,870,195,45));claim=tile>=0&&button.equals("claim")&&bright(px,1210,878,165,35,true)>.04;
   milestone=DailyPolicy.clean(o.readLine(full,800,1007,278,43)).contains("claim special points rewards")&&bright(px,808,1015,255,27,false)>.15;
  }
  if(f.journal()&&f.handbookTab==2){
   String sidebar=DailyPolicy.clean(o.read(full,175,765,250,70,false));int free=WeeklyPolicy.remaining(o.readLine(full,1185,260,95,48));if(free<0)free=WeeklyPolicy.remainingDigits(o.readLine(full,1200,263,33,44),o.readLine(full,1237,263,36,44));
   huntList=(sidebar.contains("notorious hunt")||f.has("drop chances")||DailyPolicy.clean(o.readLine(full,540,258,520,30)).contains("drop chances"));if(huntList)remaining=free;
  }
  if(huntList)for(int[] b:f.focusBoxes)if(b[0]>1280&&b[2]<1660&&b[1]>305&&b[3]<435&&b[2]-b[0]>250&&b[2]-b[0]<360)huntTop=true;
  if(huntList&&f.stageTitles.isEmpty())for(int[] b:f.focusBoxes){
   if(b[0]<450||b[2]>1750||b[1]<450||b[3]>950||b[2]-b[0]<900||b[3]-b[1]<150||b[3]-b[1]>260)continue;
   int y=b[3]-56;String go=DailyPolicy.clean(o.readLine(full,1380,y-28,205,56)),name=DailyPolicy.clean(o.readLine(full,530,b[1]+30,780,65));
   if(go.equals("go")&&WeeklyPolicy.bossName(name))f.stageTitles.put(y,name);
  }
  huntChallenge=DailyPolicy.clean(o.readLine(full,480,246,620,50)).equals("weekly challenge")&&f.has("complete weekly challenges");
  if(huntChallenge)challengeClaim=WeeklyPolicy.huntClaim(o.readLine(full,1260,342,170,40),bright(px,1275,349,145,28,false),bright(px,1275,349,145,28,true));
  String quota=DailyPolicy.clean(o.readLine(full,1250,1005,330,48));
  if(quota.contains("remaining rewards")){
   remaining=WeeklyPolicy.remaining(quota);boss=DailyPolicy.clean(o.readLine(full,750,185,710,65));
   next=DailyPolicy.clean(o.readLine(full,1650,1005,170,50)).equals("next");
   huntSetup=remaining>=0&&WeeklyPolicy.bossName(boss)&&DailyPolicy.clean(o.readLine(full,760,680,410,50)).equals("challenge rewards")&&DailyPolicy.clean(o.readLine(full,760,365,330,45)).equals("current intel");
   paid=WeeklyPolicy.paid(quota+" "+f.resourceFooter+" "+f.region(1400,950,1900,1075));
  }
  if(!f.journal()){
   String deploy=DailyPolicy.clean(o.readLine(full,1680,1007,150,48)),options=DailyPolicy.clean(o.readLine(full,125,1008,205,45));
   presets=DailyPolicy.clean(o.read(full,1660,999,180,68,false)).contains("deploy preset");
   squad=!presets&&deploy.equals("deploy")&&options.equals("combat options");
   if(squad){
    String first=squadLabel(full,o,235),second=squadLabel(full,o,710),third=squadLabel(full,o,1180);
    squadReadable=!first.isEmpty()&&!second.isEmpty()&&!third.isEmpty();
    squadReady=WeeklyPolicy.requiredSquad(first,second,third);
    int order=WeeklyPolicy.farmOrder(first,second,third);
    farmSquadReady=order!=0;ariaAfterSunna=order>0;
   }
   if(presets&&DailyAutomation.squadReading)grid=farmGrid(full,o,f,px);
   if(presets&&!DailyAutomation.squadReading)for(int[] b:f.focusBoxes){
    int width=b[2]-b[0],height=b[3]-b[1];
    if(b[0]<130||b[2]>1800||b[1]<100||b[3]>975||width<700||width>900||height<210||height>310)continue;
    presetTop=b[1];presetColumn=b[0]<600?0:1;
    presetName=DailyPolicy.clean(o.readLine(full,b[0]+22,b[1]+17,520,45));
    if(presetName.isEmpty())presetName=DailyPolicy.clean(o.brightLine(full,b[0]+22,b[1]+17,520,45));
    int count=WeeklyPolicy.remaining(o.readLine(full,b[2]-180,b[1]+17,95,45));
    if(count<0)count=WeeklyPolicy.remaining(o.brightLine(full,b[2]-180,b[1]+17,95,45));
    presetFull=count==3;
   }
   if(!squad&&!presets&&!board&&!huntSetup&&!huntChallenge&&!f.bossBar){int[] marker=WeeklyWaypoint.locate(px);if(marker!=null){waypointX=marker[0];}}
  }
  if(f.results()){
   String objective=DailyPolicy.clean(o.read(full,125,667,350,65,false)),progress=o.readLine(full,535,678,78,43),exit=DailyPolicy.clean(o.readLine(full,1620,1005,225,55));
   resultExit=exit.equals("exit");resultClear=WeeklyPolicy.clearedResult(objective,progress,exit);
  }
  if(!f.journal()&&!squad&&!presets&&!huntSetup)huntMenu=f.has("remaining rewards","time left this cycle")||DailyPolicy.clean(o.readLine(full,195,995,350,37)).contains("remaining rewards")&&DailyPolicy.clean(o.readLine(full,195,1030,420,37)).contains("time left this cycle");
  receipt=f.rewardPopup||f.has("obtained")&&f.find("confirm",700,650,1250,850)!=null;
 }
}
