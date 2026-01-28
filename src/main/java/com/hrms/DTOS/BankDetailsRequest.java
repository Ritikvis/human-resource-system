package com.hrms.DTOS;

import lombok.Data;

@Data
public class BankDetailsRequest {
    private String bankName;
    private String accountNumber;
    private String ifscCode;
}
