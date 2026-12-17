package com.siagabencana.dispatch.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    @JsonProperty("response_code")
    private String responseCode;

    @JsonProperty("response_message")
    private String responseMessage;

    private String status;

    private T data;

    public static <T> ApiResponse<T> ok(String responseMessage, T data) {
        return ok("00", responseMessage, data);
    }

    public static <T> ApiResponse<T> ok(String responseCode, String responseMessage, T data) {
        return new ApiResponse<>(responseCode, responseMessage, "SUCCESS", data);
    }

    public static <T> ApiResponse<T> error(String responseMessage) {
        return error("99", responseMessage);
    }

    public static <T> ApiResponse<T> error(String responseCode, String responseMessage) {
        return new ApiResponse<>(responseCode, responseMessage, "FAILED", null);
    }
}
