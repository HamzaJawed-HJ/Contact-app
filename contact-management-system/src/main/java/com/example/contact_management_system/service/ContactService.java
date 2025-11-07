package com.example.contact_management_system.service;


import com.example.contact_management_system.exception.ResourceNotFoundException;
import com.example.contact_management_system.model.dto.*;
import com.example.contact_management_system.model.dto.contactDto.*;
import com.example.contact_management_system.model.entity.*;
import com.example.contact_management_system.repository.ContactEmailRepository;
import com.example.contact_management_system.repository.ContactPhoneRepository;
import com.example.contact_management_system.repository.ContactRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ContactService {

    private static final Logger logger = LoggerFactory.getLogger(ContactService.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private ContactRepository contactRepository;

    @Autowired
    private ContactEmailRepository contactEmailRepository;

    @Autowired
    private ContactPhoneRepository contactPhoneRepository;

    @Autowired
    private UserService userService;

    @Transactional
    public ContactResponse createContact(ContactRequest request) {
        User currentUser = userService.getCurrentUser();
        logger.info("Creating contact for user: {}", currentUser.getId());

        Contact contact = Contact.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .title(request.getTitle())
                .user(currentUser)
                .emails(new ArrayList<>())
                .phones(new ArrayList<>())
                .build();

        contact = contactRepository.save(contact);

        // Save emails
        for (EmailDTO emailDTO : request.getEmails()) {
            ContactEmail email = ContactEmail.builder()
                    .email(emailDTO.getEmail())
                    .label(emailDTO.getLabel())
                    .contact(contact)
                    .build();
            contact.getEmails().add(email);
        }

        // Save phones
        for (PhoneDTO phoneDTO : request.getPhones()) {
            ContactPhone phone = ContactPhone.builder()
                    .phoneNumber(phoneDTO.getPhoneNumber())
                    .label(phoneDTO.getLabel())
                    .contact(contact)
                    .build();
            contact.getPhones().add(phone);
        }

        contact = contactRepository.save(contact);
        logger.info("Contact created successfully with ID: {}", contact.getId());

        return mapToContactResponse(contact);
    }

    public ContactResponse getContactById(Long contactId) {
        User currentUser = userService.getCurrentUser();
        logger.info("Fetching contact: {} for user: {}", contactId, currentUser.getId());

        Contact contact = contactRepository.findByIdAndUserId(contactId, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found with id: " + contactId));

        return mapToContactResponse(contact);
    }

    public ContactListResponse getAllContacts(int page, int size) {
        User currentUser = userService.getCurrentUser();
        logger.info("Fetching all contacts for user: {}", currentUser.getId());

        Pageable pageable = PageRequest.of(page, size, Sort.by("firstName").ascending());
        Page<Contact> contactPage = contactRepository.findByUserId(currentUser.getId(), pageable);

        List<ContactResponse> contacts = contactPage.getContent().stream()
                .map(this::mapToContactResponse)
                .collect(Collectors.toList());

        return ContactListResponse.builder()
                .contacts(contacts)
                .currentPage(contactPage.getNumber())
                .totalPages(contactPage.getTotalPages())
                .totalItems(contactPage.getTotalElements())
                .pageSize(contactPage.getSize())
                .build();
    }

    public ContactListResponse searchContacts(String search, int page, int size) {
        User currentUser = userService.getCurrentUser();
        logger.info("Searching contacts for user: {} with query: {}", currentUser.getId(), search);

        Pageable pageable = PageRequest.of(page, size, Sort.by("firstName").ascending());
        Page<Contact> contactPage = contactRepository.searchContactsByUser(
                currentUser.getId(), search, pageable);

        List<ContactResponse> contacts = contactPage.getContent().stream()
                .map(this::mapToContactResponse)
                .collect(Collectors.toList());

        return ContactListResponse.builder()
                .contacts(contacts)
                .currentPage(contactPage.getNumber())
                .totalPages(contactPage.getTotalPages())
                .totalItems(contactPage.getTotalElements())
                .pageSize(contactPage.getSize())
                .build();
    }

    @Transactional
    public ContactResponse updateContact(Long contactId, ContactRequest request) {
        User currentUser = userService.getCurrentUser();
        logger.info("Updating contact: {} for user: {}", contactId, currentUser.getId());

        Contact contact = contactRepository.findByIdAndUserId(contactId, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found with id: " + contactId));

        // Update basic info
        contact.setFirstName(request.getFirstName());
        contact.setLastName(request.getLastName());
        contact.setTitle(request.getTitle());

        // Delete existing emails and phones
        contactEmailRepository.deleteByContactId(contactId);
        contactPhoneRepository.deleteByContactId(contactId);
        contact.getEmails().clear();
        contact.getPhones().clear();

        // Add new emails
        for (EmailDTO emailDTO : request.getEmails()) {
            ContactEmail email = ContactEmail.builder()
                    .email(emailDTO.getEmail())
                    .label(emailDTO.getLabel())
                    .contact(contact)
                    .build();
            contact.getEmails().add(email);
        }

        // Add new phones
        for (PhoneDTO phoneDTO : request.getPhones()) {
            ContactPhone phone = ContactPhone.builder()
                    .phoneNumber(phoneDTO.getPhoneNumber())
                    .label(phoneDTO.getLabel())
                    .contact(contact)
                    .build();
            contact.getPhones().add(phone);
        }

        contact = contactRepository.save(contact);
        logger.info("Contact updated successfully: {}", contactId);

        return mapToContactResponse(contact);
    }

    @Transactional
    public void deleteContact(Long contactId) {
        User currentUser = userService.getCurrentUser();
        logger.info("Deleting contact: {} for user: {}", contactId, currentUser.getId());

        Contact contact = contactRepository.findByIdAndUserId(contactId, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found with id: " + contactId));

        contactRepository.delete(contact);
        logger.info("Contact deleted successfully: {}", contactId);
    }

    private ContactResponse mapToContactResponse(Contact contact) {
        List<EmailDTO> emails = contact.getEmails().stream()
                .map(email -> EmailDTO.builder()
                        .id(email.getId())
                        .email(email.getEmail())
                        .label(email.getLabel())
                        .build())
                .collect(Collectors.toList());

        List<PhoneDTO> phones = contact.getPhones().stream()
                .map(phone -> PhoneDTO.builder()
                        .id(phone.getId())
                        .phoneNumber(phone.getPhoneNumber())
                        .label(phone.getLabel())
                        .build())
                .collect(Collectors.toList());

        return ContactResponse.builder()
                .id(contact.getId())
                .firstName(contact.getFirstName())
                .lastName(contact.getLastName())
                .title(contact.getTitle())
                .emails(emails)
                .phones(phones)
                .createdAt(contact.getCreatedAt().format(DATE_FORMATTER))
                .updatedAt(contact.getUpdatedAt().format(DATE_FORMATTER))
                .build();
    }
}