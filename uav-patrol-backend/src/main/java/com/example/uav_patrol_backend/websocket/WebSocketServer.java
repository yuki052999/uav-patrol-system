package com.example.uav_patrol_backend.websocket;

import org.springframework.stereotype.Component;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import java.util.concurrent.CopyOnWriteArraySet;

@ServerEndpoint("/ws/uav") // 这就是大屏用来连接的专线门牌号！
@Component
public class WebSocketServer {

    // 记录当前有几个大屏连接了我们的基站 (支持多个大屏同时观看)
    private static CopyOnWriteArraySet<Session> sessionSet = new CopyOnWriteArraySet<>();

    @OnOpen // 当 Vue 前端连接成功时触发
    public void onOpen(Session session) {
        sessionSet.add(session);
        System.out.println("🟢【指挥中心大屏】已接入雷达基站！当前在线大屏数：" + sessionSet.size());
    }

    @OnClose // 当 Vue 前端关闭网页时触发
    public void onClose(Session session) {
        sessionSet.remove(session);
        System.out.println("🔴【指挥中心大屏】已断开连接！");
    }

    @OnError // 发生错误时触发
    public void onError(Session session, Throwable error) {
        System.out.println("⚠️ WebSocket 发生错误！");
        error.printStackTrace();
    }

    // 🌟 终极大招：向所有连接的大屏群发消息！
    public static void broadcastMessage(String message) {
        for (Session session : sessionSet) {
            try {
                // 把收到的字符串消息，瞬间推给前端
                session.getBasicRemote().sendText(message);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}