package com.marcptr.cv.dto.request;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.marcptr.cv.controller.ContactRequest;
import com.marcptr.cv.dto.common.ApiResponse;
import com.marcptr.cv.dto.response.ContactResponse;
import com.marcptr.cv.model.enums.ErrorCode;
import com.marcptr.cv.service.ContactRateLimiter;
import com.marcptr.cv.service.ContactService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/contact")
@RequiredArgsConstructor
public class ContactController {
    private final ContactService contactService;
    private final ContactRateLimiter rateLimiter;

    @PostMapping("")
    public ResponseEntity<?> message(
            @Valid @ModelAttribute("ContactRequest") ContactRequest message,
            HttpServletRequest request) {

        String clientIp = request.getRemoteAddr();
        ContactRateLimiter.Result limit = rateLimiter.check(clientIp);

        if (!limit.allowed()) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header(HttpHeaders.RETRY_AFTER, String.valueOf(limit.retryAfterSeconds()))
                .body(ApiResponse.fail(
                    ErrorCode.TOO_MANY_REQUESTS,
                    "Has enviado demasiados mensajes. Inténtalo de nuevo más tarde.",
                    null
                ));
        }

        return ResponseEntity.ok(ApiResponse.ok(contactService.createMessage(message)));
    }
}
