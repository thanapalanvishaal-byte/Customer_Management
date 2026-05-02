package com.cms.dto;

import lombok.*;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class BulkImportResult {
    private int totalRows;
    private int successCount;
    private int failCount;
    private List<String> errors;
}
