import request from '@/utils/request'

/**
 * 工作类别API
 */
export function getList(params) {
  return request({
    url: '/category/getAll',
    method: 'get',
    params
  })
}

export function getById(id) {
  return request({
    url: `/category/getByCategoryId/${id}`,
    method: 'get'
  })
}

export function add(data) {
  return request({
    url: '/category',
    method: 'post',
    data
  })
}

export function update(data) {
  return request({
    url: '/category/updateCategory',
    method: 'put',
    data
  })
}

export function remove(id) {
  return request({
    url: `/category/deleteCategory/${[id]}`,
    method: 'delete'
  })
}
