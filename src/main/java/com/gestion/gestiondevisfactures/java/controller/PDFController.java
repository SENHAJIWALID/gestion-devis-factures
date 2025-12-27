package com.gestion.gestiondevisfactures.java.controller;

import com.gestion.gestiondevisfactures.java.entity.Devis;
import com.gestion.gestiondevisfactures.java.entity.Facture;
import com.gestion.gestiondevisfactures.java.service.DevisService;
import com.gestion.gestiondevisfactures.java.service.FactureService;
import com.gestion.gestiondevisfactures.java.service.PDFService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pdf")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PDFController {

    private final PDFService pdfService;
    private final DevisService devisService;
    private final FactureService factureService;

    // GET /api/pdf/devis/{id} - Télécharger devis en PDF
    @GetMapping("/devis/{id}")
    public ResponseEntity<byte[]> telechargerDevisPDF(@PathVariable Long id) {
        return devisService.getDevisById(id)
                .map(devis -> {
                    byte[] pdfBytes = pdfService.genererPDFDevis(devis);

                    return ResponseEntity.ok()
                            .header(HttpHeaders.CONTENT_DISPOSITION,
                                    "attachment; filename=\"devis-" + devis.getNumeroDevis() + ".pdf\"")
                            .contentType(MediaType.APPLICATION_PDF)
                            .body(pdfBytes);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/pdf/facture/{id} - Télécharger facture en PDF
    @GetMapping("/facture/{id}")
    public ResponseEntity<byte[]> telechargerFacturePDF(@PathVariable Long id) {
        return factureService.getFactureById(id)
                .map(facture -> {
                    byte[] pdfBytes = pdfService.genererPDFFacture(facture);

                    return ResponseEntity.ok()
                            .header(HttpHeaders.CONTENT_DISPOSITION,
                                    "attachment; filename=\"facture-" + facture.getNumeroFacture() + ".pdf\"")
                            .contentType(MediaType.APPLICATION_PDF)
                            .body(pdfBytes);
                })
                .orElse(ResponseEntity.notFound().build());
    }
}