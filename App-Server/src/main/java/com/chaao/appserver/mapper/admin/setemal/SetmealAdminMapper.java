package com.chaao.appserver.mapper.admin.setemal;

import dto.admin.setmeal.SetmealPageQueryDTO;
import entity.admin.setmeal.SetmealAdmin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import vo.admin.setemal.SetmealVOAdmin;

import java.util.List;

@Mapper
public interface SetmealAdminMapper {
    /**
     * 分页查询套餐列表，关联分类获取分类名称
     */
    List<SetmealVOAdmin> pageQuery(@Param("dto") SetmealPageQueryDTO dto);

    /**
     * 根据id查询套餐基础信息（关联分类）
     */
    SetmealVOAdmin getById(Long id);

    /**
     * 新增套餐
     */
    void insert(SetmealAdmin setmeal);

    /**
     * 更新套餐（乐观锁）
     */
    int update(SetmealAdmin setmeal);

    /**
     * 批量逻辑删除套餐
     */
    void deleteBatch(@Param("ids") List<Long> ids);
}