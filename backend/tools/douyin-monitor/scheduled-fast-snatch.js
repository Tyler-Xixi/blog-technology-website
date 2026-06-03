const fs = require("fs");
const path = require("path");
const readline = require("readline");
const { chromium } = require("playwright");

const DEFAULT_URL = "https://live.douyin.com/952520575686?anchor_id=";
const DEFAULT_TIMES = ["10:30", "12:30", "14:30", "16:30"];
const DEFAULT_TARGET_PRICES = ["799", "719"];
const DEFAULT_KEYWORDS = [
  "Geil",
  "\u91d1\u90a6",
  "\u5de8\u87f9",
  "\u5347\u7ea7\u6b3e",
  "DDR5",
  "ddr5",
  "6000",
  "C40",
  "CL40",
  "\u53f0\u5f0f\u673a",
  "\u5185\u5b58\u6761",
  "16G",
  "\u767d\u8272"
];
const DEFAULT_STRONG_KEYWORDS = ["Geil", "\u91d1\u90a6", "\u5de8\u87f9"];
const DEFAULT_BUY_TEXTS = [
  "\u7acb\u5373\u8d2d\u4e70",
  "\u53bb\u8d2d\u4e70",
  "\u9a6c\u4e0a\u62a2",
  "\u7acb\u5373\u62a2\u8d2d",
  "\u62a2\u8d2d",
  "\u8d2d\u4e70",
  "\u53bb\u4e0b\u5355",
  "\u4e0b\u5355"
];
const DEFAULT_PAYMENT_TEXTS = [
  "\u63d0\u4ea4\u8ba2\u5355",
  "\u786e\u8ba4\u8ba2\u5355",
  "\u7acb\u5373\u652f\u4ed8",
  "\u786e\u8ba4\u652f\u4ed8",
  "\u53bb\u652f\u4ed8",
  "\u652f\u4ed8",
  "\u7acb\u5373\u4ed8\u6b3e",
  "\u786e\u8ba4\u4ed8\u6b3e",
  "\u4ed8\u6b3e"
];
const DEFAULT_CLOSE_TEXTS = [
  "\u6211\u77e5\u9053\u4e86",
  "\u77e5\u9053\u4e86",
  "\u6682\u4e0d\u5f00\u542f",
  "\u4ee5\u540e\u518d\u8bf4",
  "\u53d6\u6d88",
  "\u5173\u95ed"
];
const PANEL_OPEN_TEXTS = [
  "\u5c0f\u9ec4\u8f66",
  "\u8d2d\u7269\u8f66"
];
const PANEL_MARKERS = [
  "\u5168\u90e8\u5546\u54c1",
  "\u5546\u54c1\u5217\u8868",
  "\u8d2d\u7269\u8f66",
  "\u7acb\u5373\u8d2d\u4e70",
  "\u53bb\u8d2d\u4e70",
  "\u62a2\u8d2d"
];
const DISABLED_TEXTS = [
  "\u5df2\u62a2\u5149",
  "\u552e\u7f44",
  "\u65e0\u8d27",
  "\u6682\u65e0\u5e93\u5b58",
  "\u4e0d\u53ef\u8d2d\u4e70",
  "\u5373\u5c06\u5f00\u62a2",
  "\u672a\u5f00\u59cb",
  "\u63d0\u9192\u6211",
  "\u9884\u7ea6"
];

function parseArgs(argv) {
  const args = {
    url: process.env.LIVE_URL || DEFAULT_URL,
    times: splitList(process.env.SALE_TIMES, DEFAULT_TIMES).map(normalizeTimeText),
    targetPrice: process.env.TARGET_PRICE || DEFAULT_TARGET_PRICES.join(","),
    keywords: splitList(process.env.TARGET_KEYWORDS, DEFAULT_KEYWORDS),
    strongKeywords: splitList(process.env.STRONG_KEYWORDS, DEFAULT_STRONG_KEYWORDS),
    minKeywordHits: Number(process.env.MIN_KEYWORD_HITS || 3),
    buyTexts: splitList(process.env.BUY_TEXTS, DEFAULT_BUY_TEXTS),
    paymentTexts: splitList(process.env.PAYMENT_TEXTS, DEFAULT_PAYMENT_TEXTS),
    leadMs: Number(process.env.LEAD_MS || 75000),
    afterMs: Number(process.env.AFTER_MS || 180000),
    turboPollMs: Number(process.env.TURBO_POLL_MS || 60),
    idlePollMs: Number(process.env.IDLE_POLL_MS || 1500),
    idleProbeMs: Number(process.env.IDLE_PROBE_MS || 8000),
    panelPollMs: Number(process.env.PANEL_POLL_MS || 1500),
    paymentClickLimit: Number(process.env.PAYMENT_CLICK_LIMIT || 2),
    paymentWaitMs: Number(process.env.PAYMENT_WAIT_MS || 6000),
    afterClickDelayMs: Number(process.env.AFTER_CLICK_DELAY_MS || 80),
    keepOpen: parseBoolean(process.env.KEEP_OPEN, true),
    alwaysOn: parseBoolean(process.env.ALWAYS_ON, false),
    headless: parseBoolean(process.env.HEADLESS, false),
    browserChannel: process.env.BROWSER_CHANNEL || "msedge",
    profileDir: process.env.PROFILE_DIR || path.resolve(__dirname, ".runtime", "douyin-scheduled-profile"),
    outputDir: process.env.OUTPUT_DIR || path.resolve(__dirname, "..", "..", "output", "playwright", "douyin-scheduled-snatch")
  };

  for (let index = 0; index < argv.length; index += 1) {
    const arg = argv[index];
    const next = argv[index + 1];
    if (arg === "--url" && next) {
      args.url = next;
      index += 1;
    } else if (arg === "--times" && next) {
      args.times = splitList(next).map(normalizeTimeText);
      index += 1;
    } else if (arg === "--target-price" && next !== undefined) {
      args.targetPrice = next;
      index += 1;
    } else if (arg === "--keywords" && next) {
      args.keywords = splitList(next);
      index += 1;
    } else if (arg === "--strong-keywords" && next) {
      args.strongKeywords = splitList(next);
      index += 1;
    } else if (arg === "--min-keyword-hits" && next) {
      args.minKeywordHits = Number(next);
      index += 1;
    } else if (arg === "--buy-texts" && next) {
      args.buyTexts = splitList(next);
      index += 1;
    } else if (arg === "--payment-texts" && next) {
      args.paymentTexts = splitList(next);
      index += 1;
    } else if (arg === "--lead-ms" && next) {
      args.leadMs = Number(next);
      index += 1;
    } else if (arg === "--after-ms" && next) {
      args.afterMs = Number(next);
      index += 1;
    } else if (arg === "--turbo-poll-ms" && next) {
      args.turboPollMs = Number(next);
      index += 1;
    } else if (arg === "--idle-poll-ms" && next) {
      args.idlePollMs = Number(next);
      index += 1;
    } else if (arg === "--idle-probe-ms" && next) {
      args.idleProbeMs = Number(next);
      index += 1;
    } else if (arg === "--panel-poll-ms" && next) {
      args.panelPollMs = Number(next);
      index += 1;
    } else if (arg === "--payment-click-limit" && next) {
      args.paymentClickLimit = Number(next);
      index += 1;
    } else if (arg === "--payment-wait-ms" && next) {
      args.paymentWaitMs = Number(next);
      index += 1;
    } else if (arg === "--after-click-delay-ms" && next) {
      args.afterClickDelayMs = Number(next);
      index += 1;
    } else if (arg === "--profile-dir" && next) {
      args.profileDir = path.resolve(next);
      index += 1;
    } else if (arg === "--output-dir" && next) {
      args.outputDir = path.resolve(next);
      index += 1;
    } else if (arg === "--browser-channel" && next) {
      args.browserChannel = next;
      index += 1;
    } else if (arg === "--always-on") {
      args.alwaysOn = true;
    } else if (arg === "--headless") {
      args.headless = true;
    } else if (arg === "--no-keep-open") {
      args.keepOpen = false;
    } else if (arg === "--help" || arg === "-h") {
      printHelp();
      process.exit(0);
    }
  }

  normalizeArgs(args);
  return args;
}

function splitList(value, fallback = []) {
  const source = value === undefined || value === null || value === "" ? fallback : value;
  if (Array.isArray(source)) {
    return source.map((item) => String(item).trim()).filter(Boolean);
  }
  return String(source).split(",").map((item) => item.trim()).filter(Boolean);
}

function parseBoolean(value, fallback) {
  if (value === undefined || value === null || value === "") {
    return fallback;
  }
  return ["1", "true", "yes", "y", "on"].includes(String(value).toLowerCase());
}

function normalizeTimeText(value) {
  const text = String(value).trim().replace(".", ":");
  const match = text.match(/^(\d{1,2}):(\d{1,2})$/);
  if (!match) {
    throw new Error(`Invalid time: ${value}. Use HH:mm, for example 10:30.`);
  }
  const hour = Number(match[1]);
  const minute = Number(match[2]);
  if (hour < 0 || hour > 23 || minute < 0 || minute > 59) {
    throw new Error(`Invalid time: ${value}`);
  }
  return `${String(hour).padStart(2, "0")}:${String(minute).padStart(2, "0")}`;
}

function normalizeArgs(args) {
  args.times = [...new Set(args.times)].sort();
  args.targetPrices = splitList(args.targetPrice)
    .map((price) => String(price).replace(/[^\d.]/g, ""))
    .filter(Boolean);
  args.targetPrice = args.targetPrices.join(",");
  if (!Number.isFinite(args.minKeywordHits) || args.minKeywordHits < 1) args.minKeywordHits = 3;
  if (!Number.isFinite(args.leadMs) || args.leadMs < 0) args.leadMs = 75000;
  if (!Number.isFinite(args.afterMs) || args.afterMs < 1000) args.afterMs = 180000;
  if (!Number.isFinite(args.turboPollMs) || args.turboPollMs < 30) args.turboPollMs = 60;
  if (!Number.isFinite(args.idlePollMs) || args.idlePollMs < 300) args.idlePollMs = 1500;
  if (!Number.isFinite(args.idleProbeMs) || args.idleProbeMs < 1000) args.idleProbeMs = 8000;
  if (!Number.isFinite(args.panelPollMs) || args.panelPollMs < 500) args.panelPollMs = 1500;
  if (!Number.isFinite(args.paymentClickLimit) || args.paymentClickLimit < 1) args.paymentClickLimit = 2;
  if (!Number.isFinite(args.paymentWaitMs) || args.paymentWaitMs < 500) args.paymentWaitMs = 6000;
  if (!Number.isFinite(args.afterClickDelayMs) || args.afterClickDelayMs < 0) args.afterClickDelayMs = 80;
}

function printHelp() {
  console.log(`
Usage:
  node scheduled-fast-snatch.js

Default target:
  Geil / Jinbang JuXie DDR5 6000 C40 16G, price 799 or 719

Options:
  --times <a,b,c>              Sale times. Default: ${DEFAULT_TIMES.join(",")}
  --target-price <a,b>         Price filters. Default: ${DEFAULT_TARGET_PRICES.join(",")}
  --keywords <a,b,c>           Product keywords.
  --strong-keywords <a,b,c>    Require at least one strong keyword.
  --min-keyword-hits <n>       Minimum keyword hits. Default: 3
  --lead-ms <ms>               Turbo starts before sale time. Default: 75000
  --after-ms <ms>              Turbo continues after sale time. Default: 180000
  --turbo-poll-ms <ms>         Turbo scan interval. Default: 60
  --idle-probe-ms <ms>         Slow scan interval outside sale window. Default: 8000
  --always-on                  Use turbo scan all the time.
  --payment-click-limit <n>    Payment/submit click attempts. Default: 2
  --payment-wait-ms <ms>       Wait for payment button after buy. Default: 6000
`);
}

function ensureDir(dir) {
  fs.mkdirSync(dir, { recursive: true });
}

function sleep(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}

function nowStamp() {
  return new Date().toISOString().replace(/[:.]/g, "-");
}

function log(message, payload) {
  const prefix = `[${new Date().toLocaleString()}]`;
  if (payload === undefined) {
    console.log(`${prefix} ${message}`);
    return;
  }
  console.log(`${prefix} ${message}`, payload);
}

function makeAbortController() {
  const state = { stopped: false };
  readline.emitKeypressEvents(process.stdin);
  if (process.stdin.isTTY) process.stdin.setRawMode(true);
  process.stdin.on("keypress", (_str, key) => {
    if (key && key.ctrl && key.name === "c") {
      state.stopped = true;
      process.exitCode = 130;
    }
    if (key && key.name === "q") state.stopped = true;
  });
  return state;
}

function scheduleState(times, leadMs, afterMs, date = new Date()) {
  const windows = [];
  for (const time of times) {
    const [hour, minute] = time.split(":").map(Number);
    for (const dayOffset of [0, 1]) {
      const sale = new Date(date);
      sale.setDate(sale.getDate() + dayOffset);
      sale.setHours(hour, minute, 0, 0);
      windows.push({
        time,
        sale,
        start: new Date(sale.getTime() - leadMs),
        end: new Date(sale.getTime() + afterMs)
      });
    }
  }

  const now = date.getTime();
  const active = windows.find((item) => now >= item.start.getTime() && now <= item.end.getTime());
  if (active) return { active: true, window: active, nextStart: null, msToNextStart: 0 };

  const future = windows
    .filter((item) => item.start.getTime() > now)
    .sort((a, b) => a.start.getTime() - b.start.getTime())[0];
  return {
    active: false,
    window: null,
    nextStart: future ? future.start : null,
    msToNextStart: future ? future.start.getTime() - now : 0
  };
}

async function main() {
  const args = parseArgs(process.argv.slice(2));
  ensureDir(args.profileDir);
  ensureDir(args.outputDir);

  log("CONFIG", {
    url: args.url,
    times: args.times,
    prices: args.targetPrices,
    keywords: args.keywords,
    strongKeywords: args.strongKeywords,
    minKeywordHits: args.minKeywordHits,
    leadMs: args.leadMs,
    afterMs: args.afterMs,
    turboPollMs: args.turboPollMs,
    idleProbeMs: args.idleProbeMs,
    alwaysOn: args.alwaysOn,
    profileDir: args.profileDir
  });

  const context = await launchContext(args);
  let activePage = context.pages()[0] || await context.newPage();
  setupPage(activePage);
  context.on("page", (page) => {
    activePage = page;
    setupPage(page);
  });

  await activePage.goto(args.url, { waitUntil: "domcontentloaded", timeout: 60000 });
  await activePage.waitForTimeout(800);
  log("READY", "Browser loaded. Finish login/captcha/address manually if required. Press q or Ctrl+C to stop.");

  const abort = makeAbortController();
  let lastWindowKey = "";
  let lastIdleLogAt = 0;
  let lastSeenLogAt = 0;
  let nextPanelAt = 0;
  let nextIdleProbeAt = 0;

  while (!abort.stopped) {
    const state = scheduleState(args.times, args.leadMs, args.afterMs);
    const turbo = args.alwaysOn || state.active;
    const page = getActivePage(context, activePage);
    if (!page) {
      await sleep(500);
      continue;
    }
    activePage = page;

    const now = Date.now();
    if (now >= nextPanelAt) {
      nextPanelAt = now + args.panelPollMs;
      await dismissOverlays(page);
      await tryOpenProductPanel(page);
    }

    if (!turbo) {
      if (now - lastIdleLogAt > 30000) {
        lastIdleLogAt = now;
        log("WAITING_WINDOW", {
          nextStart: state.nextStart ? state.nextStart.toLocaleString() : null,
          secondsToNextStart: Math.max(0, Math.round(state.msToNextStart / 1000))
        });
      }

      if (now < nextIdleProbeAt) {
        await sleep(Math.min(args.idlePollMs, Math.max(300, state.msToNextStart || args.idlePollMs)));
        continue;
      }
      nextIdleProbeAt = now + args.idleProbeMs;
    } else if (!args.alwaysOn) {
      const windowKey = `${state.window.time}-${state.window.sale.toDateString()}`;
      if (windowKey !== lastWindowKey) {
        lastWindowKey = windowKey;
        process.stdout.write("\u0007");
        log("TURBO_WINDOW", {
          saleTime: state.window.sale.toLocaleString(),
          windowEnd: state.window.end.toLocaleString()
        });
      }
    }

    const scan = await scanProduct(page, args);
    if (!scan.ready) {
      if (scan.seen && now - lastSeenLogAt > 3000) {
        lastSeenLogAt = now;
        log("TARGET_SEEN_NOT_READY", {
          reason: scan.reason,
          matchedKeywords: scan.matchedKeywords,
          text: scan.text ? scan.text.slice(0, 180) : ""
        });
      }
      await sleep(turbo ? args.turboPollMs : args.idlePollMs);
      continue;
    }

    process.stdout.write("\u0007");
    log("READY_PRODUCT", {
      matchedKeywords: scan.matchedKeywords,
      priceMatched: scan.priceMatched,
      frameIndex: scan.frameIndex,
      text: scan.text.slice(0, 260)
    });
    await saveEvidence(args, page, { type: "ready-product", scan });

    const buyResult = await clickMarkedBuy(page, scan, args);
    log("BUY_CLICK", buyResult);
    await saveEvidence(args, getActivePage(context, page) || page, { type: "after-buy", buyResult });

    if (buyResult.clicked) {
      const paymentResult = await clickPaymentSequence(context, getActivePage(context, page) || page, args);
      log("PAYMENT_CLICK", paymentResult);
      await saveEvidence(args, getActivePage(context, page) || page, { type: "after-payment", paymentResult });
    }

    log("DONE", "Flow ended. Browser stays on current page.");
    if (args.keepOpen) await waitUntilStopped(abort);
    await context.close();
    return;
  }

  await context.close();
}

async function launchContext(args) {
  const launchOptions = {
    headless: args.headless,
    viewport: { width: 1366, height: 900 },
    locale: "zh-CN",
    timezoneId: "Asia/Shanghai"
  };
  if (args.browserChannel && args.browserChannel !== "chromium") {
    launchOptions.channel = args.browserChannel;
  }
  try {
    return await chromium.launchPersistentContext(args.profileDir, launchOptions);
  } catch (error) {
    if (launchOptions.channel) {
      log("BROWSER_CHANNEL_FAILED", { channel: launchOptions.channel, error: error.message });
      delete launchOptions.channel;
      return chromium.launchPersistentContext(args.profileDir, launchOptions);
    }
    throw error;
  }
}

function setupPage(page) {
  page.setDefaultTimeout(700);
  page.on("console", (message) => {
    const text = message.text();
    if (/captcha|verify|login|error/i.test(text)) {
      log("PAGE_CONSOLE", { type: message.type(), text: text.slice(0, 180) });
    }
  });
}

function getActivePage(context, fallback) {
  const pages = context.pages().filter((page) => !page.isClosed());
  if (!pages.length) return fallback && !fallback.isClosed() ? fallback : null;
  return pages[pages.length - 1];
}

async function dismissOverlays(page) {
  for (const text of DEFAULT_CLOSE_TEXTS) {
    await clickTextFast(page, [text], { label: "close-overlay", timeoutMs: 60 });
  }
}

async function tryOpenProductPanel(page) {
  if (await productPanelLooksOpen(page)) return true;
  for (const text of PANEL_OPEN_TEXTS) {
    const result = await clickTextFast(page, [text], { label: "open-product-panel", timeoutMs: 80 });
    if (result.clicked) {
      await page.waitForTimeout(80);
      return true;
    }
  }
  return false;
}

async function productPanelLooksOpen(page) {
  return page.evaluate((markers) => {
    const text = document.body ? document.body.innerText || "" : "";
    return markers.some((marker) => text.includes(marker));
  }, PANEL_MARKERS).catch(() => false);
}

async function scanProduct(page, args) {
  const frames = page.frames();
  let bestSeen = null;
  for (let frameIndex = 0; frameIndex < frames.length; frameIndex += 1) {
    const frame = frames[frameIndex];
    const result = await frame.evaluate(scanInFrame, {
      frameIndex,
      keywords: args.keywords,
      strongKeywords: args.strongKeywords,
      minKeywordHits: args.minKeywordHits,
      targetPrices: args.targetPrices,
      buyTexts: args.buyTexts,
      disabledTexts: DISABLED_TEXTS
    }).catch((error) => ({
      ready: false,
      seen: false,
      reason: "frame-evaluate-error",
      error: error.message,
      frameIndex
    }));

    if (result.ready) return result;
    if (result.seen && (!bestSeen || (result.matchedKeywords || []).length > (bestSeen.matchedKeywords || []).length)) {
      bestSeen = result;
    }
  }
  return bestSeen || { ready: false, seen: false, reason: "target-not-found" };
}

function scanInFrame(payload) {
  const {
    frameIndex,
    keywords,
    strongKeywords,
    minKeywordHits,
    targetPrices,
    buyTexts,
    disabledTexts
  } = payload;
  const normalizedKeywords = keywords.map((item) => String(item).toLowerCase());
  const normalizedStrongKeywords = strongKeywords.map((item) => String(item).toLowerCase());
  const pricePatterns = targetPrices.map(buildPricePattern);

  document.querySelectorAll("[data-scheduled-snatch-buy]").forEach((el) => {
    el.removeAttribute("data-scheduled-snatch-buy");
  });

  function normalize(text) {
    return String(text || "").replace(/\s+/g, " ").trim();
  }

  function escapeRegExp(text) {
    return String(text).replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
  }

  function buildPricePattern(price) {
    const clean = String(price || "").replace(/[^\d.]/g, "");
    const [whole, decimal = ""] = clean.split(".");
    const leftBoundary = "(^|[^\\d])";
    if (!decimal) {
      return new RegExp(`${leftBoundary}(?:[\\u00a5\\uffe5])?\\s*${escapeRegExp(whole)}(?:\\.00)?(?!\\d)`);
    }
    const trimmed = decimal.replace(/0+$/g, "") || "0";
    const decimalPattern = trimmed.length === 1 ? `${escapeRegExp(trimmed)}0?` : escapeRegExp(trimmed);
    return new RegExp(`${leftBoundary}(?:[\\u00a5\\uffe5])?\\s*${escapeRegExp(whole)}\\.${decimalPattern}(?!\\d)`);
  }

  function isVisible(el) {
    if (!el || !el.isConnected) return false;
    const rect = el.getBoundingClientRect();
    if (!rect || rect.width < 6 || rect.height < 6) return false;
    const style = window.getComputedStyle(el);
    return style.display !== "none" && style.visibility !== "hidden" && Number(style.opacity || 1) > 0;
  }

  function matchedKeywords(text) {
    const lower = text.toLowerCase();
    return normalizedKeywords.filter((keyword) => lower.includes(keyword));
  }

  function productInfo(text) {
    const lower = text.toLowerCase();
    const strongHit = !normalizedStrongKeywords.length
      || normalizedStrongKeywords.some((keyword) => lower.includes(keyword));
    const matched = matchedKeywords(text);
    const priceMatched = pricePatterns.length
      ? targetPrices.filter((price, index) => pricePatterns[index].test(text))
      : [];
    const priceHit = !pricePatterns.length || priceMatched.length > 0;
    return {
      hit: strongHit && matched.length >= minKeywordHits && priceHit,
      strongHit,
      matched,
      priceHit,
      priceMatched
    };
  }

  function isDisabledCandidate(el, text) {
    const className = String(el.className || "");
    const disabledByText = disabledTexts.some((item) => text.includes(item));
    const disabledByClass = /disabled|disable/i.test(className);
    return Boolean(el.disabled)
      || el.getAttribute("aria-disabled") === "true"
      || disabledByText
      || disabledByClass;
  }

  function clickableAncestor(el) {
    let current = el;
    for (let depth = 0; current && depth < 5; depth += 1) {
      const tag = current.tagName ? current.tagName.toLowerCase() : "";
      const role = current.getAttribute ? current.getAttribute("role") : "";
      const style = window.getComputedStyle(current);
      if (tag === "button" || tag === "a" || role === "button" || current.onclick || style.cursor === "pointer") {
        return current;
      }
      current = current.parentElement;
    }
    return el;
  }

  function candidateButtons() {
    const nodes = Array.from(document.querySelectorAll("button,[role='button'],a,div,span"));
    const candidates = [];
    for (const node of nodes) {
      if (!isVisible(node)) continue;
      const text = normalize(node.innerText || node.textContent);
      if (!text) continue;
      const matchedBuyText = buyTexts.find((buyText) => text.includes(buyText));
      const disabledText = disabledTexts.find((disabled) => text.includes(disabled));
      if (!matchedBuyText && !disabledText) continue;
      const clickable = clickableAncestor(node);
      if (!isVisible(clickable)) continue;
      const clickableText = normalize(clickable.innerText || clickable.textContent || text);
      candidates.push({
        node,
        clickable,
        text: clickableText || text,
        matchedBuyText,
        disabledText,
        disabled: isDisabledCandidate(clickable, `${text} ${clickableText}`)
      });
    }
    return candidates;
  }

  function bestProductTextForButton(button) {
    let current = button.clickable;
    let bestText = "";
    let bestInfo = null;
    for (let depth = 0; current && depth < 8; depth += 1) {
      const text = normalize(current.innerText || current.textContent);
      if (text.length >= 8 && text.length <= 1800) {
        const info = productInfo(text);
        if (info.hit) return { text, info };
        if (!bestInfo && info.strongHit && info.matched.length >= minKeywordHits) {
          bestText = text;
          bestInfo = info;
        }
      }
      current = current.parentElement;
    }

    const bodyText = normalize(document.body ? document.body.innerText || document.body.textContent : "");
    const bodyInfo = productInfo(bodyText);
    if (bodyInfo.hit) return { text: bodyText.slice(0, 1800), info: bodyInfo };
    return { text: bestText || bodyText.slice(0, 1800), info: bestInfo || bodyInfo };
  }

  const buttons = candidateButtons();
  let seen = null;
  for (const button of buttons) {
    const product = bestProductTextForButton(button);
    if (!product.info.strongHit || product.info.matched.length < minKeywordHits) continue;

    const base = {
      frameIndex,
      seen: true,
      text: product.text,
      matchedKeywords: product.info.matched,
      priceMatched: product.info.priceMatched,
      buttonText: button.text,
      buttonMatchedText: button.matchedBuyText,
      buttonDisabledText: button.disabledText
    };

    if (!product.info.priceHit) {
      seen = seen || { ...base, ready: false, reason: "price-not-matched" };
      continue;
    }

    if (!button.matchedBuyText || button.disabled) {
      seen = { ...base, ready: false, reason: button.disabledText || "buy-button-disabled" };
      continue;
    }

    const marker = `buy-${Date.now()}-${Math.random().toString(16).slice(2)}`;
    button.clickable.setAttribute("data-scheduled-snatch-buy", marker);
    return {
      ...base,
      ready: true,
      reason: "ready",
      marker
    };
  }

  return seen || { ready: false, seen: false, reason: "target-not-found", frameIndex };
}

async function clickMarkedBuy(page, scan, args) {
  const frame = page.frames()[scan.frameIndex] || page.mainFrame();
  const selector = `[data-scheduled-snatch-buy="${scan.marker}"]`;
  const marked = await frame.locator(selector).first().click({ timeout: 250 }).then(
    () => ({ clicked: true, method: "marked", selector }),
    (error) => ({ clicked: false, method: "marked", error: error.message })
  );
  if (marked.clicked) {
    await page.waitForTimeout(args.afterClickDelayMs);
    return marked;
  }

  const fallback = await clickTextFast(page, args.buyTexts, { label: "buy-fallback", timeoutMs: 250 });
  if (fallback.clicked) await page.waitForTimeout(args.afterClickDelayMs);
  return fallback.clicked ? fallback : marked;
}

async function clickPaymentSequence(context, page, args) {
  const results = [];
  for (let attempt = 1; attempt <= args.paymentClickLimit; attempt += 1) {
    const currentPage = getActivePage(context, page) || page;
    const result = await waitAndClickText(currentPage, args.paymentTexts, {
      label: `payment-${attempt}`,
      waitMs: args.paymentWaitMs,
      intervalMs: 80
    });
    results.push({ attempt, ...result });
    if (!result.clicked) break;
    await currentPage.waitForTimeout(args.afterClickDelayMs);
    page = getActivePage(context, currentPage) || currentPage;
  }
  return { clicked: results.some((item) => item.clicked), results };
}

async function waitAndClickText(page, texts, options) {
  const deadline = Date.now() + options.waitMs;
  let lastResult = { clicked: false, reason: "not-started" };
  while (Date.now() < deadline) {
    lastResult = await clickTextFast(page, texts, {
      rootSelector: "body",
      label: options.label,
      timeoutMs: 120
    });
    if (lastResult.clicked) return lastResult;
    await page.waitForTimeout(options.intervalMs);
  }
  return lastResult.clicked ? lastResult : { clicked: false, reason: "timeout", texts };
}

async function clickTextFast(page, texts, options) {
  const payload = {
    rootSelector: options.rootSelector || "body",
    texts,
    label: options.label || "button",
    disabledTexts: DISABLED_TEXTS
  };

  for (const frame of page.frames()) {
    const result = await frame.evaluate(clickTextInFrame, payload).catch((error) => ({
      clicked: false,
      reason: "evaluate-error",
      error: error.message
    }));
    if (result.clicked) {
      log("CLICK", { label: payload.label, matchedText: result.matchedText, text: result.text, frameUrl: result.frameUrl });
      return result;
    }
  }

  for (const text of texts) {
    const locator = page.getByText(text, { exact: false });
    const count = await locator.count().catch(() => 0);
    for (let index = 0; index < Math.min(count, 6); index += 1) {
      const clicked = await locator.nth(index).click({ timeout: options.timeoutMs || 120 }).then(
        () => true,
        () => false
      );
      if (clicked) {
        log("CLICK", { label: payload.label, matchedText: text, fallback: "locator" });
        return { clicked: true, matchedText: text, fallback: "locator" };
      }
    }
  }

  return { clicked: false, reason: "text-not-found", texts };
}

function clickTextInFrame(payload) {
  const { rootSelector, texts, label, disabledTexts } = payload;
  const root = document.querySelector(rootSelector);
  if (!root) return { clicked: false, reason: "root-not-found", label };

  function normalize(text) {
    return String(text || "").replace(/\s+/g, " ").trim();
  }

  function isVisible(el) {
    if (!el || !el.isConnected) return false;
    const rect = el.getBoundingClientRect();
    if (!rect || rect.width < 6 || rect.height < 6) return false;
    const style = window.getComputedStyle(el);
    return style.display !== "none" && style.visibility !== "hidden" && Number(style.opacity || 1) > 0;
  }

  function clickableAncestor(el) {
    let current = el;
    for (let depth = 0; current && depth < 5; depth += 1) {
      const tag = current.tagName ? current.tagName.toLowerCase() : "";
      const role = current.getAttribute ? current.getAttribute("role") : "";
      const style = window.getComputedStyle(current);
      if (tag === "button" || tag === "a" || role === "button" || current.onclick || style.cursor === "pointer") {
        return current;
      }
      current = current.parentElement;
    }
    return el;
  }

  function isDisabled(el, text) {
    return Boolean(el.disabled)
      || el.getAttribute("aria-disabled") === "true"
      || /disabled|disable/i.test(String(el.className || ""))
      || disabledTexts.some((disabled) => text.includes(disabled));
  }

  const candidates = [];
  const nodes = Array.from(root.querySelectorAll("button,[role='button'],a,div,span"));
  for (const node of nodes) {
    if (!isVisible(node)) continue;
    const text = normalize(node.innerText || node.textContent);
    if (!text) continue;
    const matchedText = texts.find((target) => text.includes(target));
    if (!matchedText) continue;
    const clickable = clickableAncestor(node);
    if (!isVisible(clickable) || isDisabled(clickable, `${text} ${normalize(clickable.innerText || clickable.textContent)}`)) {
      continue;
    }
    const clickableText = normalize(clickable.innerText || clickable.textContent || text);
    const tag = clickable.tagName ? clickable.tagName.toLowerCase() : "";
    candidates.push({
      clickable,
      matchedText,
      text: clickableText || text,
      score: (clickableText === matchedText ? 0 : 10) + (tag === "button" ? 0 : tag === "a" ? 1 : 2) + clickableText.length / 1000
    });
  }

  candidates.sort((a, b) => a.score - b.score);
  const chosen = candidates[0];
  if (!chosen) return { clicked: false, reason: "text-not-found", label, texts };
  chosen.clickable.scrollIntoView({ block: "center", inline: "center" });
  chosen.clickable.click();
  return {
    clicked: true,
    label,
    matchedText: chosen.matchedText,
    text: chosen.text.slice(0, 160),
    frameUrl: location.href
  };
}

async function saveEvidence(args, page, payload) {
  const jsonPath = path.join(args.outputDir, `${nowStamp()}-${payload.type}.json`);
  fs.writeFileSync(jsonPath, JSON.stringify({
    at: new Date().toISOString(),
    url: page && !page.isClosed() ? page.url() : null,
    payload
  }, null, 2), "utf8");
}

async function waitUntilStopped(abort) {
  while (!abort.stopped) await sleep(1000);
}

main().catch((error) => {
  console.error(error);
  process.exit(1);
});
