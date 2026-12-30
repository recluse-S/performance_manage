<template>
  <div class="app-container">
    <el-form
      :model="queryParams"
      ref="queryForm"
      size="small"
      :inline="true"
      v-show="showSearch"
      label-width="120px"
    >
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

    <!-- 按钮区 -->
    <el-row :gutter="10" class="mb8" v-if="queryParams.kinds === 2">
      <el-col :span="1.5"v-if="status==1">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" >提交</el-button>
      </el-col>
      <el-col :span="1.5"v-if="status==2">
        <el-button type="danger" plain  size="mini"  @click="handleDelete" >取消提交</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getAll" />
    </el-row>

    <!-- 质效评估说明 -->
    <div class="evaluation-desc" v-if="queryParams.kinds === 2">
      <p v-if="isIdentityType134">业务人员质效评价分值分为三档，包括18-20分、15-17分、15分以下。其中18分及以上人数比例不超过50%。</p>
      <p v-else-if="isIdentityType2Or5">行政人员质效评价分值分为三档，包括36-40分、30-35分、30分以下。其中36分及以上人数比例不超过50%。</p>
    </div>

    <!-- 统计信息 -->
    <div class="statistics-info" v-if="totalCount > 0">
      <div class="stat-card">
        <div class="stat-item">
          <span class="stat-label">本次测评共计</span>
          <span class="stat-value primary">{{ totalCount }}</span>
          <span class="stat-unit">人</span>
        </div>
        <div class="stat-divider"></div>
        <div class="stat-item">
          <span class="stat-label">优秀档次人员最多</span>
          <span class="stat-value warning">{{ maxExcellenceCount }}</span>
          <span class="stat-unit">人</span>
        </div>
        <div class="stat-divider"></div>
        <div class="stat-item">
          <span class="stat-label">当前优秀档次人员已有</span>
          <span class="stat-value success">{{ currentExcellenceCount }}</span>
          <span class="stat-unit">人</span>
        </div>
      </div>
    </div>

    <el-table v-loading="loading" :data="typeList" >
      <el-table-column label="成员名称" align="center">
        <template slot-scope="scope">
          {{ scope.row.nickName || '暂无数据' }}
        </template>
      </el-table-column>

      <el-table-column label="政治表现得分" align="center" v-if="queryParams.kinds === 2">
        <template slot-scope="scope">
          {{ scope.row.politicalScore === null ? '暂无数据' : scope.row.politicalScore }}
        </template>
      </el-table-column>

      <el-table-column label="工作量得分" align="center" v-if="queryParams.kinds === 2">
        <template slot-scope="scope">
          {{ scope.row.workloadScore === null ? '暂无数据' : scope.row.workloadScore }}
        </template>
      </el-table-column>

      <el-table-column label="加扣分" align="center" v-if="queryParams.kinds === 2">
        <template slot-scope="scope">
          {{ scope.row.bonusPoints === null ? '暂无数据' : scope.row.bonusPoints}}
        </template>
      </el-table-column>

      <el-table-column label="民主测评得分" align="center" v-if="queryParams.kinds === 2">
        <template slot-scope="scope">
          {{ scope.row.democraticScore === null ? '暂无数据' : scope.row.democraticScore }}
        </template>
      </el-table-column>

      <el-table-column label="现质效评价得分" align="center" v-if="queryParams.kinds === 2">
        <template slot-scope="scope">
          {{ scope.row.quiltScore === null ? '暂无数据' : scope.row.quiltScore }}
        </template>
      </el-table-column>

      <el-table-column label="评价领导" align="center" v-if="queryParams.kinds === 2">
        <template slot-scope="scope">
          {{ scope.row.leaderNames === null ? '暂无数据' : scope.row.leaderNames}}
        </template>
      </el-table-column>

      <el-table-column label="评分" align="center">
        <template slot-scope="scope">
          {{ scope.row.score === null ? '暂无数据' : scope.row.score }}
        </template>
      </el-table-column>

      <el-table-column label="评分" align="center" v-if="status==1 || status==2 ">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="openEvaluationDialog(scope.row)"
          >评分</el-button>
        </template>
      </el-table-column>

      <el-table-column label="总分" align="center" v-if="queryParams.kinds === 2">
        <template slot-scope="scope">
          {{ scope.row.totalScore === null ? '暂无数据' : scope.row.totalScore}}
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getAll"
    />

    <!-- 评价弹窗 -->
    <el-dialog
      title="评分"
      :visible.sync="evaluationDialogVisible"
      width="30%"
    >
      <el-form label-width="80px">
        <el-form-item label="评分">
          <div v-if="queryParams.kinds === 1">
            <el-select
              v-model="evaluationRating"
              placeholder="请选择评分"
              style="width: 100%"
            >
              <el-option label="优秀" :value="4"></el-option>
              <el-option label="良好" :value="3"></el-option>
              <el-option label="一般" :value="2"></el-option>
              <el-option label="差" :value="1"></el-option>
            </el-select>
          </div>
          <div v-else-if="queryParams.kinds === 2">
            <el-input-number
              v-model="evaluationRating"
              :min="isIdentityType134 ? 0 : 0"
              :max="isIdentityType134 ? 20 : 40"
              :step="0.01"
              :precision="2"
              label="请选择评分"
            ></el-input-number>
          </div>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="evaluationDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitEvaluation">确 定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import {getmyDE, 
        submitEvaluation, 
        getDE, 
        submitEvaluation1, 
        handleAdd,
        getone,
        handleDelete, 
        getExcellenceRate, 
        getExcellenceRate1
      } from "@/api/my/publish";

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
      status:null,
      // 表格数据
      typeList: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        nickName: undefined,
        kinds: 1, // 默认值
        status: undefined,
        rnId: this.$route.query.id,
        voterId: this.$store.state.user.id,
        rateeId: this.$store.state.user.id,
        leaderId: this.$store.state.user.id,
        identityType: undefined // 新增 identityType
      },
      // 评价弹窗相关
      evaluationDialogVisible: false,
      evaluationRating: null,
      currentRow: null,
      rnId: this.$route.query.id, // 存储从路由获取的 rnId,
      evaluationOptions: [], // 用于存储后端返回的评分选项
      totalCount: 0, // 总人数
      maxExcellenceCount: 0, // 最多优秀人数（总人数的50%）
      currentExcellenceCount: 0 // 当前优秀人数
    };
  },
  created() {
    // 确保从路由中获取 kinds 和 identityType 并更新 queryParams
    this.queryParams.kinds = parseInt(this.$route.query.kinds);
    this.queryParams.identityType = parseInt(this.$route.query.identityType);
    this.getAll();
    this.getone();
    this.getExcellenceCount();
    // }
  },
  methods: {
    getAll() {
      this.loading = true;
      if (this.queryParams.kinds === 1) {
        getmyDE(this.queryParams).then((response) => {
          this.typeList = response;
          this.totalCount = response.length;
          this.maxExcellenceCount = Math.floor(this.totalCount * 0.5);
          this.loading = false;
        });
      } else if (this.queryParams.kinds === 2) {
        getDE(this.queryParams).then((response) => {
          this.typeList = response;
          this.totalCount = response.length;
          this.maxExcellenceCount = Math.floor(this.totalCount * 0.5);
          this.loading = false;
        });

      }
    },
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getAll();
    },
    resetQuery() {
      this.resetForm("queryForm");
      this.queryParams.nickName = undefined;
      this.queryParams.status = undefined;
      this.queryParams.kinds = 1; // 默认为 1
      this.queryParams.identityType = undefined; // 重置 identityType
      this.handleQuery();
    },

    openEvaluationDialog(row) {
      this.currentRow = row;
      this.evaluationDialogVisible = true;
      this.evaluationRating = null; // 确保每次打开弹窗时评分无默认值
    },


    getone(){
      getone(this.$route.query.id).then((response) => {
        this.status=response.status
      })
    },

    handleAdd(){
        handleAdd(this.$route.query.id).then((response) => {
          this.$message.success("评分提交成功");
          this.evaluationDialogVisible = false;
          this.evaluationRating = null;
          location.reload();
        })
      //
      // handleAdd().then((response) => {
      //   this.$message.success("评分提交成功");
      //   this.evaluationDialogVisible = false;
      //   this.evaluationRating = null;
      //   this.getAll();
      // })
    },
    handleDelete(){

      handleDelete(this.$route.query.id).then((response) => {
          this.$message.success("评分提交成功");
          this.evaluationDialogVisible = false;
          this.evaluationRating = null;
        location.reload();
        })
    },
    submitEvaluation() {
      if (this.evaluationRating === null) {
        this.$message.warning("请选择评分");
        return;
      }
      if (this.queryParams.kinds === 1) {
        submitEvaluation(
          this.rnId,
          this.currentRow.userId,
          this.$store.state.user.id,
          this.evaluationRating
        ).then((response) => {
          this.$message.success("评分提交成功");
          this.evaluationDialogVisible = false;
          this.evaluationRating = null;
          this.getAll(); // 刷新数据
          this.getExcellenceCount(); // 刷新优秀人数
        }).catch((error) => {
          this.$message.error("评分提交失败: " + error.message);
        });
      } else if (this.queryParams.kinds === 2) {
        submitEvaluation1(
          this.rnId,
          this.currentRow.employeeId,
          this.$store.state.user.id,
          this.evaluationRating
        ).then((response) => {
          this.$message.success("评分提交成功");
          this.evaluationDialogVisible = false;
          this.evaluationRating = null;
          this.getAll(); // 刷新数据
          this.getExcellenceCount(); // 刷新优秀人数
        }).catch((error) => {
          this.$message.error("评分提交失败: " + error.message);
        });
      } else {
        this.$message.error("未知的 kinds 类型");
      }
    },
    getExcellenceCount() {
      // 民主测评(kinds=1)使用 getExcellenceRate，质效测评(kinds=2)使用 getExcellenceRate1
      const apiFn = this.queryParams.kinds === 1 ? getExcellenceRate : getExcellenceRate1;
      apiFn(this.$route.query.id, this.$store.state.user.id).then((response) => {
        this.currentExcellenceCount = response;
      });
    },
  },
  computed: {
    // 判断是否为 identityType 2 或 5
    isIdentityType2Or5() {
      return this.queryParams.identityType === 2 || this.queryParams.identityType === 5;
    },
    // 判断是否为 identityType 1, 3, 4
    isIdentityType134() {
      return this.queryParams.identityType === 1 || this.queryParams.identityType === 3 || this.queryParams.identityType === 4;
    }
  }
};
</script>

<style>
/* 调整表格间距 */
.el-table {
  margin-top: 20px;
}

/* 调整表格间距 */
.el-table {
  margin-top: 20px;
}

/* 统计信息卡片样式 */
.statistics-info {
  margin-bottom: 16px;
}

.stat-card {
  display: flex;
  align-items: center;
  justify-content: space-around;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  padding: 20px 30px;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

.stat-item {
  display: flex;
  align-items: center;
  padding: 0 20px;
  white-space: nowrap;
}

.stat-label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.85);
  margin-right: 8px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #fff;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.stat-unit {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
  margin-left: 4px;
}

.stat-value.primary {
  color: #ffd700;
}

.stat-value.warning {
  color: #ff9f43;
}

.stat-value.success {
  color: #5cd85c;
}

.stat-divider {
  width: 1px;
  height: 40px;
  background: rgba(255, 255, 255, 0.3);
}

/* 质效评估说明样式 */
.evaluation-desc {
  margin-top: 12px;
  padding: 12px 16px;
  background: #f5f7fa;
  border-left: 4px solid #667eea;
  border-radius: 0 4px 4px 0;
}
.evaluation-desc p {
  margin: 0;
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

@media (max-width: 768px) {
  .stat-card {
    flex-direction: column;
    padding: 16px 20px;
  }
  
  .stat-divider {
    width: 40px;
    height: 1px;
    margin: 12px 0;
  }
}
</style>
