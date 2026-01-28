package com.hrms.Exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class DuplicateDeptCodeException extends RuntimeException {

    public DuplicateDeptCodeException(String message) {
        super(message);


    }
}