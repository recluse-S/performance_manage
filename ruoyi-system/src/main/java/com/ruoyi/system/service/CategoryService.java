package com.ruoyi.system.service;

import com.ruoyi.common.pojo.Category;
import java.util.List;

/**
 * 工作类别Service接口
 *
 * @author ruoyi
 */
public interface CategoryService {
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
     * 批量删除工作类别
     *
     * @param ids 需要删除的ID数组
     */
    void deleteCategory(Integer[] ids);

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
