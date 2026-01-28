package com.hrms.DTOS;

import lombok.Data;

@Data
public class AddressRequest {
    private String addressType; // e.g. "CURRENT", "PERMANENT"
    private String street;
    private String city;
    private String state;
    private String pincode;
    private String country;
}
