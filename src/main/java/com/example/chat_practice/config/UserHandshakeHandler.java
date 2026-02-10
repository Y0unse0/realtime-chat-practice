package com.example.chat_practice.config; // 설정 관련 클래스들을 모아둔 패키지

import java.security.Principal; // WebSocket 세션에 붙는 사용자 식별자
import java.util.Map; // 핸드셰이크 속성 저장소
import java.util.UUID; // 사용자 ID가 없을 때 임시 ID 생성용
import org.springframework.http.server.ServerHttpRequest; // 업그레이드 요청 정보
import org.springframework.web.socket.WebSocketHandler; // WebSocket 처리기 타입
import org.springframework.web.socket.server.support.DefaultHandshakeHandler; // 기본 핸드셰이크 구현체

public class UserHandshakeHandler extends DefaultHandshakeHandler { // 속성에 담긴 사용자 ID를 Principal로 연결

	@Override // 기본 사용자 결정 방식을 교체
	protected Principal determineUser(ServerHttpRequest request, WebSocketHandler wsHandler, // 연결이 성립될 때 호출
			Map<String, Object> attributes) { // beforeHandshake에서 저장한 값들이 들어 있음
		Object user = attributes.get(UserHandshakeInterceptor.USER_ATTR); // "ws-user" 키로 사용자 ID를 꺼냄
		String name = (user instanceof String value && !value.isBlank()) // 사용자 ID가 정상인지 검사
				? value // 정상이라면 그대로 사용
				: "anon-" + UUID.randomUUID(); // 없으면 임시로 익명 ID 생성
		return () -> name; // STOMP의 사용자 식별자로 사용될 Principal 반환
	}
}
