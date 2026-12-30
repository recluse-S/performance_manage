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
      <el-form-item label="季度筛选">
        <el-select
          v-model="releaseParams.yearQuarter"
          placeholder="选择年份季度"
          clearable
          style="width: 240px"
          @change="handleReleaseQuery"
        >
          <el-option
            v-for="item in quarterOptions"
            :key="item"
            :label="formatQuarter(item)"
            :value="item"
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
      <el-table-column label="被测评人员" align="center">
        <template slot-scope="scope">
          <div v-if="scope.row.kinds === 1">所有人</div>
          <div v-else>{{ scope.row.nickName }}</div>
        </template>
      </el-table-column>
      <el-table-column label="测评种类" align="center" prop="kinds">
        <template slot-scope="scope">
          <span v-if="scope.row.kinds === 1">民主测评</span>
          <span v-else-if="scope.row.kinds === 2">质效测评</span>
        </template>
      </el-table-column>
      <el-table-column label="季度" align="center" prop="yearQuarter">
        <template slot-scope="scope">
          {{ formatYearQuarter(scope.row.yearQuarter) }}
        </template>
      </el-table-column>
      <el-table-column label="发布时间" align="center" prop="createTime" />
      <el-table-column label="评价" align="center">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="goToEvaluationPage(scope.row.id, scope.row.kinds)"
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
import { getReleaseList1  } from "@/api/my/publish";
import { getQuarterOptions, getCurrentQuarter } from "@/utils/quarterUtils";

export default {
  name: "EvaluationHistory",
  data() {
    return {
      // 遮罩层
      releaseLoading: true,
      // 选中数组
      ids: [],
      nickNames: [],
      userIds: [],
      // 显示搜索条件
      showSearch: true,
      // 总条数
      releaseTotal: 0,
      // 数据表格
      releaseList: [],
      // 查询参数
      releaseParams: {
        pageNum: 1,
        pageSize: 10,
        yearQuarter: undefined,
        status: undefined,
        kinds: undefined,
        nickName: undefined
      },
      // 年份季度选项
      quarterOptions: [],
      // 已评价的记录
      myDEList: []
    };
  },
  created() {
    this.quarterOptions = getQuarterOptions();
    this.releaseParams.yearQuarter = getCurrentQuarter();
    this.getReleaseList();
  },
  methods: {
    // 格式化季度显示（如 2026Q4 -> 2026年第4季度）
    formatQuarter(q) {
      if (!q) return "";
      const [year, quarter] = q.split("Q");
      return `${year}年第${quarter}季度`;
    },
    // 判断是否已评价
    isEvaluated(id) {
      return this.myDEList.some(item => item.rnId === id);
    },
    // 获取评分
    getScore(id) {
      const evaluation = this.myDEList.find(item => item.rnId === id);
      return evaluation ? evaluation.score : null;
    },
    // 发布历史相关方法
    getReleaseList() {
      this.releaseLoading = true;
      getReleaseList1(this.releaseParams).then(response => {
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
      this.releaseParams.yearQuarter = getCurrentQuarter();
      this.releaseParams.status = undefined;
      this.releaseParams.kinds = undefined;
      this.releaseParams.nickName = undefined;
      this.handleReleaseQuery();
    },

    // 跳转到评价页面的方法
    goToEvaluationPage(id, kinds) {
      this.$router.push({ path: "/evaluation/democratice", query: { id: id, kinds: kinds }});
    },

    // 其他方法
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id);
      this.userIds = selection.map(item => item.userId);
      this.nickNames = selection.map(item => item.nickName);
    },
    formatYearQuarter(yearQuarter) {
      if (!yearQuarter) return "";
      const [year, quarter] = yearQuarter.split('Q');
      return `${year}年${quarter}季度`;
    }
  }
};
</script>

<style>
.el-table {
  margin-top: 20px;
}
</style>
