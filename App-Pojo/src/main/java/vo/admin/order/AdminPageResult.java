package vo.admin.order;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/**
 * 分页统一返回类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminPageResult {
    private Integer total;
    private List records;
}