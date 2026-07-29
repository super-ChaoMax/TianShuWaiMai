package vo.admin.dish;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 菜品VO，返回前端
 */
@Data
public class AdminDishVO {
    private Long id;
    private String name;
    private Long categoryId;
    private String categoryName; // 分类名，关联查询
    private BigDecimal price;     // 元

    private String image;
    private MultipartFile getImage;
    private String description;
    private Integer status;
    private List<Flavor> flavors; // 前端格式
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    private String flavorsjsonzhongzhuan;

    // 内部类：口味
    @Data
    public static class Flavor {
        private Long dishId;
        private String name;
        private List<String> values; // 选项，如["微辣", "中辣"]
    }
}