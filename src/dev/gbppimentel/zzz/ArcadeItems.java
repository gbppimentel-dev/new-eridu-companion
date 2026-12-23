package dev.gbppimentel.zzz;

/** Single-frame Snake Duel features. Input is the 960 x 540 board capture.
 * Output is row-major. NONE means no high-confidence feature, not safe passage.
 * Call only after the board HUD has been verified.
 */
public final class ArcadeItems {
 public static final int NONE=0, BEAN=3, SPEED=4, DIAMOND=6, POWER=7, SPIKE=8, HEAD=9;
 private static final int W=960, COL=29, ROW=25, N=COL*ROW;
 private static final int[] center=new int[N];
 static {
  for(int i=0;i<N;i++)
   center[i]=(int)Math.round(109.5+16.50*(i/COL))*W+(int)Math.round(250+16.36*(i%COL));
 }
 private ArcadeItems(){}

 public static int[] analyze(int[] pixels){
  int[] result=new int[N];
  analyze(pixels,result);
  return result;
 }
 /** Allocation-free variant. A malformed frame yields no detections. */
 public static void analyze(int[] p,int[] result){
  if(result==null||result.length<N||result==p)throw new IllegalArgumentException("Expected a separate 725-cell output");
  java.util.Arrays.fill(result,0,N,NONE);
  if(p==null||p.length!=960*540)return;
  for(int i=0;i<N;i++)result[i]=feature(p,i);
  // Mines grow from a grid intersection. Reserve the whole 2 x 2 even as
  // the animation starts and the four tile centers still look empty.
  for(int i=0;i<N-COL;i++)if(i%COL!=COL-1&&mine(p,center[i]+8*W+8)){
   result[i]=result[i+1]=result[i+COL]=result[i+COL+1]=SPIKE;
  }
 }

 static boolean clearOfHeadOrSpike(int[] p,int i){
  if(i<0||i>=N||feature(p,i)==HEAD)return false;
  int k=center[i];
  for(int dy=-8;dy<=8;dy+=16)for(int dx=-8;dx<=8;dx+=16)
   if(mine(p,k+dy*W+dx))return false;
  return true;
 }
 private static boolean mine(int[] p,int k){
  int red=0;
  for(int y=-4;y<=4;y+=2)for(int x=-4;x<=4;x+=2){
   int c=p[k+y*W+x],r=c>>16&255,g=c>>8&255,b=c&255;
   // The mine has a muted red interior with roughly equal green and blue.
   // The other snakes are much brighter, even in their red segments.
   if(r>=142&&r<=231&&r-g>=54&&Math.abs(g-b)<=13)red++;
  }
  return red>=10;
 }

 private static int feature(int[] p,int i){
  int k=center[i];
  int gold=0,green=0,cyan=0,gloss=0,violet=0,magenta=0,red=0,tinted=0;
  for(int y=-6;y<=6;y+=2)for(int x=-6;x<=6;x+=2){
   int c=p[k+y*W+x],r=c>>16&255,g=c>>8&255,b=c&255;
   if(r>233&&g>=170&&b<145&&r-b>86)gold++;
   if(g>=184&&g-b>=44&&g-r>=60&&b>r+15&&r<153)green++;
   if(g>=200&&g-b>=12&&g-b<37&&b>180&&r<110)cyan++;
   if(y<0&&r>189&&g>=225&&b>=193)gloss++;
   if(r>=97&&r<=118&&g>=51&&g<=76&&b>237)violet++;
   if(r>=242&&g<=16&&b>=238)magenta++;
   if(r>=244&&g<43&&b<151)red++;
   if(y>=0&&Math.max(r,Math.max(g,b))>190&&Math.min(r,Math.min(g,b))<140)tinted++;
  }
  // Enemy heads have no eyes. The violet and magenta paths terminate at
  // their most saturated segment. Keep only the darkest local maximum.
  if(violet>=12&&tip(p,i,false)||magenta>=10&&tip(p,i,true))return HEAD;
  if(red>=14&&redTip(p,k))return HEAD;
  if(gold>=6&&gloss>=1)return BEAN;
  if(green>=12)return SPEED;
  // A turquoise diamond can be rendered between rows while it moves.
  // Assign it to one tile using the centroid of its saturated facets.
  if(cyan>0&&diamond(p,k))return DIAMOND;
  // Other item cards share the glossy full-width cap and dark side rails.
  if(gloss>=5&&tinted>=10&&card(p,k))return POWER;
  return NONE;
 }

 private static int intensity(int[] p,int k,boolean pink){
  int weight=0,n=0;
  for(int y=-4;y<=4;y+=2)for(int x=-4;x<=4;x+=2){
   int c=p[k+y*W+x],r=c>>16&255,g=c>>8&255,b=c&255;
   if(b<235)continue;
   if(pink&&r>240){weight+=Math.max(0,28-g);n++;}
   else if(!pink&&r>=95&&r<144){weight+=Math.max(0,186-r-(g>>1));n++;}
  }
  return n>=5?weight*100/n:0;
 }
 private static boolean tip(int[] p,int i,boolean pink){
  int s=intensity(p,center[i],pink);
  return s>0&&(i%COL==0||s>intensity(p,center[i-1],pink))
    &&(i<COL||s>intensity(p,center[i-COL],pink))
    &&(i%COL==COL-1||s>=intensity(p,center[i+1],pink))
    &&(i>=N-COL||s>=intensity(p,center[i+COL],pink));
 }
 private static int redCount(int[] p,int k){
  int n=0;
  for(int y=-4;y<=4;y+=2)for(int x=-4;x<=4;x+=2){
   int c=p[k+y*W+x],r=c>>16&255,g=c>>8&255,b=c&255;
   if(r>=243&&g<105&&b<226&&(g<53||b>=90))n++;
  }
  return n;
 }
 private static boolean redTip(int[] p,int k){
  // The red enemy has a long solid red middle section and a pink tail.
  // Ignore turns and the red-to-pink gradient in the middle of the body.
  int count=0;
  for(int d=0;d<4;d++){
   int step=d==0?1:d==1?-1:d==2?W:-W;
   if(redCount(p,k+step*16)>=7)count++;
  }
  return count==1;
 }
 private static boolean diamond(int[] p,int k){
  int n=0,sum=0;
  for(int y=-14;y<=14;y++)for(int x=-5;x<=5;x++){
   int c=p[k+y*W+x],r=c>>16&255,g=c>>8&255,b=c&255;
   if(g>=200&&g-b>=12&&g-b<37&&b>180&&r<110){n++;sum+=y;}
  }
  return n>=13&&sum>=-8*n&&sum<8*n;
 }
 private static boolean card(int[] p,int k){
  int cap=0,edges=0;
  for(int x=-5;x<=5;x++){
   int c=p[k-6*W+x];
   if((c>>16&255)>158&&(c>>8&255)>203&&(c&255)>175)cap++;
  }
  if(cap<8)return false;
  for(int x=-1;x<=1;x+=2)for(int y=-4;y<=4;y+=2){
   for(int d=7;d<=10;d++){
    int c=p[k+y*W+x*d];
    if((c>>16&255)<105&&(c>>8&255)<142&&(c&255)<170){edges++;break;}
   }
  }
  return edges>=8;
 }
}
