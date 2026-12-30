<template>
  <div class="app-container">
    <el-card>
      <!-- 头部操作区 -->
      <!-- <div class="filter-container">
        <el-input v-model="listQuery.search" placeholder="搜索月份/审核人" style="width: 200px;" clearable
          @keyup.enter.native="handleFilter" />
        <el-select v-model="listQuery.status" placeholder="状态筛选" clearable style="width: 120px; margin-left: 10px;">
          <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-button type="primary" icon="el-icon-search" style="margin-left: 10px;" @click="handleFilter">
          搜索
        </el-button>
      </div> -->

      <!-- 当月报告入口 -->
      <div class="current-month-box">
        <div class="current-month-header">
          <span class="title">{{ currentYear }}年{{ currentMonth }}月小结</span>
          <div class="operation">
            <el-button type="primary" :icon="el-icon-edit" @click="handleCreate">
              新建报告
            </el-button>
            <!-- <div class="deadline-tip">
              <i class="el-icon-time" />
              <span>截止时间：{{ currentDeadline }}</span>
            </div> -->
          </div>
        </div>
        <!-- <div v-if="hasCurrentReport" class="current-status">
          <el-tag :type="statusMap[currentReport.status].type" effect="dark">
            {{ statusMap[currentReport.status].label }}
          </el-tag>
          <span v-if="currentReport.auditor" class="auditor-info">
            审核人：人事部 - {{ currentReport.auditor }}
          </span>
          <span class="update-time">
            最后更新：{{ formatTime(currentReport.updateTime) }}
          </span>
        </div> -->
      </div>

      <!-- 历史记录表格 -->
      <el-table :data="filteredList" style="width: 100%; margin-top: 20px;" v-loading="loading" :empty-text="emptyText">
        <el-table-column prop="month" label="月份" sortable>
          <template #default="{ row }">
            {{ formatMonth(row.month) }}
          </template>
        </el-table-column>

        <el-table-column label="状态">
          <template #default="{ row }">
            <status-indicator :status="row.status" />
          </template>
        </el-table-column>

        <el-table-column prop="auditor" label="审核人">
          <template #default="{ row }">
            <span>{{ row.auditor }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="updateTime" label="最后操作时间" sortable>
          <template #default="{ row }">
            {{ formatTime(row.updateTime) }}
          </template>
        </el-table-column>

        <el-table-column label="操作" align="center" class-name="small-padding fixed-width" fixed="right" width="240">
          <template #default="{ row }">
            <el-button
              size="mini"
              type="text"
              icon="el-icon-view"
              @click="handleView(row)"
            >查看</el-button>
          
            <el-button
              size="mini"
              type="text"
              icon="el-icon-edit"
              @click="handleEdit(row)"
              v-if="['draft', 'rejected'].includes(row.status)"
            >编辑</el-button>
          
            <el-button
              size="mini"
              type="text"
              icon="el-icon-upload"
              @click="handleExport(row)"
              v-if="['draft', 'rejected'].includes(row.status)"
            >提交</el-button>

            <el-button
              size="mini"
              type="text"
              icon="el-icon-delete"
              @click="recall(row)"
              v-if="['draft'].includes(row.status)"
            >删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <pagination v-show="total > 0" :total="total" :page.sync="listQuery.page" :limit.sync="listQuery.limit"
        @pagination="getList" />
    </el-card>
  </div>
</template>

<script>
import { getMonthlySummaryList, claimTask, deleteMonthlySummary} from '@/api/my/monthlySummary';
// 独立状态指示组件
const StatusIndicator = {
  props: ['status'],
  render(h) {
    const config = {
      draft: { icon: 'el-icon-edit-outline', color: '#E6A23C', text: '填报中' },
      pending: { icon: 'el-icon-loading', color: '#409EFF', text: '待审核' },
      rejected: { icon: 'el-icon-close', color: '#F56C6C', text: '已驳回' },
      approved: { icon: 'el-icon-success', color: '#67C23A', text: '已通过' }
    }
    const { icon, color, text } = config[this.status] || {}
    return h('div', { class: 'status-cell' }, [
      h('i', { class: icon, style: { color, marginRight: '5px' } }),
      h('span', { style: { color } }, text)
    ])
  }
}

export default {
  components: { StatusIndicator },

  data() {
    return {
      loading: false,
      listQuery: {
        page: 1,
        limit: 10,
        search: '',
        status: ''
      },
      total: 0,
      reportList: [], // 初始化为空数组
      statusOptions: [
        { value: 'draft', label: '填报中' },
        { value: 'pending', label: '待审核' },
        { value: 'rejected', label: '已驳回' },
        { value: 'approved', label: '已通过' }
      ],
      // editableStatus: ['draft', 'rejected'],
      editableStatus: ['draft'],
      currentYear: new Date().getFullYear(),
    }
  },

  computed: {
    currentMonth() {
      return (new Date().getMonth() + 1).toString().padStart(2, '0')
    },

    currentDeadline() {
      return `${this.currentYear}-${this.currentMonth}-05 23:59:59`
    },

    currentReport() {
      return this.reportList.find(
        item => item.month === `${this.currentYear}-${this.currentMonth}`
      )
    },

    filteredList() {
      return this.reportList
        .filter(item => {
          const matchesSearch = item.month.includes(this.listQuery.search) ||
            (item.auditor || '').includes(this.listQuery.search)
          const matchesStatus = this.listQuery.status ?
            item.status === this.listQuery.status : true
          return matchesSearch && matchesStatus
        })
        .sort((a, b) => new Date(b.updateTime) - new Date(a.updateTime))
    },
    // 确保计算属性正确定义
    hasCurrentReport() {
      return this.reportList.some(item =>
        (item.month === `${new Date().getFullYear()}-${this.currentMonth.toString().padStart(2, '0')}` && item.status != "rejected")
      ) || false
    },
    // 添加当前月份格式化计算属性
    formattedCurrentMonth() {
      return `${new Date().getFullYear()}-${(new Date().getMonth() + 1)
        .toString()
        .padStart(2, '0')}`
    },
    // hasCurrentReport() {
    //   return this.reportList.some(
    //     item => item.month === `${new Date().getFullYear()}-${this.currentMonth}`
    //   )
    // },
    emptyText() {
      return this.loading ? '加载中...' : '暂无历史记录'
    }
  },

  methods: {
    // 时间格式化
    formatTime(timeStr) {
      return timeStr
    },

    // 月份格式化
    formatMonth(monthStr) {
      return monthStr.replace(/(\d{4})-(\d{2})/, '$1年$2月')
    },

    // 获取数据
    async getList() {
      this.loading = true;
      try {
        const { data } = await getMonthlySummaryList(this.listQuery);
        if (data && data.rows && data.rows.length > 0) {
          // 假设返回的数据已经包含员工名字和部门名称
          this.reportList = data.rows.map(item => ({
            ...item,
            month: item.yearMonth,
            status: item.status,
            auditor: item.employeeName || '未分配',
            updateTime: item.updateTime || new Date().toISOString()
          }));
          this.total = data.total || 0;
        } else {
          this.reportList = [];
          this.total = 0;
        }
      } catch (error) {
        console.error(error);
        this.$message.error('数据加载失败');
      } finally {
        this.loading = false;
      }
    },

    // 提交审核
    async handleExport(task) {
      try {
        await this.$confirm('请确认提交？', '提示', {
          confirmButtonText: '确认',
          cancelButtonText: '取消',
          type: 'warning'
        });
        
        await claimTask(task.id);
        this.$message.success('提交成功');
        this.getList();
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error(error.message || '提交失败');
        }
      }
    },

    async recall(task) {
      try {
        await this.$confirm('请确认删除？', '提示', {
          confirmButtonText: '确认',
          cancelButtonText: '取消',
          type: 'warning'
        });
        
        await deleteMonthlySummary(task.id);
        this.$message.success('删除成功');
        this.getList();
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error(error.message || '删除失败');
        }
      }
    },

    // 过滤处理
    handleFilter() {
      this.listQuery.page = 1
      this.getList()
    },

    // 创建报告
    handleCreate() {
      this.$router.push('/monthly/create')
    },
    handleView(row) {
      this.$router.push(`/monthly/detail/${row.id}`)
    },
    handleEdit(row) {
      this.$router.push(`/monthly/edit/${row.id}`)
    }
  },

  mounted() {
    this.getList()
  }
}
</script>

<style lang="scss" scoped>
.current-month-box {
  padding: 20px;
  background-color: #f8f9fa;
  border-radius: 4px;
  margin-bottom: 20px;

  .current-month-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;

    .title {
      font-size: 18px;
      font-weight: 500;
      color: #303133;
    }

    .deadline-tip {
      margin-top: 8px;
      font-size: 12px;
      color: #606266;

      i {
        margin-right: 5px;
      }
    }
  }

  .current-status {
    display: flex;
    align-items: center;
    gap: 20px;

    .auditor-info {
      color: #606266;
      font-size: 14px;
    }

    .update-time {
      color: #909399;
      font-size: 13px;
    }
  }
}

.status-cell {
  display: flex;
  align-items: center;
  padding: 5px 0;
}

.no-auditor {
  color: #c0c4cc;
  font-style: italic;
}

::v-deep .el-table__empty-block {
  min-height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
