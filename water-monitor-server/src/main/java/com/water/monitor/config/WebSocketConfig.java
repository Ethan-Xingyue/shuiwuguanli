package com.water.monitor.config;

import com.water.monitor.notification.NotificationHandshakeInterceptor;
import com.water.monitor.notification.NotificationWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final NotificationWebSocketHandler notificationWebSocketHandler;
    private final NotificationHandshakeInterceptor notificationHandshakeInterceptor;
    private final AppCorsProperties appCorsProperties;

    public WebSocketConfig(NotificationWebSocketHandler notificationWebSocketHandler,
                           NotificationHandshakeInterceptor notificationHandshakeInterceptor,
                           AppCorsProperties appCorsProperties) {
        this.notificationWebSocketHandler = notificationWebSocketHandler;
        this.notificationHandshakeInterceptor = notificationHandshakeInterceptor;
        this.appCorsProperties = appCorsProperties;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(notificationWebSocketHandler, "/ws/notifications")
                .addInterceptors(notificationHandshakeInterceptor)
                .setAllowedOrigins(appCorsProperties.getAllowedOrigins().toArray(new String[0]));
    }
}
