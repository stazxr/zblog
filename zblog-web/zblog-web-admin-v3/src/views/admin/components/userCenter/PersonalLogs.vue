<script setup>
import { ref, onMounted } from 'vue'
import { ElInput, ElSelect, ElOption, ElDatePicker, ElTableColumn } from 'element-plus'
import 'element-plus/es/components/select/style/css'
import 'element-plus/es/components/date-picker/style/css'
import { personalLogs } from '@/api/userCenter'
import { getOptions } from '@/api/monitor'
import { MusesMessage } from '@/plugins/muses/message'
const props = defineProps({ login:Boolean })
const result = props.login ? 'loginResult' : 'execResult'
const prefix = props.login ? 'login' : 'event'
const fields = props.login
  ? { username:'登录用户',loginTime:'登录时间',loginAddress:'登录地址',loginPlatform:'登录平台',loginType:'登录方式',isSuccess:'登录结果',remark:'备注' }
  : { id:'日志 ID',description:'操作内容',address:'操作来源',execResult:'执行结果',execMessage:'结果说明',eventTime:'操作时间' }
const types = { LT00:'访客',LT01:'密码',LT02:'QQ互信',LT99:'未知' }
const options = ref([])
const query = params => personalLogs(props.login,params)
onMounted(async () => {
  try { options.value = await getOptions('LOG_EXEC_RESULT_CONFIG') }
  catch (e) { MusesMessage.error(e.message) }
})
</script>
<template>
  <MusesList :query="query">
    <template #filters="{filters,search}">
      <MusesSearchFormItem v-if="!login"><ElInput v-model="filters.description" placeholder="操作描述" clearable /></MusesSearchFormItem>
      <MusesSearchFormItem>
        <ElSelect v-model="filters[result]" :placeholder="login ? '登录结果' : '操作结果'" clearable @change="search">
          <ElOption v-for="item in options" :key="item.value" :label="item.name" :value="item.value" />
        </ElSelect>
      </MusesSearchFormItem>
      <MusesSearchFormItem v-for="(label,key) in {StartTime:'开始时间',EndTime:'结束时间'}" :key="key">
        <ElDatePicker v-model="filters[prefix+key]" type="datetime" :placeholder="label" value-format="YYYY-MM-DD HH:mm:ss"
          :default-time="key === 'EndTime' ? new Date(2000,0,1,23,59,59) : new Date(2000,0,1)" />
      </MusesSearchFormItem>
    </template>
    <ElTableColumn v-for="(label,key) in fields" :key="key" :label="label" :prop="key" :min-width="key.endsWith('Time') || key === 'id' ? 166 : 110" show-overflow-tooltip>
      <template #default="{row}">
        <span v-if="key === 'isSuccess' || key === 'execResult'" :style="{color:row[key] ? '#19865b' : '#c64040'}">{{ row[key] ? '成功' : '失败' }}</span>
        <span v-else>{{ key === 'loginType' ? types[row[key]] || row[key] : row[key] }}</span>
      </template>
    </ElTableColumn>
  </MusesList>
</template>
