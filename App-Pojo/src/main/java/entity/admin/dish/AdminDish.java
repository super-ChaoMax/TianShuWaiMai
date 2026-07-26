package entity.admin.dish;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import vo.admin.dish.AdminDishVO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 菜品实体类，对应数据库 dish 表
 */
@Data
public class AdminDish {

    /**
     * 雪花全局主键，单品菜品唯一标识
     */
    private Long id;

    /**
     * 菜品名称
     */
    private String name;

    /**
     * 所属分类ID
     */
    private Long categoryId;

    /**
     * 菜品销售单价（元）
     */
    private BigDecimal price;

    /**
     * 菜品封面图OSS完整URL
     */
    private String image;

    /**
     * 菜品详情介绍
     */
    private String description;

    /**
     * 上下架状态：0下架，1上架
     */
    private Integer status;

    /**
     * 规格口味JSON数组
     */
    private String flavorJson;

//    private List<Flavor> flavorJson;
//    // 内部类，对应口味规格结构
//    @Data
//    public static class Flavor {
//        private String name; // 规格名，如"辣度"
//        private List<String> values; // 选项，如["微辣", "中辣"]
//    }

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /**
     * 乐观锁版本号
     */
    private Long version;

    /**
     * 逻辑删除：0未删，1已删
     */
    private Integer deleted;
}