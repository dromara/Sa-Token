// 总开关。false 时不弹，也不记页数
const G_STAR_ZXYSJ_ENABLED = true;
// 本会话第几个不同页面才弹。1 = 打开第一页就弹
const G_STAR_ZXYSJ_SHOW_AT_PAGE = 1;
// 关掉或点确定之后，多少小时内不再弹
const G_STAR_ZXYSJ_QUIET_HOURS = 12;
// 投票截止日，当天仍算剩余 1 天
const G_STAR_ZXYSJ_END_DATE = '2026-12-31';
// 这一天 0 点起不再弹。2027-1-1 当天还弹，2027-1-2 起不弹
const G_STAR_ZXYSJ_HIDE_DATE = '2027-1-2';

const G_STAR_ZXYSJ_SAVE_KEY = 'isShowGStarZxysj';
const G_STAR_ZXYSJ_LAST_PATH = 'gStarZxysjLastPath';
const G_STAR_ZXYSJ_PAGE_COUNT = 'gStarZxysjPageCount';
const G_STAR_ZXYSJ_VOTE_URL = 'https://activity.atomgit.com/gstar-annual/vote';

// 含截止日当天。2026-12-31 显示 1 天，过了就是 0
function gStarZxysjDaysLeft() {
	const parts = G_STAR_ZXYSJ_END_DATE.split('-').map(Number);
	const end = new Date(parts[0], parts[1] - 1, parts[2]);
	const now = new Date();
	const today = new Date(now.getFullYear(), now.getMonth(), now.getDate());
	const days = Math.round((end.getTime() - today.getTime()) / 86400000) + 1;
	return days > 0 ? days : 0;
}

// 到了停弹日的 0 点就不再弹
function gStarZxysjExpired() {
	const parts = G_STAR_ZXYSJ_HIDE_DATE.split('-').map(Number);
	const hideAt = new Date(parts[0], parts[1] - 1, parts[2]);
	return new Date().getTime() >= hideAt.getTime();
}

// /readme.html 和 /readme、/ 和 /index.html 当成同一页；hash 不参与
function gStarZxysjPagePath() {
	return location.pathname
		.replace(/\/index\.html$/, '/')
		.replace(/\.html$/, '') || '/';
}

// 本会话换了一个真实地址才 +1，刷新、锚点切不过来
function gStarZxysjTouchPage() {
	const path = gStarZxysjPagePath();
	try {
		const last = sessionStorage[G_STAR_ZXYSJ_LAST_PATH];
		let n = parseInt(sessionStorage[G_STAR_ZXYSJ_PAGE_COUNT], 10) || 0;
		if (path !== last) {
			n += 1;
			sessionStorage[G_STAR_ZXYSJ_LAST_PATH] = path;
			sessionStorage[G_STAR_ZXYSJ_PAGE_COUNT] = String(n);
		}
		return n;
	} catch (e) {
		console.error(e);
		return 1;
	}
}

// 判断当前是否已弹出
function isShowGStarZxysj() {
	if (!G_STAR_ZXYSJ_ENABLED || gStarZxysjExpired()) {
		return;
	}

	// 非PC端不检查
	if(document.body.offsetWidth < 800) {
		console.log('small screen ... isShowGStarZxysj ');
		return;
	}

	// 判断是否近期已经判断过了
	try{
		const showAlert = localStorage[G_STAR_ZXYSJ_SAVE_KEY];
		if(showAlert) {
			// 记录关闭的时间，和当前时间的差距
			const disparity = new Date().getTime() - parseInt(showAlert);

			// 还在空闲期内就不再弹
			if(disparity < G_STAR_ZXYSJ_QUIET_HOURS * 60 * 60 * 1000) {
				console.log('checked ... g-star-zxysj ');
				return;
			}
		}
	}catch(e){
		console.error(e);
	}

	// 没到指定页数先不弹，页数在这一步才 +1
	if (gStarZxysjTouchPage() < G_STAR_ZXYSJ_SHOW_AT_PAGE) {
		return;
	}

	// 本次打开页面的内存内已经弹出了的话，也不再弹了
	if(window.isShowGStarZxysjDone) {
		return;
	}
	window.isShowGStarZxysjDone = true;

	// 弹出弹框，引导去投票
	const tipStr = `
		<div style="color: #000;">
			<div>
				<iframe src="/a/g-star-zxysj/index.html"
					style="width:100%; height:420px; border:2px solid #ddd; border-radius: 2px;"></iframe>
			</div>
			<p style="margin-top: 18px;">
				<b style="color: green;">Sa-Token 正在参加 2026 G-Star 年度评选！如果 Sa-Token 帮助到了大家，希望大家可以为 Sa-Token 投上一票！❤️ </b>
			</p>
			<p style="margin-top: 14px;">
				投票链接：<a href="https://activity.atomgit.com/gstar-annual/vote" target="_blank" style="color: #1677ff; text-decoration: underline;">https://activity.atomgit.com/gstar-annual/vote</a>
			</p>
			<p style="margin-top: 14px; ">
				<span style="color: red2;">搜索 " sa-token " ，即可找到项目投票</span> （每天都可以投一次，截止日期 ${G_STAR_ZXYSJ_END_DATE}，剩余 ${gStarZxysjDaysLeft()} 天）
			</p>
		</div>
		`;

	layer.confirm(tipStr, {
			title: '帮 Sa-Token 投一票',
			btn: ['确定'],
			area: '680px',
			offset: '8%',
			cancel: function() {
				localStorage[G_STAR_ZXYSJ_SAVE_KEY] = new Date().getTime();
			}
		},
		// 点击确定：关掉弹窗，再打开投票页
		function(index) {
			layer.close(index);
			localStorage[G_STAR_ZXYSJ_SAVE_KEY] = new Date().getTime();
			open(G_STAR_ZXYSJ_VOTE_URL);
		},
		// 点击取消
		function(){
			localStorage[G_STAR_ZXYSJ_SAVE_KEY] = new Date().getTime();
		}
	);
}

// VitePress 切章走 history.pushState，不会重新跑本脚本，钩住 URL 变化再检查一次
function bindGStarZxysjUrlWatch() {
	if (window.__gStarZxysjUrlWatch) {
		return;
	}
	window.__gStarZxysjUrlWatch = true;
	const onUrlMaybeChange = function() {
		setTimeout(isShowGStarZxysj, 0);
	};
	['pushState', 'replaceState'].forEach(function(type) {
		const raw = history[type];
		history[type] = function() {
			const ret = raw.apply(this, arguments);
			onUrlMaybeChange();
			return ret;
		};
	});
	window.addEventListener('popstate', onUrlMaybeChange);
}

if (G_STAR_ZXYSJ_ENABLED && !gStarZxysjExpired()) {
	bindGStarZxysjUrlWatch();
	isShowGStarZxysj();
}
