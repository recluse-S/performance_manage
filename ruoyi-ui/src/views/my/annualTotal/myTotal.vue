<template>
  <div class="app-container">
    <!-- 年度选择器 -->
    <div class="year-selector-container">
      <el-select v-model="selectedYear" placeholder="请选择年度" @change="handleYearChange" filterable>
        <el-option v-for="year in yearOptions" :key="year" :label="`${year}年`" :value="year" />
      </el-select>
    </div>

    <!-- 数据表格 -->
    <div>
      <el-table
        :data="tableData"
        style="width: 100%; margin-top: 20px;"
        v-loading="loading"
      >
        <el-table-column prop="userName" label="姓名" align="center" />
        <el-table-column prop="departmentName" label="所属部门" align="center" show-overflow-tooltip />
        <el-table-column prop="politicalScore" label="政治表现得分" align="center" show-overflow-tooltip sortable />
        <el-table-column
          prop="workloadScore"
          label="工作实绩得分"
          align="center"
          v-if="deptId === 217"
          show-overflow-tooltip
          sortable
        >
          <template #default="{ row }">
            {{ calculateWorkloadScore(row) }}
          </template>
        </el-table-column>
        <el-table-column prop="bonusPoints" label="加扣分项得分" align="center" show-overflow-tooltip sortable>
          <template #default="{row}">
            <span style="cursor: pointer; color: #409EFF;" @click="showBonusPointsDetail(row.employeeId)">
              {{ row.bonusPoints }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="democraticScore" label="民主测评得分" align="center" show-overflow-tooltip sortable />
        <el-table-column prop="totalScore" label="总分" align="center" show-overflow-tooltip sortable>
          <template #default="{row}">
            <span :class="{'positive-points': row.totalScore > 0, 'negative-points': row.totalScore < 0}">
              {{ row.totalScore }}
            </span>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 加扣分详情弹窗 -->
    <el-dialog
      title="加扣分详情"
      :visible.sync="bonusPointsDialogVisible"
      width="60%"
    >
      <el-table
        :data="bonusPointsDetailData"
        v-loading="bonusPointsLoading"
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
    </el-dialog>
  </div>
</template>

<script>
import { getMyselfYearlyAssessment } from '@/api/scores/quarterlyAssessment'
import { getAnnualSelfAdjustmentStatisticsList, verifyAnnualAdjustmentStatistics } from '@/api/scores/scoreAdjustment'
import {getInfo} from "@/api/login";

export default {
  name: "YearlyAssessment",
  data() {
    return {
      deptName: null,
      deptId: null,
      // 当前选择年度
      selectedYear: new Date().getFullYear(),
      // 所有年度选项（从2024年开始）
      yearOptions: [],
      // 搜索表单
      searchForm: {
        userName: '',
        departmentName: ''
      },
      // 表格数据
      tableData: [],
      // 加载状态
      loading: false,
      // 加扣分详情相关
      bonusPointsDialogVisible: false,
      bonusPointsDetailData: [],
      bonusPointsLoading: false,
      // 验证结果
      verifyResult: {
        goodList: [],
        badList: []
      }
    }
  },
  async created() {
    await this.initYearOptions();
    this.getList();
    this.getUserInfo();
  },
  methods: {
    getUserInfo() {
      getInfo().then(response => {
        this.deptId = response.user.dept.deptId
        this.deptName = response.user.dept.deptName
      })
    },

    calculateWorkloadScore(row) {
      const workloadScore = parseFloat(row.workloadScore) || 0;
      const quiltScore = parseFloat(row.quiltScore) || 0;
      const total = workloadScore + quiltScore;
      return total.toFixed(2);
    },
    // 初始化年度选项
    initYearOptions() {
      const currentYear = new Date().getFullYear()
      this.yearOptions = Array.from({length: currentYear - 2023}, (_, i) => 2024 + i)
    },

    // 获取列表数据
    async getList() {
      this.loading = true
      try {
        const params = {
          yearQuarter: this.selectedYear,
          userName: this.searchForm.userName,
          departmentName: this.searchForm.departmentName
        }

        const response = await getMyselfYearlyAssessment(params)
        this.tableData = response.rows || []
      } catch (error) {
        console.error('获取列表失败:', error)
        this.$message.error('获取列表失败')
      } finally {
        this.loading = false
      }
    },

    // 点击加扣分项得分时触发
    async showBonusPointsDetail(employeeId) {
      this.bonusPointsDialogVisible = true
      this.bonusPointsLoading = true
      try {
        // 获取加扣分详情
        const detailResponse = await getAnnualSelfAdjustmentStatisticsList(this.selectedYear, employeeId)
        if (detailResponse.code === 200) {
          this.bonusPointsDetailData = detailResponse.rows || []
        }

        // 获取校验结果
        const verifyResponse = await verifyAnnualAdjustmentStatistics(this.selectedYear, employeeId)
        this.verifyResult = {
          goodList: verifyResponse.goodList || [],
          badList: verifyResponse.badList || []
        }
      } catch (error) {
        console.error('加载详情失败:', error)
        this.$message.error('加载详情失败')
      } finally {
        this.bonusPointsLoading = false
      }
    },

    // 处理搜索
    handleSearch() {
      this.getList()
    },

    // 处理年度变更
    handleYearChange() {
      this.getList()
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

.search-container {
  margin-bottom: 20px;
}

.search-form {
  display: flex;
  align-items: center;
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
