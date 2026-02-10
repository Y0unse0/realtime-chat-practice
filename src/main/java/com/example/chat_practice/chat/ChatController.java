package com.example.chat_practice.chat; // 채팅 기능의 컨트롤러/모델을 담는 패키지

import java.security.Principal; // WebSocket 연결에서 사용자 이름을 가져오기 위한 타입
import java.time.Instant; // 메시지가 전송된 시각 기록용
import org.springframework.messaging.handler.annotation.MessageMapping; // STOMP 목적지와 메서드를 연결하는 애너테이션
import org.springframework.messaging.simp.SimpMessagingTemplate; // 메시지를 브로커로 보내는 도구
import org.springframework.stereotype.Controller; // 스프링 컨트롤러로 등록
import org.springframework.util.StringUtils; // 공백/빈 문자열 검사 유틸

@Controller // STOMP 메시지를 처리하는 컨트롤러로 등록
public class ChatController { // 클라이언트가 보낸 메시지를 받아 중계

	private final SimpMessagingTemplate messagingTemplate; // 메시지를 브로커로 전송하는 객체

	public ChatController(SimpMessagingTemplate messagingTemplate) { // 스프링이 자동으로 주입
		this.messagingTemplate = messagingTemplate; // 필드에 저장
	}

	@MessageMapping("/chat.send") // 클라이언트가 /app/chat.send로 보낸 메시지 처리
	public void send(ChatInbound inbound, Principal principal) { // 1:1 메시지를 중계
		if (principal == null || inbound == null) { // 연결 정보 또는 메시지가 없으면
			return; // 아무 작업도 하지 않음
		}
		String to = inbound.to(); // 수신자 사용자 ID 추출
		if (!StringUtils.hasText(to)) { // 수신자 ID가 비어 있으면
			return; // 전송하지 않음
		}
		String from = principal.getName(); // 현재 연결된 사용자 이름이 발신자
		ChatMessage message = new ChatMessage(from, to.trim(), inbound.content(), Instant.now()); // 보낼 메시지 객체 생성
		messagingTemplate.convertAndSendToUser(to.trim(), "/queue/messages", message); // 수신자 개인 큐로 전송
		messagingTemplate.convertAndSendToUser(from, "/queue/messages", message); // 발신자에게도 동일 메시지 전달
	}

	@MessageMapping("/chat.room") // 클라이언트가 /app/chat.room으로 보낸 메시지 처리
	public void sendToRoom(RoomInbound inbound, Principal principal) { // 방(다대다) 메시지를 중계
		if (principal == null || inbound == null) { // 연결 정보 또는 메시지가 없으면
			return; // 아무 작업도 하지 않음
		}
		String roomId = inbound.roomId(); // 어느 방으로 보낼지 방 ID 추출
		if (!StringUtils.hasText(roomId)) { // 방 ID가 비어 있으면
			return; // 전송하지 않음
		}
		String from = principal.getName(); // 발신자는 현재 연결된 사용자
		RoomMessage message = new RoomMessage(roomId.trim(), from, inbound.content(), Instant.now()); // 방 메시지 객체 생성
		messagingTemplate.convertAndSend("/topic/rooms/" + roomId.trim(), message); // 방 토픽 구독자 전체에 전송
	}
}
