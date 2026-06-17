package com.bank.banking.model.response.Error;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class ErrorResponse {
    private String message;
    private Short status;
}
