package dev.gbppimentel.zzz;
public final class ControllerSetupPolicyTest {
 static int n;static void check(boolean v){if(!v)throw new AssertionError("Controller setup "+n);n++;}
 static ControllerSetupPolicy.Action state(boolean... b){return ControllerSetupPolicy.next(b[0],b[1],b[2],b[3],b[4],b[5],b[6],b[7]);}
 public static void main(String[]args){
  check(state(true,false,false,false,false,false,false,false)==ControllerSetupPolicy.Action.READY);
  check(state(false,true,false,false,false,false,false,false)==ControllerSetupPolicy.Action.MENU);
  check(state(false,false,true,false,false,false,false,false)==ControllerSetupPolicy.Action.OPTIONS);
  check(state(false,false,false,true,false,false,false,false)==ControllerSetupPolicy.Action.INPUT);
  check(state(false,false,false,true,true,false,false,false)==ControllerSetupPolicy.Action.LAYOUT);
  check(state(false,false,false,true,true,true,false,false)==ControllerSetupPolicy.Action.CONTROLLER);
  check(state(false,false,false,false,false,false,true,false)==ControllerSetupPolicy.Action.BACK);
  check(state(false,false,false,false,false,false,false,true)==ControllerSetupPolicy.Action.BACK);
  check(state(false,false,false,false,false,false,false,false)==ControllerSetupPolicy.Action.WAIT);
  check(state(false,false,false,false,false,true,false,false)==ControllerSetupPolicy.Action.WAIT);
  for(ControllerSetupPolicy.Action a:ControllerSetupPolicy.Action.values()){
   boolean rejected=false;try{int[] p=ControllerSetupPolicy.target(a);check(p.length==2&&p[0]>0&&p[0]<1920&&p[1]>0&&p[1]<1080);}catch(IllegalArgumentException e){rejected=true;}
   check(rejected==(a==ControllerSetupPolicy.Action.READY||a==ControllerSetupPolicy.Action.BACK||a==ControllerSetupPolicy.Action.WAIT));
  }
  System.out.println(n+" controller setup checks passed");
 }
}
