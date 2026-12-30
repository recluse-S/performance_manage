// src/api/monthlySummary.js
import request from '@/utils/request';

// 获取月小结列表
export function getMonthlySummaryList(params) {
  return request({
    url: '/monthlySummary/list',
    method: 'get',
    params: {
      page: params.page,
      limit: params.limit,
      search: params.search,
      status: params.status
    }
  });
}

// 创建月小结
export function createMonthlySummary(data) {
  return request({
    url: '/monthlySummary',
    method: 'post',
    data
  });
}

// 获取月小结详情
export function getMonthlySummaryDetail(id) {
  return request({
    url: `/monthlySummary/${id}`,
    method: 'get'
  });
}
// 获取月小结详情
export function checkMonthlySubmission(month) {
  return request({
    url: `/monthlySummary/checkSubmission`,
    method: 'get',
    params: { month }
  });
}

// 更新月小结
export function updateMonthlySummary(id, data) {
  return request({
    url: `/monthlySummary/${id}`,
    method: 'put',
    data
  });
}

// 删除月小结
export function deleteMonthlySummary(id) {
  return request({
    url: `/monthlySummary/${id}`,
    method: 'delete'
  });
}

export function getAuditTasks(params) {
  return request({
    url: '/monthlySummary/tasks',
    method: 'get',
    params: {
      page: params.page,
      limit: params.limit,
      search: params.search,
      status: params.status
    }
  })
}

export function allMonthlyList(params) {
  return request({
    url: '/monthlySummary/allMonthlyList',
    method: 'get',
    params: {
      page: params.page,
      limit: params.limit,
      search: params.search,
      status: params.status
    }
  })
}

export function claimTask(id) {
  return request({
    url: `/monthlySummary/tasks/${id}/claim`,
    method: 'post'
  })
}

export function recallTask(id) {
  return request({
    url: `/monthlySummary/tasks/${id}/recall`,
    method: 'post'
  })
}

export function releaseTask(id) {
  return request({
    url: `/monthlySummary/tasks/${id}/release`,
    method: 'post'
  })
}

export function submitAuditResult(data) {
  return request({
    url: `/monthlySummary/tasks/${data.taskId}/result`,
    method: 'post',
    data
  })
}

export function getLeader(){
  return request({
    url:"/user/getLeader",
    method:"get"
  })
}

