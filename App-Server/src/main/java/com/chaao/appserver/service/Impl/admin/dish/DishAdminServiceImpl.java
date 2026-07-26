package com.chaao.appserver.service.Impl.admin.dish;

import com.alibaba.fastjson2.JSON;
import com.chaao.appserver.mapper.admin.dish.DishAdminMapper;
import com.chaao.appserver.service.DishAdminService;
import com.yourcompany.common.util.XueHuaiID;
import dto.admin.dish.DishPageQueryDTO;
import entity.admin.dish.AdminDish;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vo.PageResult;
import vo.admin.dish.AdminDishVO;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DishAdminServiceImpl implements DishAdminService {

    private final DishAdminMapper dishAdminMapper;

    @Override
    public PageResult<AdminDishVO> pageQuery(DishPageQueryDTO dto) {
        // 1. 查总数（简单版直接 list.size，正式可用 count）
        List<AdminDishVO> list = dishAdminMapper.pageQuery(dto);
        log.info("查询结果：{}", list);
        // 2. 手动分页
        int start = (dto.getPage() - 1) * dto.getPageSize();
        int end = Math.min(start + dto.getPageSize(), list.size());
        List<AdminDishVO> records = list.subList(start, end);
        log.info("分页结果：{}", records);
        return new PageResult<>((long)list.size(), records);
    }

    @Override
    @Transactional
    public void save(AdminDishVO dishVO) {
        log.info("新增菜品：{}", dishVO);
        AdminDish dish = new AdminDish();
        dish.setId(XueHuaiID.generateUserId());
        dish.setName(dishVO.getName());
        dish.setCategoryId(dishVO.getCategoryId());
        dish.setPrice(dishVO.getPrice());
        dish.setImage(dishVO.getImage());
        dish.setDescription(dishVO.getDescription());
        dish.setStatus(1); // 默认上架
        // flavors → JSON
        dish.setFlavorJson(JSON.toJSONString(dishVO.getFlavors()));
        dish.setCreateTime(LocalDateTime.now());
        dish.setUpdateTime(LocalDateTime.now());
        dish.setVersion(1L);
        dish.setDeleted(0);
        dishAdminMapper.insert(dish);
    }

    @Override
    public AdminDishVO getById(Long id) {
        AdminDish dish = dishAdminMapper.getById(id);
        if (dish == null) return null;
        AdminDishVO vo = new AdminDishVO();
        vo.setId(dish.getId());
        vo.setName(dish.getName());
        vo.setCategoryId(dish.getCategoryId());
        vo.setPrice(dish.getPrice());
        vo.setImage(dish.getImage());
        vo.setDescription(dish.getDescription());
        vo.setStatus(dish.getStatus());
        vo.setCreateTime(dish.getCreateTime());
        vo.setUpdateTime(dish.getUpdateTime());
        // JSON → flavors
        vo.setFlavors(JSON.parseArray(dish.getFlavorJson(), AdminDishVO.Flavor.class));
        return vo;
    }

    @Override
    @Transactional
    public void update(AdminDishVO dishVO) {
        AdminDish dish = dishAdminMapper.getById(dishVO.getId());
        if (dish == null) throw new RuntimeException("菜品不存在");
        dish.setName(dishVO.getName());
        dish.setCategoryId(dishVO.getCategoryId());
        dish.setPrice(dishVO.getPrice());
        dish.setImage(dishVO.getImage());
        dish.setDescription(dishVO.getDescription());
        dish.setStatus(dishVO.getStatus());
        dish.setFlavorJson(JSON.toJSONString(dishVO.getFlavors()));
        dish.setUpdateTime(LocalDateTime.now());
        dishAdminMapper.update(dish);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        dishAdminMapper.updateStatus(id, status, LocalDateTime.now().toString());
    }

    @Override
    public void deleteBatch(List<Long> ids) {
        dishAdminMapper.deleteBatch(ids, LocalDateTime.now().toString());
    }

    @Override
    public List<AdminDishVO> listByCategoryId(Long categoryId) {
        return dishAdminMapper.listByCategoryId(categoryId);
    }
}