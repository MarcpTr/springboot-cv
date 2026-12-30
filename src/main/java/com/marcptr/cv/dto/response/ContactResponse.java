package com.marcptr.cv.dto.response;

import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class ContactResponse {
    private Long id;
    private String response;
}
