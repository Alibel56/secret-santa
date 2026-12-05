package com.practice.chat.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ChatMessageCreateRequest {

    @NotBlank
    @Size(max = 2000)
    private String content;

}