package com.example.contact_management_system.model.dto.contactDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContactRequest {

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    private String title;

    @NotEmpty(message = "At least one email is required")
    private List<EmailDTO> emails;

    @NotEmpty(message = "At least one phone number is required")
    private List<PhoneDTO> phones;
}
