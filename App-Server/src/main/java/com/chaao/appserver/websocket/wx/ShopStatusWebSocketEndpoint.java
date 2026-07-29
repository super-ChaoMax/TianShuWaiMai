package com.chaao.appserver.websocket.wx;

import com.alibaba.fastjson2.JSON;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket端点
 * 地址示例：ws://127.0.0.1:8080/ws/shop/{shopId}
 * 小程序上线必须改为 wss域名
 */
@Slf4j
@Component
@ServerEndpoint("/ws/shop/{shopId}")
public class ShopStatusWebSocketEndpoint {

    // key:店铺id  value: 当前店铺所有在线连接会话
    private static final Map<Integer, ConcurrentHashMap<String, Session>> shopSessionMap = new ConcurrentHashMap<>();

    private Session session;
    private int shopId;
    private String sessionId;


    /**
     * 建立连接
     */
    @OnOpen
    public void onOpen(@PathParam("shopId") int shopId, Session session) {
        this.session = session;
        this.shopId = shopId;
        this.sessionId = session.getId();

        shopSessionMap.computeIfAbsent(shopId, k -> new ConcurrentHashMap<>())
                .put(this.sessionId, session);
        log.info("【WS连接成功】店铺:{} 会话ID:{}", shopId, sessionId);
    }

    /**
     * 收到前端消息（预留订阅拓展，当前简单模式可不用）
     */
    @OnMessage
    public void onMessage(String message) {
        log.info("收到客户端消息 shopId:{}, msg:{}", shopId, message);
    }

    /**
     * 连接关闭
     */
    @OnClose
    public void onClose() {
        ConcurrentHashMap<String, Session> sessionMap = shopSessionMap.get(shopId);
        if (sessionMap != null) {
            sessionMap.remove(sessionId);
            // 当前店铺没人在线，直接移除key节省内存
            if (sessionMap.isEmpty()) {
                shopSessionMap.remove(shopId);
            }
        }
        log.info("【WS连接关闭】店铺:{} 会话ID:{}", shopId, sessionId);
    }

    /**
     * 异常回调
     */
    @OnError
    public void onError(Throwable throwable) {
        log.error("websocket异常 shopId:{}", shopId, throwable);
    }


    // ====================== 对外提供静态推送方法 ======================
    /**
     * 向指定店铺所有在线客户端推送店铺状态
     * @param shopId 店铺ID
     * @param status 1营业 open  0打烊 close
     */
    public static void sendShopStatusMsg(int shopId, Integer status) {
        ConcurrentHashMap<String, Session> sessionMap = shopSessionMap.get(shopId);
        if (sessionMap == null || sessionMap.isEmpty()) {
            log.info("店铺{}暂无在线客户端，无需推送", shopId);
            return;
        }

        // 和前端约定的统一报文！！和uni-app代码匹配
        String jsonMsg = JSON.toJSONString(Map.of(
                "type", "shopStatus",
                "status", status
        ));

        // 遍历所有在线用户推送
        sessionMap.values().forEach(session -> {
            try {
                if (session.isOpen()) {
                    session.getBasicRemote().sendText(jsonMsg);
                }
            } catch (IOException e) {
                log.error("推送消息失败", e);
            }
        });
        log.info("推送店铺{}状态完成，status={}", shopId, status);
    }
}