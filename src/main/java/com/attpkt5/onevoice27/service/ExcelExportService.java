package com.attpkt5.onevoice27.service;

import com.attpkt5.onevoice27.model.*;
import com.attpkt5.onevoice27.repository.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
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
    private final QuarterlyReportMetaRepository metaRepo;

    private static final Map<Integer, List<String>> QUARTER_DATES_2027 = Map.of(
            1, List.of("02/01/27", "09/01/27", "16/01/27", "23/01/27", "30/01/27", "06/02/27", "13/02/27", "20/02/27", "27/02/27", "06/03/27", "13/03/27", "20/03/27", "27/03/27"),
            2, List.of("03/04/27", "10/04/27", "17/04/27", "24/04/27", "01/05/27", "08/05/27", "15/05/27", "22/05/27", "29/05/27", "05/06/27", "12/06/27", "19/06/27", "26/06/27"),
            3, List.of("03/07/27", "10/07/27", "17/07/27", "24/07/27", "31/07/27", "07/08/27", "14/08/27", "21/08/27", "28/08/27", "04/09/27", "11/09/27", "18/09/27", "25/09/27"),
            4, List.of("02/10/27", "09/10/27", "16/10/27", "23/10/27", "30/10/27", "06/11/27", "13/11/27", "20/11/27", "27/11/27", "04/12/27", "11/12/27", "18/12/27", "25/12/27")
    );

    private static final List<String> PM_ITEMS = List.of(
            "1. Bil. Anggota dilatih Minggu ini",
            "2. Bil. Anggota terlibat dalam Penginjilan (Berkhutbah, ajar Alkitab, lawatan, seminar dan dll.)",
            "3. Bil. Kumpulan Umum & Seminar Diadakan",
            "4. Bil. Pelajaran Alkitab oleh anggota",
            "5. Bil. Baptisan hasil usaha anggota",
            "6. Bil. Risalah diberi",
            "7. Bil. Pelayanan Masyarakat"
    );

    private static final List<String> KSN_ITEMS = List.of("1. Pendaftaran", "2. Tamatan", "3. Baptisan");

    public ExcelExportService(SabbathClassRepository classRepo, MemberRepository memberRepo,
                              AttendanceRecordRepository attendanceRepo, WeeklyClassStatRepository statRepo,
                              PerbaktianRecordRepository perbaktianRepo, QuarterlyReportMetaRepository metaRepo) {
        this.classRepo = classRepo;
        this.memberRepo = memberRepo;
        this.attendanceRepo = attendanceRepo;
        this.statRepo = statRepo;
        this.perbaktianRepo = perbaktianRepo;
        this.metaRepo = metaRepo;
    }

    public byte[] generateFullWorkbook(int quarter) throws IOException {
        try (XSSFWorkbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            List<SabbathClass> classes = classRepo.findAll();
            List<Member> allMembers = memberRepo.findAll();
            List<AttendanceRecord> allAtt = attendanceRepo.findAll();
            List<WeeklyClassStat> allStats = statRepo.findAll();

            CellStyle titleStyle = wb.createCellStyle();
            Font tf = wb.createFont(); tf.setBold(true); tf.setFontHeightInPoints((short) 12); tf.setColor(IndexedColors.WHITE.getIndex());
            titleStyle.setFont(tf); titleStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex()); titleStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            CellStyle headStyle = wb.createCellStyle();
            Font hf = wb.createFont(); hf.setBold(true); hf.setFontHeightInPoints((short) 9);
            headStyle.setFont(hf); headStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex()); headStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headStyle.setAlignment(HorizontalAlignment.CENTER); headStyle.setWrapText(true);
            setBorders(headStyle);

            CellStyle cellStyle = wb.createCellStyle();
            setBorders(cellStyle);

            CellStyle centerStyle = wb.createCellStyle();
            centerStyle.cloneStyleFrom(cellStyle); centerStyle.setAlignment(HorizontalAlignment.CENTER);

            CellStyle sumStyle = wb.createCellStyle();
            sumStyle.cloneStyleFrom(centerStyle);
            Font sf = wb.createFont(); sf.setBold(true); sumStyle.setFont(sf);
            sumStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex()); sumStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            for (SabbathClass cls : classes) {
                String safeName = cls.getName().replaceAll("[\\\\/?*\\[\\]:]", "_");
                if (safeName.length() > 30) safeName = safeName.substring(0, 30);
                XSSFSheet sh = wb.createSheet(safeName);
                List<Member> cm = allMembers.stream()
                        .filter(m -> "ACTIVE".equalsIgnoreCase(m.getStatus()) && m.getSabbathClass() != null && m.getSabbathClass().getId().equals(cls.getId()))
                        .sorted(Comparator.comparingInt(Member::getListOrder))
                        .toList();

                int rowIdx = 0;
                Row rTitle = sh.createRow(rowIdx++);
                rTitle.createCell(0).setCellValue("GEREJA SDA PKT 5 RANCANGAN SG MANILA, SANDAKAN — " + cls.getName().toUpperCase() + " (2027)");
                rTitle.getCell(0).setCellStyle(titleStyle);
                sh.addMergedRegion(new CellRangeAddress(0, 0, 0, 32));
                rowIdx++;

                for (int q = 1; q <= 4; q++) {
                    List<String> dates = QUARTER_DATES_2027.get(q);
                    Row rBan = sh.createRow(rowIdx++);
                    rBan.createCell(0).setCellValue("BAHAGIAN I: ANGGOTA-ANGGOTA KELAS — KUARTAL " + q);
                    rBan.getCell(0).setCellStyle(titleStyle);
                    sh.addMergedRegion(new CellRangeAddress(rBan.getRowNum(), rBan.getRowNum(), 0, 15));

                    rBan.createCell(17).setCellValue("PELAYANAN PERIBADI — KUARTAL " + q);
                    rBan.getCell(17).setCellStyle(titleStyle);
                    sh.addMergedRegion(new CellRangeAddress(rBan.getRowNum(), rBan.getRowNum(), 17, 31));

                    Row rHdr = sh.createRow(rowIdx++);
                    rHdr.createCell(0).setCellValue("NO"); rHdr.getCell(0).setCellStyle(headStyle);
                    rHdr.createCell(1).setCellValue("ANGGOTA KELAS"); rHdr.getCell(1).setCellStyle(headStyle);
                    rHdr.createCell(2).setCellValue("UMUR"); rHdr.getCell(2).setCellStyle(headStyle);
                    for (int s = 0; s < 13; s++) {
                        Cell c = rHdr.createCell(3 + s); c.setCellValue(dates.get(s)); c.setCellStyle(headStyle);
                    }
                    rHdr.createCell(17).setCellValue("PERKARA"); rHdr.getCell(17).setCellStyle(headStyle);
                    for (int s = 0; s < 13; s++) {
                        Cell c = rHdr.createCell(18 + s); c.setCellValue(dates.get(s)); c.setCellStyle(headStyle);
                    }
                    rHdr.createCell(31).setCellValue("JUMLAH"); rHdr.getCell(31).setCellStyle(headStyle);

                    int totalRows = Math.max(cm.size(), 12);
                    int[] hTot = new int[13], thTot = new int[13], tTot = new int[13];
                    for (int s = 1; s <= 13; s++) {
                        final int sab = s, qVal = q;
                        tTot[s - 1] = allStats.stream()
                                .filter(x -> x.getSabbathClass() != null && x.getSabbathClass().getId().equals(cls.getId()) && x.getQuarter() == qVal && x.getSabbathNum() == sab)
                                .mapToInt(WeeklyClassStat::getTetamuCount).sum();
                    }

                    for (int r = 0; r < totalRows; r++) {
                        Row dr = sh.createRow(rowIdx++);
                        Member m = r < cm.size() ? cm.get(r) : null;
                        Cell cNo = dr.createCell(0); cNo.setCellValue(m != null ? String.format("%02d", r + 1) : ""); cNo.setCellStyle(centerStyle);
                        Cell cNm = dr.createCell(1); cNm.setCellValue(m != null ? m.getFullName() : ""); cNm.setCellStyle(cellStyle);
                        Cell cAg = dr.createCell(2); if (m != null && m.getAge() != null) cAg.setCellValue(m.getAge()); cAg.setCellStyle(centerStyle);

                        for (int s = 1; s <= 13; s++) {
                            Cell cs = dr.createCell(2 + s); cs.setCellStyle(centerStyle);
                            if (m != null) {
                                final int sab = s, qVal = q;
                                String st = allAtt.stream()
                                        .filter(a -> a.getMember() != null && a.getMember().getId().equals(m.getId()) && a.getQuarter() == qVal && a.getSabbathNum() == sab)
                                        .map(AttendanceRecord::getStatus).findFirst().orElse("");
                                cs.setCellValue(st);
                                if ("H".equals(st)) hTot[s - 1]++;
                                else if ("TH".equals(st)) thTot[s - 1]++;
                            }
                        }

                        if (r < 7) {
                            Cell cp = dr.createCell(17); cp.setCellValue(PM_ITEMS.get(r)); cp.setCellStyle(cellStyle);
                            int sum = 0;
                            for (int s = 1; s <= 13; s++) {
                                int v = getStatField(allStats, cls.getId(), q, s, r);
                                sum += v;
                                Cell cv = dr.createCell(17 + s); cv.setCellValue(v); cv.setCellStyle(centerStyle);
                            }
                            Cell cSum = dr.createCell(31); cSum.setCellValue(sum); cSum.setCellStyle(sumStyle);
                        } else if (r == 7) {
                            Cell ck = dr.createCell(17); ck.setCellValue("KURSUS SUARA NUBUATAN"); ck.setCellStyle(titleStyle);
                            sh.addMergedRegion(new CellRangeAddress(dr.getRowNum(), dr.getRowNum(), 17, 31));
                        } else if (r <= 10) {
                            int kIdx = r - 8;
                            Cell cp = dr.createCell(17); cp.setCellValue(KSN_ITEMS.get(kIdx)); cp.setCellStyle(cellStyle);
                            int sum = 0;
                            for (int s = 1; s <= 13; s++) {
                                int v = getStatField(allStats, cls.getId(), q, s, 7 + kIdx);
                                sum += v;
                                Cell cv = dr.createCell(17 + s); cv.setCellValue(v); cv.setCellStyle(centerStyle);
                            }
                            Cell cSum = dr.createCell(31); cSum.setCellValue(sum); cSum.setCellStyle(sumStyle);
                        }
                    }

                    writeSummaryRow(sh.createRow(rowIdx++), "JUMLAH HADIR (H)", hTot, sumStyle);
                    writeSummaryRow(sh.createRow(rowIdx++), "JUMLAH TIDAK HADIR (TH)", thTot, centerStyle);
                    writeSummaryRow(sh.createRow(rowIdx++), "JUMLAH TETAMU", tTot, centerStyle);
                    int[] allTot = new int[13];
                    for (int i = 0; i < 13; i++) allTot[i] = hTot[i] + tTot[i];
                    writeSummaryRow(sh.createRow(rowIdx++), "JUMLAH KESELURUHAN HADIR", allTot, sumStyle);
                    rowIdx++;
                }
            }

            buildPastorReportSheet(wb, allAtt, allStats, sumStyle, centerStyle, headStyle);
            buildBorangASheet(wb, quarter, classes, allMembers, allAtt, allStats);

            wb.write(out);
            return out.toByteArray();
        }
    }

    private void buildPastorReportSheet(XSSFWorkbook wb, List<AttendanceRecord> allAtt, List<WeeklyClassStat> allStats,
                                        CellStyle sumStyle, CellStyle centerStyle, CellStyle headStyle) {
        XSSFSheet sh = wb.createSheet("Laporan Pastor");
        Row h = sh.createRow(0);
        String[] cols = {"KUARTAL", "SABAT", "TARIKH", "SS ANGGOTA", "SS TETAMU", "JUMLAH SS", "PERB II ANGGOTA", "PERB II TETAMU", "JUMLAH PERB II"};
        for (int i = 0; i < cols.length; i++) {
            Cell c = h.createCell(i); c.setCellValue(cols[i]); c.setCellStyle(headStyle);
        }
        int r = 1;
        for (int q = 1; q <= 4; q++) {
            final int qVal = q;
            for (int sab : new int[]{2, 7}) {
                long ssH = allAtt.stream().filter(a -> a.getQuarter() == qVal && a.getSabbathNum() == sab && "H".equals(a.getStatus())).count();
                int ssT = allStats.stream().filter(s -> s.getQuarter() == qVal && s.getSabbathNum() == sab).mapToInt(WeeklyClassStat::getTetamuCount).sum();
                PerbaktianRecord pr = perbaktianRepo.findByYearAndQuarterAndSabbathNum(2027, qVal, sab).orElse(new PerbaktianRecord());
                Row dr = sh.createRow(r++);
                dr.createCell(0).setCellValue("Kuartal " + q);
                dr.createCell(1).setCellValue("Sabat ke-" + sab);
                dr.createCell(2).setCellValue(QUARTER_DATES_2027.get(q).get(sab - 1));
                dr.createCell(3).setCellValue(ssH);
                dr.createCell(4).setCellValue(ssT);
                dr.createCell(5).setCellValue(ssH + ssT);
                dr.createCell(6).setCellValue(pr.getAnggotaCount());
                dr.createCell(7).setCellValue(pr.getTetamuCount());
                dr.createCell(8).setCellValue(pr.getAnggotaCount() + pr.getTetamuCount());
                for (int i = 0; i < 9; i++) dr.getCell(i).setCellStyle((i == 5 || i == 8) ? sumStyle : centerStyle);
            }
        }
    }

    private void buildBorangASheet(XSSFWorkbook wb, int quarter, List<SabbathClass> classes,
                                   List<Member> allMembers, List<AttendanceRecord> allAtt,
                                   List<WeeklyClassStat> allStats) {
        XSSFSheet sh = wb.createSheet("Borang A (SS&PP)");
        sh.getPrintSetup().setLandscape(true);
        sh.getPrintSetup().setPaperSize(PrintSetup.A4_PAPERSIZE);

        int[] widths = {6, 28, 14, 12, 8, 46, 12};
        for (int i = 0; i < widths.length; i++) sh.setColumnWidth(i, widths[i] * 256);

        CellStyle titleStyle = wb.createCellStyle();
        Font tf = wb.createFont(); tf.setBold(true); tf.setFontHeightInPoints((short) 13);
        titleStyle.setFont(tf);

        CellStyle hdrSs = wb.createCellStyle();
        Font hf = wb.createFont(); hf.setBold(true); hf.setColor(IndexedColors.WHITE.getIndex());
        hdrSs.setFont(hf); hdrSs.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        hdrSs.setFillPattern(FillPatternType.SOLID_FOREGROUND); hdrSs.setAlignment(HorizontalAlignment.CENTER);

        CellStyle hdrPp = wb.createCellStyle();
        hdrPp.setFont(hf); hdrPp.setFillForegroundColor(IndexedColors.TEAL.getIndex());
        hdrPp.setFillPattern(FillPatternType.SOLID_FOREGROUND); hdrPp.setAlignment(HorizontalAlignment.CENTER);

        CellStyle cell = wb.createCellStyle();
        setBorders(cell); cell.setWrapText(true);

        CellStyle center = wb.createCellStyle();
        center.cloneStyleFrom(cell); center.setAlignment(HorizontalAlignment.CENTER);

        CellStyle boldTot = wb.createCellStyle();
        boldTot.cloneStyleFrom(cell);
        Font bf = wb.createFont(); bf.setBold(true); boldTot.setFont(bf);
        boldTot.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
        boldTot.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        QuarterlyReportMeta meta = metaRepo.findByYearAndQuarter(2027, quarter).orElse(new QuarterlyReportMeta());
        List<Member> active = allMembers.stream().filter(m -> "ACTIVE".equalsIgnoreCase(m.getStatus())).toList();

        int[] murid = new int[10];
        for (Member m : active) {
            String cn = m.getSabbathClass() != null ? m.getSabbathClass().getName().toLowerCase() : "";
            Integer age = m.getAge();
            if (cn.contains("alkitab")) murid[9]++;
            else if (age != null) {
                if (age <= 0) murid[0]++; else if (age <= 3) murid[1]++; else if (age <= 6) murid[2]++;
                else if (age <= 9) murid[3]++; else if (age <= 12) murid[4]++; else if (age <= 14) murid[5]++;
                else if (age <= 18) murid[6]++; else if (age <= 35) murid[7]++; else murid[8]++;
            } else {
                if (cn.contains("buai")) murid[1]++; else if (cn.contains("tadika")) murid[2]++;
                else if (cn.contains("kanak")) murid[3]++; else if (cn.contains("remaja")) murid[5]++;
                else if (cn.contains("orang muda")) murid[7]++; else murid[8]++;
            }
        }
        int[] guru = {
                meta.getGuru0to12m(), meta.getGuru1to3(), meta.getGuru4to6(), meta.getGuru7to9(),
                meta.getGuru10to12(), meta.getGuru13to14(), meta.getGuru15to18(), meta.getGuru19to35(),
                meta.getGuru36plus(), meta.getGuruAlkitab()
        };

        int[] pm = new int[7], ksn = new int[3];
        for (WeeklyClassStat st : allStats) {
            if (st.getQuarter() == quarter) {
                pm[0] += st.getPmDilatih(); pm[1] += st.getPmPenginjilan(); pm[2] += st.getPmSeminar();
                pm[3] += st.getPmPelajaranAlkitab(); pm[4] += st.getPmBaptisan(); pm[5] += st.getPmRisalah();
                pm[6] += st.getPmMasyarakat();
                ksn[0] += st.getKsnPendaftaran(); ksn[1] += st.getKsnTamatan(); ksn[2] += st.getKsnBaptisan();
            }
        }

        long totH = allAtt.stream().filter(a -> a.getQuarter() == quarter && "H".equals(a.getStatus())).count();
        long sabs = allAtt.stream().filter(a -> a.getQuarter() == quarter && a.getStatus() != null && !a.getStatus().isBlank())
                .map(AttendanceRecord::getSabbathNum).distinct().count();
        double avgAtt = sabs > 0 ? (double) totH / sabs : 0.0;

        Row r0 = sh.createRow(0);
        r0.createCell(0).setCellValue("SEVENTH-DAY ADVENTIST MISSION OF SABAH — BORANG A (RREVISED 2027)");
        r0.getCell(0).setCellStyle(titleStyle);
        sh.addMergedRegion(new CellRangeAddress(0, 0, 0, 6));

        String[][] metaLines = {
                {"Wilayah & Daerah & Gereja :", "Sandakan / Gereja SDA PKT 5 Rancangan Sg. Manila"},
                {"Dilaporkan Oleh :", meta.getBorangAReporter() != null ? meta.getBorangAReporter() : ""},
                {"Kuartal & Tahun :", "Kuartal " + quarter + " / 2027"},
                {"Tarikh Laporan :", meta.getBorangAReportDate() != null ? meta.getBorangAReportDate() : ""}
        };
        for (int i = 0; i < metaLines.length; i++) {
            Row mr = sh.createRow(i + 1);
            mr.createCell(0).setCellValue(metaLines[i][0]);
            mr.createCell(2).setCellValue(metaLines[i][1]);
        }

        Row th = sh.createRow(6);
        String[] headers = {"NO", "SEKOLAH SABAT", "UMUR", "JUMLAH", "ITEM", "PELAYANAN PERIBADI", "JUMLAH"};
        for (int i = 0; i < 7; i++) {
            Cell c = th.createCell(i);
            c.setCellValue(headers[i]);
            c.setCellStyle(i < 4 ? hdrSs : hdrPp);
        }

        Object[][] rows = {
                {"1", "Bilangan Organisasi Sekolah Sabat", "", 1, "(a)", "Bilangan anggota yang dilatih kuartal ini.", pm[0]},
                {"2", "Bilangan kelas Sekolah Sabat", "", classes.size(), "(b)", "Bilangan anggota terlibat aktif dalam penginjilan", pm[1]},
                {"", "KEANGGOTAAN SEKOLAH SABAT", "", "", "(c)", "Bilangan Penginjilan dan Seminar yang dijalankan oleh anggota", pm[2]},
                {"3", "Bayi (Baby Steps)", "0-12 bulan", murid[0], "(d)", "Bilangan Pelajaran Alkitab yang diajarkan", pm[3]},
                {"", "Guru & Ibubapa", "", guru[0], "(e)", "Bilangan baptisan hasil daripada usaha anggota dan para LE", pm[4]},
                {"4", "Bayi (Beginner)", "1-3 tahun", murid[1], "(f)", "Bilangan risalah diberikan", pm[5]},
                {"", "Guru & Ibubapa", "", guru[1], "(g)", "Bilangan terlibat pelayanan masyarakat", pm[6]},
                {"5", "Tadika (Kindergarten)", "4-6 tahun", murid[2], "", "KURSUS SUARA NUBUATAN", ""},
                {"", "Guru & Ibubapa", "", guru[2], "(h)", "Pendaftaran", ksn[0]},
                {"6", "Kanak-kanak (Primary)", "7-9 tahun", murid[3], "(i)", "Tamatan", ksn[1]},
                {"", "Guru & Ibubapa", "", guru[3], "(j)", "Baptisan", ksn[2]},
                {"7", "Remaja (Junior-Powerpoint)", "10-12 tahun", murid[4], "", "LAIN-LAIN", ""},
                {"", "Guru", "", guru[4], "(k)", "Bilangan Kelompok Kecil", meta.getKelompokKecilCount()},
                {"8", "Pra-belia (Early Teen-RTF)", "13-14 tahun", murid[5], "(l)", "Bilangan ahli kelompok kecil", meta.getAhliKelompokKecilCount()},
                {"", "Guru", "", guru[5], "(m)", "Bilangan APTA dilaksanakan kuartal ini", meta.getAptaCount()},
                {"9", "Belia (Cornerstone)", "15-18 tahun", murid[6], "(n)", "Bilangan Cabang Sekolah Sabat (CSS)", meta.getCssCount()},
                {"", "Guru", "", guru[6], "", "*Rujukan Pejabat: - tulis nama CSS & = jumlah ahli:", meta.getCssDetails() != null ? meta.getCssDetails() : ""},
                {"10", "Dewasa muda", "19-35 tahun", murid[7], "", "", ""},
                {"", "Guru", "", guru[7], "", "", ""},
                {"11", "Dewasa", "36+ tahun", murid[8], "", "", ""},
                {"", "Guru", "", guru[8], "", "", ""},
                {"12", "Kelas Alkitab", "", murid[9], "", "", ""},
                {"", "Guru", "", guru[9], "", "", ""}
        };

        for (int i = 0; i < rows.length; i++) {
            Row r = sh.createRow(7 + i);
            for (int col = 0; col < 7; col++) {
                Cell c = r.createCell(col);
                Object v = rows[i][col];
                if (v instanceof Number n) c.setCellValue(n.doubleValue());
                else c.setCellValue(String.valueOf(v));
                c.setCellStyle((col == 0 || col == 2 || col == 3 || col == 4 || col == 6) ? center : cell);
            }
        }

        int grandTotal = Arrays.stream(murid).sum() + Arrays.stream(guru).sum();
        Row rTot = sh.createRow(7 + rows.length);
        rTot.createCell(1).setCellValue("JUMLAH ANGGOTA SEKOLAH SABAT");
        rTot.createCell(3).setCellValue(grandTotal);
        for (int i = 0; i < 4; i++) if (rTot.getCell(i) != null) rTot.getCell(i).setCellStyle(boldTot);

        Row rAvg = sh.createRow(8 + rows.length);
        rAvg.createCell(1).setCellValue("Purata Kehadiran anggota Sekolah Sabat");
        rAvg.createCell(3).setCellValue(Double.parseDouble(String.format("%.1f", avgAtt)));
        rAvg.createCell(4).setCellValue("Sila isikan borang A ini dan kirimkan kepada PASTOR ANDA sebelum atau pada 01 April, 01 Julai, 01 Oktober dan 01 Januari bagi setiap kuartal (suku tahun).");
        for (int i = 0; i < 7; i++) if (rAvg.getCell(i) != null) rAvg.getCell(i).setCellStyle(boldTot);
    }

    private void writeSummaryRow(Row r, String label, int[] vals, CellStyle style) {
        Cell cl = r.createCell(0); cl.setCellValue(label); cl.setCellStyle(style);
        r.getSheet().addMergedRegion(new CellRangeAddress(r.getRowNum(), r.getRowNum(), 0, 2));
        for (int i = 0; i < 13; i++) {
            Cell c = r.createCell(3 + i); c.setCellValue(vals[i]); c.setCellStyle(style);
        }
    }

    private int getStatField(List<WeeklyClassStat> stats, Long classId, int q, int s, int idx) {
        return stats.stream()
                .filter(x -> x.getSabbathClass() != null && x.getSabbathClass().getId().equals(classId) && x.getQuarter() == q && x.getSabbathNum() == s)
                .mapToInt(st -> switch (idx) {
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
                }).sum();
    }

    private void setBorders(CellStyle s) {
        s.setBorderTop(BorderStyle.THIN); s.setBorderBottom(BorderStyle.THIN);
        s.setBorderLeft(BorderStyle.THIN); s.setBorderRight(BorderStyle.THIN);
    }
}
