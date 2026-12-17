package dev.gbppimentel.zzz;
public final class CoffeePolicyTest {
 static int n;static void check(boolean b){if(!b)throw new AssertionError("Coffee guard "+n);n++;}
 public static void main(String[]args){
  check(CoffeePolicy.special("Tin Master Special"));check(CoffeePolicy.special("Tin Master's Special"));check(!CoffeePolicy.special("Tin Master Super"));
  check(CoffeePolicy.served("The coffee's rich and all, but everything in moderation. For your health's sake, come back tomorrow."));
  check(!CoffeePolicy.served("Come back tomorrow for coffee."));check(!CoffeePolicy.served("For your health, get coffee today."));
  for(String p:new String[]{"Order 2000","Purchase 2,000","Order 2500","Order 2 500","Free"})check(CoffeePolicy.price(p));
  for(String p:new String[]{"Order 12000","Order 25000","Order 20000","Order 20","Freebie","Use Polychromes 2000","Insufficient Dennies 2000",""})check(!CoffeePolicy.price(p));
  check(CoffeePolicy.advance(false,true,0,0));check(CoffeePolicy.advance(false,true,5,1));check(!CoffeePolicy.advance(true,true,0,0));check(!CoffeePolicy.advance(false,false,0,0));check(!CoffeePolicy.advance(false,true,6,0));check(!CoffeePolicy.advance(false,true,1,2));
  System.out.println(n+" coffee conversation and payment guards passed");
 }
}
