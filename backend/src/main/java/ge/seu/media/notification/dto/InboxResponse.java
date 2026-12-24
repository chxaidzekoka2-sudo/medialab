package ge.seu.media.notification.dto;

// პანელის რაოდენობები (BRD 7): წაუკითხავი, რედაქტორის რიგი, ადმინის მოთხოვნები.
public record InboxResponse(long unread, long review, long materialRequests, long roleRequests) {
}
