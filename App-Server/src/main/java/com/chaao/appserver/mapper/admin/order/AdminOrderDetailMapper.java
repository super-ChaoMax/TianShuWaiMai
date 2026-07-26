package com.chaao.appserver.mapper.admin.order;


import entity.wx.OrderDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

/**
 * 订单明细Mapper
 */
@Mapper
public interface AdminOrderDetailMapper {

    /**
     * 根据订单ID查询所有明细
     */
    @Select("select * from order_detail where order_id = #{orderId} and deleted = 0")
    List<OrderDetail> getByOrderId(@Param("orderId") Long orderId);
}