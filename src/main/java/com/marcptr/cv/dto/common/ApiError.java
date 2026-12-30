package com.marcptr.cv.dto.common;

import com.marcptr.cv.model.enums.ErrorCode;

public record ApiError<T> (
    ErrorCode code,
    String message,
    T details
){}
