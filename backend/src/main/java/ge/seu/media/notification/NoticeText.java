package ge.seu.media.notification;

import ge.seu.media.history.HistoryAction;

// წერილის ტექსტი. პანელში იგივე ტექსტი ფრონტის თარგმანიდან ჩანს.
final class NoticeText {

	private NoticeText() {
	}

	static String subject(HistoryAction action) {
		return "SEU მედიაპლატფორმა: " + switch (action) {
			case SUBMITTED -> "ახალი მასალა ელოდება დადასტურებას";
			case EDIT_REQUESTED -> "შესწორება ელოდება დადასტურებას";
			case DEACTIVATION_REQUESTED -> "დეაქტივაციის მოთხოვნა";
			case DELETION_REQUESTED -> "წაშლის მოთხოვნა";
			case ROLE_REQUESTED -> "რეგისტრაციის ახალი მოთხოვნა";
			case APPROVED -> "მასალა გამოქვეყნდა";
			case RETURNED -> "მასალა შესასწორებლად დაგიბრუნდათ";
			case REJECTED -> "მასალა უარყოფილია";
			case EDIT_APPROVED -> "შესწორება დადასტურდა";
			case EDIT_RETURNED -> "შესწორება არ დადასტურდა";
			case REQUEST_DECLINED -> "მოთხოვნა არ დაკმაყოფილდა";
			case DEACTIVATED -> "მასალა დეაქტივირებულია";
			case DELETED -> "მასალა წაიშალა";
			case ROLE_APPROVED -> "როლი დადასტურდა";
			case ROLE_REJECTED -> "როლის მოთხოვნა უარყოფილია";
			default -> "შეტყობინება";
		};
	}

	static String body(HistoryAction action, String title, String person, String comment) {
		var about = title != null ? "მასალა: „" + title + "“." : person != null ? "მომხმარებელი: " + person + "." : "";
		var reason = comment == null ? "" : "\nშენიშვნა: " + comment;
		return subject(action).replace("SEU მედიაპლატფორმა: ", "") + ".\n" + about + reason
				+ "\n\nდეტალები სამართავ პანელშია:";
	}
}
