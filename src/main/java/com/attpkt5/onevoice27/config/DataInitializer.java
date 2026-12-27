package com.attpkt5.onevoice27.config;

import com.attpkt5.onevoice27.model.*;
import com.attpkt5.onevoice27.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class DataInitializer implements CommandLineRunner {

    private final SabbathClassRepository classRepo;
    private final MemberRepository memberRepo;
    private final AppUserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(SabbathClassRepository classRepo, MemberRepository memberRepo,
                           AppUserRepository userRepo, PasswordEncoder passwordEncoder) {
        this.classRepo = classRepo;
        this.memberRepo = memberRepo;
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (classRepo.count() > 0) return;

        Map<String, List<String>> roster = new LinkedHashMap<>();

        roster.put("Kelas Dewasa 1", List.of(
                "Elder Alfred", "Pn. Lenny", "Elder Robert", "Elder Solumin Bongkoron",
                "Elder Lenim", "Pn. Jamaris", "En. Jahya", "Elder Henry Maugki",
                "En. Sinting Suntara", "En. Ronald", "Pn. Flora Dandoy", "En. Jipson",
                "Jenifer Jipson", "WestMinster Jipson", "Pn. Justinah Ginsos", "En. Edelberto",
                "Pn. Evelyn", "En. Geoffry Giatim", "Zico Jumatler", "Debra Sinting",
                "Eric Mcd", "Tiffany Kelly", "En. Santiago", "Pn. Elsie",
                "En. Lowell", "Pn. Marinah Ayim", "Pedro Lowell", "Pn. Rozie",
                "Andrew", "Roman Edley", "Dexter", "Calvin",
                "Genn Raynn", "Carollaince R.", "En. Dausil"
        ));

        roster.put("Kelas Dewasa 2", List.of(
                "Elder Timothy", "Elder Stanlee", "Elder Yakim", "Pn. Sariah",
                "Elder Lostim", "Pn. Satia", "En. Jalin", "Pn. Candida",
                "Pn. Somia", "Pn. Suien", "En. Jainol", "Moilin", "Pn. Angela"
        ));

        roster.put("Kelas Cornerstone", List.of(
                "Welldy Irvin Andy", "Dpahne Jane Andy", "Geogiana Geoffrey"
        ));

        roster.put("Kelas Powerpoint", List.of(
                "Dexwell Diego Timothy", "Carla Angel Timothy", "Abel Nathaniel Erick",
                "Rohlan", "Kyra", "Ronald JR [VJ]"
        ));

        roster.put("Kelas Pra Remaja", List.of());

        roster.put("Kelas Kanak-Kanak", List.of(
                "Geonathan Meo Geoffrey", "Avie Letizia Erick", "Venny Erick",
                "Yvaine Josephine Robert", "Owel", "Anna",
                "Eva E.Elvon", "Amoureyza Darlene Bernerd", "Aryana"
        ));

        roster.put("Kelas Bayi", List.of(
                "Gavriella Marcella Geofrrey", "Leo Erick", "Amee Bernerd",
                "Ella Erick Roy", "Adriek Elvon", "Dudun"
        ));

        roster.put("Kelas Alkitab", List.of());

        String[] teacherUsernames = {
                "guru.dewasa1", "guru.dewasa2", "guru.cornerstone", "guru.powerpoint",
                "guru.praremaja", "guru.kanak", "guru.bayi", "guru.alkitab"
        };

        int idx = 0;
        for (Map.Entry<String, List<String>> entry : roster.entrySet()) {
            String className = entry.getKey();
            SabbathClass sc = classRepo.save(new SabbathClass(className));

            List<String> members = entry.getValue();
            for (int mIdx = 0; mIdx < members.size(); mIdx++) {
                Member m = new Member();
                m.setFullName(members.get(mIdx));
                m.setListOrder(mIdx + 1);
                m.setStatus("ACTIVE");
                m.setSabbathClass(sc);
                memberRepo.save(m);
            }

            AppUser teacher = new AppUser();
            teacher.setUsername(teacherUsernames[idx]);
            teacher.setPassword(passwordEncoder.encode("password123"));
            teacher.setRole("GURU_KELAS");
            teacher.setSabbathClass(sc);
            userRepo.save(teacher);
            idx++;
        }

        AppUser admin = new AppUser();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("password123"));
        admin.setRole("ADMIN");
        userRepo.save(admin);

        AppUser setiausaha = new AppUser();
        setiausaha.setUsername("setiausaha");
        setiausaha.setPassword(passwordEncoder.encode("password123"));
        setiausaha.setRole("SETIAUSAHA");
        userRepo.save(setiausaha);
    }
}
