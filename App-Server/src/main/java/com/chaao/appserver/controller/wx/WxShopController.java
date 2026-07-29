package com.chaao.appserver.controller.wx;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;
import vo.Result;

import static com.chaao.appserver.controller.admin.AdminShopController.SHOP_KEY;

@RestController
@RequestMapping("/wx/shop")
@Slf4j
public class WxShopController {

    @Autowired
    private RedisTemplate<String, Object> redisConfig;


    /**
     * 获取营业状态
     * @return
     */
    @GetMapping("/status")
    public Result<Integer> getStatus(){
        Integer status = (Integer) redisConfig.opsForValue().get(SHOP_KEY);
        log.info("获取营业状态：{}",status==1?"营业中" : "打烊中");
        return Result.success(status);
    }


}
