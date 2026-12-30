package com.marcptr.cv.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.marcptr.cv.model.ContactMessage;

public interface MessageRepository extends JpaRepository<ContactMessage, Long> {

}