import request from '@/utils/request'

// 获取加扣分初始化列表
export function getAdjustmentStatisticsList(params) {
  return request({
    url: '/scoreAdjustment/getAdjustmentStatisticsList',
    method: 'get',
    params: {
      yearQuarter: params.yearQuarter,
      userName: params.userName,
      departmentName: params.departmentName,
      identity: params.identity,
      sortOrder: params.sortOrder,
      pageNum: params.pageNum || 1,
      pageSize: params.pageSize || 10
    }
  })
}

export function getAnnualAdjustmentStatisticsList(params) {
  return request({
    url: '/scoreAdjustment/getAnnualAdjustmentStatisticsList',
    method: 'get',
    params: {
      yearQuarter: params.yearQuarter,
      userName: params.userName,
      departmentName: params.departmentName,
      pageNum: params.pageNum || 1,
      pageSize: params.pageSize || 10
    }
  })
}

// 获取个人加扣分初始化列表
export function getAdjustmentStatisticsDetail(yearQuarter, userId) {
  return request({
    url: '/scoreAdjustment/getAdjustmentStatisticsDetail',
    method: 'get',
    params: {
      yearQuarter,
      userId
    }
  })
}

export function getAnnualAdjustmentStatisticsDetail(yearQuarter, userId) {
  return request({
    url: '/scoreAdjustment/getAnnualAdjustmentStatisticsDetail',
    method: 'get',
    params: {
      yearQuarter,
      userId
    }
  })
}

// 新增加扣分项
export function insertAdjustment(data) {
  return request({
    url: '/scoreAdjustment/insertAdjustment',
    method: 'post',
    data: data
  })
}

// 编辑加扣分
export function updateAdjustment(data) {
  return request({
    url: '/scoreAdjustment/updateAdjustment',
    method: 'post',
    data: data
  })
}

// 新增加扣分项
export function updateAdjustmentItem(data) {
  return request({
    url: '/scoreAdjustment/updateAdjustmentItem',
    method: 'post',
    data: data
  })
}

export function batchInsertAdjustment(data) {
  return request({
    url: '/scoreAdjustment/batchInsertAdjustment',
    method: 'post',
    data
  })
}

// 获取加扣分项（父级项）
export function getAdjustment() {
  return request({
    url: '/scoreAdjustment/getAdjustment',
    method: 'get',
  })
}

// 获取加扣分子项（根据父级ID）
export function getAdjustmentDetail(parentId) {
  return request({
    url: '/scoreAdjustment/getAdjustmentDetail',
    method: 'get',
    params: {
      parentId: parentId
    }
  })
}

// 删除
export function deleteAdjustment(id) {
  return request({
    url: '/scoreAdjustment/deleteAdjustmentStatistics',
    method: 'get',
    params: {
      id: id
    }
  })
}

export function getOwnAdjustmentStatisticsDetail(id) {
  return request({
    url: '/scoreAdjustment/getOwnAdjustmentStatisticsDetail',
    method: 'get',
    params: {
      id: id
    }
  })
}

export function getMyselfAdjustmentStatisticsList(yearQuarter) {
  return request({
    url: '/scoreAdjustment/getMyselfAdjustmentStatisticsList',
    method: 'get',
    params: {
      yearQuarter
    }
  })
}

export function getMyselfAnnualAdjustmentStatisticsList(yearQuarter) {
  return request({
    url: '/scoreAdjustment/getAnnualMyselfAdjustmentStatisticsList',
    method: 'get',
    params: {
      yearQuarter
    }
  })
}

export function getAnnualMyselfAdjustmentStatisticsList(yearQuarter) {
  return request({
    url: '/scoreAdjustment/getAnnualMyselfAdjustmentStatisticsList',
    method: 'get',
    params: {
      yearQuarter: yearQuarter
    }
  })
}

export function getSelfAdjustmentStatisticsList(yearQuarter, employeeId) {
  return request({
    url: '/scoreAdjustment/getSelfAdjustmentStatisticsList',
    method: 'get',
    params: {
      yearQuarter: yearQuarter,
      employeeId: employeeId
    }
  })
}

export function getAnnualSelfAdjustmentStatisticsList(yearQuarter, employeeId) {
  return request({
    url: '/scoreAdjustment/getAnnualSelfAdjustmentStatisticsList',
    method: 'get',
    params: {
      yearQuarter: yearQuarter,
      employeeId: employeeId
    }
  })
}

export function verifyAdjustmentStatistics(yearQuarter, employeeId) {
  return request({
    url: '/scoreAdjustment/verifyAdjustmentStatistics',
    method: 'get',
    params: {
      yearQuarter: yearQuarter,
      employeeId: employeeId
    }
  })
}

export function verifyAnnualAdjustmentStatistics(yearQuarter, employeeId) {
  return request({
    url: '/scoreAdjustment/verifyAnnualAdjustmentStatistics',
    method: 'get',
    params: {
      yearQuarter: yearQuarter,
      employeeId: employeeId
    }
  })
}

export function verifyMyselfAdjustmentStatistics(yearQuarter) {
  return request({
    url: '/scoreAdjustment/verifyMyselfAdjustmentStatistics',
    method: 'get',
    params: {
      yearQuarter: yearQuarter
    }
  })
}

export function verifyAnnualMyselfAdjustmentStatistics(yearQuarter) {
  return request({
    url: '/scoreAdjustment/verifyAnnualMyselfAdjustmentStatistics',
    method: 'get',
    params: {
      yearQuarter: yearQuarter
    }
  })
}

export function getAdjustmentIndexList(params) {
  return request({
    url: '/scoreAdjustment/getAdjustmentIndexList',
    method: 'get',
    params: {
      pageNum: params.pageNum || 1,
      pageSize: params.pageSize || 10,
      category: params.category,
      deptName: params.deptName
    }
  })
}

export function addAdjustmentItem(data) {
  return request({
    url: '/scoreAdjustment/addAdjustmentItem',
    method: 'post',
    data: data
  })
}

export function deleteAdjustmentItem(id) {
  return request({
    url: '/scoreAdjustment/adjustment/' + id,
    method: 'delete'
  })
}

export function getDeptList() {
  return request({
    url: '/dept/getDept',
    method: 'get'
  })
}

export function getUsers() {
  return request({
    url: '/scoreAdjustment/getUser',
    method: 'get'
  })
}

export function getAdjustmentStatisticsListEXCEL(params) {
  return request({
    url: '/scoreAdjustment/getAdjustmentStatisticsListEXCEL',
    method: 'get',
    params: {
      yearQuarter: params.yearQuarter,
      // userName: params.userName,
      // departmentName: params.departmentName,
      pageNum: params.pageNum,
      pageSize: params.pageSize
    }
  })
}

// 修改加扣分状态
export function updateScoreRole(value) {
  return request({
    url: '/scoreAdjustment/updateScoreRole',
    method: 'post',
    data: { value }
  })
}

// 获取加扣分状态
export function getScoreRole() {
  return request({
    url: '/scoreAdjustment/getScoreRole',
    method: 'get'
  })
}



