// Generates line-icon vector drawables for the Chai 2.1 "فنجان و دفتر" design.
const fs = require('fs');
const path = require('path');
const out = path.join(__dirname, '..', 'app', 'src', 'main', 'res', 'drawable');

const ICONS = {
  ic_ln_cup: ['M5 8.5h11v5.6a5.5 5.5 0 0 1-11 0V8.5Z', 'M16 10h1.7a2.8 2.8 0 0 1 0 5.6H16', 'M8.3 3.4c-.7 1.1.7 1.9.1 3.1M12 3.4c-.7 1.1.7 1.9.1 3.1', 'M5.5 21h10'],
  ic_ln_streak: ['M12.2 3.4c1.3 3 4.9 5.2 4.9 9.5a5.1 5.1 0 0 1-10.2 0c0-1.9.7-3.5 1.9-4.9.2 1.4.9 2.3 1.9 2.9-.2-2.7.1-5.2 1.5-7.5Z', 'M12 17.4c-.9-.5-1.4-1.2-1.4-2.1 0-.8.6-1.3 1.1-2.1.8.6 1.7 1.4 1.7 2.3 0 .9-.6 1.6-1.4 1.9Z'],
  ic_ln_settings: ['M4 7.5h9M17.5 7.5H20M4 16.5h2.5M11 16.5h9', 'M13 7.5a2.2 2.2 0 1 0 4.4 0a2.2 2.2 0 1 0 -4.4 0Z', 'M6.6 16.5a2.2 2.2 0 1 0 4.4 0a2.2 2.2 0 1 0 -4.4 0Z'],
  ic_ln_study: ['M3 9.4 12 5l9 4.4-9 4.4L3 9.4Z', 'M7 11.7v4.1c2.8 2 7.2 2 10 0v-4.1', 'M21 9.6v5'],
  ic_ln_book: ['M4 5.6c2.8-.8 5.5-.4 8 1.2 2.5-1.6 5.2-2 8-1.2v13c-2.8-.8-5.5-.4-8 1.2-2.5-1.6-5.2-2-8-1.2v-13Z', 'M12 6.8v13'],
  ic_ln_work: ['M5.7 7.5h12.6a2.2 2.2 0 0 1 2.2 2.2v7.6a2.2 2.2 0 0 1-2.2 2.2H5.7a2.2 2.2 0 0 1-2.2-2.2V9.7a2.2 2.2 0 0 1 2.2-2.2Z', 'M9 7.5V6a1.6 1.6 0 0 1 1.6-1.6h2.8A1.6 1.6 0 0 1 15 6v1.5', 'M3.5 13h17'],
  ic_ln_gym: ['M7 9.5v5M4.3 10.5v3M17 9.5v5M19.7 10.5v3M7 12h10'],
  ic_ln_sleep: ['M19.2 14.6A8 8 0 1 1 9.4 4.8a6.4 6.4 0 0 0 9.8 9.8Z', 'M17.5 4.5v2.2M16.4 5.6h2.2'],
  ic_ln_lock: ['M7.9 10.5h8.2a2.4 2.4 0 0 1 2.4 2.4v4.7a2.4 2.4 0 0 1-2.4 2.4H7.9a2.4 2.4 0 0 1-2.4-2.4v-4.7a2.4 2.4 0 0 1 2.4-2.4Z', 'M8.5 10.5V8a3.5 3.5 0 0 1 7 0v2.5', 'M12 14.3v2.2'],
  ic_ln_pause: ['M7 6.6a1.1 1.1 0 0 1 1.1-1.1h1.2a1.1 1.1 0 0 1 1.1 1.1v10.8a1.1 1.1 0 0 1-1.1 1.1H8.1A1.1 1.1 0 0 1 7 17.4Z', 'M13.6 6.6a1.1 1.1 0 0 1 1.1-1.1h1.2a1.1 1.1 0 0 1 1.1 1.1v10.8a1.1 1.1 0 0 1-1.1 1.1h-1.2a1.1 1.1 0 0 1-1.1-1.1Z'],
  ic_ln_stop: ['M8.9 6.5h6.2a2.4 2.4 0 0 1 2.4 2.4v6.2a2.4 2.4 0 0 1-2.4 2.4H8.9a2.4 2.4 0 0 1-2.4-2.4V8.9a2.4 2.4 0 0 1 2.4-2.4Z'],
  ic_ln_play: ['M8 5.6v12.8c0 .8.9 1.3 1.6.9l10-6.4c.6-.4.6-1.4 0-1.8l-10-6.4c-.7-.4-1.6.1-1.6.9Z'],
  ic_ln_check: ['M5 12.5 10 17.5 19 7.5'],
  ic_ln_chev: ['M14.5 5.5 8 12l6.5 6.5'],
  ic_ln_share: ['M12 15.5V4M8 8l4-4 4 4M5.5 13v6.5h13V13'],
  ic_ln_doc: ['M7 3.5h6.8l4.2 4.2v12.8H7z', 'M13.8 3.5v4.2H18M9.8 12h5.4M9.8 15.5h5.4'],
  ic_ln_shield: ['M12 3.5 19 6v6c0 4.2-3 7-7 8.5C8 19 5 16.2 5 12V6l7-2.5Z', 'M9 12l2.2 2.2L15.2 10'],
  ic_ln_trash: ['M5 7h14M9.5 7V4.5h5V7M7 7l.8 13h8.4L17 7', 'M10.3 10.5v6M13.7 10.5v6'],
  ic_ln_bell: ['M6 16.5V11a6 6 0 0 1 12 0v5.5l1.5 2h-15L6 16.5Z', 'M10 20.5a2.2 2.2 0 0 0 4 0'],
  ic_ln_sound: ['M4 10v4h3l4.2 3.6V6.4L7 10H4Z', 'M15 9.5a4 4 0 0 1 0 5M17.5 7a7.5 7.5 0 0 1 0 10'],
  ic_ln_vibrate: ['M10.6 5h2.8A1.6 1.6 0 0 1 15 6.6v10.8a1.6 1.6 0 0 1-1.6 1.6h-2.8A1.6 1.6 0 0 1 9 17.4V6.6A1.6 1.6 0 0 1 10.6 5Z', 'M6 8.5v7M18 8.5v7'],
  ic_ln_theme: ['M4 12a8 8 0 1 0 16 0a8 8 0 1 0 -16 0Z', 'M12 4a8 8 0 0 1 0 16Z'],
  ic_ln_timer: ['M5 13.3a7 7 0 1 0 14 0a7 7 0 1 0 -14 0Z', 'M12 9.5v3.8l2.4 1.9M9.8 3.2h4.4'],
  ic_ln_apps: ['M6.1 4.5h2.8A1.6 1.6 0 0 1 10.5 6.1v2.8a1.6 1.6 0 0 1-1.6 1.6H6.1A1.6 1.6 0 0 1 4.5 8.9V6.1A1.6 1.6 0 0 1 6.1 4.5Z', 'M15.1 4.5h2.8a1.6 1.6 0 0 1 1.6 1.6v2.8a1.6 1.6 0 0 1-1.6 1.6h-2.8a1.6 1.6 0 0 1-1.6-1.6V6.1a1.6 1.6 0 0 1 1.6-1.6Z', 'M6.1 13.5h2.8a1.6 1.6 0 0 1 1.6 1.6v2.8a1.6 1.6 0 0 1-1.6 1.6H6.1A1.6 1.6 0 0 1 4.5 17.9v-2.8a1.6 1.6 0 0 1 1.6-1.6Z', 'M15.1 13.5h2.8a1.6 1.6 0 0 1 1.6 1.6v2.8a1.6 1.6 0 0 1-1.6 1.6h-2.8a1.6 1.6 0 0 1-1.6-1.6v-2.8a1.6 1.6 0 0 1 1.6-1.6Z']
};

const FILLED = new Set(['ic_ln_pause', 'ic_ln_stop', 'ic_ln_play']);

for (const [name, paths] of Object.entries(ICONS)) {
  const filledAll = FILLED.has(name);
  const body = paths.map(p => {
    if (filledAll) {
      return `    <path android:fillColor="#FF000000" android:pathData="${p}" />`;
    }
    return `    <path android:fillColor="#00000000" android:pathData="${p}" android:strokeColor="#FF000000" android:strokeLineCap="round" android:strokeLineJoin="round" android:strokeWidth="1.8" />`;
  }).join('\n');
  const xml = `<?xml version="1.0" encoding="utf-8"?>\n<vector xmlns:android="http://schemas.android.com/apk/res/android"\n    android:width="24dp"\n    android:height="24dp"\n    android:viewportWidth="24"\n    android:viewportHeight="24">\n${body}\n</vector>\n`;
  fs.writeFileSync(path.join(out, name + '.xml'), xml, 'utf8');
}
console.log('icons written:', Object.keys(ICONS).length);
