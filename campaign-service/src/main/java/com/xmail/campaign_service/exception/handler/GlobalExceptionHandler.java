package com.xmail.campaign_service.exception.handler;

import com.xmail.campaign_service.exception.custom.CampaignNotFoundException;
import com.xmail.campaign_service.exception.custom.CampaignTypologyNotFoundException;
import com.xmail.campaign_service.exception.custom.DateOfStartException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {


    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpectedException(Exception ex) {
        log.error("Unexpected error", ex);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
        problem.setTitle("Internal server error");
        return problem;
    }


    @ExceptionHandler(CampaignNotFoundException.class)
    public ProblemDetail handleCampaignNotFoundException(CampaignNotFoundException ex) {
        log.warn(ex.getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Campaign not found");
        return problem;
    }

    @ExceptionHandler(CampaignTypologyNotFoundException.class)
    public ProblemDetail handleCampaignTypologyNotFoundException(CampaignTypologyNotFoundException ex) {
        log.warn(ex.getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("campaign typology not found");
        return problem;
    }

    @ExceptionHandler(DateOfStartException.class)
    public ProblemDetail dateOfStartException(DateOfStartException ex) {
        log.warn(ex.getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Date of start after date of end");
        return problem;
    }





}
