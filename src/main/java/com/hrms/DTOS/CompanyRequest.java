package com.hrms.DTOS;

import lombok.Data;

@Data
public class CompanyRequest {
    private String companyName;
    private String registrationNumber;
    private String contactEmail;
    private String contactPhone;
    private String address;
}
