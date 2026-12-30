import request from '@/utils/request'

export function getAll(query){
  return request({
    url:'/performance/getAll',
    method:'get',
    params: query
  })
}

export function add(data) {
  return request({
    url: '/performance',
    method: 'post',
    data: data
  })
}

export function deletePer(ids) {
  return request({
    url: '/performance/deletePer/' + ids,
    method: 'delete'
  })
}

export function getByPerId(id){
  return request({
    url:'/performance/getByPerId/' + id,
    method:'get'
  })
}
export function downstatus(id){
  return request({
    url:'/performance/downstatus/' + id,
    method:'get'
  })
}
export function upstatus(id){
  return request({
    url:'/performance/upstatus/' + id,
    method:'get'
  })
}

export function updatePer(data) {
  return request({
    url: '/performance/updatePer',
    method: 'put',
    data: data
  })
}

export function getDepts(id){
  return request({
    url:"/performance/getDept/"+id,
    method:"get"
  })
}

// 导入绩效台账
export function importPerformance(data) {
  return request({
    url: '/performance/import',
    method: 'post',
    data: data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
