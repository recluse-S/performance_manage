package com.ruoyi.system.mapper;

import com.ruoyi.common.pojo.Category;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 工作类别Mapper接口
 *
 * @author ruoyi
 */
@Mapper
public interface CategoryMapper {
    /**
     * 查询所有工作类别
     *
     * @param category 查询条件
     * @return 工作类别列表
     */
    List<Category> getAll(Category category);

    /**
     * 新增工作类别
     *
     * @param category 工作类别信息
     * @return 结果
     */
    int add(Category category);

    /**
     * 删除工作类别
     *
     * @param id 工作类别ID
     * @return 结果
     */
    int deleteCategory(Integer id);

    /**
     * 根据ID查询工作类别
     *
     * @param id 工作类别ID
     * @return 工作类别信息
     */
    Category getByCategoryId(Integer id);

    /**
     * 修改工作类别
     *
     * @param category 工作类别信息
     * @return 结果
     */
    int updateCategory(Category category);

    /**
     * 获取所有工作类别
     *
     * @return 工作类别列表
     */
    List<Category> selectAllCategory();
}
