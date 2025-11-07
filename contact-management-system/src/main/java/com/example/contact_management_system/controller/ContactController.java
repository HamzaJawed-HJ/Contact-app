package com.example.contact_management_system.controller;


import com.example.contact_management_system.model.dto.ApiResponse;
import com.example.contact_management_system.model.dto.contactDto.*;
import com.example.contact_management_system.service.ContactService;
import com.example.contact_management_system.service.ExportImportService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/contacts")
@CrossOrigin(origins = "*")
public class ContactController {

    private static final Logger logger = LoggerFactory.getLogger(ContactController.class);

    @Autowired
    private ContactService contactService;

    @Autowired
    private ExportImportService exportImportService;

    @PostMapping
    public ResponseEntity<ApiResponse<ContactResponse>> createContact(@Valid @RequestBody ContactRequest request) {
        logger.info("Create contact request received");
        ContactResponse response = contactService.createContact(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Contact created successfully", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ContactResponse>> getContactById(@PathVariable Long id) {
        logger.info("Get contact by ID request received: {}", id);
        ContactResponse response = contactService.getContactById(id);
        return ResponseEntity.ok(ApiResponse.success("Contact fetched successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<ContactListResponse>> getAllContacts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        logger.info("Get all contacts request received - page: {}, size: {}", page, size);
        ContactListResponse response = contactService.getAllContacts(page, size);
        return ResponseEntity.ok(ApiResponse.success("Contacts fetched successfully", response));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<ContactListResponse>> searchContacts(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        logger.info("Search contacts request received - query: {}, page: {}, size: {}", query, page, size);
        ContactListResponse response = contactService.searchContacts(query, page, size);
        return ResponseEntity.ok(ApiResponse.success("Contacts searched successfully", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ContactResponse>> updateContact(
            @PathVariable Long id,
            @Valid @RequestBody ContactRequest request) {
        logger.info("Update contact request received for ID: {}", id);
        ContactResponse response = contactService.updateContact(id, request);
        return ResponseEntity.ok(ApiResponse.success("Contact updated successfully", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteContact(@PathVariable Long id) {
        logger.info("Delete contact request received for ID: {}", id);
        contactService.deleteContact(id);
        return ResponseEntity.ok(ApiResponse.success("Contact deleted successfully", null));
    }

    @GetMapping("/export/csv")
    public ResponseEntity<Resource> exportContactsToCSV() throws IOException {
        logger.info("Export contacts to CSV request received");
        ByteArrayOutputStream out = exportImportService.exportContactsToCSV();

        ByteArrayResource resource = new ByteArrayResource(out.toByteArray());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=contacts.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .contentLength(resource.contentLength())
                .body(resource);
    }

    @GetMapping("/export/excel")
    public ResponseEntity<Resource> exportContactsToExcel() throws IOException {
        logger.info("Export contacts to Excel request received");
        ByteArrayOutputStream out = exportImportService.exportContactsToExcel();

        ByteArrayResource resource = new ByteArrayResource(out.toByteArray());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=contacts.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .contentLength(resource.contentLength())
                .body(resource);
    }

    @PostMapping("/import/csv")
    public ResponseEntity<ApiResponse<Map<String, Integer>>> importContactsFromCSV(
            @RequestParam("file") MultipartFile file) throws IOException {
        logger.info("Import contacts from CSV request received");

        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Please upload a file"));
        }

        int count = exportImportService.importContactsFromCSV(file);
        Map<String, Integer> result = new HashMap<>();
        result.put("importedCount", count);

        return ResponseEntity.ok(ApiResponse.success("Contacts imported successfully", result));
    }

    @PostMapping("/import/excel")
    public ResponseEntity<ApiResponse<Map<String, Integer>>> importContactsFromExcel(
            @RequestParam("file") MultipartFile file) throws IOException {
        logger.info("Import contacts from Excel request received");

        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Please upload a file"));
        }

        int count = exportImportService.importContactsFromExcel(file);
        Map<String, Integer> result = new HashMap<>();
        result.put("importedCount", count);

        return ResponseEntity.ok(ApiResponse.success("Contacts imported successfully", result));
    }
}