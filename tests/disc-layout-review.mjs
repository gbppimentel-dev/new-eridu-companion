// Run against the project's isolated Chrome profile and synthetic state only.
import fs from 'node:fs/promises';
import path from 'node:path';
import {pathToFileURL} from 'node:url';
import assert from 'node:assert/strict';
const url='http://127.0.0.1:'+Number(process.env.ZZZ_REVIEW_PORT||9230);
const pages=await (await fetch(url+'/json/list')).json();
const page=pages.find(x=>x.type==='page');
const ws=new WebSocket(page.webSocketDebuggerUrl);
await new Promise((r,j)=>{ws.onopen=r;ws.onerror=j;});
let seq=0;
const pending=new Map(),errors=[];
ws.onmessage=e=>{
 const m=JSON.parse(e.data);
 if(m.method==='Runtime.exceptionThrown')errors.push(m.params.exceptionDetails.text);
 if(!pending.has(m.id))return;
 const p=pending.get(m.id);pending.delete(m.id);
 if(m.error)p.reject(Error(JSON.stringify(m.error)));
 else p.resolve(m.result);
};
function call(method,params={}){
 return new Promise((resolve,reject)=>{
  const id=++seq;pending.set(id,{resolve,reject});ws.send(JSON.stringify({id,method,params}));
 });
}
async function run(expression){
 const response=await call('Runtime.evaluate',{expression,returnByValue:true,awaitPromise:true});
 if(response.exceptionDetails)throw Error(JSON.stringify(response.exceptionDetails));
 return response.result.value;
}
await call('Page.enable');
await call('Runtime.enable');
await call('Emulation.setDeviceMetricsOverride',{width:538,height:468,deviceScaleFactor:1,mobile:false});
await call('Page.navigate',{url:pathToFileURL(path.resolve('assets/index.html')).href});
await new Promise(r=>setTimeout(r,500));
const state=JSON.parse(await fs.readFile('tests/fixtures/demo-state.json','utf8'));
state.session='connected';
state.connection='idle';
const dir='build/disc-review';
await fs.mkdir(dir,{recursive:true});
await run(`window.actions=[];window.Eridu={save(){},discAction(action){actions.push(action)}};receive(${JSON.stringify(state)});receiveGame({phase:'exploring',context:{uid:state.uid,uidConfirmed:true}});setTab('Agents');`);
async function shot(name,expression){
 await run(expression);
 await run(`Promise.all([document.fonts.ready,...[...document.images].filter(i=>i.src.startsWith('file:')).map(i=>{i.loading='eager';return i.decode().catch(()=>{})})])`);
 const m=await run(`(()=>{
 const dialog=$('#modal').open,el=dialog?$('#modal-body'):$('#content'),rect=el.getBoundingClientRect();
 return {
  horizontal:document.documentElement.scrollWidth>innerWidth||el.scrollWidth>el.clientWidth,
  footer:$('footer').getBoundingClientRect().bottom,
  scroll:el.scrollHeight-el.clientHeight,
  missing:[...document.images].filter(i=>i.src.startsWith('file:')&&!i.naturalWidth).map(i=>i.src),
  clipped:[...el.querySelectorAll('button')].filter(e=>e.getClientRects().length&&!e.closest('.opt-scroll')).filter(e=>{const r=e.getBoundingClientRect();return r.bottom>rect.bottom+1||r.top<rect.top-1||r.left<rect.left-1||r.right>rect.right+1}).map(e=>e.innerText),
  overflow:[...el.querySelectorAll('.opt-option,.opt-tool,.opt-set,.opt-filter,.opt-goal')].filter(b=>b.scrollHeight>b.clientHeight+1||b.scrollWidth>b.clientWidth+1).map(b=>b.innerText),
  broken:/undefined|NaN/.test(el.innerText)
 };
 })()`);
 const capture=await call('Page.captureScreenshot',{format:'png'});
 await fs.writeFile(dir+'/'+name+'.png',Buffer.from(capture.data,'base64'));
 assert(!m.horizontal&&m.footer<=469&&m.scroll<=1&&!m.broken&&!m.missing.length&&!m.clipped.length,name+' '+JSON.stringify(m));
 assert.deepEqual(m.overflow,[],name+' overflowing buttons');
 console.log(name,'fits');
}
async function checkAgentTiles(scope) {
 const ok=await run(`(()=>{
  const cards=$$(${JSON.stringify(scope+' .agent-icon-button')});
  return cards.length>0 && cards.every(card=>{
   const face=card.querySelector('.agent-icon-crop'),name=card.querySelector('.agent-icon-name'),meta=card.querySelector('.agent-icon-meta');
   const portrait=face?.querySelector('.agent-face-icon');
   return face && face.clientWidth>face.clientHeight && face.clientWidth/face.clientHeight<1.2
    && face.clientHeight>=56 && getComputedStyle(face).clipPath.startsWith('polygon(')
    && portrait?.getAttribute('src').startsWith('official/') && getComputedStyle(portrait).objectFit==='cover'
    && name?.innerText.trim() && meta?.innerText.trim() && name.getBoundingClientRect().bottom<=meta.getBoundingClientRect().top+1
    && meta.scrollWidth<=card.clientWidth+1 && meta.getBoundingClientRect().bottom<=card.getBoundingClientRect().bottom+1;
  }) && cards.some(c=>c.querySelector('.agent-icon-name').innerText==='Rina'
    && c.querySelector('.agent-icon-meta').innerText.includes('Lv. 60 · M0')
    && c.querySelector('.agent-icon-face .ui-icon') && c.querySelector('.agent-icon-face .rank-art') && c.querySelector('.agent-icon-meta .ui-icon'));
 })()`);
 assert(ok,scope+' should show slanted portraits with legible names, level, Mindscape, element, rank and specialty');
}
await run('document.fonts.ready.then(()=>true)');
await checkAgentTiles('#agent-results');
const rosterIcon=await run(`$$('.agent-icon-button').find(el=>el.innerText.includes('Claret')).querySelector('.agent-face-icon').src`);
await run("openAgent('1611')");
assert.equal(await run("$('.agent-head .agent-face-icon').src"),rosterIcon,'Details use the same in-game profile icon');
await run('closeModal()');
await shot('idle',`$('.page-head .segments button:last-child').click();discUpdate({phase:'idle',discs:[]})`);
assert.deepEqual(await run('actions'),['refresh']);
await shot('running',`$('#disc-content .primary').click();window.progress={running:true,phase:'running',action:'discs',message:'Reading the current disc and checking substats',step:'Reading Drive Discs',elapsed:154000,input:'RIGHT',inputAt:Date.now(),scanned:147,failed:1,skipped:2,total:513,at:Date.now()};discUpdate(progress);receiveGame({...gameObservation,automation:progress});discUpdate({...progress,scanned:148})`);
assert(await run(`$('#daily-active').hidden && $('#disc-content').innerText.includes('Stop Scan')`));
await shot('other-tab',`setTab('Today')`);
assert(await run(`!$('#daily-active').hidden && $('#daily-active').innerText.includes('Disc Scanner')`));
await shot('stopped',`$('#daily-active .daily-action').click();receiveGame({...gameObservation,automation:{}});setTab('Agents');discUpdate({phase:'stopped',message:'Scan stopped. Return to the city and start another scan.'});`);
assert.deepEqual(await run('actions'),['refresh','scan','stop']);
await shot('partial',`window.rows=Array.from({length:150},(_,i)=>({set:['Notes From the Chained','Shining Aria','Woodpecker Electro','Feathered Fate'][i%4],slot:1+i%6,level:12,rarity:i%2?'A':'S',main:['HP','ATK','DEF','Anomaly Proficiency','Electric DMG Bonus','Anomaly Mastery'][i%6],locked:i%2,location:i%2?'Koleda':'',subs:[{key:'CRIT Rate',value:4.8},{key:'CRIT DMG',value:9.6},{key:'Anomaly Proficiency',value:18},{key:'ATK%',value:6}]}));window.partial={phase:'partial',complete:false,updated:Date.now(),scanned:rows.length,discs:rows,skipped:1,failed:2,issues:['Disc #15 · Main stat unreadable','Disc #19 · Unrecognized set']};discUpdate(partial)`);
await shot('issues',`$('.disc-review-tools button:last-child').click()`);
await shot('compiler',`$('.with-compiler button:nth-child(2)').click()`);
assert(await run(`$('#compiler-sheet').scrollHeight<=$('#compiler-sheet').clientHeight+1`));
await shot('export',`closeModal();$('.disc-actions button:first-child').click()`);
await run(`$('.disc-transfer .primary').click()`);
assert.deepEqual(await run('actions'),['refresh','scan','stop','export']);
await shot('retained',`discUpdate({...partial,phase:'attention',message:'Controller mode was unavailable. Return to the city and retry.'})`);
await shot('complete',`discUpdate({...partial,complete:true,phase:'complete',failed:0,issues:[]})`);
await shot('busy',`receiveGame({...gameObservation,automation:{action:'daily',running:true,at:Date.now(),step:'Daily Errands'}})`);
assert(await run(`$('#disc-content .daily-action').disabled`));
await shot('busy-idle',`discUpdate({phase:'idle',discs:[]})`);
await shot('busy-stale',`discUpdate({...partial,phase:'stopped',message:'Return to the city to begin scanning again.'})`);
await shot('empty',`receiveGame({...gameObservation,automation:{}});discUpdate({phase:'complete',discs:[],complete:true})`);
assert(await run(`$$('#disc-content .disc-actions button').every(b=>b.disabled)`),'Empty scans cannot export or optimize');
await run(`discUpdate(partial);scrollController(100)`);
assert(await run(`$('.disc-records').scrollTop>0`),'Controller can scroll the saved inventory');
await run('render()');
assert(await run(`$('.disc-records').scrollTop>0`),'Account sync preserves inventory position');
await run(`discUpdate({...partial,run:'large',discs:Array(20).fill(rows).flat(),scanned:3000})`);
assert.equal(await run(`$$('.disc-record').length`),64,'Large inventories render in batches');
await run(`$('.disc-records').scrollTop=$('.disc-records').scrollHeight;new Promise(r=>requestAnimationFrame(()=>requestAnimationFrame(r)))`);
assert.equal(await run(`$$('.disc-record').length`),128,'Scrolling adds the next batch without altering export counts');
assert.equal(await run('discScan.discs.length'),3000,'Export has the full snapshot');
// Synthetic view states keep layout testing independent of calculation timings.
await run(`discUpdate(partial);
window.optSample={
 agentId:'1611',agentName:'Claret',mode:'quick',gearText:'Level 60 · Practiced Perfection · W-Engine Level 60 · 129 of 150 Discs',
 objective:'crit_',objectives:[
 {key:'atk',label:'ATK',group:'Stats'},{key:'crit_',label:'CRIT Rate',group:'Stats'},
 {key:'crit_dmg_',label:'CRIT DMG',group:'Stats'},{key:'hp',label:'HP',group:'Stats'},
 {key:'skill1',experimental:true,label:'Enhanced Attack · Final Slash (Charged)',group:'Basic Attack'},
 {key:'skill2',label:'Follow-Up Attack',group:'Basic Attack'},{key:'ult',label:'Ultimate',group:'Ultimate'}],
 available:129,protection:'known',protectedCount:6,excludeLocked:false,excludeTrash:true,levelMin:1,
 minimum:{},main:{},mates:[],sets:[],results:[],baseline:{score:45.6,stats:{ATK:2500,'CRIT Rate':45.6,'CRIT DMG':142,HP:8100,DEF:471,PEN:19,'PEN Ratio':24,'Energy Regen':40}}
};
window.optimizerState=()=>optSample;
window.optimizerAction=(key,value)=>{if(key==='run')optSample.running=true;else if(key==='stop')optSample.running=false;else optSample[key]=value};`);
await shot('optimizer',`$('.disc-actions .primary').click()`);
assert.equal(await run("$('.opt-hero .opt-sprite').src"),rosterIcon,'The optimizer uses the same profile icon');
assert(await run(`$('#modal').open&&$('#optimizer').innerText.includes('Find Builds')`));
await shot('opt-agents',`$('.opt-hero').click()`);
await checkAgentTiles('.opt-roster');
await shot('opt-library',`$('.opt-roster-tools .segments button:last-child').click()`);
await checkAgentTiles('.opt-roster');
assert(await run(`$$('.opt-roster .agent-face-icon').length>=62 && $$('.opt-roster .agent-face-icon').every(e=>e.getBoundingClientRect().bottom<=e.parentElement.getBoundingClientRect().bottom+1)`),'Agent portraits fit their icon buttons');
await shot('opt-team',`optimizerBack();$('.opt-squad').click();$('.opt-roster button').click()`);
await checkAgentTiles('.opt-roster');
assert(await run(`!$('.opt-roster [aria-label="Claret"]')`),'The active agent cannot be picked as a teammate');
await shot('opt-objectives',`optimizerBack();$('.opt-goal').click()`);
await shot('opt-suggested',`Object.assign(optSample,{
 defaultObjective:'BasicAttackBloodbloomOathStarforging_2',
 objective:'UltimateBloodbloomOathTrialAfterTrial_0',
 objectives:optSample.objectives.concat([
 {key:'BasicAttackBloodbloomOathStarforging_2',group:'Basic',label:'Basic Attack Bloodbloom Oath Starforging · Hit 3',experimental:true},
 {key:'UltimateBloodbloomOathTrialAfterTrial_0',group:'Chain',label:'Ultimate Bloodbloom Oath Trial After Trial · Hit 1',experimental:true},
 {key:'EXSpecialAttackBloodbloomOathSecretForgingTechniques_0',group:'Special',label:'EX Special Attack Bloodbloom Oath Secret Forging Techniques · Hit 1',experimental:true},
 {key:'disorderDmgInst_electric',group:'Damage & Daze',label:'Disorder DMG Electric'},
 ...Array.from({length:26},(_,i)=>({key:'test'+i,group:'Special',label:'EX Special Attack Bloodbloom Oath Secret Forging Techniques · Hit '+(i+1),experimental:true}))
 ])});paintOptimizer()`);
assert(await run(`$$('.opt-pick').length===3&&$('.opt-pick.active').innerText.includes('Ultimate Damage')&&$('.opt-picks').scrollHeight<=$('.opt-picks').clientHeight+1`));
await shot('opt-skills',`$$('.opt-goal-tabs button')[1].click()`);
assert(await run(`$('.opt-goals').scrollHeight>$('.opt-goals').clientHeight`));
await shot('opt-goal-stats',`$$('.opt-goal-tabs button')[2].click()`);
await shot('opt-formulas',`$$('.opt-goal-tabs button')[3].click()`);
await run(`$('.opt-goal-tabs button').click();$('.opt-pick').click()`);
assert.equal(await run('optSample.objective'),'BasicAttackBloodbloomOathStarforging_2');
await run(`$('.opt-goal').click()`);
await shot('opt-set-picker',`optimizerBack();optMode('4+2');$('.opt-set').click()`);
await shot('opt-three-sets',`optPickSet('Shining Aria');optMode('2+2+2');optSample.objective='skill1';optSample.mates=['1211','1101'];paintOptimizer()`);
await shot('opt-main',`optPageTo('main');optPickMain('CRIT Rate');optSlot=5;paintOptimizer()`);
await shot('opt-stats',`optPageTo('minimum')`);
await shot('opt-number',`optEditMinimum('CRIT Rate');for(const k of '66.4')optNumber(k)`);
assert.equal(await run(`optApplyMinimum();optSample.minimum['CRIT Rate']`),66.4);
await shot('opt-filters',`optPageTo('inventory');$$('.opt-protection button')[1].click()`);
assert.equal(await run('optSample.protection'),'verified');
assert(await run(`$('.opt-foot').innerText.includes('6 Reserved')&&$('.opt-filter-list').scrollHeight<=$('.opt-filter-list').clientHeight+1`),'Gear reservation controls fit the lower screen');
await shot('opt-verified',`optSample.mates=['1491','1511'];optSample.verifiedNames=['Alice','Vivian','Yuzuha'];paintOptimizer()`);
assert(await run(`$('.opt-borrow-copy').innerText.includes('Vivian')&&$('.opt-borrow-copy').innerText.includes('Nangong Yu')`));
await shot('opt-borrowing',`$$('.opt-protection button')[2].click()`);
assert(await run(`$('.opt-borrow-copy.caution').innerText.includes('Can Borrow From')`));
await run(`$$('.opt-protection button')[1].click()`);
await run(`$('.opt-filter').click()`);
assert.equal(await run('optSample.excludeLocked'),true);
await shot('opt-full',`$('.opt-search-mode .segments button:last-child').click()`);
assert.equal(await run('optSample.mode'),'full');
await shot('opt-working',`optPageTo('plan');$('.opt-foot .primary').click();optSample.progress=.73;paintOptimizer()`);
await shot('opt-build',`optSample.running=false;optSample.objective='crit_';optSample.results=Array.from({length:5},(_,i)=>({score:79.2-i,stats:{...optSample.baseline.stats,ATK:2801-i,'CRIT Rate':79.2-i,'CRIT DMG':110},discs:rows.slice(i*6,i*6+6)}));paintOptimizer()`);
assert.equal(await run(`$$('.opt-discs .disc-record').length`),6);
assert(await run(`$('.opt-discs').scrollHeight<=$('.opt-discs').clientHeight+1`),'All six recommended discs fit at once');
assert(await run(`$('.opt-discs .disc-priority').textContent==='CRIT Rate'&&$('.opt-discs .disc-stat strong').textContent==='+1'`),'Results use the selected agent and the disc rank');
await shot('opt-borrow-review',`Object.assign(optSample.results[0].discs[0],{borrowed:true,verifiedOwner:'Vivian',owner:'Vivian'});paintOptimizer();$$('.opt-foot button').find(b=>b.textContent.includes('Review Discs')).click()`);
assert(await run(`$('.opt-report').innerText.includes('Vivian · Verified')`));
await run(`optimizerBack();Object.assign(optSample.results[0].discs[0],{borrowed:false,verifiedOwner:'',owner:''});paintOptimizer()`);
await shot('opt-long-build',`optSample.objective='skill1';optSample.results[0].score=1234567.89;optSample.results[0].discs=optSample.results[0].discs.map((d,index)=>({...d,set:'Notes From the Chained',owner:index%2?'NangongYu':'',index}));paintOptimizer()`);
assert(await run(`$('.opt-discs').scrollHeight<=$('.opt-discs').clientHeight+1`),'Long set names, skill targets and large scores still fit');
assert(await run(`$$('.opt-discs .disc-name small').every(e=>e.getBoundingClientRect().bottom<=e.closest('.disc-record').getBoundingClientRect().bottom+1)`),'Owner names fit beneath long set names');
await run(`optSample.objective='crit_';optSample.results[0].score=79.2;paintOptimizer()`);
await shot('opt-compare',`$('.opt-foot .primary').click()`);
await shot('opt-compare-builds',`$('.opt-compare .segments button:last-child').click()`);
assert(await run(`optReference===4&&$('#optimizer').innerText.includes('#5')`));
await shot('opt-error',`optPageTo('plan');optSample.error='No matching sets. Change the minimum stats or remove one disc restriction.';paintOptimizer()`);
await shot('opt-blocked-slot',`optSample.counts=[2,0,3,1,2,1];optSample.diagnosis={title:'No Match For Slot 2',summary:'You need one eligible disc in each of the six slots.',rows:[
 {title:'Shining Aria · Slot 2',set:'Shining Aria',stat:'ATK · +15 Minimum',detail:'Nangong Yu · Teammate'},
 {title:"Phaethon's Melody · Slot 2",set:"Phaethon's Melody",stat:'ATK · +15 Minimum',detail:'Yuzuha · Verified'}],alternative:{key:'sets',value:[{count:4,name:'Shining Aria'},{count:2,name:''}],label:'Any 2-Piece',note:'Relax the two-piece requirement.'}};optPageTo('issues')`);
assert(await run(`$('.opt-coverage .blocked').innerText.includes('Slot 2')&&$('.opt-report').scrollHeight<=$('.opt-report').clientHeight+1`));
await run(`$('.opt-foot .primary').click()`);
assert(await run(`optSample.sets[1].name===''&&optSample.protection==='verified'`));
await shot('opt-stat-shortfall',`optSample.diagnosis={...OptimizerChecks.minimum({key:'crit_',required:70,attainable:45.8,exact:true,reason:'minimum'},{},false),stats:true};optPageTo('issues')`);
assert(await run(`$('.opt-report').innerText.includes('24.2')&&$('.opt-report').innerText.includes('45.8%')`));
await run('optSample.diagnosis=null');
await run(`closeModal();openAgent('1611');$$('#modal-body button').find(b=>b.textContent==='Optimize Discs').click()`);
assert.equal(await run('optSample.open'),'1611','Agent build shortcut passes the selected ID');
await run(`optPageTo('inventory');moveSelection(1);moveSelection(1);activateSelected()`);
assert(await run(`!!$('#optimizer .selected')`),'Controller focus stays in the filter view');
await run(`goBack()`);
assert.equal(await run('optPage'),'plan','Back returns to setup');
await run(`closeModal()`);
await shot('tracked-stats',`
 window.sampleTarget={goal:'ATK',signatures:{},rows:rows.slice(0,6).map((d,i)=>({
   ...d,rarity:'S',level:15,location:'',main:['HP','ATK','DEF','ATK%','PEN Ratio','Energy Regen'][i],
   subs:[{key:i===3?'HP%':'ATK%',value:9},{key:'CRIT Rate',value:7.2},{key:'PEN',value:9},{key:'Anomaly Proficiency',value:18}]
 }))};
 local.discTargets={'1491':sampleTarget};showTracked('1491');
`);
assert(await run(`(()=>{
 const list=$('.tracked-rows'),stats=$$('.tracked-slot:nth-child(2) .disc-stat');
 const gold='rgb(255, 187, 78)',white='rgb(255, 255, 255)',color=e=>getComputedStyle(e).color;
 return $$('.tracked-slot').length===6&&list.scrollHeight<=list.clientHeight+1&&
   $$('.tracked-rows .disc-stat,.tracked-rows .disc-record').every(e=>e.scrollWidth<=e.clientWidth+1&&e.scrollHeight<=e.clientHeight+1)&&
   color($$('.tracked-slot .disc-main')[1])===white&&color($$('.tracked-slot .disc-main')[5])===gold&&
   color(stats[0].firstElementChild)===gold&&color(stats[1].firstElementChild)===white&&
   stats[1].querySelector('strong').textContent==='+2'&&color(stats[1].querySelector('strong'))===gold&&
   stats[1].querySelector('b').textContent==='7.2%'&&color(stats[1].querySelector('b'))===white&&
   !stats[2].querySelector('strong')&&stats[3].querySelector('strong').textContent==='+1';
})()`),'All six tracked rows fit, with independent priority labels, upgrade counts and white totals');
await shot('tracked-other-agent',`closeModal();local.discTargets={'1611':sampleTarget};showTracked('1611')`);
assert(await run(`!$('.tracked-slot .disc-stat:first-child .disc-priority')&&$('.tracked-slot .disc-stat:nth-child(2) .disc-priority').textContent==='CRIT Rate'`),'Changing agent switches priority labels');
await run('closeModal()');
assert.deepEqual(await run('actions'),['refresh','scan','stop','export'],'Local optimizer need not open a website');
assert.deepEqual(errors,[]);
ws.close();
