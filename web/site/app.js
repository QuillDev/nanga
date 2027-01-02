// Asks the server, decodes pictures and keeps the library in this browser.
import { createWindow } from './native.js'

const KEY = 'nanga.library', COVER = [360, 540], PAGE_W = 1600, MOST_H = 8192
const encoder = new TextEncoder(), decoder = new TextDecoder()
let page, id

function onError(error) {
  console.error(error)
  document.querySelector('canvas').hidden = true
  const note = document.querySelector('p')
  note.textContent = error.message; note.hidden = false
}
const words = (at, n) => decoder.decode(new Uint8Array(page.wasm.memory.buffer, at >>> 0, n >>> 0))

// Lends each list of bytes to `call` as an address and a length.
function lend(lists, call) {
  if (page.signal.aborted) return
  try {
    const e = page.wasm, held = lists.map(b => [e.blood_alloc(Math.max(b.length, 1), 16) >>> 0, b])
    if (held.some(([at]) => !at)) throw Error('Out of memory')
    for (const [at, b] of held) new Uint8Array(e.memory.buffer, at, b.length).set(b)
    const result = call(...held.flatMap(([at, b]) => [at, b.length]))
    // A trap retires the instance, so even freeing the buffers must wait for success.
    if (!page.signal.aborted) for (const [at, b] of held) e.blood_free(at, Math.max(b.length, 1))
    return result
  } catch (error) { page.fail(error); throw error }
}

const pause = ms => new Promise(done => setTimeout(done, ms))
async function get(url, options) {
  for (let tries = 0; ; tries++) {
    const got = await fetch(url, options)
    if (got.status !== 503 || tries === 5) return got
    await pause(500 * (tries + 1))
  }
}

async function ask(question) {
  let reply
  try {
    const got = await get('/ask', { method: 'POST', body: question })
    if (!got.ok) throw Error(`ask: ${got.status}`)
    reply = await got.text()
  } catch {
    const { kind, turn, source, chapter } = JSON.parse(question)
    reply = JSON.stringify({ kind, turn, source, chapter: chapter?.id ?? '', books: null, about: null, pages: null })
  }
  lend([encoder.encode(reply)], (at, n) => page.wasm.nanga_hear(id, at, n))
  page.wake()
}

async function show(url, isCover) {
  let pixels = new Uint8Array(0), w = 0, h = 0
  try {
    const got = await get(url)
    if (!got.ok) throw Error(`picture: ${got.status}`)
    const bitmap = await createImageBitmap(await got.blob())
    let { width: sw, height: sh } = bitmap, sx = 0, sy = 0
    if (isCover) {
      const [cw, ch] = sw * 3 > sh * 2 ? [sh * 2 / 3, sh] : [sw, sw * 3 / 2]
      sx = (sw - cw) / 2; sy = (sh - ch) / 2; sw = cw; sh = ch
    }
    const scale = Math.min(1, (isCover ? COVER[0] : PAGE_W) / sw, MOST_H / sh)
    w = Math.max(1, Math.round(sw * scale)); h = Math.max(1, Math.round(sh * scale))
    const canvas = Object.assign(document.createElement('canvas'), { width: w, height: h })
    const ink = canvas.getContext('2d', { willReadFrequently: true })
    ink.imageSmoothingQuality = 'high'
    ink.drawImage(bitmap, sx, sy, sw, sh, 0, 0, w, h)
    bitmap.close()
    pixels = new Uint8Array(ink.getImageData(0, 0, w, h).data.buffer)
  } catch (error) { console.warn(error); w = h = 0; pixels = new Uint8Array(0) }
  lend([encoder.encode(url), pixels], (at, n, px, len) => page.wasm.nanga_shown(id, at, n, px, len, w, h))
  page.wake()
}

try {
  const sources = new Uint8Array(await (await fetch('sources.json')).arrayBuffer())
  page = await createWindow({
    onError,
    imports: {
      nanga_ask: (at, n) => { ask(words(at, n)).catch(page.fail) },
      nanga_picture: (at, n, isCover) => { show(words(at, n), isCover !== 0).catch(page.fail) },
      nanga_save: (at, n) => { try { localStorage.setItem(KEY, words(at, n)) } catch (error) { console.warn(error) } },
    },
  })
  let saved = '{}'
  try { saved = localStorage.getItem(KEY) ?? '{}' } catch {}
  const isTouch = matchMedia('(pointer: coarse)').matches ? 1 : 0
  id = lend([sources, encoder.encode(saved)], (...at) => page.wasm.native_open(innerWidth, innerHeight, isTouch, ...at))
  if (!id) throw Error('The window could not open.')
  page.run(() => page.wasm.native_turn(id, Math.floor(Date.now() / 1000)))
} catch (error) { if (page) page.fail(error); else onError(error) }
