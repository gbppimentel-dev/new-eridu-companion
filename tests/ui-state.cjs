const fs=require('node:fs'),vm=require('node:vm'),assert=require('node:assert/strict');
const elements=new Map();const element=()=>({innerHTML:'',textContent:'',hidden:false,style:{},dataset:{},scrollTop:0,open:false,showModal(){this.open=true},close(){this.open=false},getClientRects(){return [1]}});
const document={documentElement:{style:{setProperty(){}}},querySelector(s){if(!elements.has(s))elements.set(s,element());return elements.get(s)},querySelectorAll(){return []}};
const visibilityListeners=[];
document.addEventListener=(name,fn)=>{if(name==='visibilitychange')visibilityListeners.push(fn)};
const ctx=vm.createContext({document,window:{},console,setInterval(){},clearTimeout(){},setTimeout(){},URL,Date,Number,String,JSON,Map,Set});
vm.runInContext(fs.readFileSync('assets/catalog.js','utf8'),ctx);vm.runInContext(fs.readFileSync('assets/ui.js','utf8'),ctx);vm.runInContext(fs.readFileSync('assets/app.js','utf8'),ctx);vm.runInContext(fs.readFileSync('assets/game-ui.js','utf8'),ctx);
vm.runInContext(fs.readFileSync('assets/official-map.js','utf8'),ctx);vm.runInContext(fs.readFileSync('assets/daily.js','utf8'),ctx);vm.runInContext(fs.readFileSync('assets/weekly.js','utf8'),ctx);vm.runInContext(fs.readFileSync('assets/discs.js','utf8'),ctx);vm.runInContext(fs.readFileSync('assets/arcade.js','utf8'),ctx);vm.runInContext(fs.readFileSync('assets/hud-agents.js','utf8'),ctx);vm.runInContext(fs.readFileSync('assets/terminal.js','utf8'),ctx);vm.runInContext(fs.readFileSync('assets/second-screen.js','utf8'),ctx);
const run=s=>vm.runInContext(s,ctx);let checks=0;function check(s,msg){assert.ok(run(s),msg);checks++;}
const profile=JSON.parse(fs.readFileSync('tests/fixtures/profile.json','utf8'));
ctx.profile=profile;run(`state={uid:'1000000001',server:'prod_gf_jp',session:'disconnected',sections:{showcase:{state:'ready',at:Date.now(),data:profile}}}`);
check(`renderAgents().includes('Alice')`,'Actual showcase names render');
check(`(render(),$('#content').innerHTML.includes('eridu-wait'))`,'Cold launch remains empty before game identity verification');
check(`!$('#content').innerHTML.includes('Battery Charge')`,'No invented battery information before authentication');
check(`normalized(publicAgents()[0]).discs.length===${profile.PlayerInfo.ShowcaseDetail.AvatarList[0].EquippedList.length}`,'Showcase disc list preserved');
check(`weaponName(normalized(publicAgents()[0]).weapon)==='Practiced Perfection'`,'W-Engine localization');
check(`propertyValue({PropertyId:20103,PropertyValue:240,PropertyLevel:3})==='7.2%'`,'Enka substat roll scaling');
check(`propertyValue({PropertyId:11103,PropertyValue:550},{main:true,level:15,rarity:4})==='2,200'`,'Disc level and rarity scaling');
check(`!imageUrl('https://evil.example/x.png')`,'External artwork host rejected');
check(`esc('<img onerror=alert(1)>').includes('&lt;img')`,'Text is escaped');
check(`pullRarity({rarity:'S'})==='S'&&pullRarity({rarity:'A'})==='A'`,'HoYoLAB rank letters handled');
check(`pullDate({date:{year:2026,month:11,day:15,hour:2,minute:3,second:4}})==='2026-11-15 02:03:04'`,'HoYoLAB structured pull dates');
const notes={energy:{progress:{current:120,max:240},restore:21600},vitality:{current:200,max:400},card_sign:'CardSignDone',vhs_sale:{sale_state:'SaleStateDoing'},weekly_task:{cur_point:700,max_point:1000,refresh_time:86400},bounty_commission:{num:2,total:3},survey_points:{num:300,total:400},temple_running:{expedition_state:'ExpeditionStateEnd',bench_state:'BenchStateCanProduce',shelve_state:'ShelveStateSoldOut'}};
ctx.notes=notes;run(`state.session='connected';state.sections.notes={state:'ready',at:Date.now(),data:notes};`);
check(`dailyTiles().includes('120')&&dailyTiles().includes('Collect')&&dailyTiles().includes('700 / 1000')`,'Daily notes normalize actual upstream field names');
check(`duration(21600)==='6h 0m'&&dailyTiles().includes('Battery Charge')`,'Battery countdown derives from recovery time');
run(`state.sections.notes.state='error';state.sections.notes.error='Network unavailable';`);
check(`sectionMessage('notes').includes('Network unavailable')`,'Stale daily data carries error');
run(`local.teams=[{name:'<test>',agents:['1401','1411','1331'],rotation:'Yuzuha → Vivian → Alice',notes:'Counter the boss',mode:'Shiyu',active:true}];`);
check(`renderTeams().includes('&lt;test&gt;')&&renderTeams().includes('Yuzuha → Vivian → Alice')`,'Saved team text escapes HTML and keeps rotations');
run(`state.sections.earnings={state:'ready',at:Date.now(),data:{data_month:'202611',optional_month:['202611'],month_data:{list:[{count:1000,data_name:'Polychromes',data_type:'PolychromesData'}],income_components:[{action:'event_rewards',num:1000,percent:100}]}}};`);
check(`renderEarnings().includes('1,000')&&renderEarnings().includes('Events')`,'Monthly income and chart render');
run(`state.sections.shiyu={state:'ready',at:Date.now(),data:{hadal_info_v2:{total_score:12345,avatar_list:[{id:1401}]}}};`);
check(`renderChallenges().includes('12,345')&&renderChallenges().includes('Alice')`,'Nested challenge results and teams render');
run(`state.sections.events={state:'ready',at:Date.now(),data:{activity_list:[{name:'Event <test>',start_ts:1,end_ts:9999999999,monochrome_cnt:100,monochrome_got_cnt:50}]}};`);
check(`renderCalendar().includes('Event &lt;test&gt;')&&renderCalendar().includes('50 Remaining')`,'Calendar rewards and escaped names');
run(`state.sections.threshold={state:'ready',at:Date.now(),data:{void_front_battle_detail:{void_front_battle_abstract_info_brief:{total_score:20000,rank_percent:123}}}};challengeMode='threshold';`);
check(`renderChallenges().includes('20,000')&&renderChallenges().includes('1.23%')`,'Threshold brief alias and rank-percent scaling');
for(const t of ['Today','Agents','Guide','Challenges','Calendar','Earnings','Signals']){run(`tab='${t}';render()`);checks++;}
run(`modalAgent='1401';agentPage='Build';renderAgentModal();`);checks++;
run(`agentPage='Skills';renderAgentModal();agentPage='Upgrade';renderAgentModal();agentPage='History';renderAgentModal();`);checks+=3;
check(`art(publicAgents()[0]).includes('cutouts/')`,'Roster uses transparent upper-body cutouts');
check(`renderBuild(normalized(publicAgents()[0])).includes('loadout-wheel')`,'Equipped loadout uses circular slot selector');
check(`renderSignals().includes('currency-art') || !data('gacha')`,'Currency artwork in Signal Search');
check(`skillAdvice({first:[0,1],second:[3],third:[2]}).includes('Special Attack')&&!skillAdvice({first:[0]}).includes('First priority: 0')`,'Upgrade priorities use named skills');
check(`lostVoidProgress({abyss_level:{cur_level:5,max_level:10},abyss_collect:[{type:3,cur_collect:20,max_collect:30}]}).includes('Resonium Research')`,'Lost Void collections use in-game names');
check(`renderBattleTeams({list:[{boss:[{name:'Test Boss'}],score:10000,avatar_list:[{id:1401,level:60}]}]}).includes('Test Boss')`,'Battle results show boss and close-up team');
console.log(`${checks} UI/data checks passed`);


check(`(receiveGame({phase:'combat',context:{uid:state.uid,uidConfirmed:true,agents:[{id:'1401'},{id:'1411'},{id:'1331'}],activeAgent:'1401'}}),sessionReady&&gameStatus()==='In Combat'&&renderLive().includes('Alice'))`,'Matching game session opens live squad');
check(`!renderLive().includes('Yanagi')`,'Live squad does not substitute other owned agents');
check(`(receiveGame({phase:'combat',context:{uid:'1000000000',uidConfirmed:true}}),!sessionReady)`,'A different game UID keeps the account hidden');
check(`(receiveGame({phase:'not_visible'}),!sessionReady&&gameStatus()==='Waiting For Game')`,'Hidden game resets the live session');
check(`(receiveGame({phase:'combat',context:{uid:state.uid,uidConfirmed:true,enemyCount:2}}),!renderLive().includes('2 Visible Hostiles')&&renderLive().includes('Target Not Identified'))`,'Screen health bars cannot claim an enemy count');
check(`(receiveGame({phase:'combat',context:{uid:state.uid,uidConfirmed:true,enemy:{name:'Haytor'}}}),renderLive().includes('Haytor'))`,'Recognized enemy names appear in combat');
check(`(receiveGame({phase:'login'}),!sessionReady&&gameStatus()==='Waiting For Login')`,'Logging out empties the dashboard');
check(`!TABS.includes('Teams')&&TABS.includes('Guide')`,'Guide replaces manual teams');
check(`!renderLive().includes('checks/sec')&&!$('#press-strip').innerHTML.includes('Refresh')`,'Technical polling labels and control instructions removed');
console.log('9 terminal-state checks passed');
run(`receiveGame({phase:'combat',context:{uid:state.uid,uidConfirmed:true},telemetry:{at:Date.now(),fps:{available:true,value:59.8},playtime:{available:true,totalMs:8*3600000,source:'Android Usage History'}}});`);
check(`$('#game-fps b').textContent===60`,'Game FPS is rounded from measured presented frames');
check(`$('#thor-hours b').textContent==='8.0'`,'Thor hours convert recorded milliseconds');
run(`receiveGame({phase:'not_visible',telemetry:{at:Date.now(),fps:{available:true,value:60},playtime:{available:true,totalMs:8*3600000}}});`);
check(`$('#game-fps b').textContent==='—'&&$('#thor-hours b').textContent==='8.0'`,'Hidden game clears FPS and retains historical hours');
run(`receiveGame({phase:'combat',telemetry:{at:Date.now()-6000,fps:{available:true,value:60}}});`);
check(`$('#game-fps b').textContent==='—'`,'Stale telemetry cannot display live FPS');
console.log('4 telemetry UI checks passed');

check(`(receiveGame({phase:'exploring',context:{uid:state.uid,uidConfirmed:true}}),receiveGame({phase:'exploring',context:{uid:'1000000000',uidConfirmed:false}}),sessionReady)`,'An unconfirmed OCR error cannot clear a verified session');
check(`(receiveGame({phase:'unavailable'}),sessionReady)`,'Short capture failures preserve the verified account');
check(`(receiveGame({phase:'combat',context:{uid:state.uid,uidConfirmed:true}}),phaseSince=1000,receiveGame({phase:'unknown'}),receiveGame({phase:'combat'}),phaseSince===1000)`,'HUD occlusion cannot restart the encounter timer');
check(`(receiveGame({phase:'results'}),encounterEndedAt>0)`,'Results stop the encounter clock');
check(`thorHours(1234567*3600000)==='1.2M'`,'Large playtime values use compact notation');
console.log('5 session and duration regressions passed');

check(`(receiveGame({phase:'combat',context:{uid:state.uid,uidConfirmed:true,agents:[{id:'1211'},{id:'1611'},{id:'1101'}],activeAgent:'1101'}}),liveAgents().length===3&&liveAgents()[1].id==='1101')`,'On-field character occupies the center');
check(`(receiveGame({phase:'combat',context:{agents:[{id:'1211'},{id:'1611'},{id:'1101'}],activeAgent:'1211'}}),liveAgents()[1].id==='1211')`,'Switching changes the centered agent');
check(`(receiveGame({phase:'combat',context:{agents:[]}}),liveAgents().length===3&&liveAgents().every(x=>!x.id))`,'Unknown initial squad reserves three honest slots');
check(`Object.keys(CATALOG.avatars).every(id=>HUD_AGENTS[id]?.image)`,'Every catalog agent has a combat portrait');
check(`Object.keys(HUD_AGENTS).every(id=>liveAgentCard({id},1).includes(HUD_AGENTS[id].image))`,'Trial and unowned portraits use the same bank');
check(`(receiveGame({phase:'combat',context:{agents:[{id:'1601'},{id:'1651'},{id:'1661'}],activeAgent:'1661'}}),liveAgents()[1].id==='1661'&&liveAgentCard(liveAgents()[1],1).includes(HUD_AGENTS[1661].name)&&liveAgentCard(liveAgents()[1],1).includes('On Field'))`,'Newer trial characters have names and active cards without linked roster data');
run(`receiveGame({phase:'combat',context:{agents:[{id:'1601',form:'1602',slot:0},{id:'1661',slot:1},{id:'1611',slot:2}],activeAgent:'1601'}})`);
check(`['Lindverne','hud/1602.png','On Field'].every(x=>liveAgentCard(liveAgents()[1],1).includes(x))`,'Lindverne has her own active portrait');
check(`(()=>{const paint=lastGamePaint,start=phaseSince;receiveGame({phase:'combat',context:{agents:[{id:'1601',form:'1603',slot:0},{id:'1661',slot:1},{id:'1611',slot:2}],activeAgent:'1601'}});return lastGamePaint!==paint&&phaseSince===start&&liveAgents()[1].id==='1601'&&liveAgentCard(liveAgents()[1],1).includes('Dracaene')})()`,'Repaint a transformation without restarting the encounter or changing the agent');
check(`(receiveGame({phase:'combat',context:{agents:[{id:'1611',slot:0},{id:'1601',form:'1602',slot:1},{id:'1661',slot:2}],activeAgent:'1611'}}),liveAgents()[1].id==='1611'&&['Lindverne','Squad','hud/1602.png'].every(x=>liveAgentCard(liveAgents()[0],0).includes(x)))`,'Lindverne keeps the right name and picture in reserve');
check(`['','1601'].every(form=>liveAgentCard({id:'1601',form,name_mi18n:'Sunbringer'},1).includes('Eldreda'))`,'Base Sunbringer is Eldreda in combat even when the roster supplies a different name');
check(`[['1601','Eldreda'],['1602','Lindverne'],['1603','Dracaene']].every(([form,name])=>liveAgentCard({id:'1601',form,name_mi18n:'Sunbringer'},0).includes('>'+name+'</span>'))`,'Use each confirmed form name on reserve cards too');
check(`['1602','1603'].every(form=>liveAgentCard({id:'1601',form},1).includes('form-picture'))&&!liveAgentCard({id:'1601'},1).includes('form-picture')`,'Only the square portraits use the square artwork crop');
check(`[...Object.keys(HUD_AGENTS).map(id=>({id})),{id:'1601',form:'1602'},{id:'1601',form:'1603'}].every(agent=>liveAgentCard(agent,0).includes('<span class="encounter-portrait"><img'))`,'Every combat card uses the shared frame');
check(`liveAgentCard({id:'1601',form:'../../other'},1).includes('hud/1601.webp')&&!imageUrl('hud/../other.png')`,'Unknown forms use the base portrait');
check(`(receiveGame({phase:'combat',context:{agents:[{id:'1091'}],activeAgent:'1091'}}),liveAgents()[1].id==='1091'&&liveAgents().filter(x=>x.id).length===1)`,'Solo trial keeps only the recognized agent in the middle');
check(`(receiveGame({phase:'combat',context:{agents:[]}}),liveAgents().every(x=>!x.id))`,'Unknown squad stays unidentified');
console.log('3 encounter arrangement checks passed');
run(`receiveGame({phase:'combat',context:{activeAgent:'1611'}});phaseSince=200;receiveGame({phase:'hollow_rest',context:{agents:[{id:'1611',slot:2},{id:'1601',slot:0,form:'1601'},{id:'1661',slot:1}],activeAgent:'1611',enemy:{name:'Stale Target'}}})`);
check(`['Hollow Zero','Rest Area','Eous','zzz/eous.png','rest-time','Eldreda','Robin','Claret','Daily Affairs'].every(x=>renderLive().includes(x))`,'Rest area shows the in-game Bangboo and the squad');
check(`!encounterOpen&&liveAgents().map(x=>x.id).join(',')==='1601,1661,1611'&&!/On Field|Stale Target|Target Not Identified|Combat Support|encounter-time/.test(renderLive())`,'Rest follows HUD order and clears stale combat details');
check(`(restSince=1234,receiveGame({phase:'hollow_rest',context:{agents:[]}}),restSince===1234&&renderLive().includes('Bangboo Mode')&&!renderLive().includes('Identifying Agent'))`,'Rest timer survives occlusion with no invented agents');
check(`(receiveGame({phase:'combat',context:{activeAgent:'1611',agents:[{id:'1611',slot:0}]}}),encounterOpen&&phaseSince>200&&renderLive().includes('On Field')&&!renderLive().includes('rest-time'))`,'Combat after resting opens a fresh encounter');

check(`(receiveGame({phase:'exploring',at:Date.now(),context:{uid:state.uid,uidConfirmed:true},dailyHistory:{lastTriggeredAt:Date.now()-1000,errandsAvailable:false,nextResetAt:Date.now()+3600000}}),dailyHistoryCard().includes('Daily Errands Reset In')&&dailyHistoryCard().includes('Battery Farming Available Anytime'))`,'Daily reset countdown does not lock Battery farming');
check(`dailyMini({running:true,startedAt:Date.now()-60000,stageIndex:2,stageTotal:6,estimatedDurationMs:180000}).includes('2/6')&&dailyMini({}).includes('0m 0s Elapsed')`,'Progress uses verified tasks and tolerates missing timestamps');
check(`dailyMini({running:true,startedAt:Date.now()-240000,estimatedDurationMs:180000}).includes('Estimate Updating')`,'Slow loading cannot produce a negative ETA');
check(`dailyClock(25*3600000)==='25h 0m'`,'Long elapsed runs do not wrap their hours');
console.log('4 daily progress/reset UI checks passed');

run(`let dailyToastCount=0;const previousDailyToast=toast;toast=()=>dailyToastCount++;gameObservation.automation={id:'notice-test',state:'attention',message:'Needs Attention',running:false};dailyRunPaint='';updateDailyRun();dailyRunPaint='';updateDailyRun();`);
check(`dailyToastCount===1`,'Routine status clock repaint cannot repeat a stopped/error toast');
run(`toast=previousDailyToast;`);
console.log('1 daily notification regression passed');

run(`gameObservation.automation={};gameObservation.dailyHistory={errandsAvailable:false};showDailyPlan();`);
check(`$('#modal-body').innerHTML.includes('Farm Only Until Reset')&&$('#modal-body').innerHTML.includes('route-skipped')&&$('#modal-body').innerHTML.includes('Daily Rewards · Always Included')`,'Completed daily cycle exposes farming without offering daily errands again');
run(`gameObservation.dailyHistory={errandsAvailable:true};dailyPlan.farmOnly=false;local.options={...local.options,dailyPlan:{...dailyPlan,farmOnly:false}};showDailyPlan();`);
check(`$('#modal-body').innerHTML.includes('daily-checks')&&$('#modal-body').innerHTML.includes('Full Routine')`,'New reset restores full daily-route controls');
console.log('2 daily plan eligibility regressions passed');
run(`local.options.dailyPlan={...dailyPlan,temple:true};showDailyPlan(0);`);
check(`!$('#modal-body').innerHTML.includes('Suibian Temple')&&!Object.prototype.hasOwnProperty.call(dailyPlan,'temple')`,'Retired Temple errand cannot return from a saved plan');
run(`dailyPlan.temple=true;saveDailyPlan();`);
check(`!Object.prototype.hasOwnProperty.call(local.options.dailyPlan,'temple')`,'Saved daily plans discard the retired Temple switch');
check(`$('#modal-body').innerHTML.includes('Video Store')&&$('#modal-body').innerHTML.includes('Daily Rewards · Always Included')`,'Removing Temple preserves Video Store and daily claims');
console.log('3 retired Temple plan regressions passed');


run(`gameObservation.dailyHistory={errandsAvailable:true,verifiedTasks:{coffee:true,draw:true}};showDailyPlan(0);`);
check(`$('#modal-body').innerHTML.includes('Done')&&!dailyForecast().includes('+80 From Coffee')`,'Verified tasks show Done and do not count coffee Battery twice');
run(`gameObservation.dailyHistory={errandsAvailable:true,verifiedTasks:{}};showDailyPlan();`);
check(`!$('#modal-body').innerHTML.includes('Done')&&dailyForecast().includes('+80 From Coffee')`,'Reset clears completed badges and restores the coffee forecast');
console.log('2 verified-task UI regressions passed');

run(`gameObservation.dailyHistory={verifiedTasks:{temple:true}};`);
check(`templeDailyState().complete&&templeDailyState().label==='Done'`,'Verified Temple management is green even when HoYo notes lag');
run(`gameObservation.dailyHistory={};`);
check(`storeDailyState().label==='Running'&&storeDailyState().complete`,'Video Store status describes active business');
check(`templeDailyState().label==='Collect'&&templeDailyState().attention`,'Returned Bangboo clearly needs collection');
check(`eriduDailyGrid().indexOf('Expiring Events')<eriduDailyGrid().indexOf('Hollow Zero')&&!eriduDailyGrid().includes('Bangboo')&&eriduDailyGrid().indexOf('Weekly Tasks')>eriduDailyGrid().indexOf('Hollow Zero')`,'Expiring Events replaces Bangboo without moving Hollow Zero or Weekly Tasks');
run(`dailyPlan.target='discs';dailyPlan.stage='';dailyPlan.battery=true;saveDailyPlan();showDailyPlan(1);`);
check(`$('#modal-body').innerHTML.includes('Choose Stage')&&$('#modal-body').innerHTML.includes('60 / Run')`,'Disc plan exposes its stage and exact final-run top-up rule');
console.log('5 Thor daily enhancement checks passed');

run(`gameObservation.automation={running:true,at:Date.now()};const beforeRunModal=$('#modal-body').innerHTML;showDailyPlan();`);
check(`$('#modal-body').innerHTML===beforeRunModal&&!dailyMini({}).includes('onclick="showDailyPlan()"')`,'Running progress never opens a fullscreen modal');
run(`gameObservation.automation={};explainStageRefresh();`);
check(`$('#modal-body').innerHTML.includes('Does Not Start Battles Or Spend Battery')`,'Stage list update explains its actual controller navigation');
run(`gameObservation.dailyHistory={};const savedSale=notes.vhs_sale.sale_state,savedTemple=notes.temple_running;notes.vhs_sale.sale_state='SaleStateNotStarted';notes.temple_running={expedition_state:'ExpeditionStateNone'};`);
check(`storeDailyState().label==='Closed'&&templeDailyState().label==='Idle'`,'Inactive services use short Closed and Idle labels');
run(`notes.vhs_sale.sale_state=savedSale;notes.temple_running=savedTemple;`);
check(`dailyDiscSets('swiftspine and splitclaw').length===2&&dailyDiscArt('swiftspine and splitclaw').includes('SuitFeatheredFate')&&dailyDiscSets('sharp fang and biunt axe').length===2&&dailyDiscSets('Unknown Stage').length===0`,'Disc artwork uses known set pairs, tolerates the scanned Blunt spelling and does not invent unknown rewards');
check(`dailyDiscSets('attendant and bodyguard').map(s=>loc(s.Name)).join(' + ')==='Monument of the Star + Bloodwing Nocturne'`,'The new Area Patrol challenge identifies both reward sets');
check(`dailyStageName(' Attendant & Body Guard ')==='Attendant And Bodyguard'&&dailyDiscSets('attendant and body').length===0`,'Spacing and punctuation are cosmetic, partial stage names remain unknown');
const patrolArt=run(`Object.keys(DAILY_DISC_SETS).map(name=>dailyDiscSets(name).map(s=>imageUrl(s.Icon)))`);
assert(patrolArt.every(pair=>pair.length===2&&pair[0]!==pair[1]&&pair.every(f=>f.startsWith('gear/')&&fs.existsSync('assets/'+f))),'Every known patrol has both local disc icons');
checks++;
run(`gameObservation.farmStages=[{category:'Area Patrol',name:'attendant and body guard'}];dailyPick('stage');`);
check(`$('#modal-body').innerHTML.includes('SuitMonumentoftheStar.webp')&&$('#modal-body').innerHTML.includes('SuitBloodwingNocturne.webp')`,'Rescanned patrol shows both packaged icons in the stage list');
run(`dailyPickValue('stage',gameObservation.farmStages[0].name)`);
check(`local.options.dailyPlan.stage==='attendant and body guard'&&$('#modal-body').innerHTML.includes('Monument of the Star + Bloodwing Nocturne')&&$('#modal-body').innerHTML.includes('SuitBloodwingNocturne.webp')`,'Disc summary keeps both names and passes the original OCR stage to automation');
check(`validDailyStage()&&local.options.dailyPlan.category==='Area Patrol'`,'Only complete listed disc stages can start');
run(`gameObservation.farmStages=[{category:'Area Patrol',name:'swiftspine and splitclaw'}];showDailyPlan(1);`);
check(`!validDailyStage()&&$('#modal-body').innerHTML.includes('Choose Stage')`,'A stale stage after a rescan cannot start');
run(`gameObservation.farmStages=[{category:'Area Patrol',name:'hunter and'}];dailyPlan.stage='hunter and';`);
check(`!validDailyStage()`,'Partial OCR cannot pick either Hunter stage');
run(`gameObservation.farmStages=[{category:'Area Patrol',name:'attendant and bodyguard'}];dailyPlan.stage=local.options.dailyPlan.stage`);
check(`validDailyStage()`,'Rescanned spacing variations preserve the same disc set');

run(`const savedEventsSection=state.sections.events,eventNow=Date.now()/1000;state.sections.events={state:'ready',at:Date.now(),data:{activity_list:[{name:'Later',start_ts:eventNow-100,end_ts:eventNow+400000,monochrome_cnt:1000,monochrome_got_cnt:100},{name:'Nearest',start_ts:eventNow-100,end_ts:eventNow+3600,monochrome_cnt:300,monochrome_got_cnt:180},{name:'Future',start_ts:eventNow+100,end_ts:eventNow+200,monochrome_cnt:100,monochrome_got_cnt:0},{name:'Finished',start_ts:eventNow-100,end_ts:eventNow+200,state:'STATE_COMPLETED',monochrome_cnt:100,monochrome_got_cnt:0}]}};`);
check(`expiringEventState().value==='120 Poly'&&expiringEventState().detail.includes('Nearest')&&expiringEventState().attention&&!expiringEventState().complete`,'Earliest pending active event shows actual remaining Polychromes and urgency');
check(`dailyTiles().includes('120 Poly')&&eriduDailyGrid().includes('120 Poly')&&eriduDailyGrid().includes("setTab('Calendar')")`,'Homepage and combat mini card share event data and open Calendar');
run(`state.sections.events.data.activity_list[1].monochrome_got_cnt=300;`);
check(`expiringEventState().value==='900 Poly'&&expiringEventState().detail.includes('Later')`,'Fully claimed event is skipped for the next pending event');
run(`state.sections.events.data.activity_list=[{name:'Unknown Rewards',start_ts:eventNow-100,end_ts:eventNow+3600}];`);
check(`expiringEventState().value==='Check'&&!expiringEventState().complete`,'Missing reward totals never become zero or completed');
run(`state.sections.events.state='error';`);
check(`expiringEventState().value==='—'&&!expiringEventState().complete`,'Failed event sync does not claim that all rewards are collected');
run(`state.sections.events={state:'ready',data:{activity_list:[]}};`);
check(`expiringEventState().value==='Clear'&&expiringEventState().complete`,'An empty verified event list has an explicit clear state');
run(`state.sections.events={state:'ready',data:{activity_list:[{name:'Claimed',start_ts:eventNow-100,end_ts:eventNow+3600,monochrome_cnt:300,monochrome_got_cnt:300}]}};`);
check(`expiringEventState().value==='Done'&&expiringEventState().detail==='No Pending Polychromes'`,'Collected Polychromes are described without claiming all other reward types');
run(`state.sections.events={state:'ready',data:{activity_list:[{name:'Missing Date'}]}};`);
check(`expiringEventState().value==='—'&&!expiringEventState().complete`,'Missing event deadlines cannot look like an empty completed list');
run(`delete state.sections.events;`);
check(`expiringEventState().value==='—'&&!expiringEventState().complete`,'No event snapshot shows an explicit unknown state');
run(`state.sections.events={state:'ready',data:{activity_list:[{name:'Large Reward',start_ts:eventNow-100,end_ts:eventNow+3600,monochrome_cnt:15000,monochrome_got_cnt:0}]}};`);
check(`expiringEventState().value==='15K Poly'`,'Large reward values remain compact');
run(`state.sections.events=savedEventsSection;`);
console.log('10 expiring event card checks passed');

console.log(`${checks} total UI checks passed`);

run(`gameObservation={phase:'exploring',context:{uid:state.uid,uidConfirmed:true},weeklyHistory:{remaining:3},weeklyBosses:[{name:'dead end butcher'}]};sessionReady=true;state.session='connected';weeklyPlan={bosses:false,boss:''};local.options={};showWeeklyPlan()`);
check(`$('#modal-body').innerHTML.includes('Claims Only')&&$('#modal-body').innerHTML.includes('Final Claims')`,'Weekly claims include a final pass');
run(`weeklyPlan.bosses=true;showWeeklyPlan()`);
check(`$('#modal-body').innerHTML.includes('Choose Boss')&&$('#modal-body').innerHTML.includes('3 Free Hunts')`,'Boss mode requires a selected boss and shows observed quota');
run(`weeklyPickBoss()`);
check(`$('#modal-body').innerHTML.includes('Dead End Butcher')`,'Weekly bosses use a list of observed game names');
run(`weeklySelectBoss('dead end butcher')`);
check(`weeklyPlan.bosses&&local.options.weeklyPlan.boss==='dead end butcher'`,'Weekly selection persists independently of daily farming');
run(`gameObservation.weeklyHistory={remaining:0};showWeeklyPlan()`);
check(`$('#modal-body').innerHTML.includes('No Free Rewards Left')&&$('#modal-body').innerHTML.includes('Start Weeklies')`,'Zero free quota keeps claims available');
check(`dailyMini({action:'weekly',battles:1,weeklyRemaining:2,startedAt:Date.now()}).includes('2 Free Rewards Left')&&!dailyMini({action:'weekly',battles:1}).includes('Battery')`,'Weekly run deck reports free rewards instead of Battery spending');
check(`renderLive().includes('Do Weeklies')&&eriduDailyGrid().includes('showWeeklyPlan()')`,'Weekly routine opens from Today and Weekly Tasks');
run(`gameObservation.weeklyHistory={};showWeeklyPlan()`);
check(`$('#modal-body').innerHTML.includes('Checked In Game')&&!$('#modal-body').innerHTML.includes('0 / 3 Remaining')`,'Unknown weekly quota is never shown as zero');
console.log('8 weekly UI checks passed; '+checks+' total UI checks passed');

const screenStart=checks;
run(`screenCalls=[];youtubeInstalled=true;releasedBeforeLaunch=false;
 const appList={apps:[{id:'com.google.android.youtube',name:'YouTube'},{id:'org.example.reader',name:'Reader <test>',icon:'data:image/png;base64,AA=='},{id:'bad-id',name:'Rejected'}]};
 Eridu=window.Eridu={leaveSecondScreen(){screenCalls.push('leave')},youtubeAvailable(){return youtubeInstalled},
  secondScreen(id){releasedBeforeLaunch=!$('#modal').open&&!secondScreenApps.length&&!$('#screen-app-list').innerHTML;screenCalls.push(id)},
  secondScreenApps(){screenCalls.push('apps')}};
 closeModal();tab='Today';goBack()`);
check(`screenCalls.length===1&&screenCalls[0]==='leave'`,'Back from Today leaves only the companion');
run(`screenCalls=[];tab='Agents';goBack()`);check(`tab==='Today'&&screenCalls.length===0`,'Back from a tab returns to Today first');
run(`showSecondScreen()`);
check(`$('#modal').open&&$('#modal-body').innerHTML.includes('YouTube')&&$('#modal-body').innerHTML.includes('Leave Companion')`,'Second Screen has YouTube and an explicit leave action');
check(`$('#modal-body').innerHTML.includes('ZZZ Regains Focus After 4s Idle')`,'YouTube shows the idle return delay');
run(`openSecondScreenApp('com.google.android.youtube');openSecondScreenApp('com.google.android.youtube')`);
check(`screenCalls.join()==='com.google.android.youtube'&&releasedBeforeLaunch`,'YouTube launches once without requesting installed app icons');
run(`youtubeInstalled=false;showSecondScreen()`);
check(`$('#modal-body').innerHTML.includes('Not Installed')&&$('#modal-body').innerHTML.includes('disabled')&&screenCalls.length===1`,'Unavailable YouTube is disabled without loading icons');
run(`showSecondScreenApps();showSecondScreenApps()`);
check(`screenCalls.join()==='com.google.android.youtube,apps'&&$('#screen-app-list').innerHTML.includes('Loading Apps')`,'Choose App coalesces duplicate requests');
run(`receiveSecondScreenApps(appList)`);check(`$('#screen-app-list').innerHTML.includes('Reader &lt;test&gt;')&&!$('#screen-app-list').innerHTML.includes('Rejected')`,'App names escaped and invalid targets rejected');
check(`$('#screen-app-list').innerHTML.includes('loading="lazy"')&&$('#screen-app-list').innerHTML.includes('data:image/png;base64,AA==')`,'Installed app icon decoding is deferred');
run(`$('#screen-app-search').value='reader';renderSecondScreenAppList()`);check(`!$('#screen-app-list').innerHTML.includes('YouTube')&&$('#screen-app-list').innerHTML.includes('Reader')`,'Installed apps can be searched');
run(`goBack()`);check(`secondScreenMode==='menu'&&$('#modal').open`,'Back from app picker returns to screen choices');
check(`!secondScreenApps.length&&!$('#screen-app-list').innerHTML`,'Back drops app data and image elements while retaining the choices');
run(`goBack()`);check(`!$('#modal').open&&secondScreenMode===''`,'Back closes screen choices before leaving');
run(`screenCalls=[];showSecondScreen();showSecondScreenApps();goBack();showSecondScreenApps();receiveSecondScreenApps(appList);openSecondScreenApp('org.example.reader');openSecondScreenApp('org.example.reader')`);
check(`screenCalls.join()==='apps,org.example.reader'&&releasedBeforeLaunch`,'Quick reopen shares the pending list, then clears it before one launch');
run(`showSecondScreen();showSecondScreenApps();closeModal();receiveSecondScreenApps(appList)`);
check(`!$('#modal').open&&!secondScreenApps.length&&!secondScreenPending&&!$('#screen-app-list').innerHTML`,'Late response cannot retain icons after close');
run(`showSecondScreen();showSecondScreenApps();receiveSecondScreenApps(appList);modal('Elsewhere','New Content');releaseSecondScreenApps()`);
check(`!secondScreenApps.length&&!secondScreenMode&&$('#modal').open&&$('#modal-body').innerHTML==='New Content'`,'Replacing the picker frees icons and preserves the next panel');
run(`showSecondScreen();showSecondScreenApps();receiveSecondScreenApps(appList);document.hidden=true`);
assert.equal(visibilityListeners.length,1);
visibilityListeners[0]();
check(`!$('#modal').open&&!secondScreenMode&&!secondScreenApps.length&&!$('#screen-app-list').innerHTML`,'Backgrounding closes only the picker and releases loaded icons');
run(`document.hidden=false;showSecondScreen();showSecondScreenApps();releaseSecondScreenApps();receiveSecondScreenApps(appList)`);
check(`!secondScreenMode&&!secondScreenApps.length&&!secondScreenPending`,'Native pause and a delayed reply cannot restore the closed list');
run(`showSecondScreen();showSecondScreenApps();receiveSecondScreenApps({error:'Scan Failed'})`);
check(`$('#screen-app-list').innerHTML.includes('Scan Failed')`,'Returning can request the current app list again');
run(`goBack();leaveSecondScreen();leaveSecondScreen()`);
check(`!$('#modal').open&&!secondScreenMode&&!secondScreenError&&screenCalls.filter(x=>x==='leave').length===1`,'Explicit Leave clears the chooser and fires only once');
console.log((checks-screenStart)+' second-screen and Back regressions passed; '+checks+' total UI checks passed');

// Scanner inventory is local and changes only after an explicit request.
run(`window.scannerCalls=[];Eridu.discAction=action=>window.scannerCalls.push(action);
 state={uid:'1000000001',session:'connected',sections:{}};sessionReady=true;
 gameObservation={phase:'exploring',context:{uid:state.uid,uidConfirmed:true}};agentKind='Agents';setTab('Agents')`);
check(`renderAgents().includes('Drive Discs')&&renderBangboos().includes('Drive Discs')&&!window.scannerCalls.length`,'Scanner discoverable from both archive tabs without starting');
run(`openArchive('Drive Discs')`);
check(`window.scannerCalls.join()==='refresh'&&renderDiscScanner().includes('Start Scan')&&visibleFreshness()==='On-Demand Scan'`,'Opening scanner requests a snapshot only');
run(`gameObservation.automation={running:true,at:Date.now(),action:'daily'};discRequest('scan');gameObservation.automation={}`);
check(`window.scannerCalls.length===1`,'Another routine blocks controller scanning');
run(`discRequest('scan');discRequest('scan');discUpdate({running:true,step:'Reading <raw>',scanned:21,skipped:2,failed:1,total:60});discRequest('export')`);
check(`window.scannerCalls.join()==='refresh,scan'&&renderDiscScanner().includes('Stop Scan')&&renderDiscScanner().includes('Reading &lt;raw&gt;')&&renderDiscScanner().includes('aria-valuenow="24"')`,'Pending and running scans block duplicates and export, show real counts and escape OCR text');
check(`dailyMini({action:'discs'}).includes("discRequest('stop')")&&!dailyMini({action:'discs'}).includes("dailyRequest('stop')")`,'Scanner banner has a dedicated Stop action');
run(`discRequest('stop');const savedDisc={set:'Branch & Blade Song',slot:4,level:12,rarity:'S',main:'CRIT Rate',subs:[{key:'CRIT DMG',value:4.8},{key:'ATK%',value:3},{key:'PEN',value:9}]};const discPartial={complete:false,phase:'partial',updated:Date.now(),failed:1,scanned:2,discs:[savedDisc,savedDisc,{set:'Not Upgraded',level:0}],issues:['Disc <7> · Unknown']};window.discUpdate(discPartial)`);
check(`window.scannerCalls.at(-1)==='stop'&&discScan.discs.length===2&&!renderDiscScanner().includes('Not Upgraded')`,'Stop uses scanner bridge, +0 excluded, equal upgraded rolls remain distinct');
check(`renderDiscScanner().includes('Partial Scan')&&renderDiscScanner().includes('Export Partial JSON')&&renderDiscScanner().includes('SuitBranch&amp;BladeSong')&&renderDiscScanner().includes('4.8%')&&renderDiscScanner().includes('3%')&&visibleFreshness().startsWith('Last Scan ')`,'Partial results show real artwork, stats and own timestamp');
run(`discReviewTab('issues')`);check(`renderDiscScanner().includes('Disc &lt;7&gt;')`,'Issue details are escaped');
run(`discTransfer('export')`);check(`$('#modal-body').innerHTML.includes('Delete items not in import')&&$('#modal-body').innerHTML.includes('OFF')&&$('#modal-body').innerHTML.includes('Save To Downloads')&&window.scannerCalls.at(-1)==='stop'`,'Import warning appears before writing the file');
run(`discRequest('export');discUpdate({running:true});discUpdate({phase:'interrupted',message:'Scan Interrupted'})`);
check(`window.scannerCalls.join()==='refresh,scan,stop,export'&&discScan.discs.length===2&&renderDiscScanner().includes('Showing Previous Scan')`,'Export is explicit, scanner progress never clears previous discs');
run(`gameObservation.automation={action:'daily',state:'complete',running:false,step:'Final Claims',at:Date.now()};updateDailyRun();render();`);
check(`window.scannerCalls.at(-1)==='export'`,'Ending a farming routine does not refresh or start a disc scan');
run(`receive({uid:'1000000002',session:'connected',sections:{}});discUpdate({...discPartial,uid:'1000000001'})`);
check(`!discScan.discs&&agentKind==='Agents'`,'Switching UIDs clears the list and ignores stale snapshots');
console.log('12 Drive Disc scanner checks passed; '+checks+' total UI checks passed');

// Cold launch and switching accounts used to deliver cached earnings before
// the local data, causing receive() to write a blank or previous UID's build.
run(`const accountWrites=[];
 Eridu.save=(raw,uid,targets)=>{accountWrites.push({uid,value:readLocal(raw,targets)});return true};
 const accountSnapshot=uid=>({uid,session:'checking',sections:{
  earnings:{state:'cached',data:{data_month:'202612',month_data:{income:5}}},
  shiyu:{state:'ready',at:100,data:{score:7}}
 }});
 const priorChallenge={key:'shiyu',at:77,data:{score:7},signature:JSON.stringify({score:7})};
 const savedAccount=id=>JSON.stringify({discTargets:{[id]:{verified:77}},challengeHistory:[priorChallenge]});
 state={uid:'',sections:{}};local={};sessionReady=false;
 restoreAccount(accountSnapshot('1000000001'),savedAccount('1331'),'')`);
check(`accountWrites.length===1&&accountWrites[0].uid==='1000000001'&&accountWrites[0].value.discTargets['1331']?.verified===77`,'Cold-start earnings save preserves Vivian’s verified target');
check(`local.challengeHistory.length===1&&local.challengeHistory[0].at===77&&!('signature' in local.challengeHistory[0])`,'Legacy duplicate signature removed without adding or deleting challenge results');
run(`restoreAccount(accountSnapshot('1000000002'),savedAccount('1501'),'')`);
check(`accountWrites.length===2&&accountWrites[1].uid==='1000000002'&&Object.keys(accountWrites[1].value.discTargets).join()==='1501'`,'The first save after a UID switch contains only the selected account');
run(`restoreAccount(accountSnapshot('1000000001'),savedAccount('1331'),JSON.stringify({'1331':{verified:88}}))`);
check(`accountWrites.length===3&&accountWrites[2].value.discTargets['1331'].verified===88&&!local.discTargets['1501']`,'The newest split reservations override older local data on restore');
run(`receive(accountSnapshot('1000000001'))`);
check(`accountWrites.length===3&&local.challengeHistory.length===1`,'Identical records do not trigger more saves');
run(`local.discOptimizer={last:{builds:'x'.repeat(1000000)},plans:{'1501':{protection:'known'}}};save()`);
check(`accountWrites[3].value.discOptimizer.plans['1501'].protection==='known'&&!accountWrites[3].value.discOptimizer.last&&accountWrites[3].value.discTargets['1331'].verified===88&&accountWrites[3].value.challengeHistory.length===1`,'The optional solver cache can be omitted while keeping the selected plan, history and reservations');
console.log('6 account restore and persistence checks passed; '+checks+' total UI checks passed');

const arcadeStart=checks;
run(`const arcadeCalls=[];Eridu.daily=(action,plan)=>arcadeCalls.push({action,...JSON.parse(plan)});
 state.session='connected';sessionReady=true;gameObservation={phase:'menu'};tab='Today';closeModal();render();`);
check(`['Do Dailies','Do Weeklies','Snake Duel'].every(x=>$('#content').innerHTML.includes(x))`,
 'Snake Duel is available alongside the existing Today routines');
run(`showArcadePlan();showArcadePlan(10)`);
check(`$('#modal-title').textContent==='Solo Snake Duel'&&['1 Round','5 Rounds','10 Rounds','startArcade(10)','Collect 300 Items','results screen'].every(x=>$('#modal-body').innerHTML.includes(x))&&!arcadeCalls.length`,
 'Choosing solo round count does not start gameplay');
run(`startArcade('5');startArcade(-1);startArcade(100);state.session='disconnected';startArcade(1);state.session='connected';
 discPending=true;startArcade(1);discPending=false;discScan={running:true};startArcade(1);discScan={};
 gameObservation.automation={running:true,at:Date.now(),action:'weekly'};startArcade(1);stopArcade();`);
check(`!arcadeCalls.length`,'Requires a connected game, supported count and no scanner or competing routine');
run(`gameObservation.automation={};for(const rounds of [1,5,10]){showArcadePlan(rounds);startArcade(rounds);startArcade(rounds);}`);
check(`arcadeCalls.length===3&&arcadeCalls.map(x=>x.rounds).join()==='1,5,10'&&arcadeCalls.every(x=>x.action==='arcade'&&Object.keys(x).length===2)&&!$('#modal').open`,
 'A single explicit start sends only the chosen number of rounds');
run(`gameObservation.automation={id:'snake-1',running:true,at:Date.now(),action:'arcade',arcadeAccount:state.uid,step:'<test>',rounds:10,roundsDone:2,pickups:1,elapsedMs:47000};
 updateDailyRun();showDailyPlan();showWeeklyPlan();showArcadePlan();discRequest('scan');`);
check(`!$('#modal').open&&!discPending&&arcadeCalls.length===3`,
 'Other routines and the full-screen setup stay closed during a live round');
check(`['0m 47s Elapsed','2/10 Finished','Est. Items 1','&lt;test&gt;','stopArcade()'].every(x=>$('#daily-active').innerHTML.includes(x))&&!$('#daily-active').innerHTML.includes('Battery')`,
 'Progress shows completed results, estimated pickups and the dedicated Stop action');
run(`gameObservation.automation.roundsDone=3;gameObservation.automation.pickups=2;updateDailyRun();stopArcade();`);
check(`$('#daily-active').innerHTML.includes('3/10 Finished')&&$('#daily-active').innerHTML.includes('Est. Items 2')&&arcadeCalls.at(-1).action==='stop'`,
 'Live updates include changing pickups and confirmed rounds within a second');
run(`gameObservation.automation.at=Date.now()-12000;updateDailyRun();stopArcade();showArcadePlan();`);
check(`$('#daily-active').hidden&&arcadeCalls.length===4&&$('#modal-body').innerHTML.includes('Last Session · 3/10 Finished · Est. Items 2')`,
 'Interrupted sessions stay stopped and preserve a labeled estimate');
check(`!arcadeMini({rounds:0,roundsDone:42}).includes('NaN')&&arcadeMini({}).includes('Est. Items —')`,
 'Missing pickup estimates stay unknown');
run(`closeModal();gameObservation.automation={id:'snake-2',action:'arcade',arcadeAccount:state.uid,state:'complete',message:'Snake Duel Complete',rounds:5,roundsDone:5,pickups:4};updateDailyRun();`);
check(`$('#toast').textContent==='Snake Duel · 5/5 Finished · Est. Items 4'`,
 'The completion notice describes the session, without claiming the achievement was unlocked');
run(`showArcadePlan();`);
check(`$('#modal-body').innerHTML.includes('High Score')&&$('#modal-body').innerHTML.includes('startArcade(1)')&&!$('#modal-body').innerHTML.includes('Play For Score')`,
 'Item Collection remains the default when opening Snake Duel');
run(`const scoreCallsAtStart=arcadeCalls.length;showArcadePlan(10,true);startArcade(5,true);startArcade(1,'true');`);
check(`arcadeCalls.length===scoreCallsAtStart&&['World Devourer','30,000,000 Points','One Full Round','Experimental','startArcade(1,true)'].every(x=>$('#modal-body').innerHTML.includes(x))&&
 !/Est. Items|Last Session|10 Rounds|Collect 300/.test($('#modal-body').innerHTML)`,
 'Switching modes does not start a game, replay an item session or accept multiple high-score rounds');
run(`startArcade(1,true);startArcade(1,true);`);
check(`arcadeCalls.length===scoreCallsAtStart+1&&JSON.stringify(arcadeCalls.at(-1))==='{"action":"arcade","rounds":1,"scoreRun":true}'`,
 'The high-score start sends a single explicit one-round plan');
run(`gameObservation.automation={id:'snake-3',action:'arcade',arcadeAccount:state.uid,state:'running',running:true,step:'Playing For Score',
 at:Date.now(),elapsedMs:67000,rounds:1,roundsDone:0,scoreRun:true,arcadeScore:15000000,arcadeLength:31};updateDailyRun();`);
check(`['1m 7s Elapsed','Est. Score 15,000,000 / 30M','Peak Length ~31','width:50%','stopArcade()'].every(x=>$('#daily-active').innerHTML.includes(x))&&!/Est. Items|Finished|Battery/.test($('#daily-active').innerHTML)`,
 'Score progress tracks the 30M target, elapsed time and peak length');
run(`gameObservation.automation.arcadeScore=32000000;gameObservation.automation.arcadeLength=33;updateDailyRun();`);
check(`['Est. Score 32,000,000','Peak Length ~33','width:100%'].every(x=>$('#daily-active').innerHTML.includes(x))`,
 'Score-only changes update immediately, clamping the bar but preserving the displayed number');
check(`arcadeMini({scoreRun:true,arcadeScore:-1,arcadeLength:0}).includes('Est. Score —')&&!arcadeMini({scoreRun:true}).includes('NaN')`,
 'Invalid or unreadable estimates do not imply a zero score');
run(`stopArcade();gameObservation.automation={...gameObservation.automation,state:'stopped',running:false,message:'Stopped By You'};updateDailyRun();showArcadePlan(1,true);`);
check(`arcadeCalls.at(-1).action==='stop'&&$('#toast').textContent==='Stopped By You'&&!$('#modal-body').innerHTML.includes('Last Run')`,
 'Stopping a score attempt reports the stop without publishing a completed round');
run(`gameObservation.automation={...gameObservation.automation,state:'complete',roundsDone:1,message:'Snake Duel Complete'};updateDailyRun();showArcadePlan(1,true);`);
check(`$('#toast').textContent==='Snake Duel · Est. Score 32,000,000 · Peak Length ~33'&&$('#modal-body').innerHTML.includes('Last Run · Est. Score 32,000,000 · Peak Length ~33')`,
 'A confirmed result shows only the observed score and peak, without promising an achievement');
run(`showArcadePlan();`);
check(`!$('#modal-body').innerHTML.includes('Last Run')&&!$('#modal-body').innerHTML.includes('Last Session')`,
 'The default item mode never presents a score run as an item session');
run(`gameObservation.automation.arcadeAccount='another';showArcadePlan(1,true)`);
check(`!$('#modal-body').innerHTML.includes('Last Run')`,'An older account’s status is hidden');
run(`const sample={action:'arcade',arcadeAccount:state.uid,scoreRun:true,state:'complete',roundsDone:1,arcadeScore:200000,id:'other-round'};
 rememberArcadeScore(sample);rememberArcadeScore(sample);
 rememberArcadeScore({...sample,id:'early',state:'stopped'});
 rememberArcadeScore({...sample,id:'another',arcadeAccount:'another'});`);
check(`arcadeConsistency()==='Last 2 · Median 16,100,000 · Low 200,000 · 30M 1/2'`,'Completed rounds only, deduplicated within one account');
run(`for(let i=1;i<=11;i++)rememberArcadeScore({...sample,id:'sample-'+i,arcadeScore:i*1000})`);
check(`arcadeConsistency()==='Last 10 · Median 6,500 · Low 2,000 · 30M 0/10'`,'Only the last ten scores count');
check(`arcadeMini({step:'Playing For Score',scoreRun:true,message:'Finding An Exit'}).includes('Finding An Exit')`,'Live intent comes from the current route');
console.log((checks-arcadeStart)+' Snake Duel checks passed, '+checks+' total UI checks passed');
