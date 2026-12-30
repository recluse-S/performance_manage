<template>
  <div class="app-container">
    <el-card class="summary-card">
      <div class="header">
        <el-button icon="el-icon-arrow-left" @click="goBack" class="back-btn">返回</el-button>
        <h3 class="title">{{ isEdit ? '编辑' : '新建' }}月小结报告</h3>
        <div class="deadline-tip">
        </div>
      </div>

      <el-form ref="form" :model="form" label-width="100px" class="summary-form">
        <!-- 新增月份选择字段 -->
        <el-form-item label="报告月份" prop="yearMonth" 
          :rules="[{ required: true, message: '请选择报告月份', trigger: 'change' }]">
          <el-date-picker
            v-model="form.yearMonth"
            type="month"
            placeholder="请选择月份"
            format="yyyy-MM"
            value-format="yyyy-MM"
            :disabled="isEdit"
            class="month-picker"
          />
        </el-form-item>
        <!-- 新增审核人选择字段 -->
        <el-form-item label="审核人" prop="approverId" 
          :rules="[{ required: true, message: '请选择审核人', trigger: 'change' }]">
          <el-select v-model="form.approverId" placeholder="请选择审核人" class="approver-select">
            <el-option
              v-for="leader in leaders"
              :key="leader.userId"
              :label="leader.userName"
              :value="leader.userId">
            </el-option>
          </el-select>
        </el-form-item>

        <div v-for="(item, index) in form.items" :key="index" class="work-item">
          <el-form-item :label="`条目 ${index + 1}`" :prop="`items.${index}.content`"
            :rules="[{ required: true, message: '内容不能为空', trigger: 'blur' }]">
            <el-input v-model="item.content" type="textarea" :rows="3" placeholder="请输入工作内容" class="work-textarea"/>
            <el-button icon="el-icon-delete" circle style="margin-left: 10px;" @click="removeItem(index)" />
          </el-form-item>
        </div>

        <el-button type="primary" icon="el-icon-plus" @click="addItem" class="add-item-btn">
          新增条目
        </el-button>

        <el-form-item style="margin-top: 30px;">
          <el-button type="primary" :loading="submitting" @click="submitForm" class="submit-btn">
            {{ isEdit ? '更新报告' : '保存报告' }}
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { getMonthlySummaryDetail, createMonthlySummary, updateMonthlySummary, checkMonthlySubmission, getLeader } from '@/api/my/monthlySummary';
export default {
  data() {
    return {
      hasSubmitted: false,
      isEdit: false,
      submitting: false,
      leaders: [],
      form: {
        id: null,
        userId: null,
        yearMonth: '',
        completedWork: '',
        status: 'draft',
        approverId: null,
        yearMonth: '',
        items: [
        ]
      },
      currentDeadline: this.getMonthEnd()
    };
  },
  created() {
    this.initForm();
    if (!this.isEdit) {
      this.checkSubmission()
    };
    this.getLeaders()
  },
  methods: {
    async getLeaders() {
      try {
        this.leaders = await getLeader(); 
      } catch (error) {
        console.error('获取审核人列表失败:', error);
        this.$message.error('获取审核人列表失败');
      }
    },
    checkSubmission() {
      const now = new Date();
      const currentMonth = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`;
      checkMonthlySubmission(currentMonth).then(res => {
        this.hasSubmitted = res.hasSubmitted
        if (this.hasSubmitted) {
          this.$message.warning('本月已提交过报告')
        }
      })
    },
    getMonthEnd() {
      const date = new Date()
      const year = date.getFullYear()
      const month = date.getMonth() + 1
      const nextMonth = new Date(year, month, 1)
      const lastDay = new Date(nextMonth - 1)
      return `${lastDay.getFullYear()}-${(lastDay.getMonth() + 1).toString().padStart(2, '0')}-${lastDay.getDate().toString().padStart(2, '0')} 23:59:59`
    },
    initForm() {
      const id = this.$route.params.id;
      if (id) {
        this.isEdit = true;
        this.getMonthlySummaryDetail(id);
      } else {
        this.isEdit = false;
        this.form.items = [{ content: '', status: 'completed' }];
        // 移除默认月份设置，由用户自行选择
      }
    },
    getMonthlySummaryDetail(id) {
      getMonthlySummaryDetail(id).then(response => {
        const data = response.data;
        this.form.id = data.id;
        this.form.userId = data.employeeId;
        this.form.yearMonth = data.yearMonth;
        this.form.completedWork = data.completedWork;
        this.form.status = data.status;
        this.form.approverId = data.approverId;
        this.form.items = data.items || [{ content: '', status: 'completed' }];
      }).catch(error => {
        console.error('获取月小结详情失败:', error);
        this.$message.error('获取月小结详情失败');
      });
    },
    async getMonthlySummaryDetail(id) {
      try {
        const { data } = await getMonthlySummaryDetail(id);
        this.form = {
          ...data,
          items: data.completedWork ? JSON.parse(data.completedWork) : []
        };
      } catch (error) {
        console.error('获取详情失败:', error);
        this.$message.error('获取详情失败');
      }
    },
    addItem() {
      this.form.items.push({ content: '', status: 'completed' });
    },
    removeItem(index) {
      if (this.form.items.length > 1) {
        this.form.items.splice(index, 1);
      }
    },
    submitForm() {
      this.$refs.form.validate(valid => {
        if (valid) {
          if (!this.isEdit && !this.form.yearMonth) {
            this.$message.error('请选择报告月份');
            return;
          }
          this.submitting = true;
          this.form.completedWork = JSON.stringify(this.form.items);
          if (this.isEdit) {
            updateMonthlySummary(this.form.id, this.form).then(response => {
              this.submitting = false;
              this.$message.success('更新成功');
              this.goBack();
            }).catch(error => {
              console.error('更新月小结失败:', error);
              this.$message.error('更新月小结失败');
              this.submitting = false;
            });
          } else {
            createMonthlySummary(this.form).then(response => {
              this.submitting = false;
              this.$message.success('保存成功');
              this.goBack();
            }).catch(error => {
              console.error('保存月小结失败:', error);
              this.$message.error('保存月小结失败');
              this.submitting = false;
            });
          }
        }
      });
    },
    goBack() {
      this.$router.go(-1);
    }
  }
};
</script>

<style lang="scss" scoped>
.app-container {
  padding: 20px;
}

.summary-card {
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.header {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #f0f0f0;
  
  .back-btn {
    padding: 8px 15px;
    margin-right: 20px;
  }
  
  .title {
    flex: 1;
    margin: 0;
    font-size: 18px;
    color: #333;
  }
  
  .deadline-tip {
    color: #666;
    font-size: 14px;
    
    i {
      margin-right: 5px;
    }
  }
}

/* 月份选择器 */
.month-picker {
  width: 300px;
}

.summary-form {
  padding: 0 20px;
  
  .approver-select {
    width: 300px;
  }
}

.work-item {
  margin-bottom: 20px;
  padding: 15px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  background-color: #fafafa;
  
  .work-textarea {
    width: 100%;
  }
}

.add-item-btn {
  margin-bottom: 20px;
}

.submit-warning {
  color: #f56c6c;
  margin-left: 10px;
}
</style>