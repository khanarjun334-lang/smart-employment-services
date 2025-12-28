<template>
  <div class="template-container">
    <el-card class="search-card">
      <div class="search-wrapper">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="模板名称">
            <el-input v-model="searchForm.templateName" placeholder="请输入模板名称" clearable />
          </el-form-item>
          <el-form-item label="分类">
            <el-select v-model="searchForm.category" placeholder="全部" clearable>
              <el-option label="技术类" value="技术类" />
              <el-option label="产品类" value="产品类" />
              <el-option label="设计类" value="设计类" />
              <el-option label="销售类" value="销售类" />
              <el-option label="通用" value="通用" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="全部" clearable>
              <el-option label="启用" :value="1" />
              <el-option label="禁用" :value="0" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
            <el-button :icon="Refresh" @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="batch-actions">
          <el-button type="danger" :icon="Delete" :disabled="selectedIds.length === 0" @click="handleBatchDelete">批量删除</el-button>
          <el-button type="success" :icon="Plus" @click="handleAdd">新增模板</el-button>
        </div>
      </div>
    </el-card>

    <el-card class="table-card">
      <el-table :data="tableData" border stripe v-loading="loading" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="templateName" label="模板名称" min-width="150" />
        <el-table-column prop="category" label="分类" width="100">
          <template #default="{ row }">
            <el-tag>{{ row.category || '通用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isFree" label="是否免费" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isFree === 1 ? 'success' : 'warning'">
              {{ row.isFree === 1 ? '免费' : '付费' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="useCount" label="使用次数" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="{ row }">
            <el-button type="primary" size="small" link :icon="View" @click="handlePreview(row)">预览</el-button>
            <el-button type="primary" size="small" link :icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" size="small" link :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="searchForm.page"
        v-model:page-size="searchForm.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
        class="pagination"
      />
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px" @close="handleDialogClose">
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="模板名称" prop="templateName">
          <el-input v-model="formData.templateName" placeholder="请输入模板名称" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="formData.category" placeholder="请选择分类">
            <el-option label="技术类" value="技术类" />
            <el-option label="产品类" value="产品类" />
            <el-option label="设计类" value="设计类" />
            <el-option label="销售类" value="销售类" />
            <el-option label="通用" value="通用" />
          </el-select>
        </el-form-item>
        <el-form-item label="是否免费">
          <el-radio-group v-model="formData.isFree">
            <el-radio :label="1">免费</el-radio>
            <el-radio :label="0">付费</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-divider content-position="left">模板内容</el-divider>
        <el-form-item label="自我评价">
          <el-input v-model="templateContent.summary" type="textarea" :rows="3" placeholder="请输入自我评价模板" />
        </el-form-item>
        <el-form-item label="技能特长">
          <div v-for="(skill, index) in templateContent.skills" :key="index" class="skill-row">
            <el-input v-model="skill.skillName" placeholder="技能名称" style="width: 200px" />
            <el-select v-model="skill.level" placeholder="熟练度" style="width: 120px; margin-left: 10px">
              <el-option label="了解" value="了解" />
              <el-option label="熟悉" value="熟悉" />
              <el-option label="熟练" value="熟练" />
              <el-option label="精通" value="精通" />
            </el-select>
            <el-button type="danger" :icon="Delete" circle size="small" @click="removeSkill(index)" style="margin-left: 10px" />
          </div>
          <el-button type="primary" size="small" @click="addSkill">添加技能</el-button>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 预览对话框 -->
    <el-dialog v-model="previewVisible" title="模板预览" width="600px">
      <div class="preview-content" v-if="previewData">
        <h3>{{ previewData.templateName }}</h3>
        <p class="category-tag"><el-tag>{{ previewData.category || '通用' }}</el-tag></p>
        <el-divider />
        <div v-if="previewContent.summary">
          <h4>自我评价</h4>
          <p>{{ previewContent.summary }}</p>
        </div>
        <div v-if="previewContent.skills && previewContent.skills.length">
          <h4>技能特长</h4>
          <el-tag v-for="skill in previewContent.skills" :key="skill.skillName" style="margin-right: 8px; margin-bottom: 8px">
            {{ skill.skillName }} - {{ skill.level }}
          </el-tag>
        </div>
        <div v-if="previewContent.educations && previewContent.educations.length">
          <h4>教育背景</h4>
          <div v-for="edu in previewContent.educations" :key="edu.major">
            {{ edu.schoolName || '学校' }} · {{ edu.major }} · {{ edu.degree }}
          </div>
        </div>
        <div v-if="previewContent.workExperiences && previewContent.workExperiences.length">
          <h4>工作经历</h4>
          <div v-for="work in previewContent.workExperiences" :key="work.position">
            <strong>{{ work.companyName || '公司' }} - {{ work.position }}</strong>
            <p>{{ work.description }}</p>
          </div>
        </div>
        <div v-if="previewContent.projects && previewContent.projects.length">
          <h4>项目经历</h4>
          <div v-for="proj in previewContent.projects" :key="proj.projectName">
            <strong>{{ proj.projectName || '项目' }} - {{ proj.role }}</strong>
            <p>{{ proj.description }}</p>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, View } from '@element-plus/icons-vue'
import request from '@/utils/request'

interface ResumeTemplate {
  id?: number
  templateName: string
  templateImage: string
  templateContent: string
  category: string
  isFree: number
  useCount: number
  status: number
  createTime?: string
}

const searchForm = reactive({
  page: 1,
  size: 10,
  templateName: '',
  category: '',
  status: null as number | null
})

const tableData = ref<ResumeTemplate[]>([])
const total = ref(0)
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增模板')
const submitLoading = ref(false)
const formRef = ref<FormInstance>()
const selectedIds = ref<number[]>([])
const previewVisible = ref(false)
const previewData = ref<ResumeTemplate | null>(null)
const previewContent = ref<any>({})

const formData = reactive<ResumeTemplate>({
  templateName: '',
  templateImage: '',
  templateContent: '',
  category: '通用',
  isFree: 1,
  useCount: 0,
  status: 1
})

const templateContent = reactive({
  summary: '',
  skills: [] as { skillName: string; level: string }[],
  educations: [] as any[],
  workExperiences: [] as any[],
  projects: [] as any[]
})

const formRules: FormRules = {
  templateName: [{ required: true, message: '请输入模板名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { page: searchForm.page, size: searchForm.size }
    if (searchForm.templateName) params.templateName = searchForm.templateName
    if (searchForm.category) params.category = searchForm.category
    if (searchForm.status !== null) params.status = searchForm.status
    
    const res = await request.get('/admin/resume-templates', { params })
    if (res.code === 200 && res.data) {
      tableData.value = res.data.records
      total.value = res.data.total
    }
  } catch (error) {
    console.error('加载数据失败：', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  searchForm.page = 1
  loadData()
}

const handleReset = () => {
  searchForm.page = 1
  searchForm.templateName = ''
  searchForm.category = ''
  searchForm.status = null
  loadData()
}

const handleAdd = () => {
  dialogTitle.value = '新增模板'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row: ResumeTemplate) => {
  dialogTitle.value = '编辑模板'
  Object.assign(formData, row)
  // 解析templateContent
  if (row.templateContent) {
    try {
      const content = JSON.parse(row.templateContent)
      templateContent.summary = content.summary || ''
      templateContent.skills = content.skills || []
      templateContent.educations = content.educations || []
      templateContent.workExperiences = content.workExperiences || []
      templateContent.projects = content.projects || []
    } catch (e) {
      console.error('解析模板内容失败', e)
    }
  }
  dialogVisible.value = true
}

const handleDelete = (row: ResumeTemplate) => {
  ElMessageBox.confirm('确定要删除该模板吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await request.delete(`/admin/resume-templates/${row.id}`)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error('删除失败：', error)
    }
  })
}

const handleSelectionChange = (selection: ResumeTemplate[]) => {
  selectedIds.value = selection.map(item => item.id!)
}

const handleBatchDelete = () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要删除的模板')
    return
  }
  ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 个模板吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await request.delete('/admin/resume-templates/batch', { data: selectedIds.value })
      ElMessage.success('批量删除成功')
      selectedIds.value = []
      loadData()
    } catch (error) {
      console.error('批量删除失败：', error)
    }
  })
}

const handlePreview = (row: ResumeTemplate) => {
  previewData.value = row
  if (row.templateContent) {
    try {
      previewContent.value = JSON.parse(row.templateContent)
    } catch (e) {
      previewContent.value = {}
    }
  } else {
    previewContent.value = {}
  }
  previewVisible.value = true
}

const addSkill = () => {
  templateContent.skills.push({ skillName: '', level: '熟悉' })
}

const removeSkill = (index: number) => {
  templateContent.skills.splice(index, 1)
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        // 构建templateContent JSON
        formData.templateContent = JSON.stringify({
          summary: templateContent.summary,
          skills: templateContent.skills.filter(s => s.skillName),
          educations: templateContent.educations,
          workExperiences: templateContent.workExperiences,
          projects: templateContent.projects
        })
        
        if (formData.id) {
          await request.put(`/admin/resume-templates/${formData.id}`, formData)
          ElMessage.success('更新成功')
        } else {
          await request.post('/admin/resume-templates', formData)
          ElMessage.success('新增成功')
        }
        dialogVisible.value = false
        loadData()
      } catch (error) {
        console.error('提交失败：', error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const resetForm = () => {
  Object.assign(formData, {
    id: undefined,
    templateName: '',
    templateImage: '',
    templateContent: '',
    category: '通用',
    isFree: 1,
    useCount: 0,
    status: 1
  })
  templateContent.summary = ''
  templateContent.skills = []
  templateContent.educations = []
  templateContent.workExperiences = []
  templateContent.projects = []
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
  resetForm()
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.template-container {
  padding: 0;
}

.search-card {
  margin-bottom: 16px;
}

.search-wrapper {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
}

.search-form .el-form-item {
  margin-bottom: 0;
  margin-right: 12px;
}

.batch-actions {
  display: flex;
  gap: 10px;
}

.table-card {
  margin-bottom: 0;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
}

.skill-row {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.preview-content {
  padding: 10px;
}

.preview-content h3 {
  margin: 0 0 10px 0;
  color: #303133;
}

.preview-content .category-tag {
  margin-bottom: 15px;
}

.preview-content h4 {
  margin: 15px 0 10px 0;
  color: #606266;
  font-size: 14px;
}

.preview-content p {
  color: #606266;
  line-height: 1.6;
  margin: 5px 0;
}
</style>
