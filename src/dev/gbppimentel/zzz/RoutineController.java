package dev.gbppimentel.zzz;
import java.io.*;import java.nio.*;import java.util.*;
/** Real Thor input events, routed to the existing game task. No touch emulation. */
final class RoutineController implements AutoCloseable {
 static final Map<String,int[]> KEYS=new HashMap<>();
 static {String[] names={"A","B","X","Y","L1","R1","SELECT","START","L3","R3"};int[] codes={304,305,307,308,310,311,314,315,317,318};for(int i=0;i<codes.length;i++)KEYS.put(names[i],new int[]{1,codes[i],1});KEYS.put("FORWARD",new int[]{3,1,-32767});KEYS.put("BACKWARD",new int[]{3,1,32767});KEYS.put("LOOK_LEFT",new int[]{3,2,-16000});KEYS.put("LOOK_RIGHT",new int[]{3,2,16000});KEYS.put("UP",new int[]{3,17,-1});KEYS.put("DOWN",new int[]{3,17,1});KEYS.put("LEFT",new int[]{3,16,-1});KEYS.put("RIGHT",new int[]{3,16,1});KEYS.put("L2",new int[]{1,312,1});KEYS.put("R2",new int[]{1,313,1});}
 static final ControllerExpectations expected=new ControllerExpectations();
 final FileOutputStream out;final GameCapture.Foreground foreground;final Set<String> held=new HashSet<>();
 RoutineController(GameCapture.Foreground foreground)throws Exception{this(foreground,false);}
 static RoutineController forArcade(GameCapture.Foreground foreground)throws Exception{return new RoutineController(foreground,true);}
 private RoutineController(GameCapture.Foreground foreground,boolean arcade)throws Exception{
  this.foreground=foreground;
  if(arcade){
   // Preserve the paused round. Return input to the same live game task only.
   int task=foreground.visibleGameTask();
   if(foreground.focusedDisplay()!=0){
    foreground.focusAfterHandoff(task);
    Thread.sleep(350);
   }
   if(foreground.focusedDisplay()!=0||foreground.visibleGameTask()!=task)throw new IOException("Return Controller Focus To Snake Duel");
  }else foreground.activateGameInput();
  out=new FileOutputStream(ControllerReader.controller());
 }
 synchronized void event(int type,int code,int value)throws Exception{byte[] bytes=new byte[24];ByteBuffer b=ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);b.putShort(16,(short)type);b.putShort(18,(short)code);b.putInt(20,value);if(type!=0)expected.expect(type,code,value,System.currentTimeMillis());out.write(bytes);}
 void down(String name)throws Exception{
  if(!KEYS.containsKey(name))throw new IOException("Unknown Controller Button");
  foreground.focusGame();downFocused(name);
 }
 void downFocused(String name)throws Exception{
  int[] k=KEYS.get(name);if(k==null)throw new IOException("Unknown Controller Button");
  held.add(name);event(k[0],k[1],k[2]);sync();
 }
 void up(String name)throws Exception{int[] k=KEYS.get(name);event(k[0],k[1],0);sync();held.remove(name);}
 void chord(String modifier,String key)throws Exception{down(modifier);try{Thread.sleep(350);if(!foreground.gameVisible())throw new IOException("Game Left The Foreground");pressFocused(key,180);Thread.sleep(100);}finally{up(modifier);}}
 void sync()throws Exception{event(0,0,0);out.flush();}
 void press(String name,int ms)throws Exception{foreground.focusGame();pressFocused(name,ms);}
 void setupTouch(ControllerSetupPolicy.Action action)throws Exception{
  int[] p=ControllerSetupPolicy.target(action);foreground.focusGame();
  Process process=new ProcessBuilder("/system/bin/input","touchscreen","-d","0","tap",String.valueOf(p[0]),String.valueOf(p[1])).redirectErrorStream(true).start();
  try{if(!process.waitFor(3000,java.util.concurrent.TimeUnit.MILLISECONDS)||process.exitValue()!=0)throw new IOException("Controller Layout Setup Input Failed");}finally{process.destroy();}
 }
 void hold(String name,int ms,ControllerHold.Guard guard)throws Exception{foreground.focusGame();pressFocused(name,ms,guard);}
 void pressFocused(String name,int ms)throws Exception{pressFocused(name,ms,null);}
 void pressFocused(String name,int ms,ControllerHold.Guard guard)throws Exception{pressFocused(name,ms,guard,false);}
 void pressFocused(String name,int ms,ControllerHold.Guard guard,boolean exact)throws Exception{
  int[] key=KEYS.get(name);if(key==null)throw new IOException("Unknown Controller Button");held.add(name);
  try{ControllerHold.run(ms,()->{if(DailyAutomation.controllerStop())throw new InterruptedException("Stopped By Controller Input");if(guard!=null)guard.check();},down->{event(key[0],key[1],down?key[2]:0);sync();},ControllerHold.REAL,exact);}
  finally{held.remove(name);}
 }

 @Override public void close(){for(String name:new ArrayList<>(held))try{int[] key=KEYS.get(name);event(key[0],key[1],0);sync();}catch(Exception ignored){}held.clear();try{out.close();}catch(Exception ignored){}}
}
