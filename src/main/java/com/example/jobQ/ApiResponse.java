package com.example.jobQ;

record ApiError(
    String code,
    String message
) {}

record ApiResponse<T>(
    ApiError error, /* null if no error */
    T data          /* null if error */
) {}
