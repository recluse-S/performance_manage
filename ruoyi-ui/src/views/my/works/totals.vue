<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="120px">
      <!-- 年度筛选器改为带有年份的下拉菜单 -->
      <el-form-item label="年度筛选">
        <el-select v-model="queryParams.yearQuarter" placeholder="选择年份" clearable style="width: 240px" @change="handleQuery">
          <el-option v-for="option in yearQuarterOptions" :key="option.value" :label="option.label" :value="option.value"></el-option>
        </el-select>
      </el-form-item>
    </el-form>

    <!-- 操作按钮 -->
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="el-icon-plus"
          size="mini"
          @click="addSore"
        >统计工作量比例得分</el-button>
      </el-col>
    </el-row>
    <el-table v-loading="loading" :data="typeList">
      <el-table-column label="姓名" align="center">
        <template slot-scope="scope">
          {{ scope.row.nickName || '暂无数据' }}
        </template>
      </el-table-column>
      <el-table-column label="项目天数" align="center">
        <template slot-scope="scope">
          {{ scope.row.workScore === null ? '暂无数据' : scope.row.workScore }}
        </template>
      </el-table-column>
      <el-table-column label="工作量得分" align="center">
        <template slot-scope="scope">
          {{ scope.row.workloadScore === null ? '暂无数据' : scope.row.workloadScore }}
        </template>
      </el-table-column>
    </el-table>
    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getAll"
    />
  </div>
</template>

<script>
import { getAll, addScore } from "@/api/my/totala";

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
        yearQuarter: undefined,
      },
      // 年份选项
      yearQuarterOptions: []
    };
  },
  created() {
    this.initDefaultYear();
    this.generateYearOptions();
    this.getAll();
  },
  methods: {
    getAll() {
      this.loading = true;
      getAll(this.queryParams).then(response => {
        this.typeList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    addSore() {
      addScore(this.queryParams).then(() => {
        this.getAll();
      });
    },
    // 生成年份选项并设置默认值为当前年份
    generateYearOptions() {
      const currentYear = new Date().getFullYear();
      this.yearQuarterOptions = [];

      // 生成过去3年、当前年份和未来3年的选项
      for (let year = currentYear - 3; year <= currentYear + 3; year++) {
        this.yearQuarterOptions.push({
          value: `${year}`,  // 修改为年份格式
          label: `${year}年`
        });
      }
    },
    // 初始化默认年份
    initDefaultYear() {
      const currentYear = new Date().getFullYear();
      this.queryParams.yearQuarter = `${currentYear}`; // 设置默认值为当前年份
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getAll();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.queryParams.yearQuarter = undefined;
      this.handleQuery();
    }
  }
};
</script>
