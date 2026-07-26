package dto.admin.dish;

import lombok.Data;

/**
 * 菜品分页查询DTO
 */
@Data
public class DishPageQueryDTO {
    // 页码
    private int page = 1;
    // 每页条数
    private int pageSize = 10;
    // 菜品名称（模糊）
    private String name;
    // 分类ID
    private Long categoryId;
    // 状态
    private Integer status;
}