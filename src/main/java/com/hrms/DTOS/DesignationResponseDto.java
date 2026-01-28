package com.hrms.DTOS;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DesignationResponseDto {
    private Long designationId;
    private String designation;
    private Boolean status;
    private Date createdAt;
    private Date updatedAt;
}
