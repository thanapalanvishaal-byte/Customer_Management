package com.cms.dto;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class FamilyMemberSummary {
    private Long id;
    private String name;
    private String nicNumber;
}
