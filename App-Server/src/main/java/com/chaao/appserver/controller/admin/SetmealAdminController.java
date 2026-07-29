package com.chaao.appserver.controller.admin;

import com.alibaba.fastjson2.JSON;
import com.chaao.appserver.service.SetmealAdminService;
import dto.admin.setmeal.SetmealDTO;
import dto.admin.setmeal.SetmealPageQueryDTO;
import entity.admin.setmeal.SetmealDishAdmin;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vo.PageResult;
import vo.Result;
import vo.admin.dish.AdminDishVO;
import vo.admin.setemal.SetmealVOAdmin;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/SetmealAdmin/setmeal")
@RequiredArgsConstructor
@Slf4j
public class SetmealAdminController {

    private final SetmealAdminService setmealService;

    /**
     * 套餐分页查询
     */
    @GetMapping("/page")
    public Result<PageResult<SetmealVOAdmin>> page(SetmealPageQueryDTO dto) {
        PageResult<SetmealVOAdmin> pageResult = setmealService.pageQuery(dto);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询套餐详情（编辑回显）
     */
    @GetMapping("/{id}")
    public Result<SetmealVOAdmin> getById(@PathVariable Long id) {
        SetmealVOAdmin setmealVO = setmealService.getById(id);
        return Result.success(setmealVO);
    }

    /**
     * 新增套餐
     */
    @PostMapping
    public Result<Void> save(
            @RequestParam(value = "image", required = false) MultipartFile image, // 1. 专门用来接收图片文件
            @RequestParam("name") String name,          // 2. 接收普通表单字段
            @RequestParam("categoryId") Long categoryId,
            @RequestParam("price") BigDecimal price,
            @RequestParam("description") String description,
            @RequestParam("setmealDishes") String setmealDishesJson
            ) {
        List<SetmealDishAdmin> setmealDishes = JSON.parseArray(setmealDishesJson, SetmealDishAdmin.class);
        log.info("管理端的新增套餐参数：{}", setmealDishes);
        SetmealDTO setmealDTO = new SetmealDTO();
        setmealDTO.setName(name);
        setmealDTO.setCategoryId(categoryId);
        setmealDTO.setPrice(price);
        setmealDTO.setDescription(description);
        setmealDTO.setImageFile(image);
        setmealDTO.setSetmealDishes(setmealDishes);
        setmealService.save(setmealDTO);
        return Result.success();
    }

    /**
     * 修改套餐
     */
    @PutMapping
    public Result<Void> update(
//            @RequestBody SetmealDTO setmealDTO
            @RequestParam(value = "image", required = false) MultipartFile image, // 1. 专门用来接收图片文件
            @RequestParam("name") String name,          // 2. 接收普通表单字段
            @RequestParam("categoryId") Long categoryId,
            @RequestParam("price") BigDecimal price,
            @RequestParam("description") String description,
            @RequestParam("setmealDishes") String setmealDishesJson,
            @RequestParam("id") Long id
    ) {
        List<SetmealDishAdmin> setmealDishes = JSON.parseArray(setmealDishesJson, SetmealDishAdmin.class);
        log.info("管理端的修改套餐参数：{}", setmealDishes);
        SetmealDTO setmealDTO = new SetmealDTO();
        setmealDTO.setName(name);
        setmealDTO.setCategoryId(categoryId);
        setmealDTO.setPrice(price);
        setmealDTO.setDescription(description);
        setmealDTO.setImageFile(image);
        setmealDTO.setSetmealDishes(setmealDishes);
        setmealDTO.setId(id);

        setmealService.update(setmealDTO);
        return Result.success();
    }

    /**
     * 套餐起售/停售
     */
    @PostMapping("/status/{status}")
    public Result<Void> status(@PathVariable Integer status, Long id) {
        setmealService.startOrStop(id, status);
        return Result.success();
    }

    /**
     * 批量删除套餐
     */
    @DeleteMapping
    public Result<Void> delete(@RequestParam List<Long> ids) {
        setmealService.deleteBatch(ids);
        return Result.success();
    }
}