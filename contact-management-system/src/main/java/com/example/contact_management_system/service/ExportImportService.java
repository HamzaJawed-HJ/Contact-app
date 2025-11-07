package com.example.contact_management_system.service;


import com.example.contact_management_system.exception.BadRequestException;
import com.example.contact_management_system.model.dto.contactDto.*;
import com.example.contact_management_system.model.entity.Contact;
import com.example.contact_management_system.model.entity.ContactEmail;
import com.example.contact_management_system.model.entity.ContactPhone;
import com.example.contact_management_system.model.entity.User;
import com.example.contact_management_system.repository.ContactRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class ExportImportService {

    private static final Logger logger = LoggerFactory.getLogger(ExportImportService.class);

    @Autowired
    private ContactRepository contactRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private ContactService contactService;

    public ByteArrayOutputStream exportContactsToCSV() throws IOException {
        User currentUser = userService.getCurrentUser();
        logger.info("Exporting contacts to CSV for user: {}", currentUser.getId());

        List<Contact> contacts = contactRepository.findByUserId(
                currentUser.getId(),
                org.springframework.data.domain.Pageable.unpaged()
        ).getContent();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (CSVPrinter printer = new CSVPrinter(new OutputStreamWriter(out),
                CSVFormat.DEFAULT.withHeader("First Name", "Last Name", "Title", "Emails", "Phones"))) {

            for (Contact contact : contacts) {
                String emails = formatEmailsForExport(contact.getEmails());
                String phones = formatPhonesForExport(contact.getPhones());

                printer.printRecord(
                        contact.getFirstName(),
                        contact.getLastName(),
                        contact.getTitle(),
                        emails,
                        phones
                );
            }
        }

        logger.info("Exported {} contacts to CSV", contacts.size());
        return out;
    }

    public ByteArrayOutputStream exportContactsToExcel() throws IOException {
        User currentUser = userService.getCurrentUser();
        logger.info("Exporting contacts to Excel for user: {}", currentUser.getId());

        List<Contact> contacts = contactRepository.findByUserId(
                currentUser.getId(),
                org.springframework.data.domain.Pageable.unpaged()
        ).getContent();

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Contacts");

        // Create header row
        Row headerRow = sheet.createRow(0);
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        String[] headers = {"First Name", "Last Name", "Title", "Emails", "Phones"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Fill data
        int rowNum = 1;
        for (Contact contact : contacts) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(contact.getFirstName());
            row.createCell(1).setCellValue(contact.getLastName());
            row.createCell(2).setCellValue(contact.getTitle() != null ? contact.getTitle() : "");
            row.createCell(3).setCellValue(formatEmailsForExport(contact.getEmails()));
            row.createCell(4).setCellValue(formatPhonesForExport(contact.getPhones()));
        }

        // Auto-size columns
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        workbook.write(out);
        workbook.close();

        logger.info("Exported {} contacts to Excel", contacts.size());
        return out;
    }

    @Transactional
    public int importContactsFromCSV(MultipartFile file) throws IOException {
        User currentUser = userService.getCurrentUser();
        logger.info("Importing contacts from CSV for user: {}", currentUser.getId());

        try (Reader reader = new BufferedReader(new InputStreamReader(file.getInputStream()));
             CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT
                     .withFirstRecordAsHeader()
                     .withIgnoreHeaderCase()
                     .withTrim())) {

            int count = 0;
            for (CSVRecord record : csvParser) {
                try {
                    ContactRequest contactRequest = parseCSVRecord(record);
                    contactService.createContact(contactRequest);
                    count++;
                } catch (Exception e) {
                    logger.warn("Failed to import contact at line {}: {}", record.getRecordNumber(), e.getMessage());
                }
            }

            logger.info("Imported {} contacts from CSV", count);
            return count;
        }
    }

    @Transactional
    public int importContactsFromExcel(MultipartFile file) throws IOException {
        User currentUser = userService.getCurrentUser();
        logger.info("Importing contacts from Excel for user: {}", currentUser.getId());

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            int count = 0;

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                try {
                    ContactRequest contactRequest = parseExcelRow(row);
                    contactService.createContact(contactRequest);
                    count++;
                } catch (Exception e) {
                    logger.warn("Failed to import contact at row {}: {}", i, e.getMessage());
                }
            }

            logger.info("Imported {} contacts from Excel", count);
            return count;
        }
    }

    private ContactRequest parseCSVRecord(CSVRecord record) {
        String firstName = record.get("First Name");
        String lastName = record.get("Last Name");
        String title = record.get("Title");
        String emailsStr = record.get("Emails");
        String phonesStr = record.get("Phones");

        List<EmailDTO> emails = parseEmailsFromImport(emailsStr);
        List<PhoneDTO> phones = parsePhonesFromImport(phonesStr);

        return ContactRequest.builder()
                .firstName(firstName)
                .lastName(lastName)
                .title(title)
                .emails(emails)
                .phones(phones)
                .build();
    }

    private ContactRequest parseExcelRow(Row row) {
        String firstName = getCellValueAsString(row.getCell(0));
        String lastName = getCellValueAsString(row.getCell(1));
        String title = getCellValueAsString(row.getCell(2));
        String emailsStr = getCellValueAsString(row.getCell(3));
        String phonesStr = getCellValueAsString(row.getCell(4));

        List<EmailDTO> emails = parseEmailsFromImport(emailsStr);
        List<PhoneDTO> phones = parsePhonesFromImport(phonesStr);

        return ContactRequest.builder()
                .firstName(firstName)
                .lastName(lastName)
                .title(title)
                .emails(emails)
                .phones(phones)
                .build();
    }

    private String formatEmailsForExport(List<ContactEmail> emails) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < emails.size(); i++) {
            ContactEmail email = emails.get(i);
            sb.append(email.getEmail()).append(" (").append(email.getLabel()).append(")");
            if (i < emails.size() - 1) sb.append("; ");
        }
        return sb.toString();
    }

    private String formatPhonesForExport(List<ContactPhone> phones) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < phones.size(); i++) {
            ContactPhone phone = phones.get(i);
            sb.append(phone.getPhoneNumber()).append(" (").append(phone.getLabel()).append(")");
            if (i < phones.size() - 1) sb.append("; ");
        }
        return sb.toString();
    }

    private List<EmailDTO> parseEmailsFromImport(String emailsStr) {
        List<EmailDTO> emails = new ArrayList<>();
        if (emailsStr != null && !emailsStr.trim().isEmpty()) {
            String[] emailParts = emailsStr.split(";");
            for (String part : emailParts) {
                part = part.trim();
                if (part.contains("(") && part.contains(")")) {
                    int labelStart = part.indexOf("(");
                    int labelEnd = part.indexOf(")");
                    String email = part.substring(0, labelStart).trim();
                    String label = part.substring(labelStart + 1, labelEnd).trim();
                    emails.add(EmailDTO.builder().email(email).label(label).build());
                }
            }
        }
        if (emails.isEmpty()) {
            throw new BadRequestException("At least one email is required");
        }
        return emails;
    }

    private List<PhoneDTO> parsePhonesFromImport(String phonesStr) {
        List<PhoneDTO> phones = new ArrayList<>();
        if (phonesStr != null && !phonesStr.trim().isEmpty()) {
            String[] phoneParts = phonesStr.split(";");
            for (String part : phoneParts) {
                part = part.trim();
                if (part.contains("(") && part.contains(")")) {
                    int labelStart = part.indexOf("(");
                    int labelEnd = part.indexOf(")");
                    String phone = part.substring(0, labelStart).trim();
                    String label = part.substring(labelStart + 1, labelEnd).trim();
                    phones.add(PhoneDTO.builder().phoneNumber(phone).label(label).build());
                }
            }
        }
        if (phones.isEmpty()) {
            throw new BadRequestException("At least one phone number is required");
        }
        return phones;
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default -> "";
        };
    }
}