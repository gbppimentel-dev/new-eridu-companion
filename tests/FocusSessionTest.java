package dev.gbppimentel.zzz;
public final class FocusSessionTest {
 static int count;
 static void check(boolean ok){if(!ok)throw new AssertionError("YouTube session "+count);count++;}
 public static void main(String[] args){
  FocusSession s=new FocusSession(4,12,31);
  check(s.matches(12,31));
  check(!s.matches(12,-1));
  check(!s.matches(-1,31));
  check(!s.matches(13,31));
  check(!s.matches(12,32));
  check(!new FocusSession(0,12,31).matches(12,31));
  check(!s.check(0,10));
  check(!s.check(4,30));
  check(!s.check(4,4029));
  check(s.check(4,4030));
  check(!s.ready(4,4070,3820));
  check(!s.check(4,7889));
  check(s.check(4,7890));
  check(!s.ready(4,7900,1000));
  check(!s.check(4,8899));
  check(s.check(4,8900));
  check(!s.ready(0,8901,0));
  check(!s.check(4,10000));
  check(s.ready(4,14000,0));
  check(!s.ready(4,24000,0));
  check(!s.check(0,24100));
  check(!s.check(4,24500));
  check(s.ready(4,28500,0));
  check(!s.check(0,39000));
  System.out.println(count+" YouTube session and refocus checks passed");
 }
}
