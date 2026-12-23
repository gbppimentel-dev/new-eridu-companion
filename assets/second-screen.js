/* Session-only lower-display handoff. Cocoon's configured pairing is unchanged. */
let secondScreenApps=[],secondScreenMode='',secondScreenError='',secondScreenPending=false;
const screenGlyph={youtube:'<svg viewBox="0 0 28 22" aria-hidden="true"><rect x="1" y="2" width="26" height="18" rx="5" fill="#ef4848"/><path d="m11 7 8 4-8 4z" fill="white"/></svg>',apps:'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" aria-hidden="true"><rect x="3" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="3" width="7" height="7" rx="1.5"/><rect x="3" y="14" width="7" height="7" rx="1.5"/><rect x="14" y="14" width="7" height="7" rx="1.5"/></svg>',leave:'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" aria-hidden="true"><path d="M10 4H4v16h6m4-13 5 5-5 5m-6-5h13"/></svg>'};
function screenChoice(icon,title,detail,action,disabled=false){return `<button class="screen-choice" onclick="${action}" ${disabled?'disabled':''}><span class="screen-choice-icon">${icon}</span><span><b>${esc(title)}</b><small>${esc(detail)}</small></span><span class="screen-choice-arrow">›</span></button>`;}

// Release both the data URLs and the image elements before a screen handoff.
// A request already in flight can serve a quick reopen. It holds no icons here.
function clearSecondScreenPicker(){
 if(!secondScreenMode)return;
 secondScreenMode='';
 secondScreenApps=[];
 secondScreenError='';
 const list=$('#screen-app-list');
 if(list)list.innerHTML='';
 $('#modal-body').innerHTML='';
 $('#modal').classList?.remove('screen-dialog');
}
function releaseSecondScreenApps(){
 if(!secondScreenMode)return;
 if($('#modal').open)closeModal();
 else clearSecondScreenPicker();
}
document.addEventListener?.('visibilitychange',()=>{if(document.hidden)releaseSecondScreenApps();});
$('#modal').addEventListener?.('close',()=>{if(!$('#modal').open)clearSecondScreenPicker();});

function showSecondScreen(){
 if(document.hidden)return;
 modalAgent=null;
 modal('Second Screen','');
 secondScreenMode='menu';
 $('#modal').classList?.add('screen-dialog');
 const youtube=typeof window.Eridu?.youtubeAvailable!=='function'||Eridu.youtubeAvailable();
 $('#modal-body').innerHTML=`<div class="screen-sheet"><p class="screen-intro">ZZZ Stays Open. Choose What Goes Beside It.</p><div class="screen-choices">${screenChoice(screenGlyph.youtube,'YouTube',youtube?'ZZZ Regains Focus After 4s Idle':'Not Installed',"openSecondScreenApp('com.google.android.youtube')",!youtube)}${screenChoice(screenGlyph.apps,'Choose App','Your Installed Apps','showSecondScreenApps()')}${screenChoice(screenGlyph.leave,'Leave Companion','Return To The Previous App',"leaveSecondScreen()")}</div><p class="screen-session-note">Your Usual Pairing Returns Next Launch.</p></div>`;
}
function showSecondScreenApps(){
 if(document.hidden||secondScreenMode==='apps')return;
 modal('Choose App',`<div class="screen-app-sheet"><input id="screen-app-search" class="screen-app-search" type="search" placeholder="Search Apps" aria-label="Search Apps" autocomplete="off" oninput="renderSecondScreenAppList()"><div id="screen-app-list" class="screen-app-list"></div></div>`);
 secondScreenMode='apps';
 $('#modal').classList?.add('screen-dialog');
 if(!secondScreenPending){
  secondScreenPending=true;
  if(!native('secondScreenApps'))receiveSecondScreenApps({error:'Could Not Read Apps'});
 }
 renderSecondScreenAppList();
}
function receiveSecondScreenApps(value){
 if(!secondScreenPending)return;
 secondScreenPending=false;
 if(document.hidden||!$('#modal').open||secondScreenMode!=='apps')return;
 secondScreenError=value?.error||'';
 secondScreenApps=arr(value?.apps).filter(a=>typeof a?.id==='string'&&/^[A-Za-z][A-Za-z0-9_]*(\.[A-Za-z0-9_]+)+$/.test(a.id)&&typeof a.name==='string');
 renderSecondScreenAppList();
}
function renderSecondScreenAppList(){
 const list=$('#screen-app-list');
 if(!list||secondScreenMode!=='apps')return;
 const query=String($('#screen-app-search')?.value||'').trim().toLocaleLowerCase();
 const apps=secondScreenApps.filter(a=>a.name.toLocaleLowerCase().includes(query));
 list.innerHTML=secondScreenError?`<p class="screen-app-empty">${esc(secondScreenError)}</p>`
  :secondScreenPending?'<p class="screen-app-empty">Loading Apps…</p>'
  :!apps.length?'<p class="screen-app-empty">No Apps Found</p>'
  :apps.map(a=>`<button class="screen-app" onclick="openSecondScreenApp(${js(a.id)})">${/^data:image\/png;base64,[A-Za-z0-9+/=]+$/.test(a.icon||'')?`<img loading="lazy" decoding="async" src="${a.icon}" alt="" draggable="false">`:`<span class="screen-app-placeholder">${screenGlyph.apps}</span>`}<span>${esc(a.name)}</span><small>Open ›</small></button>`).join('');
}
function leaveSecondScreen(){
 if(secondScreenMode!=='menu'||!$('#modal').open)return;
 closeModal();
 native('leaveSecondScreen');
}
function openSecondScreenApp(id){
 if(document.hidden||!$('#modal').open||!secondScreenMode)return;
 if(secondScreenMode==='menu'?id!=='com.google.android.youtube':!secondScreenApps.some(a=>a.id===id))return;
 closeModal();
 native('secondScreen',id);
}
const beforeScreenBack=goBack;goBack=function(){if($('#modal').open&&secondScreenMode==='apps'){showSecondScreen();return;}beforeScreenBack();};
