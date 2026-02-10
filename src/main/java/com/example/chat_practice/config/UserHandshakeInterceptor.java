package com.example.chat_practice.config; // 설정 관련 클래스들을 모아둔 패키지

import java.net.URI; // 요청 URL/쿼리를 다루기 위한 URI 타입
import java.util.Map; // 핸드셰이크 중 전달하는 속성 저장소
import org.springframework.http.server.ServerHttpRequest; // WebSocket 업그레이드 요청 정보
import org.springframework.http.server.ServerHttpResponse; // WebSocket 업그레이드 응답 정보
import org.springframework.util.StringUtils; // 문자열이 비었는지 간단히 검사
import org.springframework.web.socket.WebSocketHandler; // WebSocket 처리기 타입
import org.springframework.web.socket.server.HandshakeInterceptor; // 핸드셰이크 전/후 훅 인터페이스
import org.springframework.web.util.UriComponentsBuilder; // URL에서 쿼리 파라미터 읽기 도구

public class UserHandshakeInterceptor implements HandshakeInterceptor { // WebSocket 연결 전에 사용자 ID를 꺼내 저장

	public static final String USER_ATTR = "ws-user"; // 다음 단계에서 꺼내 쓸 사용자 ID의 키

	@Override // WebSocket 연결 직전에 실행되는 훅
	public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, // 브라우저가 /ws로 연결할 때 호출
			WebSocketHandler wsHandler, Map<String, Object> attributes) { // 이후 단계로 넘길 속성 저장소
		URI uri = request.getURI(); // 요청 URL에서 쿼리 문자열을 얻기 위해 URI를 꺼냄
		String user = UriComponentsBuilder.fromUri(uri).build().getQueryParams().getFirst("user"); // ?user=alice 처럼 보낸 값 읽기
		if (!StringUtils.hasText(user)) { // 사용자 ID가 없으면
			return false; // 연결을 허용하지 않음
		}
		attributes.put(USER_ATTR, user.trim()); // 사용자 ID를 속성에 저장(다음 단계에서 꺼냄)
		return true; // 정상적으로 연결을 계속 진행
	}

	@Override // WebSocket 연결 후 실행되는 훅
	public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, // 연결이 끝난 뒤 호출
			WebSocketHandler wsHandler, Exception exception) { // 연결 중 오류가 있으면 exception에 들어옴
	} // 현재는 특별한 후처리를 하지 않음
}
