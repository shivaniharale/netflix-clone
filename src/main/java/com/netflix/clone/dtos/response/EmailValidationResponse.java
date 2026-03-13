package com.netflix.clone.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class EmailValidationResponse {

    private boolean exists;
    private boolean available;



}
