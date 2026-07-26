package dto.admin.order;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 订单分页查询条件
 */
@Data
public class AdminOrderPageQueryDTO {
    private Integer page;
    private Integer pageSize;
    private String number;
    private String phone;
    private Integer status;
    private LocalDateTime beginTime;
    private LocalDateTime endTime;
}