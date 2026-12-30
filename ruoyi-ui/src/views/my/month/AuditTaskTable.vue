<template>
  <el-table :data="data" style="width: 100%" v-loading="loading">
    <el-table-column prop="submitter" label="提交人"/>
    <el-table-column label="月份">
      <template #default="{ row }">
        {{ row.yearMonth }}月
      </template>
    </el-table-column>

    <el-table-column label="状态">
      <template #default="{ row }">
        <status-tag :status="row.status" />
      </template>
    </el-table-column>

    <!-- <el-table-column label="当前审核人">
      <template #default="{ row }">
        {{ row.employeeName || '未分配' }}
      </template>
    </el-table-column> -->

    <el-table-column label="最后更新时间">
      <template #default="{ row }">
        <!-- {{ formatTime(row.updateTime) }} -->
        {{ row.updateTime }}
      </template>
    </el-table-column>

    <el-table-column label="操作">
      <template #default="{ row }">
        <slot name="action" :row="row" />
      </template>
    </el-table-column>
  </el-table>
</template>

<script>
import { formatTime } from '@/utils'
import StatusTag from './StatusTag'

export default {
  components: { StatusTag },
  props: {
    data: Array,
    currentUserId: Number,
    loading: Boolean // 添加 loading 属性
  },
  methods: {
    formatTime
  }
}
</script>
