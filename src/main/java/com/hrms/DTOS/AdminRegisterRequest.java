package com.hrms.DTOS;

import lombok.Data;

@Data
public class AdminRegisterRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String mobile;
    private String password;
    private Integer companyId;
}
