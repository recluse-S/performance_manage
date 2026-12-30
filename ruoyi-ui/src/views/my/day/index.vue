<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="月份查询">
        <el-date-picker
          v-model="queryParams.yearMonth"
          type="month"
          format="yyyy-MM"
          value-format="yyyy-MM"
          placeholder="选择月份"
        ></el-date-picker>
      </el-form-item>

      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <!-- 新增月表单按钮 -->
        <el-button
          type="primary"
          plain
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
        >
          新增月表单
        </el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="typeList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="工作量编号" align="center" prop="id" />
      <el-table-column label="年月" align="center" prop="yearMonth" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="goToEditPage(scope.row.id)"
          >填写</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            :disabled="isDeleteDisabled(scope.row)"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />
    <!-- 弹出时间选择器 -->
    <el-dialog
      title="选择月份"
      :visible.sync="dialogVisible"
      width="30%"
    >
      <el-date-picker
        v-model="yearMonth"
        type="month"
        format="yyyy-MM"
        value-format="yyyy-MM"
        placeholder="选择月份"
      ></el-date-picker>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitForm">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { addWork, getWork, deleteWork, getDept } from "@/api/my/work";

export default {
  name: "Work",
  data() {
    return {
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 字典表格数据
      typeList: [],
      deptId: undefined,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        deptId: undefined,
        yearMonth: undefined,
        projectStatus: undefined,
        deployedStatus: undefined
      },
      // 弹出层是否显示
      dialogVisible: false,
      // 选择的年月
      yearMonth: ''
    };
  },
  created() {
    this.getUser();
  },
  methods: {
    getUser() {
      getDept(this.$store.state.user.id).then(respond => {
        this.deptId = respond;
        this.queryParams.deptId = respond;
        this.getList();
      });
    },
    /** 查询字典类型列表 */
    getList() {
      this.loading = true;
      getWork(this.queryParams).then(response => {
        this.typeList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    /** 搜索反馈结果按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.handleQuery();
    },
    /** 新增按钮操作 */
    handleAdd() {
      // 显示弹出层
      this.dialogVisible = true;
      // 清空选择的年月
      this.yearMonth = '';
    },
    submitForm() {
      if (!this.yearMonth) {
        this.$message.warning("请选择年月");
        return;
      }
      // 创建表单数据
      const formData = {
        yearMonth: this.yearMonth,
        deptId: this.deptId
      };
      // 提交表单数据
      addWork(formData).then(response => {
        this.$message.success("新增成功");
        this.dialogVisible = false;
        this.getList(); // 刷新列表
      }).catch(error => {
        console.error("新增失败:", error);
        this.$message.error("新增失败，请稍后再试");
      });
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.dictId);
      this.single = selection.length !== 1;
      this.multiple = !selection.length;
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      if (this.isDeleteDisabled(row)) {
        this.$message.warning("当前状态不允许删除");
        return;
      }
      this.$confirm('是否确认删除编号为"' + ids + '"的数据项？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return deleteWork(ids);
      }).then(() => {
        this.getList();
        this.$message.success("删除成功");
      }).catch(() => { });
    },
    goToEditPage(id) {
      // 跳转到填写页面并携带id参数
      this.$router.push({ path: '/work/workday', query: { id: id, deptId: this.deptId } });
    },
    isDeleteDisabled(row) {
      // 如果项目审核或抽调审核状态是审核中（2）或已通过（3），则禁用删除
      return [2, 3].includes(row.projectStatus) || [2, 3].includes(row.deployedStatus);
    }
  }
};
</script>

<style>
/* 新增按钮禁用样式 */
.add-button-disabled {
  background-color: #cccccc !important;
  border-color: #cccccc !important;
  color: #ffffff !important;
  cursor: not-allowed !important;
}
</style>
