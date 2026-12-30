<template>
  <div class="app-container">
    <el-card>
      <div class="header">
        <el-button icon="el-icon-arrow-left" @click="goBack">返回</el-button>
        <h3>{{ formattedMonth }}月小结详情</h3>
      </div>

      <div class="report-meta">
        <el-tag :type="statusMap[report.status].type">
          {{ statusMap[report.status].label }}
        </el-tag>
        <span class="time">最后更新：{{ formatTime(report.updateTime) }}</span>
        <span v-if="report.status == 'rejected'">驳回原因：{{ report.reason }} </span>
      </div>

      <!-- 修改3：处理空内容情况 -->
      <div class="report-content" v-if="report.content && report.content.length">
        <div v-for="(item, index) in report.content" :key="index" class="content-item">
          <div class="item-header">
            <span class="index">条目 {{ index + 1 }}</span>
            <!-- 修改4：状态安全访问
            <el-tag size="mini" :type="statusTagMap[item.status]">
              {{ statusTextMap[item.status] }}
            </el-tag> -->
          </div>
          <div class="item-content">{{ item.content }}</div>
        </div>
      </div>
      <el-empty v-else description="暂无工作内容" />
    </el-card>
  </div>
</template>


<script>
import { getMonthlySummaryDetail } from '@/api/my/monthlySummary';
export default {
  data() {
    return {
      report: {
        id: null,
        yearMonth: '',  // 原始字段
        status: '',
        updateTime: '',
        content: [],
      },
      statusMap: {
        draft: { type: 'warning', label: '仅提交' },
        pending: { type: 'warning', label: '待审核' },
        approved: { type: 'success', label: '已通过' },
        rejected: { type: 'danger', label: '已驳回' }
      },
      statusTagMap: {
        completed: 'success',
        inProgress: 'warning',
        notStarted: 'danger'
      },
      statusTextMap: {
        completed: '已完成',
        inProgress: '进行中',
        notStarted: '未开始'
      },
      loading: false
    };
  },
  created() {
    console.log("123")
    this.fetchReportDetail();
  },
  computed: {
    // 修改6：添加格式化月份计算属性
    formattedMonth() {
      if (!this.report.yearMonth) return ''
      const [year, month] = this.report.yearMonth.split('-')
      return `${year}年${month}月`
    }
  },
  methods: {
    formatTime(timeStr) {
      return new Date(timeStr).toLocaleString();
    },
    goBack() {
      this.$router.go(-1);
    },
    async fetchReportDetail() {
      try {
        const id = this.$route.params.id;
        const { data } = await getMonthlySummaryDetail(id)

        // 修改7：正确处理数据转换
        this.report = {
          ...data,
          content: data.completedWork ? JSON.parse(data.completedWork) : []
        }
      } catch (error) {
        console.error('获取详情失败:', error)
        this.$message.error('获取详情失败')
      }
    },
  }
}
</script>

<style lang="less" scoped>
.report-meta {
  margin: 20px 0;
  display: flex;
  align-items: center;
  gap: 20px;

  .auditor {
    color: #666;
  }

  .time {
    color: #999;
    font-size: 0.9em;
  }
}

.content-item {
  margin-bottom: 20px;
  padding: 15px;
  border: 1px solid #ebeef5;
  border-radius: 4px;

  .item-header {
    display: flex;
    justify-content: space-between;
    margin-bottom: 10px;
  }

  .item-content {
    line-height: 1.6;
    color: #606266;
  }
}

.reject-reason {
  color: #f56c6c;
  padding: 10px;
  background: #fef0f0;
  border-radius: 4px;
  margin-top: 10px;
}
</style>
