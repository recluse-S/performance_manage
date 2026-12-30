<template>
  <div class="app-container">
    <!-- 批量新增按钮 -->
    <div class="operation-container">
      <div class="operation-layout">
        <!-- 季度选择器 —— 居左 -->
        <div class="quarter-selector-container">
          <div class="quarter-selector">
            <el-select
              v-model="selectedQuarter"
              placeholder="请选择季度"
              @change="handleQuarterChange"
              filterable
            >
              <el-option
                v-for="item in quarterOptions"
                :key="item"
                :label="formatQuarter(item)"
                :value="item"
              />
            </el-select>
          </div>
        </div>

        <!-- 两个按钮 —— 居右（批量新增 + 导出Excel） -->
        <div class="button-group">
          <el-button
            type="primary"
            icon="el-icon-download"
            @click="exportToExcel"
            :loading="exportLoading"
          >
            导出Excel
          </el-button>
        </div>
      </div>
    </div>

    <!-- 搜索表单 - 美化后的版本 -->
    <div class="search-container">
      <el-card class="search-card" shadow="never">
<!--        <div slot="header" class="search-header">-->
<!--          <i class="el-icon-search"></i>-->
<!--          <span>搜索筛选</span>-->
<!--        </div>-->
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-row :gutter="20">
            <el-col :xs="24" :sm="12" :md="8" :lg="6">
              <el-form-item>
                <el-row :gutter="8" align="middle">
                  <el-col :span="6">
                    <span class="form-label">姓名</span>
                  </el-col>
                  <el-col :span="18">
                    <el-input
                      v-model="searchForm.userName"
                      placeholder="请输入查询姓名"
                      clearable
                      prefix-icon="el-icon-user"
                    />
                  </el-col>
                </el-row>
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12" :md="8" :lg="6">
              <el-form-item>
                <el-row :gutter="8" align="middle">
                  <el-col :span="6">
                    <span class="form-label">部门名称</span>
                  </el-col>
                  <el-col :span="18">
                    <el-input
                      v-model="searchForm.departmentName"
                      placeholder="请输入部门名称"
                      clearable
                      prefix-icon="el-icon-office-building"
                    />
                  </el-col>
                </el-row>
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12" :md="8" :lg="6">
              <el-form-item>
                <el-row :gutter="8" align="middle">
                  <el-col :span="6">
                    <span class="form-label">人员身份</span>
                  </el-col>
                  <el-col :span="18">
                    <el-select
                      v-model="searchForm.identity"
                      placeholder="请选择人员身份"
                      clearable
                      filterable
                      :loading="identityLoading"
                    >
                      <el-option
                        v-for="item in identityOptions"
                        :key="item.value"
                        :label="item.label"
                        :value="item.value"
                      />
                    </el-select>
                  </el-col>
                </el-row>
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="24" :md="8" :lg="6">
              <el-form-item>
                <el-button type="primary" @click="handleSearch" icon="el-icon-search">
                  搜索
                </el-button>
                <el-button @click="handleReset" icon="el-icon-refresh">重置</el-button>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </el-card>
    </div>

    <!-- 数据表格 -->
    <div>
      <el-table
        :data="tableData"
        style="width: 100%; margin-top: 20px;"
        v-loading="loading"
        @sort-change="handleSortChange"
      >
        <el-table-column
          prop="user_name"
          label="姓名"
          align="center"
        />

        <el-table-column
          prop="department_name"
          label="所属部门"
          align="center"
          show-overflow-tooltip
        />

        <el-table-column
          prop="identity"
          label="人员身份"
          align="center"
          show-overflow-tooltip
        >
          <template #default="{row}">
            {{ getDictLabel(row.identity) }}
          </template>
        </el-table-column>

        <el-table-column
          prop="total_points"
          label="总分"
          align="center"
          sortable="custom">
          <template #default="{row}">
            <span :class="{'positive-points': row.total_points > 0, 'negative-points': row.total_points < 0}">
              {{ row.total_points }}
            </span>
          </template>
        </el-table-column>

        <el-table-column
          label="操作"
          align="center"
          fixed="right"
        >
          <template #default="{row}">
            <el-button
              type="text"
              icon="el-icon-view"
              @click="goToEditPage(row.employee_id, selectedQuarter)"
            > 查看 </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页器 -->
    <div class="pagination-container">
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="pagination.currentPage"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="pagination.pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="pagination.total"
      />
    </div>

    <!-- 详情弹窗 -->
    <el-dialog
      title="查看加扣分"
      :visible.sync="detailDialogVisible"
      width="80%"
      :max-height="'80vh'"
      class="detail-dialog"
      @close="resetDetailForm"
    >
      <div class="detail-content">
        <!-- 数据表格 -->
        <el-table
          :data="detailTableData"
          style="width: 100%"
          v-loading="detailLoading"
          element-loading-text="数据加载中"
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

        <!-- 空数据提示 -->
        <div v-if="!detailLoading && detailTableData.length === 0" class="empty-tip">
          <i class="el-icon-empty"></i>
          <p>暂无加扣分数据</p>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getQuarterOptions, getCurrentQuarter } from '@/utils/quarterUtils'
import { getAdjustment,
  getAdjustmentStatisticsList,
  batchInsertAdjustment,
  getAdjustmentDetail,
  getAdjustmentStatisticsListEXCEL,
  getUsers,
  getAdjustmentStatisticsDetail } from '@/api/scores/scoreAdjustment'
import Dict from '@/utils/dict/Dict'
import * as XLSX from 'xlsx'
import FileSaver from 'file-saver'

export default {
  name: "index",
  data() {
    return {
      // 当前选择季度
      selectedQuarter: null,
      // 所有季度集合
      quarterOptions: [],
      // 搜索表单
      searchForm: {
        userName: '',
        departmentName: '',
        identity: ''
      },
      // 人员身份字典
      identityOptions: [],
      identityLoading: false,
      // 表格数据
      tableData: [],
      // 加载状态
      loading: false,
      // 导出加载状态
      exportLoading: false,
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
      // 详情弹窗相关
      detailDialogVisible: false,
      detailEmployeeId: null,
      detailYearQuarter: '',
      detailTableData: [],
      detailLoading: false,
      // 批量新增相关数据
      batchDialogVisible: false,
      userOptions: [], // 所有用户选项
      userPointsData: [], // 用户分值分配数据
      adjustmentOptions: [], // 加扣分项父级选项
      batchChildOptions: [], // 加扣分项子级选项
      batchFormData: {
        yearQuarter: this.yearQuarter,
        parentId: '',
        itemCode: '',
        totalPoints: 0,
        pointsMode: 'equal', // equal-均分, custom-自定义
        selectedUsers: [],
        reason: '',
        evidenceUrl: null,
        level: '',
        category: ''
      },
      batchRules: {
        parentId: [
          { required: true, message: '请选择加扣分项', trigger: 'change' }
        ],
        itemCode: [
          { required: true, message: '请选择具体项', trigger: 'change' }
        ],
        selectedUsers: [
          { required: true, message: '请选择人员', trigger: 'change' }
        ],
        reason: [
          { required: true, message: '请输入原因说明', trigger: 'blur' }
        ],
        totalPoints: [
          { required: true, message: '请输入总分', trigger: 'blur' }
        ]
      },
      // 总分排序方向（ascending / descending / null）
      sortOrder: null,

    };
  },

  async created() {
    await this.initQuarterOptions();
    // 加载人员身份字典
    await this.loadIdentityDict();
    // 加载加扣分项数据
    this.loadAdjustments();
  },

  computed: {
    // 计算当前总分
    currentTotalPoints() {
      return this.userPointsData.reduce((sum, user) => sum + (user.points || 0), 0);
    },
    // 检查分值是否有效
    isPointsValid() {
      return Math.abs(this.currentTotalPoints - this.batchFormData.totalPoints) < 0.001;
    }
  },

  methods: {
    // 获取列表数据
    async getList() {
      this.loading = true;
      try {
        const params = {
          yearQuarter: this.selectedQuarter,
          userName: this.searchForm.userName,
          departmentName: this.searchForm.departmentName,
          identity: this.searchForm.identity,
          sortOrder: this.sortOrder,
          pageNum: this.pagination.currentPage,
          pageSize: this.pagination.pageSize
        };
        const response = await getAdjustmentStatisticsList(params);
        this.tableData = response.rows;
        this.pagination.total = response.total;
      } catch (error) {
        console.error('获取列表失败:', error);
        this.$message.error('获取列表失败');
      } finally {
        this.loading = false;
      }
    },

    // 加载人员身份字典
    async loadIdentityDict() {
      this.identityLoading = true;
      try {
        const dict = new Dict();
        await dict.init({ types: ['sys_user_identity'] });
        this.identityOptions = dict.type.sys_user_identity || [];
      } catch (error) {
        console.error('加载人员身份字典失败:', error);
      } finally {
        this.identityLoading = false;
      }
    },

    // 身份字典值转标签
    getDictLabel(value) {
      if (!value) return '';
      const item = this.identityOptions.find(opt => opt.value === String(value));
      return item ? item.label : value;
    },

    // 总分排序变化
    handleSortChange({ order }) {
      this.sortOrder = order;
      this.pagination.currentPage = 1;
      this.getList();
    },

    // 处理搜索
    handleSearch() {
      this.pagination.currentPage = 1; // 重置页码
      this.getList();
    },

    // 重置搜索表单
    handleReset() {
      this.searchForm = {
        userName: '',
        departmentName: '',
        identity: ''
      };
      this.sortOrder = null;
      this.pagination.currentPage = 1;
      this.getList();
    },

    // 显示批量新增对话框
    async showBatchAddDialog() {
      this.batchDialogVisible = true;
      this.batchFormData.yearQuarter = this.selectedQuarter; // 设置当前季度

      // 加载用户数据
      if (this.userOptions.length === 0) {
        await this.loadUserOptions();
      }

      // 加载加扣分项数据
      if (this.adjustmentOptions.length === 0) {
        await this.loadAdjustments();
      }
    },

    // 加载用户选项
    async loadUserOptions() {
      try {
        const response = await getUsers();
        this.userOptions = response.map(user => ({
          userId: user.userId,
          userName: user.userName,
          deptId: user.deptId,
          deptName: user.dept?.deptName || '未知部门'
        }));
      } catch (error) {
        console.error('加载用户数据失败:', error);
        this.$message.error('加载用户数据失败');
      }
    },

    // 加载父级选项
    async loadAdjustments() {
      try {
        const res = await getAdjustment();
        if (res.code === 200 && Array.isArray(res.data)) {
          this.adjustmentOptions = res.data;
        } else {
          this.$message.error(res.msg || '加载类别失败');
        }
      } catch (error) {
        console.error('加载类别失败:', error);
        this.$message.error('加载类别失败');
      }
    },

    // 处理父级选择变化
    async handleBatchParentChange(parentId) {
      this.batchChildOptions = [];
      this.batchFormData.itemCode = '';
      this.batchFormData.totalPoints = 0;
      this.batchFormData.level = '';

      if (parentId) {
        try {
          const res = await getAdjustmentDetail(parentId);
          if (res.code === 200 && Array.isArray(res.data)) {
            this.batchChildOptions = res.data.map(item => ({
              code: item.code,
              level: item.level,
              points: item.points,
              category: item.category
            }));
          }
        } catch (error) {
          console.error('加载具体项失败:', error);
          this.$message.error('加载具体项失败');
        }
      }
    },

    // 处理子级选择变化
    handleBatchChildChange(itemCode) {
      if (itemCode) {
        const selectedChild = this.batchChildOptions.find(child => child.code === itemCode);
        if (selectedChild) {
          this.batchFormData.totalPoints = selectedChild.points;
          this.batchFormData.level = selectedChild.level;
          this.batchFormData.category = selectedChild.category;
          this.updateUserPoints();
        }
      } else {
        this.batchFormData.totalPoints = 0;
        this.batchFormData.level = '';
        this.batchFormData.category = '';
      }
    },

    // 处理用户选择变化
    handleUserSelectionChange(selectedUserIds) {
      this.userPointsData = selectedUserIds.map(id => {
        const user = this.userOptions.find(u => u.userId === id);
        return {
          userId: id,
          userName: user.userName,
          deptName: user.deptName,
          points: 0
        };
      });
      this.updateUserPoints();
    },

    // 处理分值模式变化
    handlePointsModeChange() {
      this.updateUserPoints();
    },

    // 更新用户分值
    updateUserPoints() {
      if (this.batchFormData.pointsMode === 'equal' &&
        this.userPointsData.length > 0 &&
        this.batchFormData.totalPoints !== 0) {
        const equalPoints = this.batchFormData.totalPoints / this.userPointsData.length;
        this.userPointsData.forEach(user => {
          user.points = parseFloat(equalPoints.toFixed(3));
        });
      }
    },

    // 处理单个分值变化
    handlePointsChange(index) {
      if (this.batchFormData.pointsMode === 'equal') {
        // 均分模式下禁止单独修改
        this.updateUserPoints();
      }
    },

    // 提交批量表单
    async submitBatchForm() {
      this.$refs.batchForm.validate(async valid => {
        if (!valid) return;

        if (this.batchFormData.pointsMode === 'custom' && !this.isPointsValid) {
          this.$message.error('自定义分值总和必须等于总分');
          return;
        }

        try {
          const userInfo = this.$store.state.user;
          const departmentId = userInfo.deptId;

          // 构建批量新增数据
          const batchData = this.userPointsData.map(user => ({
            employeeId: user.userId,
            yearQuarter: this.batchFormData.yearQuarter,
            parentId: this.batchFormData.parentId,
            itemCode: this.batchFormData.itemCode,
            points: user.points,
            reason: this.batchFormData.reason,
            evidenceUrl: this.batchFormData.evidenceUrl,
            level: this.batchFormData.level,
            category: this.batchFormData.category,
            departmentId: departmentId
          }));

          // 调用批量新增接口
          const res = await batchInsertAdjustment(batchData);

          if (res.code === 200) {
            this.$message.success('批量新增成功');
            this.batchDialogVisible = false;
            this.$emit('success'); // 通知父组件刷新数据
          } else {
            this.$message.error(res.msg || '批量新增失败');
          }
        } catch (error) {
          console.error('批量新增失败:', error);
          this.$message.error('批量新增失败');
        }
      });
    },

    // 重置批量表单
    resetBatchForm() {
      this.$refs.batchForm.resetFields();
      this.batchFormData = {
        yearQuarter: this.yearQuarter,
        parentId: '',
        itemCode: '',
        totalPoints: 0,
        pointsMode: 'equal',
        selectedUsers: [],
        reason: '',
        evidenceUrl: null,
        level: '',
        category: ''
      };
      this.userPointsData = [];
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
      this.detailEmployeeId = employeeId;
      this.detailYearQuarter = yearQuarter;
      this.detailDialogVisible = true;
      this.loadDetailData();
    },

    // 详情弹窗 - 加载数据
    async loadDetailData() {
      this.detailLoading = true;
      try {
        const response = await getAdjustmentStatisticsDetail(this.detailYearQuarter, this.detailEmployeeId);
        if (response.code === 200) {
          this.detailTableData = response.rows || [];
        } else {
          this.$message.error(response.msg || '获取数据失败');
        }
      } catch (error) {
        console.error('加载数据失败:', error);
        this.$message.error('加载数据失败，请重试');
      } finally {
        this.detailLoading = false;
      }
    },

    // 详情弹窗 - 重置
    resetDetailForm() {
      this.detailTableData = [];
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

    // 新增：导出Excel功能（内容居中）
    async exportToExcel() {
      if (!this.selectedQuarter) {
        this.$message.warning('请先选择季度');
        return;
      }

      this.exportLoading = true;
      try {
        // 构建查询参数
        const params = {
          yearQuarter: this.selectedQuarter,
          pageNum: 1,
          pageSize: 999999 // 获取所有数据
        };

        // 调用API获取导出数据
        const response = await getAdjustmentStatisticsListEXCEL(params);

        if (response.rows && response.rows.length > 0) {
          // 转换数据格式为Excel需要的格式
          const excelData = this.transformDataForExcel(response.rows);

          // 创建工作簿
          const wb = XLSX.utils.book_new();

          // 表头
          const headers = ['科室', '负责人', '指标类别', '指标级别', '加扣分事项', '指标分值', '姓名', '分值', '季度'];

          // 构造数据行（每个单元格都是 { v: value, s: { alignment: { horizontal: 'center', vertical: 'center' } } } 格式）
          const dataRows = excelData.map(row =>
            row.map(value => ({
              v: value,
              s: {
                alignment: {
                  horizontal: 'center', // 水平居中
                  vertical: 'center'     // 垂直居中
                },
                // 可选：数字格式（比如保留2位小数）
                // t: typeof value === 'number' ? 'n' : 's'
              }
            }))
          );

          // 完整的工作表数据（第一行为表头，也要居中）
          const wsData = [
            headers.map(header => ({
              v: header,
              s: {
                alignment: {
                  horizontal: 'center',
                  vertical: 'center'
                },
                font: { bold: true } // 表头加粗（可选）
              }
            })),
            ...dataRows
          ];

          // 创建工作表
          const ws = XLSX.utils.aoa_to_sheet(wsData);

          // 设置列宽
          const colWidths = [
            { wch: 28 }, // 科室
            { wch: 12 }, // 负责人
            { wch: 20 }, // 指标类别
            { wch: 20 }, // 指标级别
            { wch: 20 }, // 加扣分事项
            { wch: 12 }, // 指标分值
            { wch: 12 }, // 姓名
            { wch: 12 }, // 分值
            { wch: 12 }  // 季度
          ];
          ws['!cols'] = colWidths;

          // 添加工作表到工作簿
          XLSX.utils.book_append_sheet(wb, ws, '加扣分统计');

          // 生成Excel文件
          const wbout = XLSX.write(wb, { bookType: 'xlsx', type: 'array' });
          const blob = new Blob([wbout], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' });

          // 下载文件
          const fileName = `加扣分统计_${this.selectedQuarter}_${this.formatDate(new Date())}.xlsx`;
          FileSaver.saveAs(blob, fileName);

          this.$message.success(`导出成功，共导出${response.rows.length}条数据`);
        } else {
          this.$message.info('没有数据可导出');
        }
      } catch (error) {
        console.error('导出Excel失败:', error);
        this.$message.error('导出Excel失败');
      } finally {
        this.exportLoading = false;
      }
    },

    // 转换数据格式为Excel需要的格式
    transformDataForExcel(data) {
      return data.map(item => [
        item.deptName || '',                  // 科室
        item.leader || '',                    // 负责人
        item.category || '',                  // 指标类别
        item.level || '',                     // 指标级别
        item.reason || '',                    // 加扣分事项
        item.points || 0,                     // 指标分值
        item.userName || '',                  // 姓名
        item.score || 0,                      // 实际得分
        item.yearQuarter || ''                // 季度
      ]);
    }
  }
}
</script>

<style scoped>
.app-container {
  padding: 20px;
}

/* 操作搜索模块美化样式 */
.operation-container {
  margin-bottom: 20px;
}

.operation-container .el-button {
  height: 36px;
}

.operation-layout {
  display: flex;
  justify-content: space-between; /* 左右两端对齐 */
  align-items: center;           /* 垂直居中 */
  width: 100%;
}

.button-group {
  display: flex;
  gap: 12px; /* 两个按钮之间的间距 */
  flex: 0 0 auto; /* 不伸缩 */
}

.search-container {
  margin-bottom: 20px;
}

.search-card {
  border: 1px solid #ebeef5;
  border-radius: 8px;
}

.search-header i {
  color: #409eff;
}

.search-form {
  margin: 0;
  padding: 20px 0 0 0;
}

.search-form .el-form-item {
  margin-bottom: 18px;
}

.search-form .el-input,
.search-form .el-select {
  width: 100%;
}

.search-form .el-button {
  height: 36px;
  border-radius: 4px;
}

.search-form .el-button--primary {
  background-color: #409eff;
  border-color: #409eff;
}

.search-form .el-button--primary:hover {
  background-color: #66b1ff;
  border-color: #66b1ff;
}

.search-form .el-button:last-child {
  background-color: #f5f7fa;
  border-color: #dcdfe6;
  color: #606266;
}

.search-form .el-button:last-child:hover {
  background-color: #ecf5ff;
  border-color: #b3d8ff;
  color: #409eff;
}

/* 原有样式保持不变 */
.positive-points {
  color: #67c23a;
  font-weight: bold;
}

.negative-points {
  color: #f56c6c;
  font-weight: bold;
}

.quarter-selector-container {
  /* margin-bottom: 20px; */
  display: flex;
  flex: 0 0 auto; /* 不伸缩，保持自然宽度 */
}

.quarter-selector {
  display: flex;
  justify-content: flex-start;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.positive-points {
  color: #67C23A;
  font-weight: bold;
}

.negative-points {
  color: #F56C6C;
  font-weight: bold;
}

/* 详情弹窗样式 */
.detail-dialog {
  .el-dialog__body {
    padding: 15px;
    max-height: 60vh;
    overflow: hidden;
  }
}

.detail-content {
  max-height: 55vh;
  overflow-y: auto;
  padding-right: 5px;

  /* 自定义滚动条样式 */
  &::-webkit-scrollbar {
    width: 6px;
    height: 6px;
  }

  &::-webkit-scrollbar-track {
    background: #f1f1f1;
    border-radius: 3px;
  }

  &::-webkit-scrollbar-thumb {
    background: #c1c1c1;
    border-radius: 3px;

    &:hover {
      background: #a8a8a8;
    }
  }
}

.empty-tip {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  color: #909399;

  .el-icon-empty {
    font-size: 48px;
    margin-bottom: 16px;
  }

  p {
    margin: 0;
    font-size: 14px;
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .operation-container {
    flex-direction: column;
    align-items: stretch;
  }

  .operation-container .el-button {
    width: 100%;
    margin-bottom: 8px;
  }

  .search-form .el-col {
    margin-bottom: 12px;
  }
}
</style>
