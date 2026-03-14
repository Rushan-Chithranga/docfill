# DocFill – Automatic Document Editing Tool

> **Automate bulk filling of Word and PDF forms from Excel patient data — reducing 13+ hours of manual entry to under 30 seconds.**

---

## Why This Project Exists

Healthcare professionals spend enormous amounts of time copying the same patient information — names, diagnoses, prescriptions, insurance numbers — into Word and PDF forms, one record at a time. This is:

- **Slow** — a single clerk filling 200 forms takes 13+ hours
- **Error-prone** — manual copy-paste causes wrong prescriptions, mismatched patient data
- **Wasteful** — takes clinicians and admin staff away from actual patient care

**DocFill solves this.** Upload one Excel file with all your patient records, optionally attach a Word or PDF template, click Generate — and get a fully filled document for every patient, bundled in a ZIP, in seconds.

---

## How It Works

```
1. Upload Excel  →  2. Choose Template  →  3. Select Output  →  4. Download ZIP
   (.xlsx data)        (.docx or PDF)         (PDF or Word)        (1 file/patient)
```

The backend reads each row of the Excel file as a patient record, then:
- **Word templates** — replaces `{{placeholder}}` tags throughout the document
- **PDF AcroForms** — fills form fields by matching field names to column names
- **No template** — auto-generates a clean, styled patient intake form from scratch

All output files are zipped and returned via a download token.

---

## Tech Stack

| Layer | Technology | Purpose |
|-------|-----------|---------|
| Backend | Java 17 + Spring Boot 3.2 | REST API, file handling, orchestration |
| Excel Parsing | Apache POI 5.2.5 | Reads `.xlsx` / `.xls`, maps columns to schema |
| Word Filling | Apache POI XWPF | Replaces `{{placeholders}}` in `.docx` templates |
| PDF Generation | iText 7.2.5 | Fills AcroForms; generates styled PDFs from scratch |
| Frontend | React 18 + Axios | Drag-and-drop UI, progress bar, results display |
| File Upload | react-dropzone | Drop zones for Excel and template files |
| Build | Maven + npm | Backend JAR; frontend static build |

---

## Quick Start

### Prerequisites
- Java 17+
- Maven 3.8+
- Node.js 18+

### 1. Start the Backend

```bash
cd backend
mvn spring-boot:run
# Runs on http://localhost:8080
```

### 2. Start the Frontend

```bash
cd frontend
npm install
npm start
# Runs on http://localhost:3000
```

> **Port 8080 already in use?**
> ```bash
> sudo fuser -k 8080/tcp
> ```

> **`npm start` fails with ENOSPC?**
> ```bash
> echo fs.inotify.max_user_watches=524288 | sudo tee -a /etc/sysctl.conf && sudo sysctl -p
> ```

---

## Excel Data Schema

Your Excel file's **first row must be column headers**. Names are matched case-insensitively. Common aliases are also recognised (e.g. `dob`, `birthDate` for `dateOfBirth`).

### Required columns
| Column | Description |
|--------|-------------|
| `patientId` | Unique patient identifier |
| `firstName` | Patient first name |
| `lastName` | Patient last name |
| `dateOfBirth` | Date of birth (any format) |
| `gender` | Gender |

### Optional columns
`nationalId` · `phone` · `email` · `address` · `city` · `diagnosis` · `doctorName` · `visitDate` · `prescription` · `bloodType` · `allergies` · `notes` · `insuranceNumber` · `department`

---

## Document Templates

### Word Templates (`.docx`)

Place `{{placeholder}}` tags anywhere in your Word file — paragraphs, tables, headers, footers. DocFill replaces every tag with the patient's data.

```
Patient Name:  {{fullName}}
Date of Birth: {{dateOfBirth}}
Attending:     {{doctorName}}
Visit Date:    {{visitDate}}
Diagnosis:     {{diagnosis}}
Prescription:  {{prescription}}
Insurance No:  {{insuranceNumber}}
```

See `sample-data/WORD_TEMPLATE_GUIDE.txt` for the full placeholder list.

### PDF AcroForms

Upload a PDF with form fields. Field names must match column names (case-insensitive). DocFill fills each field and flattens the form for printing.

### Auto-Generated Documents

If no template is uploaded, DocFill generates a professional patient intake form automatically — header bar, two-column info grid, medical section, and clinical notes block.

---

## API Reference

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/documents/process` | Process full batch → returns download token |
| `POST` | `/api/documents/preview` | Preview first record → returns file bytes |
| `GET` | `/api/documents/download/{token}` | Download the generated ZIP archive |
| `GET` | `/api/documents/schema` | Returns expected column schema as JSON |
| `GET` | `/api/documents/health` | Health check |

### Process request (`multipart/form-data`)

| Parameter | Required | Description |
|-----------|----------|-------------|
| `excelFile` | ✅ Required | `.xlsx` or `.xls` patient data file |
| `templateFile` | Optional | `.docx` with `{{placeholders}}` or PDF AcroForm |
| `outputType` | Optional | `"pdf"` (default) or `"docx"` |

---

## Configuration

`backend/src/main/resources/application.properties`:

```properties
server.port=8080
spring.servlet.multipart.max-file-size=50MB
app.cors.allowed-origins=http://localhost:3000
app.temp-dir=/tmp/doc-editor
```

---

## Running Tests

```bash
cd backend
mvn test
```

Covers: Excel parsing (required fields, optional fields, empty rows), REST endpoints (health, schema, process, download).

---

## Project Structure

```
doc-editor/
├── backend/
│   ├── pom.xml
│   └── src/main/java/com/doceditor/
│       ├── controller/
│       │   ├── DocumentController.java
│       │   └── GlobalExceptionHandler.java
│       ├── model/
│       │   ├── PatientRecord.java          ← fixed schema
│       │   └── ProcessingResult.java
│       └── service/
│           ├── ExcelParserService.java     ← reads .xlsx / .xls
│           ├── WordFillerService.java      ← fills {{placeholders}}
│           ├── PdfFillerService.java       ← generates / fills PDFs
│           └── DocumentProcessingService.java  ← orchestrates + zips
├── frontend/
│   └── src/
│       ├── App.jsx
│       ├── components/
│       │   ├── DropZone.jsx
│       │   ├── ResultsPanel.jsx
│       │   └── SchemaPanel.jsx
│       └── services/api.js
└── sample-data/
    ├── patients_test_data.xlsx     ← 10 sample patient records
    └── WORD_TEMPLATE_GUIDE.txt     ← placeholder reference
```

---

## Deployment

### Backend — Executable JAR

```bash
cd backend
mvn clean package
java -jar target/doc-editor-1.0.0.jar
```

### Frontend — Production Build

```bash
cd frontend
npm run build
# Serve the build/ folder with nginx or any static host
```

For production, update `app.cors.allowed-origins` in `application.properties` to your frontend domain.
