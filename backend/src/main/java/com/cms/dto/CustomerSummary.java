package com.cms.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import java.time.LocalDate;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CustomerSummary {
    private Long id;
    private String name;
    @JsonFormat(pattern = "yyyy-MM-dd") private LocalDate dateOfBirth;
    private String nicNumber;
    private String primaryMobile;
}
