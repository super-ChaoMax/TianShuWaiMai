package com.chaao.appserver.controller.admin;

import com.alibaba.fastjson2.JSON;
import com.chaao.appserver.service.DishAdminService;
import com.chaao.appserver.util.DishRedisUtil;
import dto.admin.dish.DishPageQueryDTO;
import entity.admin.dish.AdminDish;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vo.PageResult;
import vo.Result;
import vo.admin.dish.AdminDishVO;
import vo.wx.DishVO;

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

    //引入封装好的redis
    @Autowired
    private DishRedisUtil dishRedisUtil;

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
    public Result<Void> save( @RequestParam(value = "image", required = false) MultipartFile image, // 1. 专门用来接收图片文件
                              @RequestParam("name") String name,          // 2. 接收普通表单字段
                              @RequestParam("categoryId") Long categoryId,
                              @RequestParam("price") BigDecimal price,
                              @RequestParam("description") String description,
                              @RequestParam("categoryName") String categoryName,
                              @RequestParam("flavors") String flavorsJson
    ) {
        List<AdminDishVO.Flavor> flavorList = JSON.parseArray(flavorsJson, AdminDishVO.Flavor.class);

        log.info("管理端的菜品口味参数：{}", flavorList);
        // 3. 将接收到的参数封装到 VO 对象中
        AdminDishVO dishVO = new AdminDishVO();
        dishVO.setName(name);
        dishVO.setCategoryId(categoryId);
        dishVO.setPrice(price);
        dishVO.setDescription(description);
        dishVO.setCategoryName(categoryName);
        dishVO.setGetImage(image);
        dishVO.setFlavors(flavorList);
        dishVO.setFlavorsjsonzhongzhuan(flavorsJson);
        log.info( "菜品VO对象：{}", dishVO);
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
    public Result<Void> update(
            @RequestParam(value = "image", required = false) MultipartFile image, // 1. 专门用来接收图片文件
            @RequestParam("name") String name,          // 2. 接收普通表单字段
            @RequestParam("categoryId") Long categoryId,
            @RequestParam("price") BigDecimal price,
            @RequestParam("description") String description,
            @RequestParam("categoryName") String categoryName,
            @RequestParam(value ="flavors") String flavorsJson,
            @RequestParam("id") Long id
    ) {
        List<AdminDishVO.Flavor> flavorList = JSON.parseArray(flavorsJson, AdminDishVO.Flavor.class);
//        log.info("管理端的菜品口味参数：{}", flavorList);
        // 3. 将接收到的参数封装到 VO 对象中
        AdminDishVO dishVO = new AdminDishVO();
        dishVO.setName(name);
        dishVO.setCategoryId(categoryId);
        dishVO.setPrice(price);
        dishVO.setDescription(description);
        dishVO.setCategoryName(categoryName);
        dishVO.setId(id);

        dishVO.setGetImage(image);          //可能不改
        dishVO.setFlavors(flavorList);

        dishService.update(dishVO);

        //先删旧缓存 再存新缓存
        dishRedisUtil.deleteGoodsCache(dishVO.getId(),dishVO.getCategoryId());
        log.info("同步修改菜品——先删旧缓存");
        DishVO vo = new  DishVO();
        vo.setId(dishVO.getId());
        vo.setName(dishVO.getName());
        vo.setCategoryId(dishVO.getCategoryId());
        vo.setPrice(dishVO.getPrice().doubleValue());
        vo.setImage(dishVO.getImage());
        vo.setDescription(dishVO.getDescription());
        vo.setStatus(dishVO.getStatus());


        dishRedisUtil.setDish(vo);
        log.info("DishAdminController层同步修改菜品——再存新缓存");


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
        //【关键】先查询！删除动作执行前拿到数据
        List<AdminDish> dishList = dishService.selectBatchIds(ids);

        // 批量逻辑删除
        dishService.deleteBatch(ids);



        // 清理缓存
        for (AdminDish dish : dishList) {
            dishRedisUtil.deleteGoodsCache(dish.getId(), dish.getCategoryId());
        }

        log.info("同步删除菜品——删除缓存");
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