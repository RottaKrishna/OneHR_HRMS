package com.nebulogic.OneHR.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AttendanceUploadResponse {
    private String message;
    private int recordsProcessed;
    private int recordsStored;
    private String fileName;
    private Integer userId;
}
