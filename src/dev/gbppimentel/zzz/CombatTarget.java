package dev.gbppimentel.zzz;

/** Visible health-bar cues only; neither an enemy count nor engine target telemetry. */
final class CombatTarget {
 static final class Signal {final int x,y,fill;final boolean aimable;final String cue;Signal(int x,int y,int fill,boolean aimable){this(x,y,fill,aimable,"health");}Signal(int x,int y,int fill,boolean aimable,String cue){this.x=x;this.y=y;this.fill=fill;this.aimable=aimable;this.cue=cue;}}
 static boolean green(int c){int r=c>>16&255,g=c>>8&255,b=c&255;return g>125&&g>r*1.12&&g>b*1.6;}
 static boolean dark(int c){return (c>>16&255)+(c>>8&255)+(c&255)<230;}
 static boolean stagger(int c){int r=c>>16&255,g=c>>8&255,b=c&255;return r>100&&g>65&&r>g*1.05&&r<g*2.4&&b<g*.85;}
 static int light(int c){return ((c>>16&255)*3+(c>>8&255)*6+(c&255))/10;}
 static Signal staggerBar(int[] p,int w,int h){
  Signal best=null;double score=Double.MAX_VALUE;
  // A thin gold stagger rail can remain visible when depleted/occluded health is transparent.
  // Require a horizontal rail with neutral, dimmer bands on BOTH sides, not an orange blob.
  for(int y=h/5;y<h/2;y++)for(int x=w/10;x<w*9/10;){
   if(!stagger(p[y*w+x])){x++;continue;}int left=x;while(x<w*9/10&&stagger(p[y*w+x]))x++;int len=x-left;
   if(len<8*w/960||len>100*w/960)continue;int proof=0,thin=0;
   for(int xx=left;xx<x;xx++){
    int c=p[y*w+xx],a=p[(y-2)*w+xx],b=p[(y+2)*w+xx],brightness=light(c);
    if(!stagger(a)&&!stagger(b))thin++;
    if(brightness-light(a)>=15&&brightness-light(b)>=15&&Math.abs((a>>16&255)-(a>>8&255))<35&&Math.abs((b>>16&255)-(b>>8&255))<35)proof++;
   }
   if(thin<len*.85||proof<len*.60)continue;
   int cx=(left+x)/2;double rank=Math.abs(cx-w/2.0)+Math.abs(y-h*.45)*.25;
   if(rank<score){score=rank;best=new Signal(cx*1920/w,y*1080/h,len*1920/w,true,"stagger");}
  }return best;
 }
 static Signal read(int[] p,int w,int h){
  if(p==null||w<100||h<100||p.length!=w*h)return null;
  Signal best=null;double score=Double.MAX_VALUE;
  for(int y=h/5;y<h*4/5;y++)for(int x=w/10;x<w*9/10;){
   if(!green(p[y*w+x])){x++;continue;}int left=x;while(x<w*9/10&&green(p[y*w+x]))x++;int len=x-left;
   if(len<6*w/960||len>240*w/960)continue;int outline=0,thick=0;
   for(int xx=left;xx<x;xx++){boolean above=false,below=false;for(int d=4;d<=8;d++){above|=dark(p[Math.max(0,y-d)*w+xx]);below|=dark(p[Math.min(h-1,y+d)*w+xx]);}if(above&&below)outline++;if(green(p[Math.min(h-1,y+1)*w+xx])||green(p[Math.max(0,y-1)*w+xx]))thick++;}
   if(outline<len*.65||thick<len*.7)continue;
   int cx=(left+x)/2;double rank=Math.abs(cx-w/2.0)+Math.abs(y-h*.45)*.25;
   if(rank<score){score=rank;best=new Signal(cx*1920/w,y*1080/h,len*1920/w,true);}
  }
  if(best!=null)return best;
  // The boss HUD supplies progress evidence but no world-space direction.
  int longest=0;for(int y=49*h/1080;y<77*h/1080;y++){int run=0;for(int x=1140*w/1920;x<1710*w/1920;x++){run=green(p[y*w+x])?run+1:0;if(run>longest)longest=run;}}
  return longest>=18*w/960?new Signal(960,60,longest*1920/w,false):staggerBar(p,w,h);
 }
}
