import request from "@/utils/request";

export function getReleaseList(query){
  return request({
    url:"/publish/getAll",
    method:"get",
    params: query
  })
}
export function getReleaseList1(query){
  return request({
    url:"/publish/getAll1",
    method:"get",
    params: query
  })
}

export function getReleaseList2(query){
  return request({
    url:"/publish/getAll2",
    method:"get",
    params: query
  })
}
export function deletePublic(ids) {
  return request({
    url: '/publish/deletePublic/'+ids,
    method: 'delete'
  })
}

export function getDemoList(query){
  return request({
    url:"/publish/getDemoList",
    method:"get",
    params: query
  })
}

export function getDE(query){
  return request({
    url:"/publish/getDE",
    method:"get",
    params: query
  })
}

export function getAllUser(){
  return request({
    url:"/user/getAll",
    method:"get"
  })
}

export function getLeader(){
  return request({
    url:"/user/getLeader",
    method:"get"
  })
}

export function handleAdd(id){
  return request({
    url:"/publish/handleAdd/"+id,
    method:"get"
  })
}
export function sets(id){
  return request({
    url:"/publish/sets/"+id,
    method:"get"
  })
}

export function handleDelete(id){
  return request({
    url:"/publish/handleDelete/"+id,
    method:"get"
  })
}
export function getone(id){
  return request({
    url:"/publish/getone/"+id,
    method:"get"
  })
}

export function getLeader1(){
  return request({
    url:"/user/getLeader1",
    method:"get"
  })
}

export function getmyDE(query){
  return request({
    url:"/publish/getmyDE",
    method:"get",
    params: query
  })
}

export function getallpublish(query){
  return request({
    url:"/publish/getallpublish",
    method:"get",
    params: query
  })
}

export function getmyLe(query){
  return request({
    url:"/publish/getmyLe",
    method:"get",
    params: query
  })
}


export function addPublish(data){
  return request({
    url:"/publish/addPublish",
    method:"post",
    data: data
  })
}
export function addPublish1(data){
  return request({
    url:"/publish/addPublish1",
    method:"post",
    data: data
  })
}

export function submitEvaluation(id,userId,voterId,evaluationRating){
  return request({
    url:"/publish/submitEvaluation",
    method:"post",
    params:{
      id:id,
      userId:userId,
      voterId:voterId,
      evaluationRating:evaluationRating
    }
  })
}

export function submitEvaluation1(rnId,userId,leaderId,evaluationRating){
  return request({
    url:"/publish/submitEvaluation1",
    method:"post",
    params:{
      rnId:rnId,
      userId:userId,
      leaderId:leaderId,
      evaluationRating:evaluationRating
    }
  })
}

export function getExcellenceRate(id, voterId){
  return request({
    url:"/publish/getExcellenceRate",
    method:"get",
    params:{
      id:id,
      voterId:voterId
    }
  })
}

export function getExcellenceRate1(id, voterId){
  return request({
    url:"/publish/getExcellenceRate1",
    method:"get",
    params:{
      id:id,
      voterId:voterId
    }
  })
}

