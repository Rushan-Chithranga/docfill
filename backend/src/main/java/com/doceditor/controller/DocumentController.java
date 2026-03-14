package com.doceditor.controller;

import com.doceditor.model.ProcessingResult;
import com.doceditor.service.DocumentProcessingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    @Autowired
    private DocumentProcessingService processingService;

    @PostMapping("/process")
    public ResponseEntity<ProcessingResult> process(
            @RequestParam("excelFile") MultipartFile excelFile,
            @RequestParam(value = "templateFile", required = false) MultipartFile templateFile,
            @RequestParam(value = "outputType", defaultValue = "docx") String outputType) {

        if (excelFile == null || excelFile.isEmpty()) {
            return ResponseEntity.badRequest().body(
                    ProcessingResult.builder()
                            .success(false)
                            .message("Excel file is required.")
                            .build());
        }

        ProcessingResult result = processingService.process(excelFile, templateFile, outputType);
        HttpStatus status = result.isSuccess() ? HttpStatus.OK : HttpStatus.UNPROCESSABLE_ENTITY;
        return ResponseEntity.status(status).body(result);
    }

 
    @PostMapping("/preview")
    public ResponseEntity<byte[]> preview(
            @RequestParam("excelFile") MultipartFile excelFile,
            @RequestParam(value = "templateFile", required = false) MultipartFile templateFile,
            @RequestParam(value = "outputType", defaultValue = "pdf") String outputType) {

        try {
            byte[] bytes = processingService.preview(excelFile, templateFile, outputType);
            MediaType mediaType = "pdf".equalsIgnoreCase(outputType)
                    ? MediaType.APPLICATION_PDF
                    : MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");

            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=preview." + outputType)
                    .body(bytes);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }


    @GetMapping("/download/{token}")
    public ResponseEntity<Resource> download(@PathVariable String token) {
        Path file = processingService.getDownloadFile(token);
        if (file == null || !file.toFile().exists()) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(file);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/zip"))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=documents_export.zip")
                .body(resource);
    }

   
    @GetMapping("/schema")
    public ResponseEntity<?> schema() {
        return ResponseEntity.ok(java.util.Map.of(
                "required", java.util.List.of("patientId", "firstName", "lastName", "dateOfBirth", "gender"),
                "optional", java.util.List.of(
                        "nationalId", "phone", "email", "address", "city",
                        "diagnosis", "doctorName", "visitDate", "prescription",
                        "bloodType", "allergies", "notes", "insuranceNumber", "department"
                ),
                "templatePlaceholders", "Use {{fieldName}} in Word templates, e.g. {{fullName}}, {{diagnosis}}",
                "pdfForms", "PDF form field names must match column names (case-insensitive)"
        ));
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }
}
