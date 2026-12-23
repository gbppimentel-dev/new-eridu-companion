/**
 * Exact searches where every slot must belong to one of the selected bonuses.
 * Grouping by set identity before evaluation avoids compiling a separate formula
 * per group, or running the formula on every invalid cross-set combination.
 */
import { executionStr, prune } from '@genshin-optimizer/pando/engine'

const FULL = 0b111111
const slots = Array.from({length:64}, (_,mask) =>
  [0,1,2,3,4,5].filter(i => mask & (1<<i)))
const pairs = slots.flatMap((s,i)=>s.length===2 ? [i] : [])

// A four-piece layout is fixed by the two remaining slots. To avoid counting
// three interchangeable pairs six times, assign the first open slot each time.
const fourTwo = pairs.map(pair => [FULL ^ pair, pair])
const threePairs = pairs.filter(p=>p & 1).flatMap(first=>{
  const rest = FULL ^ first
  const next = rest & -rest
  return pairs.filter(p=>(p & next) && !(p & first)).map(second=>[first,second,rest ^ second])
})

function groupsFor(candidates, byId, named, pattern) {
  const layouts = pattern.includes(4) ? fourTwo : threePairs
  const required = Object.keys(named).length
  const sets = new Map()
  candidates.slice(1).forEach((slot,i)=>{
    for(const c of slot) {
      const name=byId.get(c.id).setKey
      if(!sets.has(name))sets.set(name,Array.from({length:6},()=>[]))
      sets.get(name)[i].push(c)
    }
  })
  const options = slots.map(indices=>{
    const choices=[]
    if(indices.length!==2 && indices.length!==4)return choices
    for(const [name,bins] of sets) {
      if(named[name] && named[name]!==indices.length)continue
      const count=indices.reduce((n,i)=>n*bins[i].length,1)
      if(count)choices.push({name,bins,count,pinned:named[name]?1:0})
    }
    return choices
  })

  // Stream rather than storing every product. No two visits include the same
  // six discs, even with three wildcard groups or identical substat rolls.
  return function each(visit) {
    const lists=new Array(6), used=new Set()
    function select(layout,at,count,needed) {
      if(at===layout.length)return visit(lists,count)
      const mask=layout[at]
      for(const choice of options[mask]) {
        if(needed-choice.pinned>layout.length-at-1 || used.has(choice.name))continue
        for(const i of slots[mask])lists[i]=choice.bins[i]
        used.add(choice.name)
        if(select(layout,at+1,count*choice.count,needed-choice.pinned))return true
        used.delete(choice.name)
      }
    }
    for(const layout of layouts)if(select(layout,0,1,required))break
  }
}

// Bound optional retries by the number of legal layouts. For named 4+2
// requests the unrestricted Cartesian product can be orders of magnitude larger.
export function partitionWork(candidates,byId,named,pattern,cap) {
  let total=0
  groupsFor(candidates,byId,named,pattern)((_,count)=>{
    total+=count
    return total>cap
  })
  return total
}

function compile(nodes, minimum, candidates) {
  // Compile the optimizer's Pando graph once, using dense numeric columns for
  // reads. No account values, item labels, filter strings or IDs enter code.
  const cols=new Map()
  const {str,names}=executionStr(nodes,'x',({tag})=>{
    const q=tag.q
    if(!cols.has(q))cols.set(q,cols.size)
    const i=cols.get(q)
    return ['w','a','b','c','d','e','f'].map(s=>s+'['+i+']').join('+')
  })
  const checks=minimum.slice(1).map((_,i)=>names.get(nodes[i+1])+'>=min['+(i+1)+']')
  const score=names.get(nodes[0])
  const expression=checks.length?'('+checks.join('&&')+')?'+score+':-Infinity':score
  const evaluate=new Function('w','min','a','b','c','d','e','f',
    '"use strict"; const '+str+'; return '+expression)
  const dense=candidates.map(slot=>slot.map(c=>({id:c.id,values:Array.from(cols.keys(),q=>c[q]??0)})))
  return {dense,evaluate}
}

export function partitionSearch(cfg,byId,named,pattern,progress) {
  // A candidate dominated by another set may be essential to a legal layout.
  // Infinity disables cross-set top-N removal while retaining upstream range
  // pruning for stat minima and the same graph simplifications as a regular run.
  const {nodes,candidates,minimum}=prune(cfg.nodes,cfg.candidates,'q',cfg.minimum,Infinity)
  const builds=[]
  if(candidates.some(slot=>!slot.length)){
    progress({total:0,computed:0,skipped:0,remaining:0})
    return {builds,computed:0}
  }
  const {dense,evaluate}=compile(nodes,minimum,candidates)
  const each=groupsFor(dense,byId,named,pattern)
  const weapon=dense[0][0].values
  let total=0,computed=0
  each((_,count)=>{total+=count})
  let last=Date.now()
  const report=()=>progress({total,computed,skipped:0,remaining:total-computed})
  report()
  let threshold=-Infinity
  each(([one,two,three,four,five,six])=>{
    for(const a of one)for(const b of two)for(const c of three)
    for(const d of four)for(const e of five)for(const f of six) {
      const value=evaluate(weapon,minimum,a.values,b.values,c.values,d.values,e.values,f.values)
      if(value>threshold && Number.isFinite(value)) {
        let i=builds.length
        while(i && builds[i-1].value<value)i--
        builds.splice(i,0,{value,ids:[dense[0][0].id,a.id,b.id,c.id,d.id,e.id,f.id]})
        if(builds.length>=cfg.topN){
          builds.length=cfg.topN
          threshold=builds[cfg.topN-1].value
        }
      }
      if((++computed & 16383)===0 && Date.now()-last>=120) {
        last=Date.now()
        report()
      }
    }
  })
  report()
  return {builds,computed}
}
