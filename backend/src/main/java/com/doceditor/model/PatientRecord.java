package com.doceditor.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientRecord {

    private String patientId;
    private String firstName;
    private String lastName;
    private String dateOfBirth;
    private String gender;
    private String nationalId;

    private String phone;
    private String email;
    private String address;
    private String city;

    private String diagnosis;
    private String doctorName;
    private String visitDate;
    private String prescription;
    private String bloodType;
    private String allergies;
    private String notes;

    private String insuranceNumber;
    private String department;

    public String getFullName() {
        return (firstName != null ? firstName : "") + " " + (lastName != null ? lastName : "");
    }
}
