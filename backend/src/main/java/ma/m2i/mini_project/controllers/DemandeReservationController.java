package ma.m2i.mini_project.controllers;

import com.opencsv.CSVWriter;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;


import jakarta.servlet.http.HttpServletResponse;
import ma.m2i.mini_project.dto.DemandeReservationDto;
import ma.m2i.mini_project.dto.PersonneResponseDTO;
import ma.m2i.mini_project.dto.SalleDTO;
import ma.m2i.mini_project.entities.DemandeReservation;
import ma.m2i.mini_project.services.DemandeReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.modelmapper.ModelMapper;

import com.opencsv.CSVWriter;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.PrintWriter;
import java.util.List;
import java.io.OutputStream;
@RestController
@RequestMapping("/api/reservations")
public class DemandeReservationController {

    private final DemandeReservationService reservationService;
    private final ModelMapper modelMapper;

    @Autowired
    public DemandeReservationController(DemandeReservationService reservationService, ModelMapper modelMapper) {
        this.reservationService = reservationService;
        this.modelMapper = modelMapper;
    }
    @GetMapping("/prof/{profId}")
    public ResponseEntity<List<DemandeReservationDto>> getReservationsByProf(@PathVariable Long profId) {
        List<DemandeReservationDto> reservations = reservationService.getReservationsByProf(profId);
        return ResponseEntity.ok(reservations);
    }

    @GetMapping
    public ResponseEntity<List<DemandeReservationDto>> getAllReservations() {
        List<DemandeReservationDto> reservations = reservationService.getAllReservations();

        // Convertir les entités en DTO
        List<DemandeReservationDto> reservationDtos = reservations.stream().map(reservation -> {
            DemandeReservationDto dto = new DemandeReservationDto();
            dto.setId(reservation.getId());
            dto.setStatut(reservation.getStatut() != null ? reservation.getStatut().toString() : "enAttente");
            dto.setSalle(reservation.getSalle() != null ? modelMapper.map(reservation.getSalle(), SalleDTO.class) : null);
            dto.setProf(reservation.getProf() != null ? modelMapper.map(reservation.getProf(), PersonneResponseDTO.class) : null);
            return dto;
        }).toList();

        return ResponseEntity.ok(reservationDtos);
    }


    /**
     * Endpoint pour réserver une salle.
     *
     * @param salleId ID de la salle à réserver
     * @param profId  ID du professeur effectuant la réservation
     * @return DTO contenant les détails de la réservation ou un message d'erreur
     */
    @PostMapping("/{salleId}/{profId}")
    public ResponseEntity<?> reserverSalle(@PathVariable Long salleId, @PathVariable Long profId) {
        try {
            DemandeReservationDto reservation = reservationService.reserverSalle(salleId, profId);
            return ResponseEntity.ok(reservation);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Une erreur s'est produite lors de la réservation.");
        }
    }

    @PostMapping("/approve/{reservationId}")
    public ResponseEntity<?> approuverReservation(@PathVariable Long reservationId) {
        try {
            DemandeReservationDto reservation = reservationService.approuverReservation(reservationId);
            return ResponseEntity.ok(reservation);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage()); // Message si la salle est déjà réservée
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage()); // Autres erreurs
        }
    }

    @PostMapping("/reject/{reservationId}")
    public ResponseEntity<?> rejeterReservation(@PathVariable Long reservationId) {
        try {
            DemandeReservationDto reservation = reservationService.rejeterReservation(reservationId);
            return ResponseEntity.ok(reservation);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @GetMapping("/export")
    public void exportReservations(@RequestParam String format, HttpServletResponse response) throws Exception {
        try {
            List<DemandeReservation> reservations = reservationService.getApprovedReservations();

            if (reservations.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NO_CONTENT, "Aucune réservation trouvée.");
                return;
            }

            if ("csv".equalsIgnoreCase(format)) {
                response.setContentType("text/csv");
                response.setHeader("Content-Disposition", "attachment; filename=reservations.csv");

                try (PrintWriter writer = response.getWriter()) {
                    CSVWriter csvWriter = new CSVWriter(writer);
                    csvWriter.writeNext(new String[]{"Numéro de salle", "Professeur", "Date"});
                    for (DemandeReservation res : reservations) {
                        csvWriter.writeNext(new String[]{
                                String.valueOf(res.getSalle().getNumeroSalle()),
                                res.getProf().getNom() + " " + res.getProf().getPrenom(),
                                res.getDate().toString()
                        });
                    }
                    csvWriter.close();
                }
            } else if ("pdf".equalsIgnoreCase(format)) {
                response.setContentType("application/pdf");
                response.setHeader("Content-Disposition", "attachment; filename=reservations.pdf");

                Document document = new Document();
                PdfWriter.getInstance(document, response.getOutputStream());
                document.open();
                document.add(new Paragraph("Liste des réservations approuvées\n\n"));

                PdfPTable table = new PdfPTable(3);
                table.addCell("Numéro de salle");
                table.addCell("Professeur");
                table.addCell("Date");

                for (DemandeReservation res : reservations) {
                    table.addCell(String.valueOf(res.getSalle().getNumeroSalle()));
                    table.addCell(res.getProf().getNom() + " " + res.getProf().getPrenom());
                    table.addCell(res.getDate().toString());
                }
                document.add(table);
                document.close();
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Format non supporté !");
            }
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de l'export : " + e.getMessage());
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erreur lors de la génération du fichier.");
        }
    }



}
