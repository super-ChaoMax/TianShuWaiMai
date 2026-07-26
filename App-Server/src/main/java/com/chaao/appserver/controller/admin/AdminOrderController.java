package com.chaao.appserver.controller.admin;



import com.chaao.appserver.service.Impl.OrderStatusLogServiceImpl;
import com.chaao.appserver.service.Impl.admin.order.AdminOrderServiceImpl;
import com.chaao.appserver.service.SpringSecurity.LoginUser;
import com.chaao.appserver.util.SecurityUtils;
import dto.admin.order.AdminOrderPageQueryDTO;
import entity.wx.WxUser;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


import vo.admin.AdminOrderStatisticsVO;
import vo.admin.AdminOrderVO;
import vo.admin.order.AdminPageResult;
import vo.admin.order.R;


/**
 * 订单管理控制器
 * 对接前端所有订单相关接口
 */
@Slf4j
@RestController
@RequestMapping("/admin/order")
public class AdminOrderController {

    @Resource
    private AdminOrderServiceImpl orderService;

    @Autowired
    private OrderStatusLogServiceImpl orderStatusLogService;

    /**
     * 订单分页列表查询
     */
    @GetMapping("/page")
    public R<AdminPageResult> page(AdminOrderPageQueryDTO dto){
        log.info("分页查询订单列表"+dto);
        AdminPageResult pageResult = orderService.pageQuery(dto);
        return R.success(pageResult);
    }

    /**
     * 根据ID查询订单详情
     */
    @GetMapping("/detail/{id}")
    public R<AdminOrderVO> getDetail(@PathVariable Long id){
        AdminOrderVO orderVO = orderService.getOrderDetail(id);
        return R.success(orderVO);
    }

    /**
     * 商家接单
     */
    @PutMapping("/confirm/{id}")
    public R<String> confirm(@PathVariable Long id){
        log.info("商家接单"+id);
        LoginUser loginUser = SecurityUtils.getCurrentUser();
        if (loginUser != null && loginUser.isAdmin()) {
            log.info("商家接单，商家ID为：{}", loginUser.getSysUser().getId());

            //接单成功，写入订单状态流水
            orderService.confirmOrder(id);

            //写入订单状态流水
            orderStatusLogService.saveStatusLog(
                    id,
                    2,
                    3,
                    2,
                    loginUser.getSysUser().getId(),
                    "商家进行了接单"
            );



            return R.success("接单成功");
        }
        return R.error("非管理员无法接单");


    }

    /**
     * 商家拒单
     */
    @PutMapping("/reject/{id}")
    public R<String> reject(@PathVariable Long id,@RequestParam String rejectionReason){
        log.info("商家拒单"+id);
        LoginUser loginUser = SecurityUtils.getCurrentUser();
        if (loginUser != null && loginUser.isAdmin()) {
            log.info("商家拒单，商家ID为：{}", loginUser.getSysUser().getId());
            orderService.rejectOrder(id,rejectionReason);

            orderStatusLogService.saveStatusLog(
                    id,
                    2,
                    4,
                    2,
                    loginUser.getSysUser().getId(),
                    "商家进行了拒单"
            );
            return R.success("拒单成功");
        }
        return R.error("非管理员无法拒单");
    }

    /**
     * 用户取消订单
     */
    @PutMapping("/cancel/{id}")
    public R<String> cancel(@PathVariable Long id){
        log.info("用户取消订单"+id );
        LoginUser loginUser = SecurityUtils.getCurrentUser();
        if (loginUser != null && loginUser.isWxUser()) {
            log.info("用户取消订单，用户ID为：{}", loginUser.getWxUser().getId());
            orderService.userCancelOrder(id,"默认：用户主动取消订单");
            orderStatusLogService.saveStatusLog(
                    id,
                    2,
                    4,
                    2,
                    loginUser.getWxUser().getId(),
                    "用户进行了取消"
            );
            return R.success("取消成功");
        }
        return R.error("非用户无法取消订单");
    }

    /**
     * 订单派送
     */
    @PutMapping("/delivery/{id}")
    public R<String> delivery(@PathVariable Long id){
        log.info("订单派送"+id);
        LoginUser loginUser = SecurityUtils.getCurrentUser();
        if (loginUser != null && loginUser.isAdmin()) {
            log.info("订单派送，商家ID为：{}", loginUser.getSysUser().getId());
            orderService.deliveryOrder(id);
            orderStatusLogService.saveStatusLog(
                    id,
                    2,
                    5,
                    2,
                    loginUser.getSysUser().getId(),
                    "商家进行了派送"
            );
            return R.success("派送成功");
        }
        return R.error("非管理员无法派送订单");
    }

    /**
     * 完成订单
     */
    @PutMapping("/complete/{id}")
    public R<String> complete(@PathVariable Long id){
        orderService.completeOrder(id);
        return R.success("订单已完成");
    }

    /**
     * 订单数据统计
     */
    @GetMapping("/statistics")
    public R<AdminOrderStatisticsVO> statistics(){
        AdminOrderStatisticsVO statistics = orderService.getStatistics();
        return R.success(statistics);
    }
}