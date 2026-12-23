/** Rebuild the standalone Worker without installing the upstream application. */
import { build } from 'esbuild'
import { execFileSync } from 'node:child_process'
import { existsSync, mkdirSync, readFileSync, writeFileSync } from 'node:fs'
import { dirname, resolve } from 'node:path'
import { fileURLToPath } from 'node:url'

const cwd = dirname(fileURLToPath(import.meta.url))
const version = '1.15.0+zo'
const commit = '2c13fc40c4694fd8beae513493c4c8a7537173c6'
const upstream = resolve(process.env.OPTIMIZER_SOURCE || resolve(cwd, '../../build/optimizer-source'))
const git = (...args) => execFileSync('git', args, { cwd: upstream, encoding: 'utf8' }).trim()
if (!existsSync(upstream)) {
  mkdirSync(upstream, { recursive: true })
  git('clone', '--depth=1', '--single-branch', '--branch', version, '--filter=blob:none',
    '--no-checkout', 'https://github.com/frzyc/genshin-optimizer.git', '.')
  git('sparse-checkout', 'init', '--cone')
  git('sparse-checkout', 'set', ...[
    'zzz/solver', 'zzz/formula', 'zzz/consts', 'zzz/stats', 'zzz/db',
    'common/util', 'game-opt/solver', 'game-opt/engine', 'game-opt/formula', 'pando/engine'
  ].map(path => 'libs/' + path))
  git('checkout', '--detach', commit)
}
if (git('rev-parse', 'HEAD') !== commit || git('status', '--porcelain')) {
  throw new Error('Expected a clean source checkout of ' + commit)
}
const read = path => readFileSync(resolve(upstream, path), 'utf8')
// Solver imports a single type-to-tag conversion from the database barrel at runtime.
// Keep that exact function. Avoid shipping database, storage and schema dependencies.
const tagSource = read('libs/zzz/db/src/Database/DataManagers/OptConfigDataManager.ts')
  .match(/^export function StatFilterTagToTag\([\s\S]*?^}/m)?.[0]
if (!tagSource) throw new Error('Missing OptConfig stat filter conversion')
const output = resolve(cwd, '../../assets/optimizer-engine.js')
const result = await build({
  absWorkingDir: cwd,
  entryPoints: ['worker.ts'],
  bundle: true,
  minify: true,
  format: 'iife',
  platform: 'browser',
  target: 'chrome110',
  tsconfig: resolve(upstream, 'tsconfig.base.json'),
  nodePaths: [resolve(cwd, 'node_modules')],
  define: {
    'process.env.NODE_ENV': '"production"',
    'process.env.NX_SHOW_DEV_COMPONENTS': '"false"'
  },
  plugins: [{
    name: 'standalone-optimizer',
    setup(build) {
      build.onResolve({ filter: /^@genshin-optimizer\/zzz\/db$/ }, () => ({ path: 'stat-filter', namespace: 'tags' }))
      build.onLoad({ filter: /.*/, namespace: 'tags' }, () => ({ contents: tagSource, loader: 'ts' }))
      // Only buildCount is used at runtime from the coordinator package. Its
      // multi-worker entry point references a dedicated Worker URL via import.meta.
      build.onResolve({ filter: /^@genshin-optimizer\/game-opt\/solver$/ },
        () => ({ path: resolve(upstream, 'libs/game-opt/solver/src/common.ts') }))
      build.onResolve({ filter: /^solver-worker$/ }, () => ({ path: resolve(upstream, 'libs/game-opt/solver/src/worker.ts') }))
    }
  }],
  banner: { js: '/*! Zenless Optimizer ' + version + ' · ' + commit + '\n' + read('LICENSE').trim() + '\n*/' },
  metafile: true,
  write: false,
  outfile: output,
})
const emitted = Object.values(result.metafile.outputs)[0]
for (const [path, file] of Object.entries(emitted.inputs)) {
  if (file.bytesInOutput && path.includes('node_modules/')) {
    throw new Error('Review new runtime dependency before shipping: ' + path)
  }
}
if (emitted.imports.length) throw new Error('Unexpected external import')
writeFileSync(output, result.outputFiles[0].contents)
console.log('Built optimizer-engine.js, ' + emitted.bytes + ' bytes')
