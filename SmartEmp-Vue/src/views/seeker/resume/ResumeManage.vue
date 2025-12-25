<template>
  <div class="resume-manage-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的简历</span>
          <el-button type="primary" @click="handleCreate">创建简历</el-button>
        </div>
      </template>

      <!-- 简历列表 -->
      <div class="resume-list">
        <el-card 
          v-for="resume in resumeList" 
          :key="resume.id"
          class="resume-card"
          shadow="hover"
        >
          <div class="resume-header">
            <div class="resume-info">
              <h3>
                {{ resume.resumeName }}
                <el-tag v-if="resume.isDefault === 1" type="success" size="small">默认</el-tag>
              </h3>
              <div class="resume-meta">
                <span>完整度: {{ resume.completeness }}%</span>
                <el-progress 
                  :percentage="resume.completeness" 
                  :stroke-width="6"
                  :show-text="false"
                  style="width: 100px; margin-left: 8px;"
                />
              </div>
            </div>
            
            <div class="resume-actions">
              <el-button type="primary" size="small" @click="handleEdit(resume)">编辑</el-button>
              <el-button 
                v-if="resume.isDefault !== 1" 
                size="small" 
                @click="handleSetDefault(resume.id)"
              >
                设为默认
              </el-button>
              <el-button 
                type="danger" 
                size="small" 
                @click="handleDelete(resume.id)"
              >
                删除
              </el-button>
            </div>
          </div>
          
          <el-divider />
          
          <div class="resume-stats">
            <div class="stat-item">
              <span class="label">浏览次数:</span>
              <span class="value">{{ resume.viewCount }}</span>
            </div>
            <div class="stat-item">
              <span class="label">下载次数:</span>
              <span class="value">{{ resume.downloadCount }}</span>
            </div>
            <div class="stat-item">
              <span class="label">更新时间:</span>
              <span class="value">{{ formatTime(resume.updateTime) }}</span>
            </div>
          </div>
        </el-card>
        
        <el-empty v-if="resumeList.length === 0" description="暂无简历,快去创建一份吧!" />
      </div>
    </el-card>

    <!-- 简历编辑对话框 -->
    <el-dialog 
      v-model="dialogVisible" 
      :title="isEdit ? '编辑简历' : '创建简历'"
      width="900px"
      @closed="handleDialogClose"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <el-tabs v-model="activeTab">
          <!-- 基本信息 -->
          <el-tab-pane label="基本信息" name="basic">
            <el-form-item label="简历名称" prop="resumeName">
              <el-input v-model="form.resumeName" placeholder="请输入简历名称" />
            </el-form-item>
            <el-form-item label="是否公开">
              <el-switch v-model="form.isPublic" :active-value="1" :inactive-value="0" />
            </el-form-item>
          </el-tab-pane>

          <!-- 工作经历 -->
          <el-tab-pane label="工作经历" name="work">
            <div v-for="(item, index) in form.workExperiences" :key="index" class="form-section">
              <div class="section-header">
                <span>工作经历 {{ index + 1 }}</span>
                <el-button 
                  type="danger" 
                  size="small" 
                  text
                  @click="removeWorkExp(index)"
                >
                  删除
                </el-button>
              </div>
              
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="公司名称">
                    <el-input v-model="item.companyName" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="职位">
                    <el-input v-model="item.position" />
                  </el-form-item>
                </el-col>
              </el-row>
              
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="开始时间">
                    <el-date-picker 
                      v-model="item.startDate" 
                      type="date"
                      placeholder="选择日期"
                      style="width: 100%"
                    />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="结束时间">
                    <el-date-picker 
                      v-model="item.endDate" 
                      type="date"
                      placeholder="选择日期"
                      :disabled="item.isCurrent === 1"
                      style="width: 100%"
                    />
                    <el-checkbox v-model="item.isCurrent" :true-label="1" :false-label="0">
                      至今
                    </el-checkbox>
                  </el-form-item>
                </el-col>
              </el-row>
              
              <el-form-item label="工作描述">
                <el-input 
                  v-model="item.description" 
                  type="textarea" 
                  :rows="3"
                  placeholder="请描述您的工作内容和成就"
                />
              </el-form-item>
              
              <el-divider />
            </div>
            
            <el-button @click="addWorkExp" style="width: 100%">
              + 添加工作经历
            </el-button>
          </el-tab-pane>

          <!-- 教育经历 -->
          <el-tab-pane label="教育经历" name="education">
            <div v-for="(item, index) in form.educations" :key="index" class="form-section">
              <div class="section-header">
                <span>教育经历 {{ index + 1 }}</span>
                <el-button 
                  type="danger" 
                  size="small" 
                  text
                  @click="removeEducation(index)"
                >
                  删除
                </el-button>
              </div>
              
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="学校名称">
                    <el-input v-model="item.schoolName" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="专业">
                    <el-input v-model="item.major" />
                  </el-form-item>
                </el-col>
              </el-row>
              
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="学历">
                    <el-select v-model="item.degree" placeholder="请选择">
                      <el-option label="大专" value="大专" />
                      <el-option label="本科" value="本科" />
                      <el-option label="硕士" value="硕士" />
                      <el-option label="博士" value="博士" />
                    </el-select>
                  </el-form-item>
                </el-col>
              </el-row>
              
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="开始时间">
                    <el-date-picker 
                      v-model="item.startDate" 
                      type="date"
                      style="width: 100%"
                    />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="结束时间">
                    <el-date-picker 
                      v-model="item.endDate" 
                      type="date"
                      style="width: 100%"
                    />
                  </el-form-item>
                </el-col>
              </el-row>
              
              <el-divider />
            </div>
            
            <el-button @click="addEducation" style="width: 100%">
              + 添加教育经历
            </el-button>
          </el-tab-pane>

          <!-- 技能特长 -->
          <el-tab-pane label="技能特长" name="skills">
            <div v-for="(item, index) in form.skills" :key="index" class="skill-item">
              <el-input 
                v-model="item.skillName" 
                placeholder="技能名称"
                style="width: 200px; margin-right: 12px;"
              />
              <el-select 
                v-model="item.proficiency" 
                placeholder="熟练度"
                style="width: 120px; margin-right: 12px;"
              >
                <el-option label="了解" :value="1" />
                <el-option label="熟悉" :value="2" />
                <el-option label="精通" :value="3" />
              </el-select>
              <el-button 
                type="danger" 
                text
                @click="removeSkill(index)"
              >
                删除
              </el-button>
            </div>
            
            <el-button @click="addSkill" style="width: 100%; margin-top: 12px;">
              + 添加技能
            </el-button>
          </el-tab-pane>
        </el-tabs>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const resumeList = ref<any[]>([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const activeTab = ref('basic')
const formRef = ref()

const form = reactive({
  id: 0,
  resumeName: '',
  isPublic: 1,
  workExperiences: [] as any[],
  educations: [] as any[],
  skills: [] as any[]
})

const rules = {
  resumeName: [{ required: true, message: '请输入简历名称', trigger: 'blur' }]
}

// 加载简历列表
const loadResumeList = async () => {
  try {
    const response = await axios.get('http://localhost:8090/api/seeker/resumes', {
      params: { page: 1, size: 100 }
    })
    
    if (response.data.code === 200) {
      resumeList.value = response.data.data.records
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '加载失败')
  }
}

// 创建简历
const handleCreate = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

// 编辑简历
const handleEdit = async (resume: any) => {
  isEdit.value = true
  
  try {
    const response = await axios.get(`http://localhost:8090/api/seeker/resumes/${resume.id}`)
    
    if (response.data.code === 200) {
      const data = response.data.data
      Object.assign(form, {
        id: data.id,
        resumeName: data.resumeName,
        isPublic: data.isPublic,
        workExperiences: data.workExperiences || [],
        educations: data.educations || [],
        skills: data.skills || []
      })
      dialogVisible.value = true
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '加载失败')
  }
}

// 提交保存
const handleSubmit = async () => {
  await formRef.value.validate()
  
  try {
    let response
    if (isEdit.value) {
      response = await axios.put(`http://localhost:8090/api/seeker/resumes/${form.id}`, form)
    } else {
      response = await axios.post('http://localhost:8090/api/seeker/resumes', form)
    }
    
    if (response.data.code === 200) {
      ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
      dialogVisible.value = false
      loadResumeList()
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '保存失败')
  }
}

// 设为默认
const handleSetDefault = async (id: number) => {
  try {
    const response = await axios.put(`http://localhost:8090/api/seeker/resumes/${id}/default`)
    
    if (response.data.code === 200) {
      ElMessage.success('设置成功')
      loadResumeList()
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '设置失败')
  }
}

// 删除简历
const handleDelete = (id: number) => {
  ElMessageBox.confirm('确定要删除这份简历吗?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await axios.delete(`http://localhost:8090/api/seeker/resumes/${id}`)
      
      if (response.data.code === 200) {
        ElMessage.success('删除成功')
        loadResumeList()
      }
    } catch (error: any) {
      ElMessage.error(error.response?.data?.message || '删除失败')
    }
  })
}

// 工作经历操作
const addWorkExp = () => {
  form.workExperiences.push({
    companyName: '',
    position: '',
    startDate: '',
    endDate: '',
    isCurrent: 0,
    description: ''
  })
}

const removeWorkExp = (index: number) => {
  form.workExperiences.splice(index, 1)
}

// 教育经历操作
const addEducation = () => {
  form.educations.push({
    schoolName: '',
    major: '',
    degree: '',
    startDate: '',
    endDate: ''
  })
}

const removeEducation = (index: number) => {
  form.educations.splice(index, 1)
}

// 技能操作
const addSkill = () => {
  form.skills.push({
    skillName: '',
    proficiency: 2
  })
}

const removeSkill = (index: number) => {
  form.skills.splice(index, 1)
}

// 重置表单
const resetForm = () => {
  Object.assign(form, {
    id: 0,
    resumeName: '',
    isPublic: 1,
    workExperiences: [],
    educations: [],
    skills: []
  })
}

// 对话框关闭
const handleDialogClose = () => {
  resetForm()
  activeTab.value = 'basic'
}

// 格式化时间
const formatTime = (time: string) => {
  if (!time) return '-'
  return new Date(time).toLocaleDateString()
}

onMounted(() => {
  loadResumeList()
})
</script>

<style scoped lang="scss">
.resume-manage-page {
  padding: 20px;
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .resume-list {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
    gap: 16px;
    
    .resume-card {
      .resume-header {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        
        .resume-info {
          flex: 1;
          
          h3 {
            margin: 0 0 12px 0;
            font-size: 18px;
          }
          
          .resume-meta {
            display: flex;
            align-items: center;
            font-size: 14px;
            color: #606266;
          }
        }
        
        .resume-actions {
          display: flex;
          gap: 8px;
        }
      }
      
      .resume-stats {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: 16px;
        
        .stat-item {
          .label {
            color: #909399;
            font-size: 14px;
          }
          
          .value {
            margin-left: 8px;
            font-weight: bold;
          }
        }
      }
    }
  }
  
  .form-section {
    margin-bottom: 24px;
    
    .section-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 16px;
      font-weight: bold;
    }
  }
  
  .skill-item {
    margin-bottom: 12px;
  }
}
</style>
