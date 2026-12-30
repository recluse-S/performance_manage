import request from "@/utils/request";

export function getReleaseList(query){
  return request({
    url:"/publisha/getAll",
    method:"get",
    params: query
  })
}
export function getReleaseList1(query){
  return request({
    url:"/publisha/getAll1",
    method:"get",
    params: query
  })
}

export function getReleaseList2(query){
  return request({
    url:"/publisha/getAll2",
    method:"get",
    params: query
  })
}
export function deletePublic(ids) {
  return request({
    url: '/publisha/deletePublic/'+ids,
    method: 'delete'
  })
}

export function getDemoList(query){
  return request({
    url:"/publisha/getDemoList",
    method:"get",
    params: query
  })
}

export function getDE(query){
  return request({
    url:"/publisha/getDE",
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
export function getLeader1(){
  return request({
    url:"/user/getLeader1",
    method:"get"
  })
}

export function getmyDE(query){
  return request({
    url:"/publisha/getmyDE",
    method:"get",
    params: query
  })
}

export function getallpublish(query){
  return request({
    url:"/publisha/getallpublish",
    method:"get",
    params: query
  })
}

export function getmyLe(query){
  return request({
    url:"/publisha/getmyLe",
    method:"get",
    params: query
  })
}


export function addPublish(data){
  return request({
    url:"/publisha/addPublish",
    method:"post",
    data: data
  })
}
export function addPublish1(data){
  return request({
    url:"/publisha/addPublish1",
    method:"post",
    data: data
  })
}

export function submitEvaluation(id,userId,voterId,evaluationRating){
  return request({
    url:"/publisha/submitEvaluation",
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
    url:"/publisha/submitEvaluation1",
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
    url:"/publisha/getExcellenceRate",
    method:"get",
    params:{
      id:id,
      voterId:voterId
    }
  })
}

export function getExcellenceRate1(id, voterId){
  return request({
    url:"/publisha/getExcellenceRate1",
    method:"get",
    params:{
      id:id,
      voterId:voterId
    }
  })
}

export function handleAdd(id){
  return request({
    url:"/publisha/handleAdd/"+id,
    method:"get"
  })
}

export function handleDelete(id){
  return request({
    url:"/publisha/handleDelete/"+id,
    method:"get"
  })
}

export function sets(id){
  return request({
    url:"/publisha/sets/"+id,
    method:"get"
  })
}

export function getone(id){
  return request({
    url:"/publisha/getone/"+id,
    method:"get"
  })
}

