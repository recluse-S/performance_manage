<template>
  <div class="container" v-loading="loading">
    <div class="workday-form-bubble">
      <div class="header">
        <el-button class="back-button" icon="el-icon-back" @click="goBack">返回</el-button>
        <h2 class="page-title">工作日数据</h2>
      </div>

      <el-form :model="form" ref="workdayForm" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="年月">
              <span>{{ form.yearMonth }}</span>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 成员列表区域 -->
        <div class="members-container">
          <el-table
            :data="form.members"
            border
            stripe
            style="width: 100%"
            :row-style="{ height: '48px' }"
            :cell-style="{ padding: '8px 0' }"
          >
            <el-table-column label="序号" width="60" align="center">
              <template slot-scope="scope">
                {{ scope.$index + 1 }}
              </template>
            </el-table-column>
            <el-table-column label="项目名称" align="center">
              <template slot-scope="scope">
                <span>{{ scope.row.projectName }}</span>
              </template>
            </el-table-column>
            <el-table-column label="姓名" align="center">
              <template slot-scope="scope">
                <span>{{ scope.row.user }}</span>
              </template>
            </el-table-column>
            <el-table-column label="工作天数" align="center">
              <template slot-scope="scope">
                <span>{{ scope.row.day }}</span>
              </template>
            </el-table-column>
            <el-table-column label="角色" align="center">
              <template slot-scope="scope">
                <span>{{ scope.row.job }}</span>
              </template>
            </el-table-column>
            <el-table-column label="审核人员" align="center">
              <template slot-scope="scope">
                <span>{{ scope.row.approver }}</span>
              </template>
            </el-table-column>
            <el-table-column label="审核状态" align="center">
              <template slot-scope="scope">
                <el-tag :type="getAuditStatusType(scope.row.status)">
                  {{ getAuditStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" align="center" width="100">
              <template slot-scope="scope">
                <el-button
                  v-if="scope.row.status !== '2'"
                  type="text"
                  @click="removeMember(scope.$index, scope.row.id)"
                  class="delete-button"
                >删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="add-member-container">
            <el-button
              type="text"
              icon="el-icon-plus"
              @click="openAddMemberDialog"
              class="add-member-button"
            >
              <span class="add-text">添加成员</span>
            </el-button>
          </div>
        </div>
      </el-form>
    </div>

    <!-- 抽调人员记录区域 -->
    <div class="absence-button-container" v-if="!hasAbsenceRecords">
      <el-button
        type="text"
        icon="el-icon-user"
        @click="toggleAbsenceForm"
        class="absence-button"
      >
        <span class="absence-text">记录抽调人员</span>
      </el-button>
    </div>

    <div class="absence-form-bubble" v-if="showAbsenceForm || hasAbsenceRecords">
      <div class="absence-header">
        <h3 class="absence-form-title">抽调人员记录</h3>
      </div>
      <el-form :model="absenceForm" ref="absenceForm" label-width="100px">
        <el-form-item label="年月">
          <span>{{ absenceForm.yearMonth }}</span>
        </el-form-item>

        <!-- 抽调人员列表区域 -->
        <el-table
          :data="absenceForm.members"
          border
          stripe
          style="width: 100%"
          :row-style="{ height: '48px' }"
          :cell-style="{ padding: '8px 0' }"
        >
          <el-table-column label="序号" width="60" align="center">
            <template slot-scope="scope">
              {{ scope.$index + 1 }}
            </template>
          </el-table-column>
          <el-table-column label="详情" align="center">
            <template slot-scope="scope">
              <span>{{ scope.row.projectName }}</span>
            </template>
          </el-table-column>
          <el-table-column label="姓名" align="center">
            <template slot-scope="scope">
              <span>{{ scope.row.user }}</span>
            </template>
          </el-table-column>
          <el-table-column label="抽调天数" align="center">
            <template slot-scope="scope">
              <span>{{ scope.row.day }}</span>
            </template>
          </el-table-column>
          <el-table-column label="审核状态" align="center">
            <template slot-scope="scope">
              <!-- 修复：移除默认值，直接使用从接口获取的状态 -->
              <el-tag :type="getAuditStatusType(scope.row.status)">
                {{ getAuditStatusText(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" align="center" width="100">
            <template slot-scope="scope">
              <el-button
                v-if="scope.row.status !== '2'"
                type="text"
                @click="removeAbsenceMember(scope.$index, scope.row.id)"
                class="delete-button"
              >删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="add-member-container">
          <el-button
            type="text"
            icon="el-icon-plus"
            @click="openAddAbsenceMemberDialog"
            class="add-member-button"
          >
            <span class="add-text">添加抽调人员</span>
          </el-button>
        </div>
      </el-form>
    </div>

    <!-- 添加抽调人员弹窗 -->
    <el-dialog
      title="添加抽调人员"
      :visible.sync="addAbsenceMemberDialogVisible"
      width="500px"
    >
      <el-form :model="newAbsenceMember" ref="newAbsenceMemberForm" :rules="absenceMemberRules" label-width="100px">
        <el-form-item label="年月" prop="yearMonth">
          <el-input v-model="newAbsenceMember.yearMonth" :disabled="true"></el-input>
        </el-form-item>
        <el-form-item label="项目名称" prop="projectName">
          <el-input v-model="newAbsenceMember.projectName" placeholder="请输入项目名称"></el-input>
        </el-form-item>
        <el-form-item label="姓名" prop="user">
          <el-select v-model="newAbsenceMember.user" placeholder="请选择姓名">
            <el-option
              v-for="user in userOptions"
              :key="user.value"
              :label="user.label"
              :value="user.label"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="抽调天数" prop="day">
          <el-input-number v-model="newAbsenceMember.day" :min="0" :max="31" controls-position="right"></el-input-number>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="closeAddAbsenceMemberDialog">取 消</el-button>
        <el-button type="primary" @click="submitAddAbsenceMember">确 定</el-button>
      </span>
    </el-dialog>

    <!-- 添加成员弹窗 -->
    <el-dialog
      title="添加成员"
      :visible.sync="addMemberDialogVisible"
      width="500px"
    >
      <el-form :model="newMember" ref="newMemberForm" :rules="memberRules" label-width="100px">
        <el-form-item label="年月" prop="yearMonth">
          <el-input v-model="newMember.yearMonth" :disabled="true"></el-input>
        </el-form-item>
        <el-form-item label="项目名称" prop="projectName">
          <el-input v-model="newMember.projectName" placeholder="请输入项目名称"></el-input>
        </el-form-item>
        <el-form-item label="姓名" prop="user">
          <el-select v-model="newMember.user" placeholder="请选择姓名">
            <el-option
              v-for="user in userOptions"
              :key="user.value"
              :label="user.label"
              :value="user.label"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="工作天数" prop="day">
          <el-input-number v-model="newMember.day" :min="0" :max="31" controls-position="right"></el-input-number>
        </el-form-item>
        <el-form-item label="角色" prop="job">
          <el-select v-model="newMember.job" placeholder="请选择角色">
            <el-option label="组长" value="组长"></el-option>
            <el-option label="副组长" value="副组长"></el-option>
            <el-option label="业务主审" value="业务主审"></el-option>
            <el-option label="数据主审" value="数据主审"></el-option>
            <el-option label="一般人员" value="一般人员"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="审核人员" prop="approver">
          <el-autocomplete
            v-model="newMember.approver"
            :fetch-suggestions="querySearch"
            placeholder="填写审核人员"
            style="width: 100%"
            @select="handleSelect"
          >
            <template slot-scope="{ item }">
              <div class="name-item">{{ item.label }}</div>
            </template>
          </el-autocomplete>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="closeAddMemberDialog">取 消</el-button>
        <el-button type="primary" @click="submitAddMember">确 定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import {
  getMonth, addWorkDay, addDeployedDay,
  getWorkDay, getDeployedDay, deleteDeployedDay,
  getUser, getAllUser,  deleteWorkDay
} from '@/api/my/work'

export default {
  name: "WorkDayForm",
  data() {
    return {
      loading: true,
      form: {
        id: this.$route.query.id,
        yearMonth: "",
        status: 1,
        members: []
      },
      absenceForm: {
        id: this.$route.query.id,
        yearMonth: "",
        status: 1,
        members: []
      },
      showAbsenceForm: false,
      userOptions: [],
      auditorOptions: [],
      addMemberDialogVisible: false,
      newMember: {
        projectName: "",
        user: "",
        day: 0,
        job: "",
        approver: "",
        yearMonth: "" // 新增年月字段
      },
      addAbsenceMemberDialogVisible: false,
      newAbsenceMember: {
        projectName: "",
        user: "",
        day: 0,
        userId: "",
        yearMonth: "" // 新增年月字段
      },
      memberRules: {
        projectName: [
          { required: true, message: '请输入项目名称', trigger: 'blur' }
        ],
        user: [
          { required: true, message: '请选择姓名', trigger: 'change' }
        ],
        day: [
          { required: true, message: '请输入工作天数', trigger: 'change' }
        ],
        job: [
          { required: true, message: '请选择角色', trigger: 'change' }
        ],
        approver: [
          { required: true, message: '请输入审核人员', trigger: 'blur' }
        ],
        yearMonth: [
          { required: true, message: '年月不可为空', trigger: 'blur' }
        ]
      },
      absenceMemberRules: {
        projectName: [
          { required: true, message: '请输入项目名称', trigger: 'blur' }
        ],
        user: [
          { required: true, message: '请选择姓名', trigger: 'change' }
        ],
        day: [
          { required: true, message: '请输入抽调天数', trigger: 'change' }
        ],
        yearMonth: [
          { required: true, message: '年月不可为空', trigger: 'blur' }
        ]
      }
    };
  },
  created() {
    this.getMonth();
    this.getUser();
    this.getAllUser();
    this.getWorkDay();
    this.getDeployedDay();
  },
  methods: {
    getMonth() {
      this.loading = true;
      getMonth(this.$route.query.id).then(response => {
        this.form.yearMonth = response.data.yearMonth;
        this.form.status = response.data.projectStatus || 1;
        this.absenceForm.yearMonth = response.data.yearMonth;
        this.absenceForm.status = response.data.deployedStatus || 1;
        this.loading = false;
      }).catch(() => {
        this.loading = false;
      });
    },
    getUser() {
      this.loading = true;
      getUser(this.$route.query.deptId).then(response => {
        this.userOptions = response.rows.map(item => {
          return {
            value: item.userId,
            label: item.nickName
          };
        });
        this.loading = false;
      }).catch(() => {
        this.loading = false;
      });
    },
    getAllUser() {
      this.loading = true;
      getAllUser().then(response => {
        this.auditorOptions = response.rows.map(item => {
          return {
            value: item.userId,
            label: item.nickName
          };
        });
        this.loading = false;
      }).catch(() => {
        this.loading = false;
      });
    },
    openAddMemberDialog() {
      this.addMemberDialogVisible = true;
      this.newMember = {
        projectName: "",
        user: "",
        day: 0,
        job: "",
        approver: "",
        yearMonth: this.form.yearMonth // 自动填充年月
      };
      this.$nextTick(() => {
        this.$refs.newMemberForm.clearValidate();
      });
    },
    closeAddMemberDialog() {
      this.addMemberDialogVisible = false;
    },
    async submitAddMember() {
      this.$refs.newMemberForm.validate(async (valid) => {
        if (valid) {
          const newMember = {
            user: this.newMember.user,
            day: this.newMember.day,
            job: this.newMember.job,
            workId: this.$route.query.id,
            userId: this.userOptions.find(u => u.label === this.newMember.user)?.value || '',
            approver: this.newMember.approver,
            approverId: this.auditorOptions.find(a => a.label === this.newMember.approver)?.value || '',
            projectName: this.newMember.projectName,
            yearMonth: this.newMember.yearMonth,
            status: '1' // 新增时默认设置为未审核
          };

          try {
            await addWorkDay([newMember]);
            this.getWorkDay();
            this.$message.success("成员添加成功");
            this.closeAddMemberDialog();
          } catch (error) {
            console.error("添加成员失败：", error);
            this.$message.error("添加成员失败，请重试");
          }
        }
      });
    },
    handleSelect(item) {
      this.newMember.approver = item.label;
      this.newMember.approverId = item.value;
    },
    async removeMember(index, id) {
      this.$confirm('确定要删除该成员吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await deleteWorkDay(id);
          this.getWorkDay();
          this.$message.success('删除成功');
        } catch (error) {
          console.error('删除失败:', error);
          this.$message.error('删除失败，请重试');
        }
      }).catch(() => {
        // 取消操作
      });
    },
    toggleAbsenceForm() {
      this.showAbsenceForm = true;
    },
    getWorkDay() {
      this.loading = true;
      getWorkDay(this.form.id).then(response => {
        const members = response.data.map(member => {
          return {
            id: member.id,
            user: member.user,
            day: member.day,
            job: member.job || "",
            userId: member.userId,
            approver: member.approver || "",
            approverId: member.approverId || "",
            projectName: member.projectName || "",
            status: member.status?.toString() || "1" // 确保状态是字符串类型
          };
        });
        this.form.members = members;
        this.loading = false;
      }).catch(() => {
        this.loading = false;
      });
    },
    getDeployedDay() {
      this.loading = true;
      getDeployedDay(this.form.id).then(response => {
        const members = response.data.map(member => {
          return {
            id: member.id,
            user: member.user,
            day: member.day,
            userId: member.userId,
            detail: member.detail || "",
            approver: member.approver || "",
            projectName: member.projectName || "",
            // 修复：正确获取并转换状态为字符串
            status: member.status?.toString() || "1"
          };
        });
        this.absenceForm.members = members;
        this.loading = false;
      }).catch(() => {
        this.loading = false;
      });
    },
    openAddAbsenceMemberDialog() {
      this.addAbsenceMemberDialogVisible = true;
      this.newAbsenceMember = {
        projectName: "",
        user: "",
        day: 0,
        userId: "",
        yearMonth: this.absenceForm.yearMonth
      };
      this.$nextTick(() => {
        if (this.$refs.newAbsenceMemberForm) {
          this.$refs.newAbsenceMemberForm.clearValidate();
        }
      });
    },
    closeAddAbsenceMemberDialog() {
      this.addAbsenceMemberDialogVisible = false;
    },
    async submitAddAbsenceMember() {
      this.$refs.newAbsenceMemberForm.validate(async (valid) => {
        if (valid) {
          const newAbsenceMember = {
            user: this.newAbsenceMember.user,
            day: this.newAbsenceMember.day,
            userId: this.userOptions.find(u => u.label === this.newAbsenceMember.user)?.value || '',
            workId: this.$route.query.id,
            projectName: this.newAbsenceMember.projectName,
            yearMonth: this.newAbsenceMember.yearMonth,
            status: '1' // 新增时默认设置为未审核
          };

          try {
            await addDeployedDay([newAbsenceMember]);
            this.getDeployedDay();
            this.$message.success("抽调人员添加成功");
            this.closeAddAbsenceMemberDialog();
          } catch (error) {
            console.error("添加抽调人员失败：", error);
            this.$message.error("添加抽调人员失败，请重试");
          }
        }
      });
    },
    async removeAbsenceMember(index, id) {
      this.$confirm('确定要删除该抽调人员记录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await deleteDeployedDay(id);
          this.getDeployedDay();
          this.$message.success('删除成功');
        } catch (error) {
          console.error('删除失败:', error);
          this.$message.error('删除失败，请重试');
        }
      }).catch(() => {
        // 取消操作
      });
    },
    goBack() {
      this.$router.go(-1);
    },
    querySearch(queryString, cb) {
      const results = this.auditorOptions.filter(item =>
        item.label.toLowerCase().includes(queryString.toLowerCase())
      );
      cb(results);
    },
    getAuditStatusText(status) {
      const statusMap = {
        "1": '未审核',
        "2": '已通过',
        "3": '已驳回'
      };
      // 修复：如果状态未定义或无效，明确返回未审核
      return statusMap[status] || '未审核';
    },
    getAuditStatusType(status) {
      const statusTypeMap = {
        "1": 'info',
        "2": 'success',
        "3": 'danger'
      };
      // 修复：如果状态未定义或无效，明确返回info类型
      return statusTypeMap[status] || 'info';
    }
  },
  computed: {
    isWorkdayDisabled() {
      return this.form.status !== 1 && this.form.status !== 4;
    },
    isAbsenceButtonDisabled() {
      return this.absenceForm.status !== 1 && this.absenceForm.status !== 4;
    },
    isAbsenceDisabled() {
      return this.absenceForm.status !== 1 && this.absenceForm.status !== 4;
    },
    hasAbsenceRecords() {
      return this.absenceForm.members && this.absenceForm.members.length > 0;
    }
  },
  watch: {
    'form.status'(newVal) {
      this.getWorkDay();
    },
    'absenceForm.status'(newVal) {
      this.getDeployedDay();
    },
    'absenceForm.members'(newVal) {
      if (newVal.length === 0) {
        this.showAbsenceForm = false;
      }
    }
  }
};
</script>

<style scoped>
/* 样式保持不变 */
.container {
  max-width: 900px;
  margin: 20px auto;
  padding: 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.workday-form-bubble,
.absence-form-bubble {
  width: 100%;
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  padding: 25px;
  margin-bottom: 20px;
  transition: all 0.3s ease;
}

.header,
.absence-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
}

.back-button {
  background-color: #409EFF;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 8px 15px;
  font-size: 14px;
  transition: background 0.3s;
}

.back-button:hover {
  background-color: #66b1ff;
}

.page-title,
.absence-form-title {
  margin: 0;
  color: #303133;
  font-size: 20px;
  font-weight: 600;
}

.members-container {
  margin-bottom: 20px;
}

.delete-button {
  color: #f56c6c;
  margin-bottom: 10px;
  font-size: 14px;
}

.delete-button:hover {
  color: #ff0000;
}

.add-member-container {
  margin-top: 15px;
  text-align: center;
}

.add-member-button {
  width: 100%;
  padding: 12px;
  font-size: 14px;
}

.absence-button-container {
  margin: 20px 0;
  text-align: center;
  width: 100%;
}

.absence-button {
  width: 100%;
  padding: 12px;
  font-size: 16px;
}

.absence-form-bubble {
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.add-member-button {
  padding: 10px 0;
  color: #409EFF;
  font-size: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.add-text {
  margin-left: 5px;
}

.absence-button {
  padding: 10px 0;
  color: #E6A23C;
  font-size: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.absence-text {
  margin-left: 5px;
}

.el-table {
  margin-bottom: 15px;
  border-radius: 8px;
  overflow: hidden;
}

.el-table__header th {
  background-color: #f5f7fa;
  font-weight: 600;
  color: #303133;
  border-bottom: 1px solid #ebeef5;
}

.el-table__body td {
  border-bottom: 1px solid #ebeef5;
}

.el-table__body tr:hover > td {
  background-color: #f0f7ff !important;
}

.el-input-number {
  width: 100%;
}

.el-select {
  width: 100%;
}

@media (max-width: 768px) {
  .header,
  .absence-header {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>

