import imports from './tooling/imports.js'
import js from '@eslint/js'
import vue from 'eslint-plugin-vue'
import globals from 'globals'
import prettier from 'eslint-config-prettier'

export default [
  // 忽略目录
  {
    ignores: ['dist/**', 'dist-ssr/**', 'coverage/**', 'public/**']
  },

  // JavaScript 基础规范
  js.configs.recommended,

  // Vue 基础规范
  ...vue.configs['flat/essential'],

  // 浏览器运行环境
  {
    files: ['src/**/*.{js,vue}'],
    languageOptions: {
      globals: {
        ...globals.browser,
        ...Object.fromEntries(
          Object.values(imports)
            .flat()
            .map((name) => [name, 'readonly'])
        )
      }
    }
  },

  // Vue 组件规范
  {
    files: ['src/**/*.vue'],
    rules: {
      'vue/component-name-in-template-casing': ['error', 'kebab-case', { registeredComponentsOnly: false }],
      'vue/block-order': ['error', { order: ['template', 'script', 'style'] }]
    }
  },

  // 菜单主页面沿用 permission.COMPONENT_NAME 中的单词名称。
  {
    files: ['src/views/admin/**/index.vue', 'src/views/*/index.vue'],
    rules: {
      'vue/multi-word-component-names': [
        'error',
        {
          ignores: [
            'User',
            'Role',
            'Perm',
            'Dict',
            'Interface',
            'Version',
            'Storage',
            'Cache',
            'Session',
            'Swagger',
            'Page',
            'Theme',
            'Category',
            'Tag',
            'Column',
            'Essay',
            'Album',
            'Article',
            'Comment',
            'Visitor',
            'Opsjobs',
            'Opsassets',
            'Opsseo'
          ]
        }
      ]
    }
  },
  { files: ['src/views/admin/audit/article/index.vue'], rules: { 'vue/no-reserved-component-names': 'off' } },

  // Node.js 配置文件运行环境
  {
    files: ['*.config.js'],
    languageOptions: {
      globals: globals.node
    }
  },

  // 禁用与 Prettier 冲突的规则
  prettier
]
