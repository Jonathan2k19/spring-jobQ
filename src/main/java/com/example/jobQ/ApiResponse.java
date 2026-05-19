package com.example.jobQ;

record ApiError(String code, String message) {
}


record ApiResponse<T>(ApiError error, T data) {
}
