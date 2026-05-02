package com.cms.service;

import com.cms.dto.BulkImportResult;
import com.cms.model.Customer;
import com.cms.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.openxml4j.opc.OPCPackage;
import org.apache.poi.xssf.eventusermodel.XSSFReader;
import org.apache.poi.xssf.eventusermodel.XSSFSheetXMLHandler;
import org.apache.poi.xssf.model.SharedStrings;
import org.apache.poi.xssf.model.StylesTable;
import org.apache.poi.xssf.usermodel.XSSFComment;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.xml.sax.InputSource;
import org.xml.sax.XMLReader;

import javax.xml.parsers.SAXParserFactory;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Handles bulk import of customers from an Excel (.xlsx) file.
 *
 * Uses Apache POI's SAX-based event model (XSSFReader + XSSFSheetXMLHandler)
 * so the entire workbook is never loaded into memory — suitable for 1,000,000 rows.
 *
 * Expected column layout (row 1 = header, skipped):
 *   A: Name  |  B: Date of Birth (yyyy-MM-dd)  |  C: NIC Number
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BulkImportService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final int MAX_ERRORS_REPORTED = 100;

    private final CustomerRepository customerRepository;

    @Value("${cms.bulk.chunk-size:500}")
    private int chunkSize;

    public BulkImportResult importCustomers(MultipartFile file) throws Exception {
        BulkImportContext ctx = new BulkImportContext();

        try (InputStream is = file.getInputStream();
             OPCPackage pkg = OPCPackage.open(is)) {

            XSSFReader reader = new XSSFReader(pkg);
            SharedStrings sharedStrings = reader.getSharedStringsTable();
            StylesTable styles = reader.getStylesTable();

            SAXParserFactory saxFactory = SAXParserFactory.newInstance();
            saxFactory.setNamespaceAware(true);
            XMLReader parser = saxFactory.newSAXParser().getXMLReader();
            RowHandler rowHandler = new RowHandler(ctx, this);
            XSSFSheetXMLHandler sheetHandler = new XSSFSheetXMLHandler(
                    styles, sharedStrings, rowHandler, false);
            parser.setContentHandler(sheetHandler);

            // Process only the first sheet
            XSSFReader.SheetIterator sheets = (XSSFReader.SheetIterator) reader.getSheetsData();
            if (sheets.hasNext()) {
                try (InputStream sheetStream = sheets.next()) {
                    parser.parse(new InputSource(sheetStream));
                }
            }
        }

        // Flush remaining
        if (!ctx.batch.isEmpty()) {
            flushBatch(ctx);
        }

        return BulkImportResult.builder()
                .totalRows(ctx.rowNum.get())
                .successCount(ctx.successCount.get())
                .failCount(ctx.failCount.get())
                .errors(ctx.errors)
                .build();
    }

    @Transactional
    void flushBatch(BulkImportContext ctx) {
        try {
            customerRepository.saveAll(ctx.batch);
            ctx.successCount.addAndGet(ctx.batch.size());
        } catch (Exception e) {
            // Fall back to individual saves to capture individual errors
            for (Customer c : ctx.batch) {
                try {
                    customerRepository.save(c);
                    ctx.successCount.incrementAndGet();
                } catch (Exception ex) {
                    ctx.failCount.incrementAndGet();
                    if (ctx.errors.size() < MAX_ERRORS_REPORTED) {
                        ctx.errors.add("NIC " + c.getNicNumber() + ": " + ex.getMessage());
                    }
                }
            }
        } finally {
            ctx.batch.clear();
        }
    }

    // ── Inner SAX row handler ────────────────────────────────

    static class RowHandler implements XSSFSheetXMLHandler.SheetContentsHandler {
        private final BulkImportContext ctx;
        private final BulkImportService service;
        private String[] currentRow;

        RowHandler(BulkImportContext ctx, BulkImportService service) {
            this.ctx = ctx;
            this.service = service;
        }

        @Override
        public void startRow(int rowNum) {
            currentRow = new String[3];
        }

        @Override
        public void endRow(int rowNum) {
            if (rowNum == 0) return; // skip header
            ctx.rowNum.incrementAndGet();

            String name = trim(currentRow[0]);
            String dob  = trim(currentRow[1]);
            String nic  = trim(currentRow[2]);

            // Validate mandatory fields
            if (name.isEmpty() || dob.isEmpty() || nic.isEmpty()) {
                ctx.failCount.incrementAndGet();
                if (ctx.errors.size() < MAX_ERRORS_REPORTED) {
                    ctx.errors.add("Row " + (rowNum + 1) + ": mandatory field missing");
                }
                return;
            }

            LocalDate dateOfBirth;
            try {
                dateOfBirth = LocalDate.parse(dob, DATE_FORMATTER);
            } catch (DateTimeParseException e) {
                ctx.failCount.incrementAndGet();
                if (ctx.errors.size() < MAX_ERRORS_REPORTED) {
                    ctx.errors.add("Row " + (rowNum + 1) + ": invalid date '" + dob + "'");
                }
                return;
            }

            Customer customer = Customer.builder()
                    .name(name)
                    .dateOfBirth(dateOfBirth)
                    .nicNumber(nic)
                    .mobileNumbers(new ArrayList<>())
                    .addresses(new ArrayList<>())
                    .familyMembers(new ArrayList<>())
                    .build();

            ctx.batch.add(customer);

            if (ctx.batch.size() >= service.chunkSize) {
                service.flushBatch(ctx);
            }
        }

        @Override
        public void cell(String cellReference, String formattedValue, XSSFComment comment) {
            if (cellReference == null || formattedValue == null) return;
            int col = cellReference.charAt(0) - 'A';
            if (col >= 0 && col < 3) {
                currentRow[col] = formattedValue;
            }
        }

        @Override
        public void headerFooter(String text, boolean isHeader, String tagName) {}

        private String trim(String s) {
            return s == null ? "" : s.trim();
        }
    }

    // ── Shared context ────────────────────────────────────────

    static class BulkImportContext {
        AtomicInteger rowNum = new AtomicInteger(0);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);
        List<Customer> batch = new ArrayList<>();
        List<String> errors = new ArrayList<>();
    }
}
