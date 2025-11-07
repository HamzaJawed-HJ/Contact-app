package com.example.contact_management_system.repository;

import com.example.contact_management_system.model.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface ContactPhoneRepository extends JpaRepository<ContactPhone, Long> {
    void deleteByContactId(Long contactId);
}