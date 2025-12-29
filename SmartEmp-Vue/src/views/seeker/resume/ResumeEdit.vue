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
        <el-button @click="handleUploadPdf" :loading="parsing">
          <el-icon><Upload /></el-icon>
          上传PDF简历
        </el-button>
        <el-button @click="handleAiReview" :loading="reviewing" :disabled="!resumeId">
          🤖 AI点评
        </el-button>
        <el-button @click="handleSave">保存</el-button>
        <el-button type="primary" @click="handleDownload" :loading="downloading">
          <el-icon><Download /></el-icon>
          下载
        </el-button>
      </div>
    </div>

    <!-- 隐藏的文件上传input -->
    <input 
      ref="pdfInputRef"
      type="file" 
      accept=".pdf,application/pdf" 
      style="display: none"
      @change="handlePdfFileChange"
    />

    <!-- PDF解析结果预览弹窗 -->
    <el-dialog
      v-model="parseResultVisible"
      title="PDF简历解析结果"
      width="700px"
      :close-on-click-modal="false"
    >
      <div class="parse-result-dialog">
        <el-alert 
          title="解析结果可能不完全准确，请仔细核对后再导入" 
          type="warning" 
          :closable="false"
          show-icon
          style="margin-bottom: 16px"
        />
        
        <div v-if="parsedData" class="parsed-content">
          <!-- 基本信息 -->
          <div class="parsed-section">
            <h4>基本信息</h4>
            <div class="parsed-grid">
              <div class="parsed-item">
                <label>姓名</label>
                <el-input v-model="parsedData.realName" size="small" />
              </div>
              <div class="parsed-item">
                <label>电话</label>
                <el-input v-model="parsedData.phone" size="small" />
              </div>
              <div class="parsed-item">
                <label>邮箱</label>
                <el-input v-model="parsedData.email" size="small" />
              </div>
              <div class="parsed-item">
                <label>期望职位</label>
                <el-input v-model="parsedData.expectedPosition" size="small" />
              </div>
            </div>
          </div>
          
          <!-- 教育背景 -->
          <div class="parsed-section" v-if="parsedData.educations?.length">
            <h4>教育背景 ({{ parsedData.educations.length }}条)</h4>
            <div v-for="(edu, idx) in parsedData.educations" :key="idx" class="parsed-item-card">
              <span>{{ edu.schoolName }} - {{ edu.major }} - {{ edu.degree }}</span>
            </div>
          </div>
          
          <!-- 工作经历 -->
          <div class="parsed-section" v-if="parsedData.workExperiences?.length">
            <h4>工作经历 ({{ parsedData.workExperiences.length }}条)</h4>
            <div v-for="(work, idx) in parsedData.workExperiences" :key="idx" class="parsed-item-card">
              <span>{{ work.companyName }} - {{ work.position }}</span>
            </div>
          </div>
          
          <!-- 项目经历 -->
          <div class="parsed-section" v-if="parsedData.projects?.length">
            <h4>项目经历 ({{ parsedData.projects.length }}条)</h4>
            <div v-for="(proj, idx) in parsedData.projects" :key="idx" class="parsed-item-card">
              <span>{{ proj.projectName }} - {{ proj.role }}</span>
            </div>
          </div>
          
          <!-- 技能 -->
          <div class="parsed-section" v-if="parsedData.skills?.length">
            <h4>技能特长 ({{ parsedData.skills.length }}项)</h4>
            <div class="skill-list-preview">
              <div v-for="(skill, idx) in parsedData.skills" :key="idx" class="skill-preview-item">
                <div class="skill-preview-header">
                  <el-input v-model="skill.skillName" size="small" placeholder="技能名称" style="width: 150px" />
                  <el-select v-model="skill.level" size="small" placeholder="熟练度" style="width: 100px">
                    <el-option label="了解" value="了解" />
                    <el-option label="熟悉" value="熟悉" />
                    <el-option label="熟练" value="熟练" />
                    <el-option label="精通" value="精通" />
                  </el-select>
                </div>
                <el-input v-model="skill.description" type="textarea" :rows="2" size="small" placeholder="技能描述（选填）" style="margin-top: 6px" />
              </div>
            </div>
          </div>
          
          <!-- 自我评价 -->
          <div class="parsed-section" v-if="parsedData.summary">
            <h4>自我评价</h4>
            <el-input v-model="parsedData.summary" type="textarea" :rows="3" size="small" />
          </div>
        </div>
        
        <!-- 导入选项 -->
        <div class="import-options" v-if="hasExistingContent">
          <el-radio-group v-model="importMode">
            <el-radio value="replace">覆盖现有内容</el-radio>
            <el-radio value="append">追加到现有内容</el-radio>
          </el-radio-group>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="parseResultVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmImport">确认导入</el-button>
      </template>
    </el-dialog>

    <!-- AI点评弹窗 -->
    <el-dialog
      v-model="reviewDialogVisible"
      title="🤖 AI简历点评"
      width="800px"
      :close-on-click-modal="false"
    >
      <div class="review-dialog-content">
        <div v-if="reviewing" class="loading-state">
          <div class="loading-spinner"></div>
          <p>AI正在分析您的简历，请稍候...</p>
        </div>
        <div v-else class="review-content" v-html="renderMarkdown(reviewContent)"></div>
      </div>
    </el-dialog>

    <!-- PDF解析加载弹窗 -->
    <el-dialog
      v-model="parseLoadingVisible"
      title="📄 PDF简历解析"
      width="400px"
      :close-on-click-modal="false"
      :show-close="false"
    >
      <div class="review-dialog-content">
        <div class="loading-state">
          <div class="loading-spinner"></div>
          <p>AI正在解析您的PDF简历，请稍候...</p>
          <p class="loading-tip">解析时间取决于简历内容长度，通常需要10-30秒</p>
        </div>
      </div>
    </el-dialog>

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
        <div class="preview-scroll" ref="previewScrollRef">
          <!-- A4纸张容器 - 固定尺寸，缩放适配 -->
          <div class="a4-paper-wrapper" :style="{ transform: `scale(${previewScale})` }">
            <!-- 多页A4纸 -->
            <div v-for="(page, pageIdx) in paginatedContent" :key="pageIdx" class="a4-paper">
              <!-- 第一页显示头部 -->
              <div v-if="pageIdx === 0" class="resume-header">
                <div class="header-avatar" v-if="!form.hideAvatar && form.avatar">
                  <img :src="getAvatarUrl(form.avatar)" alt="avatar" />
                </div>
                <div class="header-info">
                  <div class="header-name">{{ form.realName || '姓名' }}</div>
                  <div class="header-expect">
                    <span v-if="form.expectedPosition">{{ form.expectedPosition }}</span>
                    <span v-if="form.expectedCity">{{ form.expectedCity }}</span>
                    <span v-if="form.expectedSalary">{{ form.expectedSalary }}</span>
                  </div>
                  <div class="header-contact">
                    <span v-if="form.phone">📞 {{ form.phone }}</span>
                    <span v-if="form.email">✉️ {{ form.email }}</span>
                  </div>
                </div>
              </div>
              
              <!-- 页面内容 -->
              <div class="page-body">
                <template v-for="(block, blockIdx) in page.blocks" :key="blockIdx">
                  <!-- 区块标题 -->
                  <div v-if="block.type === 'section-title'" class="section-title">
                    {{ block.icon }} {{ block.title }}
                  </div>
                  <!-- 自我评价 -->
                  <p v-else-if="block.type === 'summary'" class="summary-text">{{ block.content }}</p>
                  <!-- 教育经历 -->
                  <div v-else-if="block.type === 'education'" class="resume-item">
                    <div class="item-header">
                      <span class="item-name">{{ block.data.schoolName || '学校' }}</span>
                      <span class="item-date">{{ formatDate(block.data.startDate) }} - {{ formatDate(block.data.endDate) }}</span>
                    </div>
                    <div class="item-sub">{{ block.data.major }}<span v-if="block.data.degree"> · {{ block.data.degree }}</span></div>
                  </div>
                  <!-- 工作经历 -->
                  <div v-else-if="block.type === 'work'" class="resume-item">
                    <div class="item-header">
                      <span class="item-name">{{ block.data.companyName || '公司' }}</span>
                      <span class="item-date">{{ formatDate(block.data.startDate) }} - {{ block.data.isCurrent ? '至今' : formatDate(block.data.endDate) }}</span>
                    </div>
                    <div class="item-sub">{{ block.data.position }}</div>
                    <p class="item-desc" v-if="block.data.description">{{ block.data.description }}</p>
                  </div>
                  <!-- 项目经历 -->
                  <div v-else-if="block.type === 'project'" class="resume-item">
                    <div class="item-header">
                      <span class="item-name">{{ block.data.projectName || '项目' }}</span>
                      <span class="item-date">{{ formatDate(block.data.startDate) }} - {{ formatDate(block.data.endDate) }}</span>
                    </div>
                    <div class="item-sub">{{ block.data.role }}</div>
                    <p class="item-desc" v-if="block.data.description">{{ block.data.description }}</p>
                  </div>
                  <!-- 技能 - 单个显示（兼容旧数据） -->
                  <div v-else-if="block.type === 'skill'" class="skill-item">
                    <span class="skill-name">{{ block.data.skillName }}</span>
                    <span class="skill-level" v-if="block.data.level">{{ block.data.level }}</span>
                    <p class="skill-desc" v-if="block.data.description">{{ block.data.description }}</p>
                  </div>
                  <!-- 技能组 - 列表形式显示（包含描述） -->
                  <div v-else-if="block.type === 'skills-group'" class="skills-list">
                    <div v-for="(skill, idx) in block.data" :key="idx" class="skill-list-item">
                      <div class="skill-header">
                        <span class="skill-name">{{ skill.skillName }}</span>
                        <span class="skill-level" v-if="skill.level">{{ skill.level }}</span>
                      </div>
                      <p class="skill-desc" v-if="skill.description">{{ skill.description }}</p>
                    </div>
                  </div>
                </template>
              </div>
              
              <!-- 页码 -->
              <div class="page-footer">
                <span>{{ pageIdx + 1 }} / {{ paginatedContent.length }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Download, ArrowUp, Plus, Delete, Camera, Message, Phone, Upload } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { downloadResumePdf, parseResumePdf, aiReviewResume, type ParsedResumeDTO } from '@/api/seeker/resume'

const router = useRouter()
const route = useRoute()
const isEdit = ref(false)
const resumeId = ref<number | null>(null)
const downloading = ref(false)

// AI点评相关
const reviewing = ref(false)
const reviewDialogVisible = ref(false)
const reviewContent = ref('')

// PDF解析相关
const pdfInputRef = ref<HTMLInputElement | null>(null)
const parsing = ref(false)
const parseResultVisible = ref(false)
const parseLoadingVisible = ref(false)  // 新增：解析加载弹窗
const parsedData = ref<ParsedResumeDTO | null>(null)
const importMode = ref<'replace' | 'append'>('replace')

// A4纸张尺寸（96dpi）
const A4_WIDTH = 794
const A4_HEIGHT = 1123

// 预览缩放比例
const previewScale = ref(0.5)
const previewScrollRef = ref<HTMLElement | null>(null)

// 计算缩放比例
const calculateScale = () => {
  if (!previewScrollRef.value) return
  const containerWidth = previewScrollRef.value.clientWidth - 60
  previewScale.value = Math.min(containerWidth / A4_WIDTH, 0.65)
}

onMounted(() => {
  setTimeout(calculateScale, 100)
  window.addEventListener('resize', calculateScale)
})

onUnmounted(() => {
  window.removeEventListener('resize', calculateScale)
})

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

// 估算内容块高度（像素）- 基于实际CSS样式计算
// A4纸 794x1123px，内容区域 padding: 16px 32px
const estimateBlockHeight = (type: string, data?: any): number => {
  // 每行约能容纳 50 个中文字符（730px宽度，font-size 13-14px）
  const CHARS_PER_LINE = 50
  
  switch (type) {
    case 'section-title': 
      // margin: 12px 0 8px + padding-bottom: 6px + font-size: 16px + border: 2px
      return 40
    case 'summary': {
      const text = data?.content || form.summary || ''
      const lines = Math.max(1, Math.ceil(text.length / CHARS_PER_LINE))
      // font-size: 13px, line-height: 1.7
      return lines * 22 + 8
    }
    case 'education':
      // padding: 8px 0 + item-header + item-sub
      return 55
    case 'work': {
      const desc = data?.description || ''
      const descLines = desc ? Math.ceil(desc.length / CHARS_PER_LINE) : 0
      // padding: 8px 0 + header + sub + desc (line-height: 1.6)
      return 55 + descLines * 20
    }
    case 'project': {
      const desc = data?.description || ''
      const descLines = desc ? Math.ceil(desc.length / CHARS_PER_LINE) : 0
      return 55 + descLines * 20
    }
    case 'skill': {
      const desc = data?.description || ''
      const descLines = desc ? Math.ceil(desc.length / CHARS_PER_LINE) : 0
      return 35 + descLines * 18
    }
    case 'skills-group': {
      // 技能列表
      const skills = data || []
      let totalHeight = 8
      skills.forEach((skill: any) => {
        const descLines = skill.description ? Math.ceil(skill.description.length / CHARS_PER_LINE) : 0
        // 每个技能: header 25px + desc (每行18px) + padding 8px
        totalHeight += 25 + descLines * 18 + 8
      })
      return Math.max(totalHeight, 40)
    }
    default: return 25
  }
}

// 分页计算
const paginatedContent = computed(() => {
  // A4纸高度 1123px
  // 头部区域（第一页）: padding 20px * 2 + 内容约 70px = 110px
  // 页面内容区域 padding: 12px 28px
  // 页脚: 16px bottom + 11px font = 27px
  // 第一页可用高度: 1123 - 110(头部) - 24(上下padding) - 27(页脚) = 962px
  // 后续页可用高度: 1123 - 24(上下padding) - 27(页脚) = 1072px
  
  const FIRST_PAGE_HEIGHT = 950  // 第一页可用内容高度（有头部）
  const OTHER_PAGE_HEIGHT = 1060 // 其他页可用内容高度
  
  const blocks: any[] = []
  
  // 自我评价
  if (form.summary) {
    blocks.push({ type: 'section-title', icon: '📝', title: '自我评价' })
    blocks.push({ type: 'summary', content: form.summary })
  }
  
  // 教育背景
  if (form.educations.length > 0) {
    blocks.push({ type: 'section-title', icon: '🎓', title: '教育背景' })
    form.educations.forEach(edu => blocks.push({ type: 'education', data: edu }))
  }
  
  // 工作经历
  if (form.workExperiences.length > 0) {
    blocks.push({ type: 'section-title', icon: '💼', title: '工作经历' })
    form.workExperiences.forEach(work => blocks.push({ type: 'work', data: work }))
  }
  
  // 项目经历
  if (form.projects.length > 0) {
    blocks.push({ type: 'section-title', icon: '🚀', title: '项目经历' })
    form.projects.forEach(proj => blocks.push({ type: 'project', data: proj }))
  }
  
  // 技能特长 - 作为一个整体块显示
  if (form.skills.length > 0) {
    blocks.push({ type: 'section-title', icon: '⭐', title: '技能特长' })
    blocks.push({ type: 'skills-group', data: form.skills })
  }
  
  if (blocks.length === 0) {
    return [{ blocks: [] }]
  }
  
  // 分页逻辑
  const pages: { blocks: any[] }[] = []
  let currentBlocks: any[] = []
  let currentHeight = 0
  let pageIndex = 0
  
  for (let i = 0; i < blocks.length; i++) {
    const block = blocks[i]
    const blockHeight = estimateBlockHeight(block.type, block.data)
    const maxHeight = pageIndex === 0 ? FIRST_PAGE_HEIGHT : OTHER_PAGE_HEIGHT
    
    // 检查是否需要换页
    let needNewPage = false
    
    if (block.type === 'section-title' && i + 1 < blocks.length) {
      // 标题要和下一个内容在同一页
      const nextBlock = blocks[i + 1]
      const nextHeight = estimateBlockHeight(nextBlock.type, nextBlock.data)
      if (currentHeight + blockHeight + nextHeight > maxHeight && currentBlocks.length > 0) {
        needNewPage = true
      }
    } else if (currentHeight + blockHeight > maxHeight && currentBlocks.length > 0) {
      needNewPage = true
    }
    
    if (needNewPage) {
      pages.push({ blocks: currentBlocks })
      currentBlocks = []
      currentHeight = 0
      pageIndex++
    }
    
    currentBlocks.push(block)
    currentHeight += blockHeight
  }
  
  // 添加最后一页
  if (currentBlocks.length > 0) {
    pages.push({ blocks: currentBlocks })
  }
  
  return pages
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
  // 如果没有简历名称，根据期望职位自动命名
  if (!form.resumeName || form.resumeName === '未命名简历') {
    if (form.expectedPosition) {
      form.resumeName = `${form.expectedPosition}简历`
    } else {
      form.resumeName = '我的简历'
    }
  }
  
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

const handleDownload = async () => {
  // 如果简历未保存，先保存
  if (!resumeId.value) {
    ElMessage.warning('请先保存简历')
    return
  }
  
  downloading.value = true
  try {
    await downloadResumePdf(resumeId.value, form.resumeName || '简历')
    ElMessage.success('下载成功')
  } catch (error: any) {
    ElMessage.error(error.message || '下载失败')
  } finally {
    downloading.value = false
  }
}

// AI点评简历
const handleAiReview = async () => {
  if (!resumeId.value) {
    ElMessage.warning('请先保存简历')
    return
  }
  
  reviewing.value = true
  reviewContent.value = ''
  reviewDialogVisible.value = true
  
  try {
    const res = await aiReviewResume(resumeId.value)
    if (res.code === 200 && res.data) {
      reviewContent.value = res.data
    } else {
      reviewContent.value = '点评失败：' + (res.msg || '未知错误')
    }
  } catch (error: any) {
    reviewContent.value = '点评失败：' + (error.message || '请稍后重试')
  } finally {
    reviewing.value = false
  }
}

// 简单的Markdown渲染
const renderMarkdown = (text: string) => {
  if (!text) return ''
  return text
    .replace(/^### (.+)$/gm, '<h4>$1</h4>')
    .replace(/^## (.+)$/gm, '<h3>$1</h3>')
    .replace(/^# (.+)$/gm, '<h2>$1</h2>')
    .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
    .replace(/^- (.+)$/gm, '<li>$1</li>')
    .replace(/^(\d+)\. (.+)$/gm, '<li>$2</li>')
    .replace(/\n\n/g, '</p><p>')
    .replace(/\n/g, '<br>')
    .replace(/^/, '<p>')
    .replace(/$/, '</p>')
}

// 检查是否有现有内容
const hasExistingContent = computed(() => {
  return form.realName || form.phone || form.email || 
         form.educations.length > 0 || form.workExperiences.length > 0 ||
         form.projects.length > 0 || form.skills.length > 0 || form.summary
})

// 上传PDF简历
const handleUploadPdf = () => {
  pdfInputRef.value?.click()
}

// 处理PDF文件选择
const handlePdfFileChange = async (event: Event) => {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) return
  
  // 重置input，允许重复选择同一文件
  input.value = ''
  
  // 验证文件格式
  if (!file.name.toLowerCase().endsWith('.pdf')) {
    ElMessage.error('请选择PDF格式的文件')
    return
  }
  
  // 验证文件大小 (10MB)
  if (file.size > 10 * 1024 * 1024) {
    ElMessage.error('文件大小不能超过10MB')
    return
  }
  
  parsing.value = true
  parseLoadingVisible.value = true  // 显示加载弹窗
  try {
    const res = await parseResumePdf(file)
    if (res.code === 200 && res.data) {
      parsedData.value = res.data
      parseResultVisible.value = true
    } else {
      ElMessage.error(res.msg || '解析失败')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '解析失败，请检查PDF文件')
  } finally {
    parsing.value = false
    parseLoadingVisible.value = false  // 隐藏加载弹窗
  }
}

// 确认导入解析结果
const handleConfirmImport = () => {
  if (!parsedData.value) return
  
  const data = parsedData.value
  
  if (importMode.value === 'replace') {
    // 覆盖模式
    if (data.realName) form.realName = data.realName
    if (data.phone) form.phone = data.phone
    if (data.email) form.email = data.email
    if (data.expectedPosition) form.expectedPosition = data.expectedPosition
    if (data.expectedSalary) form.expectedSalary = data.expectedSalary
    if (data.expectedCity) form.expectedCity = data.expectedCity
    if (data.summary) form.summary = data.summary
    
    if (data.educations?.length) {
      form.educations = data.educations.map(edu => ({
        schoolName: edu.schoolName || '',
        major: edu.major || '',
        degree: edu.degree || '',
        startDate: edu.startDate || '',
        endDate: edu.endDate || ''
      }))
    }
    
    if (data.workExperiences?.length) {
      form.workExperiences = data.workExperiences.map(work => ({
        companyName: work.companyName || '',
        position: work.position || '',
        startDate: work.startDate || '',
        endDate: work.endDate || '',
        isCurrent: work.isCurrent === 1,
        description: work.description || ''
      }))
    }
    
    if (data.projects?.length) {
      form.projects = data.projects.map(proj => ({
        projectName: proj.projectName || '',
        role: proj.role || '',
        startDate: proj.startDate || '',
        endDate: proj.endDate || '',
        description: proj.description || ''
      }))
    }
    
    if (data.skills?.length) {
      form.skills = data.skills.map(skill => ({
        skillName: skill.skillName || '',
        level: skill.level || '',
        description: skill.description || ''
      }))
    }
  } else {
    // 追加模式
    if (data.educations?.length) {
      data.educations.forEach(edu => {
        form.educations.push({
          schoolName: edu.schoolName || '',
          major: edu.major || '',
          degree: edu.degree || '',
          startDate: edu.startDate || '',
          endDate: edu.endDate || ''
        })
      })
    }
    
    if (data.workExperiences?.length) {
      data.workExperiences.forEach(work => {
        form.workExperiences.push({
          companyName: work.companyName || '',
          position: work.position || '',
          startDate: work.startDate || '',
          endDate: work.endDate || '',
          isCurrent: work.isCurrent === 1,
          description: work.description || ''
        })
      })
    }
    
    if (data.projects?.length) {
      data.projects.forEach(proj => {
        form.projects.push({
          projectName: proj.projectName || '',
          role: proj.role || '',
          startDate: proj.startDate || '',
          endDate: proj.endDate || '',
          description: proj.description || ''
        })
      })
    }
    
    if (data.skills?.length) {
      data.skills.forEach(skill => {
        form.skills.push({
          skillName: skill.skillName || '',
          level: skill.level || '',
          description: skill.description || ''
        })
      })
    }
  }
  
  parseResultVisible.value = false
  parsedData.value = null
  ElMessage.success('导入成功')
}

// 生成打印用HTML
const generatePrintHTML = () => {
  const pages = paginatedContent.value
  
  let pagesHTML = ''
  pages.forEach((page, pageIdx) => {
    let blocksHTML = ''
    page.blocks.forEach(block => {
      if (block.type === 'section-title') {
        blocksHTML += `<div class="section-title">${block.icon} ${block.title}</div>`
      } else if (block.type === 'summary') {
        blocksHTML += `<p class="summary-text">${block.content}</p>`
      } else if (block.type === 'education') {
        blocksHTML += `
          <div class="resume-item">
            <div class="item-header">
              <span class="item-name">${block.data.schoolName || '学校'}</span>
              <span class="item-date">${formatDate(block.data.startDate)} - ${formatDate(block.data.endDate)}</span>
            </div>
            <div class="item-sub">${block.data.major}${block.data.degree ? ' · ' + block.data.degree : ''}</div>
          </div>`
      } else if (block.type === 'work') {
        blocksHTML += `
          <div class="resume-item">
            <div class="item-header">
              <span class="item-name">${block.data.companyName || '公司'}</span>
              <span class="item-date">${formatDate(block.data.startDate)} - ${block.data.isCurrent ? '至今' : formatDate(block.data.endDate)}</span>
            </div>
            <div class="item-sub">${block.data.position}</div>
            ${block.data.description ? `<p class="item-desc">${block.data.description}</p>` : ''}
          </div>`
      } else if (block.type === 'project') {
        blocksHTML += `
          <div class="resume-item">
            <div class="item-header">
              <span class="item-name">${block.data.projectName || '项目'}</span>
              <span class="item-date">${formatDate(block.data.startDate)} - ${formatDate(block.data.endDate)}</span>
            </div>
            <div class="item-sub">${block.data.role}</div>
            ${block.data.description ? `<p class="item-desc">${block.data.description}</p>` : ''}
          </div>`
      } else if (block.type === 'skill') {
        blocksHTML += `
          <div class="skill-item">
            <span class="skill-name">${block.data.skillName}</span>
            ${block.data.level ? `<span class="skill-level">${block.data.level}</span>` : ''}
            ${block.data.description ? `<p class="skill-desc">${block.data.description}</p>` : ''}
          </div>`
      }
    })
    
    // 头部只在第一页显示
    const headerHTML = pageIdx === 0 ? `
      <div class="resume-header">
        ${!form.hideAvatar && form.avatar ? `<div class="header-avatar"><img src="${getAvatarUrl(form.avatar)}" crossorigin="anonymous" /></div>` : ''}
        <div class="header-info">
          <div class="header-name">${form.realName || '姓名'}</div>
          <div class="header-expect">
            ${form.expectedPosition ? `<span>${form.expectedPosition}</span>` : ''}
            ${form.expectedCity ? `<span>${form.expectedCity}</span>` : ''}
            ${form.expectedSalary ? `<span>${form.expectedSalary}</span>` : ''}
          </div>
          <div class="header-contact">
            ${form.phone ? `<span>📞 ${form.phone}</span>` : ''}
            ${form.email ? `<span>✉️ ${form.email}</span>` : ''}
          </div>
        </div>
      </div>` : ''
    
    pagesHTML += `
      <div class="a4-page">
        ${headerHTML}
        <div class="page-body">${blocksHTML}</div>
      </div>`
  })
  
  return `
<div class="pdf-container">
  <style>
    .pdf-container { font-family: 'Microsoft YaHei', 'PingFang SC', sans-serif; }
    .a4-page {
      width: 210mm;
      min-height: 297mm;
      padding: 10mm 12mm;
      background: #fff;
      box-sizing: border-box;
      page-break-after: always;
    }
    .a4-page:last-child { page-break-after: auto; }
    
    .resume-header {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 12px 16px;
      background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
      border-radius: 4px;
      margin-bottom: 12px;
    }
    .header-avatar { width: 50px; height: 50px; flex-shrink: 0; }
    .header-avatar img { width: 100%; height: 100%; border-radius: 50%; object-fit: cover; border: 2px solid rgba(255,255,255,0.3); }
    .header-info { flex: 1; }
    .header-name { font-size: 18px; font-weight: 700; color: #fff; margin-bottom: 4px; }
    .header-expect { display: flex; gap: 8px; font-size: 11px; color: #67C23A; margin-bottom: 4px; }
    .header-expect span:not(:last-child)::after { content: '·'; margin-left: 8px; }
    .header-contact { display: flex; gap: 12px; font-size: 11px; color: rgba(255,255,255,0.9); }
    
    .page-body { padding: 0 4px; }
    
    .section-title {
      font-size: 13px;
      font-weight: 700;
      color: #1a1a2e;
      padding-bottom: 4px;
      margin: 10px 0 6px;
      border-bottom: 2px solid #67C23A;
    }
    
    .summary-text {
      font-size: 11px;
      color: #333;
      line-height: 1.6;
      text-align: justify;
      margin: 0;
    }
    
    .resume-item {
      padding: 6px 0;
      border-bottom: 1px dashed #e0e0e0;
    }
    .resume-item:last-child { border-bottom: none; }
    .item-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 2px; }
    .item-name { font-size: 12px; font-weight: 600; color: #1a1a2e; }
    .item-date { font-size: 10px; color: #909399; }
    .item-sub { font-size: 11px; color: #67C23A; margin-bottom: 3px; }
    .item-desc { font-size: 10px; color: #606266; line-height: 1.5; white-space: pre-wrap; margin: 0; }
    
    .skill-item {
      display: flex;
      flex-wrap: wrap;
      align-items: center;
      gap: 5px;
      padding: 5px 0;
      border-bottom: 1px dashed #e0e0e0;
    }
    .skill-item:last-child { border-bottom: none; }
    .skill-name { font-size: 11px; font-weight: 600; color: #1a1a2e; }
    .skill-level { font-size: 9px; color: #67C23A; padding: 1px 5px; background: rgba(103,194,58,0.1); border-radius: 3px; }
    .skill-desc { width: 100%; font-size: 10px; color: #606266; line-height: 1.4; margin: 2px 0 0; }
    
    .skills-group {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
      padding: 8px 0;
    }
    .skill-tag {
      display: inline-flex;
      align-items: center;
      gap: 4px;
      padding: 4px 10px;
      background: #f0f9eb;
      border: 1px solid #e1f3d8;
      border-radius: 4px;
      font-size: 11px;
      color: #67C23A;
    }
    .skill-tag-level {
      font-size: 9px;
      color: #909399;
      padding-left: 4px;
      border-left: 1px solid #e1f3d8;
    }
    
    .skills-list {
      padding: 6px 0;
    }
    .skill-list-item {
      padding: 8px 0;
      border-bottom: 1px dashed #e0e0e0;
    }
    .skill-list-item:last-child { border-bottom: none; }
    .skill-header {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 4px;
    }
  </style>
  ${pagesHTML}
</div>`
}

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

// 从模板加载数据
const loadTemplate = async (templateId: number) => {
  try {
    const res = await request.get(`/seeker/resume-templates/${templateId}`)
    if (res.code === 200 && res.data) {
      const template = res.data
      // 设置简历名称
      form.resumeName = template.templateName + '简历'
      // 解析模板内容 - 使用 templateContent 字段（与数据库字段对应）
      if (template.templateContent) {
        try {
          const content = JSON.parse(template.templateContent)
          // 填充自我评价
          if (content.summary) {
            form.summary = content.summary
          }
          // 填充技能
          if (content.skills && content.skills.length > 0) {
            form.skills = content.skills.map((s: any) => ({
              skillName: s.skillName || '',
              level: s.level || '熟悉',
              description: s.description || ''
            }))
          }
          // 填充教育背景
          if (content.educations && content.educations.length > 0) {
            form.educations = content.educations.map((e: any) => ({
              schoolName: e.schoolName || '',
              major: e.major || '',
              degree: e.degree || '',
              startDate: e.startDate || '',
              endDate: e.endDate || ''
            }))
          }
          // 填充工作经历
          if (content.workExperiences && content.workExperiences.length > 0) {
            form.workExperiences = content.workExperiences.map((w: any) => ({
              companyName: w.companyName || '',
              position: w.position || '',
              startDate: w.startDate || '',
              endDate: w.endDate || '',
              isCurrent: w.isCurrent || false,
              description: w.description || ''
            }))
          }
          // 填充项目经历
          if (content.projects && content.projects.length > 0) {
            form.projects = content.projects.map((p: any) => ({
              projectName: p.projectName || '',
              role: p.role || '',
              startDate: p.startDate || '',
              endDate: p.endDate || '',
              description: p.description || ''
            }))
          }
        } catch (e) {
          console.error('解析模板内容失败', e)
        }
      }
      ElMessage.success('模板加载成功，请完善您的信息')
    }
  } catch (e) {
    console.error('加载模板失败', e)
  }
}

onMounted(async () => {
  const id = route.params.id
  const templateId = route.query.templateId as string
  const fromPdf = route.query.fromPdf as string
  
  if (id && id !== 'new') {
    resumeId.value = Number(id)
    isEdit.value = true
    await loadResume(Number(id))
  } else {
    // 新建简历
    await loadUserInfo()
    
    // 如果是从PDF解析跳转过来的
    if (fromPdf === 'true') {
      const parsedDataStr = sessionStorage.getItem('parsedResumeData')
      if (parsedDataStr) {
        try {
          const data = JSON.parse(parsedDataStr)
          // 填充解析的数据
          if (data.realName) form.realName = data.realName
          if (data.phone) form.phone = data.phone
          if (data.email) form.email = data.email
          if (data.expectedPosition) form.expectedPosition = data.expectedPosition
          if (data.expectedSalary) form.expectedSalary = data.expectedSalary
          if (data.expectedCity) form.expectedCity = data.expectedCity
          if (data.summary) form.summary = data.summary
          
          if (data.educations?.length) {
            form.educations = data.educations.map((edu: any) => ({
              schoolName: edu.schoolName || '',
              major: edu.major || '',
              degree: edu.degree || '',
              startDate: edu.startDate || '',
              endDate: edu.endDate || ''
            }))
          }
          
          if (data.workExperiences?.length) {
            form.workExperiences = data.workExperiences.map((work: any) => ({
              companyName: work.companyName || '',
              position: work.position || '',
              startDate: work.startDate || '',
              endDate: work.endDate || '',
              isCurrent: work.isCurrent === 1,
              description: work.description || ''
            }))
          }
          
          if (data.projects?.length) {
            form.projects = data.projects.map((proj: any) => ({
              projectName: proj.projectName || '',
              role: proj.role || '',
              startDate: proj.startDate || '',
              endDate: proj.endDate || '',
              description: proj.description || ''
            }))
          }
          
          if (data.skills?.length) {
            form.skills = data.skills.map((skill: any) => ({
              skillName: skill.skillName || '',
              level: skill.level || '',
              description: skill.description || ''
            }))
          }
          
          // 自动命名
          if (data.expectedPosition) {
            form.resumeName = `${data.expectedPosition}简历`
          } else if (data.realName) {
            form.resumeName = `${data.realName}的简历`
          }
          
          ElMessage.success('PDF简历解析成功，请检查并完善信息')
        } catch (e) {
          console.error('解析PDF数据失败', e)
        } finally {
          // 清除sessionStorage
          sessionStorage.removeItem('parsedResumeData')
        }
      }
    } else if (templateId) {
      // 如果有模板ID，加载模板数据
      await loadTemplate(Number(templateId))
    }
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

// PDF解析结果弹窗样式
.parse-result-dialog {
  max-height: 60vh;
  overflow-y: auto;
  
  .parsed-content {
    .parsed-section {
      margin-bottom: 20px;
      
      h4 {
        margin: 0 0 12px 0;
        padding-bottom: 8px;
        border-bottom: 1px solid #ebeef5;
        color: #303133;
        font-size: 14px;
      }
      
      .parsed-grid {
        display: grid;
        grid-template-columns: repeat(2, 1fr);
        gap: 12px;
      }
      
      .parsed-item {
        label {
          display: block;
          font-size: 12px;
          color: #909399;
          margin-bottom: 4px;
        }
      }
      
      .parsed-item-card {
        padding: 8px 12px;
        background: #f5f7fa;
        border-radius: 4px;
        margin-bottom: 8px;
        font-size: 13px;
        color: #606266;
      }
      
      .skill-tags {
        display: flex;
        flex-wrap: wrap;
        gap: 4px;
      }
      
      .skill-list-preview {
        .skill-preview-item {
          padding: 10px;
          background: #f5f7fa;
          border-radius: 6px;
          margin-bottom: 10px;
          
          .skill-preview-header {
            display: flex;
            gap: 10px;
            align-items: center;
          }
        }
      }
    }
  }
  
  .import-options {
    margin-top: 16px;
    padding-top: 16px;
    border-top: 1px solid #ebeef5;
  }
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
    overflow: auto;
    padding: 20px;
    display: flex;
    justify-content: center;
    align-items: flex-start;
    
    &::-webkit-scrollbar { width: 8px; }
    &::-webkit-scrollbar-thumb { background: #888; border-radius: 4px; }
  }
}

// A4纸张容器 - 固定尺寸，缩放适配
.a4-paper-wrapper {
  transform-origin: top center;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

// A4纸张 - 标准尺寸 794px × 1123px (96dpi)
.a4-paper {
  width: 794px;
  height: 1123px;
  background: #fff;
  box-shadow: 0 4px 20px rgba(0,0,0,0.3);
  font-family: 'Microsoft YaHei', 'PingFang SC', sans-serif;
  position: relative;
  flex-shrink: 0;
  overflow: hidden;
  
  // 头部区域
  .resume-header {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 20px 28px;
    background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
    
    .header-avatar {
      flex-shrink: 0;
      width: 70px;
      height: 70px;
      
      img {
        width: 100%;
        height: 100%;
        border-radius: 50%;
        object-fit: cover;
        border: 2px solid rgba(255,255,255,0.2);
      }
    }
    
    .header-info {
      flex: 1;
      
      .header-name {
        font-size: 24px;
        font-weight: 700;
        color: #fff;
        margin-bottom: 6px;
      }
      
      .header-expect {
        display: flex;
        gap: 12px;
        font-size: 13px;
        color: #67C23A;
        margin-bottom: 6px;
        
        span:not(:last-child)::after {
          content: '·';
          margin-left: 12px;
          color: #67C23A;
        }
      }
      
      .header-contact {
        display: flex;
        gap: 20px;
        font-size: 13px;
        color: rgba(255,255,255,0.9);
      }
    }
  }
  
  // 页面主体
  .page-body {
    padding: 12px 28px;
  }
  
  // 区块标题
  .section-title {
    font-size: 16px;
    font-weight: 700;
    color: #1a1a2e;
    padding-bottom: 6px;
    margin: 12px 0 8px;
    border-bottom: 2px solid #67C23A;
    
    &:first-child {
      margin-top: 0;
    }
  }
  
  // 自我评价
  .summary-text {
    font-size: 13px;
    color: #333;
    line-height: 1.7;
    text-align: justify;
  }
  
  // 经历条目
  .resume-item {
    padding: 8px 0;
    border-bottom: 1px dashed #e0e0e0;
    
    &:last-child {
      border-bottom: none;
    }
    
    .item-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 3px;
      
      .item-name {
        font-size: 14px;
        font-weight: 600;
        color: #1a1a2e;
      }
      
      .item-date {
        font-size: 12px;
        color: #909399;
      }
    }
    
    .item-sub {
      font-size: 13px;
      color: #67C23A;
      margin-bottom: 4px;
    }
    
    .item-desc {
      font-size: 12px;
      color: #606266;
      line-height: 1.6;
      white-space: pre-wrap;
    }
  }
  
  // 技能条目
  .skill-item {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 6px;
    padding: 6px 0;
    border-bottom: 1px dashed #e0e0e0;
    
    &:last-child {
      border-bottom: none;
    }
    
    .skill-name {
      font-size: 14px;
      font-weight: 600;
      color: #1a1a2e;
    }
    
    .skill-level {
      font-size: 11px;
      color: #67C23A;
      padding: 1px 6px;
      background: rgba(103, 194, 58, 0.1);
      border-radius: 3px;
    }
    
    .skill-desc {
      width: 100%;
      font-size: 12px;
      color: #606266;
      line-height: 1.5;
      margin-top: 3px;
    }
  }
  
  // 技能标签组
  .skills-group {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    padding: 6px 0;
    
    .skill-tag {
      display: inline-flex;
      align-items: center;
      gap: 4px;
      padding: 4px 10px;
      background: #f0f9eb;
      border: 1px solid #e1f3d8;
      border-radius: 4px;
      font-size: 12px;
      color: #67C23A;
      
      .skill-tag-level {
        font-size: 10px;
        color: #909399;
        padding-left: 4px;
        border-left: 1px solid #e1f3d8;
      }
    }
  }
  
  // 技能列表（包含描述）
  .skills-list {
    padding: 4px 0;
    
    .skill-list-item {
      padding: 6px 0;
      border-bottom: 1px dashed #e0e0e0;
      
      &:last-child {
        border-bottom: none;
      }
      
      .skill-header {
        display: flex;
        align-items: center;
        gap: 8px;
        margin-bottom: 3px;
        
        .skill-name {
          font-size: 13px;
          font-weight: 600;
          color: #1a1a2e;
        }
        
        .skill-level {
          font-size: 11px;
          color: #67C23A;
          padding: 1px 6px;
          background: rgba(103, 194, 58, 0.1);
          border-radius: 3px;
        }
      }
      
      .skill-desc {
        font-size: 12px;
        color: #606266;
        line-height: 1.5;
        margin: 0;
      }
    }
  }
  
  // 页脚
  .page-footer {
    position: absolute;
    bottom: 16px;
    left: 0;
    right: 0;
    text-align: center;
    font-size: 11px;
    color: #909399;
  }
}

@media (max-width: 1024px) {
  .main-content { flex-direction: column; }
  .edit-panel, .preview-panel { width: 100%; height: 50vh; }
}

// PDF预览弹窗
.pdf-dialog-content {
  height: 70vh;
  min-height: 500px;
}

// AI点评弹窗
.review-dialog-content {
  max-height: 70vh;
  overflow-y: auto;
  
  .loading-state {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 60px 20px;
    
    .loading-spinner {
      width: 48px;
      height: 48px;
      border: 4px solid #e4e7ed;
      border-top-color: #67C23A;
      border-radius: 50%;
      animation: spin 1s linear infinite;
    }
    
    p {
      margin-top: 20px;
      color: #909399;
      font-size: 14px;
    }
    
    .loading-tip {
      margin-top: 8px;
      font-size: 12px;
      color: #c0c4cc;
    }
  }
  
  .review-content {
    line-height: 1.8;
    color: #303133;
    
    :deep(h2) {
      font-size: 20px;
      color: #1a1a2e;
      margin: 24px 0 12px;
      padding-bottom: 8px;
      border-bottom: 2px solid #67C23A;
    }
    
    :deep(h3) {
      font-size: 17px;
      color: #303133;
      margin: 20px 0 10px;
    }
    
    :deep(h4) {
      font-size: 15px;
      color: #606266;
      margin: 16px 0 8px;
    }
    
    :deep(li) {
      margin: 8px 0;
      padding-left: 8px;
      list-style-position: inside;
    }
    
    :deep(strong) {
      color: #67C23A;
    }
    
    :deep(p) {
      margin: 12px 0;
    }
  }
}

@keyframes spin {
  to { transform: rotate(360deg); }
}
</style>
