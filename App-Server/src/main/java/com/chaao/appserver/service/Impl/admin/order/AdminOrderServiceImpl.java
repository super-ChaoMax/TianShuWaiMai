package com.chaao.appserver.service.Impl.admin.order;



import com.chaao.appserver.mapper.admin.order.AdminOrderDetailMapper;
import com.chaao.appserver.mapper.admin.order.AdminOrdersMapper;
import com.chaao.appserver.service.AdminOrderService;

import dto.admin.order.AdminOrderPageQueryDTO;
import entity.wx.OrderDetail;
import entity.wx.Orders;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import vo.admin.AdminOrderDetailVO;
import vo.admin.AdminOrderStatisticsVO;
import vo.admin.AdminOrderVO;
import vo.admin.order.AdminPageResult;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 订单业务实现层
 * 状态枚举对照：
 * 1待付款 2待接单 3已接单 4派送中 5已完成 6已取消
 */
@Slf4j
@Service
public class AdminOrderServiceImpl implements AdminOrderService {

    @Autowired
    private AdminOrdersMapper adminOrdersMapper;

    @Autowired
    private AdminOrderDetailMapper orderDetailMapper;

    /**
     * 分页查询订单
     */
    @Override
    public AdminPageResult pageQuery(AdminOrderPageQueryDTO dto) {
        int page = dto.getPage();
        int pageSize = dto.getPageSize();
        int start = (page - 1) * pageSize;
        // 查询数据
        List<Orders> ordersList = adminOrdersMapper.pageQuery(dto, start, pageSize);
        log.info("分页查询订单，结果：{}", ordersList);
        // 统计总数
        Integer total = adminOrdersMapper.countQuery(dto);
        // PO转VO
        List<AdminOrderVO> voList = ordersList.stream().map(this::convertToVO).collect(Collectors.toList());
        return new AdminPageResult(total, voList);
    }

    /**
     * 查询订单详情
     */
    @Override
    public AdminOrderVO getOrderDetail(Long id) {
        Orders orders = adminOrdersMapper.getById(id);
        if(orders == null){
            return null;
        }
        AdminOrderVO orderVO = convertToVO(orders);
        // 查询明细
        List<OrderDetail> detailList = orderDetailMapper.getByOrderId(id);
        List<AdminOrderDetailVO> detailVOList = detailList.stream().map(detail -> {
            AdminOrderDetailVO vo = new AdminOrderDetailVO();
            vo.setName(detail.getName());
            vo.setImage(detail.getImage());
            vo.setDishId(detail.getDishId());
            vo.setSetmealId(detail.getSetmealId());
            vo.setNumber(detail.getNumber());
            // 元转分
            vo.setAmount(detail.getAmount().multiply(new BigDecimal(100)).intValue());
            vo.setDishFlavor("");
            return vo;
        }).collect(Collectors.toList());
        orderVO.setOrderDetailList(detailVOList);
        return orderVO;
    }

    /**
     * 商家接单 -> 状态改为3已接单
     */
    @Override
    public void confirmOrder(Long id) {
        adminOrdersMapper.updateStatus(id,3);
    }

    /**
     * 商家拒单 -> 状态6已取消
     */
    @Override
    public void rejectOrder(Long id, String reason) {
        adminOrdersMapper.cancelOrder(id,reason);
    }

    /**
     * 用户取消订单
     */
    @Override
    public void userCancelOrder(Long id, String reason) {
        adminOrdersMapper.cancelOrder(id,reason);
    }

    /**
     * 订单派送 -> 状态4派送中
     */
    @Override
    public void deliveryOrder(Long id) {
        adminOrdersMapper.updateStatus(id,7);
    }

    /**
     * 完成订单 -> 状态5已完成
     */
    @Override
    public void completeOrder(Long id) {
        adminOrdersMapper.updateStatus(id,4);
    }

    /**
     * 订单统计
     */
    @Override
    public AdminOrderStatisticsVO getStatistics() {
        AdminOrderStatisticsVO vo = new AdminOrderStatisticsVO();
        vo.setAllOrders(adminOrdersMapper.countAll());
        vo.setAcceptedOrders(adminOrdersMapper.countByStatus(3));
        vo.setWaitingOrders(adminOrdersMapper.countByStatus(2));
        vo.setDeliveredOrders(adminOrdersMapper.countByStatus(7));
        vo.setCompletedOrders(adminOrdersMapper.countByStatus(4));
        vo.setCancelledOrders(adminOrdersMapper.countByStatus(5));
        vo.setRefundOrders(adminOrdersMapper.countByStatus(6));
        vo.setPendingOrders(adminOrdersMapper.countByStatus(1));
        return vo;
    }

    /**
     * 订单PO转VO通用方法
     */
    private AdminOrderVO convertToVO(Orders orders){
        AdminOrderVO vo = new AdminOrderVO();
        vo.setId(orders.getId());
        vo.setNumber(orders.getNumber());
        vo.setUserId(orders.getUserId());
        vo.setOrderType(1); // 固定外卖
        vo.setStatus(orders.getStatus());
        // 金额 元 -> 分
        vo.setAmount(orders.getAmount().multiply(new BigDecimal(100)).intValue());
        vo.setPayMethod(orders.getPayMethod());
        // 支付状态判断
        if(orders.getCheckoutTime() == null){
            vo.setPayStatus(0);
        }else if(orders.getStatus() == 6){
            vo.setPayStatus(2);
        }else {
            vo.setPayStatus(1);
        }
        vo.setAddressBookId(orders.getAddressBookId());
        vo.setConsignee(orders.getConsignee());
        vo.setPhone(orders.getPhone());
        vo.setAddress(orders.getAddress());
        vo.setRemark(orders.getRemark());
        vo.setOrderTime(orders.getOrderTime());
        vo.setCheckoutTime(orders.getCheckoutTime());
        vo.setDeliveryTime(orders.getDeliveryTime());
        vo.setCancelTime(orders.getCancelTime());
        vo.setTablewareNumber(orders.getTablewareNumber());
        vo.setTablewareStatus(orders.getTablewareStatus());
        vo.setDeliveryStatus(orders.getStatus()>=4?1:0);
        vo.setPackAmount(200); // 打包费固定模拟
        return vo;
    }
}