package ge.seu.media.notification;

// შეტყობინების წერილი: სათაური, ტექსტი და გვერდი, რომელსაც ბმული ხსნის.
record NotificationMail(String subject, String text, String path) {

	static NotificationMail of(Notification n) {
		var title = "„" + n.getMaterialTitle() + "“";
		return switch (n.getKind()) {
			case MATERIAL_SUBMITTED -> new NotificationMail("განსახილველია ახალი მასალა",
					n.getPersonName() + " დასამტკიცებლად აგზავნის მასალას " + title + ".",
					"/panel/review/" + n.getMaterialPublicId());
			case MATERIAL_APPROVED -> new NotificationMail("თქვენი მასალა გამოქვეყნდა",
					"მასალა " + title + " დამტკიცდა და საიტზე ჩანს.", "/m/" + n.getMaterialPublicId());
			case MATERIAL_RETURNED -> new NotificationMail("თქვენი მასალა დაგიბრუნდათ",
					"მასალა " + title + " შესასწორებელია. შენიშვნას პანელში ნახავთ.", "/panel/" + n.getMaterialPublicId());
			case MATERIAL_REJECTED -> new NotificationMail("თქვენი მასალა უარყოფილია",
					"მასალა " + title + " არ გამოქვეყნდება. მიზეზს პანელში ნახავთ.", "/panel/" + n.getMaterialPublicId());
			case ROLE_REQUESTED -> new NotificationMail("რეგისტრაციის ახალი მოთხოვნა",
					n.getPersonName() + " დამტკიცებას ელოდება.", "/admin/requests");
			case ROLE_APPROVED -> new NotificationMail("თქვენი რეგისტრაცია დამტკიცდა",
					"უკვე შეგიძლიათ პანელში მუშაობა.", "/account");
			case ROLE_REJECTED -> new NotificationMail("თქვენი რეგისტრაცია უარყოფილია",
					"შეგიძლიათ როლი ხელახლა მოითხოვოთ.", "/account");
		};
	}
}
