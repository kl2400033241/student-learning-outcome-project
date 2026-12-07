package com.fsad.outcometrack.controller;

import com.fsad.outcometrack.security.UserPrincipal;
import com.fsad.outcometrack.service.ReportService;
import com.fsad.outcometrack.service.ReportService.CsvFile;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/reports")
@PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
public class ReportController {

    private static final MediaType CSV = new MediaType("text", "csv", StandardCharsets.UTF_8);

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/courses/{courseId}/outcomes.csv")
    public ResponseEntity<byte[]> outcomeReport(@PathVariable Long courseId, @AuthenticationPrincipal UserPrincipal user) {
        return csv(reportService.outcomeReport(courseId, user));
    }

    @GetMapping("/courses/{courseId}/students/{studentId}.csv")
    public ResponseEntity<byte[]> studentReport(@PathVariable Long courseId, @PathVariable Long studentId,
                                                @AuthenticationPrincipal UserPrincipal user) {
        return csv(reportService.studentReport(courseId, studentId, user));
    }

    private static ResponseEntity<byte[]> csv(CsvFile file) {
        // UTF-8 BOM so Excel opens non-ASCII names correctly
        byte[] bom = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        byte[] body = file.content().getBytes(StandardCharsets.UTF_8);
        byte[] out = new byte[bom.length + body.length];
        System.arraycopy(bom, 0, out, 0, bom.length);
        System.arraycopy(body, 0, out, bom.length, body.length);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(file.filename(), StandardCharsets.UTF_8).build().toString())
                .contentType(CSV)
                .body(out);
    }
}
