package com.example.chat_practice.chat; // 채팅 관련 모델들을 모아둔 패키지

import java.time.Instant; // 메시지 전송 시간을 저장하는 타입

public record ChatMessage(String from, String to, String content, Instant sentAt) { // 서버가 클라이언트로 내려주는 1:1 메시지 형태
}
