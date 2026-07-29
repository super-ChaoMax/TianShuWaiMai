package com.chaao.appserver.mapper.admin.setemal;

import entity.admin.setmeal.SetmealDishAdmin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import vo.admin.setemal.SetmealDishVOAdmin;

import java.util.List;

@Mapper
public interface SetmealDishAdminMapper {
    /**
     * 根据套餐id逻辑删除原有套餐菜品
     */
    void deleteBySetmealId(Long setmealId);

    /**
     * 批量新增套餐菜品
     */
    void insertBatch(@Param("list") List<SetmealDishAdmin> list);

    /**
     * 根据套餐id查询套餐菜品（关联dish表，携带菜品名称、价格）
     */
    List<SetmealDishVOAdmin> getDishVOBySetmealId(Long setmealId);
}