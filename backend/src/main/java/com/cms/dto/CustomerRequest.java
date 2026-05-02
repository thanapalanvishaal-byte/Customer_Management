package com.cms.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CustomerRequest {
    @NotBlank  private String name;
    @NotNull @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateOfBirth;
    @NotBlank  private String nicNumber;
    @Valid private List<MobileNumberRequest> mobileNumbers;
    @Valid private List<AddressRequest> addresses;
    private List<Long> familyMemberIds;
}
