package dev.gbppimentel.zzz;
import static dev.gbppimentel.zzz.CoffeePolicy.ReceiptAction.*;
public final class CoffeePolicyTest {
 static int n;static void check(boolean b){if(!b)throw new AssertionError("Coffee guard "+n);n++;}
 public static void main(String[]args){
  String battery=CoffeePolicy.item("Battery","Charge");
  check(DailyPolicy.coffeeReceipt("Obtained",battery,DailyPolicy.chargeQuantity("80","80"),"Confirm"));
  check(!DailyPolicy.coffeeReceipt("Obtained",CoffeePolicy.item("Backup Battery","Charge"),80,"Confirm"));
  check(!DailyPolicy.coffeeReceipt("Obtained",CoffeePolicy.item("","Charge"),80,"Confirm"));
  check(!DailyPolicy.coffeeReceipt("Obtained",battery,DailyPolicy.chargeQuantity("a",""),"Ce contirm JE"));
  check(!DailyPolicy.coffeeReceipt("Obtained",battery,DailyPolicy.chargeQuantity("80","60"),"Confirm"));
  check(!DailyPolicy.coffeeReceipt("Obtained",battery,80,"Confirm Purchase"));
  check(!DailyPolicy.coffeeReceipt("Restore Battery Charge",battery,80,"Confirm"));
  check(CoffeePolicy.receiptAction(true,true,false,false,300,0,0)==CONFIRM);
  check(CoffeePolicy.receiptAction(false,true,true,true,300,0,0)==WAIT);
  check(CoffeePolicy.receiptAction(false,false,true,false,300,0,0)==VERIFY);
  check(CoffeePolicy.receiptAction(false,false,false,false,300,1,0)==WAIT);
  check(CoffeePolicy.receiptAction(false,false,false,true,300,1,0)==ADVANCE);
  check(CoffeePolicy.receiptAction(false,false,true,false,300,1,1)==VERIFY);
  check(CoffeePolicy.receiptAction(true,true,false,false,8001,0,0)==WAIT);
  check(CoffeePolicy.receiptAction(true,true,false,false,300,4,0)==STOP);
  check(CoffeePolicy.receiptAction(false,false,false,true,300,1,4)==STOP);
  check(CoffeePolicy.special("Tin Master Special"));check(CoffeePolicy.special("Tin Master's Special"));check(!CoffeePolicy.special("Tin Master Super"));
  check(CoffeePolicy.served("The coffee's rich and all, but everything in moderation. For your health's sake, come back tomorrow."));
  check(!CoffeePolicy.served("Come back tomorrow for coffee."));check(!CoffeePolicy.served("For your health, get coffee today."));
  for(String p:new String[]{"Order 2000","Purchase 2,000","Order 2500","Order 2 500","Free"})check(CoffeePolicy.price(p));
  for(String p:new String[]{"Order 12000","Order 25000","Order 20000","Order 20","Freebie","Use Polychromes 2000","Insufficient Dennies 2000",""})check(!CoffeePolicy.price(p));
  check(CoffeePolicy.advance(false,true,0,0));check(CoffeePolicy.advance(false,true,5,1));check(!CoffeePolicy.advance(true,true,0,0));check(!CoffeePolicy.advance(false,false,0,0));check(!CoffeePolicy.advance(false,true,6,0));check(!CoffeePolicy.advance(false,true,1,2));
  // Regression from the late receipt on the way to the handbook. The
  // watcher requires the full coffee proof and has no effect outside coffee.
  check(CoffeePolicy.takeReceipt(true,true));check(!CoffeePolicy.takeReceipt(false,true));
  check(!CoffeePolicy.takeReceipt(true,false));
  CoffeePolicy.CityGate city=new CoffeePolicy.CityGate();
  check(!city.ready(true,1000));check(!city.ready(true,1800));check(!city.ready(false,2000));
  check(!city.ready(true,3500));check(!city.ready(true,4700));check(city.ready(true,5900));
  check(!city.ready(true,60000));check(!city.ready(true,59999));
  CoffeePolicy.AreaSearch nav=new CoffeePolicy.AreaSearch();
  check(nav.read("",false,true)==CoffeePolicy.AreaSearch.Move.WAIT);
  check(nav.read("quest",false,true)==CoffeePolicy.AreaSearch.Move.WAIT);
  check(nav.read("quest",false,true)==CoffeePolicy.AreaSearch.Move.LEFT);
  check(nav.read("failume",true,true)==CoffeePolicy.AreaSearch.Move.WAIT);
  check(nav.read("failume",true,false)==CoffeePolicy.AreaSearch.Move.WAIT);
  check(nav.read("failume",true,true)==CoffeePolicy.AreaSearch.Move.WAIT);
  check(nav.read("failume",true,true)==CoffeePolicy.AreaSearch.Move.FOUND);
  nav=new CoffeePolicy.AreaSearch();
  for(CoffeePolicy.AreaSearch.Move expected:new CoffeePolicy.AreaSearch.Move[]{
   CoffeePolicy.AreaSearch.Move.LEFT,CoffeePolicy.AreaSearch.Move.LEFT,CoffeePolicy.AreaSearch.Move.RIGHT,
   CoffeePolicy.AreaSearch.Move.RIGHT,CoffeePolicy.AreaSearch.Move.END}){
   check(nav.read("stationary",false,true)==CoffeePolicy.AreaSearch.Move.WAIT);
   check(nav.read("stationary",false,true)==expected);
  }
  nav=new CoffeePolicy.AreaSearch();
  for(int i=0;i<25;i++){
   check(nav.read("row"+i,false,true)==CoffeePolicy.AreaSearch.Move.WAIT);
   check(nav.read("row"+i,false,true)==(i<12?CoffeePolicy.AreaSearch.Move.LEFT:i<24?CoffeePolicy.AreaSearch.Move.RIGHT:CoffeePolicy.AreaSearch.Move.END));
  }
  // On Thor, vertical movement wraps within the selected column. From
  // Blazewood, cross the other columns until the destination scrolls in.
  nav=new CoffeePolicy.AreaSearch();
  for(String tile:new String[]{"1284:380@blazewood","648:380@resort","12:380@hia","12:380@shifted"}){
   check(nav.read(tile,false,true)==CoffeePolicy.AreaSearch.Move.WAIT);
   check(nav.read(tile,false,true)==CoffeePolicy.AreaSearch.Move.LEFT);
  }
  check(nav.read("12:380@failume",true,true)==CoffeePolicy.AreaSearch.Move.WAIT);
  check(nav.read("12:380@failume",true,true)==CoffeePolicy.AreaSearch.Move.FOUND);
  String page="12:380|alpha|beta|gamma|delta|sigma|street|heights|town|pier";
  String blink="12:380|alpha|beta|gamma||sigrna|street|heights|town|pier";
  check(CoffeePolicy.AreaSearch.samePage(page,blink));
  check(!CoffeePolicy.AreaSearch.samePage(page,blink.replace("12:380","12:102")));
  check(!CoffeePolicy.AreaSearch.samePage(page,"12:380|alpha|beta|delta|sigma|gamma|pier|street|heights|town"));
  check(!CoffeePolicy.AreaSearch.samePage(page,"12:380|alpha||||||||"));
  nav=new CoffeePolicy.AreaSearch();
  check(nav.read(page,false,true)==CoffeePolicy.AreaSearch.Move.WAIT);
  check(nav.read(blink,false,true)==CoffeePolicy.AreaSearch.Move.LEFT);
  check(nav.read(page,true,true)==CoffeePolicy.AreaSearch.Move.WAIT);
  check(nav.read(blink,true,true)==CoffeePolicy.AreaSearch.Move.WAIT);
  check(nav.read(blink,true,true)==CoffeePolicy.AreaSearch.Move.FOUND);
  System.out.println(n+" coffee conversation and payment guards passed");
 }
}
