package com.marcptr.cv.repository;

import com.marcptr.cv.model.ContactMessage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<ContactMessage, Long> {
}
