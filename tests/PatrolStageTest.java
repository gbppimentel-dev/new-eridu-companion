package dev.gbppimentel.zzz;
import java.util.*;
import java.nio.file.*;

public final class PatrolStageTest {
 static int checks;
 static void check(boolean yes){if(!yes)throw new AssertionError("Patrol stage check "+checks);checks++;}
 static PatrolStage card(String header,String focus,int x){
  return new PatrolStage(header,focus,"","",x,true,true);
 }
 public static void main(String[] args)throws Exception{
  String wanted="Attendant And Bodyguard",wrong="Swiftspine And Splitclaw";
  List<String> order=Arrays.asList("Dragon Taming Chariot","Words And Weapons",wanted,wrong);
  check(PatrolStage.title("Attendant & Body Guard").equals(wanted));
  check(PatrolStage.title("Attendant and\nBodyguard").equals(wanted));
  check(PatrolStage.title("hunter and").isEmpty());
  check(PatrolStage.title("Swiftspine And Splitclaw Attendant And Bodyguard").isEmpty());
  check(PatrolStage.title("SHARP FANG and BIUNT AXE").equals("Sharp Fang And Blunt Axe"));
  check(PatrolStage.title("").isEmpty());
  check(PatrolStage.title(null).isEmpty());
  String future=PatrolStage.title("Future Patrol");
  PatrolStage unlisted=card("Future Patrol","Future Patrol",520);
  check(unlisted.action(unlisted,order,future).isEmpty());
  check(unlisted.action(unlisted,Arrays.asList(future,wanted),future).equals("VERIFIED"));
  check(PatrolStage.label(future).equals("Scanned Disc Stage"));
  int[] first={480,320,1672,516},second={480,520,1672,716};
  Map<Integer,String> rows=new LinkedHashMap<>();rows.put(460,wanted);rows.put(660,wrong);
  check(PatrolStage.focusedRow(first,rows).equals(wanted));
  check(PatrolStage.focusedRow(second,rows).equals(wrong));
  rows.put(460,wrong);check(PatrolStage.focusedRow(first,rows).equals(wrong));
  check(PatrolStage.focusedRow(null,rows).isEmpty());
  check(PatrolStage.outline(Arrays.asList(first,second),true)==null);
  check(PatrolStage.outline(Arrays.asList(first,new int[]{1340,429,1620,492}),true)==first);
  int[] selected={1292,708,1672,884};
  check(PatrolStage.outline(Arrays.asList(new int[]{476,328,788,644},selected),false)==selected);
  check(PatrolStage.outline(Arrays.asList(selected,new int[]{906,708,1286,884}),false)==null);
  PatrolStage actual=new PatrolStage(wrong,wrong,"Attendant and\nBodyguard","",1292,true,true);
  check(!actual.selected(wanted));
  check(actual.action(null,order,wanted).isEmpty());
  check(actual.action(actual,order,wanted).equals("LEFT"));
  PatrolStage moved=card(wrong,wanted,906),ready=card(wanted,wanted,906);
  check(moved.action(actual,order,wanted).isEmpty());
  check(moved.action(moved,order,wanted).equals("A"));
  check(ready.action(moved,order,wanted).isEmpty());
  check(ready.action(ready,order,wanted).equals("VERIFIED"));
  for(PatrolStage invalid:new PatrolStage[]{card("",wanted,906),card(wanted,"",906),card(wanted,wanted,-1),
       new PatrolStage(wanted,wanted,"","",906,true,false),new PatrolStage(wrong,wanted,"","",906,false,true)}){
   check(!invalid.selected(wanted)&&invalid.action(invalid,order,wanted).isEmpty());
  }
  check(ready.action(card(wanted,wanted,920),order,wanted).isEmpty());
  check(card(wanted,wrong,1292).action(actual,order,wanted).isEmpty());
  check(PatrolStage.direction(order,wrong,"Unseen","","").isEmpty());
  check(PatrolStage.direction(Arrays.asList(wrong,wanted,wrong),wrong,wanted,"","").isEmpty());
  String picker=Files.readString(Path.of("assets/daily.js"));
  List<String> all=Arrays.asList(PatrolStage.NAMES);
  for(String name:all){
   check(picker.contains("'"+name.toLowerCase(Locale.ROOT)+"':["));
   for(String current:all){
    PatrolStage p=card(current,current,520);
    String expected=current.equals(name)?"VERIFIED":all.indexOf(current)<all.indexOf(name)?"RIGHT":"LEFT";
    check(p.action(p,all,name).equals(expected));
   }
  }
  System.out.println(checks+" Area Patrol selection checks passed");
 }
}
