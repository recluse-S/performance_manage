<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="120px">
      <!-- 季度筛选器改为带有年份的下拉菜单 -->
      <el-form-item label="季度筛选">
        <el-select v-model="queryParams.yearQuarter" placeholder="选择年份季度" clearable style="width: 240px" @change="handleQuery">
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
          v-hasPermi="['my:work:rsk']"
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
      <el-table-column label="备注" align="center">
        <template slot-scope="scope">
          {{ scope.row.remarks !== undefined && scope.row.remarks !== null && scope.row.remarks !== "0" && scope.row.remarks.toString().trim() ? scope.row.remarks : '暂无备注' }}
        </template>
      </el-table-column>
      <el-table-column
        label="操作"
        align="center"
        width="200"
      >
        <template slot-scope="scope">
          <!-- 审核状态为已驳回时，只显示通过按钮 -->
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="openRemarkDialog(scope.row)"
          >备注</el-button>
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
        <el-form-item label="姓名" prop="nickName">
          <el-input v-model="remarkForm.nickName" disabled />
        </el-form-item>
        <el-form-item label="备注内容" prop="remarks">
          <el-input
            v-model="remarkForm.remarks"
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
import { getAll, addScore, saveRemark } from "@/api/my/total"; // 请确认saveRemark接口存在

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
      // 年份季度选项
      yearQuarterOptions: [],
      // 备注弹窗相关
      remarkDialogVisible: false,
      remarkForm: {
        id: "",
        nickName: "",
        remarks: ""
      },
      // 备注表单校验规则
      remarkRules: {
        remarks: [
          { required: true, message: "请输入备注内容", trigger: "blur" },
          { max: 500, message: "备注内容不能超过500个字符", trigger: "blur" }
        ]
      }
    };
  },
  created() {
    this.initDefaultQuarter();
    this.generateYearQuarterOptions();
    this.getAll();
  },
  methods: {
    getAll() {
      this.loading = true;
      getAll(this.queryParams).then(response => {
        this.typeList = response.rows;
        this.total = response.total;
        this.loading = false;
      }).catch(() => {
        this.loading = false;
      });
    },
    addSore() {
      this.loading = true;
      addScore(this.queryParams).then(() => {
        this.$message.success("统计成功");
        this.getAll();
      }).catch(() => {
        this.loading = false;
        this.$message.error("统计失败");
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
            value: `${year}Q${quarter}`,  // 修改为与后端接口一致的格式
            label: `${year}年 第${quarter}季度`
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

      // 设置默认值为当前季度
      this.queryParams.yearQuarter = `${currentYear}Q${currentQuarter}`;
    },
    /** 搜索建议按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getAll();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.queryParams.yearQuarter = undefined;
      this.handleQuery();
    },
    // 打开备注弹窗
    openRemarkDialog(row) {
      this.remarkForm = {
        id: row.id,
        nickName: row.nickName || "暂无数据",
        remarks: row.remarks || ""
      };
      this.remarkDialogVisible = true;
    },
    // 重置备注表单
    resetRemarkForm() {
      this.$refs.remarkFormRef?.resetFields();
      this.remarkForm = {
        id: "",
        nickName: "",
        remarks: ""
      };
    },
    // 提交备注
    submitRemark() {
      this.$refs.remarkFormRef.validate((valid) => {
        if (valid) {
          // 调用保存备注接口
          saveRemark({
            id: this.remarkForm.id,
            remarks: this.remarkForm.remarks,
            yearQuarter: this.queryParams.yearQuarter // 传递季度信息
          }).then(() => {
            this.$message.success("备注保存成功");
            this.remarkDialogVisible = false;
            this.getAll(); // 刷新表格数据
          }).catch(() => {
            this.$message.error("备注保存失败");
          });
        }
      });
    }
  }
};
</script>

<style scoped>
.mb8 {
  margin-bottom: 8px;
}
</style>
