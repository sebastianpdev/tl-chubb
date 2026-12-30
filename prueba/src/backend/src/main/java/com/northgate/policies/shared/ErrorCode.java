package com.northgate.policies.shared;

import org.springframework.http.HttpStatus;

/** Stable error codes of the API contract. */
public enum ErrorCode {
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST),
    AGENT_NAME_REQUIRED(HttpStatus.BAD_REQUEST),
    NOT_FOUND(HttpStatus.NOT_FOUND),
    QUOTE_EXPIRED(HttpStatus.CONFLICT),
    QUOTE_REVIEW_REQUIRED(HttpStatus.CONFLICT),
    QUOTE_ALREADY_ISSUED(HttpStatus.CONFLICT),
    START_DATE_PASSED(HttpStatus.CONFLICT),
    CONCURRENT_UPDATE(HttpStatus.CONFLICT),
    QUOTE_REJECTED(HttpStatus.CONFLICT),
    QUOTE_NOT_PENDING_REVIEW(HttpStatus.CONFLICT),
    REVIEWER_IS_CREATOR(HttpStatus.UNPROCESSABLE_CONTENT),
    POLICY_NOT_ACTIVE(HttpStatus.CONFLICT),
    EFFECTIVE_DATE_OUT_OF_RANGE(HttpStatus.UNPROCESSABLE_CONTENT),
    EFFECTIVE_DATE_BEFORE_LATEST_VERSION(HttpStatus.UNPROCESSABLE_CONTENT),
    INSURED_VALUE_UNCHANGED(HttpStatus.UNPROCESSABLE_CONTENT),
    START_DATE_OUT_OF_RANGE(HttpStatus.UNPROCESSABLE_CONTENT),
    REQUEST_NOT_SUPPORTED(HttpStatus.BAD_REQUEST),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR);

    private final HttpStatus status;

    ErrorCode(HttpStatus status) {
        this.status = status;
    }

    public HttpStatus status() {
        return status;
    }
}
