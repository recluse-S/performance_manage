<template>
  <div class="app-container">
    <!-- 标题区域 -->
    <div class="title-container">
      <h2 class="title">角色列表</h2>
    </div>

    <!-- 表格区域 - 紧凑布局 -->
    <div class="table-container">
      <el-table
        :data="jobList"
        border
        fit
        style="width: 100%;"
        v-loading="loading"
      >
        <el-table-column type="index" label="序号" width="80" align="center" />
        <el-table-column prop="name" label="角色名称" align="center" />
        <el-table-column prop="rate" label="系数" align="center">
          <template slot-scope="scope">
            <span>{{ scope.row.rate.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="100">
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="text"
              icon="el-icon-edit"
              @click="handleEdit(scope.row)"
            >编辑</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 提示区域 -->
      <div class="tooltip-area" style="margin-top: 15px; padding: 12px; background-color: #f0f7ff; border-radius: 4px; color: #1890ff;">
        <i class="el-icon-info" style="margin-right: 8px;" /> 注意：修改角色系数后，变更将立即生效。若有角色已参与评价，修改系数可能会导致相关评分结果出现变化，请谨慎操作。
      </div>
    </div>

    <!-- 编辑弹窗 -->
    <el-dialog
      title="编辑角色信息"
      :visible.sync="dialogVisible"
      width="400px"
      centered
    >
      <el-form
        :model="formData"
        ref="form"
        label-width="100px"
        size="small"
      >
        <el-form-item
          label="角色名称"
          prop="name"
          :rules="[{ required: true, message: '角色名称不能为空', trigger: 'blur' }]"
        >
          <el-input
            v-model="formData.name"
            placeholder="请输入角色名称"
            disabled
          ></el-input>
        </el-form-item>
        <el-form-item
          label="系数"
          prop="rate"
          :rules="[{ required: true, message: '请输入系数', trigger: 'blur' }]"
        >
          <el-input-number
            v-model="formData.rate"
            :min="0"
            :precision="2"
            placeholder="请输入系数"
          ></el-input-number>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getJob, updateJob } from "@/api/my/work";

export default {
  name: "JobList",
  data() {
    return {
      // 遮罩层
      loading: true,
      // 角色列表
      jobList: [],
      // 弹窗显示状态
      dialogVisible: false,
      // 表单数据
      formData: {
        id: null,
        name: "",
        rate: 1.0
      }
    };
  },
  created() {
    this.getList();
  },
  methods: {
    // 查询角色列表
    getList() {
      this.loading = true;
      getJob().then(response => { // 移除分页参数
        this.jobList = response.data;
        this.loading = false;
      });
    },

    // 编辑
    handleEdit(row) {
      this.formData = { ...row };
      this.dialogVisible = true;
    },

    // 提交表单
    submitForm() {
      this.$refs.form.validate(valid => {
        if (valid) {
          updateJob(this.formData)
            .then(response => {
              this.$message.success("修改成功");
              this.dialogVisible = false;
              this.getList(); // 重新加载列表
            })
            .catch(error => {
              console.error("更新失败:", error);
              this.$message.error("修改失败，请稍后再试");
            });
        }
      });
    }
  }
};
</script>

<style scoped>
.app-container {
  width: 100%;
  padding: 15px;
  box-sizing: border-box;
}

.title-container {
  margin: 15px 0;
}

.title {
  color: #303133;
  margin: 0;
  font-size: 22px;
}

.table-container {
  width: 100%;
  min-width: 450px;
}

/* 表格样式优化 */
::v-deep .el-table {
  width: 100%;
  border-collapse: collapse;
}

/* 优化表格单元格内边距，减少留白 */
::v-deep .el-table th,
::v-deep .el-table td {
  padding: 8px 0;
  white-space: nowrap;
}

/* 调整表头样式 */
::v-deep .el-table__header th {
  background-color: #f5f7fa;
}

/* 为禁用的输入框添加样式，使其更易区分 */
::v-deep .el-input.is-disabled .el-input__inner {
  background-color: #f5f7fa;
  color: #606266;
  cursor: not-allowed;
}

/* 提示区域样式 */
.tooltip-area {
  font-size: 14px;
  line-height: 1.5;
}
</style>
