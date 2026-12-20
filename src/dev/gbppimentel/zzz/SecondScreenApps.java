package dev.gbppimentel.zzz;
import android.app.*;import android.content.*;import android.content.pm.*;import android.graphics.*;import android.graphics.drawable.Drawable;import android.util.Base64;import java.io.*;import java.text.Collator;import java.util.*;import org.json.*;
/** Launchable apps only. Icons and labels remain local to the companion. */
final class SecondScreenApps {
 static Set<String> homes(PackageManager pm){Set<String> out=new HashSet<>();for(ResolveInfo r:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),0))if(r.activityInfo!=null&&!r.activityInfo.name.endsWith(".FallbackHome"))out.add(r.activityInfo.packageName);return out;}
 static boolean allowed(Context c,String pkg){if(pkg==null)return false;PackageManager pm=c.getPackageManager();Intent intent=pm.getLaunchIntentForPackage(pkg);return SecondScreenPolicy.allowed(c.getPackageName(),pkg,intent!=null&&intent.getComponent()!=null,homes(pm).contains(pkg));}
 static JSONArray list(Context c)throws Exception{
  PackageManager pm=c.getPackageManager();Set<String> home=homes(pm),seen=new HashSet<>();List<JSONObject> apps=new ArrayList<>();
  for(ResolveInfo r:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)){
   if(r.activityInfo==null)continue;String pkg=r.activityInfo.packageName;
   if(!seen.add(pkg)||!SecondScreenPolicy.allowed(c.getPackageName(),pkg,pm.getLaunchIntentForPackage(pkg)!=null,home.contains(pkg)))continue;
   String name=String.valueOf(r.loadLabel(pm));JSONObject app=new JSONObject().put("id",pkg).put("name",name);
   try{Drawable icon=r.loadIcon(pm);Bitmap b=Bitmap.createBitmap(64,64,Bitmap.Config.ARGB_8888);try{icon.setBounds(0,0,64,64);icon.draw(new Canvas(b));ByteArrayOutputStream out=new ByteArrayOutputStream();b.compress(Bitmap.CompressFormat.PNG,100,out);app.put("icon","data:image/png;base64,"+Base64.encodeToString(out.toByteArray(),Base64.NO_WRAP));}finally{b.recycle();}}catch(Exception ignored){}
   apps.add(app);
  }
  Collator collator=Collator.getInstance();apps.sort((a,b)->collator.compare(a.optString("name"),b.optString("name")));JSONArray out=new JSONArray();for(JSONObject a:apps)out.put(a);return out;
 }
 static void launch(Activity c,String pkg)throws Exception{
  if(!allowed(c,pkg))throw new ActivityNotFoundException();Intent intent=c.getPackageManager().getLaunchIntentForPackage(pkg);int display=c.getDisplay()==null?4:c.getDisplay().getDisplayId();
  if(!((ActivityManager)c.getSystemService(Context.ACTIVITY_SERVICE)).isActivityStartAllowedOnDisplay(c,display,intent))throw new ActivityNotFoundException();
  Intent game=null;
  try{File observation=new File(c.getFilesDir(),"observation.json");if(observation.length()<65536){JSONObject frame=new JSONObject(new String(java.nio.file.Files.readAllBytes(observation.toPath()),"UTF-8"));if(SecondScreenPolicy.restoreGameFocus(display,frame.optBoolean("gameVisible"),System.currentTimeMillis()-frame.optLong("at")))game=c.getPackageManager().getLaunchIntentForPackage("com.HoYoverse.Nap");}}catch(Exception ignored){}
  ActivityOptions options=ActivityOptions.makeBasic();options.setLaunchDisplayId(display);intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);c.startActivity(intent,options.toBundle());
  // Keep controller focus with the already-visible main-screen game, without
  // changing a firmware focus preference or launching a hidden game session.
  if(game!=null)try{ActivityOptions main=ActivityOptions.makeBasic();main.setLaunchDisplayId(0);game.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);c.startActivity(game,main.toBundle());}catch(ActivityNotFoundException|SecurityException ignored){}
 }
}
