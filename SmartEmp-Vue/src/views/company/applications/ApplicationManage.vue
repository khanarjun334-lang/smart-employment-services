<template>
  <div class="application-manage-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>收到的简历</span>
          <el-radio-group v-model="statusFilter" @change="handleSearch">
            <el-radio-button :label="undefined">全部</el-radio-button>
            <el-radio-button :label="1">待处理</el-radio-button>
            <el-radio-button :label="2">已查看</el-radio-button>
            <el-radio-button :label="3">已邀请</el-radio-button>
            <el-radio-button :label="4">不合适</el-radio-button>
            <el-radio-button :label="5">已录用</el-radio-button>
          </el-radio-group>
        </div>
      </template>

      <!-- 简历列表 -->
      <el-table :data="applicationList" style="width: 100%">
        <el-table-column prop="jobTitle" label="应聘职位" width="180" />
        <el-table-column prop="seekerName" label="求职者" width="120" />
        <el-table-column prop="resumeName" label="简历" width="150" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="warning">待处理</el-tag>
            <el-tag v-else-if="row.status === 2" type="primary">已查看</el-tag>
            <el-tag v-else-if="row.status === 3" type="success">已邀请</el-tag>
            <el-tag v-else-if="row.status === 4" type="info">不合适</el-tag>
            <el-tag v-else-if="row.status === 5" type="success">已录用</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="投递时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.applyTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="320" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" text @click="viewResume(row)">
              查看简历
            </el-button>
            <el-button type="success" size="small" text @click="handleChat(row)">
              沟通
            </el-button>
            <el-button 
              v-if="row.status < 3"
              type="warning" 
              size="small" 
              text
              @click="inviteInterview(row)"
            >
              邀请面试
            </el-button>
            <el-dropdown @command="(cmd: string) => handleStatusChange(row, cmd)">
              <el-button size="small" text>
                更多<el-icon class="el-icon--right"><arrow-down /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="suitable">标记为合适</el-dropdown-item>
                  <el-dropdown-item command="unsuitable">不合适</el-dropdown-item>
                  <el-dropdown-item command="hired">标记为已录用</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="size"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="handleSearch"
        />
      </div>
    </el-card>

    <!-- 简历详情对话框 -->
    <el-dialog v-model="resumeVisible" title="简历详情" width="900px">
      <div v-if="currentResume" class="resume-detail">
        <h2>{{ currentResume.resumeName }}</h2>
        
        <!-- 基本信息 -->
        <el-descriptions title="基本信息" :column="2" border>
          <el-descriptions-item label="姓名">{{ currentResume.seekerName }}</el-descriptions-item>
          <el-descriptions-item label="完整度">{{ currentResume.completeness }}%</el-descriptions-item>
        </el-descriptions>
        
        <!-- 工作经历 -->
        <div v-if="currentResume.workExperiences && currentResume.workExperiences.length > 0">
          <el-divider content-position="left">工作经历</el-divider>
          <div v-for="(item, index) in currentResume.workExperiences" :key="index" class="experience-item">
            <h4>{{ item.position }} - {{ item.companyName }}</h4>
            <p class="time">{{ item.startDate }} 至 {{ item.isCurrent ? '至今' : item.endDate }}</p>
            <p>{{ item.description }}</p>
          </div>
        </div>
        
        <!-- 教育经历 -->
        <div v-if="currentResume.educations && currentResume.educations.length > 0">
          <el-divider content-position="left">教育经历</el-divider>
          <div v-for="(item, index) in currentResume.educations" :key="index" class="experience-item">
            <h4>{{ item.schoolName }} - {{ item.major }}</h4>
            <p class="time">{{ item.degree }} | {{ item.startDate }} 至 {{ item.endDate }}</p>
          </div>
        </div>
        
        <!-- 技能特长 -->
        <div v-if="currentResume.skills && currentResume.skills.length > 0">
          <el-divider content-position="left">技能特长</el-divider>
          <div class="skills">
            <el-tag 
              v-for="skill in currentResume.skills" 
              :key="skill.id"
              :type="skill.proficiency === 3 ? 'success' : skill.proficiency === 2 ? 'primary' : 'info'"
            >
              {{ skill.skillName }}
            </el-tag>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 面试邀请对话框 -->
    <el-dialog v-model="interviewVisible" title="邀请面试" width="600px">
      <el-form :model="interviewForm" label-width="100px">
        <el-form-item label="面试时间">
          <el-date-picker
            v-model="interviewForm.interviewTime"
            type="datetime"
            placeholder="选择日期时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="面试地点">
          <el-input v-model="interviewForm.interviewAddress" placeholder="请输入面试地点" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input 
            v-model="interviewForm.interviewRemark" 
            type="textarea"
            :rows="3"
            placeholder="面试相关要求或提示"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="interviewVisible = false">取消</el-button>
        <el-button type="primary" @click="submitInterview">发送邀请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { companyChatApi } from '@/api/chat'

const router = useRouter()

const applicationList = ref<any[]>([])
const statusFilter = ref<number | undefined>(undefined)
const page = ref(1)
const size = ref(10)
const total = ref(0)

const resumeVisible = ref(false)
const currentResume = ref<any>(null)

const interviewVisible = ref(false)
const currentApplication = ref<any>(null)
const interviewForm = reactive({
  interviewTime: '',
  interviewAddress: '',
  interviewRemark: ''
})

// 加载投递列表
const handleSearch = async () => {
  try {
    const res = await request.get('/company/applications', {
      params: {
        page: page.value,
        size: size.value,
        status: statusFilter.value
      }
    })
    
    if (res.code === 200) {
      applicationList.value = res.data.records
      total.value = res.data.total
    }
  } catch (error: any) {
    console.error('加载失败', error)
  }
}

// 查看简历
const viewResume = async (application: any) => {
  try {
    // 获取简历详情
    const res = await request.get(`/seeker/resumes/${application.resumeId}`)
    
    if (res.code === 200) {
      currentResume.value = res.data
      currentResume.value.seekerName = application.seekerName
      resumeVisible.value = true
      
      // 标记为已查看
      if (application.status === 1) {
        await handleStatusChange(application, 'viewed')
      }
    }
  } catch (error: any) {
    ElMessage.error('加载失败')
  }
}

// 邀请面试
const inviteInterview = (application: any) => {
  currentApplication.value = application
  interviewForm.interviewTime = ''
  interviewForm.interviewAddress = ''
  interviewForm.interviewRemark = ''
  interviewVisible.value = true
}

// 提交面试邀请
const submitInterview = async () => {
  if (!interviewForm.interviewTime || !interviewForm.interviewAddress) {
    ElMessage.warning('请填写面试时间和地点')
    return
  }
  
  try {
    const res = await request.post(
      `/company/applications/${currentApplication.value.id}/interview`,
      interviewForm
    )
    
    if (res.code === 200) {
      ElMessage.success('面试邀请已发送')
      interviewVisible.value = false
      handleSearch()
    }
  } catch (error: any) {
    ElMessage.error('发送失败')
  }
}

// 更改状态
const handleStatusChange = async (application: any, command: string) => {
  let status = application.status
  let feedback = ''
  
  switch (command) {
    case 'viewed':
      status = 2
      break
    case 'suitable':
      status = 2
      feedback = '您的简历很符合我们的要求'
      break
    case 'unsuitable':
      status = 4
      feedback = '感谢您的投递,但暂时不太符合我们的要求'
      break
    case 'hired':
      status = 5
      feedback = '恭喜您,我们决定录用您!'
      break
  }
  
  try {
    const res = await request.put(
      `/company/applications/${application.id}/status`,
      null,
      {
        params: { status, feedback }
      }
    )
    
    if (res.code === 200) {
      ElMessage.success('操作成功')
      handleSearch()
    }
  } catch (error: any) {
    ElMessage.error('操作失败')
  }
}

// 格式化时间
const formatTime = (time: string) => {
  if (!time) return '-'
  return new Date(time).toLocaleString()
}

// 发起聊天
const handleChat = async (application: any) => {
  if (!application.userId) {
    ElMessage.warning('无法获取求职者信息')
    return
  }
  
  try {
    const res = await companyChatApi.createOrGetSession(application.userId, application.jobId)
    if (res.code === 200) {
      router.push(`/company/chat/${res.data.id}`)
    } else {
      ElMessage.error(res.msg || '创建会话失败')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '创建会话失败')
  }
}

onMounted(() => {
  handleSearch()
})
</script>

<style scoped lang="scss">
.application-manage-page {
  padding: 20px;
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
  
  .resume-detail {
    h2 {
      margin-bottom: 20px;
    }
    
    .experience-item {
      margin-bottom: 20px;
      padding: 12px;
      background: #f5f7fa;
      border-radius: 4px;
      
      h4 {
        margin: 0 0 8px 0;
        color: #303133;
      }
      
      .time {
        color: #909399;
        font-size: 14px;
        margin: 4px 0;
      }
      
      p {
        line-height: 1.6;
        margin: 4px 0;
      }
    }
    
    .skills {
      display: flex;
      gap: 8px;
      flex-wrap: wrap;
    }
  }
}
</style>
