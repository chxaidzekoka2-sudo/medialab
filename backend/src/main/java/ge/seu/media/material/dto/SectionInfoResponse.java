package ge.seu.media.material.dto;

import ge.seu.media.material.SectionCode;

// მენიუსა და განყოფილების გვერდისთვის: ბრენდი, ქართული სახელი, რიგი და ლოგო (ცარიელი = ხატულა).
public record SectionInfoResponse(SectionCode code, String brand, String nameGe, int position, String logoUrl) {
}
