<template>
  <div class="resume-edit-page">
    <!-- 顶部导航栏 -->
    <div class="top-bar">
      <div class="left-section">
        <el-button text @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
          简历
        </el-button>
      </div>
      <div class="center-section">
        <el-input v-model="form.resumeName" placeholder="未命名简历" class="resume-name-input" />
      </div>
      <div class="right-section">
        <el-button @click="handleSave">保存</el-button>
        <el-button type="primary" @click="handleDownload">
          <el-icon><Download /></el-icon>
          下载
        </el-button>
      </div>
    </div>

    <!-- 主内容区 -->
    <div class="main-content">
      <!-- 左侧编辑区 - 独立滚动 -->
      <div class="edit-panel">
        <div class="edit-scroll">
          <!-- 个人信息 -->
          <div class="section-card">
            <div class="section-header" @click="toggleSection('personal')">
              <span class="section-title">个人信息</span>
              <el-icon :class="{ rotated: !sections.personal }"><ArrowUp /></el-icon>
            </div>
            <div class="section-content" v-show="sections.personal">
              <!-- 头像和姓名 -->
              <div class="avatar-name-row">
                <div class="avatar-upload">
                  <el-upload class="avatar-uploader" :show-file-list="false" :http-request="uploadAvatar">
                    <el-avatar v-if="form.avatar" :size="72" :src="getAvatarUrl(form.avatar)" />
                    <div v-else class="avatar-placeholder"><el-icon><Camera /></el-icon></div>
                  </el-upload>
                </div>
                <div class="field-group" style="flex: 1">
                  <label>姓名</label>
                  <el-input v-model="form.realName" placeholder="请输入姓名" />
                </div>
              </div>
              <el-checkbox v-model="form.hideAvatar" class="option-check">简历中隐藏头像</el-checkbox>
              
              <!-- 联系方式 -->
              <div class="form-grid">
                <div class="field-group">
                  <label>邮箱</label>
                  <el-input v-model="form.email" placeholder="请输入邮箱" />
                </div>
                <div class="field-group">
                  <label>电话</label>
                  <el-input v-model="form.phone" placeholder="请输入电话" />
                </div>
              </div>
              
              <!-- 期望信息 -->
              <div class="form-grid">
                <div class="field-group">
                  <label>期望职位</label>
                  <el-input v-model="form.expectedPosition" placeholder="如: 前端工程师" />
                </div>
                <div class="field-group">
                  <label>期望薪资</label>
                  <el-input v-model="form.expectedSalary" placeholder="如: 15k-20k" />
                </div>
              </div>
              <div class="field-group">
                <label>期望工作城市</label>
                <el-input v-model="form.expectedCity" placeholder="请输入期望城市" />
              </div>
              
              <div class="field-group">
                <label>现居地址</label>
                <el-input v-model="form.address" placeholder="请输入地址" />
              </div>
            </div>
          </div>

          <!-- 自我评价 -->
          <div class="section-card">
            <div class="section-header" @click="toggleSection('summary')">
              <span class="section-title">自我评价</span>
              <el-icon :class="{ rotated: !sections.summary }"><ArrowUp /></el-icon>
            </div>
            <div class="section-content" v-show="sections.summary">
              <div class="field-group">
                <el-input v-model="form.summary" type="textarea" :rows="4" 
                  placeholder="简要介绍您的职业背景、核心技能和职业目标..." />
              </div>
            </div>
          </div>

          <!-- 教育背景 -->
          <div class="section-card">
            <div class="section-header" @click="toggleSection('education')">
              <span class="section-title">教育背景</span>
              <div class="section-actions">
                <el-button text circle size="small" @click.stop="addEducation"><el-icon><Plus /></el-icon></el-button>
                <el-icon :class="{ rotated: !sections.education }"><ArrowUp /></el-icon>
              </div>
            </div>
            <div class="section-content" v-show="sections.education">
              <div v-for="(edu, index) in form.educations" :key="index" class="item-card">
                <div class="item-header">
                  <span class="item-title">{{ edu.schoolName || '教育经历 ' + (index + 1) }}</span>
                  <el-button text type="danger" size="small" @click="removeEducation(index)"><el-icon><Delete /></el-icon></el-button>
                </div>
                <div class="edu-form">
                  <div class="edu-row">
                    <div class="edu-field">
                      <label>学校名称</label>
                      <el-input v-model="edu.schoolName" placeholder="请输入" />
                    </div>
                    <div class="edu-field">
                      <label>专业</label>
                      <el-input v-model="edu.major" placeholder="请输入" />
                    </div>
                  </div>
                  <div class="edu-row">
                    <div class="edu-field edu-degree">
                      <label>学历</label>
                      <el-select v-model="edu.degree" placeholder="请选择" style="width: 100%">
                        <el-option label="大专" value="大专" /><el-option label="本科" value="本科" />
                        <el-option label="硕士" value="硕士" /><el-option label="博士" value="博士" />
                      </el-select>
                    </div>
                    <div class="edu-field edu-date">
                      <label>开始时间</label>
                      <el-date-picker v-model="edu.startDate" type="month" placeholder="开始" format="YYYY/MM" value-format="YYYY-MM" style="width: 100%" />
                    </div>
                    <div class="edu-field edu-date">
                      <label>结束时间</label>
                      <el-date-picker v-model="edu.endDate" type="month" placeholder="结束" format="YYYY/MM" value-format="YYYY-MM" style="width: 100%" />
                    </div>
                  </div>
                </div>
              </div>
              <el-button class="add-btn" @click="addEducation"><el-icon><Plus /></el-icon>添加教育背景</el-button>
            </div>
          </div>

          <!-- 工作经历 -->
          <div class="section-card">
            <div class="section-header" @click="toggleSection('work')">
              <span class="section-title">工作经历</span>
              <div class="section-actions">
                <el-button text circle size="small" @click.stop="addWorkExp"><el-icon><Plus /></el-icon></el-button>
                <el-icon :class="{ rotated: !sections.work }"><ArrowUp /></el-icon>
              </div>
            </div>
            <div class="section-content" v-show="sections.work">
              <div v-for="(work, index) in form.workExperiences" :key="index" class="item-card">
                <div class="item-header">
                  <span class="item-title">{{ work.companyName || '工作经历 ' + (index + 1) }}</span>
                  <el-button text type="danger" size="small" @click="removeWorkExp(index)"><el-icon><Delete /></el-icon></el-button>
                </div>
                <div class="form-grid">
                  <div class="field-group"><label>公司名称</label><el-input v-model="work.companyName" placeholder="请输入" /></div>
                  <div class="field-group"><label>职位</label><el-input v-model="work.position" placeholder="请输入" /></div>
                </div>
                <div class="form-grid">
                  <div class="field-group"><label>开始时间</label>
                    <el-date-picker v-model="work.startDate" type="month" placeholder="开始" format="YYYY/MM" value-format="YYYY-MM" style="width:100%" />
                  </div>
                  <div class="field-group"><label>结束时间</label>
                    <el-date-picker v-model="work.endDate" type="month" placeholder="结束" format="YYYY/MM" value-format="YYYY-MM" :disabled="work.isCurrent" style="width:100%" />
                  </div>
                </div>
                <el-checkbox v-model="work.isCurrent" class="option-check">至今在职</el-checkbox>
                <div class="field-group">
                  <label>工作描述</label>
                  <el-input v-model="work.description" type="textarea" :rows="3" placeholder="请描述您的工作内容和成就" />
                </div>
              </div>
              <el-button class="add-btn" @click="addWorkExp"><el-icon><Plus /></el-icon>添加工作经历</el-button>
            </div>
          </div>

          <!-- 项目经历 -->
          <div class="section-card">
            <div class="section-header" @click="toggleSection('projects')">
              <span class="section-title">项目经历</span>
              <div class="section-actions">
                <el-button text circle size="small" @click.stop="addProject"><el-icon><Plus /></el-icon></el-button>
                <el-icon :class="{ rotated: !sections.projects }"><ArrowUp /></el-icon>
              </div>
            </div>
            <div class="section-content" v-show="sections.projects">
              <div v-for="(proj, index) in form.projects" :key="index" class="item-card">
                <div class="item-header">
                  <span class="item-title">{{ proj.projectName || '项目 ' + (index + 1) }}</span>
                  <el-button text type="danger" size="small" @click="removeProject(index)"><el-icon><Delete /></el-icon></el-button>
                </div>
                <div class="form-grid">
                  <div class="field-group"><label>项目名称</label><el-input v-model="proj.projectName" placeholder="请输入" /></div>
                  <div class="field-group"><label>担任角色</label><el-input v-model="proj.role" placeholder="如: 前端负责人" /></div>
                </div>
                <div class="form-grid">
                  <div class="field-group"><label>开始时间</label>
                    <el-date-picker v-model="proj.startDate" type="month" placeholder="开始" format="YYYY/MM" value-format="YYYY-MM" style="width:100%" />
                  </div>
                  <div class="field-group"><label>结束时间</label>
                    <el-date-picker v-model="proj.endDate" type="month" placeholder="结束" format="YYYY/MM" value-format="YYYY-MM" style="width:100%" />
                  </div>
                </div>
                <div class="field-group">
                  <label>项目描述</label>
                  <el-input v-model="proj.description" type="textarea" :rows="3" placeholder="请描述项目背景、您的职责和成果" />
                </div>
              </div>
              <el-button class="add-btn" @click="addProject"><el-icon><Plus /></el-icon>添加项目经历</el-button>
            </div>
          </div>

          <!-- 技能特长 -->
          <div class="section-card">
            <div class="section-header" @click="toggleSection('skills')">
              <span class="section-title">技能特长</span>
              <div class="section-actions">
                <el-button text circle size="small" @click.stop="addSkill"><el-icon><Plus /></el-icon></el-button>
                <el-icon :class="{ rotated: !sections.skills }"><ArrowUp /></el-icon>
              </div>
            </div>
            <div class="section-content" v-show="sections.skills">
              <div v-for="(skill, index) in form.skills" :key="index" class="item-card skill-card">
                <div class="item-header">
                  <span class="item-title">{{ skill.skillName || '技能 ' + (index + 1) }}</span>
                  <el-button text type="danger" size="small" @click="removeSkill(index)"><el-icon><Delete /></el-icon></el-button>
                </div>
                <div class="form-grid">
                  <div class="field-group"><label>技能名称</label><el-input v-model="skill.skillName" placeholder="如: Vue.js、Java" /></div>
                  <div class="field-group"><label>熟练程度</label>
                    <el-select v-model="skill.level" placeholder="请选择">
                      <el-option label="了解" value="了解" /><el-option label="熟悉" value="熟悉" />
                      <el-option label="熟练" value="熟练" /><el-option label="精通" value="精通" />
                    </el-select>
                  </div>
                </div>
                <div class="field-group"><label>技能描述</label><el-input v-model="skill.description" type="textarea" :rows="2" placeholder="描述您对该技能的应用经验（选填）" /></div>
              </div>
              <el-button class="add-btn" @click="addSkill"><el-icon><Plus /></el-icon>添加技能</el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧预览区 - 独立滚动 -->
      <div class="preview-panel">
        <div class="preview-scroll">
          <div class="a4-pages">
            <!-- 动态生成的A4页面 -->
            <div v-for="(page, pageIndex) in pages" :key="pageIndex" class="a4-page">
              <div class="page-number">{{ pageIndex + 1 }} / {{ pages.length }}</div>
              
              <!-- 第一页包含头部 -->
              <template v-if="pageIndex === 0">
                <div class="preview-header-section">
                  <div class="header-avatar" v-if="!form.hideAvatar && form.avatar">
                    <el-avatar :size="50" :src="getAvatarUrl(form.avatar)" />
                  </div>
                  <div class="header-info">
                    <div class="info-row-1">
                      <span class="info-name">{{ form.realName || '姓名' }}</span>
                      <span class="info-expect">
                        <template v-if="form.expectedPosition">{{ form.expectedPosition }}</template>
                        <template v-if="form.expectedCity"><template v-if="form.expectedPosition"> · </template>{{ form.expectedCity }}</template>
                        <template v-if="form.expectedSalary"><template v-if="form.expectedPosition || form.expectedCity"> · </template>{{ form.expectedSalary }}</template>
                      </span>
                    </div>
                    <div class="info-contact">
                      <span v-if="form.phone"><el-icon><Phone /></el-icon>{{ form.phone }}</span>
                      <span v-if="form.email"><el-icon><Message /></el-icon>{{ form.email }}</span>
                    </div>
                  </div>
                </div>
              </template>
              
              <!-- 页面内容块 -->
              <template v-for="(block, blockIndex) in page.blocks" :key="blockIndex">
                <!-- 自我评价 -->
                <div v-if="block.type === 'summary'" class="preview-section">
                  <div class="section-title-bar"><span class="section-icon">📝</span>自我评价</div>
                  <p class="preview-text">{{ form.summary }}</p>
                </div>
                
                <!-- 教育背景标题 -->
                <div v-if="block.type === 'education-title'" class="preview-section section-title-only">
                  <div class="section-title-bar"><span class="section-icon">🎓</span>教育背景</div>
                </div>
                <!-- 教育背景项 -->
                <div v-if="block.type === 'education-item'" class="preview-section-item">
                  <div class="preview-item">
                    <div class="item-row">
                      <span class="item-main">{{ block.data.schoolName || '学校' }}</span>
                      <span class="item-date">{{ formatDate(block.data.startDate) }} - {{ formatDate(block.data.endDate) }}</span>
                    </div>
                    <div class="item-sub">{{ block.data.major }}<span v-if="block.data.degree"> · {{ block.data.degree }}</span></div>
                  </div>
                </div>
                
                <!-- 工作经历标题 -->
                <div v-if="block.type === 'work-title'" class="preview-section section-title-only">
                  <div class="section-title-bar"><span class="section-icon">💼</span>工作经历</div>
                </div>
                <!-- 工作经历项 -->
                <div v-if="block.type === 'work-item'" class="preview-section-item">
                  <div class="preview-item">
                    <div class="item-row">
                      <span class="item-main">{{ block.data.companyName || '公司' }}</span>
                      <span class="item-date">{{ formatDate(block.data.startDate) }} - {{ block.data.isCurrent ? '至今' : formatDate(block.data.endDate) }}</span>
                    </div>
                    <div class="item-sub">{{ block.data.position }}</div>
                    <p class="item-desc" v-if="block.data.description">{{ block.data.description }}</p>
                  </div>
                </div>
                
                <!-- 项目经历标题 -->
                <div v-if="block.type === 'project-title'" class="preview-section section-title-only">
                  <div class="section-title-bar"><span class="section-icon">🚀</span>项目经历</div>
                </div>
                <!-- 项目经历项 -->
                <div v-if="block.type === 'project-item'" class="preview-section-item">
                  <div class="preview-item">
                    <div class="item-row">
                      <span class="item-main">{{ block.data.projectName || '项目' }}</span>
                      <span class="item-date">{{ formatDate(block.data.startDate) }} - {{ formatDate(block.data.endDate) }}</span>
                    </div>
                    <div class="item-sub">{{ block.data.role }}</div>
                    <p class="item-desc" v-if="block.data.description">{{ block.data.description }}</p>
                  </div>
                </div>
                
                <!-- 技能特长 -->
                <div v-if="block.type === 'skills'" class="preview-section">
                  <div class="section-title-bar"><span class="section-icon">⭐</span>技能特长</div>
                  <div class="skills-list">
                    <div v-for="(skill, i) in form.skills" :key="i" class="skill-item">
                      <div class="skill-header">
                        <span class="skill-name">{{ skill.skillName }}</span>
                        <span class="skill-level" v-if="skill.level">{{ skill.level }}</span>
                      </div>
                      <p class="skill-desc" v-if="skill.description">{{ skill.description }}</p>
                    </div>
                  </div>
                </div>
              </template>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Download, ArrowUp, Plus, Delete, Camera, Message, Phone } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()
const route = useRoute()
const isEdit = ref(false)
const resumeId = ref<number | null>(null)

const sections = reactive({ personal: true, summary: true, education: true, work: true, projects: true, skills: true })

const form = reactive({
  resumeName: '',
  avatar: '',
  realName: '',
  hideAvatar: false,
  email: '',
  phone: '',
  expectedPosition: '',
  expectedSalary: '',
  expectedCity: '',
  address: '',
  summary: '',
  educations: [] as any[],
  workExperiences: [] as any[],
  projects: [] as any[],
  skills: [] as any[]
})

// A4页面高度（像素），420宽度对应594高度
const A4_PAGE_HEIGHT = 560 // 留一些边距
const HEADER_HEIGHT = 70 // 头部高度
const SECTION_TITLE_HEIGHT = 35 // 区块标题高度
const SUMMARY_BASE_HEIGHT = 50 // 自我评价基础高度
const ITEM_BASE_HEIGHT = 45 // 每项基础高度
const ITEM_WITH_DESC_HEIGHT = 80 // 带描述的项高度
const SKILLS_HEIGHT = 60 // 技能区块高度

// 估算文本高度
const estimateTextHeight = (text: string, baseHeight: number) => {
  if (!text) return baseHeight
  const lines = Math.ceil(text.length / 35) // 大约每行35个字符
  return baseHeight + Math.max(0, lines - 2) * 14
}

// 计算分页
const pages = computed(() => {
  const result: { blocks: any[] }[] = []
  let currentPage: any[] = []
  let currentHeight = HEADER_HEIGHT // 第一页从头部开始
  
  const addBlock = (block: any, height: number) => {
    if (currentHeight + height > A4_PAGE_HEIGHT && currentPage.length > 0) {
      result.push({ blocks: currentPage })
      currentPage = []
      currentHeight = 0
    }
    currentPage.push(block)
    currentHeight += height
  }
  
  // 自我评价
  if (form.summary) {
    const height = estimateTextHeight(form.summary, SUMMARY_BASE_HEIGHT)
    addBlock({ type: 'summary' }, height)
  }
  
  // 教育背景
  if (form.educations.length > 0) {
    addBlock({ type: 'education-title' }, SECTION_TITLE_HEIGHT)
    form.educations.forEach((edu) => {
      addBlock({ type: 'education-item', data: edu }, ITEM_BASE_HEIGHT)
    })
  }
  
  // 工作经历
  if (form.workExperiences.length > 0) {
    addBlock({ type: 'work-title' }, SECTION_TITLE_HEIGHT)
    form.workExperiences.forEach((work) => {
      const height = work.description 
        ? estimateTextHeight(work.description, ITEM_WITH_DESC_HEIGHT)
        : ITEM_BASE_HEIGHT
      addBlock({ type: 'work-item', data: work }, height)
    })
  }
  
  // 项目经历
  if (form.projects.length > 0) {
    addBlock({ type: 'project-title' }, SECTION_TITLE_HEIGHT)
    form.projects.forEach((proj) => {
      const height = proj.description 
        ? estimateTextHeight(proj.description, ITEM_WITH_DESC_HEIGHT)
        : ITEM_BASE_HEIGHT
      addBlock({ type: 'project-item', data: proj }, height)
    })
  }
  
  // 技能特长
  if (form.skills.length > 0) {
    const skillsHeight = SKILLS_HEIGHT + Math.ceil(form.skills.length / 4) * 25
    addBlock({ type: 'skills' }, skillsHeight)
  }
  
  // 添加最后一页
  if (currentPage.length > 0) {
    result.push({ blocks: currentPage })
  }
  
  // 确保至少有一页
  if (result.length === 0) {
    result.push({ blocks: [] })
  }
  
  return result
})

const toggleSection = (s: string) => { sections[s as keyof typeof sections] = !sections[s as keyof typeof sections] }

const getAvatarUrl = (url: string) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return `http://localhost:8080${url}`
}

const uploadAvatar = async (options: any) => {
  const formData = new FormData()
  formData.append('file', options.file)
  try {
    const res = await request.post('/upload/image', formData, { headers: { 'Content-Type': 'multipart/form-data' } })
    if (res.code === 200 && res.data) { 
      form.avatar = res.data.url
      ElMessage.success('上传成功') 
    } else {
      ElMessage.error(res.msg || '上传失败')
    }
  } catch (e) { ElMessage.error('上传失败') }
}

const addEducation = () => { form.educations.push({ schoolName: '', major: '', degree: '', startDate: '', endDate: '' }) }
const removeEducation = (i: number) => { form.educations.splice(i, 1) }

const addWorkExp = () => { form.workExperiences.push({ companyName: '', position: '', startDate: '', endDate: '', isCurrent: false, description: '' }) }
const removeWorkExp = (i: number) => { form.workExperiences.splice(i, 1) }

const addProject = () => { form.projects.push({ projectName: '', role: '', startDate: '', endDate: '', description: '' }) }
const removeProject = (i: number) => { form.projects.splice(i, 1) }

const addSkill = () => { form.skills.push({ skillName: '', level: '', description: '' }) }
const removeSkill = (i: number) => { form.skills.splice(i, 1) }

const formatDate = (d: any) => { if (!d) return ''; const date = new Date(d); return `${date.getFullYear()}/${String(date.getMonth()+1).padStart(2,'0')}` }

// 将 YYYY-MM 格式转换为 YYYY-MM-01 格式（后端需要完整日期）
const formatDateForSave = (date: string) => {
  if (!date) return null
  // 如果已经是完整日期格式，直接返回
  if (date.match(/^\d{4}-\d{2}-\d{2}$/)) return date
  // 如果是 YYYY-MM 格式，添加 -01
  if (date.match(/^\d{4}-\d{2}$/)) return `${date}-01`
  return date
}

const goBack = () => { router.push('/seeker/resume') }

const handleSave = async () => {
  if (!form.resumeName) form.resumeName = '未命名简历'
  
  // 构建保存数据，转换日期格式和布尔值
  const saveData = {
    ...form,
    hideAvatar: form.hideAvatar ? 1 : 0,  // 转换为整数
    educations: form.educations.map(edu => ({
      ...edu,
      startDate: formatDateForSave(edu.startDate),
      endDate: formatDateForSave(edu.endDate)
    })),
    workExperiences: form.workExperiences.map(work => ({
      ...work,
      startDate: formatDateForSave(work.startDate),
      endDate: work.isCurrent ? null : formatDateForSave(work.endDate),
      isCurrent: work.isCurrent ? 1 : 0  // 转换为整数
    })),
    projects: form.projects.map(proj => ({
      ...proj,
      startDate: formatDateForSave(proj.startDate),
      endDate: formatDateForSave(proj.endDate)
    }))
  }
  
  try {
    const res = isEdit.value && resumeId.value 
      ? await request.put(`/seeker/resumes/${resumeId.value}`, saveData)
      : await request.post('/seeker/resumes', saveData)
    if (res.code === 200) {
      ElMessage.success('保存成功')
      if (!isEdit.value) { resumeId.value = res.data; isEdit.value = true }
    }
  } catch (e: any) { ElMessage.error(e.message || '保存失败') }
}

const handleDownload = () => { ElMessage.info('下载功能开发中...') }

// 加载用户信息填充表单
const loadUserInfo = async () => {
  try {
    const res = await request.get('/seeker/profile')
    if (res.code === 200 && res.data) {
      const u = res.data
      form.realName = u.realName || ''
      form.email = u.email || ''
      form.phone = u.phone || ''
      form.avatar = u.avatar || ''
      form.expectedPosition = u.expectedPosition || ''
      form.expectedSalary = u.expectedSalary || ''
      form.expectedCity = u.expectedCity || ''
      form.address = u.address || ''
    }
  } catch (e) { console.log('加载用户信息失败') }
}

const loadResume = async (id: number) => {
  try {
    const res = await request.get(`/seeker/resumes/${id}`)
    if (res.code === 200) { Object.assign(form, res.data) }
  } catch (e) { ElMessage.error('加载简历失败') }
}

onMounted(async () => {
  const id = route.params.id
  if (id && id !== 'new') {
    resumeId.value = Number(id)
    isEdit.value = true
    await loadResume(Number(id))
  } else {
    await loadUserInfo()
  }
})
</script>

<style scoped lang="scss">
.resume-edit-page {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f0f2f5;
}

.top-bar {
  height: 56px;
  background: #1a1a2e;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  flex-shrink: 0;
  
  .left-section .el-button { color: #fff; &:hover { color: #67C23A; } }
  .center-section {
    .resume-name-input {
      width: 200px;
      :deep(.el-input__wrapper) { background: transparent; box-shadow: none;
        .el-input__inner { color: #fff; text-align: center; font-size: 16px; &::placeholder { color: rgba(255,255,255,0.6); } }
      }
    }
  }
  .right-section { display: flex; gap: 12px;
    .el-button--primary { background: #67C23A; border-color: #67C23A; }
  }
}

.main-content {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.edit-panel {
  width: 50%;
  background: #fff;
  display: flex;
  flex-direction: column;
  
  .edit-scroll {
    flex: 1;
    overflow-y: auto;
    padding: 20px;
    
    &::-webkit-scrollbar { width: 6px; }
    &::-webkit-scrollbar-thumb { background: #ddd; border-radius: 3px; }
    &::-webkit-scrollbar-thumb:hover { background: #ccc; }
  }
}

.section-card {
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  margin-bottom: 16px;
  
  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 16px;
    background: #fafafa;
    cursor: pointer;
    .section-title { font-size: 15px; font-weight: 600; color: #1a1a2e; }
    .section-actions { display: flex; align-items: center; gap: 6px; color: #909399; }
    .el-icon { transition: transform 0.3s; &.rotated { transform: rotate(180deg); } }
  }
  
  .section-content { padding: 16px; }
}

.field-group {
  margin-bottom: 14px;
  label { display: block; font-size: 13px; color: #606266; margin-bottom: 6px; }
  .el-input, .el-select { width: 100%; }
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

.avatar-name-row {
  display: flex;
  gap: 16px;
  align-items: flex-start;
  margin-bottom: 14px;
  
  .avatar-upload {
    .avatar-placeholder {
      width: 72px; height: 72px;
      border: 2px dashed #dcdfe6;
      border-radius: 8px;
      display: flex;
      align-items: center;
      justify-content: center;
      cursor: pointer;
      .el-icon { font-size: 22px; color: #909399; }
      &:hover { border-color: #67C23A; .el-icon { color: #67C23A; } }
    }
  }
}

.option-check { margin-bottom: 10px; }

.item-card {
  background: #f9fafb;
  padding: 14px;
  border-radius: 6px;
  margin-bottom: 12px;
  
  .item-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
    padding-bottom: 10px;
    border-bottom: 1px solid #eee;
    .item-title { font-weight: 600; color: #1a1a2e; font-size: 14px; }
  }
  
  &.skill-card { padding: 12px; }
}

.add-btn {
  width: 100%;
  border-style: dashed;
  color: #67C23A;
  border-color: #67C23A;
  &:hover { background: rgba(103, 194, 58, 0.08); }
}

// 教育经历表单布局
.edu-form {
  .edu-row {
    display: flex;
    gap: 14px;
    margin-bottom: 14px;
    
    &:last-child {
      margin-bottom: 0;
    }
  }
  
  .edu-field {
    flex: 1;
    min-width: 0; // 防止flex子项溢出
    
    label {
      display: block;
      font-size: 13px;
      color: #606266;
      margin-bottom: 6px;
    }
    
    :deep(.el-input),
    :deep(.el-select),
    :deep(.el-date-editor) {
      width: 100% !important;
    }
    
    :deep(.el-select) {
      .el-input {
        width: 100% !important;
      }
    }
  }
  
  .edu-degree {
    flex: 0 0 120px; // 稍微加宽一点
  }
  
  .edu-date {
    flex: 1;
    
    :deep(.el-date-editor.el-input) {
      width: 100% !important;
    }
  }
}

.preview-panel {
  width: 50%;
  background: #525659;
  display: flex;
  flex-direction: column;
  
  .preview-scroll {
    flex: 1;
    overflow-y: auto;
    padding: 20px;
    
    &::-webkit-scrollbar { width: 6px; }
    &::-webkit-scrollbar-thumb { background: #888; border-radius: 3px; }
  }
}

// A4多页容器
.a4-pages {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 24px;
}

// 单个A4页面
.a4-page {
  width: 420px;
  height: 594px; // A4比例 420 * 1.414
  background: #fff;
  box-shadow: 0 2px 12px rgba(0,0,0,0.3);
  flex-shrink: 0;
  position: relative;
  overflow: hidden;
  
  .page-number {
    position: absolute;
    bottom: 8px;
    right: 12px;
    font-size: 10px;
    color: #999;
  }
  
  // 头部区域
  .preview-header-section {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px 16px;
    background: #1a1a2e;
    
    .header-avatar {
      flex-shrink: 0;
      .el-avatar { 
        border: 2px solid rgba(255,255,255,0.2);
        background: #fff;
      }
    }
    
    .header-info {
      flex: 1;
      
      .info-row-1 {
        display: flex;
        align-items: baseline;
        gap: 8px;
        margin-bottom: 4px;
        flex-wrap: wrap;
        
        .info-name {
          font-size: 16px;
          font-weight: 600;
          color: #fff;
        }
        
        .info-expect {
          font-size: 10px;
          color: #67C23A;
        }
      }
      
      .info-contact {
        display: flex;
        align-items: center;
        gap: 10px;
        font-size: 10px;
        color: rgba(255,255,255,0.85);
        
        span {
          display: flex;
          align-items: center;
          gap: 3px;
          .el-icon { font-size: 11px; color: #67C23A; }
        }
      }
    }
  }
  
  // 内容区块
  .preview-section {
    padding: 8px 16px;
    
    &.section-title-only {
      padding-bottom: 0;
    }
    
    .section-title-bar {
      display: flex;
      align-items: center;
      gap: 4px;
      font-size: 12px;
      font-weight: 600;
      color: #1a1a2e;
      margin-bottom: 6px;
      padding-bottom: 3px;
      border-bottom: 2px solid #67C23A;
      
      .section-icon { font-size: 11px; }
    }
    
    .preview-text {
      font-size: 10px;
      color: #606266;
      line-height: 1.5;
      margin: 0;
    }
  }
  
  .preview-section-item {
    padding: 0 16px 6px;
    
    .preview-item {
      padding-bottom: 6px;
      border-bottom: 1px dashed #eee;
      
      &:last-child { border-bottom: none; }
      
      .item-row {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 1px;
        
        .item-main { font-size: 11px; font-weight: 600; color: #1a1a2e; }
        .item-date { font-size: 9px; color: #909399; white-space: nowrap; }
      }
      
      .item-sub {
        font-size: 10px;
        color: #67C23A;
        margin-bottom: 2px;
      }
      
      .item-desc {
        font-size: 9px;
        color: #606266;
        line-height: 1.4;
        margin: 2px 0 0;
        white-space: pre-wrap;
      }
    }
  }
  
  .skills-list {
    .skill-item {
      margin-bottom: 6px;
      padding-bottom: 6px;
      border-bottom: 1px dashed #eee;
      
      &:last-child {
        margin-bottom: 0;
        padding-bottom: 0;
        border-bottom: none;
      }
      
      .skill-header {
        display: flex;
        align-items: center;
        gap: 6px;
        margin-bottom: 2px;
        
        .skill-name {
          font-size: 11px;
          font-weight: 600;
          color: #1a1a2e;
        }
        
        .skill-level {
          font-size: 9px;
          color: #67C23A;
          padding: 1px 4px;
          background: rgba(103, 194, 58, 0.1);
          border-radius: 2px;
        }
      }
      
      .skill-desc {
        font-size: 9px;
        color: #606266;
        line-height: 1.4;
        margin: 0;
        white-space: pre-wrap;
      }
    }
  }
}

@media (max-width: 1024px) {
  .main-content { flex-direction: column; }
  .edit-panel, .preview-panel { width: 100%; height: 50vh; }
}
</style>
