package dev.gbppimentel.zzz;
public final class DailyNavigationTest {
 static int checks;static void check(boolean value){if(!value)throw new AssertionError("Daily navigation "+checks);checks++;}
 public static void main(String[]args){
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
