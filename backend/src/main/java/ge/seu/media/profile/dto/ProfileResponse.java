package ge.seu.media.profile.dto;

// საჯარო პროფილი: მხოლოდ სახელი და გვარი. ელფოსტა და სხვა პირადი მონაცემი არ ბრუნდება (TD-14.27).
public record ProfileResponse(String code, String firstName, String lastName) {
}
