[简体中文](./README.md) | 繁體中文 | [English](./README_en.md) | [日本語](./README_ja.md) | [한국어](./README_ko.md) | [Русский](./README_ru.md)

<p align="center">
	<img alt="logo" src="https://sa-token.com/logo.png" width="150" height="150">
</p>
<h1 align="center" style="margin: 30px 0 30px; font-weight: bold;">Sa-Token v1.46.0</h1>
<h4 align="center">✨ 開源、免費、一站式 java 權限認證框架，讓鑑權變得簡單、優雅！ </h4>
<p align="center">
	<a href="https://gitee.com/dromara/sa-token/stargazers"><img src="https://gitee.com/dromara/sa-token/badge/star.svg?theme=gvp"></a>
	<a href="https://gitee.com/dromara/sa-token/members"><img src="https://gitee.com/dromara/sa-token/badge/fork.svg?theme=gvp"></a>
	<a href="https://atomgit.com/dromara/sa-token/stargazers"><img src="https://atomgit.com/dromara/Sa-Token/star/badge.svg"></a>
	<a href="https://github.com/dromara/sa-token/stargazers"><img src="https://img.shields.io/github/stars/dromara/sa-token?style=flat-square&logo=GitHub"></a>
	<a href="https://github.com/dromara/sa-token/network/members"><img src="https://img.shields.io/github/forks/dromara/sa-token?style=flat-square&logo=GitHub"></a>
	<!-- <a href="https://github.com/dromara/sa-token/watchers"><img src="https://img.shields.io/github/watchers/dromara/sa-token?style=flat-square&logo=GitHub"></a> -->
	<!-- <a href="https://github.com/dromara/sa-token/issues"><img src="https://img.shields.io/github/issues/dromara/sa-token.svg?style=flat-square&logo=GitHub"></a> -->
	<img src="https://img.shields.io/badge/JDK-8~25-green.svg?style=flat-square" alt="JDK 8~25">
	<a href="https://github.com/dromara/sa-token/blob/master/LICENSE"><img src="https://img.shields.io/github/license/dromara/sa-token.svg?style=flat-square"></a>
</p>
<!-- <p align="center">學習測試請拉取 master 分支，dev 是在開發分支 (在根目錄執行 `git checkout master`)</p> -->
<p align="center">
	<a href="https://sa-token.com?way=readme" target="_blank">線上文件：https://sa-token.com</a>
	&nbsp;|&nbsp;
	<a href="https://sa-token.com/doc.html#/more/demand-commit" target="_blank">需求提交</a>
</p>


---

### 📝 前言：

回望 2020 年初，我為 Sa-Token 提交第一行程式碼之際，**彼時市面上 Java 缺少的不僅是一個簡潔好用的鑑權框架，更是一整套清晰、自洽的權限架構設計思想**。

因此，這幾年間我將大量時間傾注在 Sa-Token 的文件編寫，幾乎每一章節、每一句話、每一個字都經過反覆修改、精細打磨，以求做到最清晰、幹練、易懂的表述。**用心閱讀文件，你學習到的將不止是 Sa-Token 框架本身，更是絕大多數場景下權限認證設計的最佳實踐**。



### 🛠️ Sa-Token 介紹

Sa-Token 是一個輕量級 Java 權限認證框架，目前擁有五大核心模組：登入認證、權限認證、單點登入、OAuth2.0、微服務鑑權。

這些功能還在自己寫嗎？**Stop，讓 Sa-Token 來！**

![sa-token-jss](https://sa-token.com/big-file/index/intro/sa-token-jss--tran.png)

要在 Spring Boot 專案中使用 Sa-Token，只要在 pom.xml 中加入以下相依套件：

``` xml
<!-- Sa-Token 權限認證, 線上文件：https://sa-token.com -->
<dependency>
	<groupId>cn.dev33</groupId>
	<artifactId>sa-token-spring-boot-starter</artifactId>
	<version>1.46.0</version>
</dependency>
```

除了 Spring Boot 2，Sa-Token 也提供 Spring Boot 3/4、Solon、JFinal 等常見 Web 框架的整合套件，開箱即用。


<details>
<summary><b>基本範例：</b>（按此展開 / 收合）</summary>

Sa-Token 旨在以簡單、優雅的方式處理系統的權限認證，以登入認證為例，你只需要：

``` java
// 登入時傳入使用者的帳號 ID
StpUtil.login(10001);
```

只要呼叫這個靜態方法就能完成登入，無須實作任何介面或建立設定檔。

如果某個 API 需要登入才能存取，只要加上這行程式碼：

``` java
// 檢查目前的用戶端是否已登入，未登入時會拋出 `NotLoginException` 例外
StpUtil.checkLogin();
```

在 Sa-Token 中，大多數功能只要一行程式碼就能完成：

強制登出：

``` java
// 強制登出帳號 ID 為 10077 的使用者
StpUtil.kickout(10077);
```

權限認證：

``` java
// 只有具備 `user:add` 權限的使用者才能呼叫這個方法
@SaCheckPermission("user:add")
public String insert(SysUser user) {
    // ... 
    return "用戶增加";
}
```

路由攔截鑑權：

``` java
// 依路由劃分模組，分別檢查各模組的存取權限
registry.addInterceptor(new SaInterceptor(handler -> {
	SaRouter.match("/user/**", r -> StpUtil.checkPermission("user"));
	SaRouter.match("/admin/**", r -> StpUtil.checkPermission("admin"));
	SaRouter.match("/goods/**", r -> StpUtil.checkPermission("goods"));
	SaRouter.match("/orders/**", r -> StpUtil.checkPermission("orders"));
	SaRouter.match("/notice/**", r -> StpUtil.checkPermission("notice"));
	// 更多模組...
})).addPathPatterns("/**");
```

**如果您曾經使用過 Shiro、SpringSecurity，在切換到 Sa-Token 後，您將體會到質的飛躍。**

<!-- 當你受夠 Shiro、SpringSecurity 等框架的三拜九叩之後，你就會明白，相對於這些傳統老牌框架，Sa-Token 的 API 設計是多麼的簡單、優雅！ -->

</details>


<details>
<summary> <b>核心模組一覽：</b>（按此展開 / 收合） </summary>

- **登入認證** —— 支援單一或多部裝置登入、同類裝置互斥登入，以及七天內免重複登入。
- **權限認證** —— 權限認證、角色認證、工作階段二級認證。
- **強制登出** —— 可依帳號 ID 或 Token 值強制登出。
- **註解式權限檢查** —— 透過註解將權限檢查與業務程式碼分開。
- **路由攔截式鑑權** —— 根據路由攔截鑑權，可適配 restful 模式。
- **工作階段（Session）** —— 可讓多個裝置共用 Session，或讓各裝置使用獨立的 Session，也可自訂 Session 並存取其中的資料。
- **持久層擴充** —— 可整合 Redis，重新啟動後仍保留資料。
- **前後端分離** —— 即使 App 或小程式不支援 Cookie，也能驗證身分與權限。
- **自訂 Token 格式** —— 內建六種 Token 格式，也可自訂 Token 產生方式。
- **記住我** —— 勾選「記住我」後，重新啟動瀏覽器也不必再次登入。
- **二級認證** —— 在已登入的基礎上再次認證，保證安全性。
- **模擬他人帳號** —— 即時操作任意使用者狀態資料。
- **暫時切換身分** —— 將目前工作階段的身分暫時切換為其他帳號。
- **同類裝置互斥登入** —— 例如 QQ 允許手機和電腦同時登入，但不允許兩支手機同時登入。
- **帳號封禁** —— 登入封禁、按照業務分類封禁、按照處罰階梯封禁。
- **密碼加密** —— 提供基礎加密演算法，可快速 MD5、SHA1、SHA256、AES 加密。
- **工作階段查詢** —— 提供方便靈活的工作階段查詢介面。
- **HTTP Basic 認證** —— 用一行程式碼啟用 HTTP Basic 或 Digest 認證。
- **全域事件監聽器** —— 使用者登入、登出或被強制登出時，可透過 AOP 執行額外操作。
- **全域過濾器** —— 統一處理跨來源請求、設定安全性回應標頭。
- **多帳號體系認證** —— 一個系統多套帳號分開鑑權（比如商城的 User 表和 Admin 表）
- **單點登入** —— 內建三種單點登入模式：同域、跨域、同Redis、跨Redis、前後端分離等架構都可以搞定。
- **單點登出** —— 在任一子系統登出，即可同時登出所有子系統。
- **OAuth 2.0 認證** —— 可快速建置 OAuth 2.0 服務，支援 OpenID 模式。
- **分散式工作階段** —— 透過共用的資料中心，在多台伺服器之間共享工作階段。
- **微服務閘道器** —— 支援在 Gateway、ShenYu、Zuul 等閘道器攔截路由並檢查權限。
- **RPC 呼叫授權** —— 可在閘道器轉送請求及服務間進行 RPC 呼叫時檢查權限。
- **臨時Token認證** —— 解決短時間的 Token 授權問題。
- **獨立 Redis** —— 將權限快取與業務快取分離。
- **Quick 快速登入** —— 不用寫程式碼就能為專案加入登入頁面。
- **標籤方言** —— 提供 Thymeleaf 標籤方言整合套件，提供 beetl 整合範例。
- **JWT 整合** —— 提供三種 JWT 整合模式，也可在 Token 中加入自訂參數。
- **RPC 呼叫狀態傳遞** —— 提供 Dubbo、gRPC 等整合套件，讓服務在 RPC 呼叫時保留登入狀態。
- **參數簽章** —— 提供跨系統 API 呼叫的簽章驗證模組，防範參數竄改與重送攻擊。
- **自動續簽** —— 提供兩種Token過期策略，靈活搭配使用，還可自動續簽。
- **開箱即用** —— 提供 Spring MVC、WebFlux、Solon 等常見框架的整合套件。
- **最新技術堆疊** —— 支援 Spring Boot 3.x 和 JDK 17。

</details>



### 🍃 SSO 單點登入

Sa-Token SSO 分為三種模式，可解決：`同域、跨域、共享Redis、跨Redis、前後端一體、前後端分離、純 js、vue2、vue3、java 項目、非 java 項目` 等架構下的 SSO 認證需求：

![sa-token-jss](https://sa-token.com/big-file/doc/sso/sa-token-sso--white.png)


| 系統架構						| 採用模式	| 簡介						        |  文件連結	|
| :--------						| :--------	|:----------------| :--------	|
| 前端同域 + 後端同 Redis			| 模式一		| 共用 Cookie 同步工作階段			 | [文件](https://sa-token.com/doc.html#/sso/sso-type1)、[範例](https://gitee.com/dromara/sa-token/blob/master/sa-token-demo/sa-token-demo-sso/sa-token-demo-sso1-client)	|
| 前端不同域 + 後端同 Redis		| 模式二		| 透過 URL 重新導向傳遞工作階段 			  | [文件](https://sa-token.com/doc.html#/sso/sso-type2)、[範例](https://gitee.com/dromara/sa-token/blob/master/sa-token-demo/sa-token-demo-sso/sa-token-demo-sso2-client)	|
| 前端不同域 + 後端不同 Redis		| 模式三		| 透過 HTTP 請求取得工作階段			   | [文件](https://sa-token.com/doc.html#/sso/sso-type3)、[範例](https://gitee.com/dromara/sa-token/blob/master/sa-token-demo/sa-token-demo-sso/sa-token-demo-sso3-client)	|


1. 前端同域是指多個系統可以部署在同一個主網域下，例如 `c1.domain.com`、`c2.domain.com`、`c3.domain.com`。
2. 後端同 Redis 是指多個系統可以連線至同一個 Redis，共用工作階段資料。
3. 如果前端無法使用同一個網域，後端也無法共用 Redis，可以採用模式三，透過 HTTP 請求驗證 ticket 並取得工作階段。
4. 提供 NoSdk 模式範例及 sso-server API 文件，方便使用其他框架或語言的專案串接。
5. 驗證網域名稱、ticket 與參數簽章，防範 ticket 遭劫持及重送攻擊。
6. 提供 sso-server 與 sso-client 的前後端分離設計教學，以及使用者資料同步與移轉範例。
7. 提供可直接執行的範例，協助你快速熟悉 SSO 登入流程。
8. 保留原始網址的查詢參數。筆者試過幾個 SSO 框架，登入前的網址是 `http://a.com?id=1&name=2`，登入後卻變成 `http://a.com?id=1`。Sa-Token-SSO 會保留所有參數，讓使用者登入後回到原來的網址。




### 🍂 OAuth2 授權認證
Sa-Token OAuth2 模組分為四種授權模式，解決不同場景下的授權需求

| 授權模式					| 簡介						|
| :--------					| :--------					|
| 授權碼式 | 伺服器核發授權碼 code，用戶端再以授權碼換取 access_token |
| 隱藏式 | 伺服器透過 URL 重新導向，直接將 access_token 傳給用戶端頁面 |
| 密碼式 | 用戶端以使用者的帳號和密碼換取 access_token |
| 用戶端憑證式 | 伺服器核發代表應用程式本身的 client_token，授權存取資源 |

詳細參考文件：[https://sa-token.com/doc.html#/oauth2/readme](https://sa-token.com/doc.html#/oauth2/readme)


### 📖❓ 疑問解答

**1、Sa-Token 功能全不全？**

七年磨一劍：五大核心模組(登入、鑑權、SSO、OAuth2、微服務) + 眾多實用外掛 (短 token、jwt 整合、API 參數簽章、API Key 金鑰授權...) 我們提供的不只是權限認證，我們提供的是一站式解決方案。


**2、Sa-Token 好不好學？**

中文文件、中文程式碼註解、中文交流社群，還有實作文章、教學影片和開源專案的整合範例。


**3、Sa-Token 用的人多不多？**

截止統計日 (2026-1-25) 起，Sa-Token 在：

- Gitee 關注量達到 48627 Star，位列平臺所有推薦專案排行榜第一名。
- GitHub 關注量達到 18523 Star，是主要競爭框架 Spring Security 的 1.97 倍，Apache Shiro 的 4.19 倍。
- 25+ 微信粉絲群 (500人)，8+ QQ粉絲群 (1000人 or 2000人) ，線上文件每月瀏覽量 20萬+。

這是眾多開發者用腳投票的數據，相信這些數據比任何言語都能證明 Sa-Token 的熱度。


**4、Sa-Token 有哪些權威認證？**

曾獲榮譽包括但不限於：Gitee GVP 最有價值開源項目、GitCode G-Star 優質開源項目、OSCHINA 2021 人氣指數 TOP 30 開源項目、OSCHINA 2022 年度最火熱中國開源項目社區之一、開放原子基金會2023快速成長開源項目、 Dromara 組織頂尖項目（之一）、可信開源社區共同體預備成員、所在開源社區 “Dromara” 榮獲《2024中國互聯網發展創新與投資大賽（開源）》二等獎。 Gitee High Star 計劃項目(5000+star)。Gitee 2025年度開源項目 Web應用開發 Top 2。


**5、Sa-Token 收費嗎？**

Sa-Token 採用 Apache-2.0 開源協議，承諾框架本身與線上文件永久免費開放。當然如果您有心贊助 Sa-Token，我們也不迴避：[贊助連結](https://sa-token.com/doc.html#/more/sa-token-donate)。
我們將定期同步贊助者名單到線上文件展示。（您需要注意的一點是：該贊助僅為友情贊助，不提供任何商業交換）


**6、Sa-Token 是封裝的 SpringSecurity 嗎？是套殼 ApacheShiro 嗎？**

不是。Sa-Token 不是一個後台範本，也不是針對 xx 框架的二次封裝套殼，而是從 0 開始的純血自研框架，核心套件不依賴其他套件，完全自主可控的架構內核 + 眾多主流框架的整合。
						



#### 證書 ⭐ 獎盃 🏆 榮譽展示 

<table align="center">
  <tr>
    <td align="center" width="330"><img src="https://sa-token.com/big-file/index/awards-zip/gvp.jpg" title="GVP - Gitee 最有價值開源項目" /></td>
    <td align="center" width="330"><img src="https://sa-token.com/big-file/index/awards-zip/g-star.jpg" title="GitCode G-Star 優質開源項目" /></td>
    <td align="center" width="330"><img src="https://sa-token.com/big-file/index/awards-zip/osc-2021.jpg" title="OSCHINA 2021 人氣指數 TOP 30 開源項目" /></td>
    <td align="center" width="330"><img src="https://sa-token.com/big-file/index/awards-zip/osc-2022--chang.jpg" title="OSCHINA 2022 年度最火熱中國開源項目社區" /></td>
    <td align="center" width="330"><img src="https://sa-token.com/big-file/index/awards-zip/kexin.jpg" title="可信開源社區共同體預備成員" /></td>
  </tr>
  <tr>
    <td align="center" width="330"><img src="https://sa-token.com/big-file/index/awards-zip/gitee-star-5000.jpg" title="Gitee 5000 star 專屬獎盃" /></td>
    <td align="center" width="330"><img src="https://sa-token.com/big-file/index/awards-zip/gitee-2025--chang.jpg" title="Gitee 2025年度開源項目 Web應用開發 Top 2" /></td>
    <td align="center" width="330"><img src="https://sa-token.com/big-file/index/awards-zip/dromara.jpg" title="Dromara 組織頂尖項目（之一）" /></td>
    <td align="center" width="330"><img src="https://sa-token.com/big-file/index/awards-zip/kaifangyuanzi2--chang.jpg" title="開放原子基金會2023快速成長開源項目" /></td>
    <td align="center" width="330"><img src="https://sa-token.com/big-file/index/awards-zip/dromara-2024-tzds.jpg" title="Dromara 榮獲《2024中國互聯網發展創新與投資大賽（開源）》二等獎" /></td>
  </tr>
</table>



### 🚀 優秀開源整合案例

- [[ Snowy ]](https://gitee.com/xiaonuobase/snowy)：國內首個國密前後分離快速開發平臺，採用 Vue3 + Vite + SpringBoot + Mp + HuTool + SaToken。
- [[ RuoYi-Vue-Plus ]](https://gitee.com/dromara/RuoYi-Vue-Plus)：重寫RuoYi-Vue所有功能 整合 Sa-Token、Mybatis-Plus、Xxl-Job、knife4j、OSS 定期同步。
- [[ Smart-Admin ]](https://gitee.com/lab1024/smart-admin)：SmartAdmin 國內首個以「高品質程式碼」為核心，「簡潔、高效、安全」中後臺快速開發平臺。
- [[ 橙單 ]](https://gitee.com/orangeform/orange-admin)： 橙單中臺化低程式碼產生器。可完整支援多應用、多租戶、多渠道、工作流、框架技術堆疊自由組合等。
- [[ 燈燈 ]](https://gitee.com/dromara/lamp-cloud)： 專注於多租戶解決方案的中後臺快速開發平臺。支援獨立資料庫、共享資料架構 和 非租戶模式 ✨
- [[ 拾壹博客 ]](https://gitee.com/quequnlong/shiyi-blog)：一款 vue + springboot 前後端分離的部落格系統。



更多案例請參考：[Sa-Token 優秀開源整合案例](https://sa-token.com/cases.html)


### 🌍 其它語言版本

Sa-Token 社群成員貢獻了多語言實作版本：

- Rust 版本：[https://github.com/sa-tokens/sa-token-rust](https://github.com/sa-tokens/sa-token-rust)
- Go 版本：[https://github.com/sa-tokens/sa-token-go](https://github.com/sa-tokens/sa-token-go)
- NodeJS 版本：[https://github.com/xiaoLangtou/xlt-token](https://github.com/xiaoLangtou/xlt-token)
- PHP 版本：[https://github.com/sa-tokens/sa-token-php](https://github.com/sa-tokens/sa-token-php)

我們誠邀對上述語言較為熟練的開發者，一起建設相關版本。🤝


### 🔗 友情連結
- [[ OkHttps ]](https://gitee.com/ejlchina-zhxu/okhttps)：輕量級 http 通訊框架，API無比優雅，支援 WebSocket、Stomp 協議
- [[ Forest ]](https://gitee.com/dromara/forest)：宣告式與程式化雙修，讓天下沒有難以發送的 HTTP 請求
- [[ Bean Searcher ]](https://github.com/troyzhxu/bean-searcher)：REST 版的 GraphQL — 實體定義邊界，參數驅動查詢，一行程式碼實作複雜查詢！
- [[ Jpom ]](https://gitee.com/dromara/Jpom)：簡而輕的低侵入式線上建置、自動部署、日常維運、專案監控軟體。
- [[ TLog ]](https://gitee.com/dromara/TLog)：一個輕量級的分散式日誌標記追蹤神器。
- [[ hippo4j ]](https://gitee.com/agentart/hippo4j)：強大的動態執行緒集區框架，提供監控與警示功能。
- [[ hertzbeat ]](https://gitee.com/dromara/hertzbeat)：易用友好的開源即時監控告警系統，無需Agent，高效能叢集，強大自訂監控能力。
- [[ Solon ]](https://gitee.com/noear/solon)：一個更現代感的應用開發框架：更快、更小、更自由。
- [[ Chat2DB ]](https://github.com/chat2db/Chat2DB)：由 AI 驅動的資料庫管理與 BI 工具，支援 MySQL、PostgreSQL、Oracle、Redis 等 22 種資料庫。



### 📦 原始碼託管
- Gitee：[https://gitee.com/dromara/sa-token](https://gitee.com/dromara/sa-token)
- GitHub：[https://github.com/dromara/sa-token](https://github.com/dromara/sa-token)
- AtomGit：[https://atomgit.com/dromara/sa-token](https://atomgit.com/dromara/sa-token)



### 📚 範例大全

**範例壓縮檔收錄了 60 多個整合範例**，涵蓋 Sa-Token 登入認證、權限認證、SSO 單點登入、OAuth2 統一認證、微服務權限檢查、API Key 認證、JWT 整合、跨系統呼叫時的參數簽章驗證等功能。

下載連結：[https://sa-token.com/doc.html#/more/download-demos](https://sa-token.com/doc.html#/more/download-demos)

<img class="s-w" src="https://sa-token.com/big-file/contact/show/sa-token-demos-pre-liubai.png" />



### 💬 交流群
<!-- QQ交流群：685792424 [按此加入](http://qm.qq.com/cgi-bin/qm/qr?_wv=1027&k=Y05Ld4125W92YSwZ0gA8e3RhG9Q4Vsfx&authKey=IomXuIuhP9g8G7l%2ByfkrRsS7i%2Fna0lIBpkTXxx%2BQEaz0NNEyJq00kgeiC4dUyNLS&noverify=0&group_code=685792424)-->
<!-- QQ交流群：1081649142 [按此加入](https://qm.qq.com/q/SCAaZ6Ros2) -->

QQ交流群：1098917026 [按此加入](https://qm.qq.com/q/26OFBGd2Zy)

微信交流群：

<!-- <img src="https://oss.dev33.cn/sa-token/qr/wx-qr-m-400k.png" width="230px" title="微信群" /> -->

<img src="https://sa-token.com/big-file/contact/i-wx-qr2.jpg" width="230px" title="微信群" />

PS：掃碼添加微信 (備註：sa-token)，邀您加入群聊。

<br>

<img class="s-w" src="https://sa-token.com/big-file/contact/show/wx-group-show3--liubai.png" style="max-width: 50%;" alt="微信群" />


加入群聊的好處：
- 第一時間收到框架更新通知。
- 第一時間收到框架 bug 通知。
- 第一時間收到新增開源案例通知。
- 和眾多大佬一起互相 (huá shuǐ) 交流 (mō yú) 🖐️🐟️。

