package com.cms.dto;

import lombok.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class AddressRequest {
    @NotBlank private String addressLine1;
    private String addressLine2;
    @NotNull  private Long cityId;
}
