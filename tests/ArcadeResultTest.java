package dev.gbppimentel.zzz;

import java.util.Arrays;

final class ArcadeResultTest {
 private static int checks;
 private static void check(boolean ok,String reason){
  checks++;
  if(!ok)throw new AssertionError(reason);
 }
 private static void mark(int[] px,double x,int y){
  int k=y*960+(int)x;
  px[k]=px[k+1]=0xffffff;
 }
 // Artificial probe marks only. No captured game or account pixels.
 private static int[] panel(String text){
  int[] px=new int[960*540];
  double start=543.-(text.length()-1)*5.17;
  int x=(int)Math.round(547.25+(text.length()-1)*5.17);
  px[292*960+x]=px[292*960+959-x]=0xffffff;
  mark(px,start-13,284);mark(px,start-13,291);
  for(int i=0;i<text.length();i++){
   double mid=start+10.34*i;
   char d=text.charAt(i);
   mark(px,mid,280);mark(px,mid,291);
   if("14".indexOf(d)<0)mark(px,mid-3,281);
   if("0468".indexOf(d)>=0)mark(px,mid-3,288);
   if("127".indexOf(d)<0)mark(px,mid+3,289);
   if("0389".indexOf(d)>=0)mark(px,mid+3,284);
   if(d!='0')mark(px,mid,286);
   if("045689".indexOf(d)>=0)mark(px,mid-3,285);
   if(d=='2')mark(px,mid-3,283);
  }
  return px;
 }
 public static void main(String[] args){
  check(ArcadeResult.read(null)<0&&ArcadeResult.read(new int[64])<0,"missing frame");
  int[] px=new int[960*540];
  check(ArcadeResult.read(px)<0,"blank panel");
  Arrays.fill(px,0xffffff);
  check(ArcadeResult.read(px)<0,"white flash");
  for(String text:new String[]{"0","100","200","300","400","500","600","700","800","900",
      "35500","2016000","6763100","30000000","246813500","987654300"}){
   px=panel(text);
   check(ArcadeResult.read(px)==Long.parseLong(text),"score "+text);
   Arrays.fill(px,380*960,420*960,0xffffff);
   check(ArcadeResult.read(px)==Long.parseLong(text),"best record ignored "+text);
   Arrays.fill(px,280*960,281*960,0);
   check(ArcadeResult.read(px)<0,"incomplete result "+text);
  }
  for(String invalid:new String[]{"00","01200","33501","9211111","1785250100"})
   check(ArcadeResult.read(panel(invalid))<0,"invalid "+invalid);
  check(ArcadeResult.settle(33500,35500,35500)==35500,"credit post-impact points");
  check(ArcadeResult.settle(33500,35500,33500)==33500,"unstable result");
  check(ArcadeResult.settle(33500,-1,-1)==33500,"unrecognized score");
  check(ArcadeResult.settle(33500,0,0)==33500,"empty score");
  check(ArcadeResult.settle(0,0,0)==0,"zero game");
  check(ArcadeResult.settle(29999900,30000000,30000000)==30000000,"target");
  System.out.println(checks+" final score checks passed");
 }
}
