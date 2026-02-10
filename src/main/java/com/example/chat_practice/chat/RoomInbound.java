package com.example.chat_practice.chat; // 채팅 관련 모델들을 모아둔 패키지

public record RoomInbound(String roomId, String content) { // 클라이언트가 서버로 보내는 방 메시지 입력 형태
}
