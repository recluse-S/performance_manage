import request from '@/utils/request'

// 获取加扣分初始化列表
export function getQuarterlyAssessmentList(params) {
  return request({
    url: '/quarterlyAssessment/getQuarterlyAssessmentList',
    method: 'get',
    params: {
      yearQuarter: params.yearQuarter,
      userName: params.userName,
      identity: params.identity,
      departmentName: params.departmentName
    }
  })
}

export function getYearlyAssessmentList(params) {
  return request({
    url: '/quarterlyAssessment/getYearlyAssessmentList',
    method: 'get',
    params: {
      yearQuarter: params.yearQuarter,
      userName: params.userName,
      identity: params.identity,
      departmentName: params.departmentName
    }
  })
}

// 导出excel表格
export function exportQuarterlyAssessment(params) {
  return request({
    url: '/quarterlyAssessment/exportQuarterlyAssessment',
    method: 'get',
    params: params,
    responseType: 'blob' // 重要！必须设置responseType为blob
  })
}

export function exportYearlyAssessment(params) {
  return request({
    url: '/quarterlyAssessment/exportYearlyAssessment',
    method: 'get',
    params: params,
    responseType: 'blob' // 重要！必须设置responseType为blob
  })
}

// 获取个人总分
export function getMyselfQuarterlyAssessment(params) {
  return request({
    url: '/quarterlyAssessment/getMyselfQuarterlyAssessment',
    method: 'get',
    params: {
      yearQuarter: params.yearQuarter
    }
  })
}

export function getMyselfYearlyAssessment(params) {
  return request({
    url: '/quarterlyAssessment/getMyselfYearlyAssessment',
    method: 'get',
    params: {
      yearQuarter: params.yearQuarter
    }
  })
}
