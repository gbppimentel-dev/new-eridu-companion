import { executionStr } from '@genshin-optimizer/pando/engine'

const LIMIT = 10
// Ask the same detached graph as the full search to score each candidate alone.
// The expression comes from upstream formula nodes. Labels, user data and
// numeric candidate values are never interpolated into the generated code.
function ratings(cfg,byId,filterCount) {
  const nodes=cfg.nodes.slice(0,filterCount+1)
  const {str,names}=executionStr(nodes,'x',({tag})=>'(row['+JSON.stringify(tag.q)+']??0)')
  const evaluate=new Function('row','"use strict"; const '+str+'; return ['+nodes.map(n=>names.get(n)).join(',')+']')
  const weapon=cfg.candidates[0][0], base=evaluate(weapon)
  const sets=new Map()
  const rows=cfg.candidates.slice(1).map(slot=>slot.map(candidate=>{
    const set=byId.get(candidate.id).setKey
    const row={...weapon,...candidate}
    const values=evaluate(row)
    const score=values[0]
    let bonus=0
    for(let i=1;i<values.length;i++) {
      const deficit=cfg.minimum[i]-base[i]
      if(deficit>0)bonus+=Math.min(1,(values[i]-base[i])/deficit)
    }
    // Attribute set effects to their pieces for grouping and ranking only.
    // Every final build still gets its actual piece counts from the solver.
    const pair=(evaluate({...row,[set]:2})[0]-score)/2
    const four=(evaluate({...row,[set]:4})[0]-score)/4
    const item={candidate,set,score,bonus,pair,four}
    if (!sets.has(set))sets.set(set,new Set())
    sets.get(set).add(byId.get(candidate.id).slotKey)
    return item
  }))
  for(const slot of rows) {
    const low=Math.min(...slot.map(d=>d.score)), high=Math.max(...slot.map(d=>d.score))
    const scale=high-low || Math.abs(high) || 1
    for(const d of slot) {
      const count=sets.get(d.set).size
      const effect=Math.max(0,count>=2?d.pair:0,count>=4?d.four:0)
      d.rank=d.score + effect + scale*d.bonus
    }
    slot.sort((a,b)=>b.rank-a.rank)
  }
  return rows
}

// Reserve discs for a feasible assignment of the requested distinct sets.
// Enumerate at most 90 slot partitions, taking the best eligible pieces per set.
function reserve(rows, named, free, keep) {
  const groups=[...Object.entries(named),...free.map(n=>[null,n])]
  if(!groups.length)return
  const choices=groups.map(([name,count])=>{
    const result=[]
    for(let mask=1;mask<64;mask++){
      const slots=rows.map((_,index)=>index).filter(i=>mask & (1<<i))
      if(slots.length!==count)continue
      const sets=new Set(slots.flatMap(i=>rows[i].map(d=>d.set)))
      const options=[]
      for(const set of sets){
        if(name ? name!==set : Object.hasOwn(named,set))continue
        const pieces=slots.map(i=>rows[i].find(d=>d.set===set))
        if(pieces.some(d=>!d))continue
        const score=pieces.reduce((s,p,k)=>s+p.rank-rows[slots[k]][0].rank,0)
        options.push({mask,slots,set,pieces,score})
      }
      // At most two other groups can block a choice for these slots.
      result.push(...options.sort((a,b)=>b.score-a.score).slice(0,groups.length))
    }
    return result
  })
  let best=-Infinity, solution=[]
  function assign(chosen,occupied,score) {
    if(score<=best)return
    if(chosen.length===groups.length){best=score;solution=chosen;return}
    for(const option of choices[chosen.length]) {
      if(occupied&option.mask || chosen.some(g=>g.set===option.set))continue
      assign([...chosen,option],occupied|option.mask,score+option.score)
    }
  }
  assign([],0,0)
  if(!solution.length)throw new Error('No distinct set combination fits the eligible slots.')
  for(const g of solution) for(const i of g.slots) {
    for(const d of rows[i].filter(d=>d.set===g.set).slice(0,2))keep[i].add(d.candidate)
  }
}

export function shortlist(cfg,byId,named,free,filterCount) {
  const rows=ratings(cfg,byId,filterCount)
  const keep=rows.map(()=>new Set())
  reserve(rows,named,free,keep)
  for(const [index,slot] of rows.entries()) {
    const chosen=keep[index]
    for(const set of Object.keys(named)){
      for(const d of slot.filter(d=>d.set===set).slice(0,2))chosen.add(d.candidate)
    }
    // Retain high-value pieces even when a minimum stat dominates the ranking.
    for(const d of slot.slice().sort((a,b)=>b.score-a.score).slice(0,2))chosen.add(d.candidate)
    for(const d of slot) {
      if(chosen.size>=LIMIT)break
      chosen.add(d.candidate)
    }
    cfg.candidates[index+1]=[...chosen]
  }
}
