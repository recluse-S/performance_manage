import request from "@/utils/request";

export function getAll(query){
  return request({
    url:"/totala/getAll",
    method:"get",
    params: query
  })
}
export function addScore(query){
  return request({
    url:"/totala/addScore",
    method:"get",
    params: query
  })
}
export function getUserById(query){
  return request({
    url:"/totala/getUserById",
    method:"get",
    params:query
  })
}
