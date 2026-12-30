<template>
  <div class="app-container">
    <el-tabs v-model="activeTab" @tab-click="handleTabClick">
      <!-- 发布历史标签页 -->
      <el-tab-pane label="发布历史" name="release">
        <el-form
          v-if="activeTab === 'release'"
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
            >
              <el-option
                v-for="option in yearOptions"
                :key="option.value"
                :label="option.label"
                :value="option.value"
              ></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="种类选择" prop="kinds">
            <el-select
              v-model="releaseParams.kinds"
              placeholder="选择种类"
              clearable
              style="width: 240px"
            >
              <el-option label="民主测评" :value="1"></el-option>
              <el-option label="质效测评" :value="2"></el-option>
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

        <!-- 操作按钮（发布历史） -->
        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button
              type="primary"
              plain
              icon="el-icon-plus"
              size="mini"
              @click="openReleaseDialog"
            >民主测评发布</el-button>
          </el-col>
          <!-- 新增：质效导出 -->
          <el-col :span="1.5">
            <el-button
              type="primary"
              plain
              icon="el-icon-download"
              size="mini"
              @click="openAnnualExportDialog"
              v-hasPermi="['system:post:add']"
            >质效导出</el-button>
          </el-col>
          <right-toolbar :showSearch.sync="showSearch" @queryTable="getReleaseList"/>
        </el-row>

        <!-- 年度选择弹窗（质效导出） -->
        <el-dialog
          title="选择导出年度"
          :visible.sync="annualExportVisible"
          width="400px"
          append-to-body
        >
          <el-form>
            <el-form-item label="年度">
              <el-select
                v-model="annualExportYear"
                placeholder="请选择"
                style="width: 100%"
              >
                <el-option
                  v-for="op in yearOptions"
                  :key="op.value"
                  :label="op.label"
                  :value="op.value"
                />
              </el-select>
            </el-form-item>
          </el-form>
          <span slot="footer" class="dialog-footer">
    <el-button @click="annualExportVisible = false" size="small">取 消</el-button>
    <el-button
      type="primary"
      size="small"
      @click="confirmAnnualExport"
      :loading="annualExportLoading"
    >确 定</el-button>
  </span>
        </el-dialog>

        <el-table
          v-if="activeTab === 'release'"
          v-loading="releaseLoading"
          :data="releaseList"
          @selection-change="handleSelectionChange"
        >
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="测评人员" align="center" prop="nickName">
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
          <el-table-column label="年度" align="center" prop="yearQuarter">
            <template slot-scope="scope">
              {{ scope.row.yearQuarter }}
            </template>
          </el-table-column>
          <el-table-column label="发布时间" align="center" prop="createTime" />
          <el-table-column label="操作" align="center">
            <template slot-scope="scope">
              <el-button
                size="mini"
                type="text"
                icon="el-icon-view"
                @click="goToEditPage(scope.row.id, scope.row.kinds)"
              >查看</el-button>
              <el-button
                size="mini"
                type="text"
                icon="el-icon-refresh-left"
                @click="handleDelete(scope.row)"
              >撤回</el-button>
              <el-button
                size="mini"
                type="text"
                icon="el-icon-delete"
                v-if="scope.row.kinds==2 && scope.row.status==2"
                @click="sets(scope.row)"
              >关闭打分</el-button>
              <el-button
                size="mini"
                type="text"
                icon="el-icon-refresh-left"
                v-if="scope.row.kinds==2 && scope.row.status==3"
                @click="handleAdd(scope.row)"
              >开启打分</el-button>
            </template>
          </el-table-column>
        </el-table>

        <pagination
          v-if="activeTab === 'release' && releaseTotal > 0"
          :total="releaseTotal"
          :page.sync="releaseParams.pageNum"
          :limit.sync="releaseParams.pageSize"
          @pagination="getReleaseList"
        />
      </el-tab-pane>

      <!-- 质效评价发布标签页 -->
      <el-tab-pane label="质效评价发布" name="quality">
        <el-row :gutter="10" class="mb8" v-if="activeTab === 'quality'">
          <el-col :span="24">
            <el-form
              :model="qualityParams"
              ref="qualityForm"
              size="small"
              :inline="true"
              label-width="100px"
            >
              <el-form-item label="身份选择">
                <el-select
                  v-model="qualityParams.identityType"
                  placeholder="选择身份"
                  clearable
                  style="width: 100%"
                  @change="handleIdentityChange"
                >
                  <el-option label="主要领导（业务评分）" :value="1"></el-option>
                  <el-option label="主要领导（行政评分）" :value="5"></el-option>
                  <el-option label="行政分管领导" :value="2"></el-option>
                  <el-option label="项目分管领导" :value="3"></el-option>
                  <el-option label="项目领导" :value="4"></el-option>
                </el-select>
              </el-form-item>
            </el-form>
          </el-col>
          <el-col :span="24" style="margin-top: 10px;">
            <el-form
              :model="qualityParams"
              ref="qualityForm"
              size="small"
              :inline="true"
              label-width="100px"
            >
              <el-form-item label="领导选择">
                <el-select
                  v-model="qualityParams.leaderId"
                  placeholder="选择领导"
                  clearable
                  style="width: 100%"
                  :disabled="!qualityParams.identityType"
                >
                  <el-option
                    v-for="leader in currentLeaders"
                    :key="leader.id"
                    :label="leader.name"
                    :value="leader.id"
                  ></el-option>
                </el-select>
              </el-form-item>
            </el-form>
          </el-col>
        </el-row>

        <!-- 年度选择器 -->
        <el-row :gutter="10" class="mb8" v-if="activeTab === 'quality'">
          <el-col :span="24">
            <el-form
              :model="qualityParams"
              ref="qualityForm"
              size="small"
              :inline="true"
              label-width="100px"
            >
              <el-form-item label="年度选择">
                <el-select
                  v-model="qualityParams.yearQuarter"
                  placeholder="选择年份"
                  clearable
                  style="width: 100%"
                >
                  <el-option
                    v-for="option in yearOptions"
                    :key="option.value"
                    :label="option.label"
                    :value="option.value"
                  ></el-option>
                </el-select>
              </el-form-item>
            </el-form>
          </el-col>
        </el-row>

        <!-- 成员选择多选框 -->
        <div v-if="activeTab === 'quality' && qualityMembers.length > 0" class="mb8">
          <el-form
            :model="qualityMembersForm"
            ref="qualityMembersForm"
            size="small"
            label-width="100px"
          >
            <el-form-item label="成员选择">
              <el-checkbox-group v-model="selectedMemberIds">
                <el-checkbox
                  v-for="member in qualityMembers"
                  :key="member.id"
                  :label="member.id"
                  :disabled="member.disabled"
                >
                  {{ member.name }}
                </el-checkbox>
              </el-checkbox-group>
            </el-form-item>
          </el-form>
        </div>

        <!-- 备注填写框 -->
        <div v-if="activeTab === 'quality'" class="mb8">
          <el-form
            :model="qualityParams"
            ref="qualityForm"
            size="small"
            label-width="100px"
          >
            <el-form-item label="备注">
              <el-input
                v-model="qualityParams.remark"
                type="textarea"
                placeholder="请输入备注信息"
                :rows="3"
                style="width: 100%"
              ></el-input>
            </el-form-item>
          </el-form>
        </div>

        <el-col :span="8" style="margin-top: 10px;">
          <div style="display: flex; align-items: center; justify-content: center; height: 100%; margin-top: 20px;">
            <el-button
              type="primary"
              plain
              icon="el-icon-plus"
              size="mini"
              @click="handleQualitySubmit"
              :disabled="selectedMemberIds.length === 0 || !qualityParams.leaderId || !qualityParams.identityType"
              style="width: 80%;"
            >
              质效评价发布
            </el-button>
          </div>
        </el-col>
      </el-tab-pane>
    </el-tabs>

    <!-- 民主测评发布弹窗 -->
    <el-dialog
      title="民主测评发布"
      :visible.sync="releaseDialogVisible"
      width="500px"
    >
      <el-form ref="releaseDialogForm" :model="releaseDialogForm" label-width="120px">
        <el-form-item label="发布年度" prop="yearQuarter">
          <el-select
            v-model="releaseDialogForm.yearQuarter"
            placeholder="选择年份"
            style="width: 100%"
          >
            <el-option
              v-for="option in yearOptions"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            ></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="closeReleaseDialog">取 消</el-button>
        <el-button type="primary" @click="handleAddFromDialog">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {deletePublic, 
        addPublish, 
        getReleaseList, 
        getDemoList, 
        getLeader1, 
        getAllUser, 
        addPublish1,
        sets, 
        handleAdd
      } from "@/api/my/publisha";

export default {
  name: "publish",
  data() {
    return {
      // 遮罩层
      releaseLoading: true,
      qualityLoading: true,
      // 选中数组
      ids: [],
      nickNames: [],
      userIds: [],
      // 显示搜索条件
      showSearch: true,
      // 总条数
      releaseTotal: 0,
      qualityTotal: 0,
      // 数据表格
      releaseList: [],
      qualityList: [],
      // 查询参数
      releaseParams: {
        pageNum: 1,
        pageSize: 10,
        yearQuarter: undefined,
        status: undefined,
        kinds: undefined,
        nickName: undefined
      },
      qualityParams: {
        pageNum: 1,
        pageSize: 10,
        identityType: undefined, // 身份类型
        leaderId: undefined,     // 领导ID
        projectMemberIds: undefined,
        remark: '', // 备注信息
        yearQuarter: undefined // 年度选择
      },
      // 当前日期
      currentDate: new Date(),
      // 活跃的标签
      activeTab: "release",
      // 年份选项
      yearOptions: [],
      // 领导数据
      leaders: [],
      currentLeaders: [], // 当前身份对应的领导列表
      // 成员选择相关数据
      qualityMembers: [],
      qualityMembersForm: {
        selectedMembers: []
      },
      selectedMemberIds: [], // 选中成员的ID数组

      // 民主测评发布弹窗相关
      releaseDialogVisible: false,
      releaseDialogForm: {
        yearQuarter: ''
      },
    annualExportVisible: false,
      annualExportYear: '',
      annualExportLoading: false
    };
  },
  created() {
    this.generateYearOptions();
    this.getReleaseList();
    this.getLeaders();
    this.getQualityMembers();
  },
  methods: {
    // 生成年份选项
    generateYearOptions() {
      const currentYear = new Date().getFullYear();
      this.yearOptions = [];
      for (let year = currentYear - 3; year <= currentYear + 3; year++) {
        this.yearOptions.push({ value: year.toString(), label: `${year}年` });
      }
    }, // 打开年度导出弹窗
    openAnnualExportDialog() {
      this.annualExportYear = new Date().getFullYear().toString(); // 默认当年
      this.annualExportVisible = true;
    },
    // 确认导出
    confirmAnnualExport() {
      if (!this.annualExportYear) {
        this.$message.warning('请选择年度');
        return;
      }
      this.annualExportLoading = true;
      this.download('/publisha/export', { year: this.annualExportYear }, `质效${this.annualExportYear}年度.xlsx`)
        .finally(() => {
          this.annualExportLoading = false;
          this.annualExportVisible = false;
        });
    },

    // 获取所有可选择的成员
    getQualityMembers() {
      getAllUser().then(response => {
        this.qualityMembers = response.map(item => ({
          id: item.userId,
          name: item.nickName,
          disabled: false
        }));
      });
    },

    // 发布历史相关方法
    getReleaseList() {
      this.releaseLoading = true;
      getReleaseList(this.releaseParams).then(response => {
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
      this.resetForm("releaseForm");
      this.releaseParams.yearQuarter = undefined;
      this.releaseParams.status = undefined;
      this.releaseParams.kinds = undefined;
      this.releaseParams.nickName = undefined;
      this.getReleaseList();
    },

    // 质效评价发布相关方法
    getQualityList() {
      this.qualityLoading = true;
      getDemoList(this.qualityParams).then(response => {
        this.qualityList = response.rows;
        this.qualityTotal = response.total;
        this.qualityLoading = false;
      });
    },
    // 质效评价提交方法 - 修改为数组直接传入
    handleQualitySubmit() {
      if (!this.qualityParams.leaderId) {
        this.$message.error("请选择领导");
        return;
      }

      if (!this.qualityParams.identityType) {
        this.$message.error("请选择身份类型");
        return;
      }

      if (!this.qualityParams.yearQuarter) {
        this.$message.error("请选择年度");
        return;
      }

      if (this.selectedMemberIds.length === 0) {
        this.$message.error("请选择成员");
        return;
      }

      // 构建质效评价的提交数据数组
      const formDataList = this.selectedMemberIds.map(memberId => ({
        leaderId: this.qualityParams.leaderId,
        identityType: this.qualityParams.identityType,
        projectMemberId: memberId,
        kinds: 2,
        yearQuarter: this.qualityParams.yearQuarter, // 使用用户选择的年度
        leaderScore: 0.6,
        remark: this.qualityParams.remark // 包含备注信息
      }));

      // 提交数据到后端，调用addPublish1接口
      addPublish1(formDataList).then(response => {
        this.$message.success("质效评价发布成功");
        this.getQualityList();
        this.selectedMemberIds = [];
        this.qualityParams.remark = ''; // 发布成功后清空备注
      }).catch(error => {
        console.error("发布失败:", error);
        this.$message.error("质效评价发布失败");
      });
    },
    // 处理身份选择变化
    handleIdentityChange(identityType) {
      if (!identityType) {
        this.currentLeaders = [];
        return;
      }

      // 所有身份类型都使用同一个接口获取的领导人列表
      this.currentLeaders = this.leaders;

      // 清空当前选择的领导
      this.qualityParams.leaderId = undefined;
    },
    // 获取领导人数据
    getLeaders() {
      getLeader1().then(response => {
        this.leaders = response.map(item => ({
          id: item.userId,
          name: item.nickName
        }));
        this.currentLeaders = this.leaders; // 初始化当前领导人列表
      });
    },

    sets(row) {
      sets(row.id).then((resp)=>{
        this.$message.success("关闭评分成功");
        this.getReleaseList();
      })
    },

    handleAdd(row) {
      handleAdd(row.id).then((resp)=>{
         this.$message.success("开启评分成功");
         this.getReleaseList();
       })
    },

    // 公共方法
    handleTabClick(tab) {
      if (tab.name === "release") {
        this.resetReleaseQuery();
      } else if (tab.name === "quality") {
        this.resetQualityQuery();
      }
    },
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id);
      this.userIds = selection.map(item => item.userId);
      this.nickNames = selection.map(item => item.nickName);
    },
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$confirm(
        '是否确认删除编号为"' + ids + '"的数据项？', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }
      )
        .then(() => {
          return deletePublic(ids);
        })
        .then(() => {
          if (this.activeTab === 'release') this.getReleaseList();
          else if (this.activeTab === 'quality') this.getQualityList();
          this.$message.success("删除成功");
        })
        .catch(() => {});
    },
    goToEditPage(id, kinds) {
      this.$router.push({ path: "/annual/allpublish/details", query: { id: id, kinds: kinds } });
    },
    resetForm(formName) {
      if (this.$refs[formName]) {
        this.$refs[formName].resetFields();
      }
    },
    resetQualityQuery() {
      this.resetForm("qualityForm");
      this.qualityParams.identityType = undefined;
      this.qualityParams.leaderId = undefined;
      this.selectedMemberIds = []; // 重置时清空选中数组
      this.qualityParams.remark = ''; // 重置时清空备注
      this.qualityParams.yearQuarter = undefined; // 重置年度选择
      this.getQualityList();
    },

    // 弹窗相关方法
    openReleaseDialog() {
      this.releaseDialogVisible = true;
      this.releaseDialogForm.yearQuarter = this.currentYear.toString();
    },
    closeReleaseDialog() {
      this.releaseDialogVisible = false;
      this.releaseDialogForm.yearQuarter = '';
    },
    handleAddFromDialog() {
      if (!this.releaseDialogForm.yearQuarter) {
        this.$message.error('请选择发布年度');
        return;
      }

      const formData = {
        yearQuarter: this.releaseDialogForm.yearQuarter,
        kinds: 1
      };
      addPublish(formData).then(() => {
        this.getReleaseList();
        this.closeReleaseDialog();
        this.$message.success("发布成功");
      }).catch(() => {
        this.$message.error("发布失败，请稍后再试");
      });
    }
  }
};
</script>

<style>
.el-table {
  margin-top: 20px;
}

.mb8 {
  margin-bottom: 8px;
}
</style>
