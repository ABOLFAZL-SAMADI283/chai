// استخراج صفحه‌های موکاپ به فایل‌های HTML مستقل برای عکس‌برداری فروشگاه
// اجرا: node tools/extract-screens.js
const fs = require("fs");
const path = require("path");

const design = path.join(__dirname, "..", "design");
const src = fs.readFileSync(path.join(design, "mockup-v2.html"), "utf8");

// ۱) بلوک استایل
const styleMatch = src.match(/<style>([\s\S]*?)<\/style>/);
if (!styleMatch) throw new Error("style block not found");
const css = styleMatch[1].replace(/url\((['"]?)fonts\//g, "url($1../fonts/")
                           .replace(/url\((['"]?)img\//g, "url($1../img/");

// ۲) پیدا کردن یک div با شناسه و برگرداندن کل زیردرختش
function extractDiv(id) {
  const openRe = new RegExp('<div[^>]*id="' + id + '"[^>]*>', "i");
  const m = src.match(openRe);
  if (!m) return null;
  const start = m.index;
  let i = start;
  let depth = 0;
  const tagRe = /<div\b|<\/div>/gi;
  tagRe.lastIndex = start;
  let t;
  while ((t = tagRe.exec(src))) {
    if (t[0].toLowerCase().startsWith("<div")) depth++;
    else depth--;
    i = t.index;
    if (depth === 0) {
      const end = src.indexOf(">", i) + 1;
      return src.slice(start, end);
    }
  }
  return null;
}

const screens = [
  ["s-home", "01-home"],
  ["s-session", "02-session"],
  ["s-stats", "03-stats"],
  ["s-league", "04-league"],
  ["s-profile", "05-profile"],
  ["s-settings", "06-settings"],
  ["s-login", "07-login"],
  ["s-dark", "08-dark"]
];

const outDir = path.join(design, "shots");
fs.mkdirSync(outDir, { recursive: true });

const override = `
  html{scrollbar-width:none}
  ::-webkit-scrollbar{width:0!important;height:0!important;display:none!important}
  html,body{margin:0!important;padding:0!important;display:block!important;
            background:#F4EFE5!important;width:1002px;height:2238px;overflow:hidden}
  .phone{display:none!important}
  .head{display:none!important}
  .screen{position:absolute!important;left:0!important;top:0!important;
          width:334px!important;height:746px!important;border-radius:0!important;
          box-shadow:none!important;overflow:hidden!important;
          transform:scale(3);transform-origin:0 0}
  *{animation:none!important;transition:none!important;caret-color:transparent!important}
`;

for (const [id, name] of screens) {
  const markup = extractDiv(id);
  if (!markup) {
    console.log("MISSING " + id);
    continue;
  }
  const html = `<!doctype html>
<html lang="fa" dir="rtl">
<head><meta charset="utf-8"><title>${id}</title>
<style>${css}</style>
<style>${override}</style>
</head>
<body>
${markup}
</body>
</html>`;
  const file = path.join(outDir, name + ".html");
  fs.writeFileSync(file, html, "utf8");
  console.log("wrote " + file + " (" + markup.length + " bytes markup)");
}
