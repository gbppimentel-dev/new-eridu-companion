import fs from 'node:fs/promises';import path from 'node:path';import {pathToFileURL} from 'node:url';import assert from 'node:assert/strict';
const pages=await(await fetch('http://127.0.0.1:'+Number(process.env.ZZZ_REVIEW_PORT||9230)+'/json/list')).json(),page=pages.find(x=>x.type==='page'),ws=new WebSocket(page.webSocketDebuggerUrl);await new Promise((r,j)=>{ws.onopen=r;ws.onerror=j});let seq=0;const pending=new Map();ws.onmessage=e=>{const m=JSON.parse(e.data);if(m.id&&pending.has(m.id)){const p=pending.get(m.id);pending.delete(m.id);m.error?p.reject(Error(JSON.stringify(m.error))):p.resolve(m.result);}};
function call(method,params={}){return new Promise((resolve,reject)=>{const id=++seq;pending.set(id,{resolve,reject});ws.send(JSON.stringify({id,method,params}));});}
async function evaluate(expression){const r=await call('Runtime.evaluate',{expression,returnByValue:true,awaitPromise:true});if(r.exceptionDetails)throw Error(JSON.stringify(r.exceptionDetails));return r.result.value;}
await call('Page.enable');await call('Emulation.setDeviceMetricsOverride',{width:538,height:468,deviceScaleFactor:1,mobile:false});await call('Page.navigate',{url:pathToFileURL(path.resolve('assets/index.html')).href});await new Promise(r=>setTimeout(r,500));
const state=JSON.parse(await fs.readFile('tests/fixtures/demo-state.json','utf8'));state.session='connected';await evaluate(`window.Eridu={save(){},daily(){}};receive(${JSON.stringify(state)});receiveGame({phase:'exploring',at:Date.now(),context:{uid:${JSON.stringify(state.uid)},uidConfirmed:true}})`);await evaluate('document.fonts.ready');await fs.mkdir('build/daily-review',{recursive:true});
async function shot(name,script,dialog=true){await evaluate(script);await evaluate(`Promise.all([...document.images].map(i=>{i.loading='eager';return i.decode().catch(()=>{})}))`);await new Promise(r=>setTimeout(r,100));const m=await evaluate(`({horizontal:document.documentElement.scrollWidth>innerWidth,footer:$('footer').getBoundingClientRect().bottom,body:$('#modal-body').getBoundingClientRect().toJSON(),scroll:$('#modal-body').scrollHeight,client:$('#modal-body').clientHeight,missing:[...document.images].filter(i=>i.src.startsWith('file:')&&!i.naturalWidth).map(i=>i.src),buttons:[...document.querySelectorAll('#modal-body button')].map(x=>({text:x.innerText,rect:x.getBoundingClientRect().toJSON()}))})`);assert(!m.horizontal,name+' horizontal overflow');assert(m.footer<=469,name+' footer offscreen');assert.equal(m.missing.length,0,name+' missing assets');if(dialog){assert(m.scroll<=m.client+1,name+' requires scrolling '+m.scroll+'/'+m.client);for(const b of m.buttons)assert(b.rect.top>=m.body.top-1&&b.rect.bottom<=m.body.bottom+1,name+' clipped control '+b.text);}const capture=await call('Page.captureScreenshot',{format:'png'});await fs.writeFile('build/daily-review/'+name+'.png',Buffer.from(capture.data,'base64'));console.log(name,'fits');}
await shot('hollow-rest',`receiveGame({...gameObservation,phase:'hollow_rest',context:{...gameObservation.context,agents:[{id:'1601',form:'1601',slot:0},{id:'1661',slot:1},{id:'1611',slot:2}]}});render()`,false);
assert(await evaluate(`(()=>{
 const area=$('.hollow-rest'),image=$('.rest-bangboo img'),panel=$('.rest-info');
 return image.naturalWidth>0&&panel.scrollHeight<=area.clientHeight+1&&$('.rest-bounty')&&
  document.querySelectorAll('.rest-squad .live-agent').length===3&&!$('.on-field')&&
  document.querySelectorAll('.daily-mini-grid .daily-mini').length===6&&$('#content').scrollHeight<=$('#content').clientHeight+1;
})()`),'Eous, bounty progress, rest squad and Today fit');
await evaluate(`receiveGame({...gameObservation,phase:'exploring',context:{...gameObservation.context,agents:[]}});render()`);
await shot('arcade-today',`render()`,false);
assert(await evaluate(`$('.daily-title h2').getBoundingClientRect().right<=$('.daily-title-actions').getBoundingClientRect().left
 && $('.daily-title-actions').getBoundingClientRect().right<=innerWidth
 && document.querySelectorAll('.daily-title-actions button').length===3`),'Three routine buttons fit the title');
await shot('arcade-plan',`$('.arcade-launch').click();$('.arcade-choices button:nth-child(2)').click()`);
assert(await evaluate(`$('.arcade-choices [aria-pressed=true]').innerText.includes('5 Rounds')`));
assert(await evaluate(`$('#modal').getBoundingClientRect().bottom-$('.arcade-plan .primary').getBoundingClientRect().bottom<26`),'Compact session panel');
await shot('arcade-active',`
 window.arcadeRequests=[];
 Eridu.daily=(...args)=>arcadeRequests.push(args);
 $('.arcade-plan .primary').click();
 receiveGame({...gameObservation,automation:{
  action:'arcade',arcadeAccount:state.uid,running:true,state:'running',rounds:5,roundsDone:1,pickups:2,
  startedAt:Date.now()-30000,at:Date.now(),step:'Collecting Items',message:'Solo Snake Duel · Round 2 Of 5',input:'LEFT',inputAt:Date.now()
 }});`,false);
assert.deepEqual(await evaluate('arcadeRequests'),[['arcade','{"rounds":5}']]);
assert(await evaluate(`!$('#modal').open && $('#content').scrollHeight<=$('#content').clientHeight+1 &&
 $('.arcade-progress+.daily-action').getBoundingClientRect().left>=$('.arcade-progress .daily-mini-open').getBoundingClientRect().right &&
 $('#daily-active').getBoundingClientRect().bottom<=$('#content').getBoundingClientRect().top &&
 document.querySelectorAll('.eridu-task').length===6 && document.querySelectorAll('.daily-title-actions button:disabled').length===3`));
assert(await evaluate(`(()=>{
 const stop=$('.arcade-progress+.daily-action');
 receiveGame({...gameObservation,automation:{...gameObservation.automation,roundsDone:2,pickups:3}});
 if(stop!==$('.arcade-progress+.daily-action')||!$('.arcade-progress').innerText.includes('2/5 Finished'))return false;
 stop.click();return arcadeRequests.at(-1).join()==='stop,{}';
})()`),'The Stop target remains mounted and responsive through round updates');
await shot('arcade-results',`
 receiveGame({...gameObservation,automation:{...gameObservation.automation,state:'complete',running:false,roundsDone:5,pickups:4,message:''}});
 $('.arcade-launch').click()`);
assert(await evaluate(`$('.arcade-last').innerText.includes('5/5 Finished') && $('.arcade-last').innerText.includes('Est. Items 4')`));
await shot('arcade-score-plan',`$('.arcade-mode button:last-child').click()`);
assert(await evaluate(`$('.arcade-mode [aria-pressed=true]').innerText.includes('High Score') &&
 !$('.arcade-last')&&!$('.arcade-choices')&&$('.arcade-plan .primary').innerText.includes('Play For Score')`));
await shot('arcade-score-active',`
 $('.arcade-plan .primary').click();
 receiveGame({...gameObservation,automation:{
  id:'score-1',action:'arcade',arcadeAccount:state.uid,running:true,state:'running',scoreRun:true,rounds:1,roundsDone:0,
  arcadeScore:13594800,arcadeLength:59,step:'Playing For Score',message:'Playing For Score',
  at:Date.now(),startedAt:Date.now()-277000,input:'DOWN',inputAt:Date.now()
 }})`,false);
assert.deepEqual(await evaluate('arcadeRequests.at(-1)'),['arcade','{"rounds":1,"scoreRun":true}']);
assert(await evaluate(`(()=>{
 const strip=$('.arcade-progress'),stop=$('.arcade-progress+.daily-action'),m=$('.arcade-progress .daily-live-metrics');
 const fits=strip.innerText.includes('13,594,800')&&m.scrollWidth<=m.clientWidth+1 &&
  strip.getBoundingClientRect().bottom<=$('#daily-active').getBoundingClientRect().bottom &&
  $('#content').scrollHeight<=$('#content').clientHeight+1 &&
  stop.getBoundingClientRect().left>=$('.arcade-progress .daily-mini-open').getBoundingClientRect().right;
 receiveGame({...gameObservation,automation:{...gameObservation.automation,arcadeScore:18009500,arcadeLength:84}});
 return fits&&stop===$('.arcade-progress+.daily-action')&&$('.arcade-progress').innerText.includes('18,009,500');
})()`),'Live score and peak length fit alongside a stable Stop control');
await shot('arcade-score-results',`
 receiveGame({...gameObservation,automation:{...gameObservation.automation,state:'complete',running:false,roundsDone:1,message:''}});
 $('.arcade-launch').click();$('.arcade-mode button:last-child').click()`);
assert(await evaluate(`$('.arcade-last').innerText.includes('18,009,500')&&$('.arcade-last').innerText.includes('~84')&&
 $('.arcade-last').getBoundingClientRect().right<=$('.arcade-goal .arcade-icon').getBoundingClientRect().left`),
 'Last completed score and peak are shown for the matching goal');
await shot('arcade-combat-title',`closeModal();receiveGame({...gameObservation,automation:{},phase:'combat'})`,false);
assert(await evaluate(`$('.daily-title h2').scrollWidth<=$('.daily-title h2').clientWidth+1`),'Combat heading fits beside the three actions');
await evaluate(`receiveGame({...gameObservation,phase:'exploring'})`);
await shot('route','showDailyPlan(0)');await shot('battery','showDailyPlan(1)');await shot('disc-plan',`dailyPlan.target='discs';showDailyPlan(1)`);await shot('target-picker',`dailyPick('target')`);
await evaluate(`gameObservation.farmStages=Array.from({length:31},(_,i)=>({category:'Area Patrol',name:'Long Farming Stage '+i}))`);await shot('stage-picker',`dailyPick('stage')`);await evaluate(`gameObservation.farmStages.unshift({category:'Area Patrol',name:'swiftspine and splitclaw'})`);await shot('disc-art-list',`dailyPick('stage')`);await evaluate(`gameObservation.farmStages.shift()`);await shot('stage-last-page',`dailyPick('stage',6)`);await evaluate(`document.querySelector('.daily-pick-list button').click()`);assert.equal(await evaluate('dailyPlan.stage'),'Long Farming Stage 30');
await shot('patrol-new-pair',`gameObservation.farmStages=['attendant and bodyguard',...Object.keys(DAILY_DISC_SETS).filter(name=>name!=='attendant and bodyguard')].map(name=>({category:'Area Patrol',name}));dailyPick('stage')`);
assert.equal(await evaluate(`document.querySelectorAll('.stage-picks button:first-child .daily-disc-art').length`),2);
await shot('patrol-new-summary',`document.querySelector('.stage-picks button:first-child').click()`);
assert.equal(await evaluate(`dailyPlan.stage`),'attendant and bodyguard');
assert.equal(await evaluate(`document.querySelectorAll('.daily-picker .daily-disc-art').length`),2);
assert(await evaluate(`document.querySelectorAll('.farm-portrait').length===3&&$('.resource-rule').getBoundingClientRect().bottom<=$('.daily-plan-footer').getBoundingClientRect().top`),'Angels portraits and resource warning fit above the footer');
await shot('stage-refresh',`explainStageRefresh()`);await shot('done-today',`gameObservation.dailyHistory={errandsAvailable:false,lastTriggeredAt:Date.now()-3600000,lastDurationMs:181677,nextResetAt:Date.now()+7200000,verifiedTasks:{temple:true,store:true}};showDailyPlan(0)`);
await evaluate(`closeModal();render()`);const idle=await evaluate(`$('#content').clientHeight`);await shot('running',`receiveGame({phase:'exploring',context:{uid:state.uid,uidConfirmed:true},at:Date.now(),automation:{action:'start',running:true,state:'running',startedAt:Date.now()-125000,at:Date.now(),step:'Farming · Battle 2 / ~4',message:'Waiting For The Game To Load',stageIndex:6,stageTotal:8,battles:1,estimatedBattles:4,batterySpent:100,batteryAvailable:220,batteryReadAt:Date.now(),estimatedDurationMs:690000,input:'X',inputAt:Date.now()}});render()`,false);
const live=await evaluate(`({height:$('#content').clientHeight,scroll:$('#content').scrollHeight,cards:[...document.querySelectorAll('.eridu-task')].map(e=>e.getBoundingClientRect().toJSON()),main:$('#content').getBoundingClientRect().toJSON(),deck:$('#daily-active').getBoundingClientRect().toJSON()})`);assert(live.height<idle,'Run panel must reserve its own space');assert(live.scroll<=live.height+1,'Today must remain non-scrollable');assert.equal(live.cards.length,6);for(const c of live.cards)assert(c.top>=live.main.top&&c.bottom<=live.main.bottom,'Hidden Today card');assert(live.deck.bottom<=live.main.top,'Progress overlaps Today');
await evaluate(`showDailyPlan()`);assert.equal(await evaluate(`$('#modal').open`),false,'No fullscreen progress popup');await shot('combat-running',`closeModal();receiveGame({...gameObservation,phase:'combat',automation:{...gameObservation.automation,input:'X',inputAt:Date.now(),inputHoldMs:1050,inputAction:'Aria · Perfect Pitch',message:gameObservation.automation.step},context:{...gameObservation.context,agents:[{id:'1491'},{id:'1501'},{id:'1511'}],activeAgent:'1501'}});render()`,false);assert(await evaluate(`$('.daily-control').innerText.includes('Hold X')&&$('.daily-live-message').innerText.includes('Aria · Perfect Pitch')`),'Hold and combat action progress');
assert(await evaluate(`dailyControl({input:'L1',inputAt:Date.now(),inputHoldMs:140,inputAction:'Nangong Yu → Aria'}).includes('Tap L1')`));
assert.equal(await evaluate(`dailyActionMessage({message:'Finding A Visible Target',inputAt:Date.now(),inputAction:'Aria · Perfect Pitch'})`),'Finding A Visible Target');
for(const active of ['1601','1611']){
 await shot('combat-form-'+active,`receiveGame({...gameObservation,context:{...gameObservation.context,agents:[{id:'1601',form:'1602'},{id:'1611'},{id:'1661'}],activeAgent:'${active}'}});render()`,false);
 assert(await evaluate(`(()=>{
  const pictures=[...document.querySelectorAll('.live-squad .encounter-portrait img')];
  const ref=pictures[0].getBoundingClientRect(),mask=getComputedStyle(pictures[0]).clipPath;
  return pictures.length===3&&mask!=='none'&&$('.form-picture').closest('.live-agent').innerText.includes('Lindverne')&&pictures.every(p=>{
   const a=p.getBoundingClientRect(),b=p.closest('.live-agent').getBoundingClientRect();
   return getComputedStyle(p).clipPath===mask&&Math.abs(a.width-ref.width)<1&&Math.abs(a.height-ref.height)<1&&Math.abs(a.top-ref.top)<1&&a.width>=b.width-3&&Math.abs(a.left+a.width/2-b.left-b.width/2)<2;
  });
 })()`),'Every portrait shares its outline, size and baseline during automation');
}
const names=await evaluate(`[...document.querySelectorAll('.live-agent-name')].map(x=>({name:x.getBoundingClientRect().toJSON(),card:x.closest('.live-agent').getBoundingClientRect().toJSON(),frame:x.closest('.eridu-encounter').getBoundingClientRect().toJSON(),scroll:x.scrollHeight,client:x.clientHeight}))`);for(const x of names){assert(x.name.top>=x.card.top&&x.name.bottom<=x.card.bottom,'Combat name outside card');assert(x.name.top>=x.frame.top&&x.name.bottom<=x.frame.bottom,'Combat name clipped by encounter');assert(x.scroll<=x.client+1,'Combat name truncated');}console.log('Detailed progress reserves space; all six Today cards remain visible.');ws.close();
