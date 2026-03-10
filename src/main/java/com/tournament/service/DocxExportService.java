package com.tournament.service;

import org.apache.poi.xwpf.usermodel.*;
import com.tournament.dto.StandingDTO;
import com.tournament.entity.Tournament;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DocxExportService {
    private final TournamentService tournamentService;

    public byte[] exportToDocx(Long tournamentId) {
        Tournament tournament = tournamentService.findById(tournamentId);
        List<StandingDTO> standings = tournamentService.getStandings(tournamentId);

        try (XWPFDocument document = new XWPFDocument()) {
            XWPFParagraph title = document.createParagraph();
            title.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun titleRun = title.createRun();
            titleRun.setText("Tournament Standings");
            titleRun.setBold(true);
            titleRun.setFontSize(20);

            XWPFParagraph tournamentName = document.createParagraph();
            tournamentName.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun nameRun = tournamentName.createRun();
            nameRun.setText(tournament.getName());
            nameRun.setFontSize(16);

            if (tournament.getDescription() != null && !tournament.getDescription().isEmpty()) {
                XWPFParagraph description = document.createParagraph();
                description.setAlignment(ParagraphAlignment.CENTER);
                XWPFRun descRun = description.createRun();
                descRun.setText(tournament.getDescription());
                descRun.setFontSize(12);
            }

            XWPFParagraph spacer = document.createParagraph();
            spacer.createRun().addBreak();

            XWPFTable table = document.createTable(standings.size() + 1, 6);
            table.setWidth("100%");

            String[] headers = {"Rank", "Player", "Country", "Wins", "Losses", "Points"};
            XWPFTableRow headerRow = table.getRow(0);
            for (int i = 0; i < headers.length; i++) {
                XWPFTableCell cell = headerRow.getCell(i);
                XWPFParagraph para = cell.getParagraphs().get(0);
                para.setAlignment(ParagraphAlignment.CENTER);
                XWPFRun run = para.createRun();
                run.setText(headers[i]);
                run.setBold(true);
            }

            for (int i = 0; i < standings.size(); i++) {
                StandingDTO standing = standings.get(i);
                XWPFTableRow row = table.getRow(i + 1);
                
                row.getCell(0).setText(String.valueOf(standing.getRank()));
                row.getCell(1).setText(standing.getPlayerName());
                row.getCell(2).setText(standing.getPlayerCountry() != null ? standing.getPlayerCountry() : "-");
                row.getCell(3).setText(String.valueOf(standing.getWins()));
                row.getCell(4).setText(String.valueOf(standing.getLosses()));
                row.getCell(5).setText(String.valueOf(standing.getPoints()));
                
                for (int j = 0; j < 6; j++) {
                    XWPFParagraph para = row.getCell(j).getParagraphs().get(0);
                    para.setAlignment(ParagraphAlignment.CENTER);
                }
            }

            XWPFParagraph footer = document.createParagraph();
            footer.setAlignment(ParagraphAlignment.RIGHT);
            XWPFRun footerRun = footer.createRun();
            footerRun.setText("Generated on: " + java.time.LocalDateTime.now());
            footerRun.setFontSize(10);

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            document.write(outputStream);
            return outputStream.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Error generating DOCX", e);
        }
    }
}
