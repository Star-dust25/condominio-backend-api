package pe.edu.utp.condominio.api.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

import pe.edu.utp.condominio.api.dominios.seguridad.services.TokenService;
import pe.edu.utp.condominio.api.dominios.seguridad.services.UsuarioService;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final TokenService tokenService;
    private final UsuarioService usuarioService;

    public WebSocketConfig(TokenService tokenService, UsuarioService usuarioService) {
        this.tokenService = tokenService;
        this.usuarioService = usuarioService;
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry configurador) {
        configurador.enableSimpleBroker("/topic");
        configurador.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registro) {
        registro.addEndpoint("/api/ws").setAllowedOriginPatterns("*").withSockJS();
    }

    /**
     * Valida tokens JWT enviados en el frame STOMP CONNECT (header Authorization: Bearer <token>)
     * y bloquea cualquier intento de publicación directa de clientes hacia /topic/** o envíos /app/**
     * no autenticados. Permite conexiones de solo suscripción sin connectHeaders para mantener
     * compatibilidad con el cliente SockJS actual de condominio-frontend-app (/topic/asambleas/{id}).
     */
    @Override
    public void configureClientInboundChannel(ChannelRegistration registro) {
        registro.interceptors(new ChannelInterceptor() {
            @Override
            public Message<?> preSend(Message<?> mensaje, MessageChannel canal) {
                StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(mensaje, StompHeaderAccessor.class);
                if (accessor == null || accessor.getCommand() == null) {
                    return mensaje;
                }

                if (StompCommand.CONNECT.equals(accessor.getCommand())) {
                    String encabezadoAuth = accessor.getFirstNativeHeader("Authorization");
                    if (encabezadoAuth != null && !encabezadoAuth.isBlank()) {
                        if (!encabezadoAuth.startsWith("Bearer ")) {
                            throw new AccessDeniedException("Encabezado Authorization inválido en conexión STOMP.");
                        }
                        String token = encabezadoAuth.substring(7);
                        if (!tokenService.esTokenValido(token)) {
                            throw new AccessDeniedException("Token JWT inválido o expirado en conexión STOMP.");
                        }
                        Long usuarioId = tokenService.obtenerIdUsuario(token);
                        var detallesUsuario = usuarioService.loadUserById(usuarioId);
                        var autenticacion = new UsernamePasswordAuthenticationToken(
                                detallesUsuario, null, detallesUsuario.getAuthorities());
                        accessor.setUser(autenticacion);
                    }
                } else if (StompCommand.SEND.equals(accessor.getCommand())) {
                    String destino = accessor.getDestination();
                    if (destino != null && destino.startsWith("/topic/")) {
                        throw new AccessDeniedException(
                                "No se permite publicar directamente en canales /topic desde clientes WebSocket.");
                    }
                    if (accessor.getUser() == null) {
                        throw new AccessDeniedException(
                                "Se requiere autenticación JWT válida en STOMP para enviar mensajes.");
                    }
                }

                return mensaje;
            }
        });
    }
}
