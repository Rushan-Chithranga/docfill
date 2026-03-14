package com.doceditor.model;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessingResult {
    private boolean success;
    private String message;
    private int totalRecords;
    private int processedRecords;
    private int failedRecords;
    private List<String> errors;
    private String downloadToken; 
    private String outputFileName;
    private String outputType; 
}
