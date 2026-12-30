import request from '@/utils/request'

export function getDept(){
  return request({
    url:'/dept/getDept',
    method:'get'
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
export function updatePer(data) {
  return request({
    url: '/performance/updatePer',
    method: 'put',
    data: data
  })
}
