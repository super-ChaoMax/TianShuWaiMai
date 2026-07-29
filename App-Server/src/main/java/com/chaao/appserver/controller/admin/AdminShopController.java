package com.chaao.appserver.controller.admin;

import com.chaao.appserver.websocket.wx.ShopStatusWebSocketEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;
import vo.Result;

@RestController
    @RequestMapping("/admin/shop")
@Slf4j
public class AdminShopController {

    public static final String SHOP_KEY="SHOP_STATUS";


    @Autowired
    private RedisTemplate<String, Object> redisConfig;




    /**
     * 设置营业状态
     * @param status
     * @return
     */
    @PutMapping("/{status}")
    public Result  setStatus(@PathVariable Integer status){
        log.info("设置营业状态：{}",status==1?"营业中" : "打烊中");
        redisConfig.opsForValue().set(SHOP_KEY,status);
        // 2.【关键】推送给所有小程序前端实时更新
        // 店铺ID：类似于店铺A、B、C、D，这里用1L代替
        ShopStatusWebSocketEndpoint.sendShopStatusMsg(1, status);
        return Result.success();

    }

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
