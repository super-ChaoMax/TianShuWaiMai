package vo.admin.setemal;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class SetmealDishVOAdmin {
    private Long setmealId;
    private Long dishId;
    private String name;
    private BigDecimal price;
    private Integer copies;
}