/**
 * One dedicated, local Worker. The host cancels by terminating the Worker.
 * See README.md for the pinned upstream implementation and message contract.
 */
import { createSolverConfig } from '@genshin-optimizer/zzz/solver'
import { Worker as SolverWorker } from 'solver-worker'
import { buildCount } from '@genshin-optimizer/game-opt/solver'
import { read, cmpGE, sum, prod } from '@genshin-optimizer/pando/engine'
import { getCharStat } from '@genshin-optimizer/zzz/stats'
import {
  allCharacterKeys, allDiscSetKeys, allWengineKeys, allDiscSlotKeys, allDiscSubStatKeys,
  discSlotToMainStatKeys, discMaxLevel
} from '@genshin-optimizer/zzz/consts'
import {
  zzzCalculatorWithEntries, charTagMapNodeEntries, discsToTagMapNodeEntries,
  withMember, withPreset, teamData, enemy, ownBuff, Read, formulaCatalog, wengineTagMapNodeEntries
} from '@genshin-optimizer/zzz/formula'
import { shortlist } from './shortlist'
import { partitionSearch, partitionWork } from './partition'

const ENGINE = '1.15.0+zo'
const SLOTS = allDiscSlotKeys
const STATS = Object.entries({
  atk: 'ATK', hp: 'HP', def: 'DEF', crit_: 'CRIT Rate', crit_dmg_: 'CRIT DMG',
  pen_: 'PEN Ratio', pen: 'PEN', anomProf: 'Anomaly Proficiency', anomMas: 'Anomaly Mastery',
  impact: 'Impact', enerRegen: 'Energy Regen', enerRegen_: 'Energy Regen Bonus',
  sheerForce: 'Sheer Force', dazeInc_: 'Daze Bonus',
  electric_dmg_: 'Electric DMG Bonus', fire_dmg_: 'Fire DMG Bonus', ice_dmg_: 'Ice DMG Bonus',
  ether_dmg_: 'Ether DMG Bonus', physical_dmg_: 'Physical DMG Bonus', wind_dmg_: 'Wind DMG Bonus',
}).map(([key, label]) => ({ key, label, percent: key.endsWith('_') }))

function statTag(key) {
  const attribute = key.endsWith('_dmg_') && key !== 'crit_dmg_' ? key.split('_')[0] : null
  const qt = key === 'enerRegen_' ? 'initial' : 'final'
  return attribute ? { q: 'dmg_', qt, attribute } : { q: key, qt }
}
function requireValid(ok, message) {
  if (!ok) throw new Error(message)
}
function integer(value, low, high, fallback) {
  if (value == null && fallback != null) return fallback
  requireValid(Number.isInteger(value) && value >= low && value <= high, 'Check agent and gear levels.')
  return value
}
function validateDisc(d) {
  requireValid(d && allDiscSetKeys.includes(d.setKey) && SLOTS.includes(d.slotKey)
    && discSlotToMainStatKeys[d.slotKey].includes(d.mainStatKey)
    && ['S','A','B'].includes(d.rarity) && Number.isInteger(d.level)
    && d.level >= 0 && d.level <= discMaxLevel[d.rarity]
    && Array.isArray(d.substats) && d.substats.length <= 4
    && d.substats.every(s => allDiscSubStatKeys.includes(s.key) && Number.isInteger(s.upgrades)
      && s.upgrades >= 1 && s.upgrades <= 6)
    && new Set([d.mainStatKey,...d.substats.map(s => s.key)]).size === d.substats.length + 1,
    'Unrecognized disc data. Scan again to refresh the inventory.')
  return d
}
function member(raw) {
  requireValid(raw && allCharacterKeys.includes(raw.key), 'This agent is not supported by this optimizer version.')
  const level = integer(raw.level, 1, 60)
  const promotion = integer(raw.promotion, 0, 5, Math.floor((level - 1) / 10))
  const skills = Object.fromEntries(['basic','dodge','special','chain','assist'].map(
    k => [k, integer(raw.skills?.[k], 1, 12, 1)]))
  const w = raw.weapon
  if (w) requireValid(allWengineKeys.includes(w.key), 'Unrecognized W-Engine.')
  const weapon = w && {
    key:w.key, level:integer(w.level, 1, 60), phase:integer(w.phase, 1, 5, 1),
    modification:integer(w.modification, 0, 5, Math.floor((w.level - 1) / 10))
  }
  const equipped = (raw.equipped || []).map(validateDisc)
  requireValid(new Set(equipped.map(d=>d.slotKey)).size === equipped.length, 'Duplicate equipped disc slots.')
  return { key:raw.key, level, promotion, ...skills, weapon, equipped,
    mindscape:integer(raw.mindscape,0,6,0), core:integer(raw.core,0,6,0), potential:integer(raw.potential,0,6,0) }
}

// Same team entries, enemy and average-crit preset as the website's CharCalcProvider.
// Optional conditional buffs stay at their upstream defaults.
function calcFor(members, discs) {
  return zzzCalculatorWithEntries([
    ...teamData(members.map(m=>m.key)),
    ...members.flatMap((a, i)=>withMember(a.key,
      ...charTagMapNodeEntries(a),
      ...wengineTagMapNodeEntries(a.weapon),
      ...discsToTagMapNodeEntries(i===0 ? discs : a.equipped)
    )),
    enemy.common.lvl.add(80), enemy.common.def.add(953),
    enemy.common.stun_.add(1.5), enemy.common.unstun_.add(1),
    ...withPreset('preset0',ownBuff.common.critMode.add('avg'))
  ])
}
function value(calc, key, tag) {
  return calc.compute(new Read({src:key,preset:'preset0',...tag},undefined)).val
}
function words(s) {
  return s.replace(/([a-z0-9])([A-Z])/g,'$1 $2').replace(/([A-Z])([A-Z][a-z])/g,'$1 $2').replace(/_/g,' ')
}
const FORMULAS = {
  standardDmgInst:'Standard DMG', sheerDmgInst:'Sheer DMG', anomalyDmgInst:'Anomaly DMG',
  dazeInst:'Daze', abloomDmgInst:'Abloom DMG', anomalyBuildupInst:'Anomaly Buildup'
}
function targets(key) {
  const list = []
  const specialty = getCharStat(key).specialty
  for (const e of Object.values(formulaCatalog[key])) {
    const tag = e.dims.standardDmg || e.dims.sheerDmg || e.dims.sharpDmg || e.dims.anomalyDmg ||
      e.dims.heal || e.dims.shield || (e.exposeInProd && (e.dims.dazeBuildup || e.dims.anomBuildup))
    if (!tag || (!e.exposeInProd && !e.abilityKey)) continue
    // These assists have no damage multiplier in the pinned data. Manato's
    // first defensive assist is the exception.
    if (e.name.startsWith('DefensiveAssist') && e.name!=='DefensiveAssistLoneShadowMountainStand_0') continue
    const label = FORMULAS[e.name] || (e.abilityKey
      ? words(e.abilityKey) + ' · Hit ' + (Number(e.hitIndex) + 1)
      : words(e.name.replace('DmgInst','DMG')).replace(/\b[a-z]/g,c=>c.toUpperCase()))
    list.push({key:e.name, group:e.skill ? words(e.skill[0].toUpperCase()+e.skill.slice(1)) : 'Damage & Daze',
      label, tag, experimental:!e.exposeInProd})
  }
  for (const stat of STATS) {
    if (stat.key==='sheerForce' && specialty!=='rupture') continue
    if (stat.key==='enerRegen' && (specialty==='rupture'||key==='Claret')) continue
    list.push({...stat, group:'Stats', tag:{et:'own',sheet:'agg',...statTag(stat.key)}})
  }
  return list
}
function recommendation(key, refs) {
  const spec = getCharStat(key).specialty
  // Choose a representative single hit or personal stat. Never substitute
  // the generic ATK formula for Claret's DEF-based enhanced basics.
  const personal = {
    Claret:'BasicAttackBloodbloomOathStarforging_2', Rina:'pen_', Caesar:'impact',
    Zhao:'hp', Lucia:'hp', Seth:'atk', PanYinhu:'atk', Nicole:'enerRegen',
    Remielle:'anomalyBuildupInst'
  }
  const choices = {
    stun:'dazeInst', anomaly:'anomalyDmgInst', rupture:'sheerDmgInst',
    support:'atk', defense:'def',
    armorer:refs.find(e=>e.key.startsWith('Ultimate'))?.key || 'def'
  }
  const candidate = personal[key] || choices[spec] || 'standardDmgInst'
  return refs.some(t=>t.key===candidate) ? candidate : 'atk'
}
function snapshot(calc,key,objective,discs) {
  const stats = {}
  for (const stat of STATS) {
    const raw = value(calc,key,{et:'own',sheet:'agg',...statTag(stat.key)})
    if (Number.isFinite(raw)) stats[stat.key] = raw * (stat.percent ? 100 : 1)
  }
  const score = value(calc,key,objective.tag) * (objective.percent ? 100 : 1)
  requireValid(Number.isFinite(score), 'This objective has no calculated value. Select another target.')
  return {score, stats, ids:discs.map(d=>d.id)}
}
function constraints(cfg, named, pattern, setKeys) {
  // Enforce every named minimum in the detached graph. Relying on the site's
  // OR filter would let a single set stand in for multiple requested bonuses.
  const add = (node, min) => { cfg.nodes.push(node); cfg.minimum.push(min) }
  for (const [q,n] of Object.entries(named)) {
    add(read({q},'sum'),n)
    if (n===2 && pattern.includes(4)) add(prod(-1,read({q},'sum')),-3)
  }
  if (pattern.length === Object.keys(named).length) return
  const counts = setKeys.map(q=>read({q},'sum'))
  for (const n of new Set(pattern)) {
    const required = pattern.filter(p=>p>=n).length
    if (Object.values(named).filter(p=>p>=n).length >= required) continue
    add(sum(...counts.map(node=>cmpGE(node,n,1,0))), required)
  }
}
// Only spend bounded extra work explaining an empty result or retrying a
// shortlist. A user-requested Full search is never limited by these caps.
const EXTRA_WORK = 500000
const NO_BOUND = {reason:'limit',exact:false}
function minimumShortfall(cfg, entries, search, work) {
  // Maximize the actual detached filter graph for each requested stat.
  // Keep the same candidate slots, team, W-Engine and set requirements.
  // The worker can emit a ceiling only after completing its whole search.
  let remaining=EXTRA_WORK
  const end=Date.now()+600
  function maximum(index, keepOthers) {
    if(remaining<work || Date.now()>=end)return undefined
    remaining-=work
    const nodes=[cfg.nodes[index+1]], minimum=[-Infinity]
    if(keepOthers)for(let i=0;i<entries.length;i++)if(i!==index) {
      nodes.push(cfg.nodes[i+1])
      minimum.push(cfg.minimum[i+1])
    }
    const best=search({...cfg,nodes,minimum,topN:1},()=>{}).builds[0]
    if(!best)return null
    if(!Number.isFinite(best.value))return undefined
    const [key,required]=entries[index]
    const attainable=best.value*(key.endsWith('_')?100:1)
    return {key,required,attainable,failed:best.value<cfg.minimum[index+1]}
  }
  for(let i=0;i<entries.length;i++) {
    const result=maximum(i,false)
    if(!result)return NO_BOUND
    if(result.failed)return {reason:'minimum',key:result.key,required:result.required,attainable:result.attainable,exact:true}
  }
  if(entries.length<2)return NO_BOUND
  // Every requirement was individually achievable. Find a single change
  // that would suffice without weakening any other filter.
  for(let i=0;i<entries.length;i++) {
    const result=maximum(i,true)
    if(result===undefined)return NO_BOUND
    if(!result)continue
    if(!result.failed)return NO_BOUND
    return {reason:'conflict',key:result.key,required:result.required,attainable:result.attainable,exact:true}
  }
  return {reason:'conflict',multiple:true,exact:true}
}
function solve(input, members, calc, objective, progress) {
  const agent = members[0]
  const limit = integer(input.limit,1,10,5)
  const entries=Object.entries(input.minimum||{})
  const filters = entries.map(([key,v]) => {
    requireValid(STATS.some(s=>s.key===key) && Number.isFinite(v) && v>=0, 'Unsupported stat minimum.')
    return {tag:statTag(key), value:v, isMax:false}
  })
  const named = input.sets || {}
  const pattern = input.pattern?.length ? input.pattern.slice() : Object.values(named)
  requireValid(pattern.every(n=>n===2||n===4) && pattern.reduce((a,b)=>a+b,0)<=6, 'Invalid set requirements.')
  const free = pattern.slice()
  for (const [set,n] of Object.entries(named)) {
    requireValid(allDiscSetKeys.includes(set) && free.includes(n), 'Invalid required disc set.')
    free.splice(free.indexOf(n),1)
  }
  const slots = Object.fromEntries(SLOTS.map(s=>[s,[]]))
  const byId = new Map()
  requireValid(Array.isArray(input.discs) && input.discs.length<=3000, 'Invalid inventory.')
  for (const d of input.discs) {
    validateDisc(d)
    requireValid(typeof d.id==='string' && !byId.has(d.id), 'Duplicate or missing disc identifier.')
    if (!d.level) continue
    slots[d.slotKey].push(d)
    byId.set(d.id,d)
  }
  requireValid(SLOTS.every(k=>slots[k].length), 'Each slot needs an eligible upgraded disc.')
  // The solver expects a weapon candidate. An unrecognized counter contributes
  // no weapon stats, even in a preview with no W-Engine equipped.
  const weapon = agent.weapon || {key:'noWeapon',level:1,modification:0,phase:1}
  const cfg = createSolverConfig({
    characterKey:agent.key, calc, frames:[{tag:objective.tag,multiplier:1}],
    statFilters:filters, setFilter2:[], setFilter4:[], wengines:[{...weapon,id:'weapon'}],
    discsBySlot:slots, numWorkers:1, numOfBuilds:limit, setProgress:progress
  })
  const original = buildCount(cfg.candidates)
  const grouped=pattern.reduce((a,b)=>a+b,0)===6
  function search(plan, report) {
    // The shortlist replaces slot arrays and the upstream search can mutate
    // its thresholds. Never let those changes leak into a later pass.
    const copy={...plan,nodes:plan.nodes.slice(),minimum:plan.minimum.slice()}
    return grouped ? partitionSearch(copy,byId,named,pattern,report)
      : unrestrictedSearch(copy,byId,named,pattern,buildCount(copy.candidates),report)
  }
  const plan={...cfg,candidates:cfg.candidates.slice()}
  if (input.mode!=='full' && plan.candidates.some(a=>a.length>10)) {
    shortlist(plan,byId,named,free,filters.length)
  }
  let total = buildCount(plan.candidates)
  requireValid(Number.isSafeInteger(total),'Too many combinations. Narrow disc filters or use Quick.')
  let {builds,computed}=search(plan,progress)
  let retriedFull=false, shortfall
  if(!builds.length && (original!==total || entries.length)) {
    const work=grouped
      ? partitionWork(cfg.candidates,byId,named,pattern,EXTRA_WORK) : original
    if(original!==total && Number.isSafeInteger(original) && work>0 && work<=EXTRA_WORK) {
      retriedFull=true
      total=original
      const full=search(cfg,progress)
      builds=full.builds
      computed=full.computed
    }
    if(!builds.length && entries.length)
      shortfall=work>0 && work<=EXTRA_WORK ? minimumShortfall(cfg,entries,search,work) : NO_BOUND
  }
  return {total,original,computed,skipped:total-computed,shortlisted:original!==total,retriedFull,shortfall,
    builds:builds.map(b=>{
      const selected=b.ids.slice(1).map(id=>byId.get(id))
      const result=snapshot(calcFor(members,selected),agent.key,objective,selected)
      const expected=b.value*(objective.percent?100:1)
      requireValid(Math.abs(result.score-expected)<=1e-5*Math.max(1,Math.abs(expected)),
        'The result could not be verified. Try another objective.')
      return result
    })}
}
function unrestrictedSearch(cfg,byId,named,pattern,total,progress) {
  const setKeys = [...new Set(cfg.candidates.slice(1).flat().map(c=>byId.get(c.id).setKey))]
  constraints(cfg,named,pattern,setKeys)
  let computed=0,skipped=0,last=0,builds=[]
  progress({total,remaining:total,computed,skipped})
  // Use upstream's actual split, prune, compile and top-N implementation inside
  // this Worker. No nested Worker URLs, network imports or browser storage.
  const engine = new SolverWorker(cfg)
  engine.add([{ids:cfg.candidates.map(slot=>slot.map(d=>d.id)),count:total}])
  while(engine.hasWork()) {
    engine.compute()
    const step=engine.resetProgress()
    builds=step.builds
    computed+=step.computed
    skipped+=step.skipped
    const now=Date.now()
    if(now-last>=150) {
      progress({total,remaining:step.remaining,computed,skipped})
      last=now
    }
  }
  return {builds,computed}
}
self.onmessage = ({data}) => {
  const send=(type,payload)=>self.postMessage({type,id:data?.id,...payload})
  try {
    requireValid(data.type==='prepare'||data.type==='run','Unknown optimizer request.')
    const members=[data.agent,...(data.team||[])].map(member)
    requireValid(members.length<=3 && new Set(members.map(a=>a.key)).size===members.length,'Select up to three different agents.')
    const agent=members[0]
    const calc=calcFor(members,agent.equipped)
    const refs=targets(agent.key)
    const defaultObjective=recommendation(agent.key,refs)
    const objective=refs.find(r=>r.key===(data.objective||defaultObjective)) || refs.find(r=>r.key===defaultObjective)
    const current=snapshot(calc,agent.key,objective,agent.equipped)
    const common={version:ENGINE,current,objective:objective.key,defaultObjective}
    if(data.type==='prepare') {
      send('ready',{...common,objectives:refs.map(({tag,...o})=>o),stats:STATS})
      return
    }
    const result=solve(data,members,calc,objective,p=>send('progress',p))
    send('result',{...common,...result})
  } catch(error) {
    send('error',{message:error.message || 'The optimizer could not evaluate that target.'})
  }
}
