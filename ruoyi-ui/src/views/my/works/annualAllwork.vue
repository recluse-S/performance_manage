<template>
  <div class="app-container">
    <!-- 查询表单（年度筛选 + 工作职位筛选） -->
    <el-form
      :model="queryParams"
      ref="queryForm"
      size="small"
      :inline="true"
      label-width="120px"
      v-show="showSearch"
    >
      <el-form-item label="年度筛选">
        <el-select v-model="queryParams.yearQuarter" placeholder="选择年份" clearable style="width: 240px" @change="handleQuery">
          <el-option v-for="option in yearOptions" :key="option.value" :label="option.label" :value="option.value"></el-option>
        </el-select>
      </el-form-item>

      <el-form-item label="工作职位">
        <el-select v-model="queryParams.job" placeholder="请选择工作职位" clearable style="width: 240px" @change="handleQuery">
          <el-option label="业务主审" value="业务主审" />
          <el-option label="数据主审" value="数据主审" />
          <el-option label="一般人员" value="一般人员" />
          <el-option label="抽调人员" value="抽调人员" />
        </el-select>
      </el-form-item>

      <el-form-item>
        <el-button
          type="primary"
          icon="el-icon-search"
          size="mini"
          @click="handleQuery"
        >搜索</el-button>
        <el-button
          icon="el-icon-refresh"
          size="mini"
          @click="resetQuery"
        >重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 工具栏 -->
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleExportCurrentYear">导出本年度</el-button>
      </el-col>
      <right-toolbar
        :showSearch.sync="showSearch"
        @queryTable="getList"
      ></right-toolbar>
    </el-row>

    <!-- 表格 -->
    <el-table
      v-loading="loading"
      :data="typeList"
      @selection-change="handleSelectionChange"
      @sort-change="handleSortChange"
    >
      <el-table-column label="姓名" align="center" prop="user" />
      <el-table-column label="审核人" align="center" prop="approverName" />
      <el-table-column label="工作天数" align="center" prop="day" />
      <el-table-column label="系数" align="center" prop="rate" />
      <el-table-column label="得分" align="center" prop="score" sortable="custom" />
      <el-table-column label="工作职位" align="center" prop="job" />
      <el-table-column label="项目名称" align="center" prop="projectName" />
      <el-table-column label="年月" align="center" prop="yearMonth" />

      <!-- 审核状态列（标签形式） - 仅管理员和人事科可见 -->
      <el-table-column v-if="showStatusColumn" label="状态" align="center">
        <template slot-scope="scope">
          <el-tag :type="getAuditStatusType(scope.row.status)">
            {{ getAuditStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <!-- 备注列 -->
      <el-table-column label="备注" align="center">
        <template slot-scope="scope">
          {{ scope.row.remark !== undefined && scope.row.remark !== null && scope.row.remark !== 0 && scope.row.remark.toString().trim() ? scope.row.remark : '暂无备注' }}
        </template>
      </el-table-column>
      <!-- 操作列 -->
      <el-table-column label="操作" align="center" width="200" v-hasPermi="['my:works:rsk']">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="openRemarkDialog(scope.row)">
            备注
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 备注弹窗 -->
    <el-dialog
      title="填写备注"
      :visible.sync="remarkDialogVisible"
      width="500px"
      :close-on-click-modal="false"
      @close="resetRemarkForm"
    >
      <el-form
        ref="remarkFormRef"
        :model="remarkForm"
        :rules="remarkRules"
        label-width="80px"
      >
        <el-form-item label="姓名" prop="user">
          <el-input v-model="remarkForm.user" disabled />
        </el-form-item>
        <el-form-item label="备注内容" prop="remark">
          <el-input
            v-model="remarkForm.remark"
            type="textarea"
            :rows="6"
            placeholder="请输入备注内容"
            resize="none"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="remarkDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRemark">确认提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { allWork, saveRemark } from '@/api/my/work';

export default {
  name: "AnnualAllWork",
  data() {
    return {
      loading: true,
      typeList: [],
      total: 0,
      ids: [],
      single: true,
      multiple: true,
      showSearch: true,
      userId: '',
      // 年度选项（2024 到当前年）
      yearOptions: [],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        yearQuarter: '',
        startMonth: undefined,
        endMonth: undefined,
        job: '',
        sortOrder: null,
        userId: this.$store.state.user.id
      },
      auditStatusOptions: {
        1: '未审核',
        2: '已通过',
        3: '已驳回'
      },
      // 备注弹窗相关
      remarkDialogVisible: false,
      remarkForm: {
        id: '',
        user: '',
        remark: '',
        tableType: ''
      },
      remarkRules: {
        remark: [
          { required: true, message: '请输入备注内容', trigger: 'blur' },
          { max: 500, message: '备注内容不能超过500个字符', trigger: 'blur' }
        ]
      }
    };
  },
  computed: {
    userRoles() {
      return this.$store.state.user.roles || [];
    },
    userDeptName() {
      return this.$store.state.user.deptName || '';
    },
    // 是否为管理员或人事科（可查看全部数据，含已驳回）
    canViewAll() {
      return this.userRoles.includes('admin') || this.userDeptName === '人事科';
    },
    showStatusColumn() {
      return this.canViewAll;
    }
  },
  created() {
    this.userId = this.$store.state.user.id;
    this.initYearOptions();
    this.getList();
  },
  methods: {
    // 初始化年度选项（参考项目内年度选择器：仅从 2024 年到当前年份，默认定位当前年）
    initYearOptions() {
      const currentYear = new Date().getFullYear();
      this.yearOptions = [];
      for (let year = 2024; year <= currentYear; year++) {
        this.yearOptions.push({ value: `${year}`, label: `${year}年` });
      }
      // 默认定位到当前年份，并换算为整年区间
      this.queryParams.yearQuarter = `${currentYear}`;
      this.splitYearToMonths(this.queryParams.yearQuarter);
    },

    // 将年份转换为整年的起止月份
    splitYearToMonths(year) {
      if (!year) {
        this.queryParams.startMonth = undefined;
        this.queryParams.endMonth = undefined;
        return;
      }
      this.queryParams.startMonth = `${year}-01`;
      this.queryParams.endMonth = `${year}-12`;
    },

    // 导出本年度：仅传 startMonth、endMonth、userId
    handleExportCurrentYear() {
      if (!this.queryParams.yearQuarter) {
        this.$message.warning('请先选择年度再导出');
        return;
      }
      const exportParams = {
        startMonth: this.queryParams.startMonth,
        endMonth: this.queryParams.endMonth,
        userId: this.queryParams.userId
      };
      const yearLabel = `${this.queryParams.yearQuarter}年`;
      this.download(
        '/work/export/auditVertical',
        exportParams,
        `${yearLabel}-人员工作量明细.xlsx`
      );
    },

    getList() {
      this.loading = true;
      const requestParams = {
        pageNum: this.queryParams.pageNum,
        pageSize: this.queryParams.pageSize,
        startMonth: this.queryParams.startMonth,
        endMonth: this.queryParams.endMonth,
        job: this.queryParams.job,
        sortOrder: this.queryParams.sortOrder,
        excludeRejected: !this.canViewAll,
        userId: this.queryParams.userId
      };
      allWork(requestParams).then(response => {
        this.typeList = response.rows;
        this.total = response.total;
        this.loading = false;
      }).catch(() => {
        this.loading = false;
      });
    },

    // 得分排序变化
    handleSortChange({ order }) {
      this.queryParams.sortOrder = order;
      this.queryParams.pageNum = 1;
      this.getList();
    },

    handleQuery() {
      this.splitYearToMonths(this.queryParams.yearQuarter);
      this.queryParams.pageNum = 1;
      this.getList();
    },

    resetQuery() {
      this.resetForm("queryForm");
      this.queryParams = {
        pageNum: 1,
        pageSize: 10,
        yearQuarter: '',
        startMonth: undefined,
        endMonth: undefined,
        job: '',
        sortOrder: null,
        userId: this.$store.state.user.id
      };
      this.initYearOptions();
      this.getList();
    },

    resetForm(formName) {
      if (this.$refs[formName]) {
        this.$refs[formName].resetFields();
      }
    },

    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id);
      this.single = selection.length !== 1;
      this.multiple = !selection.length;
    },

    getAuditStatusText(status) {
      return this.auditStatusOptions[parseInt(status)] || '未知状态';
    },

    getAuditStatusType(status) {
      const statusTypeMap = { 1: 'info', 2: 'success', 3: 'danger' };
      return statusTypeMap[parseInt(status)] || 'info';
    },

    // 打开备注弹窗
    openRemarkDialog(row) {
      this.remarkForm = {
        id: row.id,
        user: row.user || "暂无数据",
        remark: row.remark || "",
        tableType: row.tableType || ""
      };
      this.remarkDialogVisible = true;
    },

    // 重置备注表单
    resetRemarkForm() {
      this.$refs.remarkFormRef?.resetFields();
      this.remarkForm = {
        id: '',
        user: '',
        remark: '',
        tableType: ''
      };
    },

    // 提交备注
    submitRemark() {
      this.$refs.remarkFormRef.validate((valid) => {
        if (valid) {
          saveRemark({ id: this.remarkForm.id, remark: this.remarkForm.remark, tableType: this.remarkForm.tableType }).then(() => {
            this.$message.success('备注保存成功');
            this.remarkDialogVisible = false;
            this.getList();
          }).catch(() => {
            this.$message.error('备注保存失败');
          });
        }
      });
    }
  }
};
</script>

<style scoped>
.debug-info {
  display: flex;
  gap: 10px;
  font-size: 12px;
  color: gray;
  margin-top: 5px;
}
</style>
