/** Account-free smoke and correctness tests of the actual minified Worker. */
import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'
import vm from 'node:vm'

const source=readFileSync(new URL('../../assets/optimizer-engine.js',import.meta.url),'utf8')
assert(source.includes('2c13fc40c4694fd8beae513493c4c8a7537173c6'))
assert.doesNotMatch(source,/\b(fetch|importScripts|XMLHttpRequest|WebSocket)\s*\(/)
const messages=[]
const self={postMessage(msg){messages.push(structuredClone(msg))}}
vm.runInNewContext(source,{self})
const agent={
  key:'Claret',level:60,promotion:5,core:6,mindscape:0,potential:0,
  skills:{basic:12,special:12,dodge:12,chain:12,assist:12},equipped:[]
}
const team=[{...agent,key:'Rina'},{...agent,key:'Koleda'}]
const names=['WoodpeckerElectro','HormonePunk','SoulRock']
function piece(slot,variant) {
  return {
    slotKey:String(slot),setKey:names[variant%names.length],level:15,id:'d'+slot+'_'+variant,rarity:'S',
    mainStatKey:['hp','atk','def','atk_','electric_dmg_','enerRegen_'][slot-1],
    substats:[
      {key:'crit_',upgrades:variant%3+1},
      {key:'crit_dmg_',upgrades:4-variant%3},
      {key:'pen',upgrades:2},
      {key:'anomProf',upgrades:1}
    ],lock:false,trash:false,location:''
  }
}
const discs=Array.from({length:18},(_,i)=>piece(i%6+1,Math.floor(i/6)))
let number=0
function request(opts={},expected=opts.type==='prepare'?'ready':'result') {
  const id=++number
  messages.length=0
  self.onmessage({data:structuredClone({id,type:'run',agent,team,discs,limit:3,...opts})})
  const last=messages.at(-1)
  assert.equal(last.type,expected,last.message)
  assert(messages.every(m=>m.id===id))
  if(expected==='result') {
    assert(messages.some(m=>m.type==='progress' && m.remaining<=m.total))
    assert.equal(last.computed+last.skipped,last.total)
    for(const [i,b] of last.builds.entries()) {
      assert(Number.isFinite(b.score))
      assert(i===0 || b.score<=last.builds[i-1].score+1e-8)
      assert.equal(new Set(b.ids).size,6)
      assert(b.ids.every((id,index)=>id.startsWith('d'+(index+1)+'_')))
    }
  }
  return last
}
const ready=request({type:'prepare'})
assert.equal(ready.defaultObjective,'BasicAttackBloodbloomOathStarforging_2')
assert(ready.objectives.some(o=>o.key==='UltimateBloodbloomOathTrialAfterTrial_0'))
assert(!ready.objectives.some(o=>o.key==='sheerForce'||o.key==='enerRegen'||o.key.startsWith('DefensiveAssist')))
assert(ready.objectives.some(o=>o.label==='Disorder DMG Electric'))
for(const [key,goal] of Object.entries({Koleda:'dazeInst',Rina:'pen_',Caesar:'impact',Lucia:'hp',Zhao:'hp',Remielle:'anomalyBuildupInst'})) {
  const setup=request({type:'prepare',agent:{...agent,key},team:[]})
  assert.equal(setup.defaultObjective,goal)
  assert.ok(setup.objectives.some(o=>o.key===goal))
}
assert(ready.objectives.some(o=>o.experimental && o.key.startsWith('EXSpecialAttack')))
assert(ready.stats.find(s=>s.key==='crit_').percent)
const empty=request({type:'prepare',agent:{...agent,key:'Anby'},team:[]})
const weapon={key:'DemaraBatteryMarkII',level:60,modification:5,phase:1}
const armed=request({type:'prepare',agent:{...agent,key:'Anby',weapon},team:[]})
assert(armed.current.stats.atk>empty.current.stats.atk)
const full=request({mode:'full'})
assert.equal(full.total,3**6)
assert.equal(full.builds.length,3)
const best=full.builds[0]
const equipped=best.ids.map(id=>discs.find(d=>d.id===id))
const direct=request({type:'prepare',agent:{...agent,equipped}})
assert.deepEqual(direct.current,best)
assert.equal(request({mode:'quick'}).builds[0].score,best.score)
const atk=request({objective:'atk'})
assert.equal(atk.builds[0].score,atk.builds[0].stats.atk)
assert(atk.builds[0].stats.atk>ready.current.stats.atk)
const crit=request({objective:'crit_'})
assert.equal(crit.builds[0].score,crit.builds[0].stats.crit_)
assert(crit.builds[0].score>40)
const minimum=request({minimum:{crit_:40,enerRegen_:60}})
assert(minimum.builds.length)
assert(minimum.builds.every(b=>b.stats.crit_>=40 && b.stats.enerRegen_>=60))
const impossibleAtk=request({minimum:{atk:999999}})
assert.equal(impossibleAtk.builds.length,0)
assert.equal(impossibleAtk.shortfall.reason,'minimum')
assert.equal(impossibleAtk.shortfall.key,'atk')
assert.equal(impossibleAtk.shortfall.required,999999)
assert.equal(impossibleAtk.shortfall.exact,true)
assert(Math.abs(impossibleAtk.shortfall.attainable-atk.builds[0].stats.atk)<1e-6)
const impossibleCrit=request({minimum:{crit_:200}})
assert.equal(impossibleCrit.shortfall.required,200)
assert(Math.abs(impossibleCrit.shortfall.attainable-crit.builds[0].stats.crit_)<1e-6,'percentages in displayed units')
const counts=b=>names.map(set=>b.ids.filter(id=>discs.find(d=>d.id===id).setKey===set).length)
for(const sets of [{},{WoodpeckerElectro:2},{WoodpeckerElectro:4},{WoodpeckerElectro:4,SoulRock:2}]){
  const r=request({sets,pattern:[4,2]})
  assert(r.builds.length>0)
  for(const b of r.builds){
    const ns=counts(b)
    assert.deepEqual(ns.slice().sort(),[0,2,4])
    for(const [name,n] of Object.entries(sets))assert.equal(ns[names.indexOf(name)],n)
  }
}
const pairs=request({pattern:[2,2,2]})
assert(pairs.builds.length>0)
for(const b of pairs.builds)assert.deepEqual(counts(b),[2,2,2])

// Independently derive all legal layouts from a 2^6 grid. Evaluate each legal
// build through the regular calculator, without the pruning or partition code.
const choices=Array.from({length:6},(_,i)=>[piece(i+1,0),piece(i+1,i<4?1:2)])
const reference=[]
for(let mask=0;mask<64;mask++){
  const equipped=choices.map((slot,i)=>slot[(mask>>i)&1])
  const pieces=names.map(n=>equipped.filter(d=>d.setKey===n).length)
  const layout=pieces.filter(Boolean).sort((a,b)=>b-a).join('+')
  if(layout!=='4+2' && layout!=='2+2+2')continue
  const direct=request({type:'prepare',agent:{...agent,equipped}})
  reference.push({...direct.current,pieces,layout})
}
for(const [pattern,sets,minimum] of [
  [[4,2],{},{}], [[2,4],{WoodpeckerElectro:2},{}],
  [[4,2],{HormonePunk:4,SoulRock:2},{}], [[4,2],{WoodpeckerElectro:4},{crit_:42}],
  [[2,2,2],{},{}], [[2,2,2],{SoulRock:2},{}],
  [[2,2,2],{WoodpeckerElectro:2,SoulRock:2,HormonePunk:2},{crit_:5}],
  [[2,2,2],{InfernoMetal:2},{}]
]){
  const eligible=reference.filter(r=>r.layout===pattern.slice().sort((a,b)=>b-a).join('+')
    && Object.entries(sets).every(([set,count])=>r.pieces[names.indexOf(set)]===count)
    && Object.entries(minimum).every(([key,min])=>r.stats[key]>=min-1e-6))
    .sort((a,b)=>b.score-a.score)
  const result=request({discs:choices.flat(),mode:'full',limit:10,pattern,sets,minimum})
  assert.equal(result.builds.length,eligible.length)
  assert.equal(new Set(result.builds.map(b=>b.ids.join('|'))).size,result.builds.length)
  if(!Object.keys(minimum).length)assert.equal(result.computed,eligible.length)
  for(const [i,b] of result.builds.entries()){
    assert(Math.abs(b.score-eligible[i].score)<1e-5)
    assert(eligible.some(r=>r.ids.join('|')===b.ids.join('|')))
  }
}
const many=Array.from({length:12},(_,i)=>piece(1,i)).concat(discs.filter(d=>d.slotKey!=='1'))
const quick=request({discs:many,mode:'quick',pattern:[2,2,2]})
assert.equal(quick.original,12*3**5)
assert.equal(quick.total,10*3**5)
assert(quick.shortlisted && quick.builds.length)

// A wider bag can push the only viable piece out of a Quick shortlist.
// The retry must use the same team and constraints and only the supplied bag.
const aria={...agent,key:'Aria'}
const angels={agent:aria,team:['Sunna','NangongYu'].map(key=>({...agent,key})),objective:'anomalyDmgInst'}
function ariaPiece(slot,i=0) {
  return {...piece(slot,i),setKey:i?'ChaosJazz':'YunkuiTales',
    mainStatKey:['hp','atk','def','anomProf','ether_dmg_','anomMas_'][slot-1],
    substats:['crit_','crit_dmg_','pen',i && slot===2?'anomProf':'hp_'].map((key,j)=>({key,upgrades:j===3?5:1}))}
}
const hpPieces=Array.from({length:6},(_,s)=>ariaPiece(s+1))
const extras=Array.from({length:10},(_,i)=>ariaPiece(2,i+1))
const hpOnly=request({...angels,discs:hpPieces}).builds[0]
const apOnly=request({...angels,discs:hpPieces.map(d=>d.slotKey==='2'?extras[0]:d)}).builds[0]
const hp=Math.floor(hpOnly.stats.hp)-1
const anomProf=Math.floor(apOnly.stats.anomProf)-1
const wider={...angels,discs:[...hpPieces,...extras],mode:'quick'}
const recovered=request({...wider,minimum:{hp}})
assert(recovered.retriedFull && !recovered.shortlisted)
assert.equal(recovered.total,11)
assert.deepEqual(recovered.builds,[hpOnly])
assert.equal(recovered.shortfall,undefined)
const conflicting=request({...wider,minimum:{hp,anomProf}})
assert.equal(conflicting.builds.length,0)
assert.equal(conflicting.shortfall.reason,'conflict')
assert.equal(conflicting.shortfall.key,'hp')
assert.equal(conflicting.shortfall.required,hp)
assert.equal(conflicting.shortfall.exact,true)
assert(Math.abs(conflicting.shortfall.attainable-apOnly.stats.hp)<1e-6,'best HP while retaining AP')
const critPiece={...ariaPiece(2,11),substats:[
  {key:'crit_',upgrades:5},{key:'crit_dmg_',upgrades:1},{key:'pen',upgrades:1},{key:'def_',upgrades:1}
]}
const critOnly=request({...angels,discs:hpPieces.map(d=>d.slotKey==='2'?critPiece:d)}).builds[0]
const triple=request({...angels,discs:[...hpPieces,extras[0],critPiece],
  minimum:{hp,anomProf,crit_:Math.floor(critOnly.stats.crit_)}})
assert.deepEqual(triple.shortfall,{reason:'conflict',multiple:true,exact:true})

// Six legal discs among many off-set pieces. Bounds must respect named sets,
// and must be tractable even if the unrestricted product would exceed the cap.
const fixed=hpPieces.map((d,i)=>({...d,setKey:i<4?'ShiningAria':'PhaethonsMelody'}))
const exactPlan={...angels,mode:'full',sets:{ShiningAria:4,PhaethonsMelody:2},pattern:[4,2]}
const narrow=request({...exactPlan,discs:fixed})
assert.equal(narrow.builds.length,1)
const padded=fixed.concat(Array.from({length:66},(_,i)=>ariaPiece(i%6+1,Math.floor(i/6)+1)))
const expanded=request({...exactPlan,discs:padded})
assert.deepEqual(expanded.builds,narrow.builds)
const apBound=request({...exactPlan,discs:padded,minimum:{anomProf:9999}})
assert(apBound.total>500000 && apBound.shortfall.exact)
assert.equal(apBound.shortfall.key,'anomProf')
assert(Math.abs(apBound.shortfall.attainable-narrow.builds[0].stats.anomProf)<1e-6)
const tooLarge=request({...angels,mode:'quick',discs:padded,minimum:{hp:999999}})
assert(tooLarge.shortlisted && !tooLarge.retriedFull && !tooLarge.builds.length)
assert.deepEqual(tooLarge.shortfall,{reason:'limit',exact:false},'no invented bound for unexamined combinations')
request({agent:{...agent,key:'MissingAgent'}},'error')
request({team:[agent]},'error')
request({discs:discs.filter(d=>d.slotKey!=='4')},'error')
request({discs:discs.concat(discs[0])},'error')
request({sets:{Unknown:2}},'error')
request({minimum:{unsupported:3}},'error')
request({discs:[{...discs[0],mainStatKey:'unlisted'},...discs.slice(1)]},'error')
console.log('Offline optimizer passed '+number+' synthetic Worker requests.')
