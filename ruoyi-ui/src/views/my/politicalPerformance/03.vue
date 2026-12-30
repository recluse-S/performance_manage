<template>
  <div class="app-container">
    <el-card>
      <!-- 搜索过滤区域 -->
      <div class="filter-container">
        <el-input v-model="listQuery.search" placeholder="搜索姓名" style="width: 200px" clearable
          @keyup.enter.native="handleFilter" />
        <el-button type="primary" icon="el-icon-search" style="margin-left: 10px" @click="handleFilter">
          搜索
        </el-button>
      </div>

      <!-- 人员列表表格 -->
      <el-table :data="userList" v-loading="loading" style="width: 100%" row-key="userId">
        <el-table-column prop="userName" label="姓名" />
        <el-table-column prop="deptName" label="部门" />
        <el-table-column label="操作" width="120">
          <template slot-scope="scope">
            <el-button type="primary" size="small" @click="openAssessDialog(scope.row)">
              打分
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页组件 -->
      <pagination v-show="total > 0" :total="total" :page.sync="listQuery.page" :limit.sync="listQuery.limit"
        @pagination="getList" />

      <!-- 评分对话框 -->
      <el-dialog title="政治表现评分" :visible.sync="dialogVisible">
        <el-form :model="form" :rules="rules" ref="formRef">
          <el-form-item label="基础分" prop="baseScore">
            <el-input-number :value="30" disabled />
          </el-form-item>
          <el-form-item label="扣分说明" prop="explanation">
            <el-input v-model="form.explanation" type="textarea" :rows="4" placeholder="请输入扣分原因（如有扣分必须填写说明）" />
          </el-form-item>
          <el-form-item label="实际得分" prop="core">
            <el-input-number v-model="form.core" :min="0" :max="30" :precision="0" controls-position="right" />
          </el-form-item>
        </el-form>
        <div slot="footer" class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitAssess">提交</el-button>
        </div>
      </el-dialog>
    </el-card>
  </div>
</template>

<script>
import Pagination from '@/components/Pagination'
import { getAssessList, addAssess } from '@/api/my/politicalPerformance'

export default {
  components: { Pagination },
  data() {
    return {
      // 分页查询参数
      listQuery: {
        page: 1,
        limit: 10,
        search: ''
      },

      // 表格数据
      userList: [],
      total: 0,
      loading: false,

      // 对话框相关
      dialogVisible: false,
      form: {
        userId: null,
        core: 30,
        explanation: ''
      },

      // 验证规则
      rules: {
        explanation: [
          {
            validator: (rule, value, callback) => {
              if (this.form.core < 30 && !value?.trim()) {
                callback(new Error('存在扣分时必须填写说明'))
              } else {
                callback()
              }
            },
            trigger: 'blur'
          }
        ],
        core: [
          { required: true, message: '请输入实际得分', trigger: 'blur' }
        ]
      }
    }
  },
  methods: {
    // 获取分页数据
    async getList() {
      try {
        this.loading = true
        const res = await getAssessList(this.listQuery)
        this.userList = res.data.rows
        this.total = res.data.total
      } catch (error) {
        console.error(error)
      } finally {
        this.loading = false
      }
    },

    // 处理搜索
    handleFilter() {
      this.listQuery.page = 1
      this.getList()
    },

    // 打开评分对话框
    openAssessDialog(user) {
      this.form = {
        userId: user.userId,
        core: 30,
        explanation: ''
      }
      this.dialogVisible = true
      this.$nextTick(() => {
        this.$refs.formRef.clearValidate()
      })
    },

    // 提交评分
    async submitAssess() {
      try {
        await this.$refs.formRef.validate()
        await addAssess(this.form)
        this.$message.success('评分成功')
        this.dialogVisible = false
        this.getList() // 刷新列表
      } catch (error) {
        console.error('提交失败:', error)
      }
    }
  },
  mounted() {
    this.getList()
  }
}
</script>

<style lang="less" scoped>
.filter-container {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
}

.el-table {
  margin-top: 20px;
}

.el-dialog {
  .el-input-number {
    width: 200px;
  }

  .el-textarea {
    width: 80%;
  }
}
</style>
