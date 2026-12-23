package ge.seu.media.news.dto;

import java.util.List;

public record AdminNewsPageResponse(List<AdminNewsRow> items, int page, int totalPages) {
}
