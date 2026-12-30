package com.ruoyi.system.mapper;

import com.ruoyi.common.pojo.DemocraticEvaluation;
import com.ruoyi.common.pojo.Publish;
import com.ruoyi.common.pojo.PublishVO;
import com.ruoyi.common.pojo.Total;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface PublishaMapper {
    List<Publish> getAll(Publish publish);

    Publish getOne(Publish publish);

    int addPublish(Publish publish);

    List<DemocraticEvaluation> getDemoList(DemocraticEvaluation democraticEvaluation);

    DemocraticEvaluation getOneDemo(DemocraticEvaluation democraticEvaluation);

    void deletePublic(Integer id);

    List<Publish> getDE(Publish publish);

    List<DemocraticEvaluation> getallpublish(DemocraticEvaluation democraticEvaluation);

    int submitEvaluation(@Param("id") Integer rnId, @Param("userId") Integer userId, @Param("voterId") Integer voterId, @Param("scoreToAdd") Integer scoreToAdd,@Param("kind") Integer kind);

    List<DemocraticEvaluation> getmyDE(DemocraticEvaluation democraticEvaluation);

    Integer countMyDE(@Param("rnId") Integer id, @Param("voterId") Integer voterId);

    Integer countMyExcellenceDE(@Param("rnId") Integer id, @Param("voterId") Integer voterId);

    DemocraticEvaluation getOneDE(@Param("id") Integer rnId, @Param("userId") Integer userId, @Param("voterId") Integer voterId);

    int updataOneDE(@Param("id") Integer rnId, @Param("userId") Integer userId, @Param("voterId") Integer voterId, @Param("evaluationRating") Integer evaluationRating,@Param("kind") Integer kind);

    void updatePublish(Publish one);

    List<Integer> getRole(Integer voterId);

    Integer getAllS(@Param("id")Integer id,@Param("rateeId") Integer rateeId);

    Integer getAllS1(@Param("id")Integer id,@Param("rateeId") Integer rateeId);

    int addPublishs(Publish publish);

    void updateTotal(Publish one);

    void updateTotal1(Total total);

    void insertTotal(Publish one);

    void insertTotal1(Total total);

    int getp();

    int getg(@Param("id") Integer id, @Param("voterId") Integer voterId);

    int geta(@Param("id") Integer id, @Param("voterId") Integer voterId);

    List<Publish> getAll1(Publish publish);

    List<Publish> getAll2(Publish publish);

    Publish getOnele(@Param("rnId") Integer rnId, @Param("userId") Integer userId);

//    void updateByPrimaryKey(Publish publish);

    Publish getOne1(Publish publish);

    Publish getOnele1(Publish publish);

    void updataOneLE(@Param("rnId")Integer rnId,@Param("userId") Integer userId,@Param("leaderId") Integer leaderId,@Param("evaluationRating") Double evaluationRating);


    List<Publish> getPublish(@Param("userId")  Integer userId,@Param("yearQuarter") String yearQuarter);

    int deleteAll(Integer id);

    int deleteAll1(Integer id);

    void updateRemark(Publish publish);

    List<Publish> getmyLe(Publish publish);

    Integer getCount(@Param("id") Integer id, @Param("userId") Integer userId);

    Integer getCount1(@Param("id") Integer id, @Param("userId") Integer userId);

    String getre(Integer rnId);

    List<PublishVO> getexport(Publish publish);

    void deleteScore(@Param("id") Integer id, @Param("yearQuarter") String yearQuarter);

    String getPublishbyid(Integer id);

    List<Map<String,Object>> listToRecalculate(@Param("rnId") Integer rnId);

    int countMyExcellenceDE1(@Param("rnId") Integer id, @Param("voterId") Integer voterId);

    Double getmygood(Integer rnId);

    void handleAdd(Integer id);

    void handleDelete(Integer id);

    Publish getone(Integer id);

    void sets(Integer id);
}
