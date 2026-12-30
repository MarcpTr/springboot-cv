package com.marcptr.cv.dto.request;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.marcptr.cv.controller.ContactRequest;
import com.marcptr.cv.dto.common.ApiResponse;
import com.marcptr.cv.dto.response.ContactResponse;
import com.marcptr.cv.service.ContactService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/contact")
@RequiredArgsConstructor
public class ContactController {
    private final ContactService contactService;

    @PostMapping("")
    public ResponseEntity<ApiResponse<ContactResponse>> message(
            @Valid @ModelAttribute("ContactRequest") ContactRequest message) {

        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.ok(contactService.createMessage(message)));
    }
}
