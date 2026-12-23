package dev.gbppimentel.zzz;

import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Arrays;
import javax.imageio.ImageIO;

public final class HollowRestTest {
 private static int checks;
 private static void check(boolean passed,String message){if(!passed)throw new AssertionError(message);checks++;}
 private static void rect(int[] p,int x,int y,int w,int h,int color){
  for(int i=y;i<y+h;i++)Arrays.fill(p,i*960+x,i*960+x+w,color);
 }
 public static void main(String[] args)throws Exception{
  int[] p=new int[960*540];
  check(!HollowRest.visible(null,960,540)&&!HollowRest.visible(p,1920,1080),"Invalid frame");
  Arrays.fill(p,0xff666666);
  rect(p,72,27,20,10,0xffdafa16);
  rect(p,99,26,13,11,0xffede6db);
  rect(p,82,43,22,6,0xffe57a12);
  check(!HollowRest.visible(p,960,540),"Portrait alone");
  for(int i=0;i<3;i++){
   int x=175+i*91;
   rect(p,x,22,43,21,0xff000000);
   rect(p,x,26,43,5,i==1?0xff444444:0xff7aef28);
   rect(p,x,35,43,5,i==2?0xff826df6:0xffde3a54);
   check(HollowRest.visible(p,960,540)==(i==2),"Require all three plates");
  }
  rect(p,72,27,20,10,0xff202020);
  check(!HollowRest.visible(p,960,540),"Missing Eous eyes");
  HudClassifier.Stable state=new HudClassifier.Stable();
  state.observe("combat",.92,false,1000);
  check(state.observe("combat",.92,false,1100).equals("combat"),"Normal encounter");
  check(state.observe("combat",.92,true,1200).equals("combat"),"A single frame cannot end combat");
  check(state.observe("combat",.92,true,1300).equals("hollow_rest"),"Eous overrides combat");
  for(int i=1;i<=3;i++)check(state.observe("combat",.92,false,1300+100*i).equals("hollow_rest"),"Ignore a brief blink");
  for(int i=0;i<4;i++)state.observe("transition",.65,false,1800+100*i);
  check(state.phase.equals("transition")&&state.observe("transition",.65,false,2200).equals("transition"),"Do not resurrect the previous encounter");
  state.observe("unknown",0,true,2300);
  check(state.observe("unknown",0,true,2400).equals("hollow_rest"),"Recognize Eous independently of the combat classifier");
  state.observe("combat",.92,false,3000);
  check(state.observe("combat",.92,false,3100).equals("combat"),"Resume the next battle");
  // Optional local replay. Pass positive captures first, then -- and negatives.
  boolean positive=true;
  for(String name:args){
   if(name.equals("--")){positive=false;continue;}
   BufferedImage source=ImageIO.read(new File(name));
   for(int w:new int[]{960,1920}){
    int h=w*9/16;
    BufferedImage frame=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
    var g=frame.createGraphics();
    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    g.drawImage(source,0,0,w,h,null);g.dispose();
    check(HollowRest.visible(frame.getRGB(0,0,w,h,null,0,w),w,h)==positive,name+" at "+w);
   }
  }
  System.out.println(checks+" Hollow rest HUD checks passed");
 }
}
