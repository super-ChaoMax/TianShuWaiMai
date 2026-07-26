package com.chaao.appserver.service;


import dto.admin.order.AdminOrderPageQueryDTO;
import vo.admin.AdminOrderStatisticsVO;
import vo.admin.AdminOrderVO;
import vo.admin.order.AdminPageResult;



public interface AdminOrderService {

    /**
     * 订单分页查询
     */
    AdminPageResult pageQuery(AdminOrderPageQueryDTO dto);

    /**
     * 根据ID查询订单详情
     */
    AdminOrderVO getOrderDetail(Long id);

    /**
     * 商家接单
     */
    void confirmOrder(Long id);

    /**
     * 商家拒单
     */
    void rejectOrder(Long id, String reason);

    /**
     * 用户取消订单
     */
    void userCancelOrder(Long id, String reason);

    /**
     * 订单派送
     */
    void deliveryOrder(Long id);

    /**
     * 完成订单
     */
    void completeOrder(Long id);

    /**
     * 订单数据统计
     */
    AdminOrderStatisticsVO getStatistics();
}