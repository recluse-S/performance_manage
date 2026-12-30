<template>
  <div class="app-container">
    <el-form
      :model="releaseParams"
      ref="releaseForm"
      size="small"
      :inline="true"
      v-show="showSearch"
      label-width="120px"
    >
      <el-form-item label="年度筛选">
        <el-select
          v-model="releaseParams.yearQuarter"
          placeholder="选择年份"
          clearable
          style="width: 240px"
          @change="handleReleaseQuery"
        >
          <el-option
            v-for="option in yearOptions"
            :key="option.value"
            :label="option.label"
            :value="option.value"
          ></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="人员搜索">
        <el-input
          v-model="releaseParams.nickName"
          placeholder="输入人员名称"
          clearable
          style="width: 240px"
        ></el-input>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleReleaseQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetReleaseQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table
      v-loading="releaseLoading"
      :data="releaseList"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="测评人员" align="center">
        <template slot-scope="scope">
          <div v-if="scope.row.kinds === 1">所有人</div>
          <div v-else>{{ scope.row.nickName }}</div>
        </template>
      </el-table-column>
      <el-table-column label="身份" align="center">
        <template slot-scope="scope">
          <div v-if="scope.row.identityType === 1">主要领导（业务评分）</div>
          <div v-if="scope.row.identityType === 2">行政分管领导</div>
          <div v-if="scope.row.identityType === 3">项目分管领导</div>
          <div v-if="scope.row.identityType === 4">项目领导</div>
          <div v-if="scope.row.identityType === 5">主要领导（行政评分）</div>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" />
      <el-table-column label="测评种类" align="center" prop="kinds">
        <template slot-scope="scope">
          <span v-if="scope.row.kinds === 1">民主测评</span>
          <span v-else-if="scope.row.kinds === 2">质效测评</span>
        </template>
      </el-table-column>
      <el-table-column label="年度" align="center" prop="yearQuarter">
        <template slot-scope="scope">
          {{ formatYear(scope.row.yearQuarter) }}
        </template>
      </el-table-column>
      <el-table-column label="发布时间" align="center" prop="createTime" />
      <el-table-column label="评价" align="center">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="goToEvaluationPage(scope.row)"
          >评价</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-if="releaseTotal > 0"
      :total="releaseTotal"
      :page.sync="releaseParams.pageNum"
      :limit.sync="releaseParams.pageSize"
      @pagination="getReleaseList"
    />
  </div>
</template>

<script>
import { getReleaseList2, getmyDE } from "@/api/my/publisha";

export default {
  name: "EvaluationHistory",
  data() {
    return {
      releaseLoading: true,
      ids: [],
      nickNames: [],
      userIds: [],
      showSearch: true,
      releaseTotal: 0,
      releaseList: [],
      releaseParams: {
        pageNum: 1,
        pageSize: 10,
        yearQuarter: undefined,
        status: undefined,
        kinds: undefined,
        nickName: undefined,
        userId: this.$store.state.user.id
      },
      yearOptions: [],
      myDEList: []
    };
  },
  created() {
    this.initYearOptions();
    this.getReleaseList();
    this.getmyDE();
  },
  methods: {
    // 初始化年度选项（参考项目内年度选择器：仅从 2024 年到当前年份）
    initYearOptions() {
      const currentYear = new Date().getFullYear();
      this.yearOptions = [];
      for (let year = 2024; year <= currentYear; year++) {
        this.yearOptions.push({ value: year.toString(), label: `${year}年` });
      }
      // 默认定位到当前年份
      this.releaseParams.yearQuarter = currentYear.toString();
    },
    getmyDE() {
      getmyDE(this.$store.state.user.id).then(response => {
        this.myDEList = response || [];
      });
    },
    isEvaluated(id) {
      return this.myDEList.some(item => item.rnId === id);
    },
    getScore(id) {
      const evaluation = this.myDEList.find(item => item.rnId === id);
      return evaluation ? evaluation.score : null;
    },
    getReleaseList() {
      this.releaseLoading = true;
      getReleaseList2(this.releaseParams).then(response => {
        this.releaseList = response.rows;
        this.releaseTotal = response.total;
        this.releaseLoading = false;
      });
    },
    handleReleaseQuery() {
      this.releaseParams.pageNum = 1;
      this.getReleaseList();
    },
    resetReleaseQuery() {
      this.releaseParams.yearQuarter = new Date().getFullYear().toString();
      this.releaseParams.status = undefined;
      this.releaseParams.kinds = undefined;
      this.releaseParams.nickName = undefined;
      this.handleReleaseQuery();
    },
    goToEvaluationPage(row) {
      this.$router.push({ path: "/annual/allpublish/democratice", query: { id: row.id, kinds: row.kinds, identityType: row.identityType } });
    },
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id);
      this.userIds = selection.map(item => item.userId);
      this.nickNames = selection.map(item => item.nickName);
    },
    formatYear(yearQuarter) {
      if (!yearQuarter) return "";
      return `${yearQuarter}年`;
    }
  }
};
</script>

<style>
.el-table {
  margin-top: 20px;
}
</style>
