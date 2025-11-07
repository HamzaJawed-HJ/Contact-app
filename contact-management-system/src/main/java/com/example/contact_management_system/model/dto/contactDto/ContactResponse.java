package com.example.contact_management_system.model.dto.contactDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContactResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String title;
    private List<EmailDTO> emails;
    private List<PhoneDTO> phones;
    private String createdAt;
    private String updatedAt;
}
