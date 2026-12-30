<template>
  <div class="app-container">
    <!-- 搜索区 -->
    <el-form
      :inline="true"
      :model="queryParams"
      ref="queryForm"
      size="small"
      v-show="showSearch"
      label-width="80px"
    >
      <el-form-item label="督查月份" prop="inspectorMonth">
        <el-date-picker
          v-model="queryParams.inspectorMonth"
          type="month"
          value-format="yyyy-MM"
          placeholder="选择月份"
          style="width: 180px"
        />
      </el-form-item>
      <!-- 是否办结 -->
      <el-form-item label="是否办结" prop="status">
        <el-select v-model="queryParams.status"
                   clearable
                   placeholder="请选择"
                   style="width: 120px">
          <el-option label="已办结" value="已办结" />
          <el-option label="未办结" value="未办结" />
        </el-select>
      </el-form-item>

      <el-form-item label="分管领导" prop="leader">
        <el-input
          v-model="queryParams.leader"
          placeholder="请输入"
          clearable
          style="width: 180px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item label="牵头科室" prop="department">
        <el-select v-model="queryParams.department" clearable filterable placeholder="请选择" style="width: 180px">
          <el-option
            v-for="d in deptOptions"
            :key="d.deptId"
            :label="d.deptName"
            :value="d.deptName"
          />
        </el-select>
      </el-form-item>

      <!-- 参与单位 多选 -->
      <el-form-item label="参与单位" prop="units">
        <el-select
          v-model="queryParams.units"
          multiple
          clearable
          filterable
          placeholder="请选择"
          style="width: 220px"
        >
          <el-option
            v-for="d in deptOptions"
            :key="d.deptId"
            :label="d.deptName"
            :value="d.deptName"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="承办人员" prop="undertaker">
        <el-input
          v-model="queryParams.undertaker"
          placeholder="请输入"
          clearable
          style="width: 180px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item label="亮牌结果" prop="result">
        <el-select v-model="queryParams.result" clearable placeholder="请选择" style="width: 120px">
          <el-option label="红牌" value="红牌" />
          <el-option label="黄牌" value="黄牌" />
          <el-option label="绿牌" value="绿牌" />
        </el-select>
      </el-form-item>

      <!-- 工作类别下拉框（与部门样式一致） -->
      <el-form-item label="工作类别" prop="kinds">
        <el-select
          v-model="queryParams.kinds"
          clearable
          filterable
          placeholder="请选择工作类别"
          style="width: 180px"
        >
          <el-option
            v-for="category in categoryList"
            :key="category.id"
            :label="category.name"
            :value="category.name"
          />
        </el-select>
      </el-form-item>

      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 按钮区 -->
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['my:performance']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button  type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate" v-hasPermi="['my:performance:bgs']">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete" v-hasPermi="['my:performance:bgs']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" v-hasPermi="['my:performance']">导出</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="el-icon-upload" size="mini" @click="handleImport">导入</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-sort" size="mini" @click="openCategoryDialog" v-hasPermi="['system:post:add']">工作类别</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList" />
    </el-row>

    <!-- 表格 -->
    <el-table v-loading="loading" :data="typeList" @selection-change="handleSelectionChange" row-key="id">
      <el-table-column
        v-hasPermi="['my:performance:bgs']"
        type="selection"
        width="55"
        align="center"
        reserve-selection
      />
      <el-table-column label="工作类别" align="center" prop="kinds" width="120" :show-overflow-tooltip="true" />
      <el-table-column
        label="序号"
        type="index"
        align="center"
        width="60"
        :index="indexMethod" />
      <el-table-column label="事项" align="center" prop="matters" :show-overflow-tooltip="true" />
      <el-table-column label="督查月份" align="center" prop="inspectorMonth" width="100" />
      <el-table-column label="目标任务" align="center" prop="goal" width="180" :show-overflow-tooltip="true" />
      <el-table-column label="当月进展" align="center" prop="progress" width="180" :show-overflow-tooltip="true" />
      <el-table-column label="下月计划" align="center" prop="promote" width="180" :show-overflow-tooltip="true" />
      <el-table-column label="完成时间" align="center" prop="finishTime" width="110" />
      <el-table-column label="分管领导" align="center" prop="leader" width="120" />
      <el-table-column label="牵头科室" align="center" prop="department" width="120" />
      <!-- 参与单位 多选回显 -->
      <el-table-column label="参与单位" align="center" prop="units" width="200" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          {{ scope.row.units || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="承办人员" align="center" prop="undertaker" width="120" />
      <el-table-column label="是否办结" align="center" prop="status" width="90" />
      <el-table-column label="亮牌结果" align="center" width="90">
        <template slot-scope="scope">
          <span :class="getLabelClass(scope.row.result)">{{ scope.row.result || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="180" fixed="right">
        <template slot-scope="scope">
          <el-button
            v-if="scope.row.updateStatus === 2 && (scope.row.department === deptId || $store.state.user.id === 1 || deptId==='办公室')"
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['my:performance']"
          >修改</el-button>
          <el-button   v-if="scope.row.updateStatus === 2 && (scope.row.department === deptId || $store.state.user.id === 1 || deptId==='办公室')" size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['my:performance']">删除</el-button>
          <el-button v-if="scope.row.updateStatus === 2 && scope.row.status === '未办结'  && (scope.row.department === deptId || $store.state.user.id === 1 || deptId==='办公室')" size="mini" type="text" icon="el-icon-check" @click="upstatus(scope.row)" v-hasPermi="['my:performance']">办结</el-button>
          <el-button v-if="scope.row.updateStatus === 2 &&scope.row.status === '已办结' && (scope.row.department === deptId || $store.state.user.id === 1 || deptId==='办公室')" size="mini" type="text" icon="el-icon-close" @click="downstatus(scope.row)" v-hasPermi="['my:performance']">未办</el-button>
          <el-button size="mini" type="text" icon="el-icon-view" @click="handleView(scope.row)">详情</el-button>
          <el-button size="mini" type="text" icon="el-icon-medal" @click="handleBrightCard(scope.row)" v-hasPermi="['my:performance:bgs']">亮牌</el-button>
          <el-button
            v-if="scope.row.updateStatus === 1 "
            size="mini"
            type="text"
            icon="el-icon-refresh"
            @click="enableUpdate(scope.row)"
            v-hasPermi="['my:performance:bgs']"
          >启用</el-button>
          <el-button
            v-if="scope.row.updateStatus === 2 "
            size="mini"
            type="text"
            icon="el-icon-remove"
            @click="disableUpdate(scope.row)"
            v-hasPermi="['my:performance:bgs']"
          >禁用</el-button>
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

    <!-- 新增/修改弹窗 -->
    <el-dialog :title="title" :visible.sync="open" width="900px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="130px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="事项" prop="matters">
              <el-input v-model="form.matters" type="textarea" :rows="3" placeholder="请输入" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="督查月份" prop="inspectorMonth">
              <el-date-picker v-model="form.inspectorMonth" type="month" value-format="yyyy-MM" placeholder="选择月份" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
          <el-col :span="12">
            <el-form-item label="目标任务及节点" prop="goal">
              <el-input v-model="form.goal" type="textarea" :rows="3" placeholder="请输入" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <!-- 工作类别下拉框（与部门样式一致） -->
            <el-form-item label="工作类别" prop="kinds">
              <el-select
                v-model="form.kinds"
                clearable
                filterable
                placeholder="请选择工作类别"
                style="width: 100%"
              >
                <el-option
                  v-for="category in categoryList"
                  :key="category.id"
                  :label="category.name"
                  :value="category.name"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="完成时间" prop="finishTime">
              <el-date-picker v-model="form.finishTime" type="date" value-format="yyyy-MM-dd" placeholder="选择日期" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
          <el-col :span="12">
            <el-form-item label="当月进展情况" prop="progress">
              <el-input v-model="form.progress" type="textarea" :rows="3" placeholder="请输入" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="下月推进计划" prop="promote">
              <el-input v-model="form.promote" type="textarea" :rows="3" placeholder="请输入" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
          <el-col :span="12">
            <el-form-item label="分管领导" prop="leader">
              <el-input v-model="form.leader" placeholder="请输入" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="牵头科室" prop="department">
              <el-select v-model="form.department" clearable filterable placeholder="请选择" style="width: 100%">
                <el-option v-for="d in deptOptions" :key="d.deptId" :label="d.deptName" :value="d.deptName" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
          <el-col :span="12">
            <!-- 参与单位 多选 -->
            <el-form-item label="参与单位" prop="units">
              <el-select
                v-model="form.units"
                multiple
                clearable
                filterable
                placeholder="请选择"
                style="width: 100%"
              >
                <el-option v-for="d in deptOptions" :key="d.deptId" :label="d.deptName" :value="d.deptName" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="具体承办人员" prop="undertaker">
              <el-input v-model="form.undertaker" placeholder="请输入" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <div slot="footer" class="dialog-footer">
        <el-button type="success" icon="el-icon-upload" @click="handleSingleImport">导入</el-button>
        <el-button @click="cancel">取 消</el-button>
        <el-button type="primary" @click="submitForm">确 定</el-button>
      </div>
    </el-dialog>

    <!-- 详情弹窗 -->
    <el-dialog title="台账详情" :visible.sync="detailOpen" width="900px" append-to-body>
      <el-form label-width="130px" class="detail-form">
        <el-row>
          <el-col :span="12">
            <el-form-item label="事项：" style="margin-bottom: 0">{{ detailForm.matters || '-' }}</el-form-item>
            <el-form-item label="督查月份：" style="margin-bottom: 0">{{ detailForm.inspectorMonth || '-' }}</el-form-item>
            <el-form-item label="目标任务：" style="margin-bottom: 0">{{ detailForm.goal || '-' }}</el-form-item>
            <el-form-item label="当月进展：" style="margin-bottom: 0">{{ detailForm.progress || '-' }}</el-form-item>
            <el-form-item label="下月计划：" style="margin-bottom: 0">{{ detailForm.promote || '-' }}</el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="完成时间：" style="margin-bottom: 0">{{ detailForm.finishTime || '-' }}</el-form-item>
            <el-form-item label="分管领导：" style="margin-bottom: 0">{{ detailForm.leader || '-' }}</el-form-item>
            <el-form-item label="牵头科室：" style="margin-bottom: 0">{{ detailForm.department || '-' }}</el-form-item>
            <!-- 参与单位 多选回显 -->
            <el-form-item label="参与单位：" style="margin-bottom: 0">
              {{ Array.isArray(detailForm.units)? detailForm.units.join('，') : (detailForm.units || '-') }}
            </el-form-item>
            <el-form-item label="承办人员：" style="margin-bottom: 0">{{ detailForm.undertaker || '-' }}</el-form-item>
            <el-form-item label="是否办结：" style="margin-bottom: 0">{{ detailForm.status || '-' }}</el-form-item>
            <el-form-item label="亮牌结果：" style="margin-bottom: 0">
              <span :class="getLabelClass(detailForm.result)">{{ detailForm.result || '-' }}</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="工作类别：" style="margin-bottom: 0">{{ detailForm.kinds || '-' }}</el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-dialog>

    <!-- 导入弹窗 -->
    <el-dialog title="导入绩效台账" :visible.sync="importDialogVisible" width="500px" append-to-body>
      <div class="import-container">
        <div 
          class="drop-zone" 
          :class="{ 'drop-zone-active': dropZoneActive }"
          @drop.prevent="handleFileDrop"
          @dragover.prevent="handleDragOver"
          @dragleave.prevent="handleDragLeave"
        >
          <div class="drop-zone-content">
            <i class="el-icon-upload el-icon--large"></i>
            <p>将Excel文件拖入此区域，或</p>
            <el-button type="primary" size="small" @click="handleFileSelectClick">选择文件</el-button>
            <input 
              ref="fileInput" 
              type="file" 
              accept=".xlsx,.xls" 
              style="display: none" 
              @change="handleFileSelect"
            >
            <p class="tip">支持 .xlsx 和 .xls 格式文件</p>
          </div>
        </div>
        <div v-if="selectedFile.name" class="file-info">
          <i class="el-icon-document"></i>
          <span>{{ selectedFile.name }}</span>
          <el-button type="text" size="small" @click="clearSelectedFile">移除</el-button>
        </div>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="closeImportDialog">取消</el-button>
        <el-button type="primary" @click="confirmImport" :disabled="!selectedFile.name">确认导入</el-button>
      </div>
    </el-dialog>

    <!-- 亮牌结果 -->
    <el-dialog title="设置亮牌结果" :visible.sync="brightCardDialog" width="400px" append-to-body>
      <el-form>
        <el-form-item label="亮牌结果">
          <el-radio-group v-model="selectedResult">
            <el-radio label="红牌"><span class="text-danger">红牌</span></el-radio>
            <el-radio label="黄牌"><span class="text-warning">黄牌</span></el-radio>
            <el-radio label="绿牌"><span class="text-success">绿牌</span></el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="brightCardDialog = false">取 消</el-button>
        <el-button type="primary" @click="confirmBrightCard">确 定</el-button>
      </div>
    </el-dialog>

    <!-- 工作类别管理弹窗 -->
    <el-dialog
      title="工作类别管理"
      :visible.sync="categoryDialogVisible"
      width="500px"
      append-to-body
    >
      <!-- 工具栏 -->
      <div class="dialog-toolbar mb8">
        <el-input
          v-model="categoryQuery.name"
          placeholder="请输入工作类别名称"
          clearable
          size="small"
          style="width: 200px"
          @keyup.enter.native="getCategoryList"
        />
        <el-button
          type="primary"
          size="mini"
          icon="el-icon-search"
          @click="getCategoryList"
        >搜索</el-button>
        <el-button
          type="success"
          size="mini"
          icon="el-icon-plus"
          @click="handleAddCategory"
        >新增</el-button>
      </div>

      <!-- 工作类别表格 -->
      <el-table
        v-loading="categoryLoading"
        :data="categoryList"
        border
      >
        <el-table-column
          label="名称"
          prop="name"
          align="center"
          :show-overflow-tooltip="true"
        />
        <el-table-column
          label="操作"
          align="center"
          width="120"
        >
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="text"
              icon="el-icon-edit"
              @click="handleEditCategory(scope.row)"
            >修改</el-button>
            <el-button
              size="mini"
              type="text"
              icon="el-icon-delete"
              @click="handleDeleteCategory(scope.row)"
              text-color="#ff4d4f"
            >删除</el-button>
          </template>
        </el-table-column>
      </el-table>


      <!-- 工作类别表单 -->
      <el-form
        ref="categoryForm"
        :model="categoryForm"
        :rules="categoryRules"
        label-width="100px"
        v-if="categoryFormVisible"
      >
        <el-form-item label="名称" prop="name">
          <el-input
            v-model="categoryForm.name"
            placeholder="请输入工作类别名称"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>

      <div slot="footer" class="dialog-footer">
        <el-button @click="categoryDialogVisible = false">关 闭</el-button>
        <el-button
          type="primary"
          @click="submitCategoryForm"
          v-if="categoryFormVisible"
        >确 定</el-button>
        <el-button
          type="default"
          @click="categoryFormVisible = false"
          v-if="categoryFormVisible"
        >取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getAll, add, deletePer, getByPerId, updatePer, getDepts ,upstatus,downstatus, importPerformance } from '@/api/my/performance'
import { getDept } from '@/api/my/dept'
// 引入工作类别相关API
import {
  getList,
  getById,
  add as addCategory,
  update as updateCategory,
  remove as deleteCategory
} from '@/api/my/category'

export default {
  name: 'Performance',
  data() {
    return {
      // 导入相关
      importDialogVisible: false,
      singleImport: false,
      dropZoneActive: false,
      selectedFile: {}, // 初始化为空对象而不是null
      loading: true,
      ids: [],
      single: true,
      multiple: true,
      showSearch: true,
      total: 0,
      deptId: undefined,
      typeList: [],
      title: '',
      open: false,
      detailOpen: false,
      brightCardDialog: false,
      selectedResult: '',
      currentRow: {},
      detailForm: {},
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        leader: undefined,
        department: undefined,
        units: [],          // 多选
        undertaker: undefined,
        result: undefined,
        inspectorMonth: undefined,
        kinds: undefined
      },
      deptOptions: [],
      form: {
        id: undefined,
        matters: undefined,
        inspectorMonth: undefined,
        goal: undefined,
        progress: undefined,
        promote: undefined,
        finishTime: undefined,
        leader: undefined,
        department: undefined,
        units: [],          // 多选
        undertaker: undefined,
        kinds: undefined
      },
      rules: {
        matters: [{ required: true, message: '必填', trigger: 'blur' }],
        inspectorMonth: [{ required: true, message: '必填', trigger: 'change' }],
        goal: [{ required: true, message: '必填', trigger: 'blur' }],
        progress: [{ required: true, message: '必填', trigger: 'blur' }],
        leader: [{ required: true, message: '必填', trigger: 'blur' }],
        department: [{ required: true, message: '必填', trigger: 'change' }],
        undertaker: [{ required: true, message: '必填', trigger: 'blur' }],
        kinds: [{ required: true, message: '请选择工作类别', trigger: 'change' }]
      },
      // 工作类别相关变量
      categoryDialogVisible: false,
      categoryFormVisible: false,
      categoryLoading: false,
      categoryList: [],
      categoryTotal: 0,
      categoryIds: [],
      categoryQuery: {
        pageNum: 1,
        pageSize: 10,
        name: undefined
      },
      categoryForm: {
        id: undefined,
        name: undefined
      },
      categoryRules: {
        name: [
          { required: true, message: '请输入工作类别名称', trigger: 'blur' },
          { min: 1, max: 50, message: '长度在 1 到 50 个字符', trigger: 'blur' }
        ]
      }
    }
  },
  created() {
    // 确保工作类别数据优先加载
    this.getCategoryList().then(() => {
      this.getDept()
      this.getList()
    })
  },
  methods: {
    getList() {
      this.loading = true
      const params = { ...this.queryParams }
      // 数组转字符串
      if (Array.isArray(params.units) && params.units.length) {
        params.units = params.units.join(',')
      } else {
        params.units = undefined
      }
      getAll(params).then(response => {
        this.typeList = response.rows
        this.total = response.total
        this.loading = false
      }).catch(() => { this.loading = false })
    },
    getDept() {
      getDept().then(res => { this.deptOptions = res.rows })
      getDepts(this.$store.state.user.id).then(res => { this.deptId = res })
    },
    indexMethod(index) {
      return (this.queryParams.pageNum - 1) * this.queryParams.pageSize + index + 1;
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.queryParams = {
        pageNum: 1,
        pageSize: 10,
        leader: undefined,
        department: undefined,
        units: [],          // 多选
        undertaker: undefined,
        result: undefined,
        inspectorMonth: undefined,
        kinds: undefined
      }
      // 重置选择状态
      this.ids = []
      this.single = true
      this.multiple = true
      this.handleQuery()
    },
    handleAdd() {
      this.reset()
      // 如果有工作类别，默认选中第一个
      if (this.categoryList.length > 0) {
        this.form.kinds = this.categoryList[0].name;
      }
      this.open = true
      this.title = '新增台账'
    },
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    upstatus(row){
      upstatus(row.id).then(()=>
        this.$modal.msgSuccess("办结成功")
      )
      this.getList()
    },
    downstatus(row){
      downstatus(row.id).then(()=>
        this.$modal.msgSuccess("取消办结成功")
      )
      this.getList()
    },
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids[0]
      getByPerId(id).then(res => {
        this.form = res.data
        // 处理参与单位数组
        this.form.units = res.data.units ? res.data.units.split(',') : []

        // 确保工作类别正确设置
        if (res.data.kinds) {
          this.form.kinds = res.data.kinds;
        }

        this.open = true
        this.title = '修改台账'
      }).catch(error => {
        console.error("获取详情失败:", error);
        this.$modal.msgError("获取数据失败");
      })
    },
    reset() {
      this.form = {
        id: undefined,
        matters: undefined,
        inspectorMonth: undefined,
        goal: undefined,
        progress: undefined,
        promote: undefined,
        finishTime: undefined,
        leader: undefined,
        department: undefined,
        units: [],
        undertaker: undefined,
        kinds: undefined
      }
      this.resetForm('form')
    },
    resetForm(ref) {
      if (this.$refs[ref]) this.$refs[ref].resetFields()
    },
    cancel() {
      this.open = false
      this.reset()
    },
    submitForm() {
      this.$refs.form.validate(valid => {
        if (!valid) return
        const postData = { ...this.form }
        // 数组转字符串
        postData.units = postData.units.join(',')
        const api = postData.id ? updatePer : add
        api(postData).then(() => {
          this.$modal.msgSuccess(postData.id ? '修改成功' : '新增成功')
          this.open = false
          this.getList()
        })
      })
    },
    handleDelete(row) {
      const ids = row.id || this.ids.join(',')
      this.$modal.confirm('确认删除？').then(() => deletePer(ids)).then(() => {
        this.getList()
        this.$modal.msgSuccess('删除成功')
      })
    },
    handleExport(row) {
      const params = { ...this.queryParams }
      // 如果有传入单行数据或选中项，优先导出指定项
      const ids = row?.id || (this.ids.length > 0 ? this.ids.join(',') : null)
      if (ids) {
        params.ids = ids
      }
      if (Array.isArray(params.units)) params.units = params.units.join(',')
      this.download('performance/export', params, `台账_${new Date().getTime()}.xlsx`)
    },
    // 页面导入（多条）
    handleImport() {
      this.singleImport = false
      this.selectedFile = {}
      // 确保文件输入框重置
      if (this.$refs.fileInput) {
        this.$refs.fileInput.value = ''
      }
      this.importDialogVisible = true
    },
    // 新增弹窗导入（单条）
    handleSingleImport() {
      this.singleImport = true
      this.selectedFile = {}
      // 确保文件输入框重置
      if (this.$refs.fileInput) {
        this.$refs.fileInput.value = ''
      }
      this.importDialogVisible = true
    },
    // 拖放事件处理
    handleDragOver() {
      this.dropZoneActive = true
    },
    handleDragLeave() {
      this.dropZoneActive = false
    },
    handleFileDrop(event) {
      this.dropZoneActive = false
      const files = event.dataTransfer.files
      if (files.length) {
        // 创建一个新对象来存储文件信息，确保响应式更新
        const file = files[0]
        this.selectedFile = {
          name: file.name,
          size: file.size,
          type: file.type,
          file: file
        }
      }
    },
    // 文件选择事件处理
    handleFileSelectClick() {
      this.$refs.fileInput.click()
    },
    handleFileSelect(event) {
      const files = event.target.files
      if (files.length) {
        // 创建一个新对象来存储文件信息，确保响应式更新
        const file = files[0]
        this.selectedFile = {
          name: file.name,
          size: file.size,
          type: file.type,
          file: file
        }
      }
    },
    // 清除选中文件
    clearSelectedFile() {
      // 重置为初始状态
      this.selectedFile = {}
      this.$refs.fileInput.value = ''
    },
    // 关闭导入弹窗
    closeImportDialog() {
      this.importDialogVisible = false
      // 重置为初始状态
      this.selectedFile = {}
      this.$refs.fileInput.value = ''
    },
    // 确认导入
    confirmImport() {
      if (!this.selectedFile.file) return
      
      const formData = new FormData()
      formData.append('file', this.selectedFile.file)
      if (this.singleImport) {
        formData.append('single', true)
      }
      
      importPerformance(formData).then(response => {
        this.$modal.msgSuccess('导入成功')
        this.importDialogVisible = false
        
        if (this.singleImport) {
          // 将导入的数据填充到表单中
          this.form = response.data
          // 处理参与单位数组
          if (this.form.units) {
            this.form.units = this.form.units.split(',')
          }
        } else {
          this.getList()
        }
      }).catch(() => {
        this.$modal.msgError('导入失败')
      }).finally(() => {
        // 确保无论成功还是失败，都重置文件输入框的状态
        this.selectedFile = {}
        if (this.$refs.fileInput) {
          this.$refs.fileInput.value = ''
        }
      })
    },
    handleView(row) {
      this.detailForm = { ...row }
      // 字符串拆数组，方便模板统一
      this.detailForm.units = row.units ? row.units.split(',') : []
      this.detailOpen = true
    },
    getLabelClass(result) {
      const map = { 红牌: 'text-danger', 黄牌: 'text-warning', 绿牌: 'text-success' }
      return result ? map[result] : ''
    },
    handleBrightCard(row) {
      this.currentRow = row
      this.selectedResult = row.result || ''
      this.brightCardDialog = true
    },
    confirmBrightCard() {
      if (!this.selectedResult) return this.$message.warning('请选择亮牌结果')
      updatePer({ ...this.currentRow, result: this.selectedResult }).then(() => {
        this.$modal.msgSuccess('设置成功')
        this.brightCardDialog = false
        this.getList()
      })
    },
    enableUpdate(row) {
      updatePer({ id: row.id, updateStatus: 2 }).then(() => {
        this.$modal.msgSuccess('启用修改成功')
        this.getList()
      })
    },
    disableUpdate(row) {
      updatePer({ id: row.id, updateStatus: 1 }).then(() => {
        this.$modal.msgSuccess('禁用修改成功')
        this.getList()
      })
    },
    // 工作类别相关方法
    openCategoryDialog() {
      this.categoryDialogVisible = true
      this.categoryFormVisible = false
      this.getCategoryList()
    },
    // 确保工作类别数据格式与部门数据一致
    getCategoryList() {
      this.categoryLoading = true;
      return getList(this.categoryQuery).then(response => {
        console.log("工作类别数据:", response);
        // 标准化数据格式，与部门数据结构保持一致
        if (response && Array.isArray(response.rows)) {
          // 确保每个类别都有与部门类似的id和name字段
          this.categoryList = response.rows.map(item => ({
            id: item.id || item.categoryId,  // 兼容可能的不同字段名
            name: item.name || item.categoryName
          }));
          this.categoryTotal = response.total || response.rows.length;
        } else if (Array.isArray(response)) {
          this.categoryList = response.map(item => ({
            id: item.id || item.categoryId,
            name: item.name || item.categoryName
          }));
          this.categoryTotal = response.length;
        } else {
          console.error("工作类别数据格式不正确:", response);
          this.categoryList = [];
          this.categoryTotal = 0;
        }
        this.categoryLoading = false;
      }).catch(error => {
        console.error("获取工作类别失败:", error);
        this.categoryList = [];
        this.categoryTotal = 0;
        this.categoryLoading = false;
      })
    },
    handleAddCategory() {
      this.categoryForm = {
        id: undefined,
        name: undefined
      }
      this.categoryFormVisible = true
      this.$nextTick(() => {
        this.$refs.categoryForm.resetFields()
      })
    },
    handleEditCategory(row) {
      this.categoryFormVisible = true
      getById(row.id).then(response => {
        this.categoryForm = response.data
      })
    },
    handleDeleteCategory(row) {
      this.$modal.confirm(`确定要删除【${row.name}】吗？`).then(() => {
        return deleteCategory(row.id)
      }).then(() => {
        this.getCategoryList()
        this.$modal.msgSuccess('删除成功')
      })
    },
    submitCategoryForm() {
      this.$refs.categoryForm.validate(valid => {
        if (!valid) return
        const api = this.categoryForm.id ? updateCategory : addCategory
        api(this.categoryForm).then(() => {
          this.categoryFormVisible = false
          this.getCategoryList()
          this.$modal.msgSuccess(this.categoryForm.id ? '修改成功' : '新增成功')
        })
      })
    }
  }
}
</script>

<style scoped>
.app-container {
  padding: 20px;
}
.mb8 {
  margin-bottom: 8px;
}
.text-danger {
  color: #f56c6c;
}
.text-warning {
  color: #e6a23c;
}
.text-success {
  color: #67c23a;
}
.detail-form .el-form-item {
  margin-bottom: 8px;
}
.dialog-toolbar {
  display: flex;
  align-items: center;
  justify-content: flex-start;
  gap: 10px;
}

/* 导入弹窗样式 */
.import-container {
  padding: 20px;
}

.drop-zone {
  border: 2px dashed #d9d9d9;
  border-radius: 6px;
  padding: 40px 20px;
  text-align: center;
  transition: all 0.3s;
  background-color: #fafafa;
}

.drop-zone-active {
  border-color: #409eff;
  background-color: #ecf5ff;
}

.drop-zone-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  color: #606266;
}

.drop-zone-content i {
  font-size: 48px;
  color: #c0c4cc;
}

.drop-zone-content p {
  margin: 0;
}

.drop-zone-content .tip {
  font-size: 12px;
  color: #909399;
  margin-top: 10px;
}

.file-info {
  margin-top: 20px;
  padding: 10px;
  background-color: #f0f9eb;
  border: 1px solid #c2e7b0;
  border-radius: 4px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.file-info i {
  color: #67c23a;
}

.file-info span {
  flex: 1;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>

