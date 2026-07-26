package vo.admin;

import lombok.Data;
import vo.wx.OrderDetailVO;

import java.time.LocalDateTime;
import java.util.List;

//（适配 Mock 数据格式）
/**
 * 订单前端展示VO
 * 完全对齐前端Mock返回字段
 */
@Data
public class AdminOrderVO {
    private Long id;
    private String number;
    private Long userId;
    private Integer orderType; // 1外卖固定
    private Integer status;
    private Integer amount; // 转为分
    private Integer payMethod;
    private Integer payStatus; // 0未付 1已付 2退款
    private Long addressBookId;
    private String consignee;
    private String phone;
    private String address;
    private String remark;
    private LocalDateTime orderTime;
    private LocalDateTime checkoutTime;
    private LocalDateTime deliveryTime;
    private LocalDateTime cancelTime;
    private String cancelReason;
    private LocalDateTime estimatedDeliveryTime;
    private Integer deliveryStatus;
    private Integer packAmount;
    private Integer tablewareNumber;
    private Integer tablewareStatus;
    // 订单商品明细列表
    private List<AdminOrderDetailVO> orderDetailList;
}