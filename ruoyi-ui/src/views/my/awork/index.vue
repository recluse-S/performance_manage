<template>
  <div class="app-container">
    <!-- 查询表单 -->
    <el-form
      :model="queryParams"
      ref="queryForm"
      size="small"
      :inline="true"
      label-width="120px"
      v-show="showSearch"
    >
      <el-form-item label="月份筛选">
        <el-date-picker
          v-model="queryParams.yearMonth"
          type="month"
          placeholder="选择年月"
          value-format="yyyy-MM"
          clearable
          style="width: 240px"
        ></el-date-picker>
      </el-form-item>

      <el-form-item label="审核状态">
        <el-select
          v-model="queryParams.status"
          placeholder="选择审核状态"
          clearable
          style="width: 240px"
        >
          <el-option
            v-for="(label, value) in auditStatusOptions"
            :key="value"
            :label="label"
            :value="value"
          ></el-option>
        </el-select>
      </el-form-item>

      <el-form-item label="人员名称">
        <el-input
          v-model="queryParams.user"
          placeholder="请输入人员名称"
          clearable
          style="width: 240px"
        ></el-input>
      </el-form-item>

<!--      &lt;!&ndash; 按钮区 &ndash;&gt;-->
<!--      <el-row :gutter="10" class="mb8">-->
<!--        <el-col :span="1.5">-->
<!--          <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleExportVertical">导出</el-button>-->
<!--        </el-col>-->
<!--&lt;!&ndash;        <el-col :span="1.5">&ndash;&gt;-->
<!--&lt;!&ndash;          <el-button  type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate" v-hasPermi="['my:performance:bgs']">修改</el-button>&ndash;&gt;-->
<!--&lt;!&ndash;        </el-col>&ndash;&gt;-->
<!--        <right-toolbar :showSearch.sync="showSearch" @queryTable="getList" />-->
<!--      </el-row>-->

      <!-- 项目名称搜索 -->
      <el-form-item label="项目名称">
        <el-input
          v-model="queryParams.projectName"
          placeholder="请输入项目名称"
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

    <!-- 工具栏 -->
    <el-row :gutter="10" class="mb8">
      <right-toolbar
        :showSearch.sync="showSearch"
        @queryTable="getList"
      ></right-toolbar>
    </el-row>

    <!-- 表格 -->
    <el-table
      v-loading="loading"
      :data="typeList"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column
        label="ID"
        align="center"
        prop="id"
      />
      <el-table-column
        label="年月"
        align="center"
        prop="yearMonth"
      />
      <el-table-column
        label="姓名"
        align="center"
        prop="user"
      />
      <el-table-column
        label="详情"
        align="center"
        prop="projectName"
      />
      <el-table-column
        label="工作天数"
        align="center"
        prop="day"
      />
      <el-table-column
        label="审核状态"
        align="center"
      >
        <template slot-scope="scope">
          <!-- 使用 el-tag 显示状态 -->
          <el-tag :type="getAuditStatusType(scope.row.status)">
            {{ getAuditStatusText(scope.row.status) }}
          </el-tag>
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
            v-if="parseInt(scope.row.status) === 3"
            size="mini"
            type="success"
            icon="el-icon-check"
            @click="approveItem(scope.row.id)"
          >通过</el-button>
          <!-- 审核状态为已通过时，只显示驳回按钮 -->
          <el-button
            v-if="parseInt(scope.row.status) === 2"
            size="mini"
            type="danger"
            icon="el-icon-refresh-left"
            @click="rejectItem(scope.row.id)"
          >驳回</el-button>
          <!-- 审核状态为未审核时，显示驳回和通过按钮 -->
          <el-button
            v-if="parseInt(scope.row.status) === 1"
            size="mini"
            type="danger"
            icon="el-icon-refresh-left"
            @click="rejectItem(scope.row.id)"
          >驳回</el-button>
          <el-button
            v-if="parseInt(scope.row.status) === 1"
            size="mini"
            type="success"
            icon="el-icon-check"
            @click="approveItem(scope.row.id)"
          >通过</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />
  </div>
</template>

<script>
import { getGroupedDeployedDay, reject, approve } from '@/api/my/work';

export default {
  data() {
    return {
      // 遮罩层
      loading: true,
      // 表格数据
      typeList: [],
      // 总条数
      total: 0,
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        yearMonth: undefined,
        status: undefined,
        user: undefined,
        projectName: undefined // 项目名称搜索参数
      },
      // 审核状态选项
      auditStatusOptions: {
        1: '未审核',
        2: '已通过',
        3: '已驳回'
      }
    };
  },
  created() {
    this.getList();
  },
  methods: {
    // 获取审核状态文本
    getAuditStatusText(status) {
      return this.auditStatusOptions[parseInt(status)] || '未知状态';
    },
    // 获取审核状态类型（用于 el-tag 的 type 属性）
    getAuditStatusType(status) {
      const statusTypeMap = {
        1: 'info',
        2: 'success',
        3: 'danger'
      };
      return statusTypeMap[parseInt(status)] || 'info';
    },
    // 获取数据列表
    getList() {
      this.loading = true;
      getGroupedDeployedDay(this.queryParams).then(response => {
        this.typeList = response.rows.map(item => ({
          id: item.id,
          yearMonth: item.yearMonth || '',
          department: item.department || '',
          status: item.status || 1,
          user: item.user || '',
          day: item.day || 0,
          projectName: item.projectName || ''
        }));
        this.total = response.total;
        this.loading = false;
      }).catch(() => {
        this.loading = false;
      });
    },
    // 处理查询
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },

    // 重置查询
    resetQuery() {
      this.resetForm("queryForm");
      this.queryParams = {
        pageNum: 1,
        pageSize: 10,
        yearMonth: undefined,
        status: undefined,
        user: undefined,
        projectName: undefined
      };
      this.getList();
    },
    // 重置表单
    resetForm(formName) {
      if (this.$refs[formName]) {
        this.$refs[formName].resetFields();
      }
    },
    // 驳回项目
    rejectItem(id) {
      this.$confirm('确定要驳回此项目吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        reject(id).then(response => {
          this.$message.success('驳回成功');
          this.getList(); // 刷新数据
        }).catch(error => {
          console.error('驳回失败:', error);
          this.$message.error('驳回失败');
        });
      });
    },
    // 通过项目
    approveItem(id) {
      this.$confirm('确定要通过此项目吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'success'
      }).then(() => {
        approve(id).then(response => {
          this.$message.success('通过成功');
          this.getList(); // 刷新数据
        }).catch(error => {
          console.error('通过失败:', error);
          this.$message.error('通过失败');
        });
      });
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id);
      this.single = selection.length !== 1;
      this.multiple = !selection.length;
    }
  }
};
</script>

<style scoped>
/* 保持原有样式 */
.no-data-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 200px;
  width: 100%;
}
</style>
