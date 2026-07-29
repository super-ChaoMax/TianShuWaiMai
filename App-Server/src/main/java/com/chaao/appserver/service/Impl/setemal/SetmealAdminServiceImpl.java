package com.chaao.appserver.service.Impl.setemal;


import com.alibaba.fastjson2.JSON;
import com.chaao.appserver.mapper.admin.setemal.SetmealAdminMapper;
import com.chaao.appserver.mapper.admin.setemal.SetmealDishAdminMapper;
import com.chaao.appserver.mapper.wx.SetmealMapper;
import com.chaao.appserver.service.SetmealAdminService;
import com.chaao.appserver.util.UploadFile;
import com.yourcompany.common.util.XueHuaiID;
import dto.admin.setmeal.SetmealDTO;
import dto.admin.setmeal.SetmealPageQueryDTO;
import entity.admin.dish.AdminDish;
import entity.admin.setmeal.SetmealAdmin;
import entity.admin.setmeal.SetmealDishAdmin;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import vo.PageResult;
import vo.admin.setemal.SetmealDishVOAdmin;
import vo.admin.setemal.SetmealVOAdmin;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import vo.wx.DishVO;
import vo.wx.SetemalDishVO;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SetmealAdminServiceImpl implements SetmealAdminService {

    private final SetmealAdminMapper setmealAdminMapper;
    private final SetmealDishAdminMapper setmealDishMapper;

    //借助之前的
    @Autowired
    private SetmealMapper setmealMapper;

    @Autowired
    private UploadFile uploadfile;

    //编程事务
    @Autowired
    private TransactionTemplate transactionTemplate; // 编程事务

    @Override
    public PageResult<SetmealVOAdmin> pageQuery(SetmealPageQueryDTO dto) {
        PageHelper.startPage(dto.getPage(), dto.getPageSize());
        Page<SetmealVOAdmin> page = (Page<SetmealVOAdmin>) setmealAdminMapper.pageQuery(dto);
        log.info("--------查出来的page{}", page);
        PageResult<SetmealVOAdmin> pageResult = new PageResult<>(page.getTotal(), page.getResult());
        return pageResult;
    }

    @Override
    public SetmealVOAdmin getById(Long id) {
        SetmealVOAdmin vo = setmealAdminMapper.getById(id);
        log.info("--------查出来的vo{}", vo);
//        List<SetemalDishVO> dishLista = setmealMapper.getSetmealDishById(id);
//        log.info("--------wx查出来的dishList{}", dishLista);
        if (vo != null) {
            List<SetmealDishVOAdmin> dishList = setmealDishMapper.getDishVOBySetmealId(id);
//            log.info("--------查出来的dishList{}", dishList);
            vo.setSetmealDishes(dishList);
        }
        return vo;
    }

    @Override
    @Transactional
    public void save(SetmealDTO dto) {
        log.info("新增套餐：{}", dto);

        // 有新图片才执行上传，覆盖vo.image
        String imageUrl=null;
        if(dto.getImageFile() != null && !dto.getImageFile().isEmpty()){
            // 1. 先执行非事务操作（OSS上传）
            // 如果这里报错，直接抛出异常，代码不会往下走，数据库绝对安全
            try {
                imageUrl = uploadfile.uploadFileOSS("setmeal/images/", dto.getImageFile());
            } catch (Exception e) {
                log.error("OSS上传失败，终止套餐保存", e);
                throw new RuntimeException("套餐图片上传失败，请重试"); // 阻断后续流程
            }
        }else{
            imageUrl = "https://tianshuwaimai.oss-cn-beijing.aliyuncs.com/dish/images/2026/0727/1eac4d29-2749-4b8f-9e1f-cb8db3c20429_微信图片_20250524220804.jpg";
        }

        //        必须开启事务保存原子性
        String finalImageUrl = imageUrl;
        transactionTemplate.execute(status -> {
            try {



                // 新增套餐主表
                SetmealAdmin setmeal = new SetmealAdmin();
                setmeal.setName(dto.getName());
                setmeal.setCategoryId(dto.getCategoryId());
                setmeal.setPrice(dto.getPrice());
                setmeal.setImage(finalImageUrl);
                setmeal.setDescription(dto.getDescription());
                setmeal.setStatus(1);
                setmeal.setId(XueHuaiID.generateUserId());
                setmealAdminMapper.insert(setmeal);

                Long setmealId = setmeal.getId();
                List<SetmealDishAdmin> dishList = dto.getSetmealDishes();
                if (dishList != null && !dishList.isEmpty()) {
                    dishList.forEach(item -> {
                        item.setSetmealId(setmealId);
                        item.setId(XueHuaiID.generateUserId());
                    });
                    setmealDishMapper.insertBatch(dishList);
                }


                return true;

            } catch (Exception e) {
                log.error("添加套餐失败", e);
                status.setRollbackOnly();   // 设置回滚
                return false;   // 返回false，表示添加失败
            }

        });



    }

    @Override
    @Transactional
    public void update(SetmealDTO dto) {

        log.info("修改套餐：{}", dto);
        // 有新图片才执行上传，覆盖vo.image
        String imageUrl=null;

        if(dto.getImageFile() != null && !dto.getImageFile().isEmpty()){

            try {
                imageUrl = uploadfile.uploadFileOSS("setmeal/images/",dto.getImageFile());
            } catch (Exception e) {
                log.error("OSS上传失败，终止套餐保存", e);
                throw new RuntimeException("图片上传失败，请重试"); // 阻断后续流程
            }
        }else{
            imageUrl = "https://tianshuwaimai.oss-cn-beijing.aliyuncs.com/dish/images/2026/0727/1eac4d29-2749-4b8f-9e1f-cb8db3c20429_微信图片_20250524220804.jpg";
        }



        //        必须开启事务保存原子性
        String finalImageUrl = imageUrl;
        transactionTemplate.execute(status -> {
            try {



                // 查询原始套餐，携带version乐观锁
                SetmealVOAdmin origin = setmealAdminMapper.getById(dto.getId());
                if (origin == null) {
                    throw new RuntimeException("套餐不存在");
                }
                SetmealAdmin setmeal = new SetmealAdmin();
                setmeal.setId(dto.getId());
                setmeal.setName(dto.getName());
                setmeal.setCategoryId(dto.getCategoryId());
                setmeal.setPrice(dto.getPrice());
                setmeal.setImage(finalImageUrl);
                setmeal.setDescription(dto.getDescription());
                setmeal.setVersion(origin.getVersion());
                setmeal.setStatus(1);

                int affect = setmealAdminMapper.update(setmeal);
                if (affect <= 0) {
                    throw new RuntimeException("数据已被他人修改，请刷新页面重试");
                }

                // 逻辑删除旧套餐菜品
                setmealDishMapper.deleteBySetmealId(dto.getId());
                // 新增新套餐菜品
                List<SetmealDishAdmin> dishList = dto.getSetmealDishes();
                if (dishList != null && !dishList.isEmpty()) {
                    dishList.forEach(item -> {
                        item.setSetmealId(dto.getId());
                        item.setId(XueHuaiID.generateUserId());
                    });
                    setmealDishMapper.insertBatch(dishList);
                }


                return true;

            } catch (Exception e) {
                log.error("添加套餐失败", e);
                status.setRollbackOnly();   // 设置回滚
                return false;   // 返回false，表示添加失败
            }

        });




    }

    @Override
    public void startOrStop(Long id, Integer status) {
        SetmealVOAdmin origin = setmealAdminMapper.getById(id);
        if (origin == null) {
            throw new RuntimeException("套餐不存在");
        }
        SetmealAdmin setmeal = new SetmealAdmin();
        setmeal.setId(id);
        setmeal.setStatus(status);
        setmeal.setVersion(origin.getVersion());
        int affect = setmealAdminMapper.update(setmeal);
        if (affect <= 0) {
            throw new RuntimeException("数据已被他人修改，请刷新页面重试");
        }
    }

    @Override
    @Transactional
    public void deleteBatch(List<Long> ids) {
        // 逻辑删除套餐主表
        setmealAdminMapper.deleteBatch(ids);
        // 逻辑删除套餐关联菜品
        for (Long sid : ids) {
            setmealDishMapper.deleteBySetmealId(sid);
        }
    }
}