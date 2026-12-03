package com.helpdesk.tracker.web.api.dto;

import java.util.Map;

public record ApiError(String error, Map<String, String> fields) {

    public static ApiError of(String error) {
        return new ApiError(error, Map.of());
    }
}
