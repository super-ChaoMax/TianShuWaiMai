package entity.admin.setmeal;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SetmealDishAdmin {
    private Long id;
    private Long setmealId;
    private Long dishId;
    private Integer copies;
    private LocalDateTime createTime;
    private Integer deleted;
}