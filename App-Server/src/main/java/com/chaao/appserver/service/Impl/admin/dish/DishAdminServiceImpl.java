package com.chaao.appserver.service.Impl.admin.dish;

import com.alibaba.fastjson2.JSON;
import com.chaao.appserver.mapper.admin.dish.DishAdminMapper;
import com.chaao.appserver.service.DishAdminService;
import com.chaao.appserver.util.DishRedisUtil;
import com.chaao.appserver.util.UploadFile;
import com.yourcompany.common.util.XueHuaiID;
import dto.admin.dish.DishPageQueryDTO;
import entity.admin.dish.AdminDish;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import vo.PageResult;
import vo.admin.dish.AdminDishVO;
import vo.wx.DishVO;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DishAdminServiceImpl implements DishAdminService {

    private final DishAdminMapper dishAdminMapper;


    @Autowired
     private UploadFile uploadfile;

    //编程事务
    @Autowired
    private TransactionTemplate transactionTemplate; // 编程事务

    //引入封装好的redis
    @Autowired
    private DishRedisUtil dishRedisUtil;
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
//    @Transactional
    public void save(AdminDishVO dishVO) {
        log.info("新增菜品：{}", dishVO);

        // 有新图片才执行上传，覆盖vo.image
        String imageUrl=null;

        if(dishVO.getGetImage() != null && !dishVO.getGetImage().isEmpty()){
            // 1. 先执行非事务操作（OSS上传）
            // 如果这里报错，直接抛出异常，代码不会往下走，数据库绝对安全
            try {
                imageUrl = uploadfile.uploadFileOSS("dish/images/",dishVO.getGetImage());
            } catch (Exception e) {
                log.error("OSS上传失败，终止菜品保存", e);
                throw new RuntimeException("图片上传失败，请重试"); // 阻断后续流程
            }
        }else{
            imageUrl = "https://tianshuwaimai.oss-cn-beijing.aliyuncs.com/dish/images/2026/0727/1eac4d29-2749-4b8f-9e1f-cb8db3c20429_微信图片_20250524220804.jpg";
        }



        //        必须开启事务保存原子性
        String finalImageUrl = imageUrl;
        transactionTemplate.execute(status -> {
            try {
                AdminDish dish = new AdminDish();
                dish.setId(XueHuaiID.generateUserId());
                dish.setName(dishVO.getName());
                dish.setCategoryId(dishVO.getCategoryId());
                dish.setPrice(dishVO.getPrice());


                //这里等待处理吧他存入oss后获取地址然后放入img
                dish.setImage(finalImageUrl);


                dish.setDescription(dishVO.getDescription());
                dish.setStatus(1); // 默认上架
                // flavors → JSON
                dish.setFlavorJson(JSON.toJSONString(dishVO.getFlavors()));
                dish.setCreateTime(LocalDateTime.now());
                dish.setUpdateTime(LocalDateTime.now());
                dish.setVersion(1L);
                dish.setDeleted(0);
                dishAdminMapper.insert(dish);


                // 同步存入Redis
                DishVO vo = new  DishVO();
                vo.setId(dish.getId());
                vo.setName(dish.getName());
                vo.setCategoryId(dish.getCategoryId());
                vo.setPrice( dish.getPrice().doubleValue());
                vo.setImage(dish.getImage());
                vo.setDescription(dish.getDescription());
                vo.setStatus(dish.getStatus());
                List<DishVO.Flavor> flavorList = JSON.parseArray(dishVO.getFlavorsjsonzhongzhuan(), DishVO.Flavor.class);
                vo.setFlavors(flavorList);
                log.info("DishAdminController层菜品同步存入Redis数据{}",vo);
                dishRedisUtil.setDish(vo);

                return true;

            } catch (Exception e) {
                log.error("添加菜品失败", e);
                status.setRollbackOnly();   // 设置回滚
                return false;   // 返回false，表示添加失败
            }


        });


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
    public void update(AdminDishVO dishVO) {

        log.info("修改菜品：{}", dishVO);
        // 有新图片才执行上传，覆盖vo.image
        String imageUrl=null;

        if(dishVO.getGetImage() != null && !dishVO.getGetImage().isEmpty()){

            try {
                imageUrl = uploadfile.uploadFileOSS("dish/images/",dishVO.getGetImage());
            } catch (Exception e) {
                log.error("OSS上传失败，终止菜品保存", e);
                throw new RuntimeException("图片上传失败，请重试"); // 阻断后续流程
            }
        }



        //        必须开启事务保存原子性
        String finalImageUrl = imageUrl;
        transactionTemplate.execute(status -> {
            try {

                AdminDish dish = dishAdminMapper.getById(dishVO.getId());
                if (dish == null) throw new RuntimeException("菜品不存在");
                dish.setName(dishVO.getName());
                dish.setCategoryId(dishVO.getCategoryId());
                dish.setPrice(dishVO.getPrice());

                dish.setImage(finalImageUrl);

                dish.setDescription(dishVO.getDescription());
                dish.setStatus(dishVO.getStatus());
                // flavors → JSON
                dish.setFlavorJson(JSON.toJSONString(dishVO.getFlavors()));
                dish.setUpdateTime(LocalDateTime.now());
                dishAdminMapper.update(dish);

                return true;

            } catch (Exception e) {
                log.error("添加菜品失败", e);
                status.setRollbackOnly();   // 设置回滚
                return false;   // 返回false，表示添加失败
            }
        });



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

    @Override
    public List<AdminDish> selectBatchIds(List<Long> ids) {
        return dishAdminMapper.selectBatchIds(ids);
    }
}