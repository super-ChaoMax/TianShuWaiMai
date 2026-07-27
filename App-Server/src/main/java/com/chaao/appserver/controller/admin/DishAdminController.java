package com.chaao.appserver.controller.admin;

import com.chaao.appserver.service.DishAdminService;
import dto.admin.dish.DishPageQueryDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vo.PageResult;
import vo.Result;
import vo.admin.dish.AdminDishVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 菜品管理控制器
 */
@RestController
@RequestMapping("/DishAdmin/dish")
@RequiredArgsConstructor
@Slf4j
public class DishAdminController {

    private final DishAdminService dishService;
//    private final OssUtil ossUtil;

    /**
     * 分页查询
     */
    @GetMapping("/page")
    public Result<PageResult<AdminDishVO>> page(DishPageQueryDTO dto) {
        log.info("管理端的分页查询菜品列表参数"+ dto);
        PageResult<AdminDishVO> pageResult = dishService.pageQuery(dto);
        return Result.success(pageResult);
    }

    /**
     * 新增菜品
     */
    @PostMapping
    public Result<Void> save( @RequestParam("image") MultipartFile image, // 1. 专门用来接收图片文件
                              @RequestParam("name") String name,          // 2. 接收普通表单字段
                              @RequestParam("categoryId") Long categoryId,
                              @RequestParam("price") BigDecimal price,
                              @RequestParam("description") String description,
                              @RequestParam("categoryName") String categoryName) {

        // 3. 将接收到的参数封装到 VO 对象中
        AdminDishVO dishVO = new AdminDishVO();
        dishVO.setName(name);
        dishVO.setCategoryId(categoryId);
        dishVO.setPrice(price);
        dishVO.setDescription(description);
        dishVO.setCategoryName(categoryName);
        dishVO.setGetImage(image);
        log.info("管理端的新增菜品参数：{}", dishVO);
        dishService.save(dishVO);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/{id}")
    public Result<AdminDishVO> getById(@PathVariable Long id) {
        AdminDishVO dishVO = dishService.getById(id);
        return Result.success(dishVO);
    }

    /**
     * 修改菜品
     */
    @PutMapping
    public Result<Void> update(@RequestBody AdminDishVO dishVO) {
        dishService.update(dishVO);
        return Result.success();
    }

    /**
     * 起售/停售
     */
    @PostMapping("/status/{status}")
    public Result<Void> status(@PathVariable Integer status, @RequestParam Long id) {
        dishService.updateStatus(id, status);
        return Result.success();
    }

    /**
     * 批量删除
     */
    @DeleteMapping
    public Result<Void> delete(@RequestParam List<Long> ids) {
        log.info("批量删除菜品，ids：{}", ids);
        dishService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 根据分类ID查询菜品（用户端）
     */
    @GetMapping("/list")
    public Result<List<AdminDishVO>> list(@RequestParam Long categoryId) {
        List<AdminDishVO> list = dishService.listByCategoryId(categoryId);
        return Result.success(list);
    }


}