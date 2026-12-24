package ge.seu.media.auth.google;

import java.io.Serializable;

// Google-ის მიერ დადასტურებული მონაცემი. სესიაში ინახება, სანამ ახალი მომხმარებელი როლს აირჩევს.
public record GoogleProfile(String subject, String email, String firstName, String lastName) implements Serializable {
}
