<template>
  <div class="app-container">
    <el-card>
      <!-- 头部操作区 -->
      <!-- <div class="filter-container">
        <el-input v-model="listQuery.search" placeholder="搜索季度/考核人" style="width: 200px;" clearable
          @keyup.enter.native="handleFilter" />
        <el-select v-model="listQuery.scoreRange" placeholder="得分范围" clearable style="width: 150px; margin-left: 10px;">
          <el-option label="优秀（28+）" value="28" />
          <el-option label="合格（25-27）" value="25" />
          <el-option label="待改进（<25）" value="24" />
        </el-select>
        <el-button type="primary" icon="el-icon-search" style="margin-left: 10px;" @click="handleFilter">
          搜索
        </el-button>
      </div> -->

      <!-- 当前季度提示 -->
      <!-- <div class="current-quarter-box">
        <div class="current-quarter-header">
          <span class="title">{{ currentYear }}年{{ currentQuarter }}季度考核</span>
          <div class="operation">
            <div class="deadline-tip">
              <i class="el-icon-time" />
              <span>评分开始时间：{{ currentDeadline }}</span>
            </div>
            <div class="deadline-tip">
              <i class="el-icon-time" />
              <span>评分截止时间：{{ currentDeadline }}</span>
            </div>
          </div>
        </div>
      </div> -->

      <!-- 评分记录表格 -->
      <el-table :data="filteredList" style="width: 100%; margin-top: 20px;" v-loading="loading" :empty-text="emptyText">
        <el-table-column prop="yearQuarter" label="考核季度" sortable>
          <template #default="{ row }">
            {{ formatQuarter(row.yearQuarter) }}
          </template>
        </el-table-column>

        <el-table-column label="得分" >
          <template #default="{ row }">
            <el-tag :type="getScoreType(row.core)">
              {{ row.core }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="考核人" prop="assessorName" />

        <!-- <el-table-column label="评分说明" prop="explanation" /> -->

        <el-table-column label="评分时间" width="180" prop="voteTime">

        </el-table-column>

        <el-table-column label="操作" fixed="right">
          <template #default="{ row }">
            <el-button type="text" icon="el-icon-view" @click="handleView(row)"
            > 查看详情 </el-button>
            <!-- <el-tooltip content="导出记录" placement="top">
              <el-button type="text" icon="el-icon-download" @click="handleExport(row)" />
            </el-tooltip> -->
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <pagination v-show="total > 0" :total="total" :page.sync="listQuery.page" :limit.sync="listQuery.limit"
        @pagination="getList" />
      <el-dialog title="评分详情" :visible.sync="detailDialogVisible" width="600px">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="考核季度">
            {{ currentDetail.yearQuarter | formatQuarter }}
          </el-descriptions-item>
          <el-descriptions-item label="得分">
            <el-tag :type="currentDetail.scoreType">{{ currentDetail.core }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="评分说明">
            <div class="explanation-content">
              {{ currentDetail.explanation || '无扣分说明' }}
            </div>
          </el-descriptions-item>
          <el-descriptions-item label="评分时间">
            {{ currentDetail.voteTime | parseTime }}
          </el-descriptions-item>
        </el-descriptions>
      </el-dialog>
    </el-card>

  </div>
</template>

<script>
import Pagination from '@/components/Pagination'
import { getMyScores } from '@/api/my/politicalPerformance'

export default {
  components: { Pagination },
  data() {
    return {
      loading: false,
      listQuery: {
        page: 1,
        limit: 10,
        search: '',
        scoreRange: ''
      },
      total: 0,
      scoreList: [],
      currentYear: new Date().getFullYear(),
      currentQuarter: Math.floor(new Date().getMonth() / 3) + 1,
      detailDialogVisible: false,
      currentDetail: {}
    }
  },
  computed: {
    filteredList() {
      return this.scoreList.filter(item => {
        const matchesSearch = item.yearQuarter.includes(this.listQuery.search) ||
          (item.assessorName || '').toLowerCase().includes(this.listQuery.search.toLowerCase())

        const matchesScore = this.listQuery.scoreRange ?
          this.checkScoreRange(item.core, this.listQuery.scoreRange) : true

        return matchesSearch && matchesScore
      })
    },
    currentDeadline() {
      const quarterEndMonth = this.currentQuarter * 3
      return `${this.currentYear}-${quarterEndMonth.toString().padStart(2, '0')}-05 23:59:59`
    },
    emptyText() {
      return this.loading ? '加载中...' : '暂无评分记录'
    }
  },
  methods: {
    // 修改查看方法
    handleView(row) {
      this.currentDetail = {
        ...row,
        scoreType: this.getScoreType(row.core)
      }
      this.detailDialogVisible = true
    },
    // 获取数据
    async getList() {
      this.loading = true
      try {

        const { data } = await getMyScores(this.listQuery)

        if (data && data.rows) {
          this.scoreList = data.rows.map(item => ({
            ...item,
            yearQuarter: item.yearQuarter,
            assessorName: item.assessorName || '系统自动评分'
          }))
          this.total = data.total || 0
        }
      } catch (error) {
        console.error('获取数据失败:', error)
        this.$message.error('数据加载失败')
      } finally {
        this.loading = false
      }
    },

    // 处理过滤
    handleFilter() {
      this.listQuery.page = 1
      this.getList()
    },

    // 得分类型判断
    getScoreType(score) {
      score = parseInt(score)
      if (score >= 28) return 'success'
      if (score >= 25) return 'warning'
      return 'danger'
    },

    // 时间格式化
    formatTime(timestamp) {
      // return this.$moment(timestamp).format('YYYY-MM-DD HH:mm')
    },

    // 季度格式化
    formatQuarter(quarter) {
      return quarter.replace(/(\d{4})Q(\d)/, '$1年第$2季度')
    },

    // 检查得分范围
    checkScoreRange(score, range) {
      const numScore = parseInt(score)
      switch (range) {
        case '28': return numScore >= 28
        case '25': return numScore >= 25 && numScore <= 27
        case '24': return numScore < 25
        default: return true
      }
    },



    // 导出记录
    handleExport(row) {
      // 实现导出逻辑
      console.log('导出记录:', row)
    }
  },
  mounted() {
    this.getList()
  }
}
</script>

<style lang="less" scoped>
.explanation-content {
  white-space: pre-wrap;
  line-height: 1.6;
  padding: 10px;
  background: #f8f9fa;
  border-radius: 4px;
}

.current-quarter-box {
  padding: 20px;
  background-color: #f8f9fa;
  border-radius: 4px;
  margin: 20px 0;

  .current-quarter-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .title {
      font-size: 16px;
      font-weight: 500;
      color: #303133;
    }

    .deadline-tip {
      font-size: 13px;
      color: #606266;

      i {
        margin-right: 5px;
      }
    }
  }
}

::v-deep .el-table {
  .el-tag {
    min-width: 50px;
    text-align: center;
  }

  .cell {
    white-space: pre-line;
  }
}

.filter-container {
  margin-bottom: 20px;
}
</style>
