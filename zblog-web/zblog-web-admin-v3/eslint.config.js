import js from '@eslint/js'
import vue from 'eslint-plugin-vue'
import globals from 'globals'

export default [
  { ignores: ['dist/**'] },
  js.configs.recommended,
  ...vue.configs['flat/essential'],
  { files: ['src/**/*.{js,vue}'], languageOptions: { globals: globals.browser } },
  {
    files: ['src/**/*.vue'],
    rules: {
      'vue/component-name-in-template-casing': ['error', 'kebab-case', { registeredComponentsOnly: false }]
    }
  },
  { files: ['*.config.js'], languageOptions: { globals: globals.node } }
]
