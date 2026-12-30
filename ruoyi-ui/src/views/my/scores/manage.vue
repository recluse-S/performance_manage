<template>
  <div class="app-container">

    <el-dialog 
      :visible.sync="dialogVisible" 
      width="50%"
    >
      <el-form ref="form" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="类别" prop="category">
          <el-input v-model="form.category" placeholder="请输入类别" />
        </el-form-item>
        <el-form-item label="级别" prop="level">
          <el-input v-model="form.level" placeholder="请输入级别" />
        </el-form-item>
        <el-form-item label="分值" prop="points">
          <el-input-number 
            v-model="form.points" 
            :min="-100" 
            :max="100"
            :step="0.5"
            :precision="1"
            controls-position="right"
          />
        </el-form-item>
        <el-form-item label="归口科室" prop="deptNames">
          <el-select 
            v-model="form.deptNames" 
            placeholder="请选择归口科室"
            filterable
            clearable
            multiple
            style="width: 100%"
          >
            <el-option
              v-for="dept in deptOptions"
              :key="dept.deptId"
              :label="dept.deptName"
              :value="dept.deptName"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="定性（正向）" prop="incidentPositive">
          <el-input v-model="form.incidentPositive" placeholder="请输入正向定性描述" />
        </el-form-item>
        <el-form-item label="定性（负向）" prop="incidentNegative">
          <el-input v-model="form.incidentNegative" placeholder="请输入负向定性描述" />
        </el-form-item>
        <el-form-item label="年度指标" prop="isAnnual">
          <el-radio-group v-model="form.isAnnual">
            <el-radio label="1">是</el-radio>
            <el-radio label="0">否</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </span>
    </el-dialog>

    <!-- 搜索表单 -->
    <div class="search-container" style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px;">
      <!-- 搜索表单 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="类别">
          <el-input v-model="searchForm.category" placeholder="请输入类别" clearable />
        </el-form-item>
        <el-form-item label="归口科室">
          <el-input v-model="searchForm.deptName" placeholder="请输入归口科室" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    
      <!-- 新增按钮 -->
      <el-button 
        type="primary" 
        @click="handleCreate"
        icon="el-icon-plus"
        style="margin-left: 20px;"
      >
        新增加扣分项
      </el-button>
    </div>

    <!-- 数据表格 -->
    <div>
      <el-table 
        :data="tableData" 
        style="width: 100%; margin-top: 20px;" 
        v-loading="loading" 
        border
        highlight-current-row
      >
        <el-table-column prop="code" label="编码" align="center" width="60"/>
        <el-table-column prop="category" label="类别" align="center" width="120"/>
        <el-table-column prop="level" label="级别" align="center" />
        <el-table-column prop="points" label="分值" align="center" width="80"/>
        <el-table-column prop="deptName" label="归口科室" align="center" width="160"/>
        <el-table-column prop="incidentPositive" label="定性（正向）" align="center" />
        <el-table-column prop="incidentNegative" label="定性（负向）" align="center" />
        <el-table-column prop="isAnnual" label="是否为年度指标" align="center" width="120">
          <template #default="{row}">
            <el-tag :type="row.isAnnual === '1' ? 'success' : 'info'">
              {{ row.isAnnual === '1' ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 操作栏 -->
        <el-table-column label="操作" align="center" width="160" class-name="small-padding fixed-width">
          <template #default="{row}">
            <el-button
              type="text"
              size="small"
              @click="handleEdit(row)"
              icon="el-icon-edit"
            >修改</el-button>
            <el-button
              type="text"
              size="small"
              @click="handleDelete(row)"
              icon="el-icon-delete"
            >删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页器 -->
    <div class="pagination-container">
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="pagination.currentPage"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="pagination.pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="pagination.total"
        :background="true"
      />
    </div>
  </div>
</template>

<script>
import {getAdjustmentIndexList, 
        addAdjustmentItem, 
        getDeptList, 
        deleteAdjustmentItem,
        updateAdjustmentItem} from '@/api/scores/scoreAdjustment'

export default {
  name: "ScoreAdjustmentIndex",
  data() {
    return {
      // 对话框相关
      dialogVisible: false,
      // 表格数据
      tableData: [],
      // 部门下拉选项
      deptOptions: [],
      // 搜索表单
      searchForm: {
        category: '',
        deptName: ''
      },
      dialogType: 'create', // 'create'或'edit'
      editId: null, // 当前编辑的ID
      // 分页信息
      pagination: {
        currentPage: 1,
        pageSize: 10,
        total: 0
      },
      // 加载状态
      loading: false,
      form: {
        category: '',
        level: '',
        points: 0,
        deptName: '',
        incidentPositive: '',
        incidentNegative: '',
        isAnnual: '0'
      },
      rules: {
        category: [{ required: true, message: '请输入类别', trigger: 'blur' }],
        level: [{ required: true, message: '请输入级别', trigger: 'blur' }],
        points: [{ required: true, message: '请输入分值', trigger: 'blur' }],
        deptName: [{ required: true, message: '请输入归口科室', trigger: 'blur' }]
      }
    }
  },

  created() {
    this.getList();
    this.getDeptOptions();
  },
  
  methods: {
    // 获取列表数据
    async getList() {
      this.loading = true;
      try {
        const params = {
          pageNum: this.pagination.currentPage,
          pageSize: this.pagination.pageSize,
          category: this.searchForm.category,
          deptName: this.searchForm.deptName
        };
        const response = await getAdjustmentIndexList(params);
        this.tableData = response.rows;
        this.pagination.total = response.total;
      } catch (error) {
        console.error('获取列表失败:', error);
        this.$message.error('获取列表失败');
      } finally {
        this.loading = false;
      }
    },

    // 获取部门下拉选项
    async getDeptOptions() {
      try {
        const response = await getDeptList();
        // 修改这里，因为接口返回的数据在response.rows中
        this.deptOptions = response.rows || [];
      } catch (error) {
        console.error('获取部门列表失败:', error);
        this.$message.error('获取部门列表失败');
      }
    },

    // 处理搜索
    handleSearch() {
      this.pagination.currentPage = 1; // 重置到第一页
      this.getList();
    },

    // 重置搜索
    resetSearch() {
      this.searchForm = {
        category: '',
        deptName: ''
      };
      this.handleSearch();
    },

    // 处理分页大小变化
    handleSizeChange(val) {
      this.pagination.pageSize = val;
      this.pagination.currentPage = 1; // 重置到第一页
      this.getList();
    },

    // 处理当前页变化
    handleCurrentChange(val) {
      this.pagination.currentPage = val;
      this.getList();
    },

// 打开新增对话框
handleCreate() {
  this.dialogType = 'create'; // 明确设置为新增模式
  this.editId = null; // 清空编辑ID
  this.dialogVisible = true;
  this.$nextTick(() => {
    this.$refs.form.resetFields();
    // 完全清空表单数据（避免残留编辑时的数据）
    this.form = {
      category: '',
      level: '',
      points: 0,
      deptNames: [],
      incidentPositive: '',
      incidentNegative: '',
      isAnnual: '0'
    };
  });
},

// 编辑
handleEdit(row) {
  this.dialogType = 'edit';
  this.editId = row.code; // 记录当前编辑的ID
  this.dialogVisible = true;
  // 回显数据
  this.$nextTick(() => {
    this.form = {
      category: row.category,
      level: row.level,
      points: parseFloat(row.points),
      deptNames: row.deptName ? row.deptName.split('、') : [],
      incidentPositive: row.incidentPositive,
      incidentNegative: row.incidentNegative,
      isAnnual: row.isAnnual
    };
  });
},

    // 新增
    async submitForm() {
      this.$refs.form.validate(async valid => {
        if (valid) {
          try {
            if (this.dialogType === 'create') {
              await addAdjustmentItem(this.form);
              this.$message.success('新增成功');
            } else {
              await updateAdjustmentItem({
                ...this.form,
                code: this.editId
              });
              this.$message.success('修改成功');
            }
            this.dialogVisible = false;
            this.getList(); // 刷新列表
          } catch (error) {
            console.error('操作失败:', error);
            this.$message.error('操作失败');
          }
        }
      });
    },

    // 处理删除
    async handleDelete(row) {
      try {
        await this.$confirm('确认要删除该加扣分项吗?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        });

        // 调用删除API
        await deleteAdjustmentItem(row.code); // 假设每条记录有id字段
        this.$message.success('删除成功');
        this.getList(); // 刷新列表
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除失败:', error);
          this.$message.error('删除失败');
        }
      }
    }
  }
}
</script>

<style scoped>
.app-container {
  padding: 20px;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.el-table {
  margin-top: 20px;
}
</style>