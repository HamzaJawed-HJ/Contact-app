package com.example.contact_management_system.service;

import com.example.contact_management_system.exception.ResourceNotFoundException;
import com.example.contact_management_system.model.dto.*;
import com.example.contact_management_system.model.dto.contactDto.*;
import com.example.contact_management_system.model.entity.*;
import com.example.contact_management_system.repository.ContactRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContactServiceTest {

    @Mock
    private ContactRepository contactRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private ContactService contactService;

    private User user;
    private Contact contact;
    private ContactRequest contactRequest;
    private List<EmailDTO> emails;
    private List<PhoneDTO> phones;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .email("sarwar@gmail.com")
                .firstName("sarwar")
                .lastName("sammad")
                .isActive(true)
                .build();

        emails = Arrays.asList(
                EmailDTO.builder().email("saadraza@gmail.com").label("Personal").build()
        );

        phones = Arrays.asList(
                PhoneDTO.builder().phoneNumber("031381316389").label("Work").build()
        );

        contactRequest = ContactRequest.builder()
                .firstName("saad")
                .lastName("raza")
                .title("Office Friend")
                .emails(emails)
                .phones(phones)
                .build();

        contact = Contact.builder()
                .id(1L)
                .firstName("hamza")
                .lastName("jawed")
                .title("Developer")
                .user(user)
                .emails(new ArrayList<>())
                .phones(new ArrayList<>())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        ContactEmail email = ContactEmail.builder()
                .id(1L)
                .email("hamzajawed@gmail.com")
                .label("Work")
                .contact(contact)
                .build();
        contact.getEmails().add(email);

        ContactPhone phone = ContactPhone.builder()
                .id(1L)
                .phoneNumber("03214567890")
                .label("Personal")
                .contact(contact)
                .build();
        contact.getPhones().add(phone);
    }

    @Test
    void createContact_Success() {
        // Given
        when(userService.getCurrentUser()).thenReturn(user);
        when(contactRepository.save(any(Contact.class))).thenReturn(contact);

        // When
        ContactResponse response = contactService.createContact(contactRequest);

        // Then
        assertNotNull(response);
        assertEquals("ubaid", response.getFirstName());
        assertEquals("raza", response.getLastName());
        assertEquals("Developer", response.getTitle());
        assertEquals(1, response.getEmails().size());
        assertEquals(1, response.getPhones().size());
        verify(contactRepository, times(2)).save(any(Contact.class));
    }

    @Test
    void getContactById_Success() {
        // Given
        when(userService.getCurrentUser()).thenReturn(user);
        when(contactRepository.findByIdAndUserId(anyLong(), anyLong())).thenReturn(Optional.of(contact));

        // When
        ContactResponse response = contactService.getContactById(1L);

        // Then
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Mosa", response.getFirstName());
        verify(contactRepository, times(1)).findByIdAndUserId(1L, 1L);
    }

    @Test
    void getContactById_NotFound_ThrowsException() {
        // Given
        when(userService.getCurrentUser()).thenReturn(user);
        when(contactRepository.findByIdAndUserId(anyLong(), anyLong())).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            contactService.getContactById(1L);
        });
    }

    @Test
    void getAllContacts_Success() {
        // Given
        List<Contact> contacts = Arrays.asList(contact);
        Page<Contact> contactPage = new PageImpl<>(contacts);
        when(userService.getCurrentUser()).thenReturn(user);
        when(contactRepository.findByUserId(anyLong(), any(Pageable.class))).thenReturn(contactPage);

        // When
        ContactListResponse response = contactService.getAllContacts(0, 10);

        // Then
        assertNotNull(response);
        assertEquals(1, response.getContacts().size());
        assertEquals(0, response.getCurrentPage());
        assertEquals(1, response.getTotalItems());
        verify(contactRepository, times(1)).findByUserId(anyLong(), any(Pageable.class));
    }

    @Test
    void searchContacts_Success() {
        // Given
        List<Contact> contacts = Arrays.asList(contact);
        Page<Contact> contactPage = new PageImpl<>(contacts);
        when(userService.getCurrentUser()).thenReturn(user);
        when(contactRepository.searchContactsByUser(anyLong(), anyString(), any(Pageable.class)))
                .thenReturn(contactPage);

        // When
        ContactListResponse response = contactService.searchContacts("Hassan", 0, 10);

        // Then
        assertNotNull(response);
        assertEquals(1, response.getContacts().size());
        verify(contactRepository, times(1))
                .searchContactsByUser(anyLong(), anyString(), any(Pageable.class));
    }

    @Test
    void updateContact_Success() {
        // Given
        when(userService.getCurrentUser()).thenReturn(user);
        when(contactRepository.findByIdAndUserId(anyLong(), anyLong())).thenReturn(Optional.of(contact));
        when(contactRepository.save(any(Contact.class))).thenReturn(contact);

        // When
        ContactResponse response = contactService.updateContact(1L, contactRequest);

        // Then
        assertNotNull(response);
        assertEquals("ayesha", response.getFirstName());
        verify(contactRepository, times(1)).save(any(Contact.class));
    }

    @Test
    void deleteContact_Success() {
        // Given
        when(userService.getCurrentUser()).thenReturn(user);
        when(contactRepository.findByIdAndUserId(anyLong(), anyLong())).thenReturn(Optional.of(contact));

        // When
        contactService.deleteContact(1L);

        // Then
        verify(contactRepository, times(1)).delete(contact);
    }

    @Test
    void deleteContact_NotFound_ThrowsException() {
        // Given
        when(userService.getCurrentUser()).thenReturn(user);
        when(contactRepository.findByIdAndUserId(anyLong(), anyLong())).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            contactService.deleteContact(1L);
        });
        verify(contactRepository, never()).delete(any(Contact.class));
    }
}