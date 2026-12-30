<template>
  <div class="app-container">
    <!-- 查询表单 -->
    <el-form
      :model="queryParams"
      ref="queryForm"
      size="small"
      :inline="true"
      v-show="showSearch"
      label-width="120px"
    >
      <!-- 年度筛选器改为带有年份的下拉菜单 -->
      <el-form-item label="年度筛选">
        <el-select
          v-model="queryParams.yearQuarter"
          placeholder="选择年份"
          clearable
          style="width: 240px"
          @change="handleQuery"
        >
          <el-option
            v-for="option in yearQuarterOptions"
            :key="option.value"
            :label="option.label"
            :value="option.value"
          ></el-option>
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
        label="当年度工作量分数（未赋分）"
        align="center"
        prop="workScore"
      />
      <el-table-column
        label="当年度工作量分数"
        align="center"
        prop="workloadScore"
      />
      <el-table-column
        label="姓名"
        align="center"
        prop="nickName"
      />
      <el-table-column
        label="年份"
        align="center"
      >
        <template slot-scope="scope">
          {{ scope.row.yearQuarter }}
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
  </div>
</template>

<script>
import { getUserById } from '@/api/my/totala'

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
        id: this.$store.state.user.id,
        yearQuarter: undefined
      },
      // 当前日期
      currentDate: new Date(),
      // 年度选项
      yearQuarterOptions: []
    };
  },
  created() {
    this.getList();
    this.generateYearQuarterOptions();
  },
  methods: {
    // 查询字典类型列表
    getList() {
      this.loading = true;
      getUserById(this.queryParams).then(response => {
        this.typeList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 生成年份选项并设置默认值为当前年份
    generateYearQuarterOptions() {
      const currentYear = new Date().getFullYear();
      this.yearQuarterOptions = [];

      // 生成过去3年、当前年份和未来3年的选项
      for (let year = currentYear - 3; year <= currentYear + 3; year++) {
        this.yearQuarterOptions.push({
          value: `${year}`, // 存储格式为 xxxx
          label: `${year}年`
        });
      }

      // 设置默认值为当前年份
      this.queryParams.yearQuarter = `${currentYear}`;
    },
    // 搜索框按钮操作
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    // 重置按钮操作
    resetQuery() {
      this.resetForm("queryForm");
      this.queryParams.yearQuarter = undefined;
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.dictId);
      this.single = selection.length !== 1;
      this.multiple = !selection.length;
    },
    // 删除按钮操作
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
      }).catch(() => {});
    },
    // 跳转到编辑页面
    goToEditPage(id) {
      // 跳转到填写页面并携带id参数
      this.$router.push({ path: '/work/workday', query: { id: id, deptId: this.deptId } });
    },
    // 判断删除按钮是否禁用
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
