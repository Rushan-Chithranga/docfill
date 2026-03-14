package com.doceditor.service;

import com.doceditor.model.PatientRecord;
import org.apache.poi.xwpf.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.lang.reflect.Field;
import java.util.*;

@Service
public class WordFillerService {

    public byte[] fill(MultipartFile template, PatientRecord record) throws IOException {
        try (InputStream is = template.getInputStream();
             XWPFDocument doc = new XWPFDocument(is);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Map<String, String> replacements = buildReplacementMap(record);

            for (XWPFParagraph para : doc.getParagraphs()) {
                replaceParagraph(para, replacements);
            }

            // Replace in tables
            for (XWPFTable table : doc.getTables()) {
                for (XWPFTableRow row : table.getRows()) {
                    for (XWPFTableCell cell : row.getTableCells()) {
                        for (XWPFParagraph para : cell.getParagraphs()) {
                            replaceParagraph(para, replacements);
                        }
                    }
                }
            }

            for (XWPFHeader header : doc.getHeaderList()) {
                for (XWPFParagraph para : header.getParagraphs()) {
                    replaceParagraph(para, replacements);
                }
            }
            for (XWPFFooter footer : doc.getFooterList()) {
                for (XWPFParagraph para : footer.getParagraphs()) {
                    replaceParagraph(para, replacements);
                }
            }

            doc.write(out);
            return out.toByteArray();
        }
    }

    public byte[] generateDefault(PatientRecord record) throws IOException {
        try (XWPFDocument doc = new XWPFDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            XWPFParagraph title = doc.createParagraph();
            title.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun titleRun = title.createRun();
            titleRun.setText("Patient Intake Form");
            titleRun.setBold(true);
            titleRun.setFontSize(20);
            titleRun.addBreak();

            XWPFParagraph sub = doc.createParagraph();
            sub.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun subRun = sub.createRun();
            subRun.setText("Generated: " + java.time.LocalDate.now());
            subRun.setFontSize(10);
            subRun.addBreak();
            subRun.addBreak();

            XWPFTable table = doc.createTable(10, 2);
            table.setWidth("100%");

            String[][] rows = {
                {"Patient ID", record.getPatientId()},
                {"Full Name", record.getFullName()},
                {"Date of Birth", record.getDateOfBirth()},
                {"Gender", record.getGender()},
                {"National ID", record.getNationalId()},
                {"Phone", record.getPhone()},
                {"Email", record.getEmail()},
                {"Address", record.getAddress() + (record.getCity() != null && !record.getCity().isEmpty() ? ", " + record.getCity() : "")},
                {"Insurance No.", record.getInsuranceNumber()},
                {"Department", record.getDepartment()}
            };

            for (int i = 0; i < rows.length; i++) {
                XWPFTableRow tableRow = table.getRow(i);
                XWPFRun labelRun = tableRow.getCell(0).getParagraphs().get(0).createRun();
                labelRun.setText(rows[i][0]);
                labelRun.setBold(true);
                XWPFRun valueRun = tableRow.getCell(1).getParagraphs().get(0).createRun();
                valueRun.setText(rows[i][1] != null ? rows[i][1] : "");
            }

            doc.createParagraph().createRun().addBreak();

            addSection(doc, "Medical Information");
            addField(doc, "Visit Date", record.getVisitDate());
            addField(doc, "Attending Doctor", record.getDoctorName());
            addField(doc, "Diagnosis", record.getDiagnosis());
            addField(doc, "Blood Type", record.getBloodType());
            addField(doc, "Allergies", record.getAllergies());
            addField(doc, "Prescription", record.getPrescription());
            addField(doc, "Notes", record.getNotes());

            doc.write(out);
            return out.toByteArray();
        }
    }


    private void addSection(XWPFDocument doc, String title) {
        XWPFParagraph p = doc.createParagraph();
        p.setSpacingBefore(200);
        XWPFRun run = p.createRun();
        run.setText(title);
        run.setBold(true);
        run.setFontSize(13);
        run.addBreak();
    }

    private void addField(XWPFDocument doc, String label, String value) {
        XWPFParagraph p = doc.createParagraph();
        XWPFRun labelRun = p.createRun();
        labelRun.setText(label + ": ");
        labelRun.setBold(true);
        XWPFRun valueRun = p.createRun();
        valueRun.setText(value != null ? value : "");
    }

    private void replaceParagraph(XWPFParagraph para, Map<String, String> replacements) {
        String fullText = para.getRuns().stream()
                .map(r -> r.getText(0) != null ? r.getText(0) : "")
                .reduce("", String::concat);

        if (!fullText.contains("{{")) return;

        String replaced = fullText;
        for (Map.Entry<String, String> entry : replacements.entrySet()) {
            replaced = replaced.replaceAll("(?i)\\{\\{" + entry.getKey() + "\\}\\}", entry.getValue());
        }

        if (!replaced.equals(fullText)) {
            for (int i = 0; i < para.getRuns().size(); i++) {
                para.getRuns().get(i).setText("", 0);
            }
            if (!para.getRuns().isEmpty()) {
                para.getRuns().get(0).setText(replaced, 0);
            }
        }
    }

    private Map<String, String> buildReplacementMap(PatientRecord r) {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("patientId", safe(r.getPatientId()));
        m.put("firstName", safe(r.getFirstName()));
        m.put("lastName", safe(r.getLastName()));
        m.put("fullName", safe(r.getFullName()));
        m.put("dateOfBirth", safe(r.getDateOfBirth()));
        m.put("dob", safe(r.getDateOfBirth()));
        m.put("gender", safe(r.getGender()));
        m.put("nationalId", safe(r.getNationalId()));
        m.put("phone", safe(r.getPhone()));
        m.put("email", safe(r.getEmail()));
        m.put("address", safe(r.getAddress()));
        m.put("city", safe(r.getCity()));
        m.put("diagnosis", safe(r.getDiagnosis()));
        m.put("doctorName", safe(r.getDoctorName()));
        m.put("visitDate", safe(r.getVisitDate()));
        m.put("prescription", safe(r.getPrescription()));
        m.put("bloodType", safe(r.getBloodType()));
        m.put("allergies", safe(r.getAllergies()));
        m.put("notes", safe(r.getNotes()));
        m.put("insuranceNumber", safe(r.getInsuranceNumber()));
        m.put("department", safe(r.getDepartment()));
        return m;
    }

    private String safe(String s) { return s != null ? s : ""; }
}
