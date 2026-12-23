package ge.seu.media.news.dto;

import ge.seu.media.news.NewsStatus;
import java.time.Instant;

public record AdminNewsRow(String publicId, String title, NewsStatus status, Instant publishedAt) {
}
