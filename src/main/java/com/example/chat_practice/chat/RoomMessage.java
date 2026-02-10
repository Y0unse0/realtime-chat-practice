package com.example.chat_practice.chat; // 채팅 관련 모델들을 모아둔 패키지

import java.time.Instant; // 메시지 전송 시간을 저장하는 타입

public record RoomMessage(String roomId, String from, String content, Instant sentAt) { // 서버가 방 구독자들에게 내려주는 메시지 형태
}
