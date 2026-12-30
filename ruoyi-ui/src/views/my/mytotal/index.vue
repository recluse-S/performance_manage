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
      <!-- 季度筛选器改为带有年份和文字季度的下拉菜单 -->
      <el-form-item label="季度筛选">
        <el-select
          v-model="queryParams.yearQuarter"
          placeholder="选择年份季度"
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
        label="当季度工作量分数（未赋分）"
        align="center"
        prop="workScore"
      />
      <el-table-column
        label="当季度工作量分数"
        align="center"
        prop="workloadScore"
      />
      <el-table-column
        label="姓名"
        align="center"
        prop="nickName"
      />
      <el-table-column
        label="季度"
        align="center"
      >
        <template slot-scope="scope">
          {{ formatYearQuarter(scope.row.yearQuarter) }}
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

import { getUserById } from '@/api/my/total'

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
        id:this.$store.state.user.id,
        yearQuarter: undefined
      },
      // 当前日期
      currentDate: new Date(),
      // 季度选项
      quarterOptions: [],
      // 年份季度选项
      yearQuarterOptions: []
    };
  },
  created() {
    this.getList();
    this.initDefaultQuarter();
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
    // 生成年份季度选项并设置默认值为当前季度
    generateYearQuarterOptions() {
      const currentYear = new Date().getFullYear();
      this.yearQuarterOptions = [];

      // 生成过去3年、当前年份和未来3年的选项
      for (let year = currentYear - 3; year <= currentYear + 3; year++) {
        for (let quarter = 1; quarter <= 4; quarter++) {
          this.yearQuarterOptions.push({
            value: `${year}Q${quarter}`, // 存储格式保持为 xxxxQx
            label: `${year}年第${quarter}季度`
          });
        }
      }
    },
    // 初始化默认季度
    initDefaultQuarter() {
      const now = new Date();
      const currentYear = now.getFullYear();
      const currentMonth = now.getMonth(); // getMonth() 返回 0-11，对应 1-12 月
      const currentQuarter = Math.floor(currentMonth / 3) + 1; // 计算当前季度 (1-4)

      // 设置默认值为当前季度的文字显示
      this.queryParams.yearQuarter = `${currentYear}Q${currentQuarter}`;
    },
    // 格式化季度显示
    formatYearQuarter(yearQuarter) {
      if (!yearQuarter) return null;
      const [year, quarter] = yearQuarter.split('Q');
      return `${year}年第${quarter}季度`;
    },
    // 更新新增按钮禁用状态
    updateAddButtonStatus() {
      // 不再根据日期禁用按钮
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
    // 新增按钮操作
    handleAdd() {
      const lastMonthDate = new Date(this.currentDate);
      lastMonthDate.setMonth(lastMonthDate.getMonth() - 1); // 获取上个月的日期
      const yearMonth = lastMonthDate.toISOString().slice(0, 7); // 格式化为“yyyy-MM”
      const year = yearMonth.substring(0, 4);
      const month = parseInt(yearMonth.substring(5, 7), 10);
      const quarter = Math.ceil(month / 3);
      const yearQuarter = `${year}Q${quarter}`;

      // 创建表单数据
      const formData = {
        yearQuarter: yearQuarter,
        deptId: this.deptId
      };

      // 提交表单数据
      addWork(formData).then(response => {
        this.$message.success("新增成功");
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
