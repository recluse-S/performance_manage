import request from "@/utils/request";

export function getAll(query){
  return request({
    url:"/total/getAll",
    method:"get",
   params: query
  })
}
export function addScore(query){
  return request({
    url:"/total/addScore",
    method:"get",
    params: query
  })
}
export function saveRemark(query){
  return request({
    url:"/total/saveRemark",
    method:"get",
    params: query
  })
}
export function getUserById(query){
  return request({
    url:"/total/getUserById",
    method:"get",
    params:query
  })
}
