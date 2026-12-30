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
      <!-- 人员筛选器 -->
      <el-form-item label="人员筛选">
        <el-input
          v-model="queryParams.nickName"
          placeholder="输入人员名称"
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

    <!-- 表格 -->
    <el-table v-loading="loading" :data="typeList">
      <el-table-column label="成员名称" align="center">
        <template slot-scope="scope">
          {{ scope.row.nickName || '暂无数据' }}
        </template>
      </el-table-column>
      <el-table-column label="季度" align="center" prop="yearQuarter" v-if="queryParams.kinds === 2">
        <template slot-scope="scope">
          {{ scope.row.yearQuarter || '暂无季度数据' }}
        </template>
      </el-table-column>
      <el-table-column label="评分" align="center">
        <template slot-scope="scope">
          <div v-if="queryParams.kinds === 1">
            {{ scope.row.score === null ? '暂无数据' : scope.row.score }}
          </div>
          <div v-else-if="queryParams.kinds === 2">
            {{ scope.row.score === null ? '暂无数据' : scope.row.score }}
          </div>
        </template>
      </el-table-column>
      <!-- 当 kinds 为 2 时不显示评分人数列 -->
      <el-table-column
        v-if="queryParams.kinds !== 2"
        label="评分人数"
        align="center"
      >
        <template slot-scope="scope">
          {{ scope.row.score === null ? '暂无数据' : scope.row.count }}
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页组件 -->
    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getAll"
    />
  </div>
</template>

<script>
import { getallpublish, getmyLe } from "@/api/my/publish";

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
      // 表格数据
      typeList: [],
      deptId: undefined,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        rnId: this.$route.query.id,
        nickName: undefined,
        status: undefined,
        kinds: parseInt(this.$route.query.kinds) || 1 // 获取路由中的kinds参数，默认为1
      }
    };
  },
  created() {
    this.getAll();
  },
  methods: {
    getAll() {
      this.loading = true;
      if (this.queryParams.kinds === 2) {
        getmyLe(this.queryParams).then(response => {
          this.typeList = response;
          this.loading = false;
        });
      } else {
        getallpublish(this.queryParams).then(response => {
          this.typeList = response;
          this.loading = false;
        });
      }
    },

    /** 搜索建议框按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getAll();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.queryParams.nickName = undefined;
      this.queryParams.status = undefined;
      this.queryParams.kinds = 1; // 默认为1
      this.handleQuery();
    },
  }
};
</script>

<style>
/* 调整表格间距 */
.el-table {
  margin-top: 20px;
}
</style>
