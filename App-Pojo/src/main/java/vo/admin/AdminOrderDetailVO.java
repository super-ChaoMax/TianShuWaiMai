package vo.admin;

import lombok.Data;

//（适配 Mock 数据格式）
@Data
public class AdminOrderDetailVO {
    private String name;
    private String image;
    private Long dishId;
    private Long setmealId;
    private String dishFlavor;
    private Integer number;
    private Integer amount; // 单位分
}