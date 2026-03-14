package com.doceditor.service;

import com.doceditor.model.PatientRecord;
import com.doceditor.model.ProcessingResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

@Service
public class DocumentProcessingService {

    @Autowired
    private ExcelParserService excelParser;
    @Autowired
    private WordFillerService wordFiller;
    @Autowired
    private PdfFillerService pdfFiller;

    @Value("${app.temp-dir:#{systemProperties['java.io.tmpdir']}/doc-editor}")
    private String tempDir;

    private final Map<String, Path> downloadTokens = new HashMap<>();

    public ProcessingResult process(MultipartFile excelFile,
            MultipartFile templateFile,
            String outputType) {

        List<String> errors = new ArrayList<>();
        int processed = 0;

        try {
            List<PatientRecord> records = excelParser.parse(excelFile);
            if (records.isEmpty()) {
                return ProcessingResult.builder()
                        .success(false)
                        .message("No data rows found in the Excel file.")
                        .build();
            }

            Path outDir = Files.createTempDirectory(Path.of(ensureTempDir()), "output-");

            for (PatientRecord record : records) {
                try {
                    byte[] docBytes;
                    String filename = sanitize(record.getFullName(), record.getPatientId());

                    if ("pdf".equalsIgnoreCase(outputType)) {
                        docBytes = (templateFile != null && !templateFile.isEmpty())
                                ? pdfFiller.fillForm(templateFile, record)
                                : pdfFiller.generateDefault(record);
                        filename += ".pdf";
                    } else {
                        docBytes = (templateFile != null && !templateFile.isEmpty())
                                ? wordFiller.fill(templateFile, record)
                                : wordFiller.generateDefault(record);
                        filename += ".docx";
                    }

                    Files.write(outDir.resolve(filename), docBytes);
                    processed++;
                } catch (Exception e) {
                    errors.add("Row " + (processed + errors.size() + 1)
                            + " (" + record.getFullName() + "): " + e.getMessage());
                }
            }

            if (processed == 0) {
                return ProcessingResult.builder()
                        .success(false)
                        .message("All records failed to process.")
                        .errors(errors)
                        .totalRecords(records.size())
                        .processedRecords(0)
                        .failedRecords(errors.size())
                        .build();
            }

            String token = UUID.randomUUID().toString();
            Path zipPath = Path.of(ensureTempDir(), token + ".zip");
            zipDirectory(outDir, zipPath);
            downloadTokens.put(token, zipPath);

            deleteDirectory(outDir);

            return ProcessingResult.builder()
                    .success(true)
                    .message("Processing complete.")
                    .totalRecords(records.size())
                    .processedRecords(processed)
                    .failedRecords(errors.size())
                    .errors(errors)
                    .downloadToken(token)
                    .outputFileName("documents_" + java.time.LocalDate.now() + ".zip")
                    .outputType("zip")
                    .build();

        } catch (Exception e) {
            return ProcessingResult.builder()
                    .success(false)
                    .message("Processing failed: " + e.getMessage())
                    .errors(List.of(e.getMessage()))
                    .build();
        }
    }

    public Path getDownloadFile(String token) {
        return downloadTokens.get(token);
    }

    public byte[] preview(MultipartFile excelFile, MultipartFile templateFile, String outputType) throws Exception {
        List<PatientRecord> records = excelParser.parse(excelFile);
        if (records.isEmpty()) {
            throw new IllegalArgumentException("No records found.");
        }
        PatientRecord first = records.get(0);

        if ("pdf".equalsIgnoreCase(outputType)) {
            return (templateFile != null && !templateFile.isEmpty())
                    ? pdfFiller.fillForm(templateFile, first)
                    : pdfFiller.generateDefault(first);
        } else {
            return (templateFile != null && !templateFile.isEmpty())
                    ? wordFiller.fill(templateFile, first)
                    : wordFiller.generateDefault(first);
        }
    }

    private String ensureTempDir() throws IOException {
        Path p = Path.of(tempDir);
        Files.createDirectories(p);
        return p.toString();
    }

    private String sanitize(String fullName, String id) {
        String base = (fullName != null && !fullName.isBlank()) ? fullName : "record_" + id;
        return base.trim().replaceAll("[^a-zA-Z0-9_\\-]", "_");
    }

    private void zipDirectory(Path sourceDir, Path zipFile) throws IOException {
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipFile.toFile()))) {
            Files.walk(sourceDir)
                    .filter(Files::isRegularFile)
                    .forEach(file -> {
                        try {
                            ZipEntry entry = new ZipEntry(sourceDir.relativize(file).toString());
                            zos.putNextEntry(entry);
                            Files.copy(file, zos);
                            zos.closeEntry();
                        } catch (IOException e) {
                            throw new UncheckedIOException(e);
                        }
                    });
        }
    }

    private void deleteDirectory(Path dir) throws IOException {
        Files.walk(dir)
                .sorted(Comparator.reverseOrder())
                .forEach(p -> {
                    try {
                        Files.delete(p);
                    } catch (IOException ignored) {
                    }
                });
    }
}
