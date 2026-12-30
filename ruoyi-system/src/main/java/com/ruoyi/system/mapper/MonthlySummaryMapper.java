package com.ruoyi.system.mapper;

import com.ruoyi.common.pojo.MonthlySummary;
import com.ruoyi.common.pojo.MonthlySummaryListVO;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

public interface MonthlySummaryMapper {

    // 查询所有月小结
    @Select("SELECT * FROM monthly_summary")
    List<MonthlySummary> selectAll();

    // 根据ID查询月小结

    MonthlySummary selectById(Long id);

    // 插入月小结
    @Insert("INSERT INTO monthly_summary(`user_id`, `year_month`, `completed_work`, `status`, approver_id, create_time, update_time) " +
            "VALUES(#{userId}, #{yearMonth}, #{completedWork}, #{status}, #{approverId}, #{createTime}, #{updateTime})")
    int insert(MonthlySummary summary);

    // 更新月小结
    @Update("UPDATE monthly_summary SET  completed_work = #{completedWork}, approver_id = #{approverId}," +
            "status = #{status}, update_time = #{updateTime} WHERE id = #{id}")
    int updateById(MonthlySummary summary);

    // 删除月小结
    @Delete("DELETE FROM monthly_summary WHERE id = #{id}")
    int deleteById(Long id);

    // 分页查询
    List<MonthlySummaryListVO> selectPage(Map<String, Object> params);

    // 根据条件查询
    List<MonthlySummaryListVO> searchByCondition(Map<String, Object> params);

    // 获取记录总数（用于分页）
    int count(Map<String, Object> params);

    //  检测某个月份是否含有
    @Select("SELECT count(*) from monthly_summary where user_id= #{userId} and `year_month` = #{month} and `status` != 'rejected'")
    int check(@Param("month") String month,@Param("userId") Long userId);

    void updateByIdAll(MonthlySummary task);

    List<MonthlySummaryListVO> allMonthlyList(Map<String, Object> params);

    int countAllMonthlyList(Map<String, Object> params);

    List<MonthlySummaryListVO> listTasks(Map<String, Object> params);

    @Select("SELECT * FROM monthly_summary WHERE user_id = #{userId} AND `year_month` = #{yearMonth} LIMIT 1")
    MonthlySummary selectByUseridAndMonth(@Param("userId") Long userId, @Param("yearMonth") String yearMonth);
}