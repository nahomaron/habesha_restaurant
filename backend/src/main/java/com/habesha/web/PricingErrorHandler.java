package com.habesha.web;

import com.habesha.pricing.PricingException;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
class PricingErrorHandler {
    @ExceptionHandler
    ProblemDetail handle(PricingException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(422), e.getMessage());
        problem.setProperty("code", e.code().name());
        if (e.subjectId() != null) {
            problem.setProperty("subjectId", e.subjectId());
        }
        return problem;
    }
}
