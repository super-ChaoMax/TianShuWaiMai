package dto.admin.setmeal;

import entity.admin.setmeal.SetmealDishAdmin;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@Data
public class SetmealDTO {
    //（新增 / 编辑套餐接收参数）
    private Long id;
    private String name;
    private Long categoryId;
    private BigDecimal price;
    private String image;
    private String description;
    private MultipartFile imageFile;
    private List<SetmealDishAdmin> setmealDishes;
}