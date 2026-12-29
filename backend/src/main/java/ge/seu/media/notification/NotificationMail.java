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
			case EDIT_SUBMITTED -> new NotificationMail("განსახილველია შესწორება",
					n.getPersonName() + " გამოქვეყნებულ მასალას " + title + " ასწორებს.",
					"/panel/review/" + n.getMaterialPublicId());
			case EDIT_APPROVED -> new NotificationMail("თქვენი შესწორება დამტკიცდა",
					"მასალის " + title + " ახალი ვერსია საიტზე ჩანს.", "/m/" + n.getMaterialPublicId());
			case EDIT_RETURNED -> new NotificationMail("თქვენი შესწორება დაგიბრუნდათ",
					"საიტზე მასალის " + title + " ძველი ვერსია ჩანს. შენიშვნას პანელში ნახავთ.",
					"/panel/" + n.getMaterialPublicId());
			case EDIT_REJECTED -> new NotificationMail("თქვენი შესწორება უარყოფილია",
					"საიტზე მასალის " + title + " ძველი ვერსია რჩება. მიზეზს პანელში ნახავთ.",
					"/panel/" + n.getMaterialPublicId());
			case DEACTIVATE_REQUESTED -> new NotificationMail("მასალის მოხსნის მოთხოვნა",
					n.getPersonName() + " ითხოვს, საიტიდან მოიხსნას მასალა " + title + ".",
					"/panel/review/" + n.getMaterialPublicId());
			case DEACTIVATE_APPROVED -> new NotificationMail("თქვენი მასალა საიტიდან მოიხსნა",
					"მასალა " + title + " საიტზე აღარ ჩანს, პანელში კი ინახება.", "/panel/" + n.getMaterialPublicId());
			case DEACTIVATE_RETURNED -> new NotificationMail("მასალის მოხსნა არ დამტკიცდა",
					"მასალა " + title + " საიტზე რჩება. შენიშვნას პანელში ნახავთ.", "/panel/" + n.getMaterialPublicId());
			case DELETE_REQUESTED -> new NotificationMail("მასალის წაშლის მოთხოვნა",
					n.getPersonName() + " ითხოვს, სამუდამოდ წაიშალოს მასალა " + title + ".",
					"/panel/review/" + n.getMaterialPublicId());
			case DELETE_APPROVED -> new NotificationMail("თქვენი მასალა წაიშალა",
					"მასალა " + title + " თქვენი მოთხოვნით სამუდამოდ წაიშალა.", "/panel");
			case DELETE_RETURNED -> new NotificationMail("მასალის წაშლა არ დამტკიცდა",
					"მასალა " + title + " არ წაშლილა. შენიშვნას პანელში ნახავთ.", "/panel/" + n.getMaterialPublicId());
			case ROLE_REQUESTED -> new NotificationMail("რეგისტრაციის ახალი მოთხოვნა",
					n.getPersonName() + " დამტკიცებას ელოდება.", "/admin/requests");
			case ROLE_APPROVED -> new NotificationMail("თქვენი რეგისტრაცია დამტკიცდა",
					"უკვე შეგიძლიათ პანელში მუშაობა.", "/account");
			case ROLE_REJECTED -> new NotificationMail("თქვენი რეგისტრაცია უარყოფილია",
					"შეგიძლიათ როლი ხელახლა მოითხოვოთ.", "/account");
		};
	}
}
