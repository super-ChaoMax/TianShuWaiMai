package com.chaao.appserver.service;

import dto.admin.dish.DishPageQueryDTO;
import entity.admin.dish.AdminDish;
import vo.PageResult;
import vo.admin.dish.AdminDishVO;

import java.util.List;

public interface DishAdminService {

    /**
     * 分页查询
     */
    PageResult<AdminDishVO> pageQuery(DishPageQueryDTO dto);

    /**
     * 新增菜品
     */
    void save(AdminDishVO dishVO);

    /**
     * 根据ID查询
     */
    AdminDishVO getById(Long id);

    /**
     * 修改菜品
     */
    void update(AdminDishVO dishVO);

    /**
     * 更新状态
     */
    void updateStatus(Long id, Integer status);

    /**
     * 批量删除
     */
    void deleteBatch(List<Long> ids);

    /**
     * 根据分类ID查询
     */
    List<AdminDishVO> listByCategoryId(Long categoryId);

    /**
     * 根据ids查询出id和分类
     */
    List<AdminDish> selectBatchIds(List<Long> ids);
}