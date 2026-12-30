<template>
  <div class="app-container">
    <!-- 查询表单 -->
    <el-form
      :model="queryParams"
      ref="queryForm"
      size="small"
      :inline="true"
      label-width="120px"
      v-show="showSearch"
    >
      <el-form-item label="月份筛选">
        <el-date-picker
          v-model="queryParams.yearMonth"
          type="month"
          placeholder="选择年月"
          value-format="yyyy-MM"
          clearable
          style="width: 240px"
        ></el-date-picker>
      </el-form-item>

      <el-form-item label="审核状态">
        <el-select
          v-model="queryParams.status"
          placeholder="选择审核状态"
          clearable
          style="width: 240px"
        >
          <el-option
            v-for="(label, value) in auditStatusOptions"
            :key="value"
            :label="label"
            :value="value"
          ></el-option>
        </el-select>
      </el-form-item>

      <el-form-item label="人员名称">
        <el-input
          v-model="queryParams.user"
          placeholder="请输入人员名称"
          clearable
          style="width: 240px"
        ></el-input>
      </el-form-item>

      <el-form-item label="项目名称">
        <el-input
          v-model="queryParams.projectName"
          placeholder="请输入项目名称"
          clearable
          style="width: 240px"
        ></el-input>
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
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleExportVertical "v-hasPermi="['system:post:add']">导出所有</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleExportVertical1">导出</el-button>
      </el-col>
      <!--        <el-col :span="1.5">-->
      <!--          <el-button  type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate" v-hasPermi="['my:performance:bgs']">修改</el-button>-->
      <!--        </el-col>-->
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
    >
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column
        label="ID"
        align="center"
        prop="id"
      />
      <el-table-column
        label="年月"
        align="center"
        prop="yearMonth"
      />
      <el-table-column
        label="姓名"
        align="center"
        prop="user"
      />
      <el-table-column
        label="审核状态"
        align="center"
      >
        <template slot-scope="scope">
          <!-- 使用 el-tag 显示状态 -->
          <el-tag :type="getAuditStatusType(scope.row.status)">
            {{ getAuditStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column
        label="审核人"
        align="center"
        prop="approver"
      />
      <el-table-column
        label="工作天数"
        align="center"
        prop="day"
      />
      <el-table-column
        label="工作职位"
        align="center"
        prop="job"
      />
      <el-table-column
        label="项目名称"
        align="center"
        prop="projectName"
      />
      <el-table-column
        label="操作"
        align="center"
        width="200"
      >
        <template slot-scope="scope">
          <div v-if="userId === scope.row.approverId">
            <!-- 审核状态为已驳回时，只显示通过按钮 -->
            <el-button
              v-if="parseInt(scope.row.status) === 3"
              size="mini"
              type="success"
              icon="el-icon-check"
              @click="approveItem(scope.row.id)"
            >通过</el-button>
            <!-- 审核状态为已通过时，只显示驳回按钮 -->
            <el-button
              v-if="parseInt(scope.row.status) === 2"
              size="mini"
              type="danger"
              icon="el-icon-refresh-left"
              @click="rejectItem(scope.row.id)"
            >驳回</el-button>
            <!-- 审核状态为未审核时，显示驳回和通过按钮 -->
            <el-button
              v-if="parseInt(scope.row.status) === 1"
              size="mini"
              type="danger"
              icon="el-icon-refresh-left"
              @click="rejectItem(scope.row.id)"
            >驳回</el-button>
            <el-button
              v-if="parseInt(scope.row.status) === 1"
              size="mini"
              type="success"
              icon="el-icon-check"
              @click="approveItem(scope.row.id)"
            >通过</el-button>
          </div>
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
    <!-- 月份区间选择弹窗 -->
    <el-dialog
      title="选择导出月份区间"
      :visible.sync="monthRangeDialog"
      width="400px"
      append-to-body
    >
      <el-date-picker
        v-model="monthRange"
        type="monthrange"
        range-separator="至"
        start-placeholder="开始月份"
        end-placeholder="结束月份"
        value-format="yyyy-MM"
        style="width: 100%"
      />
      <div slot="footer" class="dialog-footer">
        <el-button @click="monthRangeDialog = false">取 消</el-button>
        <el-button type="primary" @click="confirmExportMonthRange">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getGroupedWorkDay, rejectItem, approveItem } from '@/api/my/work';

export default {
  data() {
    return {
      // 遮罩层
      loading: true,
      // 表格数据
      typeList: [],
      // 总条数
      total: 0,
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      monthRangeDialog: false,
      monthRange: null,
      // 当前用户 ID
      userId: '',
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        yearMonth: undefined,
        status: undefined,
        user: undefined,
        userId: this.$store.state.user.id,
        projectName: undefined
      },
      // 审核状态选项
      auditStatusOptions: {
        1: '未审核',
        2: '已通过',
        3: '已驳回'
      }
    };
  },
  created() {
    this.userId = this.$store.state.user.id;
    this.getList();
  },
  methods: {
    // 获取审核状态文本
    getAuditStatusText(status) {
      const statusMap = {
        1: '未审核',
        2: '已通过',
        3: '已驳回'
      };
      return statusMap[parseInt(status)] || '未知状态';
    },
    // 获取审核状态类型（用于 el-tag 的 type 属性）
    getAuditStatusType(status) {
      const statusTypeMap = {
        1: 'info',
        2: 'success',
        3: 'danger'
      };
      return statusTypeMap[parseInt(status)] || 'info';
    },
    // 点击导出 → 弹出区间选择
    handleExportVertical() {
      this.monthRange = null;
      this.monthRangeDialog = true;
    },

    // 复用同一个月份区间弹窗，但区分两个按钮
    confirmExportMonthRange() {
      if (!this.monthRange || this.monthRange.length !== 2) {
        this.$message.warning('请选择完整的月份区间');
        return;
      }
      this.monthRangeDialog = false;

      const params = {
        startMonth: this.monthRange[0],
        endMonth: this.monthRange[1]
      };

      // 根据标记调用不同接口
      if (this._exportType === 'single') {
        params.userId =  this.$store.state.user.id;
        // 第二个按钮：你的新接口
        this.download('/work/export/auditVertical1', params, '人员工作量明细.xlsx');
      } else {
        // 第一个按钮：原来的接口
        this.download('/work/export/auditVertical', params, '人员工作量明细.xlsx');
      }
    },
    // 获取数据列表
    getList() {
      this.loading = true;
      getGroupedWorkDay(this.queryParams).then(response => {
        this.typeList = response.rows;
        this.total = response.total;
        this.loading = false;
      }).catch(() => {
        this.loading = false;
      });
    },
    // 处理查询
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    // 重置查询
    resetQuery() {
      this.resetForm("queryForm");
      this.queryParams = {
        pageNum: 1,
        pageSize: 10,
        yearMonth: undefined,
        status: undefined,
        user: undefined,
        userId: this.$store.state.user.id,
        projectName: undefined
      };
      this.getList();
    },
    // 重置表单
    resetForm(formName) {
      if (this.$refs[formName]) {
        this.$refs[formName].resetFields();
      }
    },
    handleExportVertical1() {
      this.monthRange = null;
      this.monthRangeDialog = true;
      // 标记本次要走的是“导出”接口
      this._exportType = 'single';
    },
    // 驳回项目
    rejectItem(id) {
      this.$confirm('确定要驳回此项目吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        rejectItem(id).then(response => {
          this.$message.success('驳回成功');
          this.getList(); // 刷新数据
        }).catch(error => {
          console.error('驳回失败:', error);
          this.$message.error('驳回失败');
        });
      });
    },
    // 通过项目
    approveItem(id) {
      this.$confirm('确定要通过此项目吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'success'
      }).then(() => {
        approveItem(id).then(response => {
          this.$message.success('通过成功');
          this.getList(); // 刷新数据
        }).catch(error => {
          console.error('通过失败:', error);
          this.$message.error('通过失败');
        });
      });
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id);
      this.single = selection.length !== 1;
      this.multiple = !selection.length;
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
