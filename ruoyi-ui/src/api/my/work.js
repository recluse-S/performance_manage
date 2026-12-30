import request from "@/utils/request";


export  function addWork(data){
  return request({
    url:"/work/addWork",
    method:"post",
    data:data
  })
}

export function getWork(query){
  return request({
    url:"/work/getWork",
    method:"get",
    params: query
  })
}

export  function  getMonth(id){
  return request({
    url:`/work/month/${id}`,
    method:"get"
  })
}

export function addWorkDay(data){
  return request({
    url:'/work/addWorkDay',
    method:"post",
    data:data
  })
}

export function allWork(data){
  return request({
    url:'/work/allWork',
    method:"post",
    data:data
  })
}

export function addDeployedDay(data){
  return request({
    url:'/work/addDeployedDay',
    method:"post",
    data:data
  })
}
export  function  getWorkDay(workId){
  return request({
    url:`/work/getWorkDay/${workId}`,
    method:"get"
  })
}

export  function  getJob(){
  return request({
    url:`/work/getJob`,
    method:"get"
  })
}

export  function  getDeployedDay(workId){
  return request({
    url:`/work/getDeployedDay/${workId}`,
    method:"get"
  })
}

export  function   deleteDeployedDay(workId){
  return request({
    url:`/work/deleteDeployedDay/${workId}`,
    method:"delete"
  })
}
export function updateDeployedDay(data){
  return request({
    url:'/work/updateDeployedDay',
    method:"post",
    data:data
  })
}
export function updateWorkDay(data){
  return request({
    url:'/work/updateWorkDay',
    method:"post",
    data:data
  })
}

export function updateJob(data){
  return request({
    url:'/work/updateJob',
    method:"post",
    data:data
  })
}


// 删除字典类型
export function deleteWork(ids) {
  return request({
    url: '/work/deleteWork/' + ids,
    method: 'delete'
  })
}
// 删除字典类型
export function deleteWorkDay(id) {
  return request({
    url: '/work/deleteWorkDay/' + id,
    method: 'delete'
  })
}
// // 删除字典类型
// export function deleteDeployedDay(id) {
//   return request({
//     url: '/work/deleteDeployedDay/' + id,
//     method: 'delete'
//   })
// }

export function getGroupedWorkDay(query){
  return request({
    url:"/work/grouped",
    method:"get",
    params: query
  })
}
export function getGroupedDeployedDay(query){
  return request({
    url:"/work/groupeds",
    method:"get",
    params: query
  })
}

export function rejectItem(id){
  return request({
    url:"/work/rejectItem/"+id,
    method:"get"
  })
}
export function approveItem(id){
  return request({
    url:"/work/approveItem/"+id,
    method:"get"
  })
}
export function reject(id){
  return request({
    url:"/work/reject/"+id,
    method:"get"
  })
}
export function approve(id){
  return request({
    url:"/work/approve/"+id,
    method:"get"
  })
}
export function getDept(id){
  return request({
    url:"/work/getDept/"+id,
    method:"get"
  })
}

export function getUser(id){
  return request({
    url:"/dept/getUser/"+id,
    method:"get"
  })
}
export function getAllUser(){
  return request({
    url:"/dept/getAllUser/",
    method:"get"
  })
}
export function addWorks(approverId,id){
  return request({
    url:'/work/addWorks',
    method:"post",
    params: {
      approverId,
      id
    }
  })
}

export function saveRemark(query){
  return request({
    url:"/work/saveRemark",
    method:"get",
    params: query
  })
}
