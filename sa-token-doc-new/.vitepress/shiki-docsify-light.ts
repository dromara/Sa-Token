/**
 * Shiki 亮色高亮：语义对齐暗色 docsify 主题。
 * 浅底上不能直接搬暗色的高亮色，但会尽量保持同样的鲜艳感。
 * 给 config.ts markdown.theme.light 用。暗色仍走 shiki-docsify-dark.ts。
 */
import type { ThemeRegistration } from 'shiki'

const docsifyLight: ThemeRegistration = {
  name: 'sa-token-docsify-light',
  type: 'light',
  bg: '#f6f8fa',
  fg: '#1f2328',
  colors: {
    'editor.background': '#f6f8fa',
    'editor.foreground': '#1f2328'
  },
  tokenColors: [
    { settings: { foreground: '#1f2328' } },

    { scope: 'comment', settings: { foreground: '#6a737d' } },
    { scope: 'comment.block.html', settings: { foreground: '#9a6700' } },

    { scope: 'string', settings: { foreground: '#1a7f37' } },
    { scope: ['string.quoted.double.html', 'string.quoted.single.html'], settings: { foreground: '#9a6700' } },
    { scope: ['string.quoted.double.xml', 'string.quoted.single.xml'], settings: { foreground: '#2f7d32' } },
    { scope: ['string.quoted.js', 'string.quoted.double.js', 'string.quoted.single.js', 'string.template.js'], settings: { foreground: '#1f2328' } },

    { scope: ['constant.numeric', 'constant.language', 'constant.character'], settings: { foreground: '#c2410c' } },

    { scope: 'keyword', settings: { foreground: '#d1242f' } },
    { scope: 'keyword.operator', settings: { foreground: '#1f2328' } },
    { scope: 'storage.modifier', settings: { foreground: '#d1242f' } },
    { scope: ['storage.modifier.import', 'storage.modifier.package'], settings: { foreground: '#1a7f37' } },

    { scope: ['storage.type.java', 'storage.type.annotation.java'], settings: { foreground: '#0e7490' } },
    { scope: 'storage.type.primitive.java', settings: { foreground: '#d1242f' } },
    { scope: ['storage.type.js', 'storage.type.function.js', 'storage.type.ts'], settings: { foreground: '#c2410c' } },

    { scope: 'entity.name.function', settings: { foreground: '#c2410c' } },
    { scope: ['entity.name.class', 'entity.name.type', 'entity.name.type.class'], settings: { foreground: '#0e7490' } },
    { scope: ['support.class', 'support.type'], settings: { foreground: '#0e7490' } },
    { scope: 'support.function', settings: { foreground: '#c2410c' } },
    { scope: 'variable.other.object', settings: { foreground: '#0e7490' } },
    { scope: 'variable.parameter', settings: { foreground: '#0969da' } },

    { scope: 'punctuation', settings: { foreground: '#1f2328' } },
    { scope: 'punctuation.definition.comment', settings: { foreground: '#6a737d' } },
    { scope: 'punctuation.definition.string', settings: { foreground: '#1a7f37' } },
    { scope: 'punctuation.definition.string.html', settings: { foreground: '#9a6700' } },
    { scope: 'punctuation.definition.string.js', settings: { foreground: '#1f2328' } },

    { scope: ['entity.name.tag', 'punctuation.definition.tag'], settings: { foreground: '#d1242f' } },
    { scope: 'entity.other.attribute-name', settings: { foreground: '#2f7d32' } },
    { scope: 'entity.name.tag.yaml', settings: { foreground: '#c2410c' } },
    { scope: 'punctuation.separator.key-value.mapping.yaml', settings: { foreground: '#1f2328' } },

    { scope: 'keyword.other.definition.ini', settings: { foreground: '#0e7490' } },

    { scope: 'source.js', settings: { foreground: '#1a7f37' } },
    { scope: ['source.js keyword', 'source.js storage'], settings: { foreground: '#c2410c' } },
    { scope: 'source.js punctuation', settings: { foreground: '#1f2328' } },
    { scope: 'source.shell', settings: { foreground: '#1a7f37' } }
  ]
}

export default docsifyLight
