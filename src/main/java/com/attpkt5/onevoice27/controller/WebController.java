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
            "1. Bil. Anggota dilatih Minggu ini",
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

    private boolean canEditClass(AppUser user, Long classId) {
        if ("ADMIN".equals(user.getRole())) return true;
        return "GURU_KELAS".equals(user.getRole())
                && user.getSabbathClass() != null
                && user.getSabbathClass().getId().equals(classId);
    }

    private boolean canEditReports(AppUser user) {
        return "ADMIN".equals(user.getRole()) || "SETIAUSAHA".equals(user.getRole());
    }

    @GetMapping("/")
    public String home(Authentication auth) {
        AppUser user = getCurrentUser(auth);
        if ("ADMIN".equals(user.getRole())) return "redirect:/admin";
        return "redirect:/sekolah-sabat";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    // ==================== 1. SEKOLAH SABAT ====================
    @GetMapping("/sekolah-sabat")
    public String sekolahSabat(@RequestParam(required = false) Long classId,
                               @RequestParam(defaultValue = "1") int quarter,
                               @RequestParam(defaultValue = "1") int sabbath,
                               Authentication auth, Model model) {
        AppUser user = getCurrentUser(auth);
        List<SabbathClass> classes = classRepo.findAll();

        SabbathClass selectedClass;
        if (classId != null) {
            selectedClass = classRepo.findById(classId).orElse(classes.get(0));
        } else if ("GURU_KELAS".equals(user.getRole()) && user.getSabbathClass() != null) {
            selectedClass = user.getSabbathClass();
        } else {
            selectedClass = classes.get(0);
        }

        if (quarter < 1 || quarter > 4) quarter = 1;
        if (sabbath < 1 || sabbath > 13) sabbath = 1;
        final int activeSabbath = sabbath;

        List<Member> members = memberRepo.findBySabbathClassAndStatusOrderByListOrderAsc(selectedClass, "ACTIVE");
        List<AttendanceRecord> qRecords = attendanceRepo.findByYearAndQuarter(2027, quarter);
        Map<Long, String> sabbathAttMap = new HashMap<>();
        for (AttendanceRecord ar : qRecords) {
            if (ar.getSabbathNum() == activeSabbath && ar.getMember() != null
                    && ar.getMember().getSabbathClass().getId().equals(selectedClass.getId())) {
                sabbathAttMap.put(ar.getMember().getId(), ar.getStatus());
            }
        }

        WeeklyClassStat currentStat = statRepo
                .findBySabbathClassAndYearAndQuarterAndSabbathNum(selectedClass, 2027, quarter, activeSabbath)
                .orElse(new WeeklyClassStat());

        int[] pmWeekVals = new int[]{
                currentStat.getPmDilatih(),
                currentStat.getPmPenginjilan(),
                currentStat.getPmSeminar(),
                currentStat.getPmPelajaranAlkitab(),
                currentStat.getPmBaptisan(),
                currentStat.getPmRisalah(),
                currentStat.getPmMasyarakat()
        };
        int[] ksnWeekVals = new int[]{
                currentStat.getKsnPendaftaran(),
                currentStat.getKsnTamatan(),
                currentStat.getKsnBaptisan()
        };

        int[] pmQuarterTotals = new int[7];
        int[] ksnQuarterTotals = new int[3];
        List<WeeklyClassStat> qStats = statRepo.findByYearAndQuarter(2027, quarter);
        for (WeeklyClassStat st : qStats) {
            if (st.getSabbathClass() != null && st.getSabbathClass().getId().equals(selectedClass.getId())) {
                pmQuarterTotals[0] += st.getPmDilatih();
                pmQuarterTotals[1] += st.getPmPenginjilan();
                pmQuarterTotals[2] += st.getPmSeminar();
                pmQuarterTotals[3] += st.getPmPelajaranAlkitab();
                pmQuarterTotals[4] += st.getPmBaptisan();
                pmQuarterTotals[5] += st.getPmRisalah();
                pmQuarterTotals[6] += st.getPmMasyarakat();

                ksnQuarterTotals[0] += st.getKsnPendaftaran();
                ksnQuarterTotals[1] += st.getKsnTamatan();
                ksnQuarterTotals[2] += st.getKsnBaptisan();
            }
        }

        List<String> dates = QUARTER_DATES_2027.get(quarter);
        boolean canEdit = canEditClass(user, selectedClass.getId());

        model.addAttribute("user", user);
        model.addAttribute("canEdit", canEdit);
        model.addAttribute("classes", classes);
        model.addAttribute("selectedClass", selectedClass);
        model.addAttribute("quarter", quarter);
        model.addAttribute("sabbath", activeSabbath);
        model.addAttribute("sabbathDate", dates.get(activeSabbath - 1));
        model.addAttribute("dates", dates);
        model.addAttribute("members", members);
        model.addAttribute("sabbathAttMap", sabbathAttMap);
        model.addAttribute("currentStat", currentStat);
        model.addAttribute("pmItems", PM_ITEMS);
        model.addAttribute("ksnItems", KSN_ITEMS);
        model.addAttribute("pmWeekVals", pmWeekVals);
        model.addAttribute("ksnWeekVals", ksnWeekVals);
        model.addAttribute("pmQuarterTotals", pmQuarterTotals);
        model.addAttribute("ksnQuarterTotals", ksnQuarterTotals);
        return "sekolah-sabat";
    }

    @PostMapping("/sekolah-sabat/save")
    public String saveSekolahSabat(@RequestParam Long classId,
                                   @RequestParam int quarter,
                                   @RequestParam int sabbath,
                                   @RequestParam Map<String, String> params,
                                   Authentication auth) {
        AppUser user = getCurrentUser(auth);
        if (!canEditClass(user, classId)) {
            return "redirect:/sekolah-sabat?classId=" + classId + "&quarter=" + quarter + "&sabbath=" + sabbath + "&readonly=true";
        }

        SabbathClass sc = classRepo.findById(classId).orElseThrow();
        final int sab = sabbath;
        List<Member> members = memberRepo.findBySabbathClassAndStatusOrderByListOrderAsc(sc, "ACTIVE");
        List<AttendanceRecord> toSave = new ArrayList<>();
        for (Member m : members) {
            String val = params.getOrDefault("att_" + m.getId(), "");
            AttendanceRecord rec = attendanceRepo.findByMemberAndYearAndQuarterAndSabbathNum(m, 2027, quarter, sab)
                    .orElseGet(() -> {
                        AttendanceRecord r = new AttendanceRecord();
                        r.setMember(m);
                        r.setYear(2027);
                        r.setQuarter(quarter);
                        r.setSabbathNum(sab);
                        return r;
                    });
            rec.setStatus(val);
            toSave.add(rec);
        }
        attendanceRepo.saveAll(toSave);

        int tetamu = parseIntSafe(params.get("tetamuCount"));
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
        if (params.containsKey("pm_0")) {
            st.setPmDilatih(parseIntSafe(params.get("pm_0")));
            st.setPmPenginjilan(parseIntSafe(params.get("pm_1")));
            st.setPmSeminar(parseIntSafe(params.get("pm_2")));
            st.setPmPelajaranAlkitab(parseIntSafe(params.get("pm_3")));
            st.setPmBaptisan(parseIntSafe(params.get("pm_4")));
            st.setPmRisalah(parseIntSafe(params.get("pm_5")));
            st.setPmMasyarakat(parseIntSafe(params.get("pm_6")));

            st.setKsnPendaftaran(parseIntSafe(params.get("ksn_0")));
            st.setKsnTamatan(parseIntSafe(params.get("ksn_1")));
            st.setKsnBaptisan(parseIntSafe(params.get("ksn_2")));
        }
        statRepo.save(st);

        return "redirect:/sekolah-sabat?classId=" + sc.getId() + "&quarter=" + quarter + "&sabbath=" + sab + "&saved=true";
    }

    @PostMapping("/sekolah-sabat/reset")
    public String resetSekolahSabat(@RequestParam Long classId,
                                    @RequestParam int quarter,
                                    @RequestParam int sabbath,
                                    Authentication auth) {
        AppUser user = getCurrentUser(auth);
        if (!canEditClass(user, classId)) {
            return "redirect:/sekolah-sabat?classId=" + classId + "&quarter=" + quarter + "&sabbath=" + sabbath + "&readonly=true";
        }

        SabbathClass sc = classRepo.findById(classId).orElseThrow();
        List<Member> members = memberRepo.findBySabbathClassAndStatusOrderByListOrderAsc(sc, "ACTIVE");
        for (Member m : members) {
            attendanceRepo.findByMemberAndYearAndQuarterAndSabbathNum(m, 2027, quarter, sabbath)
                    .ifPresent(rec -> {
                        rec.setStatus("");
                        attendanceRepo.save(rec);
                    });
        }

        statRepo.findBySabbathClassAndYearAndQuarterAndSabbathNum(sc, 2027, quarter, sabbath)
                .ifPresent(st -> {
                    st.setTetamuCount(0);
                    statRepo.save(st);
                });

        return "redirect:/sekolah-sabat?classId=" + classId + "&quarter=" + quarter + "&sabbath=" + sabbath + "&reset=true";
    }

    @PostMapping("/sekolah-sabat/reset-pm")
    public String resetSekolahSabatPm(@RequestParam Long classId,
                                      @RequestParam int quarter,
                                      @RequestParam int sabbath,
                                      Authentication auth) {
        AppUser user = getCurrentUser(auth);
        if (!canEditClass(user, classId)) {
            return "redirect:/sekolah-sabat?classId=" + classId + "&quarter=" + quarter + "&sabbath=" + sabbath + "&readonly=true";
        }

        SabbathClass sc = classRepo.findById(classId).orElseThrow();
        statRepo.findBySabbathClassAndYearAndQuarterAndSabbathNum(sc, 2027, quarter, sabbath)
                .ifPresent(st -> {
                    st.setPmDilatih(0);
                    st.setPmPenginjilan(0);
                    st.setPmSeminar(0);
                    st.setPmPelajaranAlkitab(0);
                    st.setPmBaptisan(0);
                    st.setPmRisalah(0);
                    st.setPmMasyarakat(0);
                    st.setKsnPendaftaran(0);
                    st.setKsnTamatan(0);
                    st.setKsnBaptisan(0);
                    statRepo.save(st);
                });

        return "redirect:/sekolah-sabat?classId=" + classId + "&quarter=" + quarter + "&sabbath=" + sabbath + "&reset=true";
    }

    @PostMapping("/sekolah-sabat/add-member")
    public String addMemberInline(@RequestParam String fullName,
                                  @RequestParam(required = false) Integer age,
                                  @RequestParam Long classId,
                                  @RequestParam int quarter,
                                  @RequestParam int sabbath,
                                  Authentication auth) {
        AppUser user = getCurrentUser(auth);
        if (!canEditClass(user, classId)) {
            return "redirect:/sekolah-sabat?classId=" + classId + "&quarter=" + quarter + "&sabbath=" + sabbath + "&readonly=true";
        }

        SabbathClass sc = classRepo.findById(classId).orElseThrow();
        List<Member> existing = memberRepo.findBySabbathClassOrderByListOrderAsc(sc);
        Member m = new Member();
        m.setFullName(fullName.trim());
        m.setAge(age);
        m.setSabbathClass(sc);
        m.setListOrder(existing.size() + 1);
        m.setStatus("ACTIVE");
        memberRepo.save(m);

        return "redirect:/sekolah-sabat?classId=" + classId + "&quarter=" + quarter + "&sabbath=" + sabbath + "&memberAdded=true";
    }

    @PostMapping("/sekolah-sabat/update-member")
    public String updateMemberInline(@RequestParam Long memberId,
                                     @RequestParam String fullName,
                                     @RequestParam(required = false) Integer age,
                                     @RequestParam(required = false) Long targetClassId,
                                     @RequestParam Long classId,
                                     @RequestParam int quarter,
                                     @RequestParam int sabbath,
                                     Authentication auth) {
        AppUser user = getCurrentUser(auth);
        if (!canEditClass(user, classId)) {
            return "redirect:/sekolah-sabat?classId=" + classId + "&quarter=" + quarter + "&sabbath=" + sabbath + "&readonly=true";
        }

        Member m = memberRepo.findById(memberId).orElseThrow();
        m.setFullName(fullName.trim());
        m.setAge(age);

        if (targetClassId != null && !targetClassId.equals(m.getSabbathClass().getId())) {
            SabbathClass newClass = classRepo.findById(targetClassId).orElseThrow();
            List<Member> targetMembers = memberRepo.findBySabbathClassOrderByListOrderAsc(newClass);
            m.setSabbathClass(newClass);
            m.setListOrder(targetMembers.size() + 1);
        }

        memberRepo.save(m);
        return "redirect:/sekolah-sabat?classId=" + classId + "&quarter=" + quarter + "&sabbath=" + sabbath + "&updated=true";
    }

    @PostMapping("/sekolah-sabat/delete-member")
    public String deleteMemberInline(@RequestParam Long memberId,
                                     @RequestParam Long classId,
                                     @RequestParam int quarter,
                                     @RequestParam int sabbath,
                                     Authentication auth) {
        AppUser user = getCurrentUser(auth);
        if (!canEditClass(user, classId)) {
            return "redirect:/sekolah-sabat?classId=" + classId + "&quarter=" + quarter + "&sabbath=" + sabbath + "&readonly=true";
        }

        memberRepo.findById(memberId).ifPresent(m -> {
            m.setStatus("INACTIVE");
            memberRepo.save(m);
        });
        return "redirect:/sekolah-sabat?classId=" + classId + "&quarter=" + quarter + "&sabbath=" + sabbath + "&deleted=true";
    }

    // ==================== 2. PELAYANAN PERIBADI ====================
    @GetMapping("/pelayanan-peribadi")
    public String pelayananPeribadi(@RequestParam(required = false) Long classId,
                                    @RequestParam(defaultValue = "1") int quarter,
                                    Authentication auth, Model model) {
        AppUser user = getCurrentUser(auth);
        List<SabbathClass> classes = classRepo.findAll();

        if (classId == null) {
            if ("GURU_KELAS".equals(user.getRole()) && user.getSabbathClass() != null) {
                classId = user.getSabbathClass().getId();
            } else {
                classId = 0L;
            }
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

        boolean canEdit = selectedClass != null && canEditClass(user, selectedClass.getId());

        model.addAttribute("user", user);
        model.addAttribute("canEdit", canEdit);
        model.addAttribute("classes", classes);
        model.addAttribute("selectedClassId", classId);
        model.addAttribute("selectedClass", selectedClass);
        model.addAttribute("quarter", quarter);
        model.addAttribute("dates", QUARTER_DATES_2027.get(quarter));
        model.addAttribute("pmItems", PM_ITEMS);
        model.addAttribute("ksnItems", KSN_ITEMS);
        model.addAttribute("classMatrix", matrix);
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
        if (classId == null || classId == 0L || !canEditClass(user, classId)) {
            return "redirect:/pelayanan-peribadi?classId=" + classId + "&quarter=" + quarter + "&readonly=true";
        }

        SabbathClass sc = classRepo.findById(classId).orElseThrow();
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

    @PostMapping("/pelayanan-peribadi/reset")
    public String resetPelayananPeribadi(@RequestParam Long classId,
                                         @RequestParam int quarter,
                                         Authentication auth) {
        AppUser user = getCurrentUser(auth);
        if (classId == null || classId == 0L || !canEditClass(user, classId)) {
            return "redirect:/pelayanan-peribadi?classId=" + classId + "&quarter=" + quarter + "&readonly=true";
        }

        SabbathClass sc = classRepo.findById(classId).orElseThrow();
        for (int w = 1; w <= 13; w++) {
            statRepo.findBySabbathClassAndYearAndQuarterAndSabbathNum(sc, 2027, quarter, w)
                    .ifPresent(st -> {
                        st.setPmDilatih(0);
                        st.setPmPenginjilan(0);
                        st.setPmSeminar(0);
                        st.setPmPelajaranAlkitab(0);
                        st.setPmBaptisan(0);
                        st.setPmRisalah(0);
                        st.setPmMasyarakat(0);
                        st.setKsnPendaftaran(0);
                        st.setKsnTamatan(0);
                        st.setKsnBaptisan(0);
                        statRepo.save(st);
                    });
        }

        return "redirect:/pelayanan-peribadi?classId=" + classId + "&quarter=" + quarter + "&reset=true";
    }

    // ==================== 3. LAPORAN PASTOR ====================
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
                long ssH = allAtt.stream()
                        .filter(a -> a.getQuarter() == qVal && a.getSabbathNum() == sab && "H".equals(a.getStatus()))
                        .count();
                int ssT = allStats.stream()
                        .filter(s -> s.getQuarter() == qVal && s.getSabbathNum() == sab)
                        .mapToInt(WeeklyClassStat::getTetamuCount)
                        .sum();
                PerbaktianRecord pr = perbaktianRepo.findByYearAndQuarterAndSabbathNum(2027, qVal, sab)
                        .orElse(new PerbaktianRecord());
                QuarterlyReportMeta qMeta = metaRepo.findByYearAndQuarter(2027, qVal)
                        .orElse(new QuarterlyReportMeta());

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
                row.put("catatan", (qMeta.getPastorRemarks() != null && !qMeta.getPastorRemarks().isBlank()) ? qMeta.getPastorRemarks() : "-");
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
        model.addAttribute("canEdit", canEditReports(user));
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
                                    @RequestParam(required = false) String pastorRemarks,
                                    Authentication auth) {
        AppUser user = getCurrentUser(auth);
        if (!canEditReports(user)) {
            return "redirect:/laporan-pastor?quarter=" + quarter + "&readonly=true";
        }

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

    @PostMapping("/laporan-pastor/reset")
    public String resetLaporanPastor(@RequestParam int quarter, Authentication auth) {
        AppUser user = getCurrentUser(auth);
        if (!canEditReports(user)) {
            return "redirect:/laporan-pastor?quarter=" + quarter + "&readonly=true";
        }

        for (int sab : new int[]{2, 7}) {
            perbaktianRepo.findByYearAndQuarterAndSabbathNum(2027, quarter, sab)
                    .ifPresent(pr -> {
                        pr.setAnggotaCount(0);
                        pr.setTetamuCount(0);
                        perbaktianRepo.save(pr);
                    });
        }

        metaRepo.findByYearAndQuarter(2027, quarter).ifPresent(meta -> {
            meta.setPastorRemarks("");
            metaRepo.save(meta);
        });

        return "redirect:/laporan-pastor?quarter=" + quarter + "&reset=true";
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

    // ==================== 4. LAPORAN SETIAUSAHA ====================
    @GetMapping("/laporan-setiausaha")
    public String laporanSetiausaha(@RequestParam(defaultValue = "1") int quarter,
                                    Authentication auth, Model model) {
        AppUser user = getCurrentUser(auth);
        long baseMembers = memberRepo.countByStatus("ACTIVE");
        List<AttendanceRecord> allAttendance = attendanceRepo.findAll();

        List<MembershipMovement> activeMovs = movementRepo.findByYearAndQuarter(2027, quarter);
        long baptisanCount = activeMovs.stream().filter(m -> "BAPTISAN".equals(m.getMovementType())).count();
        long pengakuanCount = activeMovs.stream().filter(m -> "PENGAKUAN_IMAN".equals(m.getMovementType())).count();
        long pindahMasukCount = activeMovs.stream().filter(m -> "PINDAH_MASUK".equals(m.getMovementType())).count();
        long jumlahMasuk = baptisanCount + pengakuanCount + pindahMasukCount;

        long pindahKeluarCount = activeMovs.stream().filter(m -> "PINDAH_KELUAR".equals(m.getMovementType())).count();
        long murtadCount = activeMovs.stream().filter(m -> "MURTAD".equals(m.getMovementType())).count();
        long kematianCount = activeMovs.stream().filter(m -> "KEMATIAN".equals(m.getMovementType())).count();
        long hilangCount = activeMovs.stream().filter(m -> "HILANG".equals(m.getMovementType())).count();
        long jumlahDigugurkan = pindahKeluarCount + murtadCount + kematianCount + hilangCount;

        long totalA = baseMembers + jumlahMasuk - jumlahDigugurkan;

        long ssPresent = allAttendance.stream().filter(a -> a.getQuarter() == quarter && "H".equals(a.getStatus())).count();
        long distinctSabs = allAttendance.stream().filter(a -> a.getQuarter() == quarter && a.getStatus() != null && !a.getStatus().isEmpty())
                .map(AttendanceRecord::getSabbathNum).distinct().count();
        double avgB = distinctSabs > 0 ? (double) ssPresent / distinctSabs : 0.0;

        List<PerbaktianRecord> pRecs = perbaktianRepo.findByYearAndQuarter(2027, quarter);
        double avgC = pRecs.isEmpty() ? 0.0 : pRecs.stream().mapToInt(r -> r.getAnggotaCount() + r.getTetamuCount()).average().orElse(0.0);
        double composite = (totalA + avgB + avgC) / 3.0;

        QuarterlyReportMeta currentMeta = metaRepo.findByYearAndQuarter(2027, quarter).orElse(new QuarterlyReportMeta());

        model.addAttribute("user", user);
        model.addAttribute("canEdit", canEditReports(user));
        model.addAttribute("quarter", quarter);
        model.addAttribute("baseMembers", baseMembers);
        model.addAttribute("baptisanCount", baptisanCount);
        model.addAttribute("pengakuanCount", pengakuanCount);
        model.addAttribute("pindahMasukCount", pindahMasukCount);
        model.addAttribute("jumlahMasuk", jumlahMasuk);
        model.addAttribute("pindahKeluarCount", pindahKeluarCount);
        model.addAttribute("murtadCount", murtadCount);
        model.addAttribute("kematianCount", kematianCount);
        model.addAttribute("hilangCount", hilangCount);
        model.addAttribute("jumlahDigugurkan", jumlahDigugurkan);
        model.addAttribute("totalA", totalA);
        model.addAttribute("avgB", String.format("%.1f", avgB));
        model.addAttribute("avgC", String.format("%.1f", avgC));
        model.addAttribute("composite", String.format("%.1f", composite));
        model.addAttribute("currentMeta", currentMeta);
        model.addAttribute("movements", activeMovs);
        return "laporan-setiausaha";
    }

    @PostMapping("/laporan-setiausaha/save-meta")
    public String saveSetiausahaMeta(@RequestParam int quarter,
                                     @RequestParam(defaultValue = "0") int anggotaBerbakti,
                                     @RequestParam(defaultValue = "0") int anggotaTidakAktif,
                                     @RequestParam(defaultValue = "0") int jumlahKeluarga,
                                     Authentication auth) {
        AppUser user = getCurrentUser(auth);
        if (!canEditReports(user)) {
            return "redirect:/laporan-setiausaha?quarter=" + quarter + "&readonly=true";
        }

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
                              @RequestParam(required = false) String churchNote,
                              Authentication auth) {
        AppUser user = getCurrentUser(auth);
        if (!canEditReports(user)) {
            return "redirect:/laporan-setiausaha?quarter=" + quarter + "&readonly=true";
        }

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
    public String deleteMovement(@RequestParam Long movementId,
                                 @RequestParam int quarter,
                                 Authentication auth) {
        AppUser user = getCurrentUser(auth);
        if (!canEditReports(user)) {
            return "redirect:/laporan-setiausaha?quarter=" + quarter + "&readonly=true";
        }

        movementRepo.deleteById(movementId);
        return "redirect:/laporan-setiausaha?quarter=" + quarter + "&deleted=true";
    }

    @PostMapping("/laporan-setiausaha/save-signatures")
    public String saveSetiausahaSignatures(@RequestParam int quarter,
                                           @RequestParam(required = false) String secretarySignature,
                                           @RequestParam(required = false) String pastorSignature,
                                           Authentication auth) {
        AppUser user = getCurrentUser(auth);
        if (!canEditReports(user)) {
            return "redirect:/laporan-setiausaha?quarter=" + quarter + "&readonly=true";
        }

        QuarterlyReportMeta meta = metaRepo.findByYearAndQuarter(2027, quarter).orElseGet(() -> {
            QuarterlyReportMeta m = new QuarterlyReportMeta();
            m.setYear(2027);
            m.setQuarter(quarter);
            return m;
        });

        if (secretarySignature != null && !secretarySignature.isBlank()) {
            meta.setSecretarySignature(secretarySignature);
        }
        if (pastorSignature != null && !pastorSignature.isBlank()) {
            meta.setPastorSignature(pastorSignature);
        }
        metaRepo.save(meta);

        return "redirect:/laporan-setiausaha?quarter=" + quarter + "&saved=true";
    }

    @PostMapping("/laporan-setiausaha/reset")
    public String resetLaporanSetiausaha(@RequestParam int quarter, Authentication auth) {
        AppUser user = getCurrentUser(auth);
        if (!canEditReports(user)) {
            return "redirect:/laporan-setiausaha?quarter=" + quarter + "&readonly=true";
        }

        List<MembershipMovement> movs = movementRepo.findByYearAndQuarter(2027, quarter);
        movementRepo.deleteAll(movs);

        metaRepo.findByYearAndQuarter(2027, quarter).ifPresent(meta -> {
            meta.setAnggotaBerbakti(0);
            meta.setAnggotaTidakAktif(0);
            meta.setJumlahKeluarga(0);
            meta.setSecretarySignature(null);
            meta.setPastorSignature(null);
            metaRepo.save(meta);
        });

        return "redirect:/laporan-setiausaha?quarter=" + quarter + "&reset=true";
    }

    // ==================== 4B. BORANG A (REVISED 2026) SS & PP ====================
    @GetMapping("/borang-a")
    public String borangA(@RequestParam(defaultValue = "1") int quarter,
                          Authentication auth, Model model) {
        if (quarter < 1 || quarter > 4) quarter = 1;
        AppUser user = getCurrentUser(auth);

        List<SabbathClass> classes = classRepo.findAll();
        List<Member> activeMembers = memberRepo.findAll().stream()
                .filter(m -> "ACTIVE".equalsIgnoreCase(m.getStatus()))
                .toList();

        int[] muridCounts = new int[10];
        for (Member m : activeMembers) {
            String cname = m.getSabbathClass() != null ? m.getSabbathClass().getName().toLowerCase() : "";
            Integer age = m.getAge();
            if (cname.contains("alkitab")) {
                muridCounts[9]++;
            } else if (age != null) {
                if (age <= 0) muridCounts[0]++;
                else if (age <= 3) muridCounts[1]++;
                else if (age <= 6) muridCounts[2]++;
                else if (age <= 9) muridCounts[3]++;
                else if (age <= 12) muridCounts[4]++;
                else if (age <= 14) muridCounts[5]++;
                else if (age <= 18) muridCounts[6]++;
                else if (age <= 35) muridCounts[7]++;
                else muridCounts[8]++;
            } else {
                if (cname.contains("buai")) muridCounts[1]++;
                else if (cname.contains("tadika")) muridCounts[2]++;
                else if (cname.contains("kanak")) muridCounts[3]++;
                else if (cname.contains("remaja")) muridCounts[5]++;
                else if (cname.contains("orang muda")) muridCounts[7]++;
                else muridCounts[8]++;
            }
        }

        List<AttendanceRecord> qAtt = attendanceRepo.findByYearAndQuarter(2027, quarter);
        long totalHadir = qAtt.stream().filter(a -> "H".equals(a.getStatus())).count();
        long activeSabbaths = qAtt.stream()
                .filter(a -> a.getStatus() != null && !a.getStatus().isBlank())
                .map(AttendanceRecord::getSabbathNum)
                .distinct()
                .count();
        double purataKehadiran = activeSabbaths > 0 ? (double) totalHadir / activeSabbaths : 0.0;

        int[] pmTotals = new int[7];
        int[] ksnTotals = new int[3];
        for (WeeklyClassStat st : statRepo.findByYearAndQuarter(2027, quarter)) {
            pmTotals[0] += st.getPmDilatih();
            pmTotals[1] += st.getPmPenginjilan();
            pmTotals[2] += st.getPmSeminar();
            pmTotals[3] += st.getPmPelajaranAlkitab();
            pmTotals[4] += st.getPmBaptisan();
            pmTotals[5] += st.getPmRisalah();
            pmTotals[6] += st.getPmMasyarakat();

            ksnTotals[0] += st.getKsnPendaftaran();
            ksnTotals[1] += st.getKsnTamatan();
            ksnTotals[2] += st.getKsnBaptisan();
        }

        QuarterlyReportMeta meta = metaRepo.findByYearAndQuarter(2027, quarter).orElse(new QuarterlyReportMeta());
        int[] guruCounts = new int[]{
                meta.getGuru0to12m(), meta.getGuru1to3(), meta.getGuru4to6(), meta.getGuru7to9(),
                meta.getGuru10to12(), meta.getGuru13to14(), meta.getGuru15to18(), meta.getGuru19to35(),
                meta.getGuru36plus(), meta.getGuruAlkitab()
        };
        int totalGuru = Arrays.stream(guruCounts).sum();
        int totalMurid = Arrays.stream(muridCounts).sum();

        model.addAttribute("user", user);
        model.addAttribute("canEdit", canEditReports(user));
        model.addAttribute("quarter", quarter);
        model.addAttribute("classCount", classes.size());
        model.addAttribute("muridCounts", muridCounts);
        model.addAttribute("guruCounts", guruCounts);
        model.addAttribute("totalGuru", totalGuru);
        model.addAttribute("totalMurid", totalMurid);
        model.addAttribute("grandKeanggotaan", totalGuru + totalMurid);
        model.addAttribute("totalActiveMembers", activeMembers.size());
        model.addAttribute("purataKehadiran", String.format("%.1f", purataKehadiran));
        model.addAttribute("pmTotals", pmTotals);
        model.addAttribute("ksnTotals", ksnTotals);
        model.addAttribute("meta", meta);
        return "borang-a";
    }

    @PostMapping("/borang-a/save")
    public String saveBorangA(@RequestParam int quarter,
                              @RequestParam Map<String, String> params,
                              Authentication auth) {
        AppUser user = getCurrentUser(auth);
        if (!canEditReports(user)) {
            return "redirect:/borang-a?quarter=" + quarter + "&readonly=true";
        }

        QuarterlyReportMeta meta = metaRepo.findByYearAndQuarter(2027, quarter).orElseGet(() -> {
            QuarterlyReportMeta m = new QuarterlyReportMeta();
            m.setYear(2027);
            m.setQuarter(quarter);
            return m;
        });

        meta.setBorangAReporter(params.getOrDefault("borangAReporter", ""));
        meta.setBorangAReportDate(params.getOrDefault("borangAReportDate", ""));

        meta.setGuru0to12m(parseIntSafe(params.get("guru_0")));
        meta.setGuru1to3(parseIntSafe(params.get("guru_1")));
        meta.setGuru4to6(parseIntSafe(params.get("guru_2")));
        meta.setGuru7to9(parseIntSafe(params.get("guru_3")));
        meta.setGuru10to12(parseIntSafe(params.get("guru_4")));
        meta.setGuru13to14(parseIntSafe(params.get("guru_5")));
        meta.setGuru15to18(parseIntSafe(params.get("guru_6")));
        meta.setGuru19to35(parseIntSafe(params.get("guru_7")));
        meta.setGuru36plus(parseIntSafe(params.get("guru_8")));
        meta.setGuruAlkitab(parseIntSafe(params.get("guru_9")));

        meta.setKelompokKecilCount(parseIntSafe(params.get("kelompokKecilCount")));
        meta.setAhliKelompokKecilCount(parseIntSafe(params.get("ahliKelompokKecilCount")));
        meta.setAptaCount(parseIntSafe(params.get("aptaCount")));
        meta.setCssCount(parseIntSafe(params.get("cssCount")));
        meta.setCssDetails(params.getOrDefault("cssDetails", ""));

        metaRepo.save(meta);
        return "redirect:/borang-a?quarter=" + quarter + "&saved=true";
    }

    // ==================== 5. PANEL ADMIN & MASTER RESET ====================
    @GetMapping("/admin")
    public String adminPanel(Authentication auth, Model model) {
        AppUser user = getCurrentUser(auth);
        List<Member> activeMembers = memberRepo.findAll().stream()
                .filter(m -> !"INACTIVE".equalsIgnoreCase(m.getStatus()))
                .toList();

        model.addAttribute("user", user);
        model.addAttribute("classes", classRepo.findAll());
        model.addAttribute("members", activeMembers);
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

    @PostMapping("/admin/move-member")
    public String moveMember(@RequestParam Long memberId,
                             @RequestParam Long targetClassId) {
        Member m = memberRepo.findById(memberId).orElseThrow();
        if (!m.getSabbathClass().getId().equals(targetClassId)) {
            SabbathClass newClass = classRepo.findById(targetClassId).orElseThrow();
            List<Member> targetMembers = memberRepo.findBySabbathClassOrderByListOrderAsc(newClass);
            m.setSabbathClass(newClass);
            m.setListOrder(targetMembers.size() + 1);
            memberRepo.save(m);
        }
        return "redirect:/admin?moved=true";
    }

    @PostMapping("/admin/delete-member")
    public String deleteMember(@RequestParam Long memberId) {
        memberRepo.findById(memberId).ifPresent(m -> {
            m.setStatus("INACTIVE");
            memberRepo.save(m);
        });
        return "redirect:/admin?deleted=true";
    }

    @PostMapping("/admin/reset-password")
    public String resetUserPassword(@RequestParam Long userId, @RequestParam String newPassword) {
        AppUser u = userRepo.findById(userId).orElseThrow();
        u.setPassword(passwordEncoder.encode(newPassword));
        userRepo.save(u);
        return "redirect:/admin?saved=true";
    }

    @PostMapping("/admin/master-reset")
    public String adminMasterReset(@RequestParam String targetSection) {
        switch (targetSection) {
            case "SEKOLAH_SABAT" -> {
                attendanceRepo.deleteAll();
                statRepo.findAll().forEach(st -> {
                    st.setTetamuCount(0);
                    statRepo.save(st);
                });
            }
            case "PELAYANAN_PERIBADI" -> {
                statRepo.findAll().forEach(st -> {
                    st.setPmDilatih(0);
                    st.setPmPenginjilan(0);
                    st.setPmSeminar(0);
                    st.setPmPelajaranAlkitab(0);
                    st.setPmBaptisan(0);
                    st.setPmRisalah(0);
                    st.setPmMasyarakat(0);
                    st.setKsnPendaftaran(0);
                    st.setKsnTamatan(0);
                    st.setKsnBaptisan(0);
                    statRepo.save(st);
                });
            }
            case "LAPORAN_PASTOR" -> {
                perbaktianRepo.deleteAll();
                metaRepo.findAll().forEach(m -> {
                    m.setPastorRemarks("");
                    metaRepo.save(m);
                });
            }
            case "LAPORAN_SETIAUSAHA" -> {
                movementRepo.deleteAll();
                metaRepo.findAll().forEach(m -> {
                    m.setAnggotaBerbakti(0);
                    m.setAnggotaTidakAktif(0);
                    m.setJumlahKeluarga(0);
                    m.setSecretarySignature(null);
                    m.setPastorSignature(null);
                    metaRepo.save(m);
                });
            }
            case "ALL_DATA" -> {
                attendanceRepo.deleteAll();
                statRepo.deleteAll();
                perbaktianRepo.deleteAll();
                movementRepo.deleteAll();
                metaRepo.deleteAll();
            }
        }
        return "redirect:/admin?masterReset=" + targetSection;
    }

    // ==================== 6. TUKAR KATA LALUAN & EXCEL ====================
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
    @PostMapping("/api/attendance/quick-mark")
    @ResponseBody
    public ResponseEntity<Void> quickMark(@RequestParam Long classId,
                                          @RequestParam Long memberId,
                                          @RequestParam int quarter,
                                          @RequestParam int sabbathNum,
                                          @RequestParam String status,
                                          Authentication auth) {
        AppUser user = getCurrentUser(auth);
        if (!canEditClass(user, classId)) {
            return ResponseEntity.status(403).build();
        }

        AttendanceRecord rec = attendanceRepo
                .findByMemberIdAndYearAndQuarterAndSabbathNum(memberId, 2027, quarter, sabbathNum)
                .orElseGet(() -> {
                    AttendanceRecord r = new AttendanceRecord();
                    r.setMember(memberRepo.getReferenceById(memberId));
                    r.setYear(2027);
                    r.setQuarter(quarter);
                    r.setSabbathNum(sabbathNum);
                    return r;
                });

        rec.setStatus(status);
        attendanceRepo.save(rec);
        return ResponseEntity.ok().build();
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
