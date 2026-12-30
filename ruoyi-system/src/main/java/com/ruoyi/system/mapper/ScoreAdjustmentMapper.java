package com.ruoyi.system.mapper;

import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.pojo.ScoreAdjustment;
import com.ruoyi.common.pojo.ScoreAdjustmentDetail;
import com.ruoyi.common.pojo.ScoreAdjustmentStatistics;
import com.ruoyi.common.pojo.dto.*;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface ScoreAdjustmentMapper{

    @Insert("INSERT INTO score_adjustment_statistics " +
            "(employee_id, item_code, reason, evidence_url, year_quarter, department_id, points) " +
            " VALUES " +
            "(#{employeeId}, #{itemCode}, #{reason}, #{evidenceUrl}, #{yearQuarter}, #{departmentId}, #{points})")
    int insertScoreAdjustment(ScoreAdjustmentStatistics adjustment);

    List<ScoreAdjustment> getAdjustment(Long deptId);

    List<ScoreAdjustmentDetail> getAdjustmentDetail(Long parentId);

    List<EmployeeQuarterlyScoreDTO> getAdjustmentStatisticsList(@Param("yearQuarter") String yearQuarter,
                                                                @Param("userName") String userName,
                                                                @Param("departmentName") String departmentName,
                                                                @Param("identity") String identity,
                                                                @Param("sortOrder") String sortOrder);

    List<EmployeeQuarterlyScoreDTO> getAnnualAdjustmentStatisticsList(@Param("yearQuarter") String yearQuarter,
                                                                      @Param("userName") String userName,
                                                                      @Param("departmentName") String departmentName);

    List<AdjustmentDetailDTO> getAdjustmentStatisticsDetail(@Param("yearQuarter") String yearQuarter,
                                                            @Param("userId") Long userId);

    List<AdjustmentDetailDTO> getAnnualMyselfAdjustmentStatisticsList(@Param("yearQuarter") String yearQuarter,
                                                                      @Param("userId") Long userId);

    @Delete("DELETE FROM score_adjustment_statistics WHERE id = #{id}")
    int deleteScoreAdjustmentById(Long id);

    AdjustmentDetailDTO getOwnAdjustmentStatisticsDetail(Long id);

    List<AdjustmentDetailDTO> getAdjustmentIndexList(@Param("category") String category,
                                                     @Param("deptName") String deptName);

    // 检查主表是否已存在该category
    @Select("SELECT id FROM score_adjustment WHERE category = #{category} LIMIT 1")
    Long selectExistAdjustment(@Param("category") String category);

//    // 新增主表记录
//    @Insert("INSERT INTO score_adjustment(category, department_id) " +
//            "VALUES(#{category}, (SELECT dept_id FROM sys_dept WHERE dept_name = #{deptName}))")
//    @Options(useGeneratedKeys = true, keyProperty = "id")
//    int insertAdjustment(AdjustmentDetailDTO dto);
//
//    // 新增明细表记录
//    @Insert("INSERT INTO score_adjustment_detail(parent_id, level, points, " +
//            "incident_positive, incident_negative, is_annual) " +
//            "VALUES(#{parentId}, #{dto.level}, #{dto.points}, #{dto.incidentPositive}, #{dto.incidentNegative}, #{dto.isAnnual})")
//    int insertAdjustmentDetail(@Param("parentId") Long parentId, @Param("dto") AdjustmentDetailDTO dto);

    // 查询部门ID列表
    @Select("<script>" +
            "SELECT dept_id FROM sys_dept WHERE dept_name IN " +
            "<foreach collection='deptNames' item='name' open='(' separator=',' close=')'>" +
            "#{name}" +
            "</foreach>" +
            "</script>")
    List<Long> selectDeptIdsByNames(@Param("deptNames") List<String> deptNames);

    // 新增主表记录
    @Insert("INSERT INTO score_adjustment(category, department_id) " +
            "VALUES(#{category}, #{departmentId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertAdjustment(AdjustmentInsertDTO dto);

    // 新增明细表记录
    @Insert("INSERT INTO score_adjustment_detail(parent_id, level, points, " +
            "incident_positive, incident_negative, is_annual) " +
            "VALUES(#{existId}, #{dto.level}, #{dto.points}, " +
            "#{dto.incidentPositive}, #{dto.incidentNegative}, #{dto.isAnnual})")
    int insertAdjustmentDetail(@Param("existId") Long existId,
                               @Param("dto") AdjustmentInsertDTO dto);

    @Delete("DELETE FROM score_adjustment_detail WHERE code = #{id}")
    int deleteAdjustmentIndexById(Long id);

    // 更新主表
    @Update("UPDATE score_adjustment SET " +
            "category = #{category}, " +
            "department_id = #{departmentId} " +
            "WHERE id = (SELECT parent_id FROM score_adjustment_detail WHERE code = #{code})")
    int updateAdjustment(AdjustmentUpdateDTO dto);

    // 更新明细表
    @Update("UPDATE score_adjustment_detail SET " +
            "level = #{level}, " +
            "points = #{points}, " +
            "incident_positive = #{incidentPositive}, " +
            "incident_negative = #{incidentNegative}, " +
            "is_annual = #{isAnnual} " +
            "WHERE code = #{code}")
    int updateAdjustmentDetail(AdjustmentUpdateDTO dto);

    List<ScoreAdjustmentDetail> getAdjustmentSum();

    @Select("SELECT code FROM score_adjustment_detail WHERE incident_positive = " +
            "(SELECT incident_positive FROM score_adjustment_detail WHERE code = #{code})")
    int[] getSameCodes(Integer code);

    @Select("SELECT COUNT(*) FROM sys_user WHERE user_id not in (1, 2)")
    int getUserNums();

    @Select("<script>" +
            "SELECT COALESCE(SUM(s.points), 0) FROM score_adjustment_statistics s " +
            "LEFT JOIN score_adjustment_detail d ON d.code = s.item_code " +
            "WHERE s.year_quarter = #{yearQuarter} " +
            "<if test='codes != null and codes.length > 0'> " +
            "AND s.item_code IN " +
            "<foreach collection='codes' item='code' open='(' separator=',' close=')'>" +
            "#{code}" +
            "</foreach>" +
            "</if>" +
            "</script>")
    BigDecimal getSumScore(@Param("codes") int[] codes,
                           @Param("yearQuarter") String yearQuarter);

    @Select("<script>" +
            "SELECT COALESCE(SUM(s.points), 0) FROM score_adjustment_statistics s " +
            "LEFT JOIN score_adjustment_detail d ON d.code = s.item_code " +
            "WHERE s.year_quarter LIKE CONCAT( '%', #{yearQuarter}, '%' ) " +
            "<if test='codes != null and codes.length > 0'> " +
            "AND s.item_code IN " +
            "<foreach collection='codes' item='code' open='(' separator=',' close=')'>" +
            "#{code}" +
            "</foreach>" +
            "</if>" +
            "</script>")
    BigDecimal getAnnualSumScore(@Param("codes") int[] codes,
                                 @Param("yearQuarter") String yearQuarter);

    @Select("<script>" +
            "SELECT COALESCE(SUM(s.points), 0) FROM score_adjustment_statistics s " +
            "LEFT JOIN score_adjustment_detail d ON d.code = s.item_code " +
            "WHERE s.year_quarter = #{yearQuarter} AND s.employee_id = #{employeeId}" +
            "<if test='codes != null and codes.length > 0'> " +
            "AND s.item_code IN " +
            "<foreach collection='codes' item='code' open='(' separator=',' close=')'>" +
            "#{code}" +
            "</foreach>" +
            "</if>" +
            "</script>")
    BigDecimal getMySumScore(@Param("codes") int[] codes,
                             @Param("yearQuarter") String yearQuarter,
                             @Param("employeeId") Long employeeId);

    @Select("<script>" +
            "SELECT COALESCE(SUM(s.points), 0) FROM score_adjustment_statistics s " +
            "LEFT JOIN score_adjustment_detail d ON d.code = s.item_code " +
            "WHERE s.year_quarter LIKE CONCAT( '%', #{yearQuarter}, '%' ) AND s.employee_id = #{employeeId}" +
            "<if test='codes != null and codes.length > 0'> " +
            "AND s.item_code IN " +
            "<foreach collection='codes' item='code' open='(' separator=',' close=')'>" +
            "#{code}" +
            "</foreach>" +
            "</if>" +
            "</script>")
    BigDecimal getAnnualMySumScore(@Param("codes") int[] codes,
                             @Param("yearQuarter") String yearQuarter,
                             @Param("employeeId") Long employeeId);

    @Update("UPDATE score_adjustment_statistics SET " +
            "points = #{points}, reason = #{reason} " +
            "WHERE id = #{id}")
    int updateScoreAdjustment(ScoreAdjustmentStatistics adjustment);

    List<SysUser> getUser();

    @Insert("<script>" +
            "INSERT INTO score_adjustment_statistics " +
            "(employee_id, item_code, reason, evidence_url, year_quarter, department_id, points) " +
            "VALUES " +
            "<foreach collection='list' item='item' separator=','>" +
            "(#{item.employeeId}, #{item.itemCode}, #{item.reason}, #{item.evidenceUrl}, " +
            "#{item.yearQuarter}, #{item.departmentId}, #{item.points})" +
            "</foreach>" +
            "</script>")
    int batchInsertScoreAdjustment(List<ScoreAdjustmentStatistics> adjustments);

    List<EmployeeQuarterlyScoreExcelDTO> getAdjustmentStatisticsListEXCEL(@Param("yearQuarter") String yearQuarter);

    @Select("SELECT COALESCE(SUM(sas.points), 0) \n" +
            "FROM `score_adjustment_statistics` sas\n" +
            "LEFT JOIN `score_adjustment_detail` sad\n" +
            "  ON sas.item_code = sad.code\n" +
            "WHERE sad.parent_id IN (28, 29)\n" +
            "  AND sas.employee_id = #{employeeId}\n" +
            "  AND sas.year_quarter LIKE CONCAT( '%', #{year}, '%' )")
    double getSumExceedsScore_01(@Param("employeeId")Integer employeeId,@Param("year") String year);

    @Select("SELECT COALESCE(SUM(sas.points), 0) \n" +
            "FROM `score_adjustment_statistics` sas\n" +
            "LEFT JOIN `score_adjustment_detail` sad\n" +
            "  ON sas.item_code = sad.code\n" +
            "WHERE sad.parent_id IN (31, 33)\n" +
            "  AND sas.employee_id = #{employeeId}\n" +
            "  AND sas.year_quarter LIKE CONCAT( '%', #{year}, '%' )")
    double getSumExceedsScore_02(@Param("employeeId")Integer employeeId,@Param("year") String year);

    @Select("SELECT user_name from sys_user where user_id = #{employeeId}")
    String selectUserNameById(Integer employeeId);

    @Update("UPDATE role SET `value` = #{value} WHERE `key` = 'score_adjustment'")
    void updateScoreRole(String value);

    @Select("SELECT `value` FROM role WHERE `key` = 'score_adjustment'")
    String getScoreRole();
}
