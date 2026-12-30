<template>
  <div class="app-container">
    <!-- 年度选择器 -->
    <div class="year-selector-container">
      <el-select v-model="selectedYear" placeholder="请选择年度" @change="handleYearChange" filterable>
        <el-option v-for="year in yearOptions" :key="year" :label="`${year}年`" :value="year" />
      </el-select>
    </div>

    <!-- 数据表格 -->
    <el-table
      :data="tableData"
      style="width: 100%"
      v-loading="loading"
      element-loading-text="数据加载中"
    >
      <el-table-column prop="userName" label="姓名" align="center" />
      <el-table-column prop="yearQuarter" label="考核年度" align="center" />
      <el-table-column prop="deptName" label="归口科室" align="center" />
      <el-table-column prop="category" label="类别" align="center" />
      <el-table-column prop="level" label="级别" align="center" />
      <el-table-column prop="points" label="分值" align="center">
        <template #default="{row}">
          <span :class="{'positive-points': row.points > 0, 'negative-points': row.points < 0}">
            {{ row.points }}
          </span>
        </template>
      </el-table-column>

      <el-table-column label="操作" width="180" fixed="right" align="center">
        <template #default="{row}">
          <el-button
            type="text"
            icon="el-icon-view"
            @click="toDetail(row)"
          >详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 评价结果部分 -->
    <div class="verify-result-container">
      <el-card class="result-card positive-card" shadow="hover">
        <div slot="header" class="card-header">
          <i class="el-icon-success"></i>
          <span>正向评价</span>
        </div>
        <div class="card-content">
          <el-tag 
            v-for="(item, index) in verifyResult.goodList" 
            :key="'good'+index"
            type="success"
            class="result-tag"
          >
            {{ item }}
          </el-tag>
          <div v-if="verifyResult.goodList.length === 0" class="empty-tip">
            <i class="el-icon-info"></i>
            <span>暂无正向评价</span>
          </div>
        </div>
      </el-card>
    
      <el-card class="result-card negative-card" shadow="hover">
        <div slot="header" class="card-header">
          <i class="el-icon-warning"></i>
          <span>反向评价</span>
        </div>
        <div class="card-content">
          <el-tag 
            v-for="(item, index) in verifyResult.badList" 
            :key="'bad'+index"
            type="danger"
            class="result-tag"
          >
            {{ item }}
          </el-tag>
          <div v-if="verifyResult.badList.length === 0" class="empty-tip">
            <i class="el-icon-info"></i>
            <span>暂无反向评价</span>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script>
import { getMyselfAnnualAdjustmentStatisticsList, verifyAnnualMyselfAdjustmentStatistics } from '@/api/scores/scoreAdjustment'

export default {
  name: "ScoreAssessment",
  data() {
    return {
      // 当前选择年度
      selectedYear: new Date().getFullYear(),
      // 所有年度选项（从2024年开始）
      yearOptions: [],
      // 表格数据
      tableData: [],
      // 加载状态
      loading: false,
      // 验证结果
      verifyResult: {
        goodList: [],
        badList: []
      }
    }
  },
  async created() {
    await this.initYearOptions()
    await this.loadDataList()
  },
  methods: {
    // 初始化年度选项
    initYearOptions() {
      const currentYear = new Date().getFullYear()
      this.yearOptions = Array.from({length: currentYear - 2023}, (_, i) => 2024 + i)
    },

    // 加载数据列表
    async loadDataList() {
      this.loading = true
      try {
        const response = await getMyselfAnnualAdjustmentStatisticsList(this.selectedYear)
        if (response.code === 200) {
          this.tableData = response.rows || []
        } else {
          this.$message.error(response.msg || '获取数据失败')
        }

        // 获取验证结果
        const verifyResponse = await verifyAnnualMyselfAdjustmentStatistics(this.selectedYear)
        this.verifyResult = {
          goodList: verifyResponse.goodList || [],
          badList: verifyResponse.badList || []
        }
      } catch (error) {
        console.error('加载数据失败:', error)
        this.$message.error('加载数据失败，请重试')
      } finally {
        this.loading = false
      }
    },

    // 处理年度变更
    handleYearChange() {
      this.loadDataList()
    },

    // 跳转到详情页
    toDetail(row) {
      this.$router.push({
        path: '/scores/adjustDetail',
        query: { id: row.id }
      })
    }
  }
}
</script>

<style scoped>
.app-container {
  padding: 20px;
}

.year-selector-container {
  margin-bottom: 20px;
}

.positive-points {
  color: #67C23A;
  font-weight: bold;
}

.negative-points {
  color: #F56C6C;
  font-weight: bold;
}

/* 评价相关 */
.verify-result-container {
  margin-top: 40px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.result-card {
  margin-bottom: 15px;
}

.positive-card {
  border-left: 4px solid #67C23A;
}

.negative-card {
  border-left: 4px solid #F56C6C;
}

.card-header {
  display: flex;
  align-items: center;
  font-weight: bold;
}

.card-header i {
  margin-right: 10px;
  font-size: 18px;
}

.card-content {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  min-height: 60px;
}

.result-tag {
  margin-right: 10px;
  margin-bottom: 10px;
  font-size: 14px;
  padding: 0 10px;
  height: 32px;
  line-height: 32px;
}

.empty-tip {
  color: #909399;
  display: flex;
  align-items: center;
  width: 100%;
  justify-content: center;
}

.empty-tip i {
  margin-right: 5px;
}
</style>