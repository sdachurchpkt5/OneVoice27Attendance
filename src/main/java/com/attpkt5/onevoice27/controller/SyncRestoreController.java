package com.attpkt5.onevoice27.controller;

import com.attpkt5.onevoice27.model.*;
import com.attpkt5.onevoice27.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping("/api/sync")
public class SyncRestoreController {

    public static volatile String lastSyncTimestamp = "Aktif (Auto-Sync 30m)";

    private final SabbathClassRepository classRepo;
    private final MemberRepository memberRepo;
    private final AttendanceRecordRepository attendanceRepo;
    private final WeeklyClassStatRepository statRepo;
    private final PerbaktianRecordRepository perbaktianRepo;
    private final QuarterlyReportMetaRepository metaRepo;

    @Value("${sync.secret:PKT5_ONEVOICE27_SYNC_SECRET}")
    private String syncSecret;

    public SyncRestoreController(SabbathClassRepository classRepo,
                                 MemberRepository memberRepo,
                                 AttendanceRecordRepository attendanceRepo,
                                 WeeklyClassStatRepository statRepo,
                                 PerbaktianRecordRepository perbaktianRepo,
                                 QuarterlyReportMetaRepository metaRepo) {
        this.classRepo = classRepo;
        this.memberRepo = memberRepo;
        this.attendanceRepo = attendanceRepo;
        this.statRepo = statRepo;
        this.perbaktianRepo = perbaktianRepo;
        this.metaRepo = metaRepo;
    }

    @GetMapping("/status")
    public ResponseEntity<?> getSyncStatus() {
        return ResponseEntity.ok(Map.of(
                "ok", true,
                "lastSync", lastSyncTimestamp
        ));
    }

    @PostMapping("/restore-from-d1")
    public ResponseEntity<?> restoreFromD1(
            @RequestHeader(value = "X-Sync-Secret", required = false) String providedSecret,
            @RequestBody Map<String, Object> payload) {

        if (providedSecret == null || !providedSecret.equals(syncSecret)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("ok", false, "error", "Invalid X-Sync-Secret"));
        }

        int attUpserted = 0;
        int statsUpserted = 0;
        int perbUpserted = 0;
        int metaUpserted = 0;

        // 1. Restore Attendance Records
        Object attObj = payload.get("attendance");
        if (attObj instanceof List<?> attList) {
            for (Object item : attList) {
                if (!(item instanceof Map<?, ?> row)) continue;
                int year = toInt(row.get("year"), 2027);
                int quarter = toInt(row.get("quarter"), 1);
                int sabbathNum = toInt(row.get("sabbath_num"), 1);
                String status = str(row.get("status"));
                Long memberId = toLong(row.get("member_id"));
                String fullName = str(row.get("full_name"));

                Member member = null;
                if (memberId != null) {
                    member = memberRepo.findById(memberId).orElse(null);
                }
                if (member == null && !fullName.isBlank()) {
                    member = memberRepo.findAll().stream()
                            .filter(m -> m.getFullName() != null && m.getFullName().equalsIgnoreCase(fullName))
                            .findFirst()
                            .orElse(null);
                }

                if (member != null) {
                    final Member targetMember = member;
                    AttendanceRecord rec = attendanceRepo
                            .findByMemberAndYearAndQuarterAndSabbathNum(targetMember, year, quarter, sabbathNum)
                            .orElseGet(() -> {
                                AttendanceRecord r = new AttendanceRecord();
                                r.setMember(targetMember);
                                r.setYear(year);
                                r.setQuarter(quarter);
                                r.setSabbathNum(sabbathNum);
                                return r;
                            });
                    rec.setStatus(status);
                    attendanceRepo.save(rec);
                    attUpserted++;
                }
            }
        }

        // 2. Restore Weekly Class Stats
        Object statsObj = payload.get("weekly_stats");
        if (statsObj instanceof List<?> statsList) {
            for (Object item : statsList) {
                if (!(item instanceof Map<?, ?> row)) continue;
                Long classId = toLong(row.get("class_id"));
                if (classId == null) continue;

                SabbathClass sc = classRepo.findById(classId).orElse(null);
                if (sc == null) continue;

                int year = toInt(row.get("year"), 2027);
                int quarter = toInt(row.get("quarter"), 1);
                int sabbathNum = toInt(row.get("sabbath_num"), 1);

                WeeklyClassStat st = statRepo
                        .findBySabbathClassAndYearAndQuarterAndSabbathNum(sc, year, quarter, sabbathNum)
                        .orElseGet(() -> {
                            WeeklyClassStat s = new WeeklyClassStat();
                            s.setSabbathClass(sc);
                            s.setYear(year);
                            s.setQuarter(quarter);
                            s.setSabbathNum(sabbathNum);
                            return s;
                        });

                st.setTetamuCount(toInt(row.get("tetamu_count"), 0));
                st.setPmDilatih(toInt(row.get("pm_dilatih"), 0));
                st.setPmPenginjilan(toInt(row.get("pm_penginjilan"), 0));
                st.setPmSeminar(toInt(row.get("pm_seminar"), 0));
                st.setPmPelajaranAlkitab(toInt(row.get("pm_pelajaran_alkitab"), 0));
                st.setPmBaptisan(toInt(row.get("pm_baptisan"), 0));
                st.setPmRisalah(toInt(row.get("pm_risalah"), 0));
                st.setPmMasyarakat(toInt(row.get("pm_masyarakat"), 0));
                st.setKsnPendaftaran(toInt(row.get("ksn_pendaftaran"), 0));
                st.setKsnTamatan(toInt(row.get("ksn_tamatan"), 0));
                st.setKsnBaptisan(toInt(row.get("ksn_baptisan"), 0));
                statRepo.save(st);
                statsUpserted++;
            }
        }

        // 3. Restore Perbaktian Records
        Object perbObj = payload.get("perbaktian");
        if (perbObj instanceof List<?> perbList) {
            for (Object item : perbList) {
                if (!(item instanceof Map<?, ?> row)) continue;
                int year = toInt(row.get("year"), 2027);
                int quarter = toInt(row.get("quarter"), 1);
                int sabbathNum = toInt(row.get("sabbath_num"), 2);

                PerbaktianRecord pr = perbaktianRepo
                        .findByYearAndQuarterAndSabbathNum(year, quarter, sabbathNum)
                        .orElseGet(() -> {
                            PerbaktianRecord r = new PerbaktianRecord();
                            r.setYear(year);
                            r.setQuarter(quarter);
                            r.setSabbathNum(sabbathNum);
                            return r;
                        });
                pr.setAnggotaCount(toInt(row.get("anggota_count"), 0));
                pr.setTetamuCount(toInt(row.get("tetamu_count"), 0));
                perbaktianRepo.save(pr);
                perbUpserted++;
            }
        }

        // 4. Restore Quarterly Report Meta
        Object metaObj = payload.get("quarterly_meta");
        if (metaObj instanceof List<?> metaList) {
            for (Object item : metaList) {
                if (!(item instanceof Map<?, ?> row)) continue;
                int year = toInt(row.get("year"), 2027);
                int quarter = toInt(row.get("quarter"), 1);

                QuarterlyReportMeta meta = metaRepo.findByYearAndQuarter(year, quarter).orElseGet(() -> {
                    QuarterlyReportMeta m = new QuarterlyReportMeta();
                    m.setYear(year);
                    m.setQuarter(quarter);
                    return m;
                });

                if (row.containsKey("pastor_remarks")) meta.setPastorRemarks(str(row.get("pastor_remarks")));
                if (row.containsKey("anggota_berbakti")) meta.setAnggotaBerbakti(toInt(row.get("anggota_berbakti"), 0));
                if (row.containsKey("anggota_tidak_aktif")) meta.setAnggotaTidakAktif(toInt(row.get("anggota_tidak_aktif"), 0));
                if (row.containsKey("jumlah_keluarga")) meta.setJumlahKeluarga(toInt(row.get("jumlah_keluarga"), 0));
                if (row.containsKey("borang_a_reporter")) meta.setBorangAReporter(str(row.get("borang_a_reporter")));
                if (row.containsKey("borang_a_report_date")) meta.setBorangAReportDate(str(row.get("borang_a_report_date")));
                if (row.containsKey("guru_0to12m")) meta.setGuru0to12m(toInt(row.get("guru_0to12m"), 0));
                if (row.containsKey("guru_1to3")) meta.setGuru1to3(toInt(row.get("guru_1to3"), 0));
                if (row.containsKey("guru_4to6")) meta.setGuru4to6(toInt(row.get("guru_4to6"), 0));
                if (row.containsKey("guru_7to9")) meta.setGuru7to9(toInt(row.get("guru_7to9"), 0));
                if (row.containsKey("guru_10to12")) meta.setGuru10to12(toInt(row.get("guru_10to12"), 0));
                if (row.containsKey("guru_13to14")) meta.setGuru13to14(toInt(row.get("guru_13to14"), 0));
                if (row.containsKey("guru_15to18")) meta.setGuru15to18(toInt(row.get("guru_15to18"), 0));
                if (row.containsKey("guru_19to35")) meta.setGuru19to35(toInt(row.get("guru_19to35"), 0));
                if (row.containsKey("guru_36plus")) meta.setGuru36plus(toInt(row.get("guru_36plus"), 0));
                if (row.containsKey("guru_alkitab")) meta.setGuruAlkitab(toInt(row.get("guru_alkitab"), 0));
                if (row.containsKey("kelompok_kecil_count")) meta.setKelompokKecilCount(toInt(row.get("kelompok_kecil_count"), 0));
                if (row.containsKey("ahli_kelompok_kecil_count")) meta.setAhliKelompokKecilCount(toInt(row.get("ahli_kelompok_kecil_count"), 0));
                if (row.containsKey("apta_count")) meta.setAptaCount(toInt(row.get("apta_count"), 0));
                if (row.containsKey("css_count")) meta.setCssCount(toInt(row.get("css_count"), 0));
                if (row.containsKey("css_details")) meta.setCssDetails(str(row.get("css_details")));

                metaRepo.save(meta);
                metaUpserted++;
            }
        }

        // Update Malaysia Time (Asia/Kuching) sync timestamp
        lastSyncTimestamp = ZonedDateTime.now(ZoneId.of("Asia/Kuching"))
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + " MYT";

        return ResponseEntity.ok(Map.of(
                "ok", true,
                "lastSync", lastSyncTimestamp,
                "attendanceUpserted", attUpserted,
                "statsUpserted", statsUpserted,
                "perbaktianUpserted", perbUpserted,
                "metaUpserted", metaUpserted
        ));
    }

    private int toInt(Object val, int fallback) {
        if (val == null) return fallback;
        try {
            return Math.max(0, Integer.parseInt(String.valueOf(val).trim()));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private Long toLong(Object val) {
        if (val == null) return null;
        try {
            return Long.parseLong(String.valueOf(val).trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String str(Object val) {
        return val == null ? "" : String.valueOf(val).trim();
    }
}
