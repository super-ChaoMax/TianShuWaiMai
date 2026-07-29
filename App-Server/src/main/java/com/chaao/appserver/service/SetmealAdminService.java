package com.chaao.appserver.service;

import dto.admin.setmeal.SetmealDTO;
import dto.admin.setmeal.SetmealPageQueryDTO;
import vo.PageResult;
import vo.admin.setemal.SetmealVOAdmin;

import java.util.List;

public interface SetmealAdminService {
    PageResult<SetmealVOAdmin> pageQuery(SetmealPageQueryDTO dto);

    SetmealVOAdmin getById(Long id);

    void save(SetmealDTO dto);

    void update(SetmealDTO dto);

    void startOrStop(Long id, Integer status);

    void deleteBatch(List<Long> ids);
}