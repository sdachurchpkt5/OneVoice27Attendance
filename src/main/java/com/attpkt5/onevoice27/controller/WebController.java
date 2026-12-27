package com.attpkt5.onevoice27.controller;

import com.attpkt5.onevoice27.model.*;
import com.attpkt5.onevoice27.repository.*;
import com.attpkt5.onevoice27.service.ExcelExportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.*;

@Controller
public class WebController {

    private final AppUserRepository userRepo;
    private final SabbathClassRepository classRepo;
    private final MemberRepository memberRepo;
    private final AttendanceRecordRepository attendanceRepo;
    private final WeeklyClassStatRepository statRepo;
    private final PerbaktianRecordRepository perbaktianRepo;
    private final MembershipMovementRepository movementRepo;
    private final QuarterlyReportMetaRepository metaRepo;
    private final ExcelExportService excelExportService;
    private final PasswordEncoder passwordEncoder;

    private static final Map<Integer, List<String>> QUARTER_DATES_2027 = Map.of(
            1, List.of("02/01/27", "09/01/27", "16/01/27", "23/01/27", "30/01/27", "06/02/27", "13/02/27", "20/02/27", "27/02/27", "06/03/27", "13/03/27", "20/03/27", "27/03/27"),
            2, List.of("03/04/27", "10/04/27", "17/04/27", "24/04/27", "01/05/27", "08/05/27", "15/05/27", "22/05/27", "29/05/27", "05/06/27", "12/06/27", "19/06/27", "26/06/27"),
            3, List.of("03/07/27", "10/07/27", "17/07/27", "24/07/27", "31/07/27", "07/08/27", "14/08/27", "21/08/27", "28/08/27", "04/09/27", "11/09/27", "18/09/27", "25/09/27"),
            4, List.of("02/10/27", "09/10/27", "16/10/27", "23/10/27", "30/10/27", "06/11/27", "13/11/27", "20/11/27", "27/11/27", "04/12/27", "11/12/27", "18/12/27", "25/12/27")
    );

    private static final List<String> PM_ITEMS = List.of(
            "1. Bil. Anggota dilatih Minggu Ini",
            "2. Bil. Anggota terlibat dalam Penginjilan (Berkhutbah, ajar Alkitab, lawatan, seminar dan dll.)",
            "3. Bil. Kumpulan Umum & Seminar Diadakan",
            "4. Bil. Pelajaran Alkitab oleh anggota",
            "5. Bil. Baptisan hasil usaha anggota",
            "6. Bil. Risalah diberi",
            "7. Bil. Pelayanan Masyarakat"
    );

    private static final List<String> KSN_ITEMS = List.of(
            "1. Pendaftaran",
            "2. Tamatan",
            "3. Baptisan"
    );

    public WebController(AppUserRepository userRepo, SabbathClassRepository classRepo, MemberRepository memberRepo,
                         AttendanceRecordRepository attendanceRepo, WeeklyClassStatRepository statRepo,
                         PerbaktianRecordRepository perbaktianRepo, MembershipMovementRepository movementRepo,
                         QuarterlyReportMetaRepository metaRepo, ExcelExportService excelExportService,
                         PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.classRepo = classRepo;
        this.memberRepo = memberRepo;
        this.attendanceRepo = attendanceRepo;
        this.statRepo = statRepo;
        this.perbaktianRepo = perbaktianRepo;
        this.movementRepo = movementRepo;
        this.metaRepo = metaRepo;
        this.excelExportService = excelExportService;
        this.passwordEncoder = passwordEncoder;
    }

    private AppUser getCurrentUser(Authentication auth) {
        return userRepo.findByUsername(auth.getName()).orElseThrow();
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/sekolah-sabat";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/sekolah-sabat")
    public String sekolahSabat(@RequestParam(required = false) Long classId,
                               @RequestParam(defaultValue = "1") int quarter,
                               Authentication auth, Model model) {
        AppUser user = getCurrentUser(auth);
        List<SabbathClass> classes = classRepo.findAll();

        SabbathClass selectedClass;
        if ("GURU_KELAS".equals(user.getRole()) && user.getSabbathClass() != null) {
            selectedClass = user.getSabbathClass();
        } else if (classId != null) {
            selectedClass = classRepo.findById(classId).orElse(classes.get(0));
        } else {
            selectedClass = classes.get(0);
        }

        List<Member> members = memberRepo.findBySabbathClassAndStatusOrderByListOrderAsc(selectedClass, "ACTIVE");
        List<AttendanceRecord> qRecords = attendanceRepo.findByYearAndQuarter(2027, quarter);
        Map<String, String> attMap = new HashMap<>();
        for (AttendanceRecord ar : qRecords) {
            if (ar.getMember() != null && ar.getMember().getSabbathClass().getId().equals(selectedClass.getId())) {
                attMap.put(ar.getMember().getId() + "_" + ar.getSabbathNum(), ar.getStatus());
            }
        }

        Map<Integer, WeeklyClassStat> statMap = new HashMap<>();
        for (int w = 1; w <= 13; w++) {
            WeeklyClassStat st = statRepo.findBySabbathClassAndYearAndQuarterAndSabbathNum(selectedClass, 2027, quarter, w)
                    .orElse(new WeeklyClassStat());
            statMap.put(w, st);
        }

        model.addAttribute("user", user);
        model.addAttribute("classes", classes);
        model.addAttribute("selectedClass", selectedClass);
        model.addAttribute("quarter", quarter);
        model.addAttribute("dates", QUARTER_DATES_2027.get(quarter));
        model.addAttribute("members", members);
        model.addAttribute("attMap", attMap);
        model.addAttribute("statMap", statMap);
        return "sekolah-sabat";
    }

    @PostMapping("/sekolah-sabat/save")
    public String saveSekolahSabat(@RequestParam Long classId,
                                   @RequestParam int quarter,
                                   @RequestParam Map<String, String> params,
                                   Authentication auth) {
        AppUser user = getCurrentUser(auth);
        SabbathClass sc = ("GURU_KELAS".equals(user.getRole()) && user.getSabbathClass() != null)
                ? user.getSabbathClass()
                : classRepo.findById(classId).orElseThrow();

        List<Member> members = memberRepo.findBySabbathClassAndStatusOrderByListOrderAsc(sc, "ACTIVE");
        for (Member m : members) {
            for (int w = 1; w <= 13; w++) {
                String val = params.getOrDefault("att_" + m.getId() + "_" + w, "");
                AttendanceRecord rec = attendanceRepo.findByMemberAndYearAndQuarterAndSabbathNum(m, 2027, quarter, w)
                        .orElseGet(() -> {
                            AttendanceRecord r = new AttendanceRecord();
                            r.setMember(m);
                            r.setYear(2027);
                            r.setQuarter(quarter);
                            r.setSabbathNum(w);
                            return r;
                        });
                rec.setStatus(val);
                attendanceRepo.save(rec);
            }
        }

        for (int w = 1; w <= 13; w++) {
            final int sab = w;
            int tetamu = parseIntSafe(params.get("tetamu_" + sab));
            WeeklyClassStat st = statRepo.findBySabbathClassAndYearAndQuarterAndSabbathNum(sc, 2027, quarter, sab)
                    .orElseGet(() -> {
                        WeeklyClassStat s = new WeeklyClassStat();
                        s.setSabbathClass(sc);
                        s.setYear(2027);
                        s.setQuarter(quarter);
                        s.setSabbathNum(sab);
                        return s;
                    });
            st.setTetamuCount(tetamu);
            statRepo.save(st);
        }

        return "redirect:/sekolah-sabat?classId=" + sc.getId() + "&quarter=" + quarter + "&saved=true";
    }

    @GetMapping("/pelayanan-peribadi")
    public String pelayananPeribadi(@RequestParam(defaultValue = "0") Long classId,
                                    @RequestParam(defaultValue = "1") int quarter,
                                    Authentication auth, Model model) {
        AppUser user = getCurrentUser(auth);
        List<SabbathClass> classes = classRepo.findAll();

        if ("GURU_KELAS".equals(user.getRole()) && user.getSabbathClass() != null) {
            classId = user.getSabbathClass().getId();
        }
        SabbathClass selectedClass = classId == 0 ? null : classRepo.findById(classId).orElse(null);

        int[][] matrix = new int[7][13];
        int[][] ksnMatrix = new int[3][13];
        int[] rowTotals = new int[7];
        int[] ksnTotals = new int[3];

        List<WeeklyClassStat> stats = statRepo.findByYearAndQuarter(2027, quarter);
        for (WeeklyClassStat st : stats) {
            if (selectedClass == null || (st.getSabbathClass() != null && st.getSabbathClass().getId().equals(selectedClass.getId()))) {
                int wIdx = st.getSabbathNum() - 1;
                if (wIdx >= 0 && wIdx < 13) {
                    matrix[0][wIdx] += st.getPmDilatih();
                    matrix[1][wIdx] += st.getPmPenginjilan();
                    matrix[2][wIdx] += st.getPmSeminar();
                    matrix[3][wIdx] += st.getPmPelajaranAlkitab();
                    matrix[4][wIdx] += st.getPmBaptisan();
                    matrix[5][wIdx] += st.getPmRisalah();
                    matrix[6][wIdx] += st.getPmMasyarakat();

                    ksnMatrix[0][wIdx] += st.getKsnPendaftaran();
                    ksnMatrix[1][wIdx] += st.getKsnTamatan();
                    ksnMatrix[2][wIdx] += st.getKsnBaptisan();
                }
            }
        }

        for (int r = 0; r < 7; r++) {
            for (int w = 0; w < 13; w++) rowTotals[r] += matrix[r][w];
        }
        for (int r = 0; r < 3; r++) {
            for (int w = 0; w < 13; w++) ksnTotals[r] += ksnMatrix[r][w];
        }

        model.addAttribute("user", user);
        model.addAttribute("classes", classes);
        model.addAttribute("selectedClassId", classId);
        model.addAttribute("selectedClass", selectedClass);
        model.addAttribute("quarter", quarter);
        model.addAttribute("dates", QUARTER_DATES_2027.get(quarter));
        model.addAttribute("pmItems", PM_ITEMS);
        model.addAttribute("ksnItems", KSN_ITEMS);
        model.addAttribute("aggregatedMatrix", matrix);
        model.addAttribute("classMatrix", matrix);
        model.addAttribute("aggregatedKsn", ksnMatrix);
        model.addAttribute("classKsn", ksnMatrix);
        model.addAttribute("rowTotals", rowTotals);
        model.addAttribute("ksnTotals", ksnTotals);
        return "pelayanan-peribadi";
    }

    @PostMapping("/pelayanan-peribadi/save")
    public String savePelayananPeribadi(@RequestParam Long classId,
                                        @RequestParam int quarter,
                                        @RequestParam Map<String, String> params,
                                        Authentication auth) {
        AppUser user = getCurrentUser(auth);
        SabbathClass sc = ("GURU_KELAS".equals(user.getRole()) && user.getSabbathClass() != null)
                ? user.getSabbathClass()
                : classRepo.findById(classId).orElseThrow();

        for (int w = 1; w <= 13; w++) {
            final int sab = w;
            WeeklyClassStat st = statRepo.findBySabbathClassAndYearAndQuarterAndSabbathNum(sc, 2027, quarter, sab)
                    .orElseGet(() -> {
                        WeeklyClassStat s = new WeeklyClassStat();
                        s.setSabbathClass(sc);
                        s.setYear(2027);
                        s.setQuarter(quarter);
                        s.setSabbathNum(sab);
                        return s;
                    });
            st.setPmDilatih(parseIntSafe(params.get("pm_0_" + sab)));
            st.setPmPenginjilan(parseIntSafe(params.get("pm_1_" + sab)));
            st.setPmSeminar(parseIntSafe(params.get("pm_2_" + sab)));
            st.setPmPelajaranAlkitab(parseIntSafe(params.get("pm_3_" + sab)));
            st.setPmBaptisan(parseIntSafe(params.get("pm_4_" + sab)));
            st.setPmRisalah(parseIntSafe(params.get("pm_5_" + sab)));
            st.setPmMasyarakat(parseIntSafe(params.get("pm_6_" + sab)));

            st.setKsnPendaftaran(parseIntSafe(params.get("ksn_0_" + sab)));
            st.setKsnTamatan(parseIntSafe(params.get("ksn_1_" + sab)));
            st.setKsnBaptisan(parseIntSafe(params.get("ksn_2_" + sab)));
            statRepo.save(st);
        }

        return "redirect:/pelayanan-peribadi?classId=" + sc.getId() + "&quarter=" + quarter + "&saved=true";
    }

    @GetMapping("/laporan-pastor")
    public String laporanPastor(@RequestParam(defaultValue = "1") int quarter,
                                Authentication auth, Model model) {
        AppUser user = getCurrentUser(auth);
        List<AttendanceRecord> allAtt = attendanceRepo.findAll();
        List<WeeklyClassStat> allStats = statRepo.findAll();

        List<Map<String, Object>> rows = new ArrayList<>();
        int grandSsH = 0, grandSsT = 0, grandPerbA = 0, grandPerbT = 0;

        for (int q = 1; q <= 4; q++) {
            final int qVal = q;
            for (int sab : new int[]{2, 7}) {
                long ssH = allAtt.stream().filter(a -> a.getQuarter() == qVal && a.getSabbathNum() == sab && "H".equals(a.getStatus())).count();
                int ssT = allStats.stream().filter(s -> s.getQuarter() == qVal && s.getSabbathNum() == sab).mapToInt(WeeklyClassStat::getTetamuCount).sum();
                PerbaktianRecord pr = perbaktianRepo.findByYearAndQuarterAndSabbathNum(2027, qVal, sab).orElse(new PerbaktianRecord());

                Map<String, Object> row = new LinkedHashMap<>();
                row.put("quarter", qVal);
                row.put("sabbathNum", sab);
                row.put("date", QUARTER_DATES_2027.get(qVal).get(sab - 1).replace("/27", "/2027"));
                row.put("ssH", ssH);
                row.put("ssT", ssT);
                row.put("ssTotal", ssH + ssT);
                row.put("perbAnggota", pr.getAnggotaCount());
                row.put("perbTetamu", pr.getTetamuCount());
                row.put("perbTotal", pr.getAnggotaCount() + pr.getTetamuCount());
                rows.add(row);

                grandSsH += (int) ssH;
                grandSsT += ssT;
                grandPerbA += pr.getAnggotaCount();
                grandPerbT += pr.getTetamuCount();
            }
        }

        PerbaktianRecord qSab2 = perbaktianRepo.findByYearAndQuarterAndSabbathNum(2027, quarter, 2).orElse(new PerbaktianRecord());
        PerbaktianRecord qSab7 = perbaktianRepo.findByYearAndQuarterAndSabbathNum(2027, quarter, 7).orElse(new PerbaktianRecord());
        QuarterlyReportMeta meta = metaRepo.findByYearAndQuarter(2027, quarter).orElse(new QuarterlyReportMeta());

        model.addAttribute("user", user);
        model.addAttribute("quarter", quarter);
        model.addAttribute("rows", rows);
        model.addAttribute("grandSsH", grandSsH);
        model.addAttribute("grandSsT", grandSsT);
        model.addAttribute("grandSsTotal", grandSsH + grandSsT);
        model.addAttribute("grandPerbA", grandPerbA);
        model.addAttribute("grandPerbT", grandPerbT);
        model.addAttribute("grandPerbTotal", grandPerbA + grandPerbT);
        model.addAttribute("qSab2", qSab2);
        model.addAttribute("qSab7", qSab7);
        model.addAttribute("currentMeta", meta);
        return "laporan-pastor";
    }

    @PostMapping("/laporan-pastor/save")
    public String saveLaporanPastor(@RequestParam int quarter,
                                    @RequestParam(defaultValue = "0") int anggotaSab2,
                                    @RequestParam(defaultValue = "0") int tetamuSab2,
                                    @RequestParam(defaultValue = "0") int anggotaSab7,
                                    @RequestParam(defaultValue = "0") int tetamuSab7,
                                    @RequestParam(required = false) String pastorRemarks) {
        savePerbaktian(quarter, 2, anggotaSab2, tetamuSab2);
        savePerbaktian(quarter, 7, anggotaSab7, tetamuSab7);

        QuarterlyReportMeta meta = metaRepo.findByYearAndQuarter(2027, quarter).orElseGet(() -> {
            QuarterlyReportMeta m = new QuarterlyReportMeta();
            m.setYear(2027);
            m.setQuarter(quarter);
            return m;
        });
        meta.setPastorRemarks(pastorRemarks);
        metaRepo.save(meta);

        return "redirect:/laporan-pastor?quarter=" + quarter + "&saved=true";
    }

    private void savePerbaktian(int quarter, int sabbathNum, int anggota, int tetamu) {
        PerbaktianRecord pr = perbaktianRepo.findByYearAndQuarterAndSabbathNum(2027, quarter, sabbathNum)
                .orElseGet(() -> {
                    PerbaktianRecord r = new PerbaktianRecord();
                    r.setYear(2027);
                    r.setQuarter(quarter);
                    r.setSabbathNum(sabbathNum);
                    return r;
                });
        pr.setAnggotaCount(anggota);
        pr.setTetamuCount(tetamu);
        perbaktianRepo.save(pr);
    }

    @GetMapping("/laporan-setiausaha")
    public String laporanSetiausaha(@RequestParam(defaultValue = "1") int quarter,
                                    Authentication auth, Model model) {
        AppUser user = getCurrentUser(auth);
        long baseMembers = memberRepo.countByStatus("ACTIVE");
        List<AttendanceRecord> allAttendance = attendanceRepo.findAll();

        for (int q = 1; q <= 4; q++) {
            final int qVal = q;
            List<MembershipMovement> movs = movementRepo.findByYearAndQuarter(2027, qVal);
            long tambah = movs.stream().filter(m -> List.of("BAPTISAN", "PENGAKUAN_IMAN", "PINDAH_MASUK").contains(m.getMovementType())).count();
            long kurang = movs.stream().filter(m -> List.of("PINDAH_KELUAR", "KEMATIAN", "MURTAD", "HILANG").contains(m.getMovementType())).count();
            long totalA = baseMembers + tambah - kurang;

            long ssPresent = allAttendance.stream().filter(a -> a.getQuarter() == qVal && "H".equals(a.getStatus())).count();
            long distinctSabs = allAttendance.stream().filter(a -> a.getQuarter() == qVal && a.getStatus() != null && !a.getStatus().isEmpty())
                    .map(AttendanceRecord::getSabbathNum).distinct().count();
            double avgB = distinctSabs > 0 ? (double) ssPresent / distinctSabs : 0.0;

            List<PerbaktianRecord> pRecs = perbaktianRepo.findByYearAndQuarter(2027, qVal);
            double avgC = pRecs.isEmpty() ? 0.0 : pRecs.stream().mapToInt(r -> r.getAnggotaCount() + r.getTetamuCount()).average().orElse(0.0);
            double composite = (totalA + avgB + avgC) / 3.0;

            Map<String, Object> qData = new HashMap<>();
            qData.put("base", baseMembers);
            qData.put("tambah", tambah);
            qData.put("kurang", kurang);
            qData.put("totalA", totalA);
            qData.put("avgB", String.format("%.1f", avgB));
            qData.put("avgC", String.format("%.1f", avgC));
            qData.put("composite", String.format("%.1f", composite));
            model.addAttribute("q" + qVal, qData);
        }

        QuarterlyReportMeta currentMeta = metaRepo.findByYearAndQuarter(2027, quarter).orElse(new QuarterlyReportMeta());
        List<MembershipMovement> movements = movementRepo.findByYearAndQuarter(2027, quarter);

        model.addAttribute("user", user);
        model.addAttribute("quarter", quarter);
        model.addAttribute("currentMeta", currentMeta);
        model.addAttribute("movements", movements);
        return "laporan-setiausaha";
    }

    @PostMapping("/laporan-setiausaha/save-meta")
    public String saveSetiausahaMeta(@RequestParam int quarter,
                                     @RequestParam(defaultValue = "0") int anggotaBerbakti,
                                     @RequestParam(defaultValue = "0") int anggotaTidakAktif,
                                     @RequestParam(defaultValue = "0") int jumlahKeluarga) {
        QuarterlyReportMeta meta = metaRepo.findByYearAndQuarter(2027, quarter).orElseGet(() -> {
            QuarterlyReportMeta m = new QuarterlyReportMeta();
            m.setYear(2027);
            m.setQuarter(quarter);
            return m;
        });
        meta.setAnggotaBerbakti(anggotaBerbakti);
        meta.setAnggotaTidakAktif(anggotaTidakAktif);
        meta.setJumlahKeluarga(jumlahKeluarga);
        metaRepo.save(meta);
        return "redirect:/laporan-setiausaha?quarter=" + quarter + "&saved=true";
    }

    @PostMapping("/laporan-setiausaha/add-movement")
    public String addMovement(@RequestParam int quarter,
                              @RequestParam String fullName,
                              @RequestParam String movementType,
                              @RequestParam(required = false) String movementDate,
                              @RequestParam(required = false) String churchNote) {
        MembershipMovement mm = new MembershipMovement();
        mm.setYear(2027);
        mm.setQuarter(quarter);
        mm.setFullName(fullName.trim());
        mm.setMovementType(movementType);
        mm.setMovementDate(movementDate);
        mm.setChurchNote(churchNote);
        movementRepo.save(mm);
        return "redirect:/laporan-setiausaha?quarter=" + quarter + "&saved=true";
    }

    @PostMapping("/laporan-setiausaha/delete-movement")
    public String deleteMovement(@RequestParam Long movementId, @RequestParam int quarter) {
        movementRepo.deleteById(movementId);
        return "redirect:/laporan-setiausaha?quarter=" + quarter + "&deleted=true";
    }

    @GetMapping("/admin")
    public String adminPanel(Authentication auth, Model model) {
        AppUser user = getCurrentUser(auth);
        model.addAttribute("user", user);
        model.addAttribute("classes", classRepo.findAll());
        model.addAttribute("members", memberRepo.findAll());
        model.addAttribute("users", userRepo.findAll());
        return "admin";
    }

    @PostMapping("/admin/add-member")
    public String addMember(@RequestParam String fullName,
                            @RequestParam(required = false) Integer age,
                            @RequestParam Long classId) {
        SabbathClass sc = classRepo.findById(classId).orElseThrow();
        List<Member> existing = memberRepo.findBySabbathClassOrderByListOrderAsc(sc);
        Member m = new Member();
        m.setFullName(fullName.trim());
        m.setAge(age);
        m.setSabbathClass(sc);
        m.setListOrder(existing.size() + 1);
        m.setStatus("ACTIVE");
        memberRepo.save(m);
        return "redirect:/admin?saved=true";
    }

    @PostMapping("/admin/delete-member")
    public String deleteMember(@RequestParam Long memberId) {
        memberRepo.deleteById(memberId);
        return "redirect:/admin?deleted=true";
    }

    @PostMapping("/admin/reset-password")
    public String resetUserPassword(@RequestParam Long userId, @RequestParam String newPassword) {
        AppUser u = userRepo.findById(userId).orElseThrow();
        u.setPassword(passwordEncoder.encode(newPassword));
        userRepo.save(u);
        return "redirect:/admin?saved=true";
    }

    @GetMapping("/tukar-kata-laluan")
    public String tukarKataLaluanPage(Authentication auth, Model model) {
        model.addAttribute("user", getCurrentUser(auth));
        return "tukar-kata-laluan";
    }

    @PostMapping("/tukar-kata-laluan")
    public String tukarKataLaluan(@RequestParam String newPassword, Authentication auth) {
        AppUser u = getCurrentUser(auth);
        u.setPassword(passwordEncoder.encode(newPassword));
        userRepo.save(u);
        return "redirect:/tukar-kata-laluan?saved=true";
    }

    @GetMapping("/export-excel")
    public ResponseEntity<byte[]> exportExcel(@RequestParam(defaultValue = "1") int quarter) throws IOException {
        byte[] bytes = excelExportService.generateFullWorkbook(quarter);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"Rekod_Kehadiran_Sekolah_Sabat_2027_Portal_Kehadiran_27.xlsx\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(bytes);
    }

    private int parseIntSafe(String val) {
        if (val == null || val.isBlank()) return 0;
        try {
            return Math.max(0, Integer.parseInt(val.trim()));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
