package com.gestion.gestiondevisfactures.java.service;

import com.gestion.gestiondevisfactures.java.entity.Devis;
import com.gestion.gestiondevisfactures.java.entity.Facture;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
public class PDFService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Générer un PDF pour un devis
    public byte[] genererPDFDevis(Devis devis) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            // En-tête
            document.add(new Paragraph("DEVIS N° " + devis.getNumeroDevis())
                    .setBold()
                    .setFontSize(18)
                    .setTextAlignment(TextAlignment.CENTER));

            document.add(new Paragraph("Date: " + devis.getDateCreation().format(DATE_FORMATTER)));
            document.add(new Paragraph("Validité jusqu'au: " + devis.getDateValidite().format(DATE_FORMATTER)));

            // Client
            if (devis.getClient() != null) {
                document.add(new Paragraph("\nCLIENT:")
                        .setBold());
                document.add(new Paragraph(devis.getClient().getNom()));
                document.add(new Paragraph(devis.getClient().getEmail()));
                document.add(new Paragraph(devis.getClient().getTelephone()));
                if (devis.getClient().getAdresse() != null) {
                    document.add(new Paragraph(devis.getClient().getAdresse()));
                }
            }

            // Tableau des articles
            document.add(new Paragraph("\nARTICLES:")
                    .setBold());

            Table table = new Table(UnitValue.createPercentArray(new float[]{5, 30, 10, 10, 15}));
            table.setWidth(UnitValue.createPercentValue(100));

            // En-tête du tableau
            table.addHeaderCell("Réf.");
            table.addHeaderCell("Description");
            table.addHeaderCell("Qté");
            table.addHeaderCell("Prix U.");
            table.addHeaderCell("Total HT");

            // Lignes du tableau
            for (var detail : devis.getDetails()) {
                table.addCell(detail.getProduit().getId().toString());
                table.addCell(detail.getProduit().getNom() +
                        (detail.getDescription() != null ? "\n" + detail.getDescription() : ""));
                table.addCell(detail.getQuantite().toString());
                table.addCell(String.format("%.2f MAD", detail.getPrixUnitaire()));
                table.addCell(String.format("%.2f MAD", detail.getTotalHT()));
            }

            document.add(table);

            // Remise si applicable
            if (devis.getRemise() != null && devis.getRemise().compareTo(BigDecimal.ZERO) > 0) {
                document.add(new Paragraph("Remise: " + devis.getRemise() + "%")
                        .setTextAlignment(TextAlignment.RIGHT));
            }

            // Totaux
            document.add(new Paragraph("\n"));
            document.add(new Paragraph(String.format("Total HT: %.2f MAD", devis.getTotalHT()))
                    .setTextAlignment(TextAlignment.RIGHT));
            document.add(new Paragraph(String.format("TVA (%s%%): %.2f MAD",
                    devis.getTauxTVA(), devis.getTotalTVA()))
                    .setTextAlignment(TextAlignment.RIGHT));
            document.add(new Paragraph(String.format("Total TTC: %.2f MAD", devis.getTotalTTC()))
                    .setBold()
                    .setFontSize(14)
                    .setTextAlignment(TextAlignment.RIGHT));

            // Notes
            if (devis.getNotes() != null && !devis.getNotes().isEmpty()) {
                document.add(new Paragraph("\n"));
                document.add(new Paragraph("Notes:").setBold());
                document.add(new Paragraph(devis.getNotes()));
            }

            // Pied de page
            document.add(new Paragraph("\n\n"));
            document.add(new Paragraph("Statut: " + devis.getStatut())
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(10));

            document.close();
            return baos.toByteArray();

        } catch (Exception e) {
            log.error("Erreur lors de la génération du PDF devis", e);
            throw new RuntimeException("Erreur lors de la génération du PDF", e);
        }
    }

    // Générer un PDF pour une facture
    public byte[] genererPDFFacture(Facture facture) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            // En-tête
            document.add(new Paragraph("FACTURE N° " + facture.getNumeroFacture())
                    .setBold()
                    .setFontSize(18)
                    .setTextAlignment(TextAlignment.CENTER));

            document.add(new Paragraph("Date d'émission: " + facture.getDateEmission().format(DATE_FORMATTER)));
            document.add(new Paragraph("Date d'échéance: " + facture.getDateEcheance().format(DATE_FORMATTER)));

            // Client
            if (facture.getClient() != null) {
                document.add(new Paragraph("\nCLIENT:")
                        .setBold());
                document.add(new Paragraph(facture.getClient().getNom()));
                document.add(new Paragraph(facture.getClient().getEmail()));
                document.add(new Paragraph(facture.getClient().getTelephone()));
                if (facture.getClient().getAdresse() != null) {
                    document.add(new Paragraph(facture.getClient().getAdresse()));
                }
            }

            // Détails de la facture
            document.add(new Paragraph("\nDÉTAILS DE LA FACTURE:")
                    .setBold());

            Table table = new Table(UnitValue.createPercentArray(new float[]{40, 20, 20, 20}));
            table.setWidth(UnitValue.createPercentValue(100));

            table.addHeaderCell("Description");
            table.addHeaderCell("Montant HT");
            table.addHeaderCell("TVA");
            table.addHeaderCell("Montant TTC");

            table.addCell("Montant total");
            table.addCell(String.format("%.2f MAD", facture.getMontantHT()));
            table.addCell(facture.getTva() + " %");
            table.addCell(String.format("%.2f MAD", facture.getMontantTTC()));

            document.add(table);

            // Si facture créée depuis un devis
            if (facture.getDevis() != null) {
                document.add(new Paragraph("\nRéférence devis: " + facture.getDevis().getNumeroDevis()));
            }

            // Statut et mode de paiement
            document.add(new Paragraph("\n"));
            document.add(new Paragraph("Statut: " + facture.getStatut()).setBold());
            if (facture.getModePaiement() != null) {
                document.add(new Paragraph("Mode de paiement: " + facture.getModePaiement()));
            }

            document.close();
            return baos.toByteArray();

        } catch (Exception e) {
            log.error("Erreur lors de la génération du PDF facture", e);
            throw new RuntimeException("Erreur lors de la génération du PDF", e);
        }
    }

    // Sauvegarder le PDF sur le disque (optionnel)
    public void sauvegarderPDF(byte[] pdfBytes, String filePath) {
        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            fos.write(pdfBytes);
            log.info("PDF sauvegardé: {}", filePath);
        } catch (Exception e) {
            log.error("Erreur lors de la sauvegarde du PDF", e);
            throw new RuntimeException("Erreur lors de la sauvegarde du PDF", e);
        }
    }
}