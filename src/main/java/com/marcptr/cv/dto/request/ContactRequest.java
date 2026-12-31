package com.marcptr.cv.dto.request;

import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Getter
@Setter
public class ContactRequest {
    @NotBlank(message = "{name.required}")
    @Size(min = 1, max = 50, message = "{name.size}")
    private String name;

    @Email(message = "{email.invalid}")
    @NotBlank(message = "{email.required}")
    private String email;
    @NotBlank(message = "{message.required}")
    @Size(min = 10, max = 2000, message = "{message.size}")
    private String message;
}
