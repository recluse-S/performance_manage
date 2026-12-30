<template>
  <div class="app-container">
    <!-- 操作按钮 -->
    <div class="operation-container">
      <el-button
        type="success"
        icon="el-icon-plus"
        @click="showAddDialog"
        v-if="deptId !== 1"
      > 新增加扣分 </el-button>
    </div>

    <!-- 数据表格 -->
    <el-table
      :data="tableData"
      style="width: 100%"
      v-loading="loading"
      element-loading-text="数据加载中"
    >
      <el-table-column prop="userName" label="姓名" align="center" />
      <el-table-column prop="yearQuarter" label="考核季度" align="center" />
      <el-table-column prop="deptName" label="归口科室" align="center" />
      <el-table-column prop="category" label="类别" align="center" />
      <el-table-column prop="level" label="级别" align="center" />
      <el-table-column prop="points" label="分值" align="center">
        <template #default="{row}">
          <span :class="{'positive-points': row.points > 0, 'negative-points': row.points < 0}">
            {{ row.points }}
          </span>
        </template>
      </el-table-column>

      <el-table-column label="操作" width="180" fixed="right" align="center">
        <template #default="{row}">
          <el-button
            type="text"
            @click="ToDetail(row)"
          >详情</el-button>
          <el-button
            v-if="deptName === row.deptName || deptId === 203 || deptId === 103"
            type="text"
            @click="handleDelete(row)"
            style="color: #f56c6c"
          >删除</el-button>
          <el-button
            v-if="deptName === row.deptName || deptId === 203"
            type="text"
            @click="handleEdit(row)"
          >编辑</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增对话框 -->
    <el-dialog
      title="新增加扣分项"
      :visible.sync="addDialogVisible"
      width="50%"
      @close="resetAddForm"
    >
      <el-form
        ref="addForm"
        :model="addFormData"
        :rules="addRules"
        label-width="120px"
      >
        <el-form-item label="考核季度">
          <el-input
            v-model="yearQuarter"
            placeholder="考核季度"
            disabled
          />
        </el-form-item>

        <el-form-item label="加扣分项" prop="parentId">
          <div class="cascader-container">
            <el-select
              v-model="addFormData.parentId"
              placeholder="请选择类别"
              clearable
              @change="handleParentChange"
              style="width: 48%; margin-right: 4%"
            >
              <el-option
                v-for="item in adjustmentOptions"
                :key="item.id"
                :label="item.category"
                :value="item.id"
              />
            </el-select>

            <el-select
              v-model="addFormData.itemCode"
              placeholder="请选择具体项"
              clearable
              :disabled="!addFormData.parentId"
              style="width: 48%"
              @change="handleChildChange"
            >
              <el-option
                v-for="child in childOptions"
                :key="child.code"
                :label="child.level"
                :value="child.code"
              />
            </el-select>
          </div>
        </el-form-item>

        <el-form-item label="分值" prop="points">
          <el-input-number
            v-model="addFormData.points"
            :precision="3"
            :step="0.1"
            :min="-100"
            :max="100"
          />
        </el-form-item>

        <el-form-item label="原因说明" prop="reason">
          <el-input
            v-model="addFormData.reason"
            type="textarea"
            :rows="3"
            placeholder="请输入加扣分原因"
          />
        </el-form-item>

        <el-form-item label="证明材料">
          <FileUpload
            v-model="addFormData.evidenceUrl"
            :file-size="5"
            :limit="1"
            :file-type="['pdf', 'doc', 'docx']"
          />
        </el-form-item>
      </el-form>

      <span slot="footer" class="dialog-footer">
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAddForm">确定</el-button>
      </span>

    </el-dialog>

    <!-- 编辑对话框 -->
    <el-dialog
      title="编辑加扣分项"
      :visible.sync="editDialogVisible"
      width="50%"
      @close="resetEditForm"
    >
      <el-form
        ref="editForm"
        :model="editFormData"
        :rules="editRules"
        label-width="120px"
      >
        <el-form-item label="姓名">
          <el-input v-model="editFormData.userName" disabled />
        </el-form-item>

        <el-form-item label="考核季度">
          <el-input v-model="editFormData.yearQuarter" disabled />
        </el-form-item>

        <el-form-item label="类别">
          <el-input v-model="editFormData.category" disabled />
        </el-form-item>

        <el-form-item label="级别">
          <el-input v-model="editFormData.level" disabled />
        </el-form-item>

        <el-form-item label="分值" prop="points">
          <el-input-number
            v-model="editFormData.points"
            :precision="1"
            :step="0.1"
            :min="-100"
            :max="100"
          />
        </el-form-item>

        <el-form-item label="原因说明" prop="reason">
          <el-input
            v-model="editFormData.reason"
            type="textarea"
            :rows="3"
            placeholder="请输入加扣分原因"
          />
        </el-form-item>

      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEditForm">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import {
  getAdjustmentStatisticsDetail,
  insertAdjustment,
  deleteAdjustment,
  updateAdjustment,
  getAdjustmentDetail,
  getAdjustment
} from '@/api/scores/scoreAdjustment'
import { getInfo } from '@/api/login'

export default {
  name: 'ScoreAdjustment',
  data() {
    return {
      deptId: 0,
      deptName: null,
      employeeId: null,
      yearQuarter: '',

      // 表格数据
      tableData: [],
      loading: false,

      // 新增相关
      addDialogVisible: false,
      adjustmentOptions: [],
      childOptions: [],
      addFormData: {
        parentId: '',
        itemCode: '',
        points: 0,
        reason: '',
        evidenceUrl: null
      },
      addRules: {
        parentId: [
          { required: true, message: '请选择加扣分项', trigger: 'change' }
        ],
        itemCode: [
          { required: true, message: '请选择具体项', trigger: 'change' }
        ],
        points: [
          { required: true, message: '请输入分值', trigger: 'blur' }
        ],
        reason: [
          { required: true, message: '请输入原因说明', trigger: 'blur' }
        ]
      },

      // 编辑相关
      editDialogVisible: false,
      editFormData: {
        id: null,
        userName: '',
        yearQuarter: '',
        category: '',
        level: '',
        points: 0
      },
      editRules: {
        points: [
          { required: true, message: '请输入分值', trigger: 'blur' }
        ]
      }
    }
  },

  created() {
    this.employeeId = this.$route.query.employeeId;
    this.yearQuarter = this.$route.query.yearQuarter;
    this.loadEditData();
    this.loadAdjustments();
    this.getUserInfo();
  },

  methods: {
    getUserInfo() {
      getInfo().then(response => {
        this.deptId = response.user.dept.deptId
        this.deptName = response.user.dept.deptName
      })
    },

    async loadEditData() {
      this.loading = true;
      try {
        const response = await getAdjustmentStatisticsDetail(this.yearQuarter, this.employeeId);
        if (response.code === 200) {
          this.tableData = response.rows || [];
        } else {
          this.$message.error(response.msg || '获取数据失败');
        }
      } catch (error) {
        console.error('加载数据失败:', error);
        this.$message.error('加载数据失败，请重试');
      } finally {
        this.loading = false;
      }
    },

    async loadAdjustments() {
      try {
        const res = await getAdjustment();
        if (res.code === 200 && Array.isArray(res.data)) {
          this.adjustmentOptions = res.data;
        } else {
          this.$message.error(res.msg || '加载类别失败');
        }
      } catch (error) {
        console.error('加载类别失败:', error);
        this.$message.error('加载类别失败');
      }
    },

    async handleParentChange(parentId) {
      this.childOptions = [];
      this.addFormData.itemCode = '';
      this.addFormData.points = 0;

      if (parentId) {
        try {
          const res = await getAdjustmentDetail(parentId);
          if (res.code === 200 && Array.isArray(res.data)) {
            this.childOptions = res.data.map(item => ({
              code: item.code,
              level: item.level,
              points: item.points
            }));
          }
        } catch (error) {
          console.error('加载具体项失败:', error);
          this.$message.error('加载具体项失败');
        }
      }
    },

    handleChildChange(itemCode) {
      if (itemCode) {
        const selectedChild = this.childOptions.find(child => child.code === itemCode);
        if (selectedChild) {
          this.addFormData.points = parseFloat(selectedChild.points.toFixed(3)); // 确保保留三位小数
        }
      } else {
        this.addFormData.points = 0;
      }
    },

    showAddDialog() {
      this.addDialogVisible = true;
    },

    handleEdit(row) {
      this.editFormData = {
        id: row.id,
        userName: row.userName,
        yearQuarter: row.yearQuarter,
        category: row.category,
        level: row.level,
        points: row.points,
        reason: row.reason,
      };
      this.editDialogVisible = true;
    },

    submitAddForm() {
      this.$refs.addForm.validate(async valid => {
        if (valid) {
          try {
            const userInfo = this.$store.state.user;
            const formData = {
              ...this.addFormData,
              points: parseFloat(this.addFormData.points.toFixed(3)),
              employeeId: this.employeeId,
              yearQuarter: this.yearQuarter,
              departmentId: userInfo.deptId
            };

            await insertAdjustment(formData);
            this.$message.success('添加成功');
            this.addDialogVisible = false;
            this.loadEditData();
          } catch (error) {
            this.$message.error(`添加失败: ${error.message}`);
          }
        }
      });
    },

    submitEditForm() {
      this.$refs.editForm.validate(async valid => {
        if (valid) {
          try {
            const userInfo = this.$store.state.user;
            const formData = {
              id: this.editFormData.id,
              points: this.editFormData.points,
              reason: this.editFormData.reason,
              departmentId: userInfo.deptId
            };

            await updateAdjustment(formData);
            this.$message.success('更新成功');
            this.editDialogVisible = false;
            this.loadEditData();
          } catch (error) {
            this.$message.error(`更新失败: ${error.message}`);
          }
        }
      });
    },

    resetAddForm() {
      this.$refs.addForm.resetFields();
      this.addFormData = {
        parentId: '',
        itemCode: '',
        points: 0,
        reason: '',
        evidenceUrl: null
      };
    },

    resetEditForm() {
      this.$refs.editForm.resetFields();
      this.editFormData = {
        id: null,
        userName: '',
        yearQuarter: '',
        category: '',
        level: '',
        points: 0
      };
    },

    handleDelete(row) {
      this.$confirm('确认删除该加扣分记录吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await deleteAdjustment(row.id);
          this.$message.success('删除成功');
          this.loadEditData();
        } catch (error) {
          this.$message.error(`删除失败: ${error.message}`);
        }
      }).catch(() => {
        this.$message.info('已取消删除');
      });
    },

    ToDetail(row) {
      this.$router.push({
        path: '/scores/adjustDetail',
        query: { id: row.id }
      });
    }
  }
}
</script>

<style scoped>
.app-container {
  padding: 20px;
}

.operation-container {
  margin-bottom: 20px;
}

.positive-points {
  color: #67c23a;
  font-weight: bold;
}

.negative-points {
  color: #f56c6c;
  font-weight: bold;
}

.cascader-container {
  display: flex;
  justify-content: space-between;
}
</style>
