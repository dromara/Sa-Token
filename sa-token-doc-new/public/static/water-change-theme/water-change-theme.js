// 暗色主题（参考常见 IDE）
const ST_DARK_THEMES = [
	{ id: 'vscode-dark', name: 'VS Code Dark+', color: '#1e1e1e' },
	{ id: 'darcula', name: 'JetBrains Darcula', color: '#2b2b2b' },
	{ id: 'one-dark', name: 'Atom One Dark', color: '#282c34' },
	{ id: 'dracula', name: 'Dracula', color: '#282a36' },
	{ id: 'tokyo-night', name: 'Tokyo Night', color: '#1a1b26' }
];

const ST_THEME_MODE_KEY = 'st-theme-mode';
const ST_DARK_ID_KEY = 'st-dark-theme-id';
const ST_BG_COLOR_KEY = 'bg-color-value';
const ST_CODE_THEME_KEY = 'st-code-theme';

function getDarkTheme(id) {
	for (let i = 0; i < ST_DARK_THEMES.length; i++) {
		if (ST_DARK_THEMES[i].id === id) {
			return ST_DARK_THEMES[i];
		}
	}
	return null;
}

function clearLightInlineStyles() {
	document.body.style.backgroundColor = '';
	const header = document.querySelector('.doc-header');
	if (header) {
		header.style.backgroundColor = '';
	}
}

// 应用暗色主题
function setDarkTheme(themeId) {
	const theme = getDarkTheme(themeId);
	if (!theme) {
		return;
	}
	clearLightInlineStyles();
	document.body.setAttribute('data-st-theme', theme.id);
	console.log('---- 暗色主题设定为：', theme.name);
}

function prefersReducedMotion() {
	return typeof window.matchMedia === 'function'
		&& window.matchMedia('(prefers-reduced-motion: reduce)').matches;
}

// CSS 过渡切换：直接改颜色，渐变交给 CSS transition
function switchThemeByCss(update) {
	document.body.classList.add('st-theme-ready');
	update();
	syncSwatchActive();
}

// JS 整页快照切换：View Transition 交叉淡入
function switchThemeByView(update) {
	if (prefersReducedMotion() || typeof document.startViewTransition !== 'function') {
		update();
		syncSwatchActive();
		return;
	}
	const root = document.documentElement;
	root.classList.add('st-theme-switching');
	const clearCursor = function() {
		root.classList.remove('st-theme-switching');
		releaseSwatchHover();
	};
	try {
		const transition = document.startViewTransition(function() {
			update();
			syncSwatchActive();
		});
		if (transition && transition.finished) {
			transition.finished.then(clearCursor, clearCursor);
		} else {
			clearCursor();
		}
		if (transition && transition.updateCallbackDone && typeof transition.updateCallbackDone.catch === 'function') {
			transition.updateCallbackDone.catch(function() {});
		}
	} catch (e) {
		clearCursor();
		update();
		syncSwatchActive();
	}
}

// 当前走 JS 整页快照；改成 switchThemeByCss 即切到 CSS 过渡
function switchTheme(update) {
	switchThemeByView(update);
}

function applyLight(bgColor) {
	document.body.removeAttribute('data-st-theme');
	setBg(bgColor);
	localStorage.setItem(ST_THEME_MODE_KEY, 'light');
	localStorage.removeItem(ST_DARK_ID_KEY);
	localStorage.setItem(ST_BG_COLOR_KEY, bgColor);
}

function applyDark(themeId) {
	setDarkTheme(themeId);
	localStorage.setItem(ST_THEME_MODE_KEY, 'dark');
	localStorage.setItem(ST_DARK_ID_KEY, themeId);
}

function normalizeColor(color) {
	if (!color) {
		return '';
	}
	const probe = document.createElement('span');
	probe.style.color = color;
	document.body.appendChild(probe);
	const rgb = getComputedStyle(probe).color;
	document.body.removeChild(probe);
	return rgb;
}

function getCodeTheme() {
	return localStorage.getItem(ST_CODE_THEME_KEY) === 'light' ? 'light' : 'dark';
}

function applyCodeTheme(theme) {
	const next = theme === 'light' ? 'light' : 'dark';
	document.documentElement.setAttribute('data-st-code-theme', next);
	localStorage.setItem(ST_CODE_THEME_KEY, next);
	syncCodeThemeActive();
}

function syncCodeThemeActive() {
	const current = getCodeTheme();
	const cards = document.querySelectorAll('.st-code-theme-card');
	for (let i = 0; i < cards.length; i++) {
		const active = cards[i].getAttribute('data-st-code') === current;
		cards[i].setAttribute('aria-pressed', active ? 'true' : 'false');
	}
}

function syncSwatchActive() {
	const swatches = document.querySelectorAll('.st-theme-swatch');
	if (!swatches.length) {
		return;
	}
	const darkId = document.body.getAttribute('data-st-theme');
	const currentLight = normalizeColor(
		localStorage.getItem(ST_BG_COLOR_KEY) || document.body.style.backgroundColor || '#FFFFFF'
	);
	for (let i = 0; i < swatches.length; i++) {
		const el = swatches[i];
		const id = el.getAttribute('data-st-dark');
		let active = false;
		if (darkId) {
			active = id === darkId;
		} else if (!id) {
			const light = el.getAttribute('data-st-light') || el.style.backgroundColor;
			active = normalizeColor(light) === currentLight;
		}
		el.classList.toggle('is-active', active);
		el.setAttribute('aria-pressed', active ? 'true' : 'false');
	}
}

let lastPointerX = 0;
let lastPointerY = 0;

document.addEventListener('pointermove', function(e) {
	lastPointerX = e.clientX;
	lastPointerY = e.clientY;
}, true);

document.addEventListener('pointerdown', function(e) {
	lastPointerX = e.clientX;
	lastPointerY = e.clientY;
}, true);

function releaseSwatchHover() {
	const hovered = document.querySelector('.st-theme-swatch.is-hover');
	if (!hovered) {
		return;
	}
	const hit = document.elementFromPoint(lastPointerX, lastPointerY);
	if (!hit || !hovered.contains(hit)) {
		hovered.classList.remove('is-hover');
	}
}

// 整页快照会丢掉 :hover，用 class 把悬停底色和气泡留住
$(document).on('mouseenter', '.st-theme-swatch', function() {
	$('.st-theme-swatch.is-hover').removeClass('is-hover');
	this.classList.add('is-hover');
});

$(document).on('mouseleave', '.st-theme-swatch', function() {
	if (document.documentElement.classList.contains('st-theme-switching')) {
		return;
	}
	this.classList.remove('is-hover');
});

$(document).on('click', '.st-code-theme-card', function() {
	applyCodeTheme(this.getAttribute('data-st-code'));
});

// 绑定修改背景色 / 暗色主题
$(document).on('click', '.st-theme-swatch', function() {
	const darkId = this.getAttribute('data-st-dark');
	if (darkId) {
		const theme = getDarkTheme(darkId);
		if (!theme) {
			return;
		}
		switchTheme(function() {
			applyDark(theme.id);
		});
		return;
	}

	const colorEl = this.querySelector('.st-theme-swatch-color');
	const bgColor = this.getAttribute('data-st-light') || (colorEl && colorEl.style.backgroundColor) || this.style.backgroundColor;
	switchTheme(function() {
		applyLight(bgColor);
	});
});

// 读取上次记录
(function restoreTheme() {
	const mode = localStorage.getItem(ST_THEME_MODE_KEY);
	if (mode === 'dark') {
		const darkId = localStorage.getItem(ST_DARK_ID_KEY);
		if (getDarkTheme(darkId)) {
			setDarkTheme(darkId);
		}
	} else {
		const bgColor = localStorage.getItem(ST_BG_COLOR_KEY);
		if (bgColor) {
			document.body.removeAttribute('data-st-theme');
			setBg(bgColor);
		}
	}
	syncSwatchActive();
	applyCodeTheme(getCodeTheme());
})();

// 设置背景颜色（浅色模式）
function setBg(bgColor) {
	console.log('---- 背景颜色设定为：', bgColor);

	document.body.style.backgroundColor = bgColor;

	let headerBg = bgColor;
	// 如果是 16 进制，转 rgba
	if (headerBg.indexOf('#') == 0) {
		headerBg = hexToRgba(headerBg, 0.97);
	}
	// 如果是 rgb，转 rgba
	else if (headerBg.match(/\,/g) && headerBg.match(/\,/g).length == 2) {
		headerBg = headerBg.replace(')', ' ,0.97)');
	}

	document.querySelector('.doc-header').style.backgroundColor = headerBg;
}

// 16进制 转 rgba
function hexToRgba(str, a) {
	a = a || 1;

	var reg = /^#([0-9A-Fa-f]{3}|[0-9A-Fa-f]{6})$/
	if (!reg.test(str)) {
		return;
	}
	let newStr = (str.toLowerCase()).replace(/\#/g, '')
	let len = newStr.length;
	if (len == 3) {
		let t = ''
		for (var i = 0; i < len; i++) {
			t += newStr.slice(i, i + 1).concat(newStr.slice(i, i + 1))
		}
		newStr = t
	}
	let arr = [];
	for (var i = 0; i < 6; i = i + 2) {
		let s = newStr.slice(i, i + 2)
		arr.push(parseInt("0x" + s))
	}
	return 'rgb(' + arr.join(",") + ', ' + a + ')';
}
