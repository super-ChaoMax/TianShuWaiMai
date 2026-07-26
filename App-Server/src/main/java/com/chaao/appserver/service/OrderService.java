package com.chaao.appserver.service;


import dto.wx.OrderPageQueryDTO;
import dto.wx.OrderSubmitDTO;
import vo.PageResult;
import vo.wx.OrderUserVO;
import vo.wx.OrderVO;

import java.time.LocalDateTime;

public interface OrderService {

    //submitOrder（提交订单）
    OrderVO submitOrder(OrderSubmitDTO orderSubmitDTO);


    //修改订单状态
    void updateStatus(Long orderId, Integer status);

    //修改订单支付时间
    void updatePayCheckoutIime(Long orderId, LocalDateTime payCheckoutTime);

    /**
     * 用户分页查询历史订单
     */
    PageResult<OrderUserVO> pageList(Long userId, OrderPageQueryDTO dto);


    //根据id查订单详细


}
