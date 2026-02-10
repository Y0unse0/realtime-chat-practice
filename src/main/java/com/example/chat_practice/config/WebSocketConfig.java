package com.example.chat_practice.config; // 설정 관련 클래스들을 모아둔 패키지

import org.springframework.context.annotation.Configuration; // 스프링 설정 클래스 표시용 애너테이션
import org.springframework.messaging.simp.config.MessageBrokerRegistry; // 메시지 브로커(중개자) 설정 객체
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker; // STOMP 기반 WebSocket 사용을 활성화
import org.springframework.web.socket.config.annotation.StompEndpointRegistry; // 클라이언트가 접속할 엔드포인트 등록 도구
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer; // WebSocket/STOMP 설정용 인터페이스

@Configuration // 스프링이 설정 클래스로 인식하도록 표시
@EnableWebSocketMessageBroker // STOMP 메시지 브로커 기능을 켬
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer { // WebSocket/STOMP 전체 설정

	@Override // 클라이언트 접속 URL을 등록하는 훅
	public void registerStompEndpoints(StompEndpointRegistry registry) { // 브라우저가 연결할 /ws 엔드포인트 등록
		registry.addEndpoint("/ws") // WebSocket 접속 주소: ws://host/ws 또는 http://host/ws(SockJS)
				.setAllowedOriginPatterns("*") // CORS 허용(데모용 전체 허용)
				.addInterceptors(new UserHandshakeInterceptor()) // 쿼리의 user 값을 속성에 저장
				.setHandshakeHandler(new UserHandshakeHandler()) // 속성에서 Principal을 만들어 사용자로 등록
				.withSockJS(); // WebSocket 미지원 환경을 위해 SockJS 사용
	}

	@Override // 메시지 라우팅 규칙을 설정하는 훅
	public void configureMessageBroker(MessageBrokerRegistry registry) { // 인메모리 브로커 사용 설정
		registry.enableSimpleBroker("/topic", "/queue"); // 서버가 직접 중개하는 경로(구독용)
		registry.setApplicationDestinationPrefixes("/app"); // 클라이언트가 서버 메서드로 보내는 경로
		registry.setUserDestinationPrefix("/user"); // 사용자 1:1 전용 경로 접두사
	}
}
