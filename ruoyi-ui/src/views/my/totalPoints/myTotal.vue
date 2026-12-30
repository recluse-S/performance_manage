<template>
  <div class="app-container">
    <!-- 季度选择器和评分控制信息 -->
    <div class="quarter-selector-container">
      <div class="quarter-selector">
        <el-select v-model="selectedQuarter" placeholder="请选择季度" @change="handleQuarterChange" filterable>
          <el-option v-for="item in quarterOptions" :key="item" :label="formatQuarter(item)" :value="item" />
        </el-select>
      </div>
    </div>

    <!-- 数据表格 -->
    <div>
      <el-table
        :data="tableData"
        style="width: 100%; margin-top: 20px;"
        v-loading="loading"
      >
        <el-table-column
          prop="userName"
          label="姓名"
          align="center"
        />
        <el-table-column
          prop="departmentName"
          label="所属部门"
          align="center"
          show-overflow-tooltip
        />
        <el-table-column
          prop="politicalScore"
          label="政治表现得分"
          align="center"
          show-overflow-tooltip
        />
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
        <!-- <el-table-column
          prop="workloadScore"
          label="工作实绩得分"
          align="center"
          show-overflow-tooltip
        />
        <el-table-column
          prop="quiltScore"
          label="工作质效得分"
          align="center"
          show-overflow-tooltip
        /> -->
        <el-table-column
          prop="bonusPoints"
          label="加扣分项得分"
          align="center"
          show-overflow-tooltip
        >
          <template #default="{row}">
            <span
              style="cursor: pointer; color: #409EFF;"
              @click="showBonusPointsDetail(row.employeeId)"
            >
              {{ row.bonusPoints }}
            </span>
          </template>
        </el-table-column>
        <el-table-column
          prop="democraticScore"
          label="民主测评得分"
          align="center"
          show-overflow-tooltip
        />
        <el-table-column
          prop="totalScore"
          label="总分"
          align="center"
          >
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
        <el-table-column prop="yearQuarter" label="考核季度" align="center" />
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
import { getQuarterOptions, getCurrentQuarter } from '@/utils/quarterUtils'
import { getMyselfQuarterlyAssessment } from '@/api/scores/quarterlyAssessment'
import { getSelfAdjustmentStatisticsList, verifyAdjustmentStatistics } from '@/api/scores/scoreAdjustment'
import {getInfo} from "@/api/login";

export default {
  name: "index",
  data() {
    return {
      deptName: null,
      deptId: null,
      // 当前选择季度
      selectedQuarter: null,
      // 所有季度集合
      quarterOptions: [],
      // 搜索表单
      searchForm: {
        userName: '',
        departmentName: ''
      },
      // 表格数据
      tableData: [],
      // 加载状态
      loading: false,
      // 分页信息
      pagination: {
        currentPage: 1,
        pageSize: 10,
        total: 0
      },
      // 是否可以评分
      canScore: false,
      // 评分开始和结束日期
      scoringStartDate: '',
      scoringEndDate: '',
      // 是否处于评分期
      isScoringPeriod: false,
      bonusPointsDialogVisible: false, // 控制弹窗显示
      bonusPointsDetailData: [],       // 加扣分详情数据
      bonusPointsLoading: false,       // 弹窗表格加载状态
      verifyDialogVisible: false,
      verifyResult: {
        goodList: [],
        badList: []
      }
    };
  },

  async created() {
    await this.initQuarterOptions();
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
    // 获取列表数据
    async getList() {
      this.loading = true;
      try {
        const params = {
          yearQuarter: this.selectedQuarter
        };
        const response = await getMyselfQuarterlyAssessment(params);
        this.tableData = response.rows;
      } catch (error) {
        console.error('获取列表失败:', error);
        this.$message.error('获取列表失败');
      } finally {
        this.loading = false;
      }
    },

    // 点击加扣分项得分时触发
    async showBonusPointsDetail(employeeId) {
      this.bonusPointsDialogVisible = true;
      this.bonusPointsLoading = true;
      try {
        // 获取加扣分详情
        const detailResponse = await getSelfAdjustmentStatisticsList(this.selectedQuarter, employeeId);
        if (detailResponse.code === 200) {
          this.bonusPointsDetailData = detailResponse.rows || [];
        }

        // 获取校验结果
        const verifyResponse = await verifyAdjustmentStatistics(this.selectedQuarter, employeeId);
        console.log(verifyResponse)
          this.verifyResult = {
            goodList: verifyResponse.goodList || [],
            badList: verifyResponse.badList || []
          };
          // 确保数据更新后再显示评价结果
          this.$nextTick(() => {
            this.verifyDialogVisible = true;
          });
      } catch (error) {
        console.error('加载详情失败:', error);
        this.$message.error('加载详情失败');
      } finally {
        this.bonusPointsLoading = false;
      }
    },

    // 处理搜索
    handleSearch() {
      this.pagination.currentPage = 1; // 重置页码
      this.getList();
    },

    // 处理分页大小变化
    handleSizeChange(val) {
      this.pagination.pageSize = val;
      this.getList();
    },

    // 处理当前页变化
    handleCurrentChange(val) {
      this.pagination.currentPage = val;
      this.getList();
    },

    goToEditPage(employeeId, yearQuarter) {
      this.$router.push({ path:'/scores/index',
         query:{ employeeId: employeeId, yearQuarter: yearQuarter} });
    },

    //  *************************
    //  季度选择器相关方法
    //  *************************
    //  **********
    //  *****
    //  ***
    // 初始化季度选项
    async initQuarterOptions() {
      this.quarterOptions = await getQuarterOptions();
      this.selectedQuarter = await getCurrentQuarter();
      this.checkScoringPeriod();
      this.getList();
    },

    // 修改后的季度变更处理方法
    async handleQuarterChange() {
      this.checkScoringPeriod();
      this.pagination.currentPage = 1; // 重置页码
      await this.getList(); // 直接刷新数据
    },

    // 格式化季度显示
    formatQuarter(q) {
      const [year, quarter] = q.split('Q');
      return `${year}年第${quarter}季度`;
    },

    // 检查季度是否禁用
    isQuarterDisabled(quarter) {
      const currentQuarter = getCurrentQuarter();
      return quarter !== currentQuarter && this.isScoringPeriod;
    },

    checkScoringPeriod() {
      const today = new Date();
      today.setHours(0, 0, 0, 0);
      // 获取当前季度的开始和结束日期
      const currentQuarterStart = this.getQuarterStart(today);
      // 获取上一个季度的开始和结束日期
      const prevQuarterStart = new Date(currentQuarterStart);
      prevQuarterStart.setMonth(prevQuarterStart.getMonth() - 3);
      const prevQuarterEnd = new Date(prevQuarterStart);
      prevQuarterEnd.setMonth(prevQuarterStart.getMonth() + 3);
      prevQuarterEnd.setDate(0);
      // 计算评分开始日期（上一个季度结束后的下一个工作日）
      let scoringStart = new Date(prevQuarterEnd);
      scoringStart.setDate(prevQuarterEnd.getDate() + 1);
      // 调整到下一个工作日
      while (scoringStart.getDay() === 0 || scoringStart.getDay() === 6) {
        scoringStart.setDate(scoringStart.getDate() + 1);
      }
      // 计算评分结束日期（评分开始日期后的第2个工作日）
      let scoringEnd = new Date(scoringStart);
      scoringEnd.setDate(scoringStart.getDate() + 2);
      // 调整到下一个工作日
      while (scoringEnd.getDay() === 0 || scoringEnd.getDay() === 6) {
        scoringEnd.setDate(scoringEnd.getDate() + 1);
      }
      console.log('评分结束日期:', this.formatDate(scoringEnd));
      this.scoringStartDate = this.formatDate(scoringStart);
      this.scoringEndDate = this.formatDate(scoringEnd);
      // 检查当前切换的季度是否是上一个季度
      const currentYear = today.getFullYear();
      const currentQuarterNum = Math.floor((today.getMonth() / 3) + 1);
      const currentQuarter = `${currentYear}Q${currentQuarterNum}`;
      console.log('Current Quarter:', currentQuarter); // 打印当前季度
      const prevYear = prevQuarterStart.getFullYear();
      const prevQuarterNum = Math.floor((prevQuarterStart.getMonth() / 3) + 1);
      const prevQuarter = `${prevYear}Q${prevQuarterNum}`;
      // 判断是否处于评分期
      const todayStr = this.formatDate(today);
      const isDateInRange = todayStr >= this.scoringStartDate && todayStr <= this.scoringEndDate;
      const isPreviousQuarter = this.selectedQuarter === prevQuarter;
      this.isScoringPeriod = isDateInRange && isPreviousQuarter;
      this.canScore = this.isScoringPeriod;
    },

    // 获取当前日期所在的季度开始日期
    getQuarterStart(date) {
      const year = date.getFullYear();
      const month = date.getMonth();
      const quarter = Math.floor(month / 3);
      return new Date(year, quarter * 3, 1);
    },

    // 获取当前日期所在的季度结束日期
    getQuarterEnd(date) {
      const year = date.getFullYear();
      const month = date.getMonth();
      const quarter = Math.floor(month / 3);
      const endMonth = quarter * 3 + 2;
      const endMonthDate = new Date(year, endMonth + 1, 0);
      return endMonthDate;
    },

    // 格式化日期为字符串
    formatDate(date) {
      const year = date.getFullYear();
      const month = (date.getMonth() + 1).toString().padStart(2, '0');
      const day = date.getDate().toString().padStart(2, '0');
      return `${year}-${month}-${day}`;
    },

    // 获取下一季度
    getNextQuarter() {
      const [year, quarter] = this.selectedQuarter.split('Q');
      let nextQuarter = parseInt(quarter) + 1;
      let nextYear = year;
      if (nextQuarter > 4) {
        nextQuarter = 1;
        nextYear = parseInt(year) + 1;
      }
      return `${nextYear}Q${nextQuarter}`;
    },
  }
}
</script>

<style scoped>
.app-container {
  padding: 20px;
}

.quarter-selector-container {
  margin-bottom: 20px;
}

.search-container {
  margin-bottom: 20px;
}

.search-form {
  display: flex;
  align-items: center;
}

.table-container {
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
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
