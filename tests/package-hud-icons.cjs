// Optional packaging step. With sharp installed, run after prepare-portrait-model.py.
// Reuse the original bundled HoYoLAB WebPs. Encode additional game assets losslessly.
const fs = require('node:fs/promises');
const path = require('node:path');
const crypto = require('node:crypto');
const sharp = require('sharp');
const {agents} = require('./fixtures/public-hud.json');

async function main(){
  const root = path.resolve(__dirname, '..');
  const source = process.argv[2] || path.join(root, 'reference/hud-public');
  const target = path.join(root, 'assets/hud');
  await fs.mkdir(target, {recursive:true});
  for(const [id, agent] of Object.entries(agents)){
    const output = path.join(target, id + '.webp');
    if(agent.original){
      await fs.access(output);
      continue;
    }
    const base = Object.keys(agent.sprites).find(name=>/^IconRoleGeneral\d+$/.test(name));
    if(!base)throw new Error('Missing base portrait for ' + id);
    const data = await fs.readFile(path.join(source, base + '.png'));
    if(crypto.createHash('sha256').update(data).digest('hex')!==agent.sprites[base].sha256)
      throw new Error('Unexpected public portrait content for ' + id);
    await sharp(data).webp({lossless:true, effort:6}).toFile(output);
  }
  console.log(Object.keys(agents).length + ' HUD display icons available');
}

main().catch(error=>{console.error(error.message); process.exitCode=1;});
