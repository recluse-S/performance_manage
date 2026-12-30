<template>
  <div class="app-container">
    <el-card shadow="never">
      <div slot="header">
        <span>加扣分详情</span>
        <el-button style="float: right; padding: 3px 0" type="text" @click="goBack">
          返回
        </el-button>
      </div>

      <el-descriptions :column="1" border>
        <el-descriptions-item label="姓名">{{ detail.userName }}</el-descriptions-item>
        <el-descriptions-item label="归口科室">{{ detail.deptName }}</el-descriptions-item>
        <el-descriptions-item label="考核季度">{{ detail.yearQuarter }}</el-descriptions-item>
        <el-descriptions-item label="类别">{{ detail.category }}</el-descriptions-item>
        <el-descriptions-item label="级别">{{ detail.level }}</el-descriptions-item>
        <el-descriptions-item label="分值">
          <span :class="{'positive-points': detail.points > 0, 'negative-points': detail.points < 0}">
            {{ detail.points }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="原因说明">{{ detail.reason }}</el-descriptions-item>
        <el-descriptions-item label="证明材料">
          <a v-if="detail.evidenceUrl"
             :href="getFullFileUrl(detail.evidenceUrl)"
             target="_blank"
             class="evidence-link">
            {{ detail.evidenceUrl.split('/').pop() }}
          </a>
          <span v-else>无</span>
        </el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script>
import { getOwnAdjustmentStatisticsDetail } from '@/api/scores/scoreAdjustment'

export default {
  name: 'ScoreAdjustmentDetail',
  data() {
    return {
      detail: {}
    }
  },
  created() {
    this.loadDetail()
  },
  methods: {
    getFullFileUrl(relativeUrl) {
      if (!relativeUrl) return '';
      if (relativeUrl.startsWith('http')) return relativeUrl;
      return `${process.env.VUE_APP_BASE_API || '/dev-api'}${relativeUrl}`;
    },
    loadDetail() {
      const id = this.$route.query.id
      if (!id) {
        this.$message.error('缺少参数id')
        this.goBack()
        return
      }

      getOwnAdjustmentStatisticsDetail(id).then(response => {
        this.detail = response.data || {}
      }).catch(() => {
        this.$message.error('获取详情失败')
        this.goBack()
      })
    },
    goBack() {
      this.$router.go(-1)
    }
  }
}
</script>

<style scoped>
.app-container {
  padding: 20px;
}
.positive-points {
  color: #67c23a;
  font-weight: bold;
}
.negative-points {
  color: #f56c6c;
  font-weight: bold;
}
/* 证明材料链接样式 */
.evidence-link {
  color: #1890ff; /* 蓝色 */
  text-decoration: underline; /* 下划线 */
  cursor: pointer;
}

/* 悬停效果 */
.evidence-link:hover {
  color: #40a9ff; /* 浅一点的蓝色 */
}
</style>
