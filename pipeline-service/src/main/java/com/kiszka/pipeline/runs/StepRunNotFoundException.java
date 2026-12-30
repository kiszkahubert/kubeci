package com.kiszka.pipeline.runs;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class StepRunNotFoundException extends RuntimeException {
    public StepRunNotFoundException(String message) {
        super(message);
    }
}