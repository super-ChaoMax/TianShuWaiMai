package com.chaao.appserver.mapper.admin.dish;

import dto.admin.dish.DishPageQueryDTO;
import entity.admin.dish.AdminDish;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import vo.admin.dish.AdminDishVO;

import java.util.List;

/**
 * 菜品Mapper
 */
@Mapper
public interface DishAdminMapper {

    /**
     * 分页查询菜品（关联分类表）
     */
    List<AdminDishVO> pageQuery(DishPageQueryDTO dto);

    /**
     * 新增菜品
     */
    void insert(AdminDish dish);

    /**
     * 根据ID查询菜品
     */
    AdminDish getById(Long id);

    /**
     * 修改菜品
     */
    void update(AdminDish dish);

    /**
     * 更新菜品状态
     */
    void updateStatus(@Param("id") Long id, @Param("status") Integer status, @Param("updateTime") String updateTime);

    /**
     * 批量删除（逻辑删除）
     */
    void deleteBatch(@Param("ids") List<Long> ids, @Param("updateTime") String updateTime);

    /**
     * 根据分类ID查询上架菜品
     */
    List<AdminDishVO> listByCategoryId(Long categoryId);

    /**
     * 根据IDs查询菜品
     */
    List<AdminDish> selectBatchIds(@Param("ids") List<Long> ids);
}