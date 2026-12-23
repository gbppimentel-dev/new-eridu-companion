'use strict';
// Node-only orchestration checks. Use the actual optimizer and gear adapter
// with a private in-memory message port in place of the numerical worker.
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const source = file => fs.readFileSync(path.join(__dirname,'..','assets',file),'utf8');
const catalog = vm.runInNewContext(source('catalog.js') + ';CATALOG');

const rose = 'Thorned Rose', wood = 'Woodpecker Electro', other = 'Swing Jazz';
const mains = ['HP','ATK','DEF','CRIT Rate','Fire DMG Bonus','Impact'];
const claret = '1611', koleda = '1101', rina = '1211';
const alice = '1401', aria = '1501', nangong = '1511';
const name = id => catalog.locs[catalog.avatars[id].Name];
function disc(slot, set, extra = {}) {
  return {
    set, slot, main:mains[slot-1], rarity:'S', level:15,
    subs:[{key:'ATK%',value:6},{key:'PEN',value:18},{key:'DEF%',value:9.6},{key:'CRIT DMG',value:9.6}],
    ...extra
  };
}
function detail(id, items) {
  return {state:'ready',data:{avatar_list:[{
    id:Number(id), name_mi18n:name(id), level:60, rank:0, equip:items,
    weapon:{id:catalog.avatars[id].WeaponId,level:60,star:1},
    skills:[0,1,2,3,5,6].map(skill_type=>({skill_type,level:skill_type===5?7:12})),
    privateField:'never-transfer-this'
  }]}};
}
function fixture() {
  const discs = [
    ...mains.map((_,i)=>disc(i+1,i<4?rose:wood)),
    disc(4,other,{main:'HP%',locked:true}), disc(5,other,{trash:true}),
    disc(6,other,{level:3,subs:[{key:'ATK%',value:3},{key:'PEN',value:9},
      {key:'DEF%',value:4.8},{key:'CRIT DMG',value:4.8}]}),
    disc(2,other)
  ];
  const roster = [claret,koleda,rina].map(id=>({id:Number(id),level:60,name_mi18n:name(id)}));
  const sections = {
    roster:{data:{avatar_list:roster}},
    ['agent:'+claret]:detail(claret,discs.slice(0,6)),
    ['agent:'+koleda]:detail(koleda,[discs[9]])
  };
  return {discs,roster,sections};
}

function harness() {
  const {discs,roster,sections} = fixture();
  const frames = [], messages = [], calls = [], tasks = new Map();
  let now = 1000000, nextTask = 0, saves = 0, closes = 0;
  function tick(ms) {
    const end = now + ms;
    while (true) {
      const next = [...tasks].sort((a,b)=>a[1].at-b[1].at)[0];
      if (!next || next[1].at > end) break;
      const [id,task] = next;
      tasks.delete(id);
      now = task.at;
      task.fn();
    }
    now = end;
  }
  // Model asynchronous frame loading and the later "online" notification
  // independently. Send stale callbacks deliberately after a frame is removed.
  class MessageChannel {
    constructor() {
      const app = this.port1 = {
        close(){this.closed=true;},
        postMessage(data) {
          assert.ok(!this.closed,'posting to closed solver');
          messages.push(structuredClone(data));
        }
      };
      this.port2 = {
        get closed(){return !!app.closed;},
        deliver(data){app.onmessage({data:structuredClone(data)});}
      };
    }
  }
  const document = {
    createElement(tag) {
      assert.equal(tag,'iframe');
      const frame = {
        setAttribute(k,v){this[k]=v;},
        remove(){this.removed=true;},
        contentWindow:{postMessage(message,_,ports) {
          assert.equal(message,'optimizer-port');
          assert.equal(ports.length,1);
          frame.port = ports[0];
        }}
      };
      return frame;
    },
    body:{appendChild(frame) {
      assert.equal(frame.src,'optimizer-host.html');
      assert.equal(frame.hidden,true);
      assert.match(frame.sandbox,/allow-scripts/);
      frames.push(frame);
    }}
  };
  const routine = {running:false};
  const env = {
    document,MessageChannel,CATALOG:catalog,
    Date:class extends Date { static now(){return now;} },
    setTimeout(fn,delay){tasks.set(++nextTask,{fn,at:now+delay});return nextTask;},
    clearTimeout(id){tasks.delete(id);},
    state:{uid:'synthetic-account-one',sections},local:{},modalAgent:null,
    discScan:{discs,complete:true,updated:100,running:false},
    routineStatus:()=>routine,arr:x=>Array.isArray(x)?x:[],fmt:String,
    ownedAgents:()=>roster,liveAgents:()=>[],aid:a=>String(a.id),
    agentById:id=>({id}),nameOf:a=>name(a.id),
    connected:()=>true,section:key=>env.state.sections[key]||{},
    native:(...args)=>calls.push(args),save:()=>saves++,closeModal:()=>closes++,
    paintOptimizer(){}
  };
  env.window=env;
  vm.createContext(env);
  for(const file of ['optimizer-gear.js','optimizer-checks.js','optimizer.js'])
    vm.runInContext(source(file),env,{filename:file});
  const current = ()=>frames.at(-1);
  const latest = ()=>messages.at(-1);
  const send = (type,extra={},id=latest()?.id)=>current().port.deliver({type,id,...extra});
  const online = () => {
    current().onload();
    current().port.deliver({type:'online'});
  };
  const ready = (version='synthetic-v1') => {
    if(!current().port)online();
    const job=latest();
    assert.equal(job.type,'prepare');
    send('ready',{
      version,objectives:[{key:'atk'},{key:'crit_'},{key:'anomMas'}],defaultObjective:'atk',
      current:{score:100,stats:{atk:100},ids:job.agent.equipped.map(d=>d.id)}
    });
    assert.equal(env.optimizerState().preparing,false);
  };
  return {
    env,calls,messages,frames,current,latest,routine,tick,send,online,ready,
    action:env.optimizerAction,ui:()=>structuredClone(env.optimizerState()),
    pending:()=>tasks.size,saves:()=>saves,closes:()=>closes
  };
}

function testPlanAndResults() {
  const h=harness(), {ui,action,env,send}=h;
  action('open',claret);
  assert.equal(ui().preparing,true);
  assert.equal(h.messages.length,0);
  action('run');
  assert.equal(h.messages.length,0,'cannot search before the host is online');
  h.online();
  assert.equal(h.latest().agent.key,'Claret');
  assert.equal(h.latest().agent.weapon.key,'CrimsonThirst');
  assert.equal(h.latest().agent.matched,6);
  h.ready();
  assert.equal(ui().baseline.score,100);
  assert.equal(ui().objective,'atk');
  assert.equal(ui().available,8,'discarded and other-agent equipment excluded');
  assert.equal(ui().protectedCount,1);
  action('protection','team');
  assert.equal(ui().available,9);
  assert.equal(ui().protectedCount,0);
  action('mates',[koleda]);
  assert.equal(h.latest().team[0].key,'Koleda');
  assert.equal(ui().available,8,'teammate discs stay reserved');
  assert.equal(ui().protectedCount,1);
  const earlier = h.latest();
  action('objective','crit_');
  send('ready',{objectives:[{key:'outdated'}]},earlier.id);
  assert.equal(ui().preparing,true,'older request cannot replace the current one');
  h.ready();
  assert.equal(ui().objective,'crit_');
  action('mode','full');
  action('excludeLocked',true);
  action('levelMin',12);
  action('sets',[{name:rose,count:4},{name:wood,count:2}]);
  action('main',{4:'CRIT Rate',5:'Fire DMG Bonus',6:'Impact'});
  action('minimum',{'CRIT Rate':50,'Anomaly Mastery':100,'Energy / s':1});
  assert.equal(ui().available,6);
  action('run');
  const job=h.latest();
  assert.equal(job.type,'run');
  assert.equal(job.mode,'full');
  assert.equal(job.objective,'crit_');
  assert.deepEqual(job.pattern,[4,2]);
  assert.deepEqual(job.sets,{ThornedRose:4,WoodpeckerElectro:2});
  assert.deepEqual(job.minimum,{crit_:50,anomMas:100,enerRegen:1});
  assert.deepEqual(job.discs.map(d=>d.index),[0,1,2,3,4,5]);
  assert.doesNotMatch(JSON.stringify(job),/never-transfer-this|synthetic-account-one/);
  assert.equal(h.calls.length,0);
  assert.ok(h.saves()>0);
  action('agent',koleda);
  action('run');
  assert.equal(ui().agentId,claret);
  assert.equal(h.latest().id,job.id);
  send('progress',{total:100,remaining:75});
  assert.equal(ui().progress,0.25);
  send('progress',{total:0,remaining:0});
  assert.equal(ui().progress,0);
  const ids=job.discs.map(d=>d.id);
  send('result',{
    version:'synthetic-v1',
    current:{score:100,ids},
    builds:[
      {score:Infinity,ids},
      {score:999,ids:ids.slice(1)},
      {score:888,ids:[ids[0],...ids.slice(0,5)]},
      {score:777,ids:['missing',...ids.slice(1)]},
      {score:120,ids:ids.slice().reverse(),stats:{crit_:50,atk:120,anomMas:104,hp:NaN}}
    ]
  });
  const result=ui();
  assert.equal(result.running,false);
  assert.equal(result.progress,1);
  assert.equal(result.error,'');
  assert.equal(result.results.length,1);
  assert.deepEqual(result.results[0].stats,{'CRIT Rate':50,ATK:120,'Anomaly Mastery':104});
  assert.deepEqual(result.results[0].sets,{[rose]:4,[wood]:2});
  assert.deepEqual(result.results[0].discs.map(d=>d.slot),[1,2,3,4,5,6]);
  assert.ok(result.results[0].discs.every(d=>d.owner==='Claret'));
  h.tick(100); // post-search check for agent updates
  assert.equal(h.pending(),0);
  env.optimizerClosed();
  assert.equal(h.current().removed,true);
  // A fresh runtime has no in-memory result. Restore from the account's
  // serialized plan and check engine versions before reusing old builds.
  for (const [version,expected] of [['synthetic-v1',1],['synthetic-v2',0]]) {
    const reloaded=harness();
    reloaded.env.local=JSON.parse(JSON.stringify(env.local));
    reloaded.action('open');
    reloaded.ready(version);
    assert.equal(reloaded.ui().results.length,expected);
  }
  action('open');
  h.ready();
  assert.equal(ui().mode,'full');
  assert.deepEqual(ui().mates,[koleda]);
  assert.equal(ui().minimum['CRIT Rate'],50);
  env.discScan.updated++;
  env.optimizerDataChanged();
  h.tick(100);
  assert.equal(ui().results.length,0,'new scan invalidates previous results');
}

function testAgents() {
  const h=harness(), {action,ui,env}=h;
  action('open',claret);
  h.ready();
  action('levelMin',9);
  action('agent',rina);
  assert.deepEqual(h.calls,[['agent',rina]]);
  assert.match(ui().gearText,/Preview/);
  h.ready();
  assert.equal(ui().baseline,null,'unverified builds have no current comparison');
  assert.equal(ui().levelMin,1);
  const priorCount=h.messages.length;
  env.state.sections['agent:'+rina]=detail(rina,[]);
  env.optimizerDataChanged();
  env.optimizerDataChanged();
  h.tick(99);
  assert.equal(h.messages.length,priorCount);
  h.tick(1);
  assert.equal(h.messages.length,priorCount+1);
  assert.equal(h.latest().agent.weapon.key,'WeepingCradle');
  assert.equal(h.calls.length,1);
  h.ready();
  action('agent',claret);
  assert.equal(ui().levelMin,9,'plans belong to the chosen agent');
  h.ready();
  action('run');
  const count=h.messages.length;
  env.state.uid='synthetic-account-two';
  h.send('result',{builds:[{ids:h.latest().discs.slice(0,6).map(d=>d.id),score:123}]});
  assert.equal(ui().results.length,0);
  action('run');
  assert.equal(h.messages.length,count);
  env.optimizerAccountChanged();
  assert.equal(h.closes(),1);
  assert.equal(h.current().port.closed,true);
  assert.equal(ui().agentId,'');
  assert.equal(ui().running,false);
  assert.equal(h.pending(),0);
}

function priorityFixture() {
  const h=harness(), {env}=h;
  vm.runInContext(source('build-tracker.js'),env,{filename:'build-tracker.js'});
  const sections=env.state.sections, roster=sections.roster.data.avatar_list;
  roster.splice(0,roster.length,...[alice,aria,nangong].map(id=>({id:Number(id),level:60,name_mi18n:name(id)})));
  const first=mains.map((_,i)=>disc(i+1,rose)), second=mains.map((_,i)=>disc(i+1,wood));
  env.discScan.discs=[...first,...second];
  const equip=(id,items,at)=>{sections['agent:'+id]={...detail(id,items),at};};
  equip(aria,[],10);
  equip(nangong,[],10);
  const claim=(items,verified=100)=>({...env.makeGearTarget(items,'ATK'),verified});
  env.local.discTargets={};
  return {...h,first,second,equip,claim};
}

function testVerifiedPriority() {
  const h=priorityFixture(), {env,action,ui,first,second,equip,claim}=h;
  const targets=env.local.discTargets;
  targets[alice]=claim(first);
  equip(alice,first,100);
  equip(aria,[first[1]],200); // Former holder's newer response still shows Alice's only slot 2.
  env.discScan.discs.push(structuredClone(first[0]));
  action('open',aria);
  h.ready();
  assert.equal(ui().protectedCount,6,'one copy per verified slot, including the stale current-owner match');
  assert.equal(ui().available,7,'Alice’s already matched pieces are not reserved twice');
  action('main',{4:'ATK%'});
  assert.equal(ui().protectedCount,6,'count protection before other filters');
  action('main',{});
  action('run');
  assert.deepEqual(h.latest().discs.map(d=>d.index),[6,7,8,9,10,11,12],'the spare identical copy is eligible');
  action('stop');
  action('protection','team');
  assert.equal(ui().available,13,'explicitly opting out also releases verified holds');
  targets[aria]=claim(second);
  delete env.state.sections['agent:'+alice];
  delete env.state.sections['agent:'+aria];
  env.discScan.updated++;
  env.discScan.discs.reverse();
  action('agent',nangong);
  h.ready();
  assert.equal(ui().protectedCount,12,'new agent defaults to protection, even without cached gear after rescanning');
  assert.equal(ui().available,1);
  action('run');
  assert.match(ui().error,/slots 2, 3, 4, 5, 6/i,'never borrow from a verified build to fill missing slots');
  targets[aria]=claim(first,0);
  env.optimizerDataChanged();h.tick(100);h.ready();
  assert.equal(ui().protectedCount,6,'unverified replacement releases the previous build');
  targets[aria].verified=300;
  env.optimizerDataChanged();h.tick(100);h.ready();
  assert.equal(ui().protectedCount,7,'two verified agents can protect both identical copies');
  delete targets[aria];
  env.optimizerDataChanged();h.tick(100);h.ready();
  assert.equal(ui().protectedCount,6,'untracking releases its own copy only');
  action('agent',alice);
  h.ready();
  assert.equal(ui().protectedCount,0,'agents can reuse their own verified gear');
}

function testProtectionModes() {
  const h=priorityFixture(), {env,action,ui,first,second,equip,claim}=h;
  equip(alice,first,100);
  equip(aria,[first[4]],200);
  // A newer but stale reply still gives Alice's second disc to Nangong.
  // Her other five pieces should be available to Aria in verified mode.
  equip(nangong,second.map((d,i)=>i===1?first[i]:d),300);
  env.local.discTargets[alice]=claim(first);
  env.local.discTargets[nangong]=claim(second,0);
  action('open',aria);h.ready();
  assert.equal(ui().protection,'known');
  assert.equal(ui().protectedCount,11);
  action('protection','verified');
  assert.equal(ui().protectedCount,6);
  assert.equal(ui().available,6);
  action('run');
  assert.equal(h.latest().type,'run','a mode switch does not consume the first Find Builds tap');
  assert.deepEqual(h.latest().discs.map(d=>d.index),[6,7,8,9,10,11]);
  assert.equal(h.latest().discs.filter(d=>d.location==='NangongYu').length,5);
  action('stop');
  action('mates',[nangong]);h.ready();
  assert.equal(ui().protectedCount,11,'verified mode also protects unverified teammates');
  action('protection','team');
  assert.equal(ui().protectedCount,6,'team mode only protects actual teammates');
  action('mates',[alice]);h.ready();
  assert.equal(ui().protectedCount,6,'teammate verification also covers pieces still showing stale former holders');
  action('protection','verified');
  assert.equal(ui().protectedCount,6,'overlapping teammate and verified claims do not double-count');
  action('agent',nangong);h.ready();
  assert.equal(ui().protection,'known','protection belongs to one plan');
  action('agent',aria);h.ready();
  assert.equal(ui().protection,'verified');
  action('protection','not-a-mode');
  assert.equal(ui().protection,'known','bad actions revert to the safest setting');
  assert.equal(ui().protectedCount,11);
}

function testProtectionMigration() {
  for(const [plan,expected] of [
    [{excludeEquipped:false},'team'], [{excludeEquipped:true},'known'],
    [{excludeEquipped:0},'known'], [{protection:'verified',excludeEquipped:false},'verified'],
    [{protection:'invalid',excludeEquipped:false},'known'], [{protection:null},'known']
  ]){
    const h=harness();
    h.env.local.discOptimizer={plans:{[claret]:plan}};
    h.action('open',claret);h.ready();
    assert.equal(h.ui().protection,expected);
    assert.equal(h.ui().protectedCount,expected==='known'?1:0);
    assert.ok(!Object.hasOwn(plan,'excludeEquipped'));
    h.action('levelMin',12);
    assert.equal(h.env.local.discOptimizer.plans[claret].protection,expected);
  }
}

function testProtectionInvalidation() {
  const h=priorityFixture();
  h.action('open',aria);h.ready();h.action('run');
  const builds=[{score:150,ids:h.latest().discs.slice(0,6).map(d=>d.id)}];
  h.send('result',{version:'synthetic-v1',builds});
  assert.equal(h.ui().results.length,1);
  h.env.optimizerClosed();
  const restored=priorityFixture();
  restored.env.local=structuredClone(h.env.local);
  restored.env.local.discTargets[alice]=restored.claim(restored.first);
  restored.action('open',aria);restored.ready();
  assert.equal(restored.ui().protectedCount,6);
  assert.equal(restored.ui().results.length,0,'Last Builds must not restore newly reserved discs');
  for(const delay of [0,100]){
    const g=priorityFixture();
    g.equip(nangong,g.first,200);
    g.action('open',aria);g.ready();g.action('protection','verified');g.action('run');
    const frame=g.current(), id=g.latest().id;
    g.env.local.discTargets[alice]=g.claim(g.first);
    g.env.optimizerDataChanged();g.tick(delay);
    frame.port.deliver({type:'result',id,version:'synthetic-v1',builds});
    assert.ok(frame.removed && frame.port.closed);
    assert.equal(g.ui().running,false);
    assert.equal(g.ui().results.length,0,'stale results must not appear even before the debounce fires');
    assert.equal(g.env.local.discOptimizer.last,undefined);
    g.ready();g.action('run');
    assert.deepEqual(g.latest().discs.map(d=>d.index),[6,7,8,9,10,11]);
    g.send('result',{version:'synthetic-v1',builds});
    assert.equal(g.ui().results.length,0,'reject builds outside the current eligible pool');
  }
  const t=priorityFixture();
  t.action('open',aria);t.ready();t.action('protection','team');t.action('run');
  t.env.local.discTargets[alice]=t.claim(t.first);
  t.env.optimizerDataChanged();t.tick(100);
  assert.equal(t.ui().running,true,'a verification cannot disrupt a team-only search with unchanged coverage');
}

function testBlockedSetSlots(){
  const h=priorityFixture(), {env,action,ui,equip,claim}=h;
  const star='Shining Aria',melody="Phaethon's Melody",yuzu='1411';
  const make=(slot,set)=>disc(slot,set,slot===4?{main:'Anomaly Proficiency'}:
    slot===5?{main:'Ether DMG Bonus'}:slot===6?{main:'Anomaly Mastery'}:{});
  const six=set=>mains.map((_,i)=>make(i+1,set));
  const a=six(star), b=six(melody), c=six(wood);
  env.discScan.discs=[...a,...b,...c];
  equip(nangong,[a[1]],210);
  env.local.discTargets[yuzu]=claim([b[1],...six(rose).filter(d=>d.slot!==2)]);
  action('open',aria);h.ready();
  action('mates',[nangong]);h.ready();
  action('mode','full');
  action('main',{4:'Anomaly Proficiency',5:'Ether DMG Bonus',6:'Anomaly Mastery'});
  action('sets',[{name:star,count:4},{name:melody,count:2}]);
  for(const protection of ['known','verified']){
    action('protection',protection);
    action('run');
    const s=ui();
    assert.equal(s.available,10,'unrelated sets cannot fill the selected 4+2 plan');
    assert.deepEqual(s.counts,[2,0,2,2,2,2]);
    assert.match(s.diagnosis.title,/slot 2/i);
    assert.match(s.diagnosis.rows[0].detail,/Nangong Yu.*Teammate/);
    assert.match(s.diagnosis.rows[1].detail,/Yuzuha.*Verified/);
    assert.equal(s.diagnosis.alternative.value[1].name,'');
    assert.equal(s.diagnosis.alternative.value[0].name,star);
    assert.equal(h.latest().type,'prepare','do not send an impossible plan to the solver');
  }
  const replacement=ui().diagnosis.alternative;
  action(replacement.key,replacement.value);
  action('run');
  assert.equal(h.latest().type,'run');
  assert(h.latest().discs.every(d=>d.index!==1&&d.index!==7));
  action('stop');
  action('sets',[{name:star,count:4},{name:melody,count:2}]);
  action('protection','team');action('run');h.online();
  const ids=[6,7,2,3,4,5].map(n=>'disc_'+n);
  h.send('result',{builds:[{score:99,ids}]});
  const borrowed=ui().results[0].discs[1];
  assert.equal(borrowed.verifiedOwner,'Yuzuha');
  assert.equal(borrowed.borrowed,true);
  action('minimum',{'CRIT Rate':60});action('run');
  h.send('result',{builds:[],shortfall:{reason:'minimum',key:'crit_',required:60,attainable:44.5,exact:true}});
  assert.match(ui().diagnosis.title,/15.5/);
  assert.match(ui().diagnosis.rows[0].detail,/44.5%/);
  assert.match(ui().diagnosis.rows[0].stat,/60%/);
  action('minimum',{});action('run');
  h.send('result',{builds:[{score:89,ids:[6,7,8,3,4,5].map(n=>'disc_'+n)}]});
  assert.equal(ui().results.length,0,'reject a 3+3 response for a 4+2 request');
}

function testLayoutReasons(){
  const h=harness(), {env,ui,action}=h;
  const a='Fanged Metal',b='Chaos Jazz',c='Shining Aria';
  env.discScan.discs=[disc(1,a),disc(2,a),disc(1,b),disc(2,b),disc(3,c),disc(4,c),disc(5,c),disc(6,c)];
  action('open',claret);h.ready();action('sets',[a,b,c].map(name=>({name,count:2})));
  action('run');assert.match(ui().error,/Overlap/);
  action('sets',[]);action('main',{6:'Energy Regen'});action('run');
  assert.match(ui().diagnosis.rows[0].stat,/Energy Regen/);
  assert.match(ui().diagnosis.rows[0].detail,/Impact/);
  action('main',{});action('mode','quick');action('run');
  h.send('result',{builds:[],shortlisted:true});
  assert.equal(ui().diagnosis.alternative.value,'full');
}

function testStopAndTimeout() {
  const h=harness(), {action,ui}=h;
  action('open',claret);
  h.ready();
  action('run');
  const stale=h.current(), old=h.latest();
  action('stop');
  assert.ok(stale.removed && stale.port.closed);
  assert.equal(h.pending(),0);
  assert.equal(ui().running,false);
  action('run');
  assert.notEqual(h.current(),stale);
  h.online();
  stale.port.deliver({type:'error',id:old.id,message:'Late result'});
  assert.equal(ui().error,'');
  assert.equal(ui().running,true);
  h.tick(179999);
  h.send('progress',{total:100,remaining:50});
  h.tick(179999);
  assert.equal(ui().running,true,'progress resets stall timeout');
  h.tick(1);
  assert.equal(ui().running,false);
  assert.match(ui().error,/stall/i);
  assert.ok(h.current().removed);
  const loading=harness();
  loading.action('open',claret);
  loading.action('stop');
  loading.current().onload();
  assert.equal(loading.messages.length,0);
  assert.equal(loading.pending(),0);
}

function testRejectedPlans() {
  for(const [field,value,reason] of [
    ['main',{6:'No Such Main Stat'},/slot 6/i],
    ['levelMin',16,/slot/i],
    ['sets',[{name:wood,count:4}],/need 2 more woodpecker electro slots/i],
    ['sets',[{name:rose,count:2},{name:rose,count:2}],/distinct/],
    ['sets',[{name:'Unknown',count:2}],/distinct/],
    ['minimum',{'CRIT Rate':-1},/minimum/],
    ['minimum',{ATK:NaN},/minimum/],
    ['minimum',{'Unknown Stat':1},/minimum/],
    ['routine',true,/routine/],
    ['scanner',true,/routine/]
  ]) {
    const h=harness();
    h.action('open',claret);
    h.ready();
    if(field==='routine')h.routine.running=value;
    else if(field==='scanner')h.env.discScan.running=value;
    else h.action(field,value);
    h.action('run');
    assert.match(h.ui().error,reason,field);
    assert.equal(h.messages.filter(job=>job.type==='run').length,0);
    assert.equal(h.ui().running,false);
  }
}

testBlockedSetSlots();
testLayoutReasons();
testPlanAndResults();
testAgents();
testVerifiedPriority();
testProtectionModes();
testProtectionMigration();
testProtectionInvalidation();
testStopAndTimeout();
testRejectedPlans();
console.log('Optimizer controller passed plans, filters, verified disc protection, account changes, results, stop and timeout checks.');
