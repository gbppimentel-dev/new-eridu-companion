package dev.gbppimentel.zzz;

import java.util.Arrays;
import static dev.gbppimentel.zzz.ArcadeGrid.*;

final class ArcadeCrowdTest {
 static int checks;
 static void check(boolean value,String message){
  if(!value)throw new AssertionError(message);
  checks++;
 }
 public static void main(String[] args){
  ArcadeGrid b=new ArcadeGrid();ArcadeHunt h=b.hunt=new ArcadeHunt();h.grid=b;
  b.at=id(14,12);b.steps=100;b.length=b.minBody=28;
  b.dir=0;h.parent[0]=-1;h.at[0]=b.at;
  int v=b.at+1;
  for(int k=0;k<5;k++){
   int tile=v-COL*(1+k%3)+(k>=3?1:0);
   b.cells[tile]=SELF;b.trail[tile]=b.steps-(23+k);
  }
  h.neighborhood();
  check(h.roomToTurn,"open route");
  check(h.crowd(v,1,28,0)==5,"nearby body as tail starts to move");
  check(h.crowd(v,5,28,0)==1,"tail clears");
  check(h.crowd(v,5,33,0)==6,"growth delays tail departure");
  for(int i=1;i<=3;i++){
   h.parent[i]=i-1;h.at[i]=v+i;
   check(h.crowd(v,6,28,i)==1+i,"include simulated bends");
  }
  b.motion.covered=true;h.neighborhood();check(!h.roomToTurn,"hidden head");b.motion.covered=false;
  h.position.pursuing=true;h.neighborhood();check(!h.roomToTurn,"yellow approach");h.position.pursuing=false;
  h.invincible=true;h.neighborhood();check(!h.roomToTurn,"star");h.invincible=false;
  b.features[v]=ArcadeItems.HEAD;h.neighborhood();check(!h.roomToTurn,"near rival");b.features[v]=0;
  Arrays.fill(b.cells,SELF);Arrays.fill(b.trail,95);h.neighborhood();
  for(int z=0;z<N;z++){
   int neighbors=0;
   for(int u=0;u<N;u++)if(u!=z&&b.minDistance(u,z)<=3)neighbors++;
   check(h.crowd(z,1,28,-1)==neighbors,"no row wrap "+z);
  }
  System.out.println(checks+" route density checks passed");
 }
}
