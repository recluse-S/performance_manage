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
          <el-tag type="info">当前审核人：{{ currentUser.name }}</el-tag>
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
              @click="showAuditDialog(row)"
              v-if="isAssignee(row) && row.status === 'pending'"
            >审核</el-button>
            
            <el-button
              type="text"
              icon="el-icon-view"
              @click="showRejectReason(row)"
              v-if="row.status === 'rejected'"
            >查看驳回</el-button>
          </el-button-group>
        </template>
      </audit-task-table>

      <!-- 分页 -->
      <pagination v-show="processingQuery.total > 0" :total="processingQuery.total" :page="processingQuery.page"
        :limit="processingQuery.limit" @pagination="handlePaginationChange" />
    </el-card>

    <!-- 审核对话框 -->
    <el-dialog title="审核处理" :visible.sync="auditDialogVisible" width="60%">
      <div v-if="auditForm.taskDetail">
        <h3>提交内容</h3>
        <el-divider />
        <div v-for="(item, index) in auditForm.taskDetail.completedWorkItems" :key="index" class="work-item">
          <p><strong>条目 {{ index + 1 }}：</strong>{{ item.content }}</p>
        </div>
      </div>
      <el-form>
        <el-form-item label="审核结果" required>
          <el-radio-group v-model="auditForm.result">
            <el-radio label="approve">通过</el-radio>
            <el-radio label="reject">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="驳回原因" v-if="auditForm.result === 'reject'" required>
          <el-input v-model="auditForm.reason" type="textarea" :rows="3" placeholder="请输入详细驳回原因" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="auditDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAudit">提交</el-button>
      </div>
    </el-dialog>

    <!-- 驳回原因对话框 -->
    <el-dialog title="驳回详情" :visible.sync="rejectDialogVisible">
      <div class="reject-reason-content">
        <div v-if="auditForm.taskDetail">
          <div v-for="(item, index) in auditForm.taskDetail.completedWorkItems" :key="index" class="work-item">
            <p><strong>条目 {{ index + 1 }}：</strong>{{ item.content }}</p>
          </div>
        </div>
        <el-tag type="danger" style="margin-bottom: 15px;" v-if="auditForm.taskDetail">
          驳回时间：{{ auditForm.taskDetail.updateTime }}
        </el-tag>
        <p v-if="auditForm.taskDetail">{{ auditForm.taskDetail.reason || '无详细原因' }}</p>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getAuditTasks, releaseTask, submitAuditResult, getMonthlySummaryDetail } from '@/api/my/monthlySummary';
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
  methods: {
    async getList() {
      try {
        this.loading = true;
        const queryParams = {
          ...this.listQuery,
          ...this.processingQuery
        }
        const { data } = await getAuditTasks({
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