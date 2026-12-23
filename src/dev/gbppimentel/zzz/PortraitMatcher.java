package dev.gbppimentel.zzz;
import org.json.*;import java.util.*;import java.io.*;import java.nio.file.Files;import java.nio.charset.StandardCharsets;
/** Roster-wide public portraits, registered separately for active and reserve HUD slots. */
final class PortraitMatcher {
 static final class Ref{String id,kind,role,form;double[] vector;boolean ready;}
 final List<Ref> refs=new ArrayList<>();
 PortraitMatcher(String json)throws Exception{append(json,false);register(false);}
 private PortraitMatcher(PortraitMatcher base,String extras)throws Exception{refs.addAll(base.refs);System.arraycopy(base.common,0,common,0,common.length);append(extras,true);register(true);}
 static PortraitMatcher bundled(File dir)throws Exception{
  return new PortraitMatcher(new String(Files.readAllBytes(new File(dir,"portraits.json").toPath()),StandardCharsets.UTF_8));
 }
 PortraitMatcher withRoster(File file){
  if(!file.isFile())return this;
  try{return new PortraitMatcher(this,new String(Files.readAllBytes(file.toPath()),StandardCharsets.UTF_8));}
  catch(Exception ignored){return this;}
 }
 private void append(String json,boolean extra)throws Exception{
  JSONArray a=new JSONArray(json);
  for(int i=0;i<a.length();i++){
   JSONObject j=a.getJSONObject(i);
   // Older roster caches contain a copy of the old built-in templates.
   // Only add the downloaded account variants, never replace the shipped bank.
   if(extra&&j.has("x"))continue;
   Ref r=new Ref();r.id=j.getString("id");r.kind=j.getString("kind");r.role=j.optString("role");
   r.form=j.optString("form","");
   // A downloaded account portrait may use a form ID. Keep every look
   // under the same team member, including during confidence comparisons.
   if(r.id.equals("1602")||r.id.equals("1603")){r.form=r.id;r.id="1601";}
   JSONArray rgb=j.getJSONArray("rgb");
   if(rgb.length()!=864||!r.id.matches("[0-9]{3,7}")||(!r.role.equals("active")&&!r.role.equals("reserve")))
    throw new IllegalArgumentException("Outdated portrait model");
   double[] raw=new double[864];for(int k=0;k<raw.length;k++)raw[k]=rgb.getDouble(k);
   r.vector=interior(raw);refs.add(r);
  }
 }
 // The real reserve panel has a dark slanted edge and different margins from
 // the public portrait assets. Suppress the shared plate pattern on each side
 // of the comparison. This is one 18x10 average brightness map for the whole
 // roster, in steps of four. No identities or team-specific samples are used.
 private static final int[] RESERVE_PLATE={
  3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,
  25,25,27,26,26,27,26,27,27,28,28,27,25,23,24,24,23,22,
  38,38,40,39,39,40,40,41,42,43,42,40,35,34,36,36,34,33,
  37,36,37,36,37,39,41,42,42,42,39,37,35,34,36,36,34,31,
  34,33,33,35,37,41,43,44,44,41,38,37,36,35,35,35,32,23,
  35,35,36,39,42,45,47,48,48,46,42,40,37,34,34,33,28,15,
  37,39,41,44,46,48,49,50,50,49,46,44,40,35,33,31,22,8,
  36,40,44,47,49,49,50,50,50,50,49,47,42,34,31,27,13,2,
  35,40,45,48,49,51,50,50,51,51,50,48,41,33,30,23,7,2,
  26,31,36,38,39,41,41,41,41,41,41,39,32,25,22,14,2,1
 };
 static final int[][] BOXES={{64,26,62,22},{288,22,41,20},{379,22,41,20}};
 // Eous occupies the large portrait in a rest area. The three agents to
 // its right all use the small reserve plate, including the leftmost one.
 private static final int[][] REST_BOXES={{132,23,41,20},{223,23,41,20},{314,23,41,20}};
 private static final double PLATE_WEIGHT=.56;
 private final double[] common=new double[540];
 private final List<Ref> active=new ArrayList<>(),reserve=new ArrayList<>();
 private void register(boolean overlay){
  if(!overlay){
   int count=0;
   for(Ref ref:refs)if(ref.role.equals("reserve"))count++;
   for(Ref ref:refs)if(ref.role.equals("reserve"))for(int i=0;i<common.length;i++)common[i]+=ref.vector[i]/count;
  }
  for(Iterator<Ref> it=refs.iterator();it.hasNext();){
   Ref ref=it.next();
   List<Ref> bank=ref.role.equals("active")?active:reserve;
   if(!ref.ready){
    if(bank==reserve)for(int i=0;i<common.length;i++)ref.vector[i]-=PLATE_WEIGHT*common[i];
    normalize(ref.vector);ref.ready=true;
    // Android and the offline builder resample the same icon differently.
    // Keep new agents and looks without making duplicate crops compete
    // against a guest portrait just because a player owns a similar agent.
    if(overlay&&duplicate(bank,ref)){it.remove();continue;}
   }
   bank.add(ref);
  }
 }
 private static boolean duplicate(List<Ref> bank,Ref added){
  for(Ref original:bank)if(original.id.equals(added.id)){
   double similarity=0;
   for(int k=0;k<added.vector.length;k++)similarity+=original.vector[k]*added.vector[k];
   if(similarity>.96)return true;
  }
  return false;
 }
 static void normalize(double[] v){
  double mean=0,n=0;for(double x:v)mean+=x;mean/=v.length;
  for(int i=0;i<v.length;i++){v[i]-=mean;n+=v[i]*v[i];}
  n=Math.sqrt(n);for(int i=0;i<v.length;i++)v[i]/=Math.max(n,1);
 }
 static double[] interior(double[] raw){
  double[] v=new double[18*10*3];int k=0;
  for(int y=1;y<11;y++)for(int x=3;x<21;x++)for(int c=0;c<3;c++)v[k++]=raw[(y*24+x)*3+c];
  return v;
 }
 private static double[] sample(int[] pixels,int width,int height,double x,double y,double w,double h,boolean reserve){
  double[] v=new double[540];int k=0;
  for(int yy=1;yy<11;yy++)for(int xx=3;xx<21;xx++){
   int r=0,g=0,b=0,n=0;
   int left=(int)(x+xx*w/24),right=(int)(x+(xx+1)*w/24);
   int top=(int)(y+yy*h/12),bottom=(int)(y+(yy+1)*h/12);
   for(int py=top;py<Math.max(top+1,bottom)&&py<height;py++)for(int px=left;px<Math.max(left+1,right)&&px<width;px++){
    int p=pixels[py*width+px];r+=(p>>16)&255;g+=(p>>8)&255;b+=p&255;n++;
   }
   double bias=reserve?PLATE_WEIGHT*4*RESERVE_PLATE[k/3]:0;
   v[k++]=(double)r/n-bias;v[k++]=(double)g/n-bias;v[k++]=(double)b/n-bias;
  }
  normalize(v);return v;
 }
 private static final class Match{
  String id="",form="";
  double score,runnerUp;
  double lead(){return score-runnerUp;}
 }
 private Match match(int[] pixels,int width,int height,int[] b,boolean small,int inset){
   List<Ref> bank=small?reserve:active;
   double[][] samples=new double[9][];int pos=0;
   for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++)
    samples[pos++]=sample(pixels,width,height,(b[0]+dx+inset)*width/960.,(b[1]+dy)*height/540.,(b[2]-2*inset)*width/960.,b[3]*height/540.,small);
   Map<String,Double> scores=new HashMap<>();
   String form="";
   for(Ref ref:bank){
    double best=0;
    for(double[] value:samples){
     double score=0;
     for(int k=0;k<value.length;k++)score+=value[k]*ref.vector[k];
     best=Math.max(best,score);
    }
    if(best>scores.getOrDefault(ref.id,0.0)){
     scores.put(ref.id,best);
     if(ref.id.equals("1601"))form=ref.form;
    }
   }
   Match best=new Match();
   for(Map.Entry<String,Double> e:scores.entrySet()){
    if(e.getValue()>best.score){best.runnerUp=best.score;best.score=e.getValue();best.id=e.getKey();}
    else best.runnerUp=Math.max(best.runnerUp,e.getValue());
   }
   if(best.id.equals("1601"))best.form=form;
   return best;
 }
 JSONArray find(int[] pixels,int width,int height,String kind)throws Exception{
  return "combat".equals(kind)?findSquad(pixels,width,height,BOXES,false):new JSONArray();
 }
 // Only after rest HUD confirmation. Slot numbers here are left-to-right
 // positions and never represent an on-field agent.
 JSONArray findRest(int[] pixels,int width,int height)throws Exception{
  return findSquad(pixels,width,height,REST_BOXES,true);
 }
 private JSONArray findSquad(int[] pixels,int width,int height,int[][] boxes,boolean allSmall)throws Exception{
  JSONArray out=new JSONArray();
  Set<String> used=new HashSet<>();
  for(int slot=0;slot<boxes.length;slot++){
   boolean small=allSmall||slot!=0;
   Match best=match(pixels,width,height,boxes[slot],small,0);
   boolean certain=best.score>(small?.79:.85)&&best.lead()>(small?.055:.065);
   // A costume can leave extra padding on the reserve plate. Retry only
   // plausible reads and require the narrower registration to agree.
   if(!certain&&small&&best.score>.75&&best.lead()>.015){
    Match narrow=match(pixels,width,height,boxes[slot],true,1);
    certain=narrow.id.equals(best.id)&&narrow.score>.81&&narrow.lead()>.05;
    if(certain)best=narrow;
   }
   if(certain&&used.add(best.id)){
    JSONObject member=new JSONObject().put("id",best.id).put("confidence",Math.round(best.score*100)/100.0).put("slot",slot);
    if(!best.form.isEmpty())member.put("form",best.form);
    out.put(member);
   }
  }
  return out;
 }
}
