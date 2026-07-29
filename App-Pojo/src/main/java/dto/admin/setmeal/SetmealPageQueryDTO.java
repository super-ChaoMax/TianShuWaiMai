package dto.admin.setmeal;

import lombok.Data;

@Data
public class SetmealPageQueryDTO {
    private String name;
    private Long categoryId;
    private Integer status=1;
    private Integer page=1;
    private Integer pageSize=10;
}