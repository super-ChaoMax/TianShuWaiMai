package com.chaao.appserver.mapper.admin.order;

import dto.admin.order.AdminOrderPageQueryDTO;
import entity.wx.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface AdminOrdersMapper {
    List<Orders> pageQuery(@Param("query") AdminOrderPageQueryDTO query,
                           @Param("start") Integer start,
                           @Param("pageSize") Integer pageSize);

    Integer countQuery(@Param("query") AdminOrderPageQueryDTO query);

    Orders getById(@Param("id") Long id);

    void updateStatus(@Param("id") Long id, @Param("status") Integer status);

    void cancelOrder(@Param("id")Long id,@Param("cancelReason")String cancelReason);

    Integer countByStatus(@Param("status") Integer status);

    //查询全部订单
    Integer countAll();
}