import request from '@/utils/request'

// 政治表现评分API模块

// 考核人员获取待评分列表
export function getAssessList(params) {
  return request({
    url: '/performance/political/assess/list',
    method: 'get',
    params: {
      page: params.page,
      limit: params.limit,
      search: params.search,
      status: params.status
    }
  })
}

// 查询用户列表
export function listUser(query) {
  return request({
    url: '/performance/political/list',
    method: 'get',
    params: query  // 将data改为params
  })
}

// 提交评分
export function submitAssess(data) {
  return request({
    url: '/performance/political/assess',
    method: 'post',
    data: data
  })
}

// 修改评分
export function updateAssess(data) {
  return request({
    url: '/performance/political/assess',
    method: 'put',
    data: data
  })
}

// 被考核人获取自己的评分记录
export function getMyScores(params) {
  return request({
    url: '/performance/political/my',
    method: 'get',
    params: {
      page: params.page,
      limit: params.limit,
      search: params.search,
      status: params.status
    }
  })
}

export function getMyAnnualScores(params) {
  return request({
    url: '/performance/political/myYear',
    method: 'get',
    params: {
      page: params.page,
      limit: params.limit,
      search: params.search,
      status: params.status
    }
  })
}

// 导出评分记录（示例）
export function exportScores(params) {
  return request({
    url: '/performance/political/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 查询用户列表
export function getPoliticalScoreListEXCEL(params) {
  return request({
    url: '/performance/political/getPoliticalScoreListEXCEL',
    method: 'get',
    params: {
      yearQuarter: params.yearQuarter,
      pageNum: params.pageNum,
      pageSize: params.pageSize
    }
  })
}

