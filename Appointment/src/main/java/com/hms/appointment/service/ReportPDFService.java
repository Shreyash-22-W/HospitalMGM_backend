package com.hms.appointment.service;

import com.hms.appointment.dto.DoctorName;
import com.hms.appointment.dto.RecordDetails;
import com.hms.appointment.entity.ApRecord;
import com.hms.appointment.exception.HMSUException;
import com.hms.appointment.repository.ApRecordRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportPDFService {

    private final ApRecordRepository apRecordRepository;

    private final com.hms.appointment.clients.ProfileClient profileClient;


    public byte[] generateReport(Long recordId) throws HMSUException {

        System.out.println("======================================");
        System.out.println("Generating PDF for Record ID: " + recordId);
        System.out.println("======================================");

        try {

            /*
             * 1. Get ApRecord from database
             */
            ApRecord apRecord = apRecordRepository
                    .findById(recordId)
                    .orElseThrow(() ->
                            new HMSUException(
                                    "APPOINTMENT_RECORD_NOT_FOUND"
                            )
                    );


            System.out.println(
                    "ApRecord found: " + apRecord.getId()
            );


            /*
             * 2. Convert entity to RecordDetails
             */
            RecordDetails record =
                    apRecord.toRecordDetails();


            System.out.println(
                    "Patient ID: " + record.getPatientId()
            );

            System.out.println(
                    "Doctor ID: " + record.getDoctorId()
            );

            System.out.println(
                    "Diagnosis: " + record.getDiagnosis()
            );

            System.out.println(
                    "Created At: " + record.getCreatedAt()
            );


            /*
             * 3. Get Doctor Name
             */
            String doctorName = "Unknown Doctor";

            if (record.getDoctorId() != null) {

                try {

                    List<DoctorName> doctors =
                            profileClient.getDoctorsById(
                                    List.of(record.getDoctorId())
                            );

                    if (doctors != null
                            && !doctors.isEmpty()
                            && doctors.get(0) != null
                            && doctors.get(0).getName() != null) {

                        doctorName =
                                doctors.get(0).getName();
                    }

                } catch (Exception e) {

                    /*
                     * If Profile service fails,
                     * don't stop PDF generation.
                     */
                    System.out.println(
                            "Could not get doctor name: "
                                    + e.getMessage()
                    );
                }
            }


            /*
             * 4. Create PDF
             */
            ByteArrayOutputStream outputStream =
                    new ByteArrayOutputStream();


            Document document =
                    new Document();


            PdfWriter.getInstance(
                    document,
                    outputStream
            );


            document.open();


            /*
             * ==============================
             * FONTS
             * ==============================
             */

            Font titleFont =
                    FontFactory.getFont(
                            FontFactory.HELVETICA_BOLD,
                            20
                    );


            Font subTitleFont =
                    FontFactory.getFont(
                            FontFactory.HELVETICA_BOLD,
                            14
                    );


            Font normalFont =
                    FontFactory.getFont(
                            FontFactory.HELVETICA,
                            11
                    );


            /*
             * ==============================
             * PULSE
             * ==============================
             */

            Paragraph pulse =
                    new Paragraph(
                            "PULSE",
                            titleFont
                    );

            pulse.setAlignment(
                    Element.ALIGN_CENTER
            );

            document.add(pulse);


            Paragraph medicalReport =
                    new Paragraph(
                            "Medical Report",
                            subTitleFont
                    );

            medicalReport.setAlignment(
                    Element.ALIGN_CENTER
            );

            document.add(medicalReport);


            document.add(
                    new Paragraph(" ")
            );


            /*
             * LINE
             */
            document.add(
                    new Paragraph(
                            "================================"
                    )
            );


            /*
             * ==============================
             * DOCTOR
             * ==============================
             */

            document.add(
                    new Paragraph(
                            "Doctor      : "
                                    + doctorName,
                            normalFont
                    )
            );


            /*
             * ==============================
             * DIAGNOSIS
             * ==============================
             */

            document.add(
                    new Paragraph(
                            "Diagnosis   : "
                                    + safe(
                                    record.getDiagnosis()
                            ),
                            normalFont
                    )
            );


            /*
             * ==============================
             * DATE
             * ==============================
             */

            String date = "-";


            if (record.getCreatedAt() != null) {

                DateTimeFormatter formatter =
                        DateTimeFormatter.ofPattern(
                                "dd-MMM-yyyy"
                        );

                date =
                        record.getCreatedAt()
                                .format(formatter);
            }


            document.add(
                    new Paragraph(
                            "Date        : "
                                    + date,
                            normalFont
                    )
            );


            document.add(
                    new Paragraph(" ")
            );


            document.add(
                    new Paragraph(
                            "================================"
                    )
            );


            /*
             * ==============================
             * PATIENT REPORT
             * ==============================
             */

            Paragraph patientReport =
                    new Paragraph(
                            "Patient Report",
                            subTitleFont
                    );


            patientReport.setAlignment(
                    Element.ALIGN_CENTER
            );


            document.add(patientReport);


            document.add(
                    new Paragraph(
                            "================================"
                    )
            );


            /*
             * PATIENT ID
             */

            document.add(
                    new Paragraph(
                            "Patient ID  : "
                                    + safe(
                                    record.getPatientId()
                            ),
                            normalFont
                    )
            );


            /*
             * APPOINTMENT ID
             */

            document.add(
                    new Paragraph(
                            "Appointment : "
                                    + safe(
                                    record.getAppointmentId()
                            ),
                            normalFont
                    )
            );


            /*
             * SYMPTOMS
             */

            if (record.getSymptoms() != null
                    && !record.getSymptoms().isEmpty()) {

                document.add(
                        new Paragraph(
                                "Symptoms    : "
                                        + String.join(
                                        ", ",
                                        record.getSymptoms()
                                ),
                                normalFont
                        )
                );
            }


            /*
             * TESTS
             */

            if (record.getTests() != null
                    && !record.getTests().isEmpty()) {

                document.add(
                        new Paragraph(
                                "Tests       : "
                                        + String.join(
                                        ", ",
                                        record.getTests()
                                ),
                                normalFont
                        )
                );
            }


            /*
             * NOTES
             */

            if (record.getNotes() != null
                    && !record.getNotes().isBlank()) {

                document.add(
                        new Paragraph(
                                "Notes       : "
                                        + record.getNotes(),
                                normalFont
                        )
                );
            }


            /*
             * REFERRAL
             */

            if (record.getReferral() != null
                    && !record.getReferral().isBlank()) {

                document.add(
                        new Paragraph(
                                "Referral    : "
                                        + record.getReferral(),
                                normalFont
                        )
                );
            }


            /*
             * FOLLOW UP
             */

            if (record.getFollowUpDate() != null) {

                document.add(
                        new Paragraph(
                                "Follow Up   : "
                                        + record.getFollowUpDate(),
                                normalFont
                        )
                );
            }


            document.add(
                    new Paragraph(" ")
            );


            document.add(
                    new Paragraph(
                            "================================"
                    )
            );


            /*
             * Close PDF
             */

            document.close();


            System.out.println(
                    "PDF generated successfully"
            );


            return outputStream.toByteArray();


        } catch (HMSUException e) {

            throw e;

        } catch (Exception e) {

            e.printStackTrace();

            throw new HMSUException(
                    "ERROR_GENERATING_MEDICAL_REPORT"
            );
        }
    }


    private String safe(Object value) {

        if (value == null) {
            return "-";
        }

        return value.toString();
    }
}