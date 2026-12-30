<template>
  <div class="app-container">
    <el-card>
      <div class="filter-header">
        <div class="filter-container">
          <el-input v-model="listQuery.search" placeholder="搜索提交人/月份" style="width: 200px;" clearable
            @keyup.enter.native="handleFilter" />
          <el-button type="primary" icon="el-icon-search" style="margin-left: 10px;" @click="handleFilter">
            搜索结果
          </el-button>
        </div>

        <div class="header-actions">
          <el-button type="primary" icon="el-icon-refresh" @click="refreshList">
            刷新列表
          </el-button>
        </div>
      </div>

      <audit-task-table 
        :data="processingTasks" 
        :loading="loading" 
        :current-user-id="currentUser.userId"
        @audit="handleAudit" 
        @release="handleRelease">
        <template #action="{ row }">
          <el-button-group>
            <el-button
              type="text"
              icon="el-icon-s-check"
              @click="handleView(row)"
            > 查看详情 </el-button>
          </el-button-group>

          <el-button-group>
            <el-button
              type="text"
              icon="el-icon-delete"
              style="margin-left: 20px;"
              @click="handleView(row)"
              v-if="[1, 2, 142].includes(userInfo.id)"
            >删除</el-button>
          </el-button-group>
          
        </template>
      </audit-task-table>

      <!-- 分页 -->
      <pagination v-show="processingQuery.total > 0" :total="processingQuery.total" :page="processingQuery.page"
        :limit="processingQuery.limit" @pagination="handlePaginationChange" />
    </el-card>

  </div>
</template>

<script>
import { allMonthlyList, releaseTask, submitAuditResult, getMonthlySummaryDetail } from '@/api/my/monthlySummary';
import AuditTaskTable from './AuditTaskTable';

export default {
  components: { AuditTaskTable },

  data() {
    return {
      processingQuery: {
        page: 1,
        limit: 10,
        total: 0,
        status: 'pending' // 包含 pending 和 rejected 状态需要后端支持
      },
      listQuery: {
        search: ''
      },
      processingTasks: [],
      auditDialogVisible: false,
      rejectDialogVisible: false,
      auditForm: {
        taskId: null,
        result: 'approve',
        reason: '',
        taskDetail: null // 新增任务详情
      },
      loading: false,
      currentUser: this.$store.state.user // 从Vuex获取当前用户
    };
  },

  mounted() {
    this.getList();
  },

  computed: {
    // 作为计算属性，响应式地获取用户信息
    userInfo() {
      return this.$store.state.user;
    }
  },

  methods: {
    async getList() {
      try {
        this.loading = true;
        const queryParams = {
          ...this.listQuery,
          ...this.processingQuery
        }
        const { data } = await allMonthlyList({
          ...queryParams,
          page: queryParams.page,
          limit: queryParams.limit,
          search: queryParams.search,
          status: queryParams.status
        });

        this.processingTasks = data.rows;
        this.processingQuery.total = data.total;
      } catch (error) {
        console.error('加载任务失败:', error);
        this.$message.error('加载任务列表失败');
      } finally {
        this.loading = false;
      }
    },
    handlePaginationChange(pagination) {
      this.processingQuery.page = pagination.page;
      this.processingQuery.limit = pagination.limit;
      this.getList();
    },
    handleAudit(row) {
      this.showAuditDialog(row);
    },
    handleFilter() {
      this.processingQuery.page = 1;
      this.getList();
    },
    async handleRelease(task) {
      try {
        await releaseTask(task.id);
        this.$message.success('任务已释放');
        this.getList();
      } catch (error) {
        this.$message.error('释放失败：' + error.message);
      }
    },
    async showAuditDialog(task) {
      try {
        this.loading = true;
        const { data } = await getMonthlySummaryDetail(task.id);

        let completedWorkItems = [];
        try {
          completedWorkItems = JSON.parse(data.completedWork);
        } catch (error) {
          console.error('解析 completedWork 失败:', error);
          completedWorkItems = [];
        }

        this.auditForm = {
          taskId: task.id,
          result: 'approve',
          reason: '',
          taskDetail: {
            completedWorkItems
          }
        };
        this.auditDialogVisible = true;
      } catch (error) {
        console.error('获取任务详情失败:', error);
        this.$message.error('获取任务详情失败');
      } finally {
        this.loading = false;
      }
    },
    handleView(row) {
      this.$router.push(`/monthly/detail/${row.id}`)
    },
    async submitAudit() {
      try {
        const params = {
          taskId: this.auditForm.taskId,
          result: this.auditForm.result,
          reason: this.auditForm.result === 'reject' ? this.auditForm.reason : ''
        };

        await submitAuditResult(params);
        this.$message.success('审核结果已提交');
        this.auditDialogVisible = false;
        this.getList();
      } catch (error) {
        this.$message.error('提交失败：' + error.message);
      }
    },
    async showRejectReason(task) {
      const { data } = await getMonthlySummaryDetail(task.id);

      let completedWorkItems = [];
      try {
        completedWorkItems = JSON.parse(data.completedWork);
      } catch (error) {
        console.error('解析 completedWork 失败:', error);
        completedWorkItems = [];
      }

      this.auditForm = {
        taskId: task.id,
        result: 'approve',
        reason: '',
        taskDetail: {
          ...data,
          completedWorkItems
        }
      };
      this.rejectDialogVisible = true;
    },
    isAssignee(task) {
      return task.approverId === this.currentUser.id;
    },
    refreshList() {
      this.processingQuery.page = 1;
      this.getList();
      this.$message.success('列表已刷新');
    }
  }
};
</script>

<style lang="less" scoped>
.filter-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;

  .filter-container {
    display: flex;
    align-items: center;
  }

  .header-actions {
    display: flex;
    gap: 15px;
    align-items: center;
  }
}

.reject-reason-content {
  padding: 15px;
  background: #fef0f0;
  border-radius: 4px;
}

.work-item {
  margin-bottom: 15px;
  padding: 10px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
}
</style>