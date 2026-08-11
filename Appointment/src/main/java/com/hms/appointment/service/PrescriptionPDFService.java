package com.hms.appointment.service;

import com.hms.appointment.clients.ProfileClient;
import com.hms.appointment.dto.DoctorName;
import com.hms.appointment.dto.MedicineDTO;
import com.hms.appointment.dto.PrescriptionDTO;
import com.hms.appointment.exception.HMSUException;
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
public class PrescriptionPDFService {

    private final PrescriptionService prescriptionService;

    private final ProfileClient profileClient;

    public byte[] generatePrescription(Long prescriptionId)
            throws HMSUException {

        /*
         * ==========================================
         * GET PRESCRIPTION
         * ==========================================
         */

        PrescriptionDTO prescription =
                prescriptionService.getPrescriptionById(prescriptionId);

        if (prescription == null) {
            throw new HMSUException("PRESCRIPTION_NOT_FOUND");
        }

        System.out.println("==========================================");
        System.out.println("Generating Prescription PDF");
        System.out.println("Prescription ID : " + prescriptionId);
        System.out.println("Patient ID      : " + prescription.getPatientId());
        System.out.println("Doctor ID       : " + prescription.getDoctorId());
        System.out.println("==========================================");


        /*
         * ==========================================
         * GET DOCTOR NAME
         * ==========================================
         */

        String doctorName = "Unknown Doctor";

        if (prescription.getDoctorId() != null) {

            try {

                System.out.println(
                        "Fetching doctor for ID: "
                                + prescription.getDoctorId()
                );

                List<DoctorName> doctors =
                        profileClient.getDoctorsById(
                                List.of(
                                        prescription.getDoctorId()
                                )
                        );

                System.out.println(
                        "Doctor response: " + doctors
                );

                if (doctors != null
                        && !doctors.isEmpty()
                        && doctors.get(0) != null
                        && doctors.get(0).getName() != null
                        && !doctors.get(0).getName().isBlank()) {

                    doctorName =
                            doctors.get(0).getName();

                } else {

                    System.out.println(
                            "Doctor was not found for ID: "
                                    + prescription.getDoctorId()
                    );
                }

            } catch (Exception e) {

                System.out.println(
                        "ERROR while getting doctor name"
                );

                System.out.println(
                        "Doctor ID: "
                                + prescription.getDoctorId()
                );

                e.printStackTrace();
            }
        }


        /*
         * ==========================================
         * GET PATIENT NAME
         * ==========================================
         */

        String patientName = "Unknown Patient";

        if (prescription.getPatientId() != null) {

            try {

                System.out.println(
                        "Fetching patient for ID: "
                                + prescription.getPatientId()
                );

                List<DoctorName> patients =
                        profileClient.getPatientsById(
                                List.of(
                                        prescription.getPatientId()
                                )
                        );

                System.out.println(
                        "Patient response: " + patients
                );

                if (patients != null
                        && !patients.isEmpty()
                        && patients.get(0) != null
                        && patients.get(0).getName() != null
                        && !patients.get(0).getName().isBlank()) {

                    patientName =
                            patients.get(0).getName();

                } else {

                    System.out.println(
                            "Patient was not found for ID: "
                                    + prescription.getPatientId()
                    );
                }

            } catch (Exception e) {

                System.out.println(
                        "ERROR while getting patient name"
                );

                System.out.println(
                        "Patient ID: "
                                + prescription.getPatientId()
                );

                e.printStackTrace();
            }
        }


        /*
         * ==========================================
         * CREATE PDF
         * ==========================================
         */

        ByteArrayOutputStream outputStream =
                new ByteArrayOutputStream();

        Document document =
                new Document();

        try {

            PdfWriter.getInstance(
                    document,
                    outputStream
            );

            document.open();


            /*
             * ==========================================
             * FONTS
             * ==========================================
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

            Font medicineFont =
                    FontFactory.getFont(
                            FontFactory.HELVETICA_BOLD,
                            12
                    );


            /*
             * ==========================================
             * HEADER
             * ==========================================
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


            Paragraph prescriptionTitle =
                    new Paragraph(
                            "Prescription",
                            subTitleFont
                    );

            prescriptionTitle.setAlignment(
                    Element.ALIGN_CENTER
            );

            document.add(
                    prescriptionTitle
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
             * ==========================================
             * PATIENT
             * ==========================================
             */

            document.add(
                    new Paragraph(
                            "Patient     : "
                                    + patientName,
                            normalFont
                    )
            );


            /*
             * ==========================================
             * DOCTOR
             * ==========================================
             */

            document.add(
                    new Paragraph(
                            "Doctor      : "
                                    + doctorName,
                            normalFont
                    )
            );


            /*
             * ==========================================
             * PRESCRIPTION DATE
             * ==========================================
             */

            String prescriptionDate = "-";

            if (prescription.getPrescriptionDate() != null) {

                DateTimeFormatter formatter =
                        DateTimeFormatter.ofPattern(
                                "dd-MMM-yyyy"
                        );

                prescriptionDate =
                        prescription
                                .getPrescriptionDate()
                                .format(formatter);
            }

            document.add(
                    new Paragraph(
                            "Date        : "
                                    + prescriptionDate,
                            normalFont
                    )
            );


            /*
             * ==========================================
             * PRESCRIPTION ID
             * ==========================================
             */

            document.add(
                    new Paragraph(
                            "Prescription: "
                                    + prescriptionId,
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
             * ==========================================
             * MEDICINES
             * ==========================================
             */

            Paragraph medicinesTitle =
                    new Paragraph(
                            "Medicines",
                            subTitleFont
                    );

            medicinesTitle.setAlignment(
                    Element.ALIGN_CENTER
            );

            document.add(
                    medicinesTitle
            );

            document.add(
                    new Paragraph(
                            "--------------------------------"
                    )
            );


            List<MedicineDTO> medicines =
                    prescription.getMedicines();

            if (medicines != null
                    && !medicines.isEmpty()) {

                int number = 1;

                for (MedicineDTO medicine :
                        medicines) {

                    /*
                     * Medicine Name
                     */

                    document.add(
                            new Paragraph(
                                    number
                                            + ". "
                                            + safe(
                                            medicine.getName()
                                    ),
                                    medicineFont
                            )
                    );


                    /*
                     * Type
                     */

                    if (medicine.getType() != null
                            && !medicine.getType().isBlank()) {

                        document.add(
                                new Paragraph(
                                        "   Type        : "
                                                + medicine.getType(),
                                        normalFont
                                )
                        );
                    }


                    /*
                     * Dosage
                     */

                    if (medicine.getDosage() != null
                            && !medicine.getDosage().isBlank()) {

                        document.add(
                                new Paragraph(
                                        "   Dosage      : "
                                                + medicine.getDosage(),
                                        normalFont
                                )
                        );
                    }


                    /*
                     * Frequency
                     */

                    if (medicine.getFrequency() != null
                            && !medicine.getFrequency().isBlank()) {

                        document.add(
                                new Paragraph(
                                        "   Frequency   : "
                                                + medicine.getFrequency(),
                                        normalFont
                                )
                        );
                    }


                    /*
                     * Duration
                     */

                    if (medicine.getDuration() != null) {

                        document.add(
                                new Paragraph(
                                        "   Duration    : "
                                                + medicine.getDuration()
                                                + " days",
                                        normalFont
                                )
                        );
                    }


                    /*
                     * Route
                     */

                    if (medicine.getRoute() != null
                            && !medicine.getRoute().isBlank()) {

                        document.add(
                                new Paragraph(
                                        "   Route       : "
                                                + medicine.getRoute(),
                                        normalFont
                                )
                        );
                    }


                    /*
                     * Instructions
                     */

                    if (medicine.getInstructions() != null
                            && !medicine.getInstructions().isBlank()) {

                        document.add(
                                new Paragraph(
                                        "   Instructions: "
                                                + medicine.getInstructions(),
                                        normalFont
                                )
                        );
                    }


                    document.add(
                            new Paragraph(" ")
                    );

                    number++;
                }

            } else {

                document.add(
                        new Paragraph(
                                "No medicines prescribed.",
                                normalFont
                        )
                );
            }


            document.add(
                    new Paragraph(
                            "--------------------------------"
                    )
            );


            /*
             * ==========================================
             * NOTES
             * ==========================================
             */

            if (prescription.getNotes() != null
                    && !prescription
                    .getNotes()
                    .isBlank()) {

                document.add(
                        new Paragraph(
                                "Notes:",
                                medicineFont
                        )
                );

                document.add(
                        new Paragraph(
                                prescription.getNotes(),
                                normalFont
                        )
                );

                document.add(
                        new Paragraph(" ")
                );
            }


            /*
             * ==========================================
             * FOOTER
             * ==========================================
             */

            document.add(
                    new Paragraph(
                            "================================"
                    )
            );

            document.add(
                    new Paragraph(
                            "PULSE"
                    )
            );


            /*
             * ==========================================
             * CLOSE PDF
             * ==========================================
             */

            document.close();

            System.out.println(
                    "Prescription PDF generated successfully."
            );

            return outputStream.toByteArray();

        } catch (Exception e) {

            e.printStackTrace();

            throw new HMSUException(
                    "ERROR_GENERATING_PRESCRIPTION"
            );
        }
    }


    /*
     * ==========================================
     * SAFE VALUE
     * ==========================================
     */

    private String safe(Object value) {

        if (value == null) {
            return "-";
        }

        return value.toString();
    }
}