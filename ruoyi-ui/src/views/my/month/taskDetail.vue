<template>
  <div class="app-container">
    <el-card>
      <div class="header">
        <el-button icon="el-icon-arrow-left" @click="goBack">返回</el-button>
        <h3>{{ task.userName }}的{{ task.month }}月审核</h3>
      </div>

      <el-steps :active="auditStep" finish-status="success">
        <el-step title="报告提交" :description="task.submitTime" />
        <el-step title="初步审核" />
        <el-step title="最终确认" />
      </el-steps>

      <div class="audit-actions">
        <el-input v-model="comment" type="textarea" placeholder="请输入审核意见" rows="3" style="margin: 20px 0;" />

        <div class="action-buttons">
          <el-button type="success" icon="el-icon-check" @click="handleApprove">
            审核通过
          </el-button>
          <el-button type="danger" icon="el-icon-close" @click="handleReject">
            驳回修改
          </el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script>
export default {
  data() {
    return {
      task: {
        id: 1,
        userName: '张三',
        month: '2024-03',
        submitTime: '2024-03-05 14:30:00',
        status: 'processing'
      },
      auditStep: 1,
      comment: ''
    }
  },
  methods: {
    handleApprove() {
      this.$confirm('确定通过该报告吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.task.status = 'approved'
        this.$message.success('审核通过')
        this.goBack()
      })
    },
    handleReject() {
      if (!this.comment.trim()) {
        return this.$message.warning('请输入驳回原因')
      }
      this.$confirm('确定驳回该报告吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.task.status = 'rejected'
        this.$message.success('已驳回')
        this.goBack()
      })
    },
    goBack() {
      this.$router.go(-1)
    }
  }
}
</script>

<style lang="scss" scoped>
.audit-actions {
  margin-top: 30px;

  .action-buttons {
    text-align: center;
    margin-top: 20px;

    button {
      margin: 0 10px;
      width: 150px;
    }
  }
}
</style>
