package com.cms.dto;

import lombok.*;
import javax.validation.constraints.NotBlank;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class MobileNumberRequest {
    @NotBlank private String number;
}
