package com.doceditor.controller;

import com.doceditor.service.ExcelParserService;
import com.doceditor.service.DocumentProcessingService;
import org.apache.poi.xssf.usermodel.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.io.ByteArrayOutputStream;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DocumentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void healthEndpointReturnsOk() throws Exception {
        mockMvc.perform(get("/api/documents/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("OK"));
    }

    @Test
    void schemaEndpointReturnsFields() throws Exception {
        mockMvc.perform(get("/api/documents/schema"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.required").isArray())
                .andExpect(jsonPath("$.optional").isArray());
    }

    @Test
    void processMissingExcelReturnsBadRequest() throws Exception {
        mockMvc.perform(multipart("/api/documents/process"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void processValidExcelGeneratesPdf() throws Exception {
        byte[] xlsx = buildSampleXlsx();
        MockMultipartFile excel = new MockMultipartFile(
                "excelFile", "patients.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                xlsx);

        mockMvc.perform(multipart("/api/documents/process")
                        .file(excel)
                        .param("outputType", "pdf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.processedRecords").value(2))
                .andExpect(jsonPath("$.downloadToken").isNotEmpty());
    }

    @Test
    void processValidExcelGeneratesDocx() throws Exception {
        byte[] xlsx = buildSampleXlsx();
        MockMultipartFile excel = new MockMultipartFile(
                "excelFile", "patients.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                xlsx);

        mockMvc.perform(multipart("/api/documents/process")
                        .file(excel)
                        .param("outputType", "docx"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.totalRecords").value(2));
    }

    @Test
    void downloadEndpointReturns404ForUnknownToken() throws Exception {
        mockMvc.perform(get("/api/documents/download/nonexistent-token-123"))
                .andExpect(status().isNotFound());
    }

    // ------------------------------------------------------------------ helpers

    private byte[] buildSampleXlsx() throws Exception {
        String[][] data = {
                {"patientId","firstName","lastName","dateOfBirth","gender","diagnosis","doctorName","visitDate"},
                {"P001","Sara","Johnson","1985-03-12","Female","Hypertension","Dr. Perera","2025-01-15"},
                {"P002","Kamal","Silva","1972-07-28","Male","Diabetes","Dr. Fernando","2025-01-16"}
        };
        try (XSSFWorkbook wb = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            XSSFSheet sheet = wb.createSheet();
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
