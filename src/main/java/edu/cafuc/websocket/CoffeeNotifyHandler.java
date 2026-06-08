package edu.cafuc.websocket;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class CoffeeNotifyHandler implements WebSocketHandler {

    // 存储所有连接的客户端（订单号 -> WebSocket会话）
    private static final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    // 存储会话ID到订单号的映射（用于断开连接时清理）
    private static final Map<String, String> sessionIdToOrderId = new ConcurrentHashMap<>();

    /**
     * 连接建立后
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        System.out.println("WebSocket连接建立: " + session.getId());
    }

    /**
     * 收到消息时（客户端发送订单号绑定）
     */
    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) {
        try {
            String orderId = message.getPayload().toString();
            // 将订单号和会话绑定
            sessions.put(orderId, session);
            sessionIdToOrderId.put(session.getId(), orderId);
            System.out.println("订单 " + orderId + " 已绑定WebSocket，当前连接数: " + sessions.size());

            // 回复确认消息
            session.sendMessage(new TextMessage("{\"type\":\"bind\", \"orderId\":\"" + orderId + "\", \"status\":\"success\"}"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 主动推送咖啡制作完成通知
     */
    public static void notifyCoffeeReady(String orderId, String customerName) {
        WebSocketSession session = sessions.get(orderId);
        if (session != null && session.isOpen()) {
            try {
                String message = String.format(
                        "{\"type\":\"ready\", \"orderId\":\"%s\", \"message\":\"%s，您的咖啡已制作完成，请到前台取餐！\"}",
                        orderId, customerName
                );
                session.sendMessage(new TextMessage(message));
                System.out.println("已推送通知: " + orderId);

                // 推送完成后可以不移除，等客户端主动断开或超时
                // sessions.remove(orderId);
            } catch (IOException e) {
                System.err.println("推送失败: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            System.err.println("订单 " + orderId + " 的WebSocket会话不存在或已关闭");
        }
    }

    /**
     * 根据订单号推送消息
     */
    public static void sendMessage(String orderId, String message) {
        WebSocketSession session = sessions.get(orderId);
        if (session != null && session.isOpen()) {
            try {
                session.sendMessage(new TextMessage(message));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 连接出错时
     */
    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        System.err.println("WebSocket错误: " + session.getId());
        exception.printStackTrace();
        removeSession(session);
    }

    /**
     * 连接关闭后
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        System.out.println("WebSocket连接关闭: " + session.getId() + ", 状态: " + status);
        removeSession(session);
    }

    private void removeSession(WebSocketSession session) {
        String orderId = sessionIdToOrderId.remove(session.getId());
        if (orderId != null) {
            sessions.remove(orderId);
        }
        System.out.println("剩余连接数: " + sessions.size());
    }

    @Override
    public boolean supportsPartialMessages() {
        return false;
    }
}