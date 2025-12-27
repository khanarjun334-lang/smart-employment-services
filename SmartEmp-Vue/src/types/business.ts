// 求职�?
export interface JobSeeker {
  id?: number
  userId?: number
  realName?: string
  gender?: string
  birth?: string
  education?: string
  major?: string
  graduationYear?: number
  jobStatus?: number // 1:在职 2:离职 3:应届
  expectedPosition?: string
  expectedSalary?: string
  expectedCity?: string
  phone?: string
  email?: string
  address?: string
  selfIntroduction?: string
  createTime?: string
  updateTime?: string
}

// 简�?
export interface Resume {
  id?: number
  seekerId?: number
  resumeName?: string
  isDefault?: number
  status?: number // 1:公开 0:隐藏
  completeness?: number
  viewCount?: number
  downloadCount?: number
  createTime?: string
  updateTime?: string
}

// 企业
export interface Company {
  id?: number
  userId?: number
  companyName: string
  creditCode?: string
  legalPerson?: string
  registeredCapital?: string
  establishDate?: string
  companyType?: string
  industry?: string
  companySize?: string
  address?: string
  city?: string
  website?: string
  description?: string
  contactPerson?: string
  contactPhone?: string
  contactEmail?: string
  logo?: string
  status?: number // 1:已认�?0:未认�?
  createTime?: string
  updateTime?: string
}

// 职位
export interface JobPosition {
  id?: number
  companyId?: number
  categoryId?: number
  positionName: string
  salaryRange?: string
  workYears?: string
  education?: string
  positionType?: number // 1:全职 2:兼职 3:实习
  jobDescription?: string
  jobRequirements?: string
  workAddress?: string
  recruiterCount?: number
  status?: number // 1:招聘�?2:已暂�?3:已结�?
  viewCount?: number
  applicationCount?: number
  publishTime?: string
  createTime?: string
  updateTime?: string
}

// 职位分类
export interface JobCategory {
  id?: number
  categoryName: string
  parentId?: number
  level?: number
  sort?: number
  icon?: string
  createTime?: string
  updateTime?: string
}

// 投递记�?
export interface JobApplication {
  id?: number
  positionId?: number
  seekerId?: number
  resumeId?: number
  status?: number // 1:待查�?2:已查�?3:面试邀�?4:已录�?5:已拒�?
  applyTime?: string
  viewTime?: string
  createTime?: string
  updateTime?: string
}

// 高校
export interface University {
  id?: number
  userId?: number
  universityName: string
  universityType?: string
  province?: string
  city?: string
  address?: string
  website?: string
  description?: string
  contactPerson?: string
  contactPhone?: string
  contactEmail?: string
  logo?: string
  createTime?: string
  updateTime?: string
}

// 学生就业统计
export interface StudentEmployment {
  id?: number
  universityId?: number
  studentId?: number
  studentName?: string
  major?: string
  graduationYear?: number
  employmentStatus?: number // 1:已就�?2:待业 3:升学 4:创业
  companyName?: string
  position?: string
  salary?: string
  employmentDate?: string
  createTime?: string
  updateTime?: string
}
