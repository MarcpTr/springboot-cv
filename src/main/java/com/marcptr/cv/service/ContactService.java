package com.marcptr.cv.service;

import org.springframework.stereotype.Service;

import com.marcptr.cv.dto.request.ContactRequest;
import com.marcptr.cv.dto.response.ContactResponse;
import com.marcptr.cv.model.ContactMessage;
import com.marcptr.cv.repository.MessageRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ContactService {

    private final MessageRepository mRepository;

    public ContactResponse createMessage(ContactRequest message) {
       ContactMessage cMessage= mRepository.save(ContactMessage.builder().name(message.getName()).email(message.getEmail())
                .message(message.getMessage()).build());
        return ContactResponse.builder().id(cMessage.getId()).response("mensaje enviado con exito").build();
    }
}
