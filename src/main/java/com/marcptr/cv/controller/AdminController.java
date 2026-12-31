package com.marcptr.cv.controller;

import com.marcptr.cv.model.ContactMessage;
import com.marcptr.cv.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminController {
    private final MessageRepository messageRepository;

    @GetMapping("/messages")
    public String messages(
            @RequestParam(defaultValue = "0") int page, Model model) {
        int safePage = Math.max(page, 0);
        Page<?> messages = messageRepository.findAll(PageRequest.of(safePage, 10, Sort.by(Sort.Direction.DESC, ContactMessage::getCreatedAt)));
        model.addAttribute("messages", messages);
        model.addAttribute("currentPage", safePage);
        return "admin/messages";
    }
}
