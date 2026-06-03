# 抖音直播商品监控脚本

这个脚本用于竞赛/模拟环境中的直播间商品监控：打开直播间，循环查找包含目标关键词和价格的商品卡片，命中后截图并记录 JSON 证据。

默认目标：

- 直播间：`https://live.douyin.com/952520575686?anchor_id=`
- 商品：`金邦GH330 32G高速USB3.2小巧便携金属机身车载U盘`
- 关键词：`金邦,GH330,32G,USB3.2,U盘,高速,金属,车载`
- 强关键词：`金邦,GH330`
- 价格：`49.9`

## 安装

```powershell
cd D:\WebProject\个人博客网站\java-blog-paltform-1.0.0.1-Online\tools\douyin-monitor
npm install
```

脚本默认用本机 Microsoft Edge，所以通常不需要额外下载 Chromium。如果要用 Playwright 自带 Chromium，再执行：

```powershell
npx playwright install chromium
```

## 只监控，不点击

```powershell
npm run monitor
```

打开浏览器后，如需登录、验证码或手动展开购物车，请在浏览器里手动完成。脚本会继续循环监控。

## 命中后点击购买/下单入口

```powershell
npm run monitor:auto
```

等价于：

```powershell
node monitor-douyin-live.js --auto-click-order
```

抢到第一个匹配商品并在点击购买/下单入口后停止：

```powershell
npm run snatch
```

进入支付流程后立即取消付款：

```powershell
npm run snatch:cancel
```

点击 `立即购买`，再点击支付/提交入口，然后停留在当前页面：

```powershell
npm run snatch:pay-hold
```

如果页面需要先点 `提交订单` 再点 `支付`，把支付入口点击次数设为 2：

```powershell
node monitor-douyin-live.js --pay-and-hold --payment-click-limit 2
```

默认不会点击 `提交订单`、`确认支付`、`立即支付`、`付款` 等最终按钮。若竞赛模拟环境确实要求继续点击最终提交订单按钮，需要显式开启：

```powershell
node monitor-douyin-live.js --auto-click-order --allow-final-submit
```

`snatch:cancel` 会显式启用支付入口点击，然后尝试点击 `取消付款`、`取消支付`、`暂不支付`、`放弃支付`、`关闭`、`返回` 等取消入口，并保存前后截图。

## 常用参数

```powershell
node monitor-douyin-live.js `
  --url "https://live.douyin.com/952520575686?anchor_id=" `
  --target-price 49.9 `
  --keywords "金邦,GH330,32G,USB3.2,U盘,高速,金属,车载" `
  --strong-keywords "金邦,GH330" `
  --min-keyword-hits 2 `
  --poll-ms 800 `
  --auto-click-order
```

## 定时开售极速监控

商品只在 `10:30,12:30,14:30,16:30` 附近上架时，用这个脚本：

```powershell
npm run snatch:scheduled
```

当前定时脚本默认目标商品：

```text
Geil/金邦巨蟹升级款ddr5内存条6000频率CL40时序台式机内存条16G
```

当前定时脚本默认限制价格为 `799` 或 `719`，命中任一价格都可以。

默认会在每个开售时间前约 70 秒进入极速监控，默认极速扫描间隔 `60ms`。发现目标商品出现可点击的 `立即购买` 后，会立即点击购买入口，再点击支付/提交入口，并停留在当前页面。

如果你已经打开了商品详情页，想一直实时盯按钮而不是只在开售窗口极速扫描：

```powershell
node scheduled-fast-snatch.js --always-on
```

当前脚本会识别 `已抢光 / 售罄 / 无货 / 暂无库存 / 即将开抢 / 未开始` 等状态；这些状态不会点击，只有按钮变成可购买文案时才会点击。

换成你的新商品时，把关键词和价格传进去：

```powershell
node scheduled-fast-snatch.js `
  --keywords "品牌,型号,容量,关键字" `
  --strong-keywords "品牌,型号" `
  --target-price 49.9
```

如果不想限制价格，可以传空价格：

```powershell
node scheduled-fast-snatch.js --keywords "品牌,型号" --strong-keywords "品牌,型号" --target-price ""
```

运行证据会写入：

```text
D:\WebProject\个人博客网站\java-blog-paltform-1.0.0.1-Online\output\playwright\douyin-monitor
```

浏览器登录态会保存在：

```text
D:\WebProject\个人博客网站\java-blog-paltform-1.0.0.1-Online\tools\douyin-monitor\.runtime\douyin-profile
```

按 `q` 或 `Ctrl+C` 停止监控。
