package dev.gbppimentel.zzz;

import android.graphics.Bitmap;
import com.googlecode.tesseract.android.ResultIterator;
import java.util.*;

/** A transient local screen. Raw OCR and pixels are never written to disk. */
final class DailyScreen {
 static double orangeRatio(int[] pixels,int left,int top,int right,int bottom){int count=0,total=0;for(int y=top/4;y<bottom/4;y++)for(int x=left/4;x<right/4;x++){int c=pixels[y*480+x],r=c>>16&255,g=c>>8&255,b=c&255;total++;if(r>160&&g<145&&b<100&&r>g*1.5)count++;}return total==0?0:(double)count/total;}
 static final class Line {
  final String text;final int left,top,right,bottom;
  Line(String text,int[] box){this.text=DailyPolicy.clean(text);left=box[0]*2;top=box[1]*2;right=box[2]*2;bottom=box[3]*2;}
  int x(){return (left+right)/2;}int y(){return (top+bottom)/2;}
 }
 final List<int[]> focusBoxes=new ArrayList<>();
 boolean bossBar;
 boolean eventReceipt;
 WeeklyScreen weekly;
 PatrolStage patrol;
 String patrolRow="";
 String quickAreaGrid="";
 int patrolTop=-1;
 ControllerSetupScreen setup;
 CombatRotation.Frame combat;
 final long at=System.currentTimeMillis();final List<Line> lines=new ArrayList<>();
 boolean coffeeDialogue;String coffeeBody="";
 boolean gameMenu,cityControls,coffeeRewardReceipt,rewardPopup,discSetup,templeClaimReady,templeRewardReceipt,storeOpeningConfirm,templeStartReady,templeRunning;int templeTab=-1;String receiptItem="",receiptConfirm="";String text="",resourceFooter="",rewardText="",rewardLeft="",rewardRight="",focusedTitle="",focusedProgress="";int headerBattery=-1,handbookTab=-1,backupAmount=-1,obtainedBattery=-1;int[] focusedCard,travelAreaFocus,travelShortcutFocus;boolean weeklySelected,dailyActivityComplete,pendingDailyRewards,battleResults,battleCleared,farmingCategories;final String phase;final Map<Integer,String> cardProgress=new HashMap<>();final Map<Integer,String> stageTitles=new LinkedHashMap<>();final boolean touch,bookHud;final double cityScore;
 private static int readHandbookBattery(Bitmap full,OcrEngine ocr){
  final int left=1080,width=520,height=36;
  int[] band=new int[width*height];
  full.getPixels(band,0,width,left,50,width,height);
  int[] counter=DailyPolicy.handbookCounter(band,width);
  if(counter==null)return -1;
  int x=left+counter[0],w=counter[1];
  return DailyPolicy.handbookBattery(ocr.readLine(full,x,43,w,48),ocr.brightLine(full,x,43,w,48));
 }
 DailyScreen(Bitmap full,OcrEngine ocr,HudClassifier classifier,boolean combatFast){
  Bitmap small=Bitmap.createScaledBitmap(full,960,540,true),reduced=Bitmap.createScaledBitmap(full,480,270,true);
  int[] pixels=new int[480*270];reduced.getPixels(pixels,0,480,0,0,480,270);reduced.recycle();bossBar=WeeklyPolicy.bossBar(pixels);findFocus(pixels);travelAreaFocus=ControllerFocus.travel(pixels,false);travelShortcutFocus=ControllerFocus.travel(pixels,true);HudClassifier.Result result=classifier.classify(pixels);phase=result.phase;cityScore=result.city;
  boolean match=false;for(HudClassifier.Template template:classifier.templates)if(template.phase.equals("city")&&template.x==30&&template.y==14)match=classifier.match(template,pixels)>.85;touch=match;boolean book=false;for(HudClassifier.Template template:classifier.templates)if(template.phase.equals("handbook"))book=classifier.match(template,pixels)>.88;handbookTab=selectedHandbookTab();
  if(!book&&handbookTab>=0){String[] captions=new String[5];int[] centers={795,984,1174,1364,1549};for(int i=0;i<5;i++)captions[i]=ocr.readLine(full,centers[i]-90,138,180,52);book=DailyPolicy.handbookHeader(handbookTab,captions);}bookHud=book;
  String raw="";ResultIterator iterator=null;
  try{
   if(combatFast&&(phase.equals("combat")||CombatHudSignals.controllerVisible(pixels,480,270))){text="";return;}
   ocr.api.setPageSegMode(11);ocr.api.setVariable("tessedit_char_whitelist","");ocr.api.setImage(small);raw=ocr.api.getUTF8Text();iterator=ocr.api.getResultIterator();
   if(iterator!=null){iterator.begin();do{String line=iterator.getUTF8Text(2);if(line!=null&&!line.trim().isEmpty())lines.add(new Line(line,iterator.getBoundingBox(2)));}while(iterator.next(2));}
  }finally{if(iterator!=null)iterator.delete();ocr.api.clear();small.recycle();}
  text=DailyPolicy.clean(raw==null?"":raw);
  if(combatFast&&CombatHudSignals.chainPrompt(text))return;
  if(!journal()&&!phase.equals("combat")){
   coffeeDialogue=DailyPolicy.clean(ocr.readLine(full,820,790,280,50)).equals("tin master");
   if(coffeeDialogue)coffeeBody=DailyPolicy.clean(ocr.read(full,450,850,1030,160,false));
  }
  if(!journal()&&!phase.equals("combat")){
   String message=ocr.readLine(full,435,482,1060,48),singleLine=ocr.readLine(full,460,502,1000,48);
   if(DailyPolicy.clean(message).contains("store opening")||DailyPolicy.clean(message).contains("dennies")||DailyPolicy.clean(singleLine).contains("dennies")||has("prosperous")||has("prosperity")){
    String ending=ocr.readLine(full,910,528,110,40),button=ocr.readLine(full,890,622,200,48);
    if(!DailyPolicy.confirmCaption(button))button=ocr.readLine(full,895,603,200,48);
    storeOpeningConfirm=DailyPolicy.storeOpeningPopup(singleLine,button)||DailyPolicy.storeOpeningConfirmation(message,ending,button)||DailyPolicy.storeOpeningPopup(message+" "+ending,button)||DailyPolicy.storeOpeningPopup(text,button);
   }
  }
  if(!journal()&&!phase.equals("combat")){
   String log=DailyPolicy.clean(ocr.readLine(full,1240,150,180,38)),auto=DailyPolicy.clean(ocr.readLine(full,1460,125,205,50));
   if(log.equals("log")&&auto.equals("auto manage")){
    templeTab=DailyPolicy.templeTab(orangeRatio(pixels,1235,112,1420,182),orangeRatio(pixels,1468,112,1645,182));
    if(templeTab==1){String action=DailyPolicy.clean(ocr.readLine(full,1175,868,160,33)),label=DailyPolicy.clean(ocr.readLine(full,1135,899,260,34));templeStartReady=action.equals("start")&&label.equals("auto manage");templeRunning=action.equals("stop")&&label.equals("auto manage");}
   }
  }
  if(!journal()&&!phase.equals("combat")){
   // Isolate complete footer captions: the previous crops began inside each word
   // and included the next icon's label, preventing the final reserve top-up.
   String options=ocr.readLine(full,620,1018,110,40),storage=ocr.readLine(full,1070,1018,120,40),agents=ocr.readLine(full,1205,1018,120,40);
   gameMenu=DailyPolicy.gameMenu(options,storage,agents)||has("options","storage","agents");
   // Retry opening menus only from the city HUD with visible mission controls.
   cityControls=!gameMenu&&phase.equals("exploring")&&!touch&&cityScore>.85&&find("go to mission target")!=null;
  }
  // Static menu proof remains readable when low Battery disables Next.
  if(!journal()&&!phase.equals("combat")){
   String attributes=DailyPolicy.clean(ocr.readLine(full,840,263,380,55));
   if(attributes.equals("buffed attributes")){
    String rewards=DailyPolicy.clean(ocr.readLine(full,840,490,330,50));
    String view=DailyPolicy.clean(ocr.readLine(full,1580,485,200,50));
    discSetup=rewards.equals("reward details")&&view.equals("view rewards");
   }
  }
  if(!journal()&&!phase.equals("combat")){
   String title=ocr.readLine(full,800,395,350,55);
   if(DailyPolicy.clean(title).equals("obtain rewards")){
    String confirm=ocr.readLine(full,880,685,200,50);templeRewardReceipt=DailyPolicy.templeRewardReceipt(title,confirm,ocr.readLine(full,985,620,140,40));
    if(!templeRewardReceipt&&DailyPolicy.clean(confirm).equals("confirm")){String items=DailyPolicy.clean(ocr.readLine(full,910,624,105,23)+" "+ocr.readLine(full,910,646,105,23));if(items.equals("cloud crest"))templeRewardReceipt=DailyPolicy.templeRewardReceipt(title,confirm,"cloud crest");}
   }
  }
    if(templeTab==1){
   templeClaimReady=DailyPolicy.templeClaimReady(ocr.readLine(full,1000,775,470,50),ocr.readLine(full,1175,871,160,30),ocr.readLine(full,1175,903,160,30));
   if(templeClaimReady)text+=" auto management completed claim revenue";
  }
  if(!journal())text+=" "+DailyPolicy.clean(ocr.readLine(full,780,145,420,55));if(!journal()){boolean tall=false;for(int[] box:focusBoxes)if(box[1]>200&&box[1]<450&&box[3]>800&&box[3]<950&&box[3]-box[1]>400&&box[2]-box[0]>140&&box[2]-box[0]<260)tall=true;if(tall){String first=DailyPolicy.clean(ocr.readLine(full,425,605,110,23))+" "+DailyPolicy.clean(ocr.readLine(full,415,628,130,24)),skill=DailyPolicy.clean(ocr.readLine(full,1135,604,150,44)),custom=DailyPolicy.clean(ocr.readLine(full,1380,604,150,44));farmingCategories=first.contains("basic")&&first.contains("material")||skill.contains("agent skill")&&custom.contains("custom");text+=" "+first+" "+skill+" "+custom;}}if(!journal()){boolean expertCards=false;for(int[] box:focusBoxes)if(box[0]>80&&box[1]>150&&box[1]<300&&box[2]-box[0]>300&&box[2]-box[0]<450&&box[3]-box[1]>600&&box[3]-box[1]<750)expertCards=true;if(expertCards){String rewards=DailyPolicy.clean(ocr.readLine(full,1160,1005,210,50)),related=DailyPolicy.clean(ocr.readLine(full,1400,1005,215,50));if(rewards.contains("reward details")&&related.contains("related agent"))farmingCategories=true;}}if(!journal()){String complete=DailyPolicy.clean(ocr.readLine(full,1610,1007,220,55)),again=DailyPolicy.clean(ocr.readLine(full,1240,1007,270,55));if(complete.contains("complete")&&again.contains("do it again")){battleResults=true;lines.add(new Line(complete,new int[]{805,503,915,531}));lines.add(new Line(again,new int[]{620,503,755,531}));battleCleared=ocr.readLine(full,520,675,95,42).replace(" ","").equals("1/1");text+=" "+complete+" "+again;}}if(!journal()&&has("current period limit")&&has("auto manage")){String stop=DailyPolicy.clean(ocr.readLine(full,1110,865,235,33)),manage=DailyPolicy.clean(ocr.readLine(full,1100,897,265,33)),timer=DailyPolicy.clean(ocr.readLine(full,850,775,290,45));if(stop.contains("stop")&&manage.contains("auto manage"))text+=" stop auto manage";text+=" "+timer;}if(has("teleport")||has("obtained")||has("obtain rewards")||has("restore battery"))readRegion(full,600,450,720,320,ocr);if(has("challenge rewards")){
   // Keep the original amount-bearing line for Dennies. The two material
   // names wrap separately and the right item is beyond that line.
   rewardText=DailyPolicy.clean(ocr.readLine(full,540,365,400,50));
   rewardLeft=DailyPolicy.clean(ocr.read(full,554,363,278,55,false));
   rewardRight=DailyPolicy.clean(ocr.read(full,1032,363,278,55,false));
   text+=" "+rewardText;
  }
  if(has("modify")||has("rename"))readRegion(full,780,680,660,290,ocr);if(phase.equals("exploring"))text+=" "+DailyPolicy.clean(ocr.readLine(full,800,240,300,60))+" "+DailyPolicy.clean(ocr.readLine(full,800,55,300,60));if(!journal()&&!phase.equals("combat")){text+=" "+DailyPolicy.clean(ocr.readLine(full,1080,945,700,60))+" "+DailyPolicy.clean(ocr.readLine(full,660,948,700,55))+" "+DailyPolicy.clean(ocr.readLine(full,800,880,350,55))+" "+DailyPolicy.clean(ocr.readLine(full,820,840,290,55))+" "+DailyPolicy.clean(ocr.readLine(full,820,790,280,45))+" "+DailyPolicy.clean(ocr.readLine(full,1370,1005,240,50))+" "+DailyPolicy.clean(ocr.readLine(full,55,1000,440,60));}if(!journal()&&!phase.equals("combat")){text+=" "+DailyPolicy.clean(ocr.readLine(full,1430,20,200,60));text+=" "+DailyPolicy.clean(ocr.readLine(full,1330,660,310,45))+" "+DailyPolicy.clean(ocr.readLine(full,1240,700,480,45));text+=" "+DailyPolicy.clean(ocr.readLine(full,615,1020,110,50))+" "+DailyPolicy.clean(ocr.readLine(full,1075,1020,100,50))+" "+DailyPolicy.clean(ocr.readLine(full,1200,1020,100,50));text+=" "+DailyPolicy.clean(ocr.readLine(full,1785,925,135,65));String storeHeader=DailyPolicy.clean(ocr.readLine(full,1300,23,260,34))+" "+DailyPolicy.clean(ocr.readLine(full,1280,48,280,35));if(storeHeader.contains("performance")){text+=" business performance "+DailyPolicy.clean(ocr.readLine(full,1620,875,155,65))+" "+DailyPolicy.clean(ocr.readLine(full,895,515,200,32))+" "+DailyPolicy.clean(ocr.readLine(full,895,543,200,32));}text+=" "+DailyPolicy.clean(ocr.readLine(full,60,230,370,45))+" "+DailyPolicy.clean(ocr.readLine(full,60,175,300,50));}if(!journal()){boolean travel=false;for(int[] box:focusBoxes)if(box[0]>=0&&box[1]>=95&&box[3]<935&&box[2]-box[0]>450&&box[3]-box[1]>180)travel=true;if(travel)for(int i=0;i<6;i++){int x=75+i*300;String label=ocr.readLine(full,x,1025,280,45);if(!label.isEmpty()){lines.add(new Line(label,new int[]{x/2,1025/2,(x+280)/2,1070/2}));text+=" "+DailyPolicy.clean(label);}}}if(journal())text+=" "+DailyPolicy.clean(ocr.readLine(full,390,242,290,46));
  if(journal())headerBattery=readHandbookBattery(full,ocr);
  if(!journal()&&has("challenge rewards")){text+=" "+DailyPolicy.clean(ocr.readLine(full,1360,675,235,50));String next=DailyPolicy.clean(ocr.readLine(full,1650,1005,160,50));if(next.equals("next")){text+=" next";lines.add(new Line(next,new int[]{825,502,905,527}));}}if(has("waves of enemies")||has("combat options")||has("challenge results")||find("next",1450,950,1850,1075)!=null)resourceFooter=ocr.readLine(full,1450,998,180,60);
   // The active slot adds A and pencil icons beside the first line.
   // Keep both reads inside the label so they cannot become extra words.
   if(has("waves of enemies"))for(int i=0;i<4;i++){
    int x=130+i*343;
    String label=ocr.readLine(full,x,728,198,27)+" "+ocr.readLine(full,x,754,198,29);
    lines.add(new Line(label,new int[]{x/2,364,(x+198)/2,392}));
    text+=" "+DailyPolicy.clean(label);
   }
   if(!journal()&&DailyPolicy.clean(ocr.readLine(full,590,300,260,60)).contains("quick use")){String item=DailyPolicy.clean(ocr.readLine(full,785,430,480,45)),quantityLabel=DailyPolicy.clean(ocr.readLine(full,765,600,155,48));if(item.contains("backup battery charge")&&quantityLabel.contains("quantity")){String value=ocr.readLine(full,925,603,180,42);int n=DailyPolicy.chargeQuantity(value,ocr.read(full,925,603,180,42,true));if(n>0){if(n<=240){backupAmount=n;text+=" backup battery charge quantity "+DailyPolicy.clean(ocr.readLine(full,850,730,240,55));}}}}if(!journal()&&has("waves of enemies")){for(int[] box:focusBoxes){if(box[0]<90||box[1]<700||box[3]>900||box[2]-box[0]<250||box[2]-box[0]>350||box[3]-box[1]<100)continue;int x=box[2]+25;if(x+230>1900)x=box[0]-255;if(x<0)continue;String start=DailyPolicy.clean(ocr.readLine(full,x,724,230,50)),modify=DailyPolicy.clean(ocr.readLine(full,x,806,230,50)),rename=DailyPolicy.clean(ocr.readLine(full,x,888,230,50));if(start.equals("start combat")&&modify.equals("modify")){text+=" start combat modify";lines.add(new Line(start,new int[]{x/2,362,(x+230)/2,387}));}}}if(!journal()&&has("server connection timed out","attempt to reconnect")){String reconnect=DailyPolicy.clean(ocr.readLine(full,1030,600,210,55)),login=DailyPolicy.clean(ocr.readLine(full,715,600,225,55));if(reconnect.equals("reconnect")&&login.equals("log in again")){text+=" log in again reconnect";lines.add(new Line(reconnect,new int[]{515,300,620,327}));}}if(!journal()&&has("exit burnout mode","normal levels")){String confirm=DailyPolicy.clean(ocr.readLine(full,1030,620,200,55)),cancel=DailyPolicy.clean(ocr.readLine(full,760,620,200,55));if(confirm.equals("confirm")&&cancel.equals("cancel")){text+=" confirm cancel";lines.add(new Line(confirm,new int[]{515,310,615,337}));}}if(!journal()&&has("tin master")){String choice=ocr.readLine(full,1460,565,440,45);if(DailyPolicy.clean(choice).contains("tin master special")){lines.add(new Line(choice,new int[]{730,282,950,305}));text+=" "+DailyPolicy.clean(choice);}}
  if(!journal())rewardPopup=DailyPolicy.clean(ocr.readLine(full,870,395,230,55)).equals("obtained");
  if(journal()&&handbookTab==2){for(int[] box:focusBoxes){if(box[0]<=1300||box[2]>=1650||box[1]<=320||box[3]>=960||box[2]-box[0]<=240||box[2]-box[0]>=350)continue;int y=(box[1]+box[3])/2;String go=DailyPolicy.clean(ocr.readLine(full,1380,y-25,190,50)),title=ocr.readLine(full,530,y-120,780,65);if(go.equals("go")&&DailyPolicy.clean(title).length()>5){stageTitles.put(y,DailyPolicy.clean(title));lines.add(new Line(title,new int[]{265,(y-120)/2,655,(y-55)/2}));lines.add(new Line("go",new int[]{690,(y-25)/2,785,(y+25)/2}));}}}if(errands()){
   readFocusedCard(full,ocr);int green=0,total=0;for(int y=67;y<74;y++)for(int x=340;x<370;x++){int c=pixels[y*480+x],r=c>>16&255,g=c>>8&255,blue=c&255;total++;if(g>100&&g>r*1.15&&g>blue*1.3)green++;}dailyActivityComplete=green>total*.25;
   for(int marker:new int[]{732,1005,1278,1550})for(int y=57;y<66;y++)for(int x=(marker-18)/4;x<(marker+18)/4;x++){int c=pixels[y*480+x];if((c>>16&255)>170&&(c>>8&255)<95&&(c&255)<95)pendingDailyRewards=true;}
  }
   if(!journal()&&!phase.equals("combat")&&(rewardPopup||has("obtained"))){
    readReceipt(full,ocr);
    boolean focused=DailyPolicy.eventConfirmFocused(pixels);
    if(rewardPopup&&!coffeeRewardReceipt&&focused){
     eventReceipt=DailyPolicy.eventReceipt(rewardPopup,focused,ocr.readLine(full,775,705,100,49),
       ocr.readLine(full,1050,700,165,58),ocr.readLine(full,1054,789,98,42));
    }
   }
   if(!journal()&&travelAreaFocus!=null){
    // Names wrap onto two lines. Use the focus and text together to
    // distinguish a scroll from a repeated frame at the edge of the list.
    StringBuilder grid=new StringBuilder();int readable=0;
    for(int i=0;i<9;i++){int l=12+i%3*636,t=102+i/3*278;String caption=DailyPolicy.clean(ocr.read(full,l+270,t+150,345,110,false));
     grid.append('|').append(caption);
     if(!caption.isEmpty()){lines.add(new Line(caption,new int[]{(l+270)/2,(t+150)/2,(l+615)/2,(t+260)/2}));text+=" "+caption;}
     if(caption.matches(".*[a-z]{3}.*"))readable++;
    }
    if(readable>=2)quickAreaGrid=travelAreaFocus[0]+":"+travelAreaFocus[1]+grid;
   }
   if(results()){String resultCost=ocr.brightLine(full,1095,1008,115,45);if(DailyPolicy.batteryPair(resultCost)==null)resultCost=ocr.readLine(full,1095,1008,115,45);if(DailyPolicy.batteryPair(resultCost)!=null)resourceFooter=resultCost;}
   if(DailyAutomation.patrolReading){
    if(journal()&&handbookTab==2)readPatrolRow(full,ocr);
    else if(discSetup)readPatrolSetup(full,ocr);
   }
   if(DailyAutomation.weeklyReading||DailyAutomation.squadReading)weekly=new WeeklyScreen(full,ocr,this,pixels);
   if(DailyAutomation.controllerSetupReading)setup=new ControllerSetupScreen(full,ocr,this);
 }

 void readPatrolRow(Bitmap full,OcrEngine ocr){
  int[] box=PatrolStage.outline(focusBoxes,true);
  if(box==null)return;
  patrolTop=box[1];
  patrolRow=PatrolStage.focusedRow(box,stageTitles);
  if(!patrolRow.isEmpty())return;
  // A lit Go button can merge with the full highlight on some backgrounds.
  int y=box[3]-56;
  if(!DailyPolicy.clean(ocr.readLine(full,1380,y-28,205,56)).equals("go"))return;
  patrolRow=PatrolStage.title(ocr.readLine(full,530,y-120,780,65));
 }
 static String patrolCard(Bitmap full,OcrEngine ocr,int x){
  if(x<100||x+360>1820)return "";
  String title=PatrolStage.title(ocr.read(full,x+14,721,350,64,false));
  if(!title.isEmpty())return title;
  title=PatrolStage.title(ocr.readLine(full,x+14,721,350,64));
  if(!title.isEmpty())return title;
  return PatrolStage.title(ocr.readLine(full,x+14,726,330,31)+" "+ocr.readLine(full,x+14,755,330,28));
 }
 void readPatrolSetup(Bitmap full,OcrEngine ocr){
  int[] focus=PatrolStage.outline(focusBoxes,false);
  if(focus==null)return;
  // Exclude Related Agent and every title in the horizontal carousel.
  String heading=PatrolStage.title(ocr.readLine(full,830,180,648,72));
  if(heading.isEmpty())heading=PatrolStage.title(ocr.brightLine(full,830,180,648,72));
  boolean next=DailyPolicy.clean(ocr.readLine(full,1650,1005,170,50)).equals("next");
  boolean select=DailyPolicy.clean(ocr.readLine(full,836,1008,108,43)).equals("select");
  int x=focus[0];
  patrol=new PatrolStage(heading,patrolCard(full,ocr,x),patrolCard(full,ocr,x-386),patrolCard(full,ocr,x+386),x,select,next);
  String cost=ocr.readLine(full,1430,1004,142,51);
  if(DailyPolicy.batteryPair(cost)!=null)resourceFooter=cost;
 }

 void readReceipt(Bitmap full,OcrEngine ocr){
  // The glyph on the left of the selected button is not part of the caption.
  receiptConfirm=DailyPolicy.clean(ocr.readLine(full,899,701,164,58));
  if(!DailyPolicy.confirmCaption(receiptConfirm))receiptConfirm=DailyPolicy.clean(ocr.readLine(full,900,710,157,40));
  if(!DailyPolicy.confirmCaption(receiptConfirm)){
   Line confirm=find("confirm",650,600,1300,950);
   receiptConfirm=confirm!=null&&DailyPolicy.confirmCaption(confirm.text)?confirm.text:DailyPolicy.clean(ocr.readLine(full,810,685,320,95));
  }
  // Require the exact heading and two label rows on the single-item receipt.
  // A general award or a backup refill also has a Confirm button.
  if(!rewardPopup)rewardPopup=DailyPolicy.clean(ocr.readLine(full,865,398,190,45)).equals("obtained");
  if(!rewardPopup)return;
  receiptItem=CoffeePolicy.item(ocr.readLine(full,890,612,140,25),ocr.readLine(full,890,637,140,25));
  if(!receiptItem.equals("batterycharge"))return;
  // Exclude the card above and the top pixels of "Battery" below. Conflicting
  // numeric reads must not be resolved by assuming the expected reward.
  obtainedBattery=DailyPolicy.chargeQuantity(ocr.readLine(full,926,585,68,26),ocr.read(full,926,585,68,26,true));
  coffeeRewardReceipt=DailyPolicy.coffeeReceipt("obtained",receiptItem,obtainedBattery,receiptConfirm);
 }

 org.json.JSONObject evidence()throws Exception{
  org.json.JSONObject e=new org.json.JSONObject().put("phase",phase).put("journal",journal()).put("tab",handbookTab).put("world",world()).put("cityControls",cityControls).put("gameMenu",gameMenu).put("receiptTitle",rewardPopup||has("obtained")).put("receiptConfirm",DailyPolicy.confirmCaption(receiptConfirm)).put("batteryLabel",receiptItem.equals("batterycharge")).put("coffeeReceipt",coffeeRewardReceipt).put("obtainedBattery",obtainedBattery).put("backupAmount",backupAmount).put("storeConfirm",storeOpeningConfirm).put("templeTab",templeTab);
  if(combat!=null){e.put("controls",combat.controls).put("squadConfirmed",!combat.team.isEmpty()&&!combat.squadLost).put("activeAgent",combat.active).put("frameAgeMs",Math.max(0,System.currentTimeMillis()-at)).put("targetVisible",combat.target!=null);if(combat.target!=null)e.put("targetX",combat.target.x).put("targetFill",combat.target.fill).put("targetAimable",combat.target.aimable).put("targetCue",combat.target.cue);}
  e.put("eventReceipt",eventReceipt);
  return e;
 }
 int selectedHandbookTab(){int[] centers={795,984,1174,1364,1549};for(int[] b:focusBoxes)if(b[0]>650&&b[2]<1650&&b[1]>=110&&b[3]<=215&&b[2]-b[0]>90){int cx=(b[0]+b[2])/2;for(int i=0;i<centers.length;i++)if(Math.abs(cx-centers[i])<80)return i;}return -1;}
 boolean errands(){return journal()&&!has("teleport")&&!has("obtained")&&!has("obtain rewards")&&!has("challenge rewards")&&(handbookTab==1||has("engagement today"));}
 void readFocusedCard(Bitmap full,OcrEngine ocr){
  int[] best=null;for(int[] b:focusBoxes){int w=b[2]-b[0],h=b[3]-b[1];if(b[1]>380&&b[3]<950&&b[0]>340&&b[2]<1740&&w>200&&w<500&&h>350&&(best==null||b[4]>best[4]))best=b;}
  if(best==null){for(int[] b:focusBoxes)if(b[0]>350&&b[2]<790&&b[1]>790&&b[3]<920&&b[2]-b[0]>150){weeklySelected=true;focusedTitle="ridu weekly";return;}return;}
  focusedCard=best;if(best[2]-best[0]>360&&best[0]<800){weeklySelected=true;focusedTitle="ridu weekly";return;}
  int x=best[0]+16,y=best[1],w=best[2]-best[0]-32;focusedProgress=DailyPolicy.clean(ocr.readLine(full,x,y+7,w,48));focusedTitle=DailyPolicy.clean(ocr.readLine(full,x,y+60,w,58)+" "+ocr.read(full,x,y+60,w,240,false));
 }
 boolean focusedMatches(String phrase){if(weeklySelected||focusedCard==null)return false;String p=DailyPolicy.clean(phrase);return focusedTitle.contains(p)||p.equals("scratch")&&(focusedTitle.contains("scratch")||focusedTitle.contains("surprise")||focusedTitle.contains("divination"))||p.equals("store for")&&(focusedTitle.contains("video")||focusedTitle.contains("business"));}
 boolean focusedDone(){return focusedProgress.replace(" ","").contains("1/1");}
 void readRegion(Bitmap full,int x,int y,int w,int h,OcrEngine ocr){Bitmap crop=Bitmap.createBitmap(full,x,y,w,h),scaled=Bitmap.createScaledBitmap(crop,w*2,h*2,true);ResultIterator iterator=null;try{ocr.api.setPageSegMode(11);ocr.api.setImage(scaled);String raw=ocr.api.getUTF8Text();text+=" "+DailyPolicy.clean(raw==null?"":raw);iterator=ocr.api.getResultIterator();if(iterator!=null){iterator.begin();do{String line=iterator.getUTF8Text(2);if(line==null||line.trim().isEmpty())continue;int[] b=iterator.getBoundingBox(2);lines.add(new Line(line,new int[]{(x+b[0]/2)/2,(y+b[1]/2)/2,(x+b[2]/2)/2,(y+b[3]/2)/2}));}while(iterator.next(2));}}finally{if(iterator!=null)iterator.delete();ocr.api.clear();scaled.recycle();crop.recycle();}}
 void findFocus(int[] pixels){focusBoxes.addAll(ControllerFocus.regions(pixels));}
 int[] focusNear(int x,int y){return ControllerFocus.near(focusBoxes,x,y);}
 boolean has(String... phrases){for(String phrase:phrases)if(!text.contains(DailyPolicy.clean(phrase)))return false;return true;}
 Line find(String phrase){return find(phrase,0,0,1920,1080);}
 Line find(String phrase,int left,int top,int right,int bottom){String needle=DailyPolicy.clean(phrase);for(Line line:lines)if((line.text.contains(needle)||needle.equals("scratch")&&(line.text.contains("surprise")||line.text.contains("divination"))||needle.equals("store for")&&line.text.contains("business"))&&line.x()>=left&&line.x()<=right&&line.y()>=top&&line.y()<=bottom)return line;if(needle.contains(" "))for(Line first:lines)for(Line second:lines)if(second.top>=first.bottom-4&&second.top-first.bottom<65&&Math.abs(first.x()-second.x())<150&&first.x()>=left&&first.x()<=right&&first.y()>=top&&second.y()<=bottom&&(first.text+" "+second.text).contains(needle))return new Line(first.text+" "+second.text,new int[]{Math.min(first.left,second.left)/2,first.top/2,Math.max(first.right,second.right)/2,second.bottom/2});return null;}
 String region(int left,int top,int right,int bottom){StringBuilder s=new StringBuilder();for(Line line:lines)if(line.x()>=left&&line.x()<=right&&line.y()>=top&&line.y()<=bottom)s.append(line.text).append(' ');return s.toString();}
 boolean journal(){return bookHud||has("primer","tactics")||has("engagement today","tactics")||has("training","combat","tactics");}
 boolean world(){return !journal()&&!gameMenu&&!coffeeDialogue&&!coffeeRewardReceipt&&!rewardPopup&&!storeOpeningConfirm&&!templeRewardReceipt&&(phase.equals("exploring")||phase.equals("shortcuts"));}
 boolean results(){return battleResults||has("challenge results")||phase.equals("results");}
 boolean loading(){return has("now loading")||phase.equals("transition");}
 int quantity(){if(backupAmount>0)return backupAmount;Line label=find("quantity");if(label==null)label=find("extraction amount");if(label==null)return -1;int found=-1;for(Line line:lines){if(!line.text.matches("[0-9]{1,3}")||line.y()<label.y()||line.y()>label.y()+130||Math.abs(line.x()-label.x())>180)continue;int value=Integer.parseInt(line.text);if(value>240)continue;if(found>=0&&found!=value)return -1;found=value;}return found;}
 int[] battery(){return DailyPolicy.batteryPair(resourceFooter+" "+region(1250,950,1850,1075));}
}
