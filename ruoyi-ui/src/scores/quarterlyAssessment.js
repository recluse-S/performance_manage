import request from '@/utils/request'

// 获取加扣分初始化列表
export function getQuarterlyAssessmentList(params) {
  return request({
    url: '/quarterlyAssessment/getQuarterlyAssessmentList',
    method: 'get',
    params: {
      yearQuarter: params.yearQuarter,
      userName: params.userName,
      departmentName: params.departmentName
    }
  })
}

export function exportQuarterlyAssessment(params) {
  return request({
    url: '/quarterlyAssessment/exportQuarterlyAssessment',
    method: 'get',
    params: params,
    responseType: 'blob' // 重要！必须设置responseType为blob
  })
}

export function getMyselfQuarterlyAssessment(params) {
  return request({
    url: '/quarterlyAssessment/getMyselfQuarterlyAssessment',
    method: 'get',
    params: {
      yearQuarter: params.yearQuarter
    }
  })
}