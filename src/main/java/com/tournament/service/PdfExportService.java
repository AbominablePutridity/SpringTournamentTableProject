package com.tournament.service;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.tournament.dto.StandingDTO;
import com.tournament.entity.Tournament;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PdfExportService {
    private final TournamentService tournamentService;

    public byte[] exportToPdf(Long tournamentId) {
        Tournament tournament = tournamentService.findById(tournamentId);
        List<StandingDTO> standings = tournamentService.getStandings(tournamentId);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try {
            PdfWriter writer = new PdfWriter(outputStream);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            Paragraph title = new Paragraph("Tournament Standings")
                    .setFontSize(20)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(title);

            Paragraph tournamentName = new Paragraph(tournament.getName())
                    .setFontSize(16)
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(tournamentName);

            if (tournament.getDescription() != null && !tournament.getDescription().isEmpty()) {
                Paragraph description = new Paragraph(tournament.getDescription())
                        .setFontSize(12)
                        .setTextAlignment(TextAlignment.CENTER);
                document.add(description);
            }

            document.add(new Paragraph("\n"));

            Table table = new Table(UnitValue.createPercentArray(new float[]{1, 3, 2, 1, 1, 1}));
            table.setWidth(UnitValue.createPercentValue(100));

            table.addHeaderCell(createHeaderCell("Rank"));
            table.addHeaderCell(createHeaderCell("Player"));
            table.addHeaderCell(createHeaderCell("Country"));
            table.addHeaderCell(createHeaderCell("Wins"));
            table.addHeaderCell(createHeaderCell("Losses"));
            table.addHeaderCell(createHeaderCell("Points"));

            for (StandingDTO standing : standings) {
                table.addCell(createCell(String.valueOf(standing.getRank())));
                table.addCell(createCell(standing.getPlayerName()));
                table.addCell(createCell(standing.getPlayerCountry() != null ? standing.getPlayerCountry() : "-"));
                table.addCell(createCell(String.valueOf(standing.getWins())));
                table.addCell(createCell(String.valueOf(standing.getLosses())));
                table.addCell(createCell(String.valueOf(standing.getPoints())));
            }

            document.add(table);

            Paragraph footer = new Paragraph("Generated on: " + java.time.LocalDateTime.now())
                    .setFontSize(10)
                    .setTextAlignment(TextAlignment.RIGHT);
            document.add(footer);

            document.close();
        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF", e);
        }

        return outputStream.toByteArray();
    }

    private Cell createHeaderCell(String text) {
        return new Cell()
                .add(new Paragraph(text).setBold())
                .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                .setTextAlignment(TextAlignment.CENTER);
    }

    private Cell createCell(String text) {
        return new Cell()
                .add(new Paragraph(text))
                .setTextAlignment(TextAlignment.CENTER);
    }
}
