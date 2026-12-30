package com.ruoyi.system.service.impl;

import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.pojo.Category;
import com.ruoyi.system.mapper.CategoryMapper;
import com.ruoyi.system.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {
    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public List<Category> getAll(Category category) {
        return categoryMapper.getAll(category);
    }



    @Override
    public int add(Category category) {
        return categoryMapper.add(category);
    }

    @Override
    public void deleteCategory(Integer[] ids) {
        for (Integer id : ids) {
            categoryMapper.deleteCategory(id);
        }
    }

    @Override
    public Category getByCategoryId(Integer id) {
        return categoryMapper.getByCategoryId(id);
    }

    @Override
    public int updateCategory(Category category) {
        return categoryMapper.updateCategory(category);
    }

    @Override
    public List<Category> selectAllCategory() {
        return categoryMapper.selectAllCategory();
    }
}
