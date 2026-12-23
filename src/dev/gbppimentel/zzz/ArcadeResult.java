package dev.gbppimentel.zzz;

/** Score-row verification for a settled 960x540 Solo result.
 * Returns -1 for missing, malformed or ambiguous strokes. */
final class ArcadeResult {
 // A score can keep changing after the last playable frame. Never
 // replace the estimate on a single reading or an unsettled panel.
 static long settle(long estimate,long first,long second){
  if(first<0||second!=first||first==0&&estimate>0)return estimate;
  return first;
 }
 private static int red(int[] p,int x,int y){return p[y*960+x]>>16&255;}
 private static int value(int[] p,double x,int y) {
  int a=(int)x;
  return (int)(red(p,a,y)*(a+1-x)+red(p,a+1,y)*(x-a));
 }
 private static int bit(int sample,int lo,int hi){
  return sample<lo?0:sample>hi?1:-1;
 }
 private static int digit(int[] p,double x){
  int topLeft=bit(value(p,x-3,281),95,142);
  int lowLeft=bit(value(p,x-3,288),110,152);
  int lowerRight=bit(value(p,x+3,289),85,145);
  int upperRight=bit(value(p,x+3,284),111,143);
  int center=bit(value(p,x,286),63,125);
  int left=bit(value(p,x-3,285),97,130);
  if(value(p,x,280)<117||value(p,x,291)<70)return -1;
  if(topLeft==0){
   if(lowLeft==1&&lowerRight==1&&left==1)return 4;
   if(lowLeft==0&&left==0&&center==1&&lowerRight!=1)return 1;
   return -1;
  }
  if(topLeft<0||lowerRight<0||center<0||left<0)return -1;
  if(center==0)return lowLeft==1&&lowerRight==1&&left==1&&upperRight==1?0:-1;
  if(lowerRight==0)return left!=0?-1:value(p,x-3,283)>155?2:value(p,x-3,283)<75?7:-1;
  if(left==0)return upperRight==1&&lowLeft==0?3:-1;
  if(upperRight<0||lowLeft<0)return -1;
  return upperRight==0?lowLeft==0?5:6:lowLeft==0?9:8;
 }
 static long read(int[] p){
  if(p==null||p.length!=960*540)return -1;
  // The label and value center together. The two outside edges
  // give a digit count and position, independent of Best Record.
  int start=610,end=-1;
  for(int x=356;x<604;x++)for(int y=280;y<=292;y++){
   if(red(p,x,y)>135){start=Math.min(x,start);end=Math.max(x,end);break;}
  }
  int n=1+(int)Math.round((end-start-135.5)/10.34);
  if(n<1||n>9||Math.abs(end+start-959)>2||Math.abs(end-start-135.5-(n-1)*10.34)>2)return -1;
  double origin=543.-(n-1)*5.17;
  if(value(p,origin-13,284)<130||value(p,origin-13,291)<130||value(p,origin-13,287)>100)return -1;
  long amount=0;
  for(int i=0;i<n;i++){
   int d=digit(p,origin+10.34*i);
   if(d<0||d==0&&i==0&&n>1)return -1;
   amount=amount*10+d;
  }
  return amount%100==0?amount:-1;
 }
}
