# CHANGELOG-HEJI

基于 seekstars306/muse-launcher v1.8.0-rc.1（commit 7d93522）的个人安全补丁版。
审计结论与风险说明见审计报告（AUDIT.md，第 9 节条件清单）。

## v1.8.0-rc.1+heji.1（2026-12-27）

1. **JS 桥来源校验**：账号 WebView 的 5 个 JS 桥（MuseDownload / MuseTask /
   MuseNotify / MusePool / MuseFuelNative）全部加来源校验——仅当账号 WebView
   主框架页面位于 muse.ai（及子域）时才放行调用；URL 为空或非 muse.ai 一律拒绝。
   此前 MuseDownload / MusePool / MuseFuelNative 无校验，WebView 内任何页面均可调用。
2. **外链改走系统浏览器**：账号 WebView 主框架只允许加载 muse.ai 与登录跳转的
   meta.ai；其余 http/https 链接（含 window.open）改用系统浏览器打开，
   不再在带 JS 桥的 WebView 内加载。子框架（空间 iframe 等）不受影响。
3. **插件入口关闭**：`PLUGINS_ENABLED=false`，插件市场、本地 zip 导入、插件启动、
   抽屉与设置入口全部不可达/隐藏（代码保留）。插件无签名校验且桥权限过大，故禁用。
4. **自动批准审批锁死关闭**：`AutoApproveHelper.buildStartScript/buildSyncScript`
   一律只下发停止脚本，`AccountsStore` 读写等级一律归零；含互联自动配对强制开启
   路径在内的所有开启方式全部失效。审批卡恢复为必须本人确认。
5. **本地代理随机口令**：本地转发代理每次启动生成 24 字节随机口令，客户端须带
   `Proxy-Authorization: Basic muse:<口令>` 才能使用，无口令/口令错返回 407 不转发，
   防止本机其他应用借用代理出口。口令经带凭据的本地 URL 传给原生客户端，
   WebView 经 407 应答获取；口令不写日志、不外发（转发上游前剥离）。
6. **release 签名硬性要求**：未配置 `KEYSTORE_PATH`（存在的文件）/
   `KEYSTORE_PASSWORD`/`KEY_PASSWORD` 环境变量时 release 构建直接失败，
   不再回退 debug 签名。签名密钥由本人保管，不入库。
7. **版本号**：versionName `1.8.0-rc.1+heji.1`，versionCode 15。

注意：应用内更新会换成作者签名的包（与自签包签名不一致本就装不上），不要使用；
更新一律拉源码、审 diff、重新自编译。
