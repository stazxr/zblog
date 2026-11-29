import js from '@eslint/js'
import vue from 'eslint-plugin-vue'
import globals from 'globals'

export default [
  {
    ignores: [
      'dist/**',
      'node_modules/**',
      'coverage/**',
      '*.min.js'
    ]
  },
  js.configs.recommended,
  ...vue.configs['flat/recommended'],
  {
    files: ['**/*.{js,mjs,vue}'],
    languageOptions: {
      ecmaVersion: 'latest',
      sourceType: 'module',
      globals: {
        ...globals.browser,
        ...globals.node
      }
    },
    rules: {
      // 基础代码规范
      'accessor-pairs': 'error',
      'arrow-spacing': ['error', {
        before: true,
        after: true
      }],
      'block-spacing': ['error', 'always'],
      'brace-style': ['error', '1tbs', {
        allowSingleLine: true
      }],
      'camelcase': 'off',
      'comma-dangle': ['error', 'never'],
      'comma-spacing': ['error', {
        before: false,
        after: true
      }],
      'comma-style': ['error', 'last'],
      'curly': ['error', 'multi-line'],
      'dot-location': ['error', 'property'],
      'eol-last': 'error',
      'eqeqeq': ['error', 'always', {
        null: 'ignore'
      }],
      'indent': ['error', 2, {
        SwitchCase: 1
      }],
      'key-spacing': ['error', {
        beforeColon: false,
        afterColon: true
      }],
      'keyword-spacing': ['error', {
        before: true,
        after: true
      }],
      'new-cap': ['error', {
        newIsCap: true,
        capIsNew: false
      }],
      'no-console': 'off',
      'no-debugger': process.env.NODE_ENV === 'production' ? 'error' : 'off',
      'no-multiple-empty-lines': ['error', {
        max: 1
      }],
      'no-trailing-spaces': 'error',
      'no-undef': 'error',
      'no-unused-vars': ['error', {
        vars: 'all',
        args: 'none',
        caughtErrors: 'none'
      }],
      'no-var': 'error',
      'object-curly-spacing': ['error', 'always', {
        objectsInObjects: false
      }],
      'one-var': ['error', {
        initialized: 'never'
      }],
      'operator-linebreak': ['error', 'after', {
        overrides: {
          '?': 'before',
          ':': 'before'
        }
      }],
      'padded-blocks': ['error', 'never'],
      'quotes': ['error', 'single', {
        avoidEscape: true,
        allowTemplateLiterals: true
      }],
      'semi': ['error', 'never'],
      'semi-spacing': ['error', {
        before: false,
        after: true
      }],
      'space-before-blocks': ['error', 'always'],
      'space-before-function-paren': ['error', 'never'],
      'space-in-parens': ['error', 'never'],
      'space-infix-ops': 'error',
      'spaced-comment': ['error', 'always'],
      'yoda': ['error', 'never'],

      // Vue 规范
      'vue/max-attributes-per-line': ['error', {
        singleline: {
          max: 10
        },
        multiline: {
          max: 1,
          allowFirstLine: false
        }
      }],
      'vue/singleline-html-element-content-newline': 'off',
      'vue/multiline-html-element-content-newline': 'off',
      'vue/no-v-html': 'off',
      'vue/component-name-in-template-casing': ['error', 'PascalCase'],
      'vue/attribute-hyphenation': ['error', 'always'],
      'vue/html-indent': ['error', 2],
      'vue/html-quotes': ['error', 'double'],
      'vue/prop-name-casing': ['error', 'camelCase'],
      'vue/require-default-prop': 'off',
      'vue/require-prop-types': 'error'
    }
  }
]
