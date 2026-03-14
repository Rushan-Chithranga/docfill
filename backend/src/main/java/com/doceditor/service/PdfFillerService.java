package com.doceditor.service;

import com.doceditor.model.PatientRecord;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.*;
import com.itextpdf.forms.PdfAcroForm;
import com.itextpdf.forms.fields.PdfFormField;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.Map;

@Service
public class PdfFillerService {

    public byte[] fillForm(MultipartFile template, PatientRecord record) throws IOException {
        try (InputStream is = template.getInputStream();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            PdfReader reader = new PdfReader(is);
            PdfWriter writer = new PdfWriter(out);
            PdfDocument pdfDoc = new PdfDocument(reader, writer);
            PdfAcroForm form = PdfAcroForm.getAcroForm(pdfDoc, true);

            Map<String, String> data = buildFieldMap(record);

            for (Map.Entry<String, PdfFormField> entry : form.getFormFields().entrySet()) {
                String fieldName = entry.getKey().toLowerCase().replace("_", "").replace(" ", "");
                for (Map.Entry<String, String> d : data.entrySet()) {
                    if (d.getKey().toLowerCase().equals(fieldName)) {
                        entry.getValue().setValue(d.getValue());
                        break;
                    }
                }
            }

            form.flattenFields();
            pdfDoc.close();
            return out.toByteArray();
        }
    }

  
    public byte[] generateDefault(PatientRecord record) throws IOException {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(out);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc, PageSize.A4);
            document.setMargins(50, 50, 50, 50);

            PdfFont bold = PdfFontFactory.createFont(com.itextpdf.io.font.constants.StandardFonts.HELVETICA_BOLD);
            PdfFont regular = PdfFontFactory.createFont(com.itextpdf.io.font.constants.StandardFonts.HELVETICA);

            Table header = new Table(UnitValue.createPercentArray(new float[]{70, 30})).useAllAvailableWidth();
            Cell titleCell = new Cell()
                    .add(new Paragraph("Patient Intake Form").setFont(bold).setFontSize(20).setFontColor(ColorConstants.WHITE))
                    .add(new Paragraph("Healthcare Document System").setFont(regular).setFontSize(10).setFontColor(ColorConstants.LIGHT_GRAY))
                    .setBackgroundColor(new com.itextpdf.kernel.colors.DeviceRgb(30, 80, 160))
                    .setPadding(15)
                    .setBorder(Border.NO_BORDER);
            Cell dateCell = new Cell()
                    .add(new Paragraph("Date: " + java.time.LocalDate.now()).setFont(regular).setFontSize(10).setFontColor(ColorConstants.WHITE))
                    .add(new Paragraph("ID: " + safe(record.getPatientId())).setFont(regular).setFontSize(10).setFontColor(ColorConstants.WHITE))
                    .setBackgroundColor(new com.itextpdf.kernel.colors.DeviceRgb(30, 80, 160))
                    .setPadding(15)
                    .setTextAlignment(TextAlignment.RIGHT)
                    .setBorder(Border.NO_BORDER);
            header.addCell(titleCell);
            header.addCell(dateCell);
            document.add(header);
            document.add(new Paragraph("\n"));

            addSectionHeader(document, bold, "Patient Information");
            float[] cols2 = {1, 1};
            Table infoTable = new Table(UnitValue.createPercentArray(cols2)).useAllAvailableWidth();
            addRow(infoTable, bold, regular, "Full Name", record.getFullName());
            addRow(infoTable, bold, regular, "Patient ID", record.getPatientId());
            addRow(infoTable, bold, regular, "Date of Birth", record.getDateOfBirth());
            addRow(infoTable, bold, regular, "Gender", record.getGender());
            addRow(infoTable, bold, regular, "National ID", record.getNationalId());
            addRow(infoTable, bold, regular, "Phone", record.getPhone());
            addRow(infoTable, bold, regular, "Email", record.getEmail());
            addRow(infoTable, bold, regular, "Address", record.getAddress() + (notEmpty(record.getCity()) ? ", " + record.getCity() : ""));
            addRow(infoTable, bold, regular, "Insurance No.", record.getInsuranceNumber());
            addRow(infoTable, bold, regular, "Department", record.getDepartment());
            document.add(infoTable);
            document.add(new Paragraph("\n"));

            addSectionHeader(document, bold, "Medical Information");
            Table medTable = new Table(UnitValue.createPercentArray(cols2)).useAllAvailableWidth();
            addRow(medTable, bold, regular, "Visit Date", record.getVisitDate());
            addRow(medTable, bold, regular, "Attending Doctor", record.getDoctorName());
            addRow(medTable, bold, regular, "Diagnosis", record.getDiagnosis());
            addRow(medTable, bold, regular, "Blood Type", record.getBloodType());
            addRow(medTable, bold, regular, "Allergies", record.getAllergies());
            addRow(medTable, bold, regular, "Prescription", record.getPrescription());
            document.add(medTable);

            if (notEmpty(record.getNotes())) {
                document.add(new Paragraph("\n"));
                addSectionHeader(document, bold, "Clinical Notes");
                document.add(new Paragraph(record.getNotes()).setFont(regular).setFontSize(11)
                        .setPadding(10)
                        .setBackgroundColor(new com.itextpdf.kernel.colors.DeviceRgb(245, 247, 250)));
            }

            document.add(new Paragraph("\n\n"));
            document.add(new Paragraph("This document was generated automatically. Please verify all information.")
                    .setFont(regular).setFontSize(8)
                    .setFontColor(ColorConstants.GRAY)
                    .setTextAlignment(TextAlignment.CENTER));

            document.close();
            return out.toByteArray();
        }
    }


    private void addSectionHeader(Document doc, PdfFont bold, String text) {
        doc.add(new Paragraph(text)
                .setFont(bold).setFontSize(13)
                .setFontColor(new com.itextpdf.kernel.colors.DeviceRgb(30, 80, 160))
                .setBorderBottom(new SolidBorder(
                        new com.itextpdf.kernel.colors.DeviceRgb(30, 80, 160), 1))
                .setPaddingBottom(4)
                .setMarginBottom(6));
    }

    private void addRow(Table table, PdfFont bold, PdfFont regular, String label, String value) {
        table.addCell(new Cell()
                .add(new Paragraph(label).setFont(bold).setFontSize(10))
                .setBackgroundColor(new com.itextpdf.kernel.colors.DeviceRgb(240, 244, 255))
                .setPadding(6)
                .setBorder(new SolidBorder(ColorConstants.LIGHT_GRAY, 0.5f)));
        table.addCell(new Cell()
                .add(new Paragraph(safe(value)).setFont(regular).setFontSize(10))
                .setPadding(6)
                .setBorder(new SolidBorder(ColorConstants.LIGHT_GRAY, 0.5f)));
    }

    private Map<String, String> buildFieldMap(PatientRecord r) {
        return Map.ofEntries(
                Map.entry("patientid", safe(r.getPatientId())),
                Map.entry("firstname", safe(r.getFirstName())),
                Map.entry("lastname", safe(r.getLastName())),
                Map.entry("fullname", safe(r.getFullName())),
                Map.entry("dateofbirth", safe(r.getDateOfBirth())),
                Map.entry("gender", safe(r.getGender())),
                Map.entry("nationalid", safe(r.getNationalId())),
                Map.entry("phone", safe(r.getPhone())),
                Map.entry("email", safe(r.getEmail())),
                Map.entry("address", safe(r.getAddress())),
                Map.entry("city", safe(r.getCity())),
                Map.entry("diagnosis", safe(r.getDiagnosis())),
                Map.entry("doctorname", safe(r.getDoctorName())),
                Map.entry("visitdate", safe(r.getVisitDate())),
                Map.entry("prescription", safe(r.getPrescription())),
                Map.entry("bloodtype", safe(r.getBloodType())),
                Map.entry("allergies", safe(r.getAllergies())),
                Map.entry("notes", safe(r.getNotes())),
                Map.entry("insurancenumber", safe(r.getInsuranceNumber())),
                Map.entry("department", safe(r.getDepartment()))
        );
    }

    private String safe(String s) { return s != null ? s : ""; }
    private boolean notEmpty(String s) { return s != null && !s.trim().isEmpty(); }
}
