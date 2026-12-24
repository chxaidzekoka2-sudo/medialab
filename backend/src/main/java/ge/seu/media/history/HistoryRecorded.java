package ge.seu.media.history;

import ge.seu.media.user.User;

// ისტორიაში ჩაწერის შემდეგ: შეტყობინებები ამაზე რეაგირებს. owner: მასალის ავტორი ან მოთხოვნის პატრონი.
public record HistoryRecorded(HistoryEntry entry, User owner) {
}
