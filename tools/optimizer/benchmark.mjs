/** Compare a clean synthetic set search with an earlier bundled Worker if supplied. */
import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'
import { performance } from 'node:perf_hooks'

const file = new URL('../../assets/optimizer-engine.js', import.meta.url)
const agent = {key:'Claret', level:60, promotion:5, core:6, skills:{basic:12, special:12, chain:12, assist:12, dodge:12}}
const team = [{...agent,key:'Rina'},{...agent,key:'Koleda'}]
const keys = ['WoodpeckerElectro','HormonePunk','SoulRock','YunkuiTales','ShadowHarmony','BranchBladeSong',
  'ThunderMetal','AstralVoice','PufferElectro','SwingJazz','ShockstarDisco','InfernoMetal']
const grid = [
  ['hp'], ['atk'], ['def'], ['atk_', 'def_', 'crit_', 'anomProf'],
  ['electric_dmg_', 'def_', 'pen_'], ['def_', 'impact_', 'atk_']
]
function inventory(size) {
  return Array.from({length:size},(_,i)=>{
    const slot = i % 6, variant = Math.floor(i / 6)
    const mainStatKey = grid[slot][variant%grid[slot].length]
    const setKey = keys[(variant+slot*5)%keys.length]
    const order = ['crit_','crit_dmg_','anomProf','def_','atk_','pen'].filter(s=>s!==mainStatKey)
    const substats = Array.from({length:4},(_,n)=>({
      key:order[(n+variant*3+slot)%order.length],
      upgrades:n===0?variant%3+1:n===1?4-variant%3:n===2?2:1
    }))
    return {id:'test_'+i,slotKey:String(slot+1),setKey,level:15,rarity:'S',mainStatKey,substats}
  })
}
function load(path) {
  const self = {postMessage(m){this.last=m}}
  new Function('self',readFileSync(path,'utf8'))(self)
  return (input)=>{
    const start=performance.now()
    self.onmessage({data:input})
    const ms=performance.now()-start
    assert.equal(self.last.type,'result',self.last.message)
    return {...self.last,ms}
  }
}
const run=load(file)
const baseline=process.argv[2] && load(process.argv[2])
for(const size of [78,164]) {
  const discs=inventory(size)
  for(const [pattern,sets] of [
    [[4,2],{}],[[4,2],{WoodpeckerElectro:4}],[[2,2,2],{}],[[2,2,2],{SoulRock:2}],
    [[4,2],{WoodpeckerElectro:4,SoulRock:2}],[[2,2,2],{SoulRock:2,BranchBladeSong:2,HormonePunk:2}]
  ]) {
    const data={type:'run',mode:'full',agent,team,discs,pattern,sets,limit:5}
    const result=run(data)
    assert.equal(result.builds.length,5)
    const scores=result.builds.map(b=>b.score)
    const label=[size,pattern.join('+'),Object.keys(sets).length+' named'].join(' | ')
    let timing=Math.round(result.ms)+' ms'
    if (baseline && size===78) {
      const original=baseline(data)
      assert.equal(original.builds.length,scores.length)
      original.builds.forEach((b,i)=>assert(Math.abs(b.score-scores[i])<1e-5,'Score mismatch on '+label))
      timing+=' vs '+Math.round(original.ms)+' ms'
    }
    console.log(label+' | '+result.computed+' / '+result.total+' scored | '+timing)
  }
}
