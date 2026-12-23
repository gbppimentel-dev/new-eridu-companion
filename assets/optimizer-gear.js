'use strict';
// Local adapter for Zenless Optimizer. No account IDs, image URLs or authentication
// fields are copied into the optimizer's input. Skill values exclude mindscapes.
(function (root) {
  // Numeric IDs paired with optimizer keys from allStat_gen.json at 2c13fc4.
  // HoYoLAB's localized names can change without changing these IDs.
  const AGENTS = {
    1011:'Anby', 1021:'Nekomata', 1031:'Nicole', 1041:'Soldier11', 1051:'Yidhari',
    1061:'Corin', 1071:'Caesar', 1081:'Billy', 1091:'Miyabi', 1101:'Koleda',
    1111:'Anton', 1121:'Ben', 1131:'Soukaku', 1141:'Lycaon', 1151:'Lucy',
    1161:'Lighter', 1171:'Burnice', 1181:'Grace', 1191:'Ellen', 1201:'Harumasa',
    1211:'Rina', 1221:'Yanagi', 1241:'ZhuYuan', 1251:'Qingyi', 1261:'Jane',
    1271:'Seth', 1281:'Piper', 1291:'Hugo', 1301:'OrphieMagus', 1311:'AstraYao',
    1321:'Evelyn', 1331:'Vivian', 1341:'Zhao', 1351:'Pulchra', 1361:'Trigger',
    1371:'Yixuan', 1381:'Soldier0Anby', 1391:'JuFufu', 1401:'Alice', 1411:'Yuzuha',
    1421:'PanYinhu', 1431:'YeShunguang', 1441:'Manato', 1451:'Lucia', 1461:'Seed',
    1471:'Banyue', 1481:'Dialyn', 1491:'Sunna', 1501:'Aria', 1511:'NangongYu',
    1521:'Cissia', 1531:'StarlightBilly', 1541:'Promeia', 1551:'Pyrois', 1561:'Velina',
    1571:'Norma', 1581:'Remielle', 1591:'Sigrid', 1611:'Claret', 1621:'Roxy',
    1631:'Severian', 1641:'Phoenix',
  };
  const WEAPONS = {
    12001:'LunarPleniluna', 12002:'LunarDecrescent', 12003:'LunarNoviluna', 12004:'ReverbMarkI', 12005:'ReverbMarkII',
    12006:'ReverbMarkIII', 12007:'VortexRevolver', 12008:'VortexArrow', 12009:'VortexHatchet', 12010:'MagneticStormAlpha',
    12011:'MagneticStormBravo', 12012:'MagneticStormCharlie', 12013:'IdentityBase', 12014:'IdentityInflection', 12015:'CinderCobalt',
    12016:'LunarSemiluna', 13001:'StreetSuperstar', 13002:'SliceOfTime', 13003:'RainforestGourmet', 13004:'StarlightEngine',
    13005:'SteamOven', 13006:'PreciousFossilizedCore', 13007:'OriginalTransmorpher', 13008:'WeepingGemini', 13009:'ElectroLipGloss',
    13010:'BunnyBand', 13011:'SpringEmbrace', 13012:'PuzzleSphere', 13013:'GildedBlossom', 13014:'RadiowaveJourney',
    13015:'MarcatoDesire', 13016:'ReelProjector', 13017:'CattyLuck', 13018:'BoisterousEchoes', 13019:'CauldronOfClarity',
    13020:'TheSimmeringPot', 13021:'BloodmarrowCoffer', 13022:'CandlelitScheme', 13101:'DemaraBatteryMarkII', 13103:'TheVault',
    13106:'Housekeeper', 13108:'StarlightEngineReplica', 13111:'DrillRigRedAxis', 13112:'BigCylinder', 13113:'BashfulDemon',
    13115:'KaboomTheCannon', 13127:'PeacekeeperSpecialized', 13128:'RoaringRide', 13135:'BoxCutter', 13142:'TremorTrigramVessel',
    13144:'GrillOWisp', 14001:'CannonRotor', 14002:'UnfetteredGameBall', 14003:'SixShooter', 14102:'SteelCushion',
    14104:'TheBrimstone', 14105:'KrakensCradle', 14107:'TusksOfFury', 14109:'HailstormShrine', 14110:'HellfireGears',
    14114:'TheRestrained', 14116:'BlazingLaurel', 14117:'FlamemakerShaker', 14118:'FusionCompiler', 14119:'DeepSeaVisitor',
    14120:'ZanshinHerbCase', 14121:'WeepingCradle', 14122:'Timeweaver', 14124:'RiotSuppressorMarkVI', 14125:'IceJadeTeapot',
    14126:'SharpenedStinger', 14129:'MyriadEclipse', 14130:'BellicoseBlaze', 14131:'ElegantVanity', 14132:'HeartstringNocturne',
    14133:'FlightOfFancy', 14134:'HalfSugarBunny', 14136:'SpectralGaze', 14137:'QingmingBirdcage', 14138:'SeveredInnocence',
    14139:'RoaringFurnace', 14140:'PracticedPerfection', 14141:'Metanukimorphosis', 14143:'CloudcleaveRadiance', 14145:'DreamlitHearth',
    14146:'CordisGermina', 14147:'WrathfulVajra', 14148:'YesterdayCalls', 14149:'Thoughtbop', 14150:'AngelInTheShell',
    14151:'NeonFantasies', 14152:'SerpentineSeeker', 14153:'StarlightRiderFaceplate', 14154:'FrostfallSickle', 14155:'SolExuvia',
    14156:'JoyauDore', 14157:'ChiefSidekick', 14158:'OdeOfResurrectedWings', 14159:'KnightsExtolment', 14161:'CrimsonThirst',
    14162:'CrimsonMoonCasket', 14163:'IncarceratingGrip', 14164:'PlumeOfRebirth',
  };
  const SETS = {
    31000:'WoodpeckerElectro', 31100:'PufferElectro', 31200:'ShockstarDisco', 31300:'FreedomBlues', 31400:'HormonePunk',
    31500:'SoulRock', 31600:'SwingJazz', 31800:'ChaosJazz', 31900:'ProtoPunk', 32200:'InfernoMetal',
    32300:'ChaoticMetal', 32400:'ThunderMetal', 32500:'PolarMetal', 32600:'FangedMetal', 32700:'BranchBladeSong',
    32800:'AstralVoice', 32900:'ShadowHarmony', 33000:'PhaethonsMelody', 33100:'YunkuiTales', 33200:'KingOfTheSummit',
    33300:'DawnsBloom', 33400:'MoonlightLullaby', 33500:'WhiteWaterBallad', 33600:'ShiningAria', 33700:'BunnyInWonderland',
    33800:'NotesFromTheChained', 33900:'WutheringSalon', 34000:'TheSkyAblaze', 34100:'FeatheredFate', 34200:'ThornedRose',
  };
  // Name, main-stat slots and displayed substat values per roll at S, A and B.
  const STATS = {
    hp: ['HP','1',112,79,39], atk: ['ATK','2',19,15,7], def: ['DEF','3',15,10,5],
    hp_: ['HP%','456',3,2,1], atk_: ['ATK%','456',3,2,1], def_: ['DEF%','456',4.8,3.2,1.6],
    crit_: ['CRIT Rate','4',2.4,1.6,0.8], crit_dmg_: ['CRIT DMG','4',4.8,3.2,1.6],
    anomProf: ['Anomaly Proficiency','4',9,6,3], pen: ['PEN','',9,6,3],
    pen_: ['PEN Ratio','5'], anomMas_: ['Anomaly Mastery','6'],
    impact_: ['Impact','6'], enerRegen_: ['Energy Regen','6']
  };
  for (const type of ['Electric','Fire','Ice','Physical','Ether','Wind'])
    STATS[type.toLowerCase() + '_dmg_'] = [type + ' DMG Bonus','5'];
  const PROPERTY = {
    11103:'hp', 12103:'atk', 13103:'def', 11102:'hp_', 12102:'atk_', 13102:'def_',
    20103:'crit_', 21103:'crit_dmg_', 31203:'anomProf', 23203:'pen', 23103:'pen_',
    31402:'anomMas_', 12202:'impact_', 30502:'enerRegen_', 31503:'physical_dmg_',
    31603:'fire_dmg_', 31703:'ice_dmg_', 31803:'electric_dmg_', 31903:'ether_dmg_', 32303:'wind_dmg_'
  };
  const list = value => Array.isArray(value) ? value : [];
  const norm = value => String(value ?? '').normalize('NFKD').toLowerCase().replace(/[^a-z0-9%_]/g,'');
  const own = (obj,key) => Object.prototype.hasOwnProperty.call(obj,key);
  const idOf = obj => String(obj?.id ?? obj?.Id ?? '');
  const index = map => new Map(Object.values(map).map(key => [norm(key),key]));
  const setNames = index(SETS), weaponNames = index(WEAPONS), statNames = new Map();
  setNames.set('branchandbladesong','BranchBladeSong');
  for (const [key,[name]] of Object.entries(STATS)) {
    statNames.set(norm(key),key);
    statNames.set(norm(name),key);
    if (key.endsWith('_') && !name.endsWith('%')) statNames.set(norm(name + '%'),key);
    if (name.endsWith('%')) statNames.set('percent' + norm(name.slice(0,-1)),key);
  }
  function statKey(label) {
    return own(PROPERTY,label) ? PROPERTY[label] : statNames.get(norm(label)) || '';
  }
  function statName(key) { return own(STATS,key) ? STATS[key][0] : ''; }
  function setKey(label) {
    return own(SETS,label) ? SETS[label] : setNames.get(norm(String(label ?? '').replace(/\[\s*[1-6]\s*\]\s*$/,''))) || '';
  }
  function agentKey(id) { return own(AGENTS,id) ? AGENTS[id] : ''; }
  function weaponKey(id) { return own(WEAPONS,id) ? WEAPONS[id] : weaponNames.get(norm(id)) || ''; }
  function integer(value, min, max, fallback) {
    const n = Number(value);
    return Number.isInteger(n) && n >= min && n <= max ? n : fallback;
  }
  function milestone(level, explicit) {
    // A level at the exact breakpoint may or may not have been promoted.
    const min = Math.floor((level - 1) / 10);
    return integer(explicit,min,Math.min(5,Math.floor(level / 10)),min);
  }
  function weaponModel(w, catalog) {
    if (!w) return null;
    const id = idOf(w), item = catalog.weapons?.[id];
    const key = weaponKey(id) || weaponKey(w.name);
    if (!key) return null;
    const level = integer(w.level ?? w.Level,1,60,1);
    return {
      id, key, name: w.name || catalog.locs?.[item?.ItemName] || key, level,
      phase: integer(w.star ?? w.UpgradeLevel,1,5,1),
      modification: milestone(level,w.break_level ?? w.BreakLevel)
    };
  }
  function propertyKey(p) {
    const key = statKey(p?.property_id ?? p?.PropertyId);
    if (key) return key;
    const label = p?.key ?? p?.property_name ?? p;
    const suffix = /^(hp|atk|def)$/i.test(label) && /%/.test(p?.base ?? p?.value) ? '%' : '';
    return statKey(label + suffix);
  }

  // Avatar priorities use different IDs from disc rolls. A percentage
  // recommendation does not apply to the corresponding flat stat.
  const HIGHLIGHT = {
    hp_:11101, atk_:12101, def_:13101, crit_:20101, crit_dmg_:21101, pen_:23101,
    anomProf:31201, anomMas_:31401, impact_:12201, enerRegen_:30501
  };
  function highlighted(stat, priorities) {
    const id = HIGHLIGHT[propertyKey(stat)];
    return !!id && list(priorities).includes(id);
  }

  // Scanner values are totals in displayed units. Enka instead supplies a base
  // value and PropertyLevel. HoYoLAB supplies the base roll plus additions as level.
  function substat(p, rank) {
    const key = propertyKey(p), base = STATS[key]?.[rank + 2];
    if (!base) return null;
    const raw = p.value ?? p.base;
    const total = raw == null ? null : Number(String(raw).replace(/[% ,]/g,''));
    const count = p.upgrades ?? p.PropertyLevel ?? p.level ?? (p.add != null ? Number(p.add)+1 : Math.round(total/base));
    const upgrades = integer(count,1,6,0);
    if (!upgrades || total != null && (!Number.isFinite(total) || Math.abs(total - upgrades * base) > 0.001)) return null;
    return {key,upgrades};
  }
  const RANKS = ['S','A','B'];
  function discRarity(grade) { return ({2:'B',3:'A',4:'S'})[grade] || grade; }
  function modifier(stat, grade) {
    const rank = RANKS.indexOf(discRarity(grade));
    const roll = rank < 0 || !stat ? null : substat(stat,rank);
    // The first roll creates the stat. ZZZ counts only subsequent increases.
    return roll ? roll.upgrades - 1 : 0;
  }
  function discModel(entry,catalog,idx,owner) {
    if (!entry) return null;
    const d = entry.Equipment || entry, item = catalog.equipments?.Items?.[idOf(d)];
    const suit = d.equip_suit;
    const set = setKey(d.setKey ?? d.set ?? suit?.suit_id ?? item?.SuitId) || setKey(suit?.name || d.name);
    const slot = String(entry.Slot ?? d.slotKey ?? d.slot ?? d.equipment_type ?? '');
    const grade = d.rarity ?? item?.Rarity;
    const rarity = discRarity(grade);
    const rank = RANKS.indexOf(rarity);
    const level = integer(d.level ?? d.Level,owner ? 0 : 1,15 - 3 * rank,-1);
    const main = d.mainStatKey ?? d.main ?? d.main_properties?.[0] ?? d.MainPropertyList?.[0] ?? d.MainStatList?.[0];
    const mainStatKey = propertyKey(main);
    if (!set || !/^[1-6]$/.test(slot) || rank < 0 || level < 0 || !STATS[mainStatKey]?.[1].includes(slot)) return null;
    const substats = [], keys = new Set([mainStatKey]);
    let total = 0;
    for (const raw of list(d.substats ?? d.subs ?? d.properties ?? d.RandomPropertyList)) {
      const sub = substat(raw,rank);
      if (!sub || keys.has(sub.key)) return null;
      keys.add(sub.key);
      substats.push(sub);
      total += sub.upgrades;
    }
    const min = 3 - rank + Math.floor(level / 3);
    if (total < min || total > min + 1 || substats.length !== Math.min(4,total)) return null;
    return {
      id: owner ? 'equipped_' + owner + '_' + slot : 'disc_' + idx, index: idx,
      setKey: set, slotKey: slot, mainStatKey, substats, rarity, level,
      lock: !!(d.locked ?? d.lock ?? d.IsLocked), trash: !!(d.trash ?? d.IsTrash),
      location: owner || ''
    };
  }

  function agentModel(base, detail, showcase, catalog) {
    const id = idOf(base), key = agentKey(id), avatar = catalog.avatars?.[id];
    if (!key) return null;
    // A summary response can arrive before equipment and skill details. Keep
    // an available showcase build until a detailed account record arrives.
    const account = detail || base;
    const a = list(account.skills).length ? account : showcase || account;
    const enka = a.Id != null;
    const source = enka ? 'Enka' : detail || list(a.skills).length ? 'HoYoLAB' : 'Roster';
    const level = integer(a.level ?? a.Level ?? base.level,1,60,1);
    const mindscape = integer(a.rank ?? a.TalentLevel ?? base.rank,0,6,0);
    const promotion = milestone(level,enka ? Number(a.PromotionLevel) - 1 : a.promotion);
    const potential = integer(a.skill_awaken?.awaken_level ?? a.awaken_level ?? a.PotentialLevel,0,6,0);
    const skillRows = list(enka ? a.SkillLevelList : a.skills);
    const levels = new Map(skillRows.map(item => [Number(item.skill_type ?? item.Index),Number(item.level ?? item.Level)]));
    const tier = [15,25,35,45,55,60].filter(n => level >= n).length;
    const core = integer(a.CoreSkillEnhancement ?? levels.get(5) - 1,0,tier,0);
    const bonus = enka ? 0 : Number(mindscape >= 3) * 2 + Number(mindscape >= 5) * 2;
    const skills = {};
    for (const [type,name] of [[0,'basic'],[1,'special'],[2,'dodge'],[3,'chain'],[6,'assist']]) {
      skills[name] = integer(levels.get(type) - bonus,1,Math.min(12,tier * 2 + 1),1);
    }
    const equipped = [], slots = new Set();
    const items = list(enka ? a.EquippedList : a.equip);
    for (const item of items) {
      const disc = discModel(item,catalog,-1,key);
      if (!disc || slots.has(disc.slotKey)) continue;
      slots.add(disc.slotKey);
      equipped.push(disc);
    }
    equipped.sort((a,b) => Number(a.slotKey)-Number(b.slotKey));
    const w = enka ? a.Weapon : a.weapon;
    const weapon = weaponModel(w,catalog);
    return {
      id,key,name: a.name_mi18n || base.name_mi18n || catalog.locs?.[avatar?.Name] || key,
      level,promotion,mindscape,core,potential,skills,weapon,equipped,matched:0,source,
      ready: source !== 'Roster' && skillRows.length > 0 && (!w || !!weapon),
      unsupportedWeapon: !!w && !weapon, unreadable: items.length - equipped.length
    };
  }

  function signature(d) {
    const rolls = d.substats.map(s => s.key + ':' + s.upgrades).sort().join(',');
    return [d.setKey,d.slotKey,d.rarity,d.level,d.mainStatKey,rolls].join('|');
  }
  function verifiedClaims(targets,agentId) {
    const claims = new Map();
    for (const [id,target] of Object.entries(targets || {})) {
      if (id === String(agentId) || !target?.verified) continue;
      for (const sig of Object.values(target.signatures || {})) {
        if (!sig || typeof sig !== 'string') continue;
        if (!claims.has(sig)) claims.set(sig,new Map());
        claims.get(sig).set(agentKey(id) || id,id);
      }
    }
    return claims;
  }

  // A verified plan follows the stats of each piece across scans. A copy
  // allocated to that same wearer also satisfies the ordinary equipment hold.
  const agentIds = new Map(Object.entries(AGENTS).map(([id,key]) => [key,id]));
  function reservations(gear,targets,agentId,teamKeys=new Set(),mode='known') {
    const held = new Map(), verified = new Map(), pending = new Map();
    const agents = new Map(gear.agents.map(a => [a.key,a]));
    const active = agentKey(agentId) || String(agentId);
    const protectAll = mode !== 'verified' && mode !== 'team';
    function owner(key,reason,id) {
      const a = agents.get(key);
      const name = a?.name && a.name !== key ? a.name : key.replace(/([a-z0-9])([A-Z])/g,'$1 $2');
      return {id:String(id ?? a?.id ?? agentIds.get(key) ?? key), name, reason};
    }
    function assign(discId,key,id) {
      const info = owner(key,'Verified',id);
      verified.set(discId,info);
      // A teammate keeps their verified pieces even when a stale record
      // still lists an earlier wearer and other verified loans are allowed.
      if (mode !== 'team' || teamKeys.has(key)) held.set(discId,info);
    }
    for (const [sig,owners] of verifiedClaims(targets,agentId)) {
      pending.set(sig,{owners,free:[],borrowed:[],own:[],reserved:[]});
    }
    for (const d of gear.discs) {
      const key = d.location, teammate = teamKeys.has(key);
      if (key && key !== active && (protectAll || teammate))
        held.set(d.id,owner(key,teammate ? 'Teammate' : 'Equipped'));
      if (!pending.size) continue;
      const claim = pending.get(signature(d));
      if (!claim) continue;
      if (claim.owners.has(key)) {
        assign(d.id,key,claim.owners.get(key));
        claim.owners.delete(key);
      } else if (!key) claim.free.push(d.id);
      else if (held.has(d.id)) claim.reserved.push(d.id);
      else if (key === active) claim.own.push(d.id);
      else claim.borrowed.push(d.id);
    }
    for (const {owners,free,borrowed,own,reserved} of pending.values()) {
      // A delayed response can still name a former wearer. Protect a free
      // duplicate first. If no spare exists, label even an already-held
      // copy with its verified owner so the UI can explain the conflict.
      const copies = free.concat(borrowed,own,reserved);
      let i = 0;
      for (const [key,id] of owners) {
        if (i === copies.length) break;
        assign(copies[i++],key,id);
      }
    }
    return {held,verified};
  }

  function trackedConflicts(targets,agentId,discs) {
    const conflicts = new Map(), signatures = targets?.[agentId]?.signatures;
    if (!signatures) return conflicts;
    const claims = verifiedClaims(targets,agentId);
    if (!claims.size) return conflicts;
    const copies = new Map();
    // The tracker may have raw scan rows before a solver has been opened.
    // Missing or unreadable rows cannot establish a spare copy.
    for (const row of list(discs)) {
      const d = discModel(row,{},0,'');
      if (!d) continue;
      const sig = signature(d);
      copies.set(sig,(copies.get(sig) || 0)+1);
    }
    for (const [slot,sig] of Object.entries(signatures)) {
      const owners = claims.get(sig);
      if (owners && (copies.get(sig) || 0) <= owners.size)
        conflicts.set(Number(slot),owners.values().next().value);
    }
    return conflicts;
  }
  function associate(agents,discs) {
    // The scan has no server item IDs. A matching copy must be allocated only
    // once even when several agents have the same set, slot and rolls.
    const buckets = new Map();
    for (const d of discs) {
      const key = signature(d);
      if (!buckets.has(key)) buckets.set(key,[]);
      buckets.get(key).push(d);
    }
    for (const agent of agents) {
      agent.equipped = agent.equipped.map(d => {
        const pool = buckets.get(signature(d));
        if (!pool?.length) return d;
        // The order and Enka lock flags distinguish otherwise equal copies.
        // Their order in the scan breaks any remaining ties.
        let best = -1, index = 0;
        for (let i = 0; i < pool.length; i++) {
          const item = pool[i];
          let score = item.substats.every((sub,j) => sub.key === d.substats[j].key) ? 4 : 0;
          if (agent.source === 'Enka' && item.lock === d.lock) score += 2;
          if (item.trash === d.trash) score++;
          if (score > best) { best = score; index = i; }
        }
        const selected = pool.splice(index,1)[0];
        selected.location = agent.key;
        agent.matched++;
        return selected;
      });
    }
  }
  function build({catalog = {}, sections = {}, discs = []} = {}) {
    const data = key => sections[key]?.data;
    const roster = list(data('roster')?.avatar_list);
    const showcase = list(data('showcase')?.PlayerInfo?.ShowcaseDetail?.AvatarList);
    const publicById = new Map(showcase.map(a => [idOf(a),a]));
    const details = new Map();
    for (const k of Object.keys(sections)) {
      if (!/^agent:\d+$/.test(k)) continue;
      const id = k.slice(6);
      const agent = list(data(k)?.avatar_list).find(a => idOf(a) === id);
      if (agent) details.set(id,agent);
    }
    const owned = roster.length ? roster : showcase.concat([...details.values()]);
    const agents = [], seen = new Set();
    for (const base of owned) {
      const id = idOf(base);
      if (!id || seen.has(id)) continue;
      seen.add(id);
      const model = agentModel(base,details.get(id),publicById.get(id),catalog);
      if (model) agents.push(model);
    }
    const rows = list(discs).map((row,i) => discModel(row,catalog,i,'')).filter(Boolean);
    // When a disc moves, an older agent record can still claim the same
    // copy. Reserve it for the freshest detailed equipment response first.
    const refreshed=a=>a.source==='HoYoLAB'?Number(sections['agent:'+a.id]?.at||0):Number(sections.showcase?.at||0);
    associate([...agents].sort((a,b)=>refreshed(b)-refreshed(a)),rows);
    return {agents,discs:rows,ignored:list(discs).length - rows.length};
  }
  root.OptimizerGear = Object.freeze({build,statKey,statName,highlighted,modifier,setKey,agentKey,weaponKey,signature,reservations,trackedConflicts});
})(typeof window !== 'undefined' ? window : globalThis);
