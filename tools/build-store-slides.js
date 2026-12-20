// ساخت صفحه‌های «اسکرین‌شات فروشگاه» از موکاپ تأییدشده
// اجرا: node tools/build-store-slides.js  →  design/store/*.html
const fs = require("fs");
const path = require("path");

const design = path.join(__dirname, "..", "design");
const src = fs.readFileSync(path.join(design, "mockup-v2.html"), "utf8");

const styleMatch = src.match(/<style>([\s\S]*?)<\/style>/);
if (!styleMatch) throw new Error("style block not found");
const css = styleMatch[1]
  .replace(/url\((['"]?)fonts\//g, "url($1../fonts/")
  .replace(/url\((['"]?)img\//g, "url($1../img/");

function extractDiv(id) {
  const openRe = new RegExp('<div[^>]*id="' + id + '"[^>]*>', "i");
  const m = src.match(openRe);
  if (!m) return null;
  const start = m.index;
  let depth = 0, i = start;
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

// K = بزرگ‌نمایی صفحه (۳۳۴×۷۴۶ → ۶۳۴×۱۴۱۷)
const K = 1.9;
const W = Math.round(334 * K);
const H = Math.round(746 * K);

const slides = [
  {
    id: "s-home", file: "01-home", dark: false,
    title: "یک فنجان چای برای تمرکز",
    sub: "هدف را انتخاب کن، زمان را بگذار، شروع کن"
  },
  {
    id: "s-session", file: "02-session", dark: false,
    title: "تمرکز، بدون حاشیه",
    sub: "اپ‌های حواس‌پرتی بسته می‌شوند و تایمر همیشه پیش چشم است"
  },
  {
    id: "s-stats", file: "03-stats", dark: false,
    title: "آمار واقعی کارت",
    sub: "هر دقیقه‌ای که تمرکز کردی ثبت می‌شود — بدون عدد الکی",
    // نقشهٔ حرارتی در موکاپ از کادر بیرون می‌زند و نصفه پشت نوار پایین می‌ماند
    hide: ".card:has(#heat)"
  },
  {
    id: "s-league", file: "04-league", dark: false,
    title: "هر هفته یک لیگ",
    sub: "با بقیه مقایسه کن و از برنز تا پلاتین بالا برو",
    fix: (m) => honestLeague(m)
      .replace("#۴", "#۱")
      .replace("width:48%", "width:60%")
      .replace("۱۰۵ دقیقه تا لیگ نقره‌ای", "۹۵ دقیقه تا لیگ نقره‌ای")
  },
  {
    id: "s-profile", file: "05-profile", dark: false,
    title: "همه‌چیز مال خودت",
    sub: "حساب با نام کاربری و کد بازیابی — بدون شماره و ایمیل"
  },
  {
    id: "s-settings", file: "06-settings", dark: false,
    title: "تنظیمات کامل",
    sub: "تم روشن و تیره، صدا، لرزش، یادآور و اپ‌های مسدود",
    // بخش «دسترسی‌ها» در موکاپ نصفه می‌ماند؛ در عکس حذفش می‌کنیم (بچه‌های ۸ به بعدِ اسکرول)
    hide: ".scroll > *:nth-child(n+8)"
  },
  {
    id: "s-login", file: "07-login", dark: false,
    title: "ورود در چند ثانیه",
    sub: "یک نام، یک کد بازیابی؛ همین و بس"
  },
  {
    id: "s-dark", file: "08-dark", dark: true,
    title: "حالت شب واقعی",
    sub: "چشم‌ات هم بعد از ساعت ۱۲ چای می‌خواهد"
  }
];

const outDir = path.join(design, "store");
fs.mkdirSync(outDir, { recursive: true });

// چند اصلاح متن موکاپ برای عکس‌های فروشگاه (جملات نیمه‌کاره در موکاپ دیده نشوند)
function polish(html) {
  return html
    .replace(/می‌خوام\.\.\./g, "چی می‌خوای؟")
    .replace(/می‌خوام…/g, "چی می‌خوای؟")
    // کد بازیابی نمونه در عکس فروشگاه نمایش داده نشود (کاربر فکر نکند کد واقعی است)
    .replace(/CH-[A-Z0-9]{4}-[A-Z0-9]{3}/g, "•••-••••-•••")
    // «N نفر» جای‌نگهدارِ موکاپ است؛ عدد ساختگی نشان نمی‌دهیم
    .replace(/«همین الان N نفر در حال تمرکزند»/g, "فقط آدم‌های واقعیِ همین حالا — بدون عدد ساختگی");
}

// اسکریپت موکاپ، فنجان و نقشهٔ حرارتی را با JS می‌کشد؛ بدون آن صفحه‌ها خالی می‌مانند.
const scriptMatch = src.match(/<script>([\s\S]*?)<\/script>/);
const mockScript = scriptMatch
  ? "const _get = id => document.getElementById(id) || document.createElement('div');\n" +
    scriptMatch[1].replace(/document\.getElementById\(/g, "_get(")
  : "";

/**
 * صفحهٔ لیگ در موکاپ چند کاربر تخیلی دارد. عکس فروشگاه نباید کاربر جعلی نشان بدهد،
 * پس فقط ردیف واقعی («من») را نگه می‌داریم و همان جملهٔ صادقانهٔ اپ را می‌گذاریم.
 */
function honestLeague(html) {
  const a = html.indexOf("<!-- سکوی سه‌نفره -->");
  const b = html.indexOf("<!-- دوئل -->");
  if (a < 0 || b < 0 || b < a) return html;
  const replacement = `<div class="card tight">
          <div class="between" style="margin-bottom:2px"><div class="t3">جدول هفتگی</div><div class="s2">تا دوشنبه</div></div>
          <div class="lrow"><div class="lrank">۱</div><div class="lav">🙂</div>
            <div class="grow"><div class="lname">ابوالفضل <span class="pill mint" style="padding:2px 7px;font-size:8.5px">تو</span></div><div class="lmeta">برنزی</div></div>
            <div class="lscore num">۱۴۵′</div></div>
          <div style="font-size:9.5px;color:var(--ink2);text-align:center;padding:10px 6px 2px;line-height:1.7">
            هنوز کسی در این هفته ثبت نشده — تو اولین نفر باش
          </div>
        </div>

        <div style="height:12px"></div>

        <div class="card tight">
          <div class="t3">🎯 چالش روزانه</div>
          <div class="s1" style="margin-top:6px;font-size:11px;color:var(--ink)">امروز ۳۰ دقیقه تمرکز کن و به بقیه هم انگیزه بده</div>
          <div style="height:10px"></div>
          <div class="chip" style="display:flex;align-items:center;justify-content:center;width:100%;box-sizing:border-box;background:var(--mint);color:var(--brand);font-weight:700;padding:11px 0">شرکت می‌کنم</div>
        </div>

        <div style="height:12px"></div>

        `;
  return html.slice(0, a) + replacement + html.slice(b);
}

for (const s of slides) {
  const markup = (() => {
    const raw = extractDiv(s.id);
    if (!raw) return null;
    return s.fix ? s.fix(raw) : raw;
  })();
  if (!markup) { console.log("MISSING " + s.id); continue; }

  const bg = s.dark
    ? "radial-gradient(120% 80% at 50% 0%, #123A34 0%, #0B1614 60%, #08110F 100%)"
    : "radial-gradient(120% 80% at 50% 0%, #FBF7EF 0%, #F4EFE5 55%, #EDE5D6 100%)";
  const ink = s.dark ? "#EDF6F3" : "#12211E";
  const ink2 = s.dark ? "#9CB8B1" : "#6E807C";
  const accent = s.dark ? "#2DD4BF" : "#0F766E";
  const shadow = s.dark
    ? "0 40px 90px rgba(0,0,0,.55), 0 8px 24px rgba(0,0,0,.45)"
    : "0 40px 90px rgba(20,40,36,.22), 0 8px 24px rgba(20,40,36,.12)";

  const html = `<!doctype html>
<html lang="fa" dir="rtl">
<head>
<meta charset="utf-8">
<title>${s.file}</title>
<style>${css}</style>
<style>
  html,body{margin:0;padding:0;width:100vw;height:100vh;overflow:hidden}
  body{background:${bg};font-family:'Vazirmatn',system-ui,sans-serif;color:${ink};
       display:flex;flex-direction:column;align-items:center;padding:0 0 0 0}
  .cap{width:100%;padding:74px 70px 0;text-align:center;box-sizing:border-box}
  .cap h1{margin:0;font-size:52px;font-weight:800;line-height:1.28;letter-spacing:-.5px;color:${ink}}
  .cap p{margin:16px 0 0;font-size:27px;font-weight:500;line-height:1.55;color:${ink2}}
  .brand{display:flex;align-items:center;justify-content:center;gap:10px;margin-top:26px}
  .dot{width:14px;height:14px;border-radius:4px;background:${accent}}
  .brand span{font-size:22px;font-weight:700;color:${accent}}
  .stage{margin-top:44px;width:${W}px;height:${H}px;flex:0 0 auto;position:relative}
  .frame{width:${W}px;height:${H}px;border-radius:46px;overflow:hidden;position:absolute;
         top:0;left:0;box-shadow:${shadow};background:${s.dark ? "#0B1614" : "#F4EFE5"}}
  .frame::after{content:"";position:absolute;inset:0;border-radius:46px;
                border:1px solid ${s.dark ? "rgba(255,255,255,.10)" : "rgba(18,33,30,.10)"};
                pointer-events:none;box-sizing:border-box}
  .frame .screen{position:absolute!important;left:0!important;top:0!important;
                 width:334px!important;height:746px!important;border-radius:0!important;
                 transform:scale(${K});transform-origin:0 0;box-shadow:none!important}
  .foot{margin-top:auto;margin-bottom:34px;font-size:22px;font-weight:600;color:${ink2};opacity:.85}
  *{animation:none!important;transition:none!important;caret-color:transparent!important}
  .head,.phone{display:none!important}
  ${s.hide ? `.screen ${s.hide}{display:none!important}` : ""}
</style>
</head>
<body class="${s.file}">
  <div class="cap">
    <h1>${s.title}</h1>
    <p>${s.sub}</p>
    <div class="brand"><i class="dot"></i><span>چای</span></div>
  </div>
  <div class="stage"><div class="frame">${markup}</div></div>
  <div class="foot">تمرکز، با یک فنجان چای</div>
  <script>${mockScript}</script>
</body>
</html>`;

  fs.writeFileSync(path.join(outDir, s.file + ".html"), polish(html), "utf8");
  console.log("slide " + s.file + "  " + W + "x" + H);
}
