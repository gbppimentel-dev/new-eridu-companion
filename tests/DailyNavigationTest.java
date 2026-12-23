package dev.gbppimentel.zzz;
public final class DailyNavigationTest {
 static int checks;static void check(boolean value){if(!value)throw new AssertionError("Daily navigation "+checks);checks++;}
 public static void main(String[]args){
  int[] buttons=new int[480*270];
  check(!DailyPolicy.eventConfirmFocused(buttons));
  for(int y=176;y<188;y++)for(int x=0;x<50;x++)buttons[y*480+176+x]=0xffffee00;
  check(!DailyPolicy.eventConfirmFocused(buttons));
  for(int y=176;y<188;y++)for(int x=0;x<50;x++)buttons[y*480+252+x]=0xffbfca00;
  check(!DailyPolicy.eventConfirmFocused(buttons));
  for(int y=176;y<188;y++)for(int x=0;x<50;x++)buttons[y*480+176+x]=0xff131313;
  check(DailyPolicy.eventConfirmFocused(buttons));
  check(DailyPolicy.eventReceipt(true,true,"Go","Confirm","Select"));
  check(!DailyPolicy.eventReceipt(true,false,"Go","Confirm","Select"));
  check(!DailyPolicy.eventReceipt(false,true,"Go","Confirm","Select"));
  check(!DailyPolicy.eventReceipt(true,true,"Confirm","Go","Select"));
  check(!DailyPolicy.eventReceipt(true,true,"Go","Confirm Purchase","Select"));
  check(!DailyPolicy.eventReceipt(true,true,"Go","Confirm",""));
  check(!DailyPolicy.eventReceipt(true,true,"","Confirm","Select"));
  check(DailyPolicy.confirmEvent(true,true,400,0));
  check(!DailyPolicy.confirmEvent(false,true,400,0));
  check(!DailyPolicy.confirmEvent(true,false,400,1));
  check(!DailyPolicy.confirmEvent(true,true,8001,0));
  check(!DailyPolicy.confirmEvent(true,true,400,2));
  // The counter used to end exactly at the right edge of the fixed crop.
  for(int start:new int[]{192,241,260,300})for(int digits=1;digits<=4;digits++){
   int width=520,span=66+16*digits;
   int[] band=new int[width*36];
   for(int y=6;y<30;y++){
    for(int x=start-48;x<start-24;x++)band[y*width+x]=0xffffffff;
    for(int x=0;x<span;x++)if(x%16<14&&(x<span-66||x>=span-58))band[y*width+start+x]=0xfff0f0f0;
    for(int x=start+span+28;x<start+span+55;x++)band[y*width+x]=0xffffffff;
   }
   band[start-17]=0xffffffff;
   int[] crop=DailyPolicy.handbookCounter(band,width);
   check(crop!=null&&crop[0]==start-12&&crop[1]==span+24);
  }
  check(DailyPolicy.handbookCounter(new int[520*36],520)==null);
  check(DailyPolicy.handbookBattery("275/240","275 / 240")==275);
  check(DailyPolicy.handbookBattery("0/240","")==0);
  check(DailyPolicy.handbookBattery(""," 35 /240 ")==35);
  check(DailyPolicy.handbookBattery("215/240","15/240")==-1);
  check(DailyPolicy.handbookBattery("275/244","975/24")==-1);
  check(DailyPolicy.handbookBattery("275/2409","78 275/240")==-1);
  check(DailyPolicy.handbookBattery("275/240 55","/240")==-1);
  String[] primer={"Primer","| Errands","Training","Combat","| Tactics"},tactics={"b Primer.","| Errands","Training","Combat","Tactics |"};
  check(DailyPolicy.handbookHeader(0,primer));check(DailyPolicy.handbookHeader(4,tactics));check(DailyPolicy.handbookHeader(2,new String[]{"b Primer.","| Errands","* Training |","Combat","| Tactics"}));
  check(!DailyPolicy.handbookHeader(-1,primer));check(!DailyPolicy.handbookHeader(5,primer));check(!DailyPolicy.handbookHeader(4,null));check(!DailyPolicy.handbookHeader(4,new String[]{"Primer"}));check(!DailyPolicy.handbookHeader(4,new String[]{"Primer","Errands","","",""}));check(!DailyPolicy.handbookHeader(4,new String[]{"Tactics","Combat","Training","Errands","Primer"}));
  check("R1".equals(DailyPolicy.handbookDirection(0,1)));check("R1".equals(DailyPolicy.handbookDirection(4,1)));check("L1".equals(DailyPolicy.handbookDirection(3,1)));check("".equals(DailyPolicy.handbookDirection(1,1)));check(DailyPolicy.handbookDirection(-1,1)==null);check(DailyPolicy.handbookDirection(1,5)==null);
  for(int from=0;from<5;from++)for(int to=0;to<5;to++){int tab=from,moves=0;while(tab!=to&&moves<3){String direction=DailyPolicy.handbookDirection(tab,to);tab=(tab+("R1".equals(direction)?1:4))%5;moves++;}check(tab==to&&moves<=2);}
  check(DailyPolicy.coffeeReceipt("Obtained","Battery Charge",80,"Confirm"));check(DailyPolicy.coffeeReceipt("obtained","Battery\nCharge",80,"Confirm"));check(!DailyPolicy.coffeeReceipt("Obtained","Backup Battery Charge",80,"Confirm"));check(!DailyPolicy.coffeeReceipt("Obtained","Battery Charge",40,"Confirm"));check(!DailyPolicy.coffeeReceipt("Obtained","Battery Charge",-1,"Confirm"));check(!DailyPolicy.coffeeReceipt("","Battery Charge",80,"Confirm"));check(!DailyPolicy.coffeeReceipt("Obtained","Battery Charge",80,""));check(!DailyPolicy.coffeeReceipt("Obtained","Denny",80,"Confirm"));
  check(DailyPolicy.canResumeErrand("1000000001","1000000001",true,100,true,DailyPolicy.coffeeReceipt("Obtained","Battery Charge",80,"Confirm")));check(!DailyPolicy.canResumeErrand("1000000001","1000000000",true,100,true,true));check(!DailyPolicy.canResumeErrand("1000000001","1000000001",true,8000,true,true));
  check(DailyPolicy.gameMenu("Options","Storage","Agents"));check(!DailyPolicy.gameMenu("Options","Storage",""));check(!DailyPolicy.gameMenu("Restore Options","Storage","Agents"));check(DailyPolicy.coffeeReceipt("Obtained","BatteryCharge",80,"A Confirm"));check(DailyPolicy.coffeeReceipt("Obtained","Battery Charge",80,"Confirrn"));check(!DailyPolicy.coffeeReceipt("Obtained","Battery Charge",80,"Confirm Purchase"));
  check(DailyPolicy.gameMenu("Options _","pt Storage '\"","Agents ig"));check(DailyPolicy.gameMenu("Options","Storage","Agents : "));check(!DailyPolicy.gameMenu("Mail","pt Storage","Agents ig"));check(!DailyPolicy.gameMenu("Restore Options","Storage","Agents"));check(!DailyPolicy.gameMenu("Options","Storage Purchase","Agents"));check(!DailyPolicy.gameMenu("Options","Storage","Agents Will"));check(!DailyPolicy.gameMenu("Options","","Agents"));
  check(DailyPolicy.gameMenu("Options","pt Storage 7","Agents _"));check(!DailyPolicy.gameMenu("Options","pt Storage 777","Agents"));
  // Actual failed footer reads must stay rejected; fix the image regions,
  // rather than weakening the resource-menu gate to accept partial labels.
  check(!DailyPolicy.gameMenu("stions§ Notic","orage Ag","ts 8 8=—s_s( Sto"));
  check(!DailyPolicy.gameMenu("Options","orage Ag","Agents"));
  check(!DailyPolicy.gameMenu("Options","Storage","ts Store"));
  System.out.println(checks+" Handbook navigation and coffee receipt checks passed");
 }
}
