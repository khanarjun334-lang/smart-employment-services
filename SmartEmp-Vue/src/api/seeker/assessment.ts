import request from '@/utils/request'
import type { Result, PageResult, PageQuery } from '@/types/common'

// ==================== 类型定义 ====================

/**
 * 测评问卷
 */
export interface AssessmentQuestionnaire {
  id: number
  title: string
  description: string
  type: number  // 1-职业兴趣 2-性格测试 3-能力评估
  questionCount: number
  timeLimit: number  // 时间限制（分钟）
  status: number  // 0-禁用 1-启用
  createTime: string
  questions?: AssessmentQuestion[]  // 获取详情时填充
}

/**
 * 测评题目
 */
export interface AssessmentQuestion {
  id: number
  questionnaireId: number
  questionContent: string
  questionType: number  // 1-单选 2-多选 3-量表
  optionList: OptionItem[]
  options: string  // 原始选项JSON
  sortOrder: number
}

/**
 * 选项项
 */
export interface OptionItem {
  key: string      // 选项标识 A/B/C/D
  value: string    // 选项内容
  score?: number   // 选项分数（可选）
}

/**
 * 测评结果
 */
export interface AssessmentResult {
  id: number
  userId: number
  questionnaireId: number
  questionnaireTitle?: string
  questionnaireType?: number
  answers?: string
  totalScore: number
  dimensionScoreMap?: Record<string, number>
  dimensionScores?: string
  resultType: string  // 如MBTI类型：INTJ
  resultContent: string
  careerSuggestion: string
  completeTime?: number  // 完成时间（秒）
  createTime: string
}

/**
 * 答案项
 */
export interface AnswerItem {
  questionId: number
  answer: string  // 选项如A/B/C/D，或多选如A,B,C
}

/**
 * 测评提交数据
 */
export interface AssessmentSubmitDTO {
  questionnaireId: number
  answers: AnswerItem[]
  completeTime?: number  // 完成时间（秒）
}

/**
 * 测评查询参数
 */
export interface AssessmentQuery extends PageQuery {
  type?: number  // 问卷类型
}

// ==================== API函数 ====================

/**
 * 获取可用测评列表
 */
export function getAssessmentList(params: AssessmentQuery) {
  return request<Result<PageResult<AssessmentQuestionnaire>>>({
    url: '/seeker/assessments',
    method: 'get',
    params
  })
}

/**
 * 获取测评详情（含题目）
 */
export function getAssessmentDetail(id: number) {
  return request<Result<AssessmentQuestionnaire>>({
    url: `/seeker/assessments/${id}`,
    method: 'get'
  })
}

/**
 * 提交测评
 */
export function submitAssessment(id: number, data: AssessmentSubmitDTO) {
  return request<Result<AssessmentResult>>({
    url: `/seeker/assessments/${id}/submit`,
    method: 'post',
    data
  })
}

/**
 * 获取我的测评结果列表
 */
export function getMyResults(params: PageQuery) {
  return request<Result<PageResult<AssessmentResult>>>({
    url: '/seeker/assessments/results',
    method: 'get',
    params
  })
}

/**
 * 获取测评结果详情
 */
export function getResultDetail(resultId: number) {
  return request<Result<AssessmentResult>>({
    url: `/seeker/assessments/results/${resultId}`,
    method: 'get'
  })
}
