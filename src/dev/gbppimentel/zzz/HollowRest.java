package dev.gbppimentel.zzz;

/** Passive Eous HUD in the Hollow rest area. Coordinates are in the observer's 960x540 space. */
final class HollowRest {
 private HollowRest(){}

 static boolean visible(int[] pixels,int width,int height){
  if(pixels==null||width<480||height<270||pixels.length<(long)width*height)return false;
  // The orange scarf and pale hood are fixed even when the eyes animate.
  int orange=0,cream=0;
  for(int y=44;y<=47;y++)for(int x=84;x<=101;x+=2){
   int c=sample(pixels,width,height,x,y),r=c>>16&255,g=c>>8&255,b=c&255;
   if(r>125&&g>45&&r>g+36&&g>b+24)orange++;
  }
  if(orange<22)return false;
  for(int y=27;y<=35;y+=2)for(int x=101;x<=110;x+=2){
   int c=sample(pixels,width,height,x,y);
   if((c>>16&255)>175&&(c>>8&255)>165&&(c&255)>145)cream++;
  }
  if(cream<17)return false;
  int lime=0;
  for(int y=27;y<=39;y++)for(int x=73;x<=93;x++){
   int c=sample(pixels,width,height,x,y),r=c>>16&255,g=c>>8&255,b=c&255;
   if(r>95&&g>110&&g+20>r&&b+65<g)lime++;
  }
  if(lime<12)return false;
  // Three equal-width plates, each with a thin black frame around two
  // meters. Check contrast, not HP, energy, agent art or the flashing colors.
  for(int start=178;start<=360;start+=91){
   int framed=0;
   for(int x=start;x<start+35;x+=2){
    if(dark(sample(pixels,width,height,x,23))&&dark(sample(pixels,width,height,x,32))
       &&dark(sample(pixels,width,height,x,41))&&!dark(sample(pixels,width,height,x,28))
       &&!dark(sample(pixels,width,height,x,37)))framed++;
   }
   if(framed<11)return false;
  }
  return true;
 }

 private static boolean dark(int c){return (c>>16&255)<48&&(c>>8&255)<48&&(c&255)<48;}
 private static int sample(int[] pixels,int w,int h,int x,int y){
  return pixels[((2*y+1)*h/1080)*w+(2*x+1)*w/1920];
 }
}
