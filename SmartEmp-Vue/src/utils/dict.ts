/**
 * 公共字典数据
 * 统一管理下拉选项等常用数据
 */

// 城市列表
export const cityOptions = [
  '北京', '上海', '广州', '深圳',
  '杭州', '成都', '武汉', '南京', '西安', '苏州', '天津', '重庆',
  '长沙', '郑州', '青岛', '大连', '厦门', '宁波', '东莞', '佛山',
  '合肥', '福州', '济南', '沈阳', '哈尔滨', '长春', '昆明', '南宁',
  '贵阳', '海口', '珠海', '无锡', '常州', '温州'
]

// 学历选项
export const educationOptions = ['大专', '本科', '硕士', '博士']

// 工作经验选项
export const experienceOptions = ['不限', '应届生', '1-3年', '3-5年', '5-10年', '10年以上']

// 企业规模选项
export const scaleOptions = ['0-20人', '20-99人', '100-499人', '500-999人', '1000-9999人', '10000人以上']

// 企业性质选项
export const companyTypeOptions = ['民营企业', '国有企业', '外资企业', '合资企业', '上市公司', '事业单位', '政府机关']

// 行业选项
export const industryOptions = [
  '互联网/IT', '金融', '教育培训', '医疗健康', '房地产', '制造业',
  '电子商务', '文化传媒', '物流运输', '餐饮服务', '零售批发', '建筑工程',
  '能源环保', '农林牧渔', '法律咨询', '人力资源', '广告营销', '其他'
]

// 求职状态选项
export const jobStatusOptions = [
  { label: '在职-暂不考虑', value: 1 },
  { label: '在职-考虑机会', value: 2 },
  { label: '离职-随时到岗', value: 3 },
  { label: '应届毕业生', value: 4 }
]

// 职位状态选项
export const positionStatusOptions = [
  { label: '招聘中', value: 1 },
  { label: '已暂停', value: 0 },
  { label: '已关闭', value: 2 }
]

// 申请状态选项
export const applicationStatusOptions = [
  { label: '待处理', value: 0 },
  { label: '已查看', value: 1 },
  { label: '面试邀请', value: 2 },
  { label: '已录用', value: 3 },
  { label: '不合适', value: 4 }
]

// 公告类型选项
export const announcementTypeOptions = [
  { label: '系统公告', value: 1 },
  { label: '招聘公告', value: 2 },
  { label: '活动公告', value: 3 }
]
