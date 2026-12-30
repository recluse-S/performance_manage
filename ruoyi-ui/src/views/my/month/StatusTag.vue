<template>
  <el-tag :type="typeMap[status]" effect="dark">
    {{ textMap[status] }}
  </el-tag>
</template>

<script>

export default {
  props: ['status'],
  data() {
    return {
      typeMap: {
        draft: 'info',
        pending: 'warning',
        approved: 'success',
        rejected: 'danger'
      },
      textMap: {
        draft: '待领取',
        pending: '待审核',
        approved: '已通过',
        rejected: '已驳回'
      }
    }
  }
}
</script>
