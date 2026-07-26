package vo.admin;

import lombok.Data;


@Data
public class AdminOrderStatisticsVO {

    private Integer allOrders;
//    statusCards[1].count = data.pendingOrders || 0   // 待付款
    private Integer pendingOrders;
    //      statusCards[2].count = data.waitingOrders || 0  // 待接单2
    private Integer waitingOrders;
    //      statusCards[3].count = data.acceptedOrders || 0 // 已接单3
    private Integer acceptedOrders;
    //      statusCards[4].count = data.deliveredOrders || 0 // 派送中7
    private Integer deliveredOrders;
    //      statusCards[5].count = data.completedOrders || 0 // 已完成4
    private Integer completedOrders;
    //      statusCards[6].count = data.cancelledOrders || 0 // 已取消5
    private Integer cancelledOrders;
    //      statusCards[7].count = data.refundOrders || 0    // 退款中6
    private Integer refundOrders;
//    private Integer acceptOrders;
//    private Integer waitingOrders; // 待接单
//    private Integer acceptedOrders; // 已接单
//    private Integer deliveredOrders; // 派送中
//    private Integer completedOrders; // 已完成
//    private Integer cancelledOrders; // 已取消
//    private Integer refundOrders; // 退款中
}