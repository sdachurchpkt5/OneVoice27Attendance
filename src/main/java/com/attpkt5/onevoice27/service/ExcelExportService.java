package com.attpkt5.onevoice27.service;

import com.attpkt5.onevoice27.model.*;
import com.attpkt5.onevoice27.repository.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.*;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;

@Service
public class ExcelExportService {

    private final SabbathClassRepository classRepo;
    private final MemberRepository memberRepo;
    private final AttendanceRecordRepository attendanceRepo;
    private final WeeklyClassStatRepository statRepo;
    private final PerbaktianRecordRepository perbaktianRepo;
    private final MembershipMovementRepository movementRepo;
    private final QuarterlyReportMetaRepository metaRepo;

    private static final Map<Integer, List<String>> QUARTER_DATES_2027 = Map.of(
            1, List.of("02/01/27", "09/01/27", "16/01/27", "23/01/27", "30/01/27", "06/02/27", "13/02/27", "20/02/27", "27/02/27", "06/03/27", "13/03/27", "20/03/27", "27/03/27"),
            2, List.of("03/04/27", "10/04/27", "17/04/27", "24/04/27", "01/05/27", "08/05/27", "15/05/27", "22/05/27", "29/05/27", "05/06/27", "12/06/27", "19/06/27", "26/06/27"),
            3, List.of("03/07/27", "10/07/27", "17/07/27", "24/07/27", "31/07/27", "07/08/27", "14/08/27", "21/08/27", "28/08/27", "04/09/27", "11/09/27", "18/09/27", "25/09/27"),
            4, List.of("02/10/27", "09/10/27", "16/10/27", "23/10/27", "30/10/27", "06/11/27", "13/11/27", "20/11/27", "27/11/27", "04/12/27", "11/12/27", "18/12/27", "25/12/27")
    );

    private static final String[] QUARTER_LABELS = {
            "KUARTAL 1 (JAN - MAC 2027)",
            "KUARTAL 2 (APR - JUN 2027)",
            "KUARTAL 3 (JUL - SEP 2027)",
            "KUARTAL 4 (OKT - DIS 2027)"
    };

    private static final String[][] QUARTER_MONTHS = {
            {"JANUARI 2027", "FEBRUARI 2027", "MAC 2027"},
            {"APRIL 2027", "MEI 2027", "JUN 2027"},
            {"JULAI 2027", "OGOS 2027", "SEPTEMBER 2027"},
            {"OKTOBER 2027", "NOVEMBER 2027", "DISEMBER 2027"}
    };

    private static final String[] PM_ITEMS = {
            "1. Bil. Anggota dilatih Minggu Ini",
            "2. Bil. Anggota terlibat dalam Penginjilan (Berkhutbah, ajar Alkitab, lawatan, seminar dan dll.)",
            "3. Bil. Kumpulan Umum & Seminar Diadakan",
            "4. Bil. Pelajaran Alkitab oleh anggota",
            "5. Bil. Baptisan hasil usaha anggota",
            "6. Bil. Risalah diberi",
            "7. Bil. Pelayanan Masyarakat"
    };

    private static final String[] KSN_ITEMS = {
            "1. Pendaftaran",
            "2. Tamatan",
            "3. Baptisan"
    };

    public ExcelExportService(SabbathClassRepository classRepo, MemberRepository memberRepo,
                              AttendanceRecordRepository attendanceRepo, WeeklyClassStatRepository statRepo,
                              PerbaktianRecordRepository perbaktianRepo, MembershipMovementRepository movementRepo,
                              QuarterlyReportMetaRepository metaRepo) {
        this.classRepo = classRepo;
        this.memberRepo = memberRepo;
        this.attendanceRepo = attendanceRepo;
        this.statRepo = statRepo;
        this.perbaktianRepo = perbaktianRepo;
        this.movementRepo = movementRepo;
        this.metaRepo = metaRepo;
    }

    public byte[] generateFullWorkbook(int quarter) throws IOException {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            wb.setForceFormulaRecalculation(true);
            Map<String, CellStyle> styles = createStyles(wb);
            List<SabbathClass> allClasses = classRepo.findAll();
            List<AttendanceRecord> allAttendance = attendanceRepo.findAll();
            List<WeeklyClassStat> allStats = statRepo.findAll();

            for (SabbathClass sc : allClasses) {
                buildClassSheet(wb, styles, sc, allAttendance, allStats);
            }
            buildPastorSheet(wb, styles, allAttendance, allStats);
            buildSecretarySheet(wb, styles, allAttendance);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            wb.write(out);
            return out.toByteArray();
        }
    }

    private void buildClassSheet(XSSFWorkbook wb, Map<String, CellStyle> styles,
                                 SabbathClass sc, List<AttendanceRecord> allAttendance,
                                 List<WeeklyClassStat> allStats) {
        String safeName = sc.getName().toUpperCase().replaceAll("[\\\\/?*\\[\\]:]", "-");
        if (safeName.length() > 31) safeName = safeName.substring(0, 31);
        XSSFSheet sheet = wb.createSheet(safeName);

        List<Member> members = memberRepo.findBySabbathClassOrderByListOrderAsc(sc);
        int memberRows = Math.max(37, members.size() + 2);

        Row r0 = sheet.createRow(0);
        r0.setHeightInPoints(24);
        setCell(r0, 0, "GEREJA SDA PKT 5 RANCANGAN SG MANILA, SANDAKAN — " + sc.getName().toUpperCase() + " (PORTAL KEHADIRAN 27)", styles.get("bannerNavy"));
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 33));

        Row r1 = sheet.createRow(1);
        r1.setHeightInPoints(18);
        setCell(r1, 0, "REKOD KEHADIRAN SEKOLAH SABAT & PELAYANAN PERIBADI TAHUN 2027 (KUARTAL 1 – KUARTAL 4)  |  SOROTAN MAGENTA = SABAT KE-2 & KE-7 (LAPORAN PASTOR)", styles.get("subBannerTeal"));
        sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 33));

        int curRow = 3;
        for (int q = 1; q <= 4; q++) {
            List<String> dates = QUARTER_DATES_2027.get(q);

            Row qHeader = sheet.createRow(curRow);
            qHeader.setHeightInPoints(21);
            setCell(qHeader, 0, "BAHAGIAN I: ANGGOTA-ANGGOTA KELAS — " + QUARTER_LABELS[q - 1], styles.get("sectionPurple"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 0, 16));
            setCell(qHeader, 18, "PELAYANAN PERIBADI — " + QUARTER_LABELS[q - 1], styles.get("sectionTeal"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 18, 33));
            curRow++;

            Row h1 = sheet.createRow(curRow);
            h1.setHeightInPoints(19);
            setCell(h1, 0, "NO.", styles.get("thNavy"));
            setCell(h1, 1, "ANGGOTA-ANGGOTA KELAS", styles.get("thNavy"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 1, 2));
            setCell(h1, 3, "UMUR", styles.get("thNavy"));
            setCell(h1, 4, "S   A   B   A   T", styles.get("thNavy"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 4, 16));
            setCell(h1, 18, "Saya telah membuat bahagian ku minggu ini", styles.get("thTeal"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 18, 19));
            setCell(h1, 20, "S   A   B   A   T", styles.get("thNavy"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 20, 32));
            setCell(h1, 33, "JUMLAH", styles.get("thPurple"));
            curRow++;

            Row h2 = sheet.createRow(curRow);
            h2.setHeightInPoints(18);
            for (int c = 0; c <= 3; c++) setCell(h2, c, "", styles.get("thSub"));
            String[] mNames = QUARTER_MONTHS[q - 1];
            setCell(h2, 4, mNames[0], styles.get("thSub"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 4, 8));
            setCell(h2, 9, mNames[1], styles.get("thSub"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 9, 12));
            setCell(h2, 13, mNames[2], styles.get("thSub"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 13, 16));
            for (int w = 0; w < 13; w++) {
                boolean hl = (w == 1 || w == 6);
                Cell wc = h2.createCell(20 + w);
                wc.setCellValue(w + 1);
                wc.setCellStyle(hl ? styles.get("thMagenta") : styles.get("thSub"));
            }
            setCell(h2, 33, "", styles.get("thPurple"));
            curRow++;

            Row h3 = sheet.createRow(curRow);
            h3.setHeightInPoints(19);
            for (int c = 0; c <= 3; c++) setCell(h3, c, "", styles.get("thSub"));
            for (int w = 0; w < 13; w++) {
                boolean hl = (w == 1 || w == 6);
                setCell(h3, 4 + w, dates.get(w), hl ? styles.get("thMagenta") : styles.get("thSub"));
                setCell(h3, 20 + w, dates.get(w), hl ? styles.get("thMagenta") : styles.get("thSub"));
            }
            setCell(h3, 18, "PERKARA", styles.get("thNavy"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 18, 19));
            setCell(h3, 33, "", styles.get("thPurple"));
            curRow++;

            Map<String, String> attLookup = new HashMap<>();
            for (AttendanceRecord ar : allAttendance) {
                if (ar.getQuarter() == q && ar.getMember() != null && ar.getMember().getSabbathClass() != null
                        && ar.getMember().getSabbathClass().getId().equals(sc.getId())) {
                    attLookup.put(ar.getMember().getId() + "_" + ar.getSabbathNum(), ar.getStatus());
                }
            }
            Map<Integer, WeeklyClassStat> statLookup = new HashMap<>();
            for (WeeklyClassStat st : allStats) {
                if (st.getQuarter() == q && st.getSabbathClass() != null && st.getSabbathClass().getId().equals(sc.getId())) {
                    statLookup.put(st.getSabbathNum(), st);
                }
            }

            int firstMemberExcelRow = curRow + 1;
            for (int i = 0; i < memberRows; i++) {
                Row r = sheet.createRow(curRow);
                r.setHeightInPoints(19);
                setCell(r, 0, String.format("%02d", i + 1), styles.get("cellCenter"));

                if (i < members.size()) {
                    Member m = members.get(i);
                    setCell(r, 1, m.getFullName(), styles.get("cellLeftBold"));
                    setCell(r, 2, "", styles.get("cellLeft"));
                    sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 1, 2));
                    Cell ageCell = r.createCell(3);
                    if (m.getAge() != null) ageCell.setCellValue(m.getAge());
                    else ageCell.setCellValue("");
                    ageCell.setCellStyle(styles.get("cellCenter"));

                    for (int w = 0; w < 13; w++) {
                        boolean hl = (w == 1 || w == 6);
                        String val = attLookup.getOrDefault(m.getId() + "_" + (w + 1), "");
                        Cell ac = r.createCell(4 + w);
                        ac.setCellValue(val);
                        if ("H".equals(val)) ac.setCellStyle(styles.get("cellH"));
                        else if ("TH".equals(val)) ac.setCellStyle(styles.get("cellTH"));
                        else ac.setCellStyle(hl ? styles.get("cellMagentaTint") : styles.get("cellCenter"));
                    }
                } else {
                    setCell(r, 1, "", styles.get("cellLeft"));
                    setCell(r, 2, "", styles.get("cellLeft"));
                    sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 1, 2));
                    setCell(r, 3, "", styles.get("cellCenter"));
                    for (int w = 0; w < 13; w++) {
                        setCell(r, 4 + w, "", (w == 1 || w == 6) ? styles.get("cellMagentaTint") : styles.get("cellCenter"));
                    }
                }

                if (i < 7) {
                    if (i == 1) r.setHeightInPoints(26);
                    setCell(r, 18, PM_ITEMS[i], styles.get("cellLeft"));
                    setCell(r, 19, "", styles.get("cellLeft"));
                    sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 18, 19));
                    for (int w = 0; w < 13; w++) {
                        WeeklyClassStat st = statLookup.get(w + 1);
                        Cell pc = r.createCell(20 + w);
                        pc.setCellValue(st == null ? 0 : getPmValue(st, i));
                        pc.setCellStyle(styles.get("cellCenter"));
                    }
                    Cell tot = r.createCell(33);
                    tot.setCellFormula("SUM(U" + (curRow + 1) + ":AG" + (curRow + 1) + ")");
                    tot.setCellStyle(styles.get("cellTotalPurple"));
                } else if (i == 7) {
                    setCell(r, 18, "KURSUS SUARA NUBUATAN", styles.get("sectionPurple"));
                    sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 18, 33));
                } else if (i >= 8 && i <= 10) {
                    int ksnIdx = i - 8;
                    setCell(r, 18, KSN_ITEMS[ksnIdx], styles.get("cellLeft"));
                    setCell(r, 19, "", styles.get("cellLeft"));
                    sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 18, 19));
                    for (int w = 0; w < 13; w++) {
                        WeeklyClassStat st = statLookup.get(w + 1);
                        Cell pc = r.createCell(20 + w);
                        pc.setCellValue(st == null ? 0 : getPmValue(st, 7 + ksnIdx));
                        pc.setCellStyle(styles.get("cellCenter"));
                    }
                    Cell tot = r.createCell(33);
                    tot.setCellFormula("SUM(U" + (curRow + 1) + ":AG" + (curRow + 1) + ")");
                    tot.setCellStyle(styles.get("cellTotalPurple"));
                } else if (i == 11) {
                    setCell(r, 18, "PERHATIAN: Sila rujuk muka surat 9 & 10, sebagai panduan jika kurang jelas dengan butiran yang terdapat dalam kolum PERKARA di atas.", styles.get("noteBox"));
                    sheet.addMergedRegion(new CellRangeAddress(curRow, curRow + 1, 18, 33));
                }
                curRow++;
            }

            int lastMemberExcelRow = curRow;
            String[] summaryLabels = {"JUMLAH HADIR (H)", "JUMLAH TIDAK HADIR (TH)", "JUMLAH TETAMU", "JUMLAH KESELURUHAN HADIR"};
            int rowH = curRow + 1, rowTetamu = curRow + 3;

            for (int s = 0; s < 4; s++) {
                Row sr = sheet.createRow(curRow);
                sr.setHeightInPoints(20);
                setCell(sr, 0, summaryLabels[s], s == 3 ? styles.get("sumGrand") : styles.get("sumLabel"));
                sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 0, 3));
                for (int w = 0; w < 13; w++) {
                    String col = colLetter(4 + w);
                    Cell scell = sr.createCell(4 + w);
                    if (s == 0) {
                        scell.setCellFormula("COUNTIF(" + col + firstMemberExcelRow + ":" + col + lastMemberExcelRow + ",\"H\")");
                        scell.setCellStyle(styles.get("sumH"));
                    } else if (s == 1) {
                        scell.setCellFormula("COUNTIF(" + col + firstMemberExcelRow + ":" + col + lastMemberExcelRow + ",\"TH\")");
                        scell.setCellStyle(styles.get("sumTH"));
                    } else if (s == 2) {
                        WeeklyClassStat st = statLookup.get(w + 1);
                        scell.setCellValue(st != null ? st.getTetamuCount() : 0);
                        scell.setCellStyle(styles.get("sumLabel"));
                    } else {
                        scell.setCellFormula(col + rowH + "+" + col + rowTetamu);
                        scell.setCellStyle(styles.get("sumGrand"));
                    }
                }
                curRow++;
            }
            curRow += 2;
        }

        sheet.setColumnWidth(0, 6 * 256);
        sheet.setColumnWidth(1, 24 * 256);
        sheet.setColumnWidth(2, 10 * 256);
        sheet.setColumnWidth(3, 8 * 256);
        for (int w = 0; w < 13; w++) sheet.setColumnWidth(4 + w, 10 * 256);
        sheet.setColumnWidth(17, 3 * 256);
        sheet.setColumnWidth(18, 36 * 256);
        sheet.setColumnWidth(19, 16 * 256);
        for (int w = 0; w < 13; w++) sheet.setColumnWidth(20 + w, 9 * 256);
        sheet.setColumnWidth(33, 11 * 256);
    }

    private void buildPastorSheet(XSSFWorkbook wb, Map<String, CellStyle> styles,
                                  List<AttendanceRecord> allAttendance, List<WeeklyClassStat> allStats) {
        XSSFSheet sheet = wb.createSheet("LAPORAN PASTOR");
        Row r0 = sheet.createRow(0);
        r0.setHeightInPoints(24);
        setCell(r0, 0, "GEREJA SDA PKT 5 RANCANGAN SG MANILA, SANDAKAN — PORTAL KEHADIRAN 27", styles.get("bannerNavy"));
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 9));

        Row r1 = sheet.createRow(1);
        r1.setHeightInPoints(20);
        setCell(r1, 0, "LAPORAN KEHADIRAN SEKOLAH SABAT & PERBAKTIAN II (SABAT KE-2 & SABAT KE-7) — TAHUN 2027", styles.get("subBannerTeal"));
        sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 9));

        Row r2 = sheet.createRow(2);
        r2.setHeightInPoints(19);
        setCell(r2, 0, "KEPADA: PASTOR JEFFIANUS (PASTOR DAERAH RANCANGAN SG. MANILA, SANDAKAN)", styles.get("sectionPurple"));
        sheet.addMergedRegion(new CellRangeAddress(2, 2, 0, 9));

        Row h1 = sheet.createRow(4);
        h1.setHeightInPoints(22);
        setCell(h1, 0, "KUARTAL", styles.get("thNavy"));
        setCell(h1, 1, "SABAT", styles.get("thNavy"));
        setCell(h1, 2, "TARIKH (2027)", styles.get("thNavy"));
        setCell(h1, 3, "KEHADIRAN SEKOLAH SABAT (AUTOMATIK DARI SEMUA KELAS)", styles.get("thTeal"));
        sheet.addMergedRegion(new CellRangeAddress(4, 4, 3, 5));
        setCell(h1, 6, "KEHADIRAN PERBAKTIAN II (INPUT MANUAL)", styles.get("thPurple"));
        sheet.addMergedRegion(new CellRangeAddress(4, 4, 6, 8));
        setCell(h1, 9, "CATATAN", styles.get("thNavy"));

        Row h2 = sheet.createRow(5);
        h2.setHeightInPoints(20);
        for (int i = 0; i <= 2; i++) setCell(h2, i, "", styles.get("thSub"));
        setCell(h2, 3, "ANGGOTA (H)", styles.get("thSub"));
        setCell(h2, 4, "TETAMU", styles.get("thSub"));
        setCell(h2, 5, "JUMLAH SEK. SABAT", styles.get("thSub"));
        setCell(h2, 6, "ANGGOTA", styles.get("thSub"));
        setCell(h2, 7, "TETAMU", styles.get("thSub"));
        setCell(h2, 8, "JUMLAH PERBAKTIAN II", styles.get("thSub"));
        setCell(h2, 9, "", styles.get("thSub"));

        int rowIdx = 6;
        for (int q = 1; q <= 4; q++) {
            final int quarterVal = q;
            int[] sabNums = {2, 7};
            QuarterlyReportMeta meta = metaRepo.findByYearAndQuarter(2027, quarterVal).orElse(new QuarterlyReportMeta());
            for (int sIdx = 0; sIdx < 2; sIdx++) {
                final int sab = sabNums[sIdx];
                String dateStr = QUARTER_DATES_2027.get(quarterVal).get(sab - 1).replace("/27", "/2027");
                long ssH = allAttendance.stream().filter(a -> a.getQuarter() == quarterVal && a.getSabbathNum() == sab && "H".equals(a.getStatus())).count();
                int ssT = allStats.stream().filter(st -> st.getQuarter() == quarterVal && st.getSabbathNum() == sab).mapToInt(WeeklyClassStat::getTetamuCount).sum();
                PerbaktianRecord pr = perbaktianRepo.findByYearAndQuarterAndSabbathNum(2027, quarterVal, sab).orElse(new PerbaktianRecord());

                Row r = sheet.createRow(rowIdx);
                r.setHeightInPoints(20);
                setCell(r, 0, "Kuartal " + quarterVal, styles.get("cellCenter"));
                setCell(r, 1, "Sabat ke-" + sab, styles.get("cellCenter"));
                setCell(r, 2, dateStr, styles.get("cellCenter"));
                Cell cH = r.createCell(3); cH.setCellValue(ssH); cH.setCellStyle(styles.get("cellCenter"));
                Cell cT = r.createCell(4); cT.setCellValue(ssT); cT.setCellStyle(styles.get("cellCenter"));
                Cell cSumSS = r.createCell(5); cSumSS.setCellFormula("D" + (rowIdx + 1) + "+E" + (rowIdx + 1)); cSumSS.setCellStyle(styles.get("cellTotalPurple"));
                Cell pA = r.createCell(6); pA.setCellValue(pr.getAnggotaCount()); pA.setCellStyle(styles.get("cellCenter"));
                Cell pT = r.createCell(7); pT.setCellValue(pr.getTetamuCount()); pT.setCellStyle(styles.get("cellCenter"));
                Cell cSumP = r.createCell(8); cSumP.setCellFormula("G" + (rowIdx + 1) + "+H" + (rowIdx + 1)); cSumP.setCellStyle(styles.get("cellTotalPurple"));
                setCell(r, 9, sIdx == 0 && meta.getPastorRemarks() != null ? meta.getPastorRemarks() : "", styles.get("cellLeft"));
                rowIdx++;
            }
        }

        Row totRow = sheet.createRow(rowIdx);
        totRow.setHeightInPoints(22);
        setCell(totRow, 0, "JUMLAH KESELURUHAN TAHUN 2027", styles.get("sumGrand"));
        sheet.addMergedRegion(new CellRangeAddress(rowIdx, rowIdx, 0, 2));
        for (int col = 3; col <= 8; col++) {
            String letter = colLetter(col);
            Cell tc = totRow.createCell(col);
            tc.setCellFormula("SUM(" + letter + "7:" + letter + rowIdx + ")");
            tc.setCellStyle(styles.get("sumGrand"));
        }
        setCell(totRow, 9, "", styles.get("sumGrand"));
        for (int i = 0; i <= 8; i++) sheet.setColumnWidth(i, 17 * 256);
        sheet.setColumnWidth(9, 34 * 256);
    }

    private void buildSecretarySheet(XSSFWorkbook wb, Map<String, CellStyle> styles, List<AttendanceRecord> allAttendance) {
        XSSFSheet sheet = wb.createSheet("LAPORAN SETIAUSAHA");
        long baseMembers = memberRepo.countByStatus("ACTIVE");

        CellStyle thTealWrap = wb.createCellStyle();
        thTealWrap.cloneStyleFrom(styles.get("thTeal"));
        thTealWrap.setWrapText(true);

        CellStyle thNavyWrap = wb.createCellStyle();
        thNavyWrap.cloneStyleFrom(styles.get("thNavy"));
        thNavyWrap.setWrapText(true);

        CellStyle thPurpleWrap = wb.createCellStyle();
        thPurpleWrap.cloneStyleFrom(styles.get("thPurple"));
        thPurpleWrap.setWrapText(true);

        CellStyle yellowCenter = createBorderedStyle(wb, new byte[]{(byte) 254, (byte) 249, (byte) 195}, ((XSSFCellStyle) styles.get("cellCenter")).getFont(), HorizontalAlignment.CENTER);
        CellStyle yellowBoldDecimal = createBorderedStyle(wb, new byte[]{(byte) 254, (byte) 249, (byte) 195}, ((XSSFCellStyle) styles.get("cellLeftBold")).getFont(), HorizontalAlignment.CENTER);
        yellowBoldDecimal.setDataFormat(wb.createDataFormat().getFormat("0.0"));

        int curRow = 0;

        for (int q = 1; q <= 4; q++) {
            final int quarterVal = q;
            List<MembershipMovement> movs = movementRepo.findByYearAndQuarter(2027, quarterVal);
            long bap = movs.stream().filter(m -> "BAPTISAN".equals(m.getMovementType())).count();
            long peng = movs.stream().filter(m -> "PENGAKUAN_IMAN".equals(m.getMovementType())).count();
            long masuk = movs.stream().filter(m -> "PINDAH_MASUK".equals(m.getMovementType())).count();
            long keluar = movs.stream().filter(m -> "PINDAH_KELUAR".equals(m.getMovementType())).count();
            long murtad = movs.stream().filter(m -> "MURTAD".equals(m.getMovementType())).count();
            long mati = movs.stream().filter(m -> "KEMATIAN".equals(m.getMovementType())).count();
            long hilang = movs.stream().filter(m -> "HILANG".equals(m.getMovementType())).count();

            long totalSSPresent = allAttendance.stream().filter(r -> r.getQuarter() == quarterVal && "H".equals(r.getStatus())).count();
            long distinctSabbaths = allAttendance.stream().filter(r -> r.getQuarter() == quarterVal).map(AttendanceRecord::getSabbathNum).distinct().count();
            double avgB = distinctSabbaths > 0 ? (double) totalSSPresent / distinctSabbaths : 0.0;

            List<PerbaktianRecord> pRecords = perbaktianRepo.findByYearAndQuarter(2027, quarterVal);
            double avgC = pRecords.isEmpty() ? 0.0 : pRecords.stream().mapToInt(r -> r.getAnggotaCount() + r.getTetamuCount()).average().orElse(0.0);

            Row r0 = sheet.createRow(curRow);
            r0.setHeightInPoints(24);
            setCell(r0, 0, "LAPORAN SUKU-TAHUN SETIAUSAHA GEREJA — SUKU TAHUN " + quarterVal + " (2027)", styles.get("bannerNavy"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 0, 9));
            curRow++;

            Row r1 = sheet.createRow(curRow);
            r1.setHeightInPoints(19);
            setCell(r1, 0, "Sabah Mission  |  Seventh-day Adventist Church", styles.get("subBannerTeal"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 0, 9));
            curRow++;

            Row r2 = sheet.createRow(curRow);
            r2.setHeightInPoints(20);
            setCell(r2, 0, "Nama Gereja / Company:", styles.get("cellLeftBold"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 0, 1));
            setCell(r2, 2, "GEREJA PERINGKAT 5 SUNGAI MANILA", styles.get("cellLeftBold"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 2, 5));
            setCell(r2, 6, "Suku Tahun:", styles.get("cellLeftBold"));
            setCell(r2, 7, "Suku Tahun " + quarterVal + " (2027)", styles.get("cellLeft"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 7, 9));
            curRow++;

            Row r3 = sheet.createRow(curRow);
            r3.setHeightInPoints(20);
            setCell(r3, 0, "Alamat Gereja:", styles.get("cellLeftBold"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 0, 1));
            setCell(r3, 2, "PETI SURAT 1128, 90000 SANDAKAN, SABAH", styles.get("cellLeft"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 2, 9));
            curRow += 2;

            Row sh = sheet.createRow(curRow);
            sh.setHeightInPoints(28);
            setCell(sh, 0, "BILANGAN ANGGOTA YANG MASUK MELALUI", thTealWrap);
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 0, 2));
            setCell(sh, 3, "BILANGAN ANGGOTA YANG DIGUGURKAN MELALUI", thNavyWrap);
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 3, 5));
            setCell(sh, 6, "MAKLUMAT LAIN & RINGKASAN KEANGGOTAAN", thPurpleWrap);
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 6, 9));
            curRow++;

            int firstDataExcelRow = curRow + 1;
            String[][] summaryGrid = {
                    {"Baptisan", String.valueOf(bap), "Perpindahan", String.valueOf(keluar), "Jumlah anggota suku-tahun yang lalu", String.valueOf(baseMembers)},
                    {"Pengakuan Iman", String.valueOf(peng), "Kemurtadan", String.valueOf(murtad), "Jumlah anggota suku-tahun ini (A)", "FORMULA_A"},
                    {"Perpindahan", String.valueOf(masuk), "Kematian", String.valueOf(mati), "Purata Kehadiran Sekolah Sabat suku-tahun ini (B)", String.format("%.1f", avgB)},
                    {"", "", "Tidak boleh dikesan", String.valueOf(hilang), "Purata Kehadiran Perbaktian II suku-tahun ini (C)", String.format("%.1f", avgC)},
                    {"Jumlah Masuk", "FORMULA_IN", "Jumlah Digugurkan", "FORMULA_OUT", "Keanggotaan Komposit suku tahun ini (A+B+C)/3", "FORMULA_COMP"}
            };

            for (int rIdx = 0; rIdx < summaryGrid.length; rIdx++) {
                Row sr = sheet.createRow(curRow);
                sr.setHeightInPoints(21);
                boolean isLast = (rIdx == 4);
                CellStyle lblStyle = isLast ? styles.get("sumLabel") : styles.get("cellLeft");
                CellStyle valStyle = isLast ? styles.get("cellTotalPurple") : styles.get("cellCenter");

                setCell(sr, 0, summaryGrid[rIdx][0], lblStyle);
                sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 0, 1));
                Cell cIn = sr.createCell(2);
                if ("FORMULA_IN".equals(summaryGrid[rIdx][1])) cIn.setCellFormula("SUM(C" + firstDataExcelRow + ":C" + (firstDataExcelRow + 2) + ")");
                else if (!summaryGrid[rIdx][1].isEmpty()) cIn.setCellValue(Long.parseLong(summaryGrid[rIdx][1]));
                cIn.setCellStyle(valStyle);

                setCell(sr, 3, summaryGrid[rIdx][2], lblStyle);
                sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 3, 4));
                Cell cOut = sr.createCell(5);
                if ("FORMULA_OUT".equals(summaryGrid[rIdx][3])) cOut.setCellFormula("SUM(F" + firstDataExcelRow + ":F" + (firstDataExcelRow + 3) + ")");
                else cOut.setCellValue(Long.parseLong(summaryGrid[rIdx][3]));
                cOut.setCellStyle(valStyle);

                setCell(sr, 6, summaryGrid[rIdx][4], lblStyle);
                sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 6, 8));
                Cell cStat = sr.createCell(9);
                if ("FORMULA_A".equals(summaryGrid[rIdx][5])) {
                    cStat.setCellFormula("J" + firstDataExcelRow + "+C" + (firstDataExcelRow + 4) + "-F" + (firstDataExcelRow + 4));
                    cStat.setCellStyle(yellowCenter);
                } else if ("FORMULA_COMP".equals(summaryGrid[rIdx][5])) {
                    cStat.setCellFormula("AVERAGE(J" + (firstDataExcelRow + 1) + ":J" + (firstDataExcelRow + 3) + ")");
                    cStat.setCellStyle(yellowBoldDecimal);
                } else {
                    cStat.setCellValue(Double.parseDouble(summaryGrid[rIdx][5]));
                    cStat.setCellStyle(yellowCenter);
                }
                curRow++;
            }

            Row mh1 = sheet.createRow(curRow);
            mh1.setHeightInPoints(21);
            setCell(mh1, 0, "REKOD TERPERINCI PERGERAKAN ANGGOTA (Sila isi butiran di bawah untuk pengiraan automatik di atas)", styles.get("sectionPurple"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 0, 9));
            curRow++;

            String[] movHeaders = {"Nama Penuh Anggota", "Pembaptisan", "Pengakuan Iman", "Perpindahan Masuk", "Dari Gereja", "Ke Gereja", "Perpindahan Keluar", "Kematian", "Murtad", "Hilang"};
            Row mh2 = sheet.createRow(curRow);
            mh2.setHeightInPoints(24);
            for (int c = 0; c < movHeaders.length; c++) setCell(mh2, c, movHeaders[c], thNavyWrap);
            curRow++;

            int movRows = Math.max(10, movs.size());
            for (int mIdx = 0; mIdx < movRows; mIdx++) {
                Row mr = sheet.createRow(curRow);
                mr.setHeightInPoints(19);
                if (mIdx < movs.size()) {
                    MembershipMovement mm = movs.get(mIdx);
                    String t = mm.getMovementType();
                    setCell(mr, 0, mm.getFullName(), styles.get("cellLeftBold"));
                    setCell(mr, 1, "BAPTISAN".equals(t) ? "1" : "", styles.get("cellCenter"));
                    setCell(mr, 2, "PENGAKUAN_IMAN".equals(t) ? "1" : "", styles.get("cellCenter"));
                    setCell(mr, 3, "PINDAH_MASUK".equals(t) ? "1" : "", styles.get("cellCenter"));
                    setCell(mr, 4, "PINDAH_MASUK".equals(t) && mm.getChurchNote() != null ? mm.getChurchNote() : "", styles.get("cellLeft"));
                    setCell(mr, 5, "PINDAH_KELUAR".equals(t) && mm.getChurchNote() != null ? mm.getChurchNote() : "", styles.get("cellLeft"));
                    setCell(mr, 6, "PINDAH_KELUAR".equals(t) ? "1" : "", styles.get("cellCenter"));
                    setCell(mr, 7, "KEMATIAN".equals(t) ? "1" : "", styles.get("cellCenter"));
                    setCell(mr, 8, "MURTAD".equals(t) ? "1" : "", styles.get("cellCenter"));
                    setCell(mr, 9, "HILANG".equals(t) ? "1" : "", styles.get("cellCenter"));
                } else {
                    for (int c = 0; c <= 9; c++) setCell(mr, c, "", styles.get("cellCenter"));
                }
                curRow++;
            }

            Row sig1 = sheet.createRow(curRow);
            sig1.setHeightInPoints(21);
            setCell(sig1, 0, "Disediakan Oleh (Setiausaha Gereja):", styles.get("cellLeftBold"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 0, 4));
            setCell(sig1, 5, "UNTUK KEGUNAAN PEJABAT", styles.get("cellLeftBold"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 5, 9));
            curRow++;

            Row sig2 = sheet.createRow(curRow);
            sig2.setHeightInPoints(21);
            setCell(sig2, 0, "Nama Setiausaha Gereja:", styles.get("cellLeft"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 0, 1));
            setCell(sig2, 2, "", styles.get("cellLeftBold"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 2, 4));
            setCell(sig2, 5, "Nama Pastor Daerah:", styles.get("cellLeft"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 5, 6));
            setCell(sig2, 7, "Pastor Jeffianus", styles.get("cellLeftBold"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 7, 9));
            curRow++;

            Row sig3 = sheet.createRow(curRow);
            sig3.setHeightInPoints(24);
            setCell(sig3, 0, "Tandatangan:", styles.get("cellLeft"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 0, 1));
            setCell(sig3, 2, "", styles.get("cellLeft"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 2, 4));
            setCell(sig3, 5, "Tandatangan Pastor:", styles.get("cellLeft"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 5, 6));
            setCell(sig3, 7, "", styles.get("cellLeft"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 7, 9));
            curRow++;

            Row noteR = sheet.createRow(curRow);
            noteR.setHeightInPoints(32);
            setCell(noteR, 0, "Arahan: Setiausaha Gereja harus melengkapkan borang-borang ini setiap suku-tahun dan menyerahkan salinan putih kepada Pastor Daerah. Pastikan salinan berwarna merah difailkan untuk rekod gereja.", styles.get("noteBox"));
            sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 0, 9));
            curRow += 2;
        }
        sheet.setColumnWidth(0, 28 * 256);
        sheet.setColumnWidth(1, 18 * 256);
        sheet.setColumnWidth(2, 18 * 256);
        sheet.setColumnWidth(3, 18 * 256);
        sheet.setColumnWidth(4, 18 * 256);
        sheet.setColumnWidth(5, 18 * 256);
        sheet.setColumnWidth(6, 20 * 256);
        sheet.setColumnWidth(7, 16 * 256);
        sheet.setColumnWidth(8, 16 * 256);
        sheet.setColumnWidth(9, 16 * 256);
    }

    private int getPmValue(WeeklyClassStat st, int idx) {
        return switch (idx) {
            case 0 -> st.getPmDilatih();
            case 1 -> st.getPmPenginjilan();
            case 2 -> st.getPmSeminar();
            case 3 -> st.getPmPelajaranAlkitab();
            case 4 -> st.getPmBaptisan();
            case 5 -> st.getPmRisalah();
            case 6 -> st.getPmMasyarakat();
            case 7 -> st.getKsnPendaftaran();
            case 8 -> st.getKsnTamatan();
            case 9 -> st.getKsnBaptisan();
            default -> 0;
        };
    }

    private void setCell(Row r, int col, String val, CellStyle style) {
        Cell c = r.createCell(col);
        c.setCellValue(val);
        c.setCellStyle(style);
    }

    private String colLetter(int colIndex) {
        StringBuilder sb = new StringBuilder();
        int n = colIndex + 1;
        while (n > 0) {
            int rem = (n - 1) % 26;
            sb.insert(0, (char) ('A' + rem));
            n = (n - 1) / 26;
        }
        return sb.toString();
    }

    private Map<String, CellStyle> createStyles(XSSFWorkbook wb) {
        Map<String, CellStyle> map = new HashMap<>();
        XSSFFont whiteBold12 = wb.createFont(); whiteBold12.setColor(IndexedColors.WHITE.getIndex()); whiteBold12.setBold(true); whiteBold12.setFontHeightInPoints((short) 12);
        XSSFFont whiteBold10 = wb.createFont(); whiteBold10.setColor(IndexedColors.WHITE.getIndex()); whiteBold10.setBold(true); whiteBold10.setFontHeightInPoints((short) 10);
        XSSFFont darkBold10 = wb.createFont(); darkBold10.setColor(IndexedColors.BLACK.getIndex()); darkBold10.setBold(true); darkBold10.setFontHeightInPoints((short) 10);
        XSSFFont darkReg10 = wb.createFont(); darkReg10.setColor(IndexedColors.BLACK.getIndex()); darkReg10.setFontHeightInPoints((short) 10);
        XSSFFont greenBold10 = wb.createFont(); greenBold10.setColor(IndexedColors.DARK_GREEN.getIndex()); greenBold10.setBold(true); greenBold10.setFontHeightInPoints((short) 10);
        XSSFFont redBold10 = wb.createFont(); redBold10.setColor(IndexedColors.DARK_RED.getIndex()); redBold10.setBold(true); redBold10.setFontHeightInPoints((short) 10);

        XSSFCellStyle bannerNavy = wb.createCellStyle(); bannerNavy.setFillForegroundColor(new XSSFColor(new byte[]{(byte) 22, (byte) 11, (byte) 51}, null)); bannerNavy.setFillPattern(FillPatternType.SOLID_FOREGROUND); bannerNavy.setFont(whiteBold12); bannerNavy.setAlignment(HorizontalAlignment.CENTER); bannerNavy.setVerticalAlignment(VerticalAlignment.CENTER); map.put("bannerNavy", bannerNavy);
        XSSFCellStyle subBannerTeal = wb.createCellStyle(); subBannerTeal.setFillForegroundColor(new XSSFColor(new byte[]{(byte) 15, (byte) 118, (byte) 110}, null)); subBannerTeal.setFillPattern(FillPatternType.SOLID_FOREGROUND); subBannerTeal.setFont(whiteBold10); subBannerTeal.setAlignment(HorizontalAlignment.CENTER); subBannerTeal.setVerticalAlignment(VerticalAlignment.CENTER); map.put("subBannerTeal", subBannerTeal);
        XSSFCellStyle sectionPurple = wb.createCellStyle(); sectionPurple.setFillForegroundColor(new XSSFColor(new byte[]{(byte) 76, (byte) 29, (byte) 149}, null)); sectionPurple.setFillPattern(FillPatternType.SOLID_FOREGROUND); sectionPurple.setFont(whiteBold10); sectionPurple.setAlignment(HorizontalAlignment.LEFT); sectionPurple.setVerticalAlignment(VerticalAlignment.CENTER); map.put("sectionPurple", sectionPurple);
        XSSFCellStyle sectionTeal = wb.createCellStyle(); sectionTeal.setFillForegroundColor(new XSSFColor(new byte[]{(byte) 13, (byte) 148, (byte) 136}, null)); sectionTeal.setFillPattern(FillPatternType.SOLID_FOREGROUND); sectionTeal.setFont(whiteBold10); sectionTeal.setAlignment(HorizontalAlignment.CENTER); sectionTeal.setVerticalAlignment(VerticalAlignment.CENTER); map.put("sectionTeal", sectionTeal);

        map.put("thNavy", createBorderedStyle(wb, new byte[]{(byte) 30, (byte) 27, (byte) 75}, whiteBold10, HorizontalAlignment.CENTER));
        map.put("thTeal", createBorderedStyle(wb, new byte[]{(byte) 15, (byte) 118, (byte) 110}, whiteBold10, HorizontalAlignment.CENTER));
        map.put("thPurple", createBorderedStyle(wb, new byte[]{(byte) 88, (byte) 28, (byte) 135}, whiteBold10, HorizontalAlignment.CENTER));
        map.put("thSub", createBorderedStyle(wb, new byte[]{(byte) 49, (byte) 46, (byte) 129}, whiteBold10, HorizontalAlignment.CENTER));
        map.put("thMagenta", createBorderedStyle(wb, new byte[]{(byte) 190, (byte) 24, (byte) 93}, whiteBold10, HorizontalAlignment.CENTER));
        map.put("cellCenter", createBorderedStyle(wb, null, darkReg10, HorizontalAlignment.CENTER));

        XSSFCellStyle cellLeft = createBorderedStyle(wb, null, darkReg10, HorizontalAlignment.LEFT); cellLeft.setWrapText(true); map.put("cellLeft", cellLeft);
        map.put("cellLeftBold", createBorderedStyle(wb, null, darkBold10, HorizontalAlignment.LEFT));
        map.put("cellH", createBorderedStyle(wb, new byte[]{(byte) 204, (byte) 251, (byte) 241}, greenBold10, HorizontalAlignment.CENTER));
        map.put("cellTH", createBorderedStyle(wb, new byte[]{(byte) 254, (byte) 226, (byte) 226}, redBold10, HorizontalAlignment.CENTER));
        map.put("cellMagentaTint", createBorderedStyle(wb, new byte[]{(byte) 253, (byte) 242, (byte) 248}, darkReg10, HorizontalAlignment.CENTER));
        map.put("cellTotalPurple", createBorderedStyle(wb, new byte[]{(byte) 243, (byte) 232, (byte) 255}, darkBold10, HorizontalAlignment.CENTER));
        map.put("sumLabel", createBorderedStyle(wb, new byte[]{(byte) 241, (byte) 245, (byte) 249}, darkBold10, HorizontalAlignment.LEFT));
        map.put("sumH", createBorderedStyle(wb, new byte[]{(byte) 204, (byte) 251, (byte) 241}, greenBold10, HorizontalAlignment.CENTER));
        map.put("sumTH", createBorderedStyle(wb, new byte[]{(byte) 254, (byte) 226, (byte) 226}, redBold10, HorizontalAlignment.CENTER));
        map.put("sumGrand", createBorderedStyle(wb, new byte[]{(byte) 221, (byte) 214, (byte) 254}, darkBold10, HorizontalAlignment.CENTER));

        XSSFCellStyle noteBox = createBorderedStyle(wb, new byte[]{(byte) 254, (byte) 249, (byte) 195}, darkReg10, HorizontalAlignment.LEFT); noteBox.setWrapText(true); map.put("noteBox", noteBox);
        return map;
    }

    private XSSFCellStyle createBorderedStyle(XSSFWorkbook wb, byte[] rgb, Font font, HorizontalAlignment align) {
        XSSFCellStyle st = wb.createCellStyle();
        if (rgb != null) {
            st.setFillForegroundColor(new XSSFColor(rgb, null));
            st.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        }
        st.setFont(font);
        st.setAlignment(align);
        st.setVerticalAlignment(VerticalAlignment.CENTER);
        st.setBorderTop(BorderStyle.THIN);
        st.setBorderBottom(BorderStyle.THIN);
        st.setBorderLeft(BorderStyle.THIN);
        st.setBorderRight(BorderStyle.THIN);
        return st;
    }
}
