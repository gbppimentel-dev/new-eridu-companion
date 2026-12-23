package dev.gbppimentel.zzz;

/**
 * Optional Snake Duel overlay on the 960 x 540 capture. Use a separate output
 * array. NONE gives no information about passability. Both TROPHY (estimated
 * yellow head) and BODY are enemy cells. A glint or icon behind a pop-up can
 * be obscured, so this reader alone must never authorize movement.
 */
public final class ArcadeLoot {
 public static final int NONE=0, STAR=10, BOMB=11, TROPHY=12, BODY=13;
 private static final int W=960, COL=29, ROW=25, N=COL*ROW;
 private static final int[] centers=new int[N];
 static {
  for(int i=0;i<N;i++)
   centers[i]=(int)Math.round(109.5+16.50*(i/COL))*W+(int)Math.round(250.5+16.36*(i%COL));
 }
 private ArcadeLoot(){}
 public static void analyze(int[] px,int[] output){
  if(output==null||output==px||output.length<N)throw new IllegalArgumentException("Expected a separate 725-cell output");
  java.util.Arrays.fill(output,0,N,NONE);
  if(px==null||px.length!=W*540)return;
  for(int i=0;i<N-COL;i++)if(i%COL<COL-1&&star(px,centers[i]+8*W+8))square(output,i,STAR);
  int orb=bombCenter(px);
  if(orb>=0){
   int x=(int)((orb%W-250.5)/16.36),y=(int)((orb/W-109.5)/16.50);
   if(x>=0&&x<COL-1&&y>=0&&y<ROW-1)square(output,y*COL+x,BOMB);
  }
  yellowSnake(px,output);
  // A yellow snake folding into an elbow can have the amber center
  // of a star. A lone corner left beside the actual head is not a pickup.
  for(int i=0;i<N;i++)if(output[i]==STAR&&!squareAt(output,i))output[i]=NONE;
 }
 private static boolean squareAt(int[] output,int i){
  for(int j=-1;j<=0;j++)for(int k=-1;k<=0;k++){
   int x=i%COL+k,y=i/COL+j;
   if(x<0||x>=COL-1||y<0||y>=ROW-1)continue;
   int v=y*COL+x;
   if(output[v]==STAR&&output[v+1]==STAR&&output[v+COL]==STAR&&output[v+COL+1]==STAR)return true;
  }
  return false;
 }
 private static void square(int[] output,int i,int kind){
  output[i]=output[i+1]=output[i+COL]=output[i+COL+1]=kind;
 }
 private static int r(int c){return c>>16&255;}
 private static int g(int c){return c>>8&255;}
 private static int b(int c){return c&255;}

 // A fixed 2 x 2 square with an amber field and a lighter yellow five-point
 // star. Its animated rainbow border changes hue, so sample inside the rim.
 private static boolean star(int[] px,int k){
  int center=px[k];
  if(r(center)<204||g(center)<152||b(center)>187)return false;
  int amber=0,light=0;
  for(int y=-12;y<=12;y+=3)for(int x=-12;x<=12;x+=3){
   int color=px[k+y*W+x];
   if(r(color)<210||b(color)>176||r(color)-b(color)<59)continue;
   if(g(color)>=207)light++;
   else if(g(color)>=141&&b(color)<103)amber++;
  }
  if(amber<18||light<9||light+amber<55)return false;
  // A longer yellow snake can bend into a filled 2 x 2 square.
  // Its saturated tip fills a corner. The star's bright center never
  // fills a whole quadrant and its amber background has a darker rim.
  for(int a=-8;a<=8;a+=16)for(int b=-8;b<=8;b+=16)
   if(solidGold(px,k+a*W+b,235)>=18)return false;
  return true;
 }

 private static int solidGold(int[] px,int k,int green){
  int n=0;
  for(int y=-4;y<=4;y+=2)for(int x=-4;x<=4;x+=2){
   int c=px[k+y*W+x];
   if(r(c)>243&&g(c)>=green&&b(c)<50)n++;
  }
  return n;
 }
 static boolean yellowFill(int[] px,int v){
  return v>=0&&v<N&&solidGold(px,centers[v],157)>=15;
 }
 private static boolean glint(int c){
  return r(c)>211&&g(c)>225&&b(c)>218;
 }
 private static boolean sameHue(int c,int ref){
  return Math.max(r(c),Math.max(g(c),b(c)))>=189
      &&Math.abs(r(c)-r(ref))+Math.abs(g(c)-g(ref))+Math.abs(b(c)-b(ref))<158;
 }
 // The moving orb is not grid-aligned. Its reflected stripe slopes up to
 // the right, with a second smaller point of light below the stripe.
 private static int bombCenter(int[] px){
  int best=-1,quality=0;
  for(int y=101;y<=504;y+=2)for(int x=243;x<=698;x+=2){
   int p=y*W+x;
   if(!glint(px[p]))continue;
   int k=p+8*W+7,c=px[k];
   if(Math.max(r(c),Math.max(g(c),b(c)))<227||Math.min(r(c),Math.min(g(c),b(c)))>107)continue;
   int main=0,dot=0;
   for(int a=-3;a<=3;a++)for(int z=-1;z<=1;z++)
    if(glint(px[p+a*(W-1)+z]))main++;
   if(main<8)continue;
   for(int a=-2;a<=2;a++)for(int z=-2;z<=2;z++)
    if(glint(px[k-11+a*W+z]))dot++;
   if(dot<3)continue;
   int disk=0,edge=0;
   for(int d=-12;d<=12;d+=4){
    if(sameHue(px[k+d],c))disk++;
    if(sameHue(px[k+d*W],c))disk++;
    if(sameHue(px[k+d+6*W],c))disk++;
    if(sameHue(px[k+d*W+5],c))disk++;
   }
   if(disk<24)continue;
   for(int d=-1;d<=1;d+=2){
    if(!sameHue(px[k+d*19],c))edge++;
    if(!sameHue(px[k+d*19*W],c))edge++;
   }
   int score=disk+main+dot+edge*3;
   if(edge>=3&&score>quality){best=k;quality=score;}
  }
  return best;
 }

 // The saturated yellow endpoint is a solid square. Follow its contiguous
 // yellow-to-orange gradient to keep the rest of the enemy off food routes.
 private static void yellowSnake(int[] px,int[] output){
  int peak=-1,brightest=0;
  for(int i=0;i<N;i++){
   int k=centers[i],c=px[k];
   if(r(c)<239||g(c)<218||b(c)>112)continue;
   int n=0;
   for(int y=-6;y<=6;y+=2)for(int x=-6;x<=6;x+=2){
    int v=px[k+y*W+x];
    if(r(v)>=247&&g(v)>=245&&b(v)<=106)n++;
   }
   if(n>=15&&n>brightest){brightest=n;peak=i;}
  }
  if(peak<0)return;
  int prev=-1,here=peak;
  // Stop at an intersection or an unrelated object. The head normally
  // starts with a single trailing segment and may grow after eating.
  for(int depth=0;depth<12;depth++){
   int tail=-1;
   for(int d=0;d<4;d++){
    if(d==0&&here%COL==0||d==1&&here%COL==COL-1)continue;
    int z=here+(d==0?-1:d==1?1:d==2?-COL:COL);
    if(z<0||z>=N||z==prev||output[z]==BODY||output[z]==TROPHY)continue;
    int k=centers[z],warm=0;
    for(int y=-5;y<=5;y+=2)for(int x=-5;x<=5;x+=2){
     int v=px[k+y*W+x];
     if(r(v)>237&&g(v)>=144&&b(v)<107)warm++;
    }
    if(warm<13)continue;
    // A glossy bean touching the side of the snake is not a fork.
    // Its small diamond leaves empty corners around a bright centre.
    if(warm<28){
     int shine=0,empty=0;
     for(int a=-6;a<=-1;a++)for(int c=-3;c<=3;c++)
      if(glint(px[k+a*W+c]))shine++;
     for(int a=-6;a<=6;a+=12)for(int c=-6;c<=6;c+=12){
      int q=px[k+a*W+c];
      if(r(q)<135&&g(q)>125&&b(q)>142)empty++;
     }
     if(shine>=2&&empty>=3)continue;
    }
    if(tail>=0){
     // Branching golden pixels do not establish the direction. Keep
     // the ambiguous squares out of food routes until the next frame.
     if(depth==0&&output[peak]==0&&output[z]==0&&output[tail]==0){
      output[peak]=output[z]=output[tail]=BODY;
     }
     return;
    }
    tail=z;
   }
   if(tail<0)return;
   if(depth==0)output[peak]=TROPHY;
   output[tail]=BODY;
   prev=here;here=tail;
  }
 }
}
