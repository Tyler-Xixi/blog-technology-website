const fs = require("fs");
const path = require("path");
const readline = require("readline");
const { chromium } = require("playwright");

const DEFAULT_URL = "https://live.douyin.com/952520575686?anchor_id=";
const DEFAULT_TARGET_PRICE = "49.9";
const DEFAULT_KEYWORDS = ["金邦", "GH330", "32G", "USB3.2", "U盘", "高速", "金属", "车载"];
const DEFAULT_STRONG_KEYWORDS = ["金邦", "GH330"];

const DEFAULT_BUY_TEXTS = [
  "立即购买",
  "去购买",
  "马上抢",
  "立即抢购",
  "抢购",
  "购买",
  "去下单",
  "下单"
];

const DEFAULT_PAYMENT_TEXTS = [
  "提交订单",
  "确认订单",
  "立即支付",
  "确认支付",
  "去支付",
  "支付",
  "立即付款",
  "确认付款",
  "付款"
];

const DEFAULT_CANCEL_TEXTS = [
  "取消付款",
  "取消支付",
  "放弃付款",
  "放弃支付",
  "暂不支付",
  "稍后支付",
  "退出支付",
  "确认离开",
  "关闭",
  "返回",
  "取消"
];

const DEFAULT_OVERLAY_CLOSE_TEXTS = [
  "我知道了",
  "知道了",
  "暂不开启",
  "以后再说",
  "取消",
  "关闭"
];

function parseArgs(argv) {
  const args = {
    url: process.env.LIVE_URL || DEFAULT_URL,
    targetPrice: process.env.TARGET_PRICE || DEFAULT_TARGET_PRICE,
    keywords: splitList(process.env.TARGET_KEYWORDS, DEFAULT_KEYWORDS),
    strongKeywords: splitList(process.env.STRONG_KEYWORDS, DEFAULT_STRONG_KEYWORDS),
    buyTexts: splitList(process.env.BUY_TEXTS, DEFAULT_BUY_TEXTS),
    paymentTexts: splitList(process.env.PAYMENT_TEXTS, DEFAULT_PAYMENT_TEXTS),
    cancelTexts: splitList(process.env.CANCEL_PAYMENT_TEXTS, DEFAULT_CANCEL_TEXTS),
    minKeywordHits: Number(process.env.MIN_KEYWORD_HITS || 2),
    pollMs: Number(process.env.POLL_MS || 250),
    paymentClickLimit: Number(process.env.PAYMENT_CLICK_LIMIT || 2),
    paymentWaitMs: Number(process.env.PAYMENT_WAIT_MS || 2500),
    afterClickDelayMs: Number(process.env.AFTER_CLICK_DELAY_MS || 250),
    autoClickOrder: parseBoolean(process.env.AUTO_CLICK_ORDER, false),
    allowFinalSubmit: parseBoolean(process.env.ALLOW_FINAL_SUBMIT, false),
    payAndHold: parseBoolean(process.env.PAY_AND_HOLD, false),
    payThenCancel: parseBoolean(process.env.PAY_THEN_CANCEL, false),
    keepOpen: parseBoolean(process.env.KEEP_OPEN, false),
    headless: parseBoolean(process.env.HEADLESS, false),
    stopAfterHit: parseBoolean(process.env.STOP_AFTER_HIT, false),
    openProductPanel: parseBoolean(process.env.OPEN_PRODUCT_PANEL, true),
    captureScreenshots: parseBoolean(process.env.CAPTURE_SCREENSHOTS, false),
    screenshotTimeoutMs: Number(process.env.SCREENSHOT_TIMEOUT_MS || 3000),
    browserChannel: process.env.BROWSER_CHANNEL || "msedge",
    profileDir: process.env.PROFILE_DIR || path.resolve(__dirname, ".runtime", "douyin-profile"),
    outputDir: process.env.OUTPUT_DIR || path.resolve(__dirname, "..", "..", "output", "playwright", "douyin-monitor")
  };

  for (let i = 0; i < argv.length; i += 1) {
    const arg = argv[i];
    const next = argv[i + 1];
    if (arg === "--url" && next) {
      args.url = next;
      i += 1;
    } else if (arg === "--target-price" && next) {
      args.targetPrice = next;
      i += 1;
    } else if (arg === "--keywords" && next) {
      args.keywords = splitList(next);
      i += 1;
    } else if (arg === "--strong-keywords" && next) {
      args.strongKeywords = splitList(next);
      i += 1;
    } else if (arg === "--buy-texts" && next) {
      args.buyTexts = splitList(next);
      i += 1;
    } else if (arg === "--payment-texts" && next) {
      args.paymentTexts = splitList(next);
      i += 1;
    } else if (arg === "--cancel-payment-texts" && next) {
      args.cancelTexts = splitList(next);
      i += 1;
    } else if (arg === "--min-keyword-hits" && next) {
      args.minKeywordHits = Number(next);
      i += 1;
    } else if (arg === "--poll-ms" && next) {
      args.pollMs = Number(next);
      i += 1;
    } else if (arg === "--payment-click-limit" && next) {
      args.paymentClickLimit = Number(next);
      i += 1;
    } else if (arg === "--payment-wait-ms" && next) {
      args.paymentWaitMs = Number(next);
      i += 1;
    } else if (arg === "--after-click-delay-ms" && next) {
      args.afterClickDelayMs = Number(next);
      i += 1;
    } else if (arg === "--profile-dir" && next) {
      args.profileDir = path.resolve(next);
      i += 1;
    } else if (arg === "--output-dir" && next) {
      args.outputDir = path.resolve(next);
      i += 1;
    } else if (arg === "--browser-channel" && next) {
      args.browserChannel = next;
      i += 1;
    } else if (arg === "--auto-click-order") {
      args.autoClickOrder = true;
    } else if (arg === "--allow-final-submit") {
      args.allowFinalSubmit = true;
    } else if (arg === "--pay-and-hold") {
      args.payAndHold = true;
    } else if (arg === "--pay-then-cancel") {
      args.payThenCancel = true;
    } else if (arg === "--keep-open") {
      args.keepOpen = true;
    } else if (arg === "--headless") {
      args.headless = true;
    } else if (arg === "--stop-after-hit") {
      args.stopAfterHit = true;
    } else if (arg === "--no-open-product-panel") {
      args.openProductPanel = false;
    } else if (arg === "--screenshot") {
      args.captureScreenshots = true;
    } else if (arg === "--screenshot-timeout-ms" && next) {
      args.screenshotTimeoutMs = Number(next);
      i += 1;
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

function normalizeArgs(args) {
  args.targetPrice = String(args.targetPrice).replace(/[^\d.]/g, "");
  if (!Number.isFinite(args.minKeywordHits) || args.minKeywordHits < 1) {
    args.minKeywordHits = 2;
  }
  if (!Number.isFinite(args.pollMs) || args.pollMs < 100) {
    args.pollMs = 250;
  }
  if (!Number.isFinite(args.paymentClickLimit) || args.paymentClickLimit < 1) {
    args.paymentClickLimit = 2;
  }
  if (!Number.isFinite(args.paymentWaitMs) || args.paymentWaitMs < 300) {
    args.paymentWaitMs = 2500;
  }
  if (!Number.isFinite(args.afterClickDelayMs) || args.afterClickDelayMs < 0) {
    args.afterClickDelayMs = 250;
  }
  if (!Number.isFinite(args.screenshotTimeoutMs) || args.screenshotTimeoutMs < 500) {
    args.screenshotTimeoutMs = 3000;
  }
  if (args.payAndHold) {
    args.autoClickOrder = true;
    args.allowFinalSubmit = true;
    args.stopAfterHit = true;
    args.keepOpen = true;
  }
  if (args.payThenCancel) {
    args.autoClickOrder = true;
    args.allowFinalSubmit = true;
    args.stopAfterHit = true;
  }
}

function printHelp() {
  console.log(`
Usage:
  node monitor-douyin-live.js [options]

Fast path:
  node monitor-douyin-live.js --pay-and-hold --payment-click-limit 2

Options:
  --url <url>                  Live room URL. Default: ${DEFAULT_URL}
  --target-price <price>       Target price. Default: ${DEFAULT_TARGET_PRICE}
  --keywords <a,b,c>           Product keywords. Default: ${DEFAULT_KEYWORDS.join(",")}
  --strong-keywords <a,b,c>    Require one strong keyword. Default: ${DEFAULT_STRONG_KEYWORDS.join(",")}
  --min-keyword-hits <n>       Minimum keyword hits. Default: 2
  --poll-ms <ms>               Scan interval. Default: 250
  --auto-click-order           Click buy/order entry after match.
  --pay-and-hold               Click buy, click payment/submit entry, then keep browser open.
  --payment-click-limit <n>    Payment/submit click attempts. Default: 2
  --payment-wait-ms <ms>       Wait time for each payment button attempt. Default: 2500
  --payment-texts <a,b,c>      Payment/submit button texts.
  --buy-texts <a,b,c>          Buy button texts.
  --keep-open                  Keep browser open after stopping scan.
  --screenshot                 Save screenshots. Disabled by default for speed.
  --headless                   Run headlessly.
  --stop-after-hit             Stop scan after first match.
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
  if (process.stdin.isTTY) {
    process.stdin.setRawMode(true);
  }
  process.stdin.on("keypress", (_str, key) => {
    if (key && key.ctrl && key.name === "c") {
      state.stopped = true;
      process.exitCode = 130;
    }
    if (key && key.name === "q") {
      state.stopped = true;
    }
  });
  return state;
}

async function main() {
  const args = parseArgs(process.argv.slice(2));
  ensureDir(args.profileDir);
  ensureDir(args.outputDir);

  log("配置", {
    url: args.url,
    targetPrice: args.targetPrice,
    keywords: args.keywords,
    strongKeywords: args.strongKeywords,
    minKeywordHits: args.minKeywordHits,
    pollMs: args.pollMs,
    autoClickOrder: args.autoClickOrder,
    payAndHold: args.payAndHold,
    paymentClickLimit: args.paymentClickLimit,
    captureScreenshots: args.captureScreenshots,
    profileDir: args.profileDir,
    outputDir: args.outputDir,
    browserChannel: args.browserChannel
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
  log("已打开直播间。需要登录、验证码或手动展开购物车时，请在浏览器中完成。");

  const abort = makeAbortController();
  let hitCount = 0;
  let actionTaken = false;
  let nextPanelOpenAttempt = 0;

  while (!abort.stopped) {
    const page = getActivePage(context, activePage);
    if (!page) {
      await sleep(args.pollMs);
      continue;
    }
    activePage = page;

    await dismissOverlays(page);
    const now = Date.now();
    if (args.openProductPanel && now >= nextPanelOpenAttempt) {
      nextPanelOpenAttempt = now + 2500;
      await tryOpenProductPanel(page);
    }

    const match = await findAndMarkProduct(page, args);
    if (!match) {
      await sleep(args.pollMs);
      continue;
    }

    hitCount += 1;
    process.stdout.write("\u0007");
    log(`命中目标商品 #${hitCount}`, {
      matchedKeywords: match.matchedKeywords,
      text: match.text.slice(0, 300)
    });
    await saveEvidence(page, args, { type: "hit", match }, hitCount, "hit");

    if (args.autoClickOrder && !actionTaken) {
      actionTaken = true;
      const buyResult = await clickBuyEntry(page, args, match.monitorId);
      await saveEvidence(getActivePage(context, page) || page, args, { type: "after-buy", buyResult }, hitCount, "after-buy");
      log("购买入口点击结果", buyResult);

      if (buyResult.clicked && (args.payAndHold || args.allowFinalSubmit || args.payThenCancel)) {
        const paymentPage = getActivePage(context, page) || page;
        const paymentResult = await clickPaymentSequence(context, paymentPage, args);
        await saveEvidence(getActivePage(context, paymentPage) || paymentPage, args, {
          type: "after-payment",
          paymentResult
        }, hitCount, "after-payment");
        log("支付入口点击结果", paymentResult);

        if (args.payThenCancel) {
          const cancelResult = await cancelPaymentFlow(getActivePage(context, paymentPage) || paymentPage, args);
          await saveEvidence(getActivePage(context, paymentPage) || paymentPage, args, {
            type: "after-cancel",
            cancelResult
          }, hitCount, "after-cancel");
          log("取消付款结果", cancelResult);
        }
      }
    }

    if (args.stopAfterHit) {
      break;
    }
    await sleep(args.pollMs);
  }

  log("监控已停止。");
  if (args.keepOpen) {
    log("浏览器保持打开。按 q 或 Ctrl+C 后脚本才会关闭浏览器。");
    await waitUntilStopped(abort);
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
      log(`浏览器 channel=${launchOptions.channel} 启动失败，回退到 Playwright Chromium`, error.message);
      delete launchOptions.channel;
      return chromium.launchPersistentContext(args.profileDir, launchOptions);
    }
    throw error;
  }
}

function setupPage(page) {
  page.setDefaultTimeout(1000);
  page.on("console", (message) => {
    const text = message.text();
    if (/captcha|verify|login|error/i.test(text)) {
      log(`页面控制台: ${message.type()} ${text.slice(0, 240)}`);
    }
  });
}

function getActivePage(context, fallback) {
  const pages = context.pages().filter((page) => !page.isClosed());
  if (!pages.length) {
    return null;
  }
  const lastPage = pages[pages.length - 1];
  if (lastPage) {
    return lastPage;
  }
  if (fallback && !fallback.isClosed()) {
    return fallback;
  }
  return pages[pages.length - 1];
}

async function dismissOverlays(page) {
  for (const text of DEFAULT_OVERLAY_CLOSE_TEXTS) {
    await clickTextFast(page, [text], { label: `关闭弹层: ${text}`, timeoutMs: 80, rootSelector: "body" });
  }
}

async function tryOpenProductPanel(page) {
  const texts = ["小黄车", "购物车", "购物", "商品"];
  for (const text of texts) {
    const result = await clickTextFast(page, [text], { label: `打开商品面板: ${text}`, timeoutMs: 80, rootSelector: "body" });
    if (result.clicked) {
      await page.waitForTimeout(120);
      return true;
    }
  }
  return false;
}

async function findAndMarkProduct(page, args) {
  return page.evaluate((payload) => {
    const {
      keywords,
      strongKeywords,
      minKeywordHits,
      targetPrice
    } = payload;

    const normalizedKeywords = keywords.map((item) => item.toLowerCase());
    const normalizedStrongKeywords = strongKeywords.map((item) => item.toLowerCase());
    const pricePattern = buildPricePattern(targetPrice);

    document.querySelectorAll("[data-douyin-fast-hit]").forEach((el) => {
      el.removeAttribute("data-douyin-fast-hit");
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
        return new RegExp(`${leftBoundary}(?:¥|￥)?\\s*${escapeRegExp(whole)}(?:\\.00)?(?!\\d)`);
      }
      const trimmed = decimal.replace(/0+$/g, "") || "0";
      const decimalPattern = trimmed.length === 1
        ? `${escapeRegExp(trimmed)}0?`
        : escapeRegExp(trimmed);
      return new RegExp(`${leftBoundary}(?:¥|￥)?\\s*${escapeRegExp(whole)}\\.${decimalPattern}(?!\\d)`);
    }

    function isVisible(el) {
      const rect = el.getBoundingClientRect();
      if (!rect || rect.width < 6 || rect.height < 6) {
        return false;
      }
      const style = window.getComputedStyle(el);
      return style.display !== "none" && style.visibility !== "hidden" && Number(style.opacity || 1) > 0;
    }

    function matchedKeywords(text) {
      const lower = text.toLowerCase();
      return normalizedKeywords.filter((keyword) => lower.includes(keyword));
    }

    function productHit(text) {
      const lower = text.toLowerCase();
      const strongHit = !normalizedStrongKeywords.length
        || normalizedStrongKeywords.some((keyword) => lower.includes(keyword));
      return strongHit && matchedKeywords(text).length >= minKeywordHits && pricePattern.test(text);
    }

    function hasBuyText(root) {
      const buyTexts = ["立即购买", "去购买", "马上抢", "立即抢购", "抢购", "购买", "去下单", "下单"];
      const nodes = root.querySelectorAll("button,[role='button'],a,div,span");
      for (const node of nodes) {
        const text = normalize(node.innerText || node.textContent);
        if (buyTexts.some((buyText) => text.includes(buyText))) {
          return true;
        }
      }
      return false;
    }

    function climbToContainer(el) {
      let current = el;
      let best = el;
      for (let depth = 0; current && depth < 8; depth += 1) {
        const text = normalize(current.innerText || current.textContent);
        if (text.length >= 10 && text.length <= 1400 && productHit(text)) {
          best = current;
          if (hasBuyText(current)) {
            break;
          }
        }
        current = current.parentElement;
      }
      return best;
    }

    const hits = [];
    const seen = new Set();
    const nodes = Array.from(document.querySelectorAll("body *"));
    for (const node of nodes) {
      if (!isVisible(node)) {
        continue;
      }
      const text = normalize(node.innerText || node.textContent);
      if (text.length < 8 || text.length > 900 || !productHit(text)) {
        continue;
      }
      const container = climbToContainer(node);
      if (seen.has(container)) {
        continue;
      }
      seen.add(container);
      const rect = container.getBoundingClientRect();
      const monitorId = `hit-${Date.now()}-${hits.length}`;
      container.setAttribute("data-douyin-fast-hit", monitorId);
      hits.push({
        monitorId,
        text: normalize(container.innerText || container.textContent),
        matchedKeywords: matchedKeywords(container.innerText || container.textContent),
        hasBuyText: hasBuyText(container),
        rect: {
          x: Math.round(rect.x),
          y: Math.round(rect.y),
          width: Math.round(rect.width),
          height: Math.round(rect.height)
        }
      });
    }

    hits.sort((a, b) => {
      if (a.hasBuyText !== b.hasBuyText) {
        return a.hasBuyText ? -1 : 1;
      }
      return (a.rect.width * a.rect.height) - (b.rect.width * b.rect.height);
    });
    return hits[0] || null;
  }, {
    keywords: args.keywords,
    strongKeywords: args.strongKeywords,
    minKeywordHits: args.minKeywordHits,
    targetPrice: args.targetPrice
  });
}

async function clickBuyEntry(page, args, monitorId) {
  const rootSelector = `[data-douyin-fast-hit="${monitorId}"]`;
  let result = await clickTextFast(page, args.buyTexts, {
    rootSelector,
    label: "商品卡片内购买入口",
    timeoutMs: 250
  });
  if (result.clicked) {
    await page.waitForTimeout(args.afterClickDelayMs);
    return result;
  }

  const clickedContainer = await page.locator(rootSelector).first().click({ timeout: 300 }).then(
    () => true,
    () => false
  );
  if (clickedContainer) {
    await page.waitForTimeout(args.afterClickDelayMs);
  }

  result = await clickTextFast(page, args.buyTexts, {
    rootSelector: "body",
    label: "页面购买入口",
    timeoutMs: 500
  });
  if (result.clicked) {
    await page.waitForTimeout(args.afterClickDelayMs);
  }
  return result.clicked ? result : {
    clicked: false,
    reason: clickedContainer ? "clicked-product-card-but-no-buy-button" : "no-buy-button"
  };
}

async function clickPaymentSequence(context, page, args) {
  const results = [];
  for (let attempt = 1; attempt <= args.paymentClickLimit; attempt += 1) {
    const currentPage = getActivePage(context, page) || page;
    const result = await waitAndClickText(currentPage, args.paymentTexts, {
      label: `支付入口第 ${attempt} 次`,
      waitMs: args.paymentWaitMs,
      intervalMs: 100
    });
    results.push({ attempt, ...result });
    if (!result.clicked) {
      break;
    }
    await currentPage.waitForTimeout(args.afterClickDelayMs);
    page = getActivePage(context, currentPage) || currentPage;
  }
  return {
    clicked: results.some((item) => item.clicked),
    results
  };
}

async function cancelPaymentFlow(page, args) {
  const result = await waitAndClickText(page, args.cancelTexts, {
    label: "取消付款",
    waitMs: 1500,
    intervalMs: 100
  });
  return result;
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
    if (lastResult.clicked) {
      return lastResult;
    }
    await page.waitForTimeout(options.intervalMs);
  }
  return lastResult.clicked ? lastResult : { clicked: false, reason: "timeout", texts };
}

async function clickTextFast(page, texts, options) {
  const rootSelector = options.rootSelector || "body";
  const label = options.label || "按钮";
  const timeoutMs = options.timeoutMs || 300;

  const frames = page.frames();
  for (const frame of frames) {
    const result = await evaluateClickText(frame, { rootSelector, texts, label });
    if (result.clicked) {
      log(`已点击 ${label}`, {
        matchedText: result.matchedText,
        text: result.text,
        frameUrl: result.frameUrl
      });
      return result;
    }
  }

  const result = { clicked: false, reason: "text-not-found", label, texts };

  for (const text of texts) {
    const locator = page.getByText(text, { exact: false });
    const count = await locator.count().catch(() => 0);
    for (let i = 0; i < Math.min(count, 6); i += 1) {
      const candidate = locator.nth(i);
      const clicked = await candidate.click({ timeout: timeoutMs }).then(
        () => true,
        () => false
      );
      if (clicked) {
        log(`已点击 ${label}`, { matchedText: text });
        return { clicked: true, label, matchedText: text, fallback: "locator" };
      }
    }
  }

  return result;
}

async function evaluateClickText(frame, payload) {
  return frame.evaluate(({ rootSelector, texts, label }) => {
    const root = document.querySelector(rootSelector);
    if (!root) {
      return { clicked: false, reason: "root-not-found", label, rootSelector };
    }

    function normalize(text) {
      return String(text || "").replace(/\s+/g, " ").trim();
    }

    function isVisible(el) {
      const rect = el.getBoundingClientRect();
      if (!rect || rect.width < 6 || rect.height < 6) {
        return false;
      }
      const style = window.getComputedStyle(el);
      return style.display !== "none" && style.visibility !== "hidden" && Number(style.opacity || 1) > 0;
    }

    function isDisabled(el) {
      return Boolean(el.disabled)
        || el.getAttribute("aria-disabled") === "true"
        || /\bdisabled\b/i.test(el.className || "");
    }

    function clickableAncestor(el) {
      let current = el;
      for (let depth = 0; current && depth < 5; depth += 1) {
        const tag = current.tagName ? current.tagName.toLowerCase() : "";
        const role = current.getAttribute ? current.getAttribute("role") : "";
        const style = window.getComputedStyle(current);
        if (
          tag === "button"
          || tag === "a"
          || role === "button"
          || current.onclick
          || style.cursor === "pointer"
        ) {
          return current;
        }
        current = current.parentElement;
      }
      return el;
    }

    const candidates = [];
    const nodes = Array.from(root.querySelectorAll("button,[role='button'],a,div,span"));
    for (const node of nodes) {
      if (!isVisible(node)) {
        continue;
      }
      const text = normalize(node.innerText || node.textContent);
      if (!text) {
        continue;
      }
      const matchedText = texts.find((target) => text.includes(target));
      if (!matchedText) {
        continue;
      }
      const clickable = clickableAncestor(node);
      if (!isVisible(clickable) || isDisabled(clickable)) {
        continue;
      }
      const rect = clickable.getBoundingClientRect();
      const tag = clickable.tagName ? clickable.tagName.toLowerCase() : "";
      const exactScore = text === matchedText ? 0 : 10;
      const tagScore = tag === "button" ? 0 : tag === "a" ? 1 : 2;
      candidates.push({
        node,
        clickable,
        text,
        matchedText,
        score: exactScore + tagScore + Math.min(text.length, 200) / 1000,
        rect: {
          x: Math.round(rect.x),
          y: Math.round(rect.y),
          width: Math.round(rect.width),
          height: Math.round(rect.height)
        }
      });
    }

    candidates.sort((a, b) => a.score - b.score);
    const chosen = candidates[0];
    if (!chosen) {
      return { clicked: false, reason: "text-not-found", label, texts };
    }
    chosen.clickable.scrollIntoView({ block: "center", inline: "center" });
    chosen.clickable.click();
    return {
      clicked: true,
      label,
      matchedText: chosen.matchedText,
      text: chosen.text.slice(0, 160),
      rect: chosen.rect,
      frameUrl: location.href
    };
  }, payload).catch((error) => ({
    clicked: false,
    reason: "evaluate-error",
    error: error.message,
    label: payload.label
  }));
}

async function saveEvidence(page, args, payload, hitCount, suffix) {
  const stamp = nowStamp();
  const base = `${stamp}-${suffix}-${hitCount}`;
  const jsonPath = path.join(args.outputDir, `${base}.json`);
  const evidence = {
    at: new Date().toISOString(),
    url: page && !page.isClosed() ? page.url() : null,
    payload
  };

  if (args.captureScreenshots && page && !page.isClosed()) {
    const screenshotPath = path.join(args.outputDir, `${base}.png`);
    try {
      await page.screenshot({
        path: screenshotPath,
        fullPage: false,
        timeout: args.screenshotTimeoutMs
      });
      evidence.screenshotPath = screenshotPath;
    } catch (error) {
      evidence.screenshotError = error.message;
    }
  }

  fs.writeFileSync(jsonPath, JSON.stringify(evidence, null, 2), "utf8");
}

async function waitUntilStopped(abort) {
  while (!abort.stopped) {
    await sleep(1000);
  }
}

main().catch((error) => {
  console.error(error);
  process.exit(1);
});
