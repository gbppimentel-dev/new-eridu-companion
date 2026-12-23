package dev.gbppimentel.zzz;
import android.app.*;import android.os.*;import android.webkit.*;import android.view.*;import android.content.*;import org.json.*;import java.util.*;import java.util.concurrent.*;import java.io.*;
public class MainActivity extends Activity {
 final ExecutorService assetWorker=Executors.newSingleThreadExecutor();final java.util.concurrent.atomic.AtomicBoolean portraitUpdating=new java.util.concurrent.atomic.AtomicBoolean();final ExecutorService observerWorker=Executors.newSingleThreadExecutor();ObserverLink observer;volatile boolean observing;String lastObservation="",lastController="";String view="Today",selectedAgent="",selectedChallenge="shiyu";final SyncPolicy fastPolicy=new SyncPolicy();long lastRequest,lastHistoryCheck;
 final DiscLink discs = new DiscLink(this);
 SessionMemory memory;
 boolean switchingScreens,rendererGone;
 final Runnable allowAnotherSwitch=()->{
  if(this.active&&switchingScreens){observer.resume();memory.resume();}
  switchingScreens=false;
 };
 final GearRefreshLink gearRefresh = new GearRefreshLink(this);
 final CompanionLifecycle lifecycle=new CompanionLifecycle();boolean homeReceiverRegistered,suspendingForHome;
 WebView web;final Handler handler=new Handler();final ExecutorService worker=Executors.newSingleThreadExecutor();android.content.SharedPreferences prefs;JSONObject state;boolean ready,active;volatile boolean busy;volatile boolean reconnectPending;final java.util.concurrent.atomic.AtomicInteger jobs=new java.util.concurrent.atomic.AtomicInteger();long nextAuto;volatile String uid;String server;int generation;float joyY;
 JSONObject object(String s){try{return new JSONObject(s);}catch(Exception e){return new JSONObject();}}
 void put(JSONObject j,String k,Object v){try{j.put(k,v);}catch(Exception ignored){}}
 JSONObject sections(){JSONObject j=state.optJSONObject("sections");if(j==null){j=new JSONObject();put(state,"sections",j);}return j;}
 synchronized void section(String key,String status,Object data,String error){JSONObject old=sections().optJSONObject(key);JSONObject j=new JSONObject();put(j,"state",status);put(j,"data",data==null&&old!=null?old.opt("data"):data);put(j,"at",data==null&&old!=null?old.optLong("at"):System.currentTimeMillis());put(j,"error",error);put(j,"changedAt",old!=null&&(data==null||String.valueOf(old.opt("data")).equals(String.valueOf(data)))?old.optLong("changedAt",old.optLong("at")):System.currentTimeMillis());put(sections(),key,j);persist();deliver();}
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setFlags(1024,1024);getWindow().getDecorView().setSystemUiVisibility(5894);prefs=getSharedPreferences("eridu",0);AccountSelection.Saved recovered=AccountSelection.legacy(prefs.getAll(),!Vault.get(this).isEmpty());if(recovered!=null)prefs.edit().putString("uid",recovered.uid).putString("server",recovered.server).commit();memory=new SessionMemory(this);observer=new ObserverLink(this);uid=prefs.getString("uid","");server=prefs.getString("server","prod_gf_jp");state=object(prefs.getString("state:"+uid,"{}"));put(state,"uid",uid);put(state,"server",server);put(state,"connection","starting");put(state,"session",Vault.get(this).isEmpty()?"disconnected":"checking");put(state,"reminders",prefs.getBoolean("reminders",false));put(state,"appVersion",BuildFlags.VERSION);
  Iterator<String> keys=sections().keys();while(keys.hasNext()){JSONObject s=sections().optJSONObject(keys.next());if(s!=null)put(s,"state",s.has("data")?"cached":"waiting");}
  web=new WebView(this);web.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_BOUND,true);web.setBackgroundColor(0xff111311);setContentView(web);web.setWebContentsDebuggingEnabled(BuildFlags.DEBUG);WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(false);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setTextZoom(100);web.addJavascriptInterface(new Bridge(),"Eridu");web.setWebViewClient(new WebViewClient(){
   @Override public boolean onRenderProcessGone(WebView lost,RenderProcessGoneDetail detail){
    if(lost!=web)return true;
    ready=false;rendererGone=true;
    if(lost.getParent() instanceof ViewGroup)((ViewGroup)lost.getParent()).removeView(lost);
    lost.destroy();
    if(active&&!isFinishing()&&!isDestroyed())recreate();
    return true;
   }
   public void onPageFinished(WebView w,String u){ready=true;lastObservation="";restoreAccount();}public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest r){
   // Only allow the packaged optimizer subframe. Never navigate the app or its bridge away.
   return r.isForMainFrame() || !"file:///android_asset/optimizer-host.html".equals(r.getUrl().toString());
  }public WebResourceResponse shouldInterceptRequest(WebView w,WebResourceRequest r){android.net.Uri u=r.getUrl();if("file".equals(u.getScheme()))return null;String h=u.getHost();if("https".equals(u.getScheme())&&h!=null&&(h.equals("enka.network")||h.equals("act-webstatic.hoyoverse.com")||h.equals("upload-os-bbs.hoyolab.com")||h.equals("act-webstatic.hoyolab.com"))&&r.getMethod().equals("GET"))return null;return new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0]));}});registerReceiver(homeReceiver,new IntentFilter(Intent.ACTION_CLOSE_SYSTEM_DIALOGS));homeReceiverRegistered=true;web.loadUrl("file:///android_asset/index.html");refresh(false);}
 void persist(){prefs.edit().putString("state:"+uid,state.toString()).apply();}
 void restoreAccount(){
  put(state,"controllerFeedback",prefs.getBoolean("controllerFeedback",true));
  String local=JSONObject.quote(prefs.getString("local:"+uid,"{}"));
  String targets=JSONObject.quote(prefs.getString("discTargets:"+uid,""));
  // Restoring and receiving must be a single JS task. Cached records can
  // trigger an immediate save, even on the first paint after a UID change.
  web.evaluateJavascript("restoreAccount("+state.toString()+","+local+","+targets+")",null);
 }
 void deliver(){
  final JSONObject source=state;
  put(source,"controllerFeedback",prefs.getBoolean("controllerFeedback",true));
  String snapshot=source.toString();
  runOnUiThread(()->{if(ready&&!isFinishing()&&source==state)web.evaluateJavascript("receive("+snapshot+")",null);});
 }
 interface Fetch{JSONObject get()throws Exception;}
 void fetch(String key,Fetch f){section(key,"loading",null,null);try{JSONObject data=f.get();section(key,"ready",data,null);if(key.equals("roster"))updatePortraits(data);if(key.equals("notes"))scheduleNotes(data);if(key.equals("events")||key.equals("banners"))scheduleCalendar(data);}catch(Exception e){String message=e instanceof Api.Failure?e.getMessage():e instanceof java.net.UnknownHostException||e instanceof java.net.SocketTimeoutException?"Connection unavailable. Saved information is still available.":"Could not load this section. Try refreshing.";section(key,"error",null,message);if(e instanceof Api.Failure){JSONObject failed=sections().optJSONObject(key);if(failed!=null)put(failed,"errorCode",((Api.Failure)e).code);persist();deliver();}}}
 void finishJob(){busy=jobs.decrementAndGet()>0;if(!busy&&reconnectPending){reconnectPending=false;runOnUiThread(()->refresh(true));}}
 void refresh(boolean force){if(suspendingForHome||isFinishing()||isDestroyed()||worker.isShutdown())return;if(busy){if(force)reconnectPending=true;return;}busy=true;jobs.incrementAndGet();put(state,"connection","syncing");deliver();final String selectedUid=uid,selectedServer=server;worker.execute(()->{try{Api api=new Api(this,selectedUid,selectedServer);JSONObject enka=sections().optJSONObject("showcase");long after=prefs.getLong("enkaAfter:"+selectedUid,0);if(selectedUid.matches("[0-9]{8,12}")&&System.currentTimeMillis()>=after){fetch("showcase",()->{JSONObject j=api.profile();prefs.edit().putLong("enkaAfter:"+selectedUid,System.currentTimeMillis()+Math.max(30,j.optInt("ttl",60))*1000L).apply();return j;});}else if(enka!=null){put(enka,"state",enka.has("data")?"ready":"waiting");}
   if(!api.cookies.isEmpty()){
    put(state,"session","checking");deliver();try{JSONObject roles=api.roles();Api.LIMITS.reconnect();fastPolicy.reconnect();put(state,"roles",roles.optJSONArray("list"));JSONArray list=roles.optJSONArray("list");boolean match=false;for(int i=0;list!=null&&i<list.length();i++){JSONObject role=list.getJSONObject(i);if(selectedUid.equals(role.optString("game_uid"))&&selectedServer.equals(role.optString("region")))match=true;}if(!match){put(state,"session","choose-account");put(state,"connection","idle");return;}put(state,"session","connected");deliver();}catch(Exception e){put(state,"session",e instanceof Api.Failure?"expired":"offline");put(state,"connection","idle");return;}
    fetch("notes",()->api.record("note",false,""));fetch("account",()->api.record("index",false,""));fetch("roster",()->api.record("avatar/basic",false,""));fetch("bangboos",()->api.record("buddy/info",false,""));
    fetch("shiyu",()->api.record("hadal_info_v2",false,"schedule_type=1"));fetch("assault",()->api.record("hadal_mem_detail_v2",true,"schedule_type=1"));fetch("annihilation",()->api.record("holo_boss_detail",true,"schedule_type=1"));fetch("lostvoid",()->api.record("abysss2_abstract",true,""));
    fetch("threshold",()->{JSONObject brief=api.record("void_front_battle_period_abstract_info",true,"schedule_type=1");JSONObject b=brief.optJSONObject("void_front_battle_abstract_info_brief");if(b==null||b.optLong("void_front_id",0)==0)return brief;return api.record("void_front_battle_period_detail",true,"schedule_type=1&void_front_id="+b.optLong("void_front_id"));});
    fetch("events",()->api.record("activity_calendar",true,""));fetch("banners",()->api.record("gacha_calendar",true,""));fetch("gacha",()->api.record("cur_gacha_detail",true,""));fetch("earnings",()->api.ledger("month_info","month="));
   }else put(state,"session","disconnected");
   put(state,"connection","idle");put(state,"syncedAt",System.currentTimeMillis());
  }finally{finishJob();nextAuto=System.currentTimeMillis()+300000;persist();deliver();}});}
 void task(String key,Fetch task){if(suspendingForHome||isFinishing()||isDestroyed()||worker.isShutdown())return;busy=true;jobs.incrementAndGet();worker.execute(()->{try{fetch(key,task);}finally{finishJob();persist();deliver();}});}
 void updatePortraits(JSONObject roster){if(assetWorker.isShutdown()||isFinishing()||isDestroyed())return;if(!portraitUpdating.compareAndSet(false,true))return;assetWorker.execute(()->{try{PortraitModelStore.update(this,roster.optJSONArray("avatar_list"));}catch(Exception ignored){}finally{portraitUpdating.set(false);}});}
 void scheduleNotes(JSONObject n){if(!prefs.getBoolean("reminders",false))return;JSONObject e=n.optJSONObject("energy");if(e!=null){JSONObject p=e.optJSONObject("progress");long restore=e.optLong("restore",0);if(restore>0&&p!=null&&p.optInt("current")<p.optInt("max"))ReminderReceiver.schedule(this,"battery","Battery Charge is full","Time to spend your Battery Charge.",System.currentTimeMillis()+restore*1000L);else ReminderReceiver.cancel(this,"battery");}JSONObject weekly=n.optJSONObject("weekly_task");if(weekly!=null&&weekly.optLong("refresh_time")>0)ReminderReceiver.schedule(this,"weekly","Weekly reset approaching","Check your remaining weekly tasks.",System.currentTimeMillis()+weekly.optLong("refresh_time")*1000L-3600000);}
 void scheduleCalendar(Object v){if(!prefs.getBoolean("reminders",false))return;if(v instanceof JSONObject){JSONObject j=(JSONObject)v;if(j.has("end_ts")){long end=j.optLong("end_ts")*1000L;String title=j.optString("name",j.has("gacha_type")?"Signal Search banner":"Event");if(end>System.currentTimeMillis()+3600000)ReminderReceiver.schedule(this,"event:"+j.optString("activity_id",j.optString("gacha_type",""))+":"+end,title+" ends soon","One hour remaining. Check the Calendar.",end-3600000);}Iterator<String> it=j.keys();while(it.hasNext())scheduleCalendar(j.opt(it.next()));}else if(v instanceof JSONArray){JSONArray a=(JSONArray)v;for(int i=0;i<a.length();i++)scheduleCalendar(a.opt(i));}}

 JSONObject lastPolled;
 String lastSerialized="";
 final Runnable observeTick=new Runnable(){public void run(){if(!active)return;if(!observing){observing=true;final long ticket=observer.ticket();observerWorker.execute(()->{JSONObject result;try{result=observer.poll(prefs.getBoolean("observer",true),ticket);}catch(Exception e){result=object("{\"phase\":\"unavailable\"}");}String input="";try{File f=new File(getFilesDir(),"controller.json");if(f.exists()&&f.length()<8192)input=new String(java.nio.file.Files.readAllBytes(f.toPath()),"UTF-8");}catch(Exception ignored){}final String controller=input;if(lastPolled!=result){lastSerialized=result.toString();lastPolled=result;}final String json=lastSerialized;final JSONObject observation=result;runOnUiThread(()->{observing=false;if(!observer.current(ticket)||!active||rendererGone)return;memory.gameVisible(observation.optBoolean("gameVisible"));if(active&&lifecycle.observe(SystemClock.elapsedRealtime(),observation.optLong("at")>0&&System.currentTimeMillis()-observation.optLong("at")<3500&&observation.has("gameVisible"),observation.optBoolean("gameVisible"),observation.optBoolean("launcherVisible"))){suspendForHome();return;}if(active&&ready&&!controller.isEmpty()&&!controller.equals(lastController)){lastController=controller;web.evaluateJavascript("receiveController("+controller+")",null);}if(active&&ready&&!json.equals(lastObservation)){lastObservation=json;discs.observe(observation.optJSONObject("automation"));web.evaluateJavascript("receiveGame("+json+")",null);}});});}handler.postDelayed(this,40);}};
 final Runnable liveTick=new Runnable(){public void run(){if(!active)return;long now=System.currentTimeMillis();if(!busy&&view.equals("Signals")&&state.optString("session").equals("connected")&&Api.LIMITS.allowed(now)&&now-lastHistoryCheck>120000){lastHistoryCheck=now;new Bridge().pulls();}if(!busy&&state.optString("session").equals("connected")&&Api.LIMITS.allowed(now)&&fastPolicy.allowed(now)&&now-lastRequest>=5000){
  String key=!selectedAgent.isEmpty()?"agent:"+selectedAgent:view.equals("Signals")?"gacha":view.equals("Challenges")?selectedChallenge:view.equals("Agents")?"roster":view.equals("Guide")?"account":view.equals("Calendar")?"events":view.equals("Earnings")?"earnings":"notes";
  if(!fastPolicy.ready(key,now))key="notes";
  if(fastPolicy.ready(key,now)){final String target=key;final String account=uid,region=server;lastRequest=now;busy=true;jobs.incrementAndGet();worker.execute(()->{try{Api api=new Api(MainActivity.this,account,region);JSONObject value;
   if(target.startsWith("agent:"))value=api.record("avatar/info",false,"id_list%5B%5D="+target.substring(6));
   else if(target.equals("account"))value=api.record("index",false,"");
   else if(target.equals("events"))value=api.record("activity_calendar",true,"");
   else if(target.equals("earnings")){JSONObject previous=sections().optJSONObject("earnings");JSONObject ledger=previous==null?null:previous.optJSONObject("data");value=api.ledger("month_info","month="+Api.encode(ledger==null?"":ledger.optString("data_month")));}
   else if(target.equals("gacha"))value=api.record("cur_gacha_detail",true,"");
   else if(target.equals("roster"))value=api.record("avatar/basic",false,"");
   else if(target.equals("shiyu"))value=api.record("hadal_info_v2",false,"schedule_type=1");
   else if(target.equals("assault"))value=api.record("hadal_mem_detail_v2",true,"schedule_type=1");
   else if(target.equals("annihilation"))value=api.record("holo_boss_detail",true,"schedule_type=1");
   else if(target.equals("lostvoid"))value=api.record("abysss2_abstract",true,"");
   else if(target.equals("threshold")){JSONObject brief=api.record("void_front_battle_period_abstract_info",true,"schedule_type=1");JSONObject b=brief.optJSONObject("void_front_battle_abstract_info_brief");value=b==null||b.optLong("void_front_id")==0?brief:api.record("void_front_battle_period_detail",true,"schedule_type=1&void_front_id="+b.optLong("void_front_id"));}
   else value=api.record("note",false,"");
   fastPolicy.success(target,System.currentTimeMillis(),target.equals("roster")?30000:5000);section(target,"ready",value,null);if(target.equals("notes"))scheduleNotes(value);if(target.equals("roster"))updatePortraits(value);
  }catch(Exception e){Api.Failure f=e instanceof Api.Failure?(Api.Failure)e:null;fastPolicy.failure(System.currentTimeMillis(),f==null||Api.authFailure(f.code)?0:f.code,f==null?0:f.retryAfter);section(target,"error",null,f==null?"Connection unavailable. Automatic retry will slow down.":f.getMessage());if(f!=null){JSONObject failed=sections().optJSONObject(target);if(failed!=null)put(failed,"errorCode",f.code);persist();deliver();}}
  finally{finishJob();}});}
 }handler.postDelayed(this,500);}};

 final Runnable auto=new Runnable(){public void run(){if(!active)return;if(System.currentTimeMillis()>=nextAuto&&!busy)refresh(false);handler.postDelayed(this,30000);}};
 @Override protected void onResume(){super.onResume();if(rendererGone){recreate();return;}handler.removeCallbacks(allowAnotherSwitch);switchingScreens=false;observer.resume();memory.resume();web.onResume();suspendingForHome=false;lifecycle.resume();active=true;handler.post(auto);handler.post(liveTick);handler.post(observeTick);if(prefs.getBoolean("loginChanged",false)){Api.LIMITS.reconnect();fastPolicy.reconnect();prefs.edit().putBoolean("loginChanged",false).apply();refresh(true);}}
 @Override protected void onPause(){gearRefresh.paused();active=false;handler.removeCallbacks(allowAnotherSwitch);discs.paused();stopAutomationForSwitch();observer.stop();memory.pause();
  if(!rendererGone){
   if(ready)web.evaluateJavascript("if(typeof releaseSecondScreenApps==='function')releaseSecondScreenApps()",null);
   web.onPause();
  }
  handler.removeCallbacks(liveTick);handler.removeCallbacks(observeTick);handler.removeCallbacks(auto);joyY=0;handler.removeCallbacks(scroll);super.onPause();}
 @Override public void onTrimMemory(int level){super.onTrimMemory(level);if(memory!=null)memory.trim(level);}
 @Override public void onLowMemory(){super.onLowMemory();if(memory!=null)memory.trim(-1);}
 @Override protected void onDestroy(){if(homeReceiverRegistered){unregisterReceiver(homeReceiver);homeReceiverRegistered=false;}handler.removeCallbacksAndMessages(null);observer.stop();memory.close();observerWorker.shutdownNow();assetWorker.shutdownNow();worker.shutdownNow();if(!rendererGone)web.destroy();super.onDestroy();}
 final BroadcastReceiver homeReceiver=new BroadcastReceiver(){@Override public void onReceive(Context context,Intent intent){if(Intent.ACTION_CLOSE_SYSTEM_DIALOGS.equals(intent.getAction())&&CompanionLifecycle.isHomeReason(intent.getStringExtra("reason")))suspendForHome();}};
 void suspendForHome(){if(suspendingForHome||isFinishing()||isDestroyed())return;suspendingForHome=true;gearRefresh.paused();active=false;joyY=0;reconnectPending=false;handler.removeCallbacksAndMessages(null);observer.cancelFocus();observer.stop();memory.stop();moveTaskToBack(true);}
 void stopAutomationForSwitch(){try{if(DailyRunLink.busy(getFilesDir()))DailyRunLink.request(getFilesDir(),"stop",uid,"{}");}catch(Exception ignored){}}
 void leaveSecondScreen(){stopAutomationForSwitch();suspendForHome();}
 void openSecondScreen(String pkg){
  if(!active||switchingScreens||isFinishing()||isDestroyed())return;
  if(!SecondScreenApps.allowed(this,pkg)){android.widget.Toast.makeText(this,"App Is Not Available",android.widget.Toast.LENGTH_SHORT).show();return;}
  switchingScreens=true;
  try{
   stopAutomationForSwitch();
   int display=SecondScreenApps.launch(this,pkg);
   memory.handoff("com.google.android.youtube".equals(pkg));
   observer.handoff(display,pkg,observerWorker);
   // If an app declined to open, restore this still-visible activity.
   handler.postDelayed(allowAnotherSwitch,1800);
  }catch(Exception e){
   switchingScreens=false;
   android.widget.Toast.makeText(this,"Could Not Open App On This Screen",android.widget.Toast.LENGTH_SHORT).show();
  }
 }
 @Override public void onBackPressed(){if(ready)web.evaluateJavascript("goBack()",null);else leaveSecondScreen();}
 public class Bridge {
  @JavascriptInterface public void leaveSecondScreen(){runOnUiThread(()->MainActivity.this.leaveSecondScreen());}
  @JavascriptInterface public boolean youtubeAvailable(){
   try{return SecondScreenApps.allowed(MainActivity.this,"com.google.android.youtube");}catch(Exception ignored){return false;}
  }
  @JavascriptInterface public void secondScreen(String pkg){runOnUiThread(()->openSecondScreen(pkg));}
  @JavascriptInterface public void secondScreenApps(){if(assetWorker.isShutdown())return;assetWorker.execute(()->{JSONObject result=new JSONObject();try{result.put("apps",SecondScreenApps.list(MainActivity.this));}catch(Exception e){put(result,"error","Could Not Read Apps");}String value=result.toString();runOnUiThread(()->{if(ready&&!isFinishing())web.evaluateJavascript("receiveSecondScreenApps("+value+")",null);});});}

  @JavascriptInterface public void discAction(String action){runOnUiThread(()->discs.action(action));}
  @JavascriptInterface public void daily(String action,String options){runOnUiThread(()->{
   try{
    if("discs".equals(action))return; // DiscLink owns account, export and scan checks.
    if(DailyRunLink.starts(action)){
     if(!active||!ready||switchingScreens||rendererGone)return;
     if(!prefs.getBoolean("observer",true)||!"connected".equals(state.optString("session"))){
      web.evaluateJavascript("toast('Connect Your Account And Enable Game Detection First')",null);return;
     }
     if(DailyRunLink.busy(getFilesDir())){
      web.evaluateJavascript("toast('Wait For The Current Task To Finish')",null);return;
     }
    }
    String requestId=DailyRunLink.request(getFilesDir(),action,uid,options);
    if("arcade".equals(action))handler.postDelayed(()->{
     if(!active||!ready||rendererGone)return;
     try{
      if(!DailyRunLink.current(getFilesDir(),requestId,action))return;
      if(requestId.equals(DailyRunLink.status(getFilesDir()).optString("id")))return;
     }catch(Exception ignored){}
     web.evaluateJavascript("toast('Snake Duel Did Not Start · Check Game Detection')",null);
    },12000);
   }catch(Exception e){
    if(active&&ready&&!rendererGone){
     android.util.Log.w("EriduRoutine",action+" failed: "+e.getClass().getSimpleName()+" at "+(e.getStackTrace().length==0?"unknown":e.getStackTrace()[0].toString()));
     String reason="Could Not Start The Routine";
     if("arcade".equals(action)){
      reason="Could Not Start Snake Duel";
      if("Choose 1, 5 Or 10 Rounds".equals(e.getMessage()))reason=e.getMessage();
      else if(e instanceof java.io.IOException)reason="Snake Duel Request Could Not Be Saved";
      else if(e instanceof org.json.JSONException)reason="Check Snake Duel Round Selection";
     }
     web.evaluateJavascript("toast("+JSONObject.quote(reason)+")",null);
    }
   }
  });}
  @JavascriptInterface public void feedback(boolean shown){runOnUiThread(()->{prefs.edit().putBoolean("controllerFeedback",shown).apply();put(state,"controllerFeedback",shown);deliver();});}
  @JavascriptInterface public void creator(){runOnUiThread(()->{try{startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://github.com/gbppimentel-dev")));}catch(ActivityNotFoundException ignored){android.widget.Toast.makeText(MainActivity.this,"No Browser Available",android.widget.Toast.LENGTH_SHORT).show();}});}
  @JavascriptInterface public void signals(){runOnUiThread(()->{if(busy)return;task("gacha",()->new Api(MainActivity.this,uid,server).record("cur_gacha_detail",true,""));});}
  @JavascriptInterface public void retry(String key){runOnUiThread(()->{if(busy)return;if(key.equals("gacha")||key.startsWith("pulls:")){if(key.startsWith("pulls:")){pulls();return;}signals();return;}MainActivity.this.refresh(true);});}
  @JavascriptInterface public void observing(boolean enabled){prefs.edit().putBoolean("observer",enabled).apply();if(!enabled){stopAutomationForSwitch();observer.disabled();}}
  @JavascriptInterface public void context(String t,String a,String c){runOnUiThread(()->{view=t;selectedAgent=a.matches("[0-9]{4,6}")?a:"";selectedChallenge=Arrays.asList("shiyu","assault","annihilation","lostvoid","threshold").contains(c)?c:"shiyu";});}
  @JavascriptInterface public void refresh(){runOnUiThread(()->MainActivity.this.refresh(true));}
  @JavascriptInterface public void login(){runOnUiThread(()->startActivity(new Intent(MainActivity.this,LoginActivity.class)));}
  @JavascriptInterface public void account(String u,String s){if(!u.matches("[0-9]{8,12}")||!Arrays.asList("prod_gf_jp","prod_gf_us","prod_gf_eu","prod_gf_sg").contains(s))return;runOnUiThread(()->{if(busy)return;if(!u.equals(uid)||!s.equals(server))stopAutomationForSwitch();uid=u;server=s;state=object(prefs.getString("state:"+u,"{}"));put(state,"uid",u);put(state,"server",s);put(state,"session","checking");prefs.edit().putString("uid",u).putString("server",s).apply();restoreAccount();MainActivity.this.refresh(true);});}
  @JavascriptInterface public boolean save(String value,String account,String targets){
   if(account==null||!account.equals(uid)||value==null||targets==null||value.length()>=1000000||targets.length()>=1000000)return false;
   if(value.isEmpty()&&targets.isEmpty())return false;
   SharedPreferences.Editor edit=prefs.edit();
   if(!value.isEmpty())edit.putString("local:"+account,value);
   if(targets.isEmpty())edit.remove("discTargets:"+account);
   else edit.putString("discTargets:"+account,targets);
   edit.apply();
   return true;
  }
  @JavascriptInterface public void refreshGear(String id,String requestId){runOnUiThread(()->gearRefresh.request(id,requestId));}
  @JavascriptInterface public void agent(String id){if(!id.matches("[0-9]{4,6}"))return;runOnUiThread(()->task("agent:"+id,()->new Api(MainActivity.this,uid,server).record("avatar/info",false,"id_list%5B%5D="+id)));}
  @JavascriptInterface public void guide(String id){if(!id.matches("[0-9]{4,6}"))return;runOnUiThread(()->task("guide:"+id,()->new Api(MainActivity.this,uid,server).guide(id)));}
  @JavascriptInterface public void previous(String mode){final String path=mode.equals("shiyu")?"hadal_info_v2":mode.equals("assault")?"hadal_mem_detail_v2":mode.equals("annihilation")?"holo_boss_detail":"";if(path.isEmpty())return;runOnUiThread(()->task(mode+":previous",()->new Api(MainActivity.this,uid,server).record(path,!mode.equals("shiyu"),"schedule_type=2")));}
  @JavascriptInterface public void month(String month){if(!month.matches("[0-9-]{4,8}"))return;runOnUiThread(()->task("earnings",()->new Api(MainActivity.this,uid,server).ledger("month_info","month="+Api.encode(month))));}
  @JavascriptInterface public void incomeDetail(String month,String type,int page){if(!month.matches("[0-9-]{4,8}")||!Arrays.asList("PolychromesData","MatserTapeData","BooponsData").contains(type)||page<1||page>500)return;runOnUiThread(()->task("incomeDetail",()->new Api(MainActivity.this,uid,server).ledger("month_detail","month="+Api.encode(month)+"&type="+type+"&current_page="+page+"&page_size=20")));}
  @JavascriptInterface public void pulls(){runOnUiThread(()->{if(busy)return;busy=true;jobs.incrementAndGet();worker.execute(()->{try{Api api=new Api(MainActivity.this,uid,server);for(String type:new String[]{"GACHA_TYPE_PERMANENT","GACHA_TYPE_CHARACTER_UP","GACHA_TYPE_WEAPON_UP","GACHA_TYPE_BANGBOO","GACHA_TYPE_CHARACTER_RETURN","GACHA_TYPE_WEAPON_RETURN"}){final String t=type;fetch("pulls:"+t,()->{JSONObject old=sections().optJSONObject("pulls:"+t);JSONObject previous=old==null?null:old.optJSONObject("data");JSONArray saved=previous==null?new JSONArray():previous.optJSONArray("gacha_item_list");LinkedHashMap<String,JSONObject> all=new LinkedHashMap<>();if(saved!=null)for(int i=0;i<saved.length();i++){JSONObject item=saved.getJSONObject(i);all.put(item.optString("id",item.optString("gacha_id",item.toString())),item);}String end="0";boolean more=false;for(int page=0;page<50;page++){JSONObject data=api.record("gacha_record",true,"gacha_type="+t+"&end_id="+end);JSONArray items=data.optJSONArray("gacha_item_list");if(items==null||items.length()==0){more=false;break;}boolean found=false;String next=end;for(int i=0;i<items.length();i++){JSONObject item=items.getJSONObject(i);String id=item.optString("id",item.optString("gacha_id",item.toString()));if(all.containsKey(id))found=true;all.put(id,item);next=id;}if(found||next.equals(end)){more=false;break;}end=next;more=true;}JSONArray out=new JSONArray();for(JSONObject item:all.values())out.put(item);return new JSONObject().put("gacha_item_list",out).put("truncated",more).put("coverage","Available HoYoLAB history; older missing pulls cannot be reconstructed.");});}}finally{finishJob();persist();deliver();}});});}
  @JavascriptInterface public void reminders(boolean enabled){if(enabled)runOnUiThread(()->{android.app.NotificationManager manager=(android.app.NotificationManager)getSystemService(NOTIFICATION_SERVICE);manager.createNotificationChannel(new android.app.NotificationChannel("eridu","New Eridu reminders",android.app.NotificationManager.IMPORTANCE_DEFAULT));if(android.os.Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=android.content.pm.PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},7);});prefs.edit().putBoolean("reminders",enabled).apply();put(state,"reminders",enabled);if(!enabled)ReminderReceiver.cancelAll(MainActivity.this);else{JSONObject n=sections().optJSONObject("notes");if(n!=null&&n.optJSONObject("data")!=null)scheduleNotes(n.optJSONObject("data"));for(String k:new String[]{"events","banners"}){JSONObject s=sections().optJSONObject(k);if(s!=null)scheduleCalendar(s.opt("data"));}}persist();deliver();}
  @JavascriptInterface public void disconnect(){runOnUiThread(()->{if(busy)return;stopAutomationForSwitch();Vault.clear(MainActivity.this);CookieManager.getInstance().removeAllCookies(null);CookieManager.getInstance().flush();ReminderReceiver.cancelAll(MainActivity.this);JSONObject publicState=sections().optJSONObject("showcase");state=new JSONObject();if(publicState!=null)put(sections(),"showcase",publicState);put(state,"uid",uid);put(state,"server",server);put(state,"session","disconnected");prefs.edit().putBoolean("reminders",false).apply();persist();deliver();MainActivity.this.refresh(false);});}
  @JavascriptInterface public void openTools(){runOnUiThread(()->startActivity(new Intent(MainActivity.this,LoginActivity.class).putExtra("tools",true)));}
 }
 Runnable scroll=new Runnable(){public void run(){if(active&&Math.abs(joyY)>.01){web.evaluateJavascript("scrollController("+(joyY*12)+")",null);handler.postDelayed(this,33);}}};
 @Override public boolean dispatchGenericMotionEvent(MotionEvent e){if((e.getSource()&InputDevice.SOURCE_JOYSTICK)==InputDevice.SOURCE_JOYSTICK){float y=e.getAxisValue(MotionEvent.AXIS_Y);joyY=Math.abs(y)>.2f?Math.signum(y)*(Math.abs(y)-.2f)/.8f:0;handler.removeCallbacks(scroll);if(joyY!=0)handler.post(scroll);return true;}return super.dispatchGenericMotionEvent(e);}
 @Override public void onWindowFocusChanged(boolean focus){super.onWindowFocusChanged(focus);if(!focus){joyY=0;handler.removeCallbacks(scroll);}}
 @Override public boolean dispatchKeyEvent(KeyEvent e){String js=null;int k=e.getKeyCode();if(k==102||k==103)js="cycleTab("+(k==103?1:-1)+")";else if(k==97||k==4)js="goBack()";else if(k==99)js="refreshNow()";else if(k==96)js="activateSelected()";else if(k>=19&&k<=22)js="moveSelection("+(k==19||k==21?-1:1)+")";if(js!=null){if(e.getAction()==0&&(e.getRepeatCount()==0||k>=19&&k<=22))web.evaluateJavascript(js,null);return true;}return super.dispatchKeyEvent(e);}
}
