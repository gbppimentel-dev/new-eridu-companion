package dev.gbppimentel.zzz;

import static dev.gbppimentel.zzz.ArcadeScreen.State.*;

/** Synthetic UI signals only. No screenshots or user data are in this suite. */
public final class ArcadeScreenTest {
 static int checks;
 static void check(boolean ok){if(!ok)throw new AssertionError("Arcade check "+checks); checks++;}
 static void block(int[] p,int x,int y,int width,int height,int rgb){
  for(int j=0;j<height;j++)java.util.Arrays.fill(p,960*(j+y)+x,960*(j+y)+x+width,rgb);
 }
 public static void main(String[] args){
  int[] p=new int[960*540];
  check(ArcadeScreen.read(null)==UNKNOWN);
  check(ArcadeScreen.read(new int[960])==UNKNOWN);
  check(ArcadeScreen.read(p)==UNKNOWN);
  block(p,242,100,475,418,0x17bfcb);
  block(p,250,20,460,45,0x10222c);
  check(ArcadeScreen.read(p)==UNKNOWN);
  block(p,250,20,460,12,0x0be5fa);
  check(ArcadeScreen.read(p)==PLAY);
  check(!ArcadeScreen.spawn(p));
  block(p,375,430,15,85,0xff6b00);
  check(ArcadeScreen.spawn(p));
  block(p,243,20,475,46,0);
  block(p,342,268,275,122,0x1b3456);
  block(p,565,239,30,26,0x6c3bcc);
  check(ArcadeScreen.read(p)==UNKNOWN);
  block(p,362,153,98,54,0xf97302);
  check(ArcadeScreen.read(p)==RESULT);
  java.util.Arrays.fill(p,0);
  block(p,250,20,460,12,0x0b5965);
  block(p,253,112,461,100,0x1e4d51);
  block(p,580,305,100,20,0xb7c344);
  check(ArcadeScreen.read(p)==QUIT);
  block(p,430,305,100,20,0xb7c344);
  check(ArcadeScreen.read(p)==UNKNOWN);
  block(p,580,305,100,20,0);
  check(ArcadeScreen.read(p)==RESTART);
  block(p,430,305,100,20,0);
  block(p,278,305,100,20,0xb7c344);
  check(ArcadeScreen.read(p)==CANCEL);
  block(p,250,20,460,12,0);
  check(ArcadeScreen.read(p)==UNKNOWN);
  ArcadeGrid b=new ArcadeGrid();
  b.at=12*29+14;
  b.dir=0;
  b.item=b.next[b.at][3];b.cells[b.item]=ArcadeGrid.SPEED;
  check(b.route(b.item,3)>b.route(b.at+1,0));
  b.cells[b.item]=ArcadeGrid.WALL;
  check(b.route(b.item,3)<b.route(b.at+1,0));
  for(int n=0;n<ArcadeGrid.N;n++)for(int d=0;d<4;d++){
   int v=b.next[n][d];
   if(v>=0&&b.next[v][d^2]!=n)throw new AssertionError("Non-reversible grid adjacency");
  }
  System.out.println(checks+" Snake Duel checks passed");
 }
}
