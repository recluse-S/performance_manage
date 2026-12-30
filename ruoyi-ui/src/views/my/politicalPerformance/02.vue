<template>
  <div class="app-container">
    <!-- 季度选择器和评分控制信息 -->
    <div class="quarter-selector-container">
      <div class="quarter-selector">
        <el-select
          v-model="selectedQuarter"
          placeholder="请选择季度"
          @change="handleQuarterChange"
          filterable
          style="width: 200px;"
        >
          <el-option
            v-for="item in quarterOptions"
            :key="item"
            :label="formatQuarter(item)"
            :value="item"
          />
        </el-select>
      </div>
      <div class="export-button">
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

    <el-row :gutter="20">
      <splitpanes :horizontal="this.$store.getters.device === 'mobile'" class="default-theme">
        <!--用户数据-->
        <pane size="84">
          <el-col>
            <el-card shadow="hover" class="search-card">
              <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch"
                label-width="68px" class="search-form">
                <el-form-item label="用户名称" prop="userName">
                  <el-input v-model="queryParams.userName" placeholder="请输入用户名称" clearable style="width: 240px"
                    @keyup.enter.native="handleQuery" />
                </el-form-item>
<!--                <el-form-item label="手机号码" prop="phonenumber">-->
<!--                  <el-input v-model="queryParams.phonenumber" placeholder="请输入手机号码" clearable style="width: 240px"-->
<!--                    @keyup.enter.native="handleQuery" />-->
<!--                </el-form-item>-->
                <el-form-item label="部门" prop="deptName">
                  <el-input v-model="queryParams.deptName" placeholder="请输入部门" clearable style="width: 240px"
                    @keyup.enter.native="handleQuery" />
                </el-form-item>
                <el-form-item class="search-buttons">
                  <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
                  <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
                </el-form-item>
              </el-form>
            </el-card>

            <el-card shadow="hover" class="table-card">
              <el-table v-loading="loading" :data="userList" @selection-change="handleSelectionChange" style="width: 100%">
                <el-table-column type="selection" width="55" align="center" />
                <el-table-column label="用户编号" align="center" key="userId" prop="userId" v-if="columns[0].visible" />
                <el-table-column label="姓名" align="center" key="userName" prop="userName" v-if="columns[1].visible"
                  :show-overflow-tooltip="true" />
                <el-table-column label="部门" align="center" key="deptName" prop="deptName" v-if="columns[3].visible"
                  :show-overflow-tooltip="true" />
                <el-table-column label="手机号码" align="center" key="phonenumber" prop="phonenumber"
                  v-if="columns[4].visible" width="120" />
                <el-table-column label="评分" align="center" key="core" prop="core" v-if="columns[5].visible">
                  <template slot-scope="scope">
                    <span v-if="!scope.row.core" class="no-score">未评分</span>
                    <span v-else class="score">{{ scope.row.core }}分</span>
                  </template>
                </el-table-column>
                <el-table-column label="评分状态" align="center" key="quarterStatus" v-if="columns[6].visible">
                  <template slot-scope="scope">
                    <el-tag v-if="scope.row.quarterStatus === 'current'" type="success" size="small">当前季度</el-tag>
                    <el-tag v-else type="info" size="small">历史季度</el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" align="center" width="180" class-name="small-padding fixed-width">
                  <template slot-scope="scope">
                    <el-button
                      v-if="canScore && !scope.row.assessId"
                      type="primary"
                      size="small"
                      @click="openAssessDialog(scope.row)"
                      plain
                    >
                      打分
                    </el-button>
                    <el-button
                      v-else-if="canScore && scope.row.assessId"
                      type="warning"
                      size="small"
                      @click="openReAssessDialog(scope.row)"
                      plain
                    >
                      重新评分
                    </el-button>
                    <el-tooltip v-else-if="scope.row.assessId" content="已评分" placement="top">
                      <el-button type="info" size="small" disabled plain>
                        已评分
                      </el-button>
                    </el-tooltip>
                    <el-tooltip v-else content="当前季度不可评分" placement="top">
                      <el-button type="info" size="small" disabled plain>
                        不可评分
                      </el-button>
                    </el-tooltip>
                  </template>
                </el-table-column>
              </el-table>

              <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum"
                :limit.sync="queryParams.pageSize" @pagination="getList" />
            </el-card>
          </el-col>
        </pane>
      </splitpanes>
    </el-row>

    <!-- 评分对话框 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="500px" class="assess-dialog">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="用户名称" prop="userName">
          <el-input v-model="form.userName" disabled />
        </el-form-item>
        <el-form-item label="基础分" prop="baseScore">
          <el-input-number :value="30" disabled /> 分
        </el-form-item>
        <el-form-item label="政治素质" prop="politicalScore">
          <el-input-number v-model="form.politicalScore" :min="0" :max="10" controls-position="right" />
        </el-form-item>
        <el-form-item label="职业道德" prop="moralScore">
          <el-input-number v-model="form.moralScore" :min="0" :max="10" controls-position="right" />
        </el-form-item>
        <el-form-item label="工作作风" prop="workStyleScore">
          <el-input-number v-model="form.workStyleScore" :min="0" :max="5" controls-position="right" />
        </el-form-item>
        <el-form-item label="廉洁自律" prop="integrityScore">
          <el-input-number v-model="form.integrityScore" :min="0" :max="5" controls-position="right" />
        </el-form-item>
        <el-form-item label="扣分说明" prop="explanation">
          <el-input v-model="form.explanation" type="textarea" :rows="4" placeholder="请输入扣分原因（如有扣分必须填写说明）" />
        </el-form-item>
        <el-form-item label="实际得分" prop="core">
          <el-input-number v-model="form.core" :min="0" :max="30" controls-position="right" disabled /> 分
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAssess" :disabled="!canScore">提交</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>

import { Splitpanes, Pane } from "splitpanes";
import { submitAssess, updateAssess, listUser, getPoliticalScoreListEXCEL } from '@/api/my/politicalPerformance'
import { getQuarterOptions, getCurrentQuarter } from '@/utils/quarterUtils'
import * as XLSX from 'xlsx'
import FileSaver from 'file-saver'

export default {
  name: "User",
  components: { Splitpanes, Pane },
  data() {
    return {
      selectedQuarter: null,
      quarterOptions: [],
      dialogVisible: false,
      dialogTitle: '政治表现评分',
      form: {
        id: null,
        userId: null,
        userName: '',
        politicalScore: 10,
        moralScore: 10,
        workStyleScore: 5,
        integrityScore: 5,
        explanation: '',
        core: 30
      },
      rules: {
        explanation: [
          {
            validator: (rule, value, callback) => {
              if (this.form.core < 30 && !value?.trim()) {
                callback(new Error('存在扣分时必须填写说明'))
              } else {
                callback()
              }
            },
            trigger: 'blur'
          }
        ],
        politicalScore: [
          { required: true, message: '请输入政治素质得分', trigger: 'blur' }
        ],
        moralScore: [
          { required: true, message: '请输入职业道德得分', trigger: 'blur' }
        ],
        workStyleScore: [
          { required: true, message: '请输入工作作风得分', trigger: 'blur' }
        ],
        integrityScore: [
          { required: true, message: '请输入廉洁自律得分', trigger: 'blur' }
        ]
      },
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        userName: undefined,
        phonenumber: undefined,
        status: undefined,
        deptId: undefined,
        deptName: undefined
      },
      loading: true,
      ids: [],
      single: true,
      multiple: true,
      showSearch: true,
      total: 0,
      userList: null,
      columns: [
        { key: 0, label: `用户编号`, visible: true },
        { key: 1, label: `用户名称`, visible: true },
        { key: 2, label: `用户昵称`, visible: true },
        { key: 3, label: `部门`, visible: true },
        { key: 4, label: `手机号码`, visible: false },
        { key: 5, label: `评分`, visible: true },
        { key: 6, label: `评分状态`, visible: true }
      ],
      canScore: false
    };
  },
  watch: {
    'form.politicalScore'(newValue) {
      this.calculateTotalScore();
    },
    'form.moralScore'(newValue) {
      this.calculateTotalScore();
    },
    'form.workStyleScore'(newValue) {
      this.calculateTotalScore();
    },
    'form.integrityScore'(newValue) {
      this.calculateTotalScore();
    }
  },
  async created() {
    await this.initQuarterOptions();
    this.getList();
  },
  methods: {
    calculateTotalScore() {
      this.form.core = this.form.politicalScore + this.form.moralScore + this.form.workStyleScore + this.form.integrityScore;
    },

    async initQuarterOptions() {
      this.quarterOptions = await getQuarterOptions();
      this.selectedQuarter = getCurrentQuarter();
      this.checkScoringPeriod();
    },

    getLastQuarter() {
      const current = getCurrentQuarter(); // 格式：2024Q2
      let [year, quarter] = current.split('Q');
      year = parseInt(year);
      quarter = parseInt(quarter);

      if (quarter === 1) {
        return `${year - 1}Q4`;
      } else {
        return `${year}Q${quarter - 1}`;
      }
    },

    formatQuarter(q) {
      const [year, quarter] = q.split('Q');
      return `${year}年第${quarter}季度`;
    },

    isQuarterDisabled(quarter) {
      return false;
    },

    async handleQuarterChange() {
      this.checkScoringPeriod();
      this.getList();
    },

    checkScoringPeriod() {
      const lastQuarter = this.getLastQuarter();
      this.canScore = this.selectedQuarter === lastQuarter;
    },

    getQuarterStart(date) {
      const year = date.getFullYear();
      const month = date.getMonth();
      const quarter = Math.floor(month / 3);
      return new Date(year, quarter * 3, 1);
    },

    getQuarterEnd(date) {
      const year = date.getFullYear();
      const month = date.getMonth();
      const quarter = Math.floor(month / 3);
      const endMonth = quarter * 3 + 2;
      const endMonthDate = new Date(year, endMonth + 1, 0);
      return endMonthDate;
    },

    formatDate(date) {
      const year = date.getFullYear();
      const month = (date.getMonth() + 1).toString().padStart(2, '0');
      const day = date.getDate().toString().padStart(2, '0');
      return `${year}-${month}-${day}`;
    },

    openAssessDialog(user) {
      this.dialogTitle = '政治表现评分';
      this.form = {
        id: null,
        userId: user.userId,
        userName: user.userName,
        politicalScore: 10,
        moralScore: 10,
        workStyleScore: 5,
        integrityScore: 5,
        explanation: '',
        core: 30
      };

      this.dialogVisible = true;
      this.$nextTick(() => {
        this.$refs.formRef.clearValidate();
      });
    },

    openReAssessDialog(user) {
      this.dialogTitle = '重新评分';
      this.form = {
        id: user.id,
        userId: user.userId,
        userName: user.userName,
        politicalScore: 10,
        moralScore: 10,
        workStyleScore: 5,
        integrityScore: 5,
        explanation: '',
        core: 30
      };

      this.dialogVisible = true;
      this.$nextTick(() => {
        this.$refs.formRef.clearValidate();
      });
    },

    async submitAssess() {
      try {
        await this.$refs.formRef.validate();
        this.calculateTotalScore();

        const assessData = {
          ...(this.form.id ? { id: this.form.id } : {}),
          userId: this.form.userId,
          yearQuarter: this.selectedQuarter,
          core: this.form.core,
          explanation: this.form.explanation,
          assessId: this.$store.state.user.id,
          assessName: this.$store.state.user.name
        };

        if (this.form.id) {
          // 修改评分
          await updateAssess(assessData);
          this.$message.success('重新评分成功');
        } else {
          // 新增评分
          await submitAssess(assessData);
          this.$message.success('评分成功');
        }

        this.dialogVisible = false;
        this.getList();
      } catch (error) {
        console.error('提交失败:', error);
        this.$message.error(error.message || '提交失败');
      }
    },

    getList() {
      this.loading = true;
      const queryParams = {
        ...this.queryParams,
        selectedQuarter: this.selectedQuarter
      };

      listUser(queryParams).then(response => {
        this.userList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },

    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },

    resetQuery() {
      this.dateRange = [];
      this.resetForm("queryForm");
      this.queryParams.deptId = undefined;
      this.selectedQuarter = getCurrentQuarter();
      this.handleQuery();
    },

    handleExport() {
      this.download('performance/political/export', {
        ...this.queryParams,
        selectedQuarter: this.selectedQuarter
      }, `user_${new Date().getTime()}.xlsx`);
    },

    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.userId);
      this.single = selection.length !== 1;
      this.multiple = !selection.length;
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
        const response = await getPoliticalScoreListEXCEL(params);

        if (response.rows && response.rows.length > 0) {
          // 转换数据格式为Excel需要的格式
          const excelData = this.transformDataForExcel(response.rows);

          // 创建工作簿
          const wb = XLSX.utils.book_new();

          // 表头
          const headers = ['科室', '负责人', '姓名', '得分', '扣分说明'];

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
            { wch: 12 }, // 姓名
            { wch: 12 }, // 得分
            { wch: 20 }  // 扣分说明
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
        item.userName || '',                  // 姓名
        item.score || 0,                      // 实际得分
        item.yearQuarter || ''                // 季度
      ]);
    },
  }
};
</script>
