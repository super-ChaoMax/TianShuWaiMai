package com.chaao.appserver.filter;


import com.alibaba.fastjson2.JSON;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import vo.Result;

import java.io.IOException;
import java.util.List;

import static com.chaao.appserver.controller.admin.AdminShopController.SHOP_KEY;

/**
 * 新建独立过滤器 ShopStatusFilter
 * 只匹配 /wx/ 开头接口，只拦截小程序，后台管理接口不生效 **
 * 好处：
 * 和 Jwt 过滤器解耦
 * 可以拦截匿名访问 /wx/dish/list 这类无需登录接口
 * 通过 URI 路径精准区分小程序端 /wx/**，不用依赖 token 里的 userType
 * 方便维护，开关营业校验只需要注释一行
 *
 * 【当前模式：黑名单模式】
 * 仅下面接口需要校验店铺营业状态：
 * 1. /wx/pay/ 下全部接口（/wx/pay/create /wx/pay/notify ...）
 * 2. /wx/order/submit 下单接口
 * 其余所有接口（/wx/商品、购物车、登录、店铺状态等）全部不校验营业状态，直接放行
 */
@Component
@Slf4j
public class ShopStatusFilter extends OncePerRequestFilter {

    @Autowired
    private RedisTemplate<String, Object> redisConfig;

    // 不需要校验的小程序白名单（保留，当前逻辑暂未使用，后续切换白名单模式直接启用）
    private final List<String> wxWhiteList = List.of(
            "/wx/login",
            "/wx/shop/status"
    );

    // =====================【黑名单：需要校验营业状态的接口】=====================
    // 规则：只要请求uri以此前缀开头，执行营业状态校验；其余接口全部跳过校验
    private final List<String> wxBlackList = List.of(
            "/wx/pay/",
            "/wx/order/submit"
    );
    // ==========================================================================

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String uri = request.getRequestURI();

//        // 只拦截 /wx/** 小程序接口，后台 /admin/** 直接放行
//        if (!uri.startsWith("/wx/pay/") | !uri.startsWith("/wx/order/submit")) {
//            //拦截了
//            log.info("【小程序接口】{} 匹配成功，放行", uri);
//            filterChain.doFilter(request, response);
//            return;
//        }

// 1. admin后台全部放行
        if (uri.startsWith("/admin/")) {
            filterChain.doFilter(request, response);
            return;
        }

// 2. 白名单：wx下的支付、下单接口放行
//        if (uri.startsWith("/wx/addressBook/") || uri.startsWith("/wx/order/submit")) {
//            log.info("【小程序白名单接口】{} 放行", uri);
//            filterChain.doFilter(request, response);
//            return;
//        }

// 3. 剩下所有 /wx/** 进入拦截校验（需要登录sessionId）
        if (uri.startsWith("/wx/")) {
            // =====================
            //【黑名单判断逻辑】判断当前wx接口是否需要校验营业状态
            // =====================
            boolean needCheckShopStatus = false;
            for (String prefix : wxBlackList) {
                if (uri.startsWith(prefix)) {
                    needCheckShopStatus = true;
                    break;
                }
            }
            // 不在黑名单内：无需校验营业状态，直接放行
            if (!needCheckShopStatus) {
                filterChain.doFilter(request, response);
                return;
            }
            // 走到这里 = 当前请求属于黑名单接口，继续往下执行营业状态校验
        }else{
            // 不是 /wx/ 接口，直接放行
            filterChain.doFilter(request, response);
            return;
        }

        // 白名单放行（【当前黑名单模式下此段逻辑失效保留不动，切换模式再启用】）
        boolean skip = wxWhiteList.stream().anyMatch(pattern -> matchUri(uri, pattern));
        if (skip) {
            filterChain.doFilter(request, response);
            return;
        }

        Integer status = (Integer) redisConfig.opsForValue().get(SHOP_KEY);
        log.info("【黑名单接口校验】请求{} 获取营业状态：{}",uri,status==1?"营业中" : "打烊中");
        // 校验营业状态

        if (status!=1) {
            response.setContentType("application/json;charset=utf-8");
            response.getWriter().write(JSON.toJSONString(Result.error(5001,"店铺当前暂停营业")));
            return;
        }

        filterChain.doFilter(request, response);
    }

    private boolean matchUri(String uri, String pattern) {
        if (pattern.endsWith("/**")) {
            String prefix = pattern.replace("/**", "");
            return uri.startsWith(prefix);
        }
        return uri.equals(pattern);
    }
}