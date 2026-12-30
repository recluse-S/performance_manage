<template>
  <div class="app-container">
    <!-- 年度选择器 -->
<!--    <div class="year-selector-container">-->
<!--      <el-select v-model="selectedYear" placeholder="请选择年度" @change="handleYearChange" filterable>-->
<!--        <el-option v-for="year in yearOptions" :key="year" :label="`${year}年`" :value="year" />-->
<!--      </el-select>-->
<!--    </div>-->

    <!-- 季度选择器和评分控制信息 -->
    <div class="quarter-selector-container">
      <div class="quarter-selector">
        <el-select
          v-model="selectedYear"
          placeholder="请选择年度"
          @change="handleYearChange"
          filterable
          style="width: 200px;"
        >
          <el-option v-for="year in yearOptions"
                     :key="year"
                     :label="`${year}年`"
                     :value="year" />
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

    <el-card shadow="hover" class="search-card">
      <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" label-width="68px">
        <el-form-item label="用户名称" prop="userName">
          <el-input v-model="queryParams.userName" placeholder="请输入用户名称" clearable @keyup.enter.native="handleQuery" />
        </el-form-item>
        <el-form-item label="部门" prop="deptName">
          <el-input v-model="queryParams.deptName" placeholder="请输入部门" clearable @keyup.enter.native="handleQuery" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
          <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="hover" class="table-card">
      <el-table v-loading="loading" :data="userList" style="width: 100%">
        <el-table-column label="姓名" prop="userName" align="center" />
        <el-table-column label="部门" prop="deptName" align="center" />
        <el-table-column label="得分" align="center">
          <template slot-scope="scope">
            <span v-if="!scope.row.core" class="no-score">未评分</span>
            <span v-else class="score">{{ scope.row.core }}分</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="180">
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
            <el-tooltip v-else-if="scope.row.assessId" content="已评分" placement="top">
              <el-button type="info" size="small" disabled plain>已评分</el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination
        v-show="total > 0"
        :total="total"
        :page.sync="queryParams.pageNum"
        :limit.sync="queryParams.pageSize"
        @pagination="getList"
      />
    </el-card>

    <!-- 评分对话框 -->
    <el-dialog title="政治表现评分" :visible.sync="dialogVisible" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="用户名称" prop="userName">
          <el-input v-model="form.userName" disabled />
        </el-form-item>
        <el-form-item label="基础分" prop="baseScore">
          <el-input-number :value="30" disabled /> 分
        </el-form-item>
        <el-form-item label="政治素质" prop="politicalScore">
          <el-input-number v-model="form.politicalScore" :min="0" :max="10" :precision="0" />
        </el-form-item>
        <el-form-item label="职业道德" prop="moralScore">
          <el-input-number v-model="form.moralScore" :min="0" :max="10" :precision="0" />
        </el-form-item>
        <el-form-item label="工作作风" prop="workStyleScore">
          <el-input-number v-model="form.workStyleScore" :min="0" :max="5" :precision="0" />
        </el-form-item>
        <el-form-item label="廉洁自律" prop="integrityScore">
          <el-input-number v-model="form.integrityScore" :min="0" :max="5" :precision="0" />
        </el-form-item>
        <el-form-item label="扣分说明" prop="explanation">
          <el-input v-model="form.explanation" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="实际得分" prop="core">
          <el-input-number v-model="form.core" :min="0" :max="30" :precision="0" disabled /> 分
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAssess">提交</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { submitAssess, listUser, getPoliticalScoreListEXCEL } from '@/api/my/politicalPerformance'
import * as XLSX from 'xlsx'
import FileSaver from 'file-saver'

export default {
  name: "PoliticalPerformance",
  data() {
    return {
      selectedYear: new Date().getFullYear(),
      yearOptions: [],
      dialogVisible: false,
      form: {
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
          { validator: (rule, value, callback) => {
              if (this.form.core < 30 && !value?.trim()) {
                callback(new Error('存在扣分时必须填写说明'))
              } else {
                callback()
              }
            }, trigger: 'blur'
          }
        ]
      },
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        userName: undefined,
        deptName: undefined
      },
      loading: false,
      total: 0,
      userList: [],
      canScore: true
    };
  },
  watch: {
    'form.politicalScore': 'calculateTotalScore',
    'form.moralScore': 'calculateTotalScore',
    'form.workStyleScore': 'calculateTotalScore',
    'form.integrityScore': 'calculateTotalScore'
  },
  async created() {
    this.initYearOptions();
    this.getList();
  },
  methods: {
    // 初始化年度选项
    initYearOptions() {
      const currentYear = new Date().getFullYear();
      this.yearOptions = Array.from({length: currentYear - 2023}, (_, i) => 2024 + i);
      this.canScore = this.selectedYear !== currentYear;
    },

    // 计算总分
    calculateTotalScore() {
      this.form.core = this.form.politicalScore + this.form.moralScore +
                      this.form.workStyleScore + this.form.integrityScore;
    },

    // 处理年度变更
    handleYearChange() {
      this.canScore = this.selectedYear !== new Date().getFullYear();
      this.getList();
    },

    // 打开评分对话框
    openAssessDialog(user) {
      this.form = {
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
      this.$nextTick(() => this.$refs.formRef?.clearValidate());
    },

    // 提交评分
    async submitAssess() {
      try {
        await this.$refs.formRef.validate();

        // const assessData = {
        //   userId: this.form.userId,
        //   yearQuarter: this.selectedYear,
        //   core: this.form.core,
        //   explanation: this.form.explanation,
        //   assessId: this.$store.state.user.id,
        //   assessName: this.$store.state.user.name
        // };

        // await submitAssess(assessData);

        await submitAssess({
          userId: this.form.userId,
          yearQuarter: this.selectedYear,
          core: this.form.core,
          explanation: this.form.explanation
        });

        this.$message.success('评分成功');
        this.dialogVisible = false;
        this.getList();
      } catch (error) {
        console.error('提交失败:', error);
      }
    },

    // 获取用户列表
    async getList() {
      this.loading = true;
      try {
        const res = await listUser({
          ...this.queryParams,
          selectedQuarter: this.selectedYear
        });
        this.userList = res.rows || [];
        this.total = res.total || 0;
      } catch (error) {
        console.error('获取数据失败:', error);
      } finally {
        this.loading = false;
      }
    },

    // 搜索
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },

    // 重置搜索
    resetQuery() {
      this.queryParams = {
        pageNum: 1,
        pageSize: 10,
        userName: undefined,
        deptName: undefined
      };
      this.handleQuery();
    },

    // 新增：导出Excel功能（内容居中）
    async exportToExcel() {
      if (!this.selectedYear) {
        this.$message.warning('请先选择季度');
        return;
      }

      this.exportLoading = true;
      try {
        // 构建查询参数
        const params = {
          yearQuarter: this.selectedYear,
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
          const fileName = `加扣分统计_${this.selectedYear}_${this.formatDate(new Date())}.xlsx`;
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

    formatDate(date) {
      const year = date.getFullYear();
      const month = (date.getMonth() + 1).toString().padStart(2, '0');
      const day = date.getDate().toString().padStart(2, '0');
      return `${year}-${month}-${day}`;
    },
  }
};
</script>

<style scoped>
.app-container {
  padding: 20px;
}

.quarter-selector-container {
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.quarter-selector {
  display: flex;
  align-items: center;
}

.export-button {
  display: flex;
  align-items: center;
}

.search-card {
  margin-bottom: 20px;
}

.no-score {
  color: #909399;
}

.score {
  color: #67C23A;
  font-weight: bold;
}

.dialog-footer {
  text-align: right;
}
</style>
