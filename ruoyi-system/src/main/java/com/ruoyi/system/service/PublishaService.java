package com.ruoyi.system.service;

import com.ruoyi.common.pojo.DemocraticEvaluation;
import com.ruoyi.common.pojo.Publish;
import com.ruoyi.common.pojo.PublishVO;

import java.util.List;

public interface PublishaService {

    List<Publish> getAll(Publish publish);

    List<Publish> getAll1(Publish publish);

    List<Publish> getAll2(Publish publish);

    void handleAdd(Integer id);

    void handleDelete(Integer id);

    Publish getone(Integer id);

    Publish getOne(Publish publish);

    int addPublish(Publish publish);

    List<DemocraticEvaluation> getDemoList(DemocraticEvaluation democraticEvaluation);

    DemocraticEvaluation getOneDemo(DemocraticEvaluation democraticEvaluation);

    void deletePublic(Integer[] ids);

    List<Publish> getDE(Publish publish);

    int submitEvaluation(Integer id, Integer userId, Integer voterId, Integer evaluationRating);

    int submitEvaluation1(Integer rnId, Integer userId, Integer leaderId, Double evaluationRating);

    List<DemocraticEvaluation> getmyDE(DemocraticEvaluation democraticEvaluation);

    List<DemocraticEvaluation> getallpublish(DemocraticEvaluation democraticEvaluation);

    List<Publish> getmyLe(Publish publish);

    int addPublish1(Publish publish);

    List<PublishVO> getexport(Publish publish);

    int checkExcellenceRate(Integer id, Integer voterId);

    int getExcellenceRate(Integer id, Integer voterId);

    int getExcellenceRate1(Integer id, Integer voterId);

    void sets(Integer id);
}
