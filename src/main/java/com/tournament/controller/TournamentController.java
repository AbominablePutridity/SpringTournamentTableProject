package com.tournament.controller;

import com.tournament.dto.*;
import com.tournament.entity.Tournament;
import com.tournament.service.PdfExportService;
import com.tournament.service.DocxExportService;
import com.tournament.service.TournamentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tournaments")
@RequiredArgsConstructor
public class TournamentController {
    private final TournamentService tournamentService;
    private final PdfExportService pdfExportService;
    private final DocxExportService docxExportService;

    @GetMapping
    public ResponseEntity<List<Tournament>> findAll() {
        return ResponseEntity.ok(tournamentService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Tournament> findById(@PathVariable Long id) {
        return ResponseEntity.ok(tournamentService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Tournament> create(@Valid @RequestBody TournamentDTO dto) {
        return ResponseEntity.ok(tournamentService.create(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Tournament> update(@PathVariable Long id, @Valid @RequestBody TournamentDTO dto) {
        return ResponseEntity.ok(tournamentService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        tournamentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/recalculate")
    public ResponseEntity<List<StandingDTO>> recalculate(@PathVariable Long id) {
        return ResponseEntity.ok(tournamentService.recalculateStandings(id));
    }

    @GetMapping("/{id}/standings")
    public ResponseEntity<List<StandingDTO>> getStandings(@PathVariable Long id) {
        return ResponseEntity.ok(tournamentService.getStandings(id));
    }

    @GetMapping("/{id}/export/pdf")
    public ResponseEntity<byte[]> exportPdf(@PathVariable Long id) {
        byte[] pdfBytes = pdfExportService.exportToPdf(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=tournament-" + id + "-standings.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    @GetMapping("/{id}/export/docx")
    public ResponseEntity<byte[]> exportDocx(@PathVariable Long id) {
        byte[] docxBytes = docxExportService.exportToDocx(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=tournament-" + id + "-standings.docx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(docxBytes);
    }
}
