package com.splitbill.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record GroupCreateRequest(
        @NotBlank(message = "群組名稱不可為空") String name,
        @NotEmpty(message = "至少需要一位成員") List<@NotBlank @Size(max = 50) String> memberNames
) {
}
