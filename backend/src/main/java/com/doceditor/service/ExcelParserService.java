package com.doceditor.service;

import com.doceditor.model.PatientRecord;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

@Service
public class ExcelParserService {

    public List<PatientRecord> parse(MultipartFile file) throws IOException {
        List<PatientRecord> records = new ArrayList<>();

        try (InputStream is = file.getInputStream();
             Workbook workbook = createWorkbook(file.getOriginalFilename(), is)) {

            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null || sheet.getPhysicalNumberOfRows() < 2) {
                return records;
            }

            Row headerRow = sheet.getRow(0);
            Map<String, Integer> headers = new HashMap<>();
            for (Cell cell : headerRow) {
                String h = getCellString(cell).trim().toLowerCase().replace(" ", "").replace("_", "");
                headers.put(h, cell.getColumnIndex());
            }

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || isRowEmpty(row)) continue;

                PatientRecord rec = PatientRecord.builder()
                        .patientId(get(row, headers, "patientid"))
                        .firstName(get(row, headers, "firstname"))
                        .lastName(get(row, headers, "lastname"))
                        .dateOfBirth(get(row, headers, "dateofbirth", "dob", "birthdate"))
                        .gender(get(row, headers, "gender", "sex"))
                        .nationalId(get(row, headers, "nationalid", "national_id", "idnumber"))
                        .phone(get(row, headers, "phone", "phonenumber", "mobile", "tel"))
                        .email(get(row, headers, "email", "emailaddress"))
                        .address(get(row, headers, "address", "streetaddress"))
                        .city(get(row, headers, "city", "town"))
                        .diagnosis(get(row, headers, "diagnosis", "condition"))
                        .doctorName(get(row, headers, "doctorname", "doctor", "physician"))
                        .visitDate(get(row, headers, "visitdate", "date", "appointmentdate"))
                        .prescription(get(row, headers, "prescription", "medications", "medication"))
                        .bloodType(get(row, headers, "bloodtype", "blood", "bloodgroup"))
                        .allergies(get(row, headers, "allergies", "allergy"))
                        .notes(get(row, headers, "notes", "comments", "remarks"))
                        .insuranceNumber(get(row, headers, "insurancenumber", "insurance", "insuranceid"))
                        .department(get(row, headers, "department", "dept", "ward"))
                        .build();

                records.add(rec);
            }
        }
        return records;
    }

    private Workbook createWorkbook(String filename, InputStream is) throws IOException {
        if (filename != null && filename.toLowerCase().endsWith(".xls")) {
            return new HSSFWorkbook(is);
        }
        return new XSSFWorkbook(is);
    }

    private String get(Row row, Map<String, Integer> headers, String... aliases) {
        for (String alias : aliases) {
            String key = alias.toLowerCase().replace(" ", "").replace("_", "");
            Integer idx = headers.get(key);
            if (idx != null) {
                Cell cell = row.getCell(idx);
                if (cell != null) {
                    String val = getCellString(cell).trim();
                    if (!val.isEmpty()) return val;
                }
            }
        }
        return "";
    }

    private String getCellString(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    yield new java.text.SimpleDateFormat("yyyy-MM-dd")
                            .format(cell.getDateCellValue());
                }
                double d = cell.getNumericCellValue();
                if (d == Math.floor(d)) yield String.valueOf((long) d);
                yield String.valueOf(d);
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> {
                try { yield String.valueOf(cell.getStringCellValue()); }
                catch (Exception e) { yield String.valueOf(cell.getNumericCellValue()); }
            }
            default -> "";
        };
    }

    private boolean isRowEmpty(Row row) {
        for (Cell cell : row) {
            if (cell != null && cell.getCellType() != CellType.BLANK
                    && !getCellString(cell).trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
