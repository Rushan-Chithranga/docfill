package com.doceditor.service;

import com.doceditor.model.PatientRecord;
import org.apache.poi.xssf.usermodel.*;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ExcelParserServiceTest {

    private final ExcelParserService parser = new ExcelParserService();

    @Test
    void parsesRequiredFields() throws Exception {
        byte[] xlsx = buildXlsx(new String[][]{
                {"patientId", "firstName", "lastName", "dateOfBirth", "gender"},
                {"P001", "Sara", "Johnson", "1985-03-12", "Female"}
        });

        MockMultipartFile file = new MockMultipartFile(
                "file", "test.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                xlsx);

        List<PatientRecord> records = parser.parse(file);

        assertThat(records).hasSize(1);
        PatientRecord r = records.get(0);
        assertThat(r.getPatientId()).isEqualTo("P001");
        assertThat(r.getFirstName()).isEqualTo("Sara");
        assertThat(r.getLastName()).isEqualTo("Johnson");
        assertThat(r.getDateOfBirth()).isEqualTo("1985-03-12");
        assertThat(r.getGender()).isEqualTo("Female");
        assertThat(r.getFullName()).isEqualTo("Sara Johnson");
    }

    @Test
    void parsesOptionalFields() throws Exception {
        byte[] xlsx = buildXlsx(new String[][]{
                {"patientId", "firstName", "lastName", "dateOfBirth", "gender", "diagnosis", "doctorName"},
                {"P002", "Kamal", "Silva", "1972-07-28", "Male", "Diabetes", "Dr. Perera"}
        });

        MockMultipartFile file = new MockMultipartFile(
                "file", "test.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                xlsx);

        List<PatientRecord> records = parser.parse(file);
        assertThat(records.get(0).getDiagnosis()).isEqualTo("Diabetes");
        assertThat(records.get(0).getDoctorName()).isEqualTo("Dr. Perera");
    }

    @Test
    void skipsEmptyRows() throws Exception {
        byte[] xlsx = buildXlsx(new String[][]{
                {"patientId", "firstName", "lastName", "dateOfBirth", "gender"},
                {"P001", "Sara", "Johnson", "1985-03-12", "Female"},
                {"", "", "", "", ""},
                {"P002", "Kamal", "Silva", "1972-07-28", "Male"}
        });

        MockMultipartFile file = new MockMultipartFile(
                "file", "test.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                xlsx);

        List<PatientRecord> records = parser.parse(file);
        assertThat(records).hasSize(2);
    }

    @Test
    void returnsEmptyListForHeaderOnlyFile() throws Exception {
        byte[] xlsx = buildXlsx(new String[][]{
                {"patientId", "firstName", "lastName", "dateOfBirth", "gender"}
        });

        MockMultipartFile file = new MockMultipartFile(
                "file", "test.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                xlsx);

        List<PatientRecord> records = parser.parse(file);
        assertThat(records).isEmpty();
    }

    // ------------------------------------------------------------------ helpers

    private byte[] buildXlsx(String[][] data) throws Exception {
        try (XSSFWorkbook wb = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            XSSFSheet sheet = wb.createSheet("Sheet1");
            for (int i = 0; i < data.length; i++) {
                XSSFRow row = sheet.createRow(i);
                for (int j = 0; j < data[i].length; j++) {
                    row.createCell(j).setCellValue(data[i][j]);
                }
            }
            wb.write(out);
            return out.toByteArray();
        }
    }
}
