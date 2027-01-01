import assert from 'node:assert/strict';
import { readFileSync, readdirSync } from 'node:fs';
import { dirname, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const root = resolve(dirname(fileURLToPath(import.meta.url)), '../..');
const res = resolve(root, 'app/src/main/res');

function resources(directory) {
  const result = new Map();
  for (const file of readdirSync(resolve(res, directory)).filter(name => /^strings.*\.xml$/.test(name))) {
    const xml = readFileSync(resolve(res, directory, file), 'utf8');
    for (const [, type, attributes, body] of xml.matchAll(/<(string|plurals|string-array)\b([^>]*)>([\s\S]*?)<\/\1>/g)) {
      if (/translatable="false"/.test(attributes)) continue;
      const name = /\bname="([^"]+)"/.exec(attributes)?.[1];
      assert(name, `${directory}/${file}: unnamed resource`);
      assert(!result.has(name), `${directory}: duplicate ${name}`);
      const items = type === 'string' ? [body] : [...body.matchAll(/<item\b[^>]*>([\s\S]*?)<\/item>/g)].map(item => item[1]);
      assert(items.length, `${directory}: empty ${name}`);
      result.set(name, { type, body, items });
    }
  }
  return result;
}

function argumentsOf(value) {
  let next = 1;
  const args = new Set();
  for (const [, index, type] of value.matchAll(/%(?:(\d+)\$)?[-#+ 0,(]*\d*(?:\.\d+)?([a-zA-Z%])/g)) {
    if (type === '%' || type === 'n') continue;
    args.add(`${index ?? next++}:${type}`);
  }
  return [...args].sort();
}

const base = resources('values');
const english = resources('values-en');
assert.equal(base.get('display_locale_tag')?.body, 'ja', 'Japanese formatting marker');
assert.equal(english.get('display_locale_tag')?.body, 'en', 'English formatting marker');
assert.deepEqual([...english.keys()].sort(), [...base.keys()].sort(), 'English resources are missing or obsolete');
for (const [name, source] of base) {
  const translated = english.get(name);
  assert.equal(translated.type, source.type, `${name}: resource type changed`);
  assert(!/[\p{Script=Hiragana}\p{Script=Katakana}\p{Script=Han}]/u.test(translated.body), `${name}: Japanese text in English resource`);
  for (const item of translated.items) {
    assert.deepEqual(argumentsOf(item), argumentsOf(source.items[0]), `${name}: format arguments changed`);
  }
  if (source.type === 'string-array') assert.equal(translated.items.length, source.items.length, `${name}: array order/length`);
  if (source.type === 'plurals') {
    assert(/quantity="one"/.test(translated.body), `${name}: English singular missing`);
    assert(/quantity="other"/.test(translated.body), `${name}: English plural missing`);
  }
}
const manifest = readFileSync(resolve(root, 'app/src/main/AndroidManifest.xml'), 'utf8');
assert(manifest.includes('android:localeConfig="@xml/locales_config"'));
const locales = readFileSync(resolve(res, 'xml/locales_config.xml'), 'utf8');
assert.deepEqual([...locales.matchAll(/<locale\s+android:name="([^"]+)"/g)].map(match => match[1]), ['ja', 'en']);
assert.match(readFileSync(resolve(root, 'app/build.gradle'), 'utf8'),
  /bundle\s*\{\s*language\s*\{\s*enableSplit\s*=\s*false/, 'Both languages must be available offline');
console.log(`Localization verified: ${base.size} Japanese/English resources, format arguments, arrays and plurals.`);
