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
public class ContactListResponse {
    private List<ContactResponse> contacts;
    private int currentPage;
    private int totalPages;
    private long totalItems;
    private int pageSize;
}


