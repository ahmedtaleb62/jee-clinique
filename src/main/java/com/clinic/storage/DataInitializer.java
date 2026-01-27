package com.clinic.storage;

import com.clinic.model.*;
import com.clinic.util.PasswordUtil;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * Listener pour initialiser les données au démarrage de l'application
 */
@WebListener
public class DataInitializer implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("=== Initialisation de l'application Clinic Management ===");

        DataStorage storage = DataStorage.getInstance();

        // ✅ حماية من التكرار: إذا سبق وتهيّأت البيانات لا نعيد إنشاءها
        if (storage.existsUsername("admin")) {
            System.out.println("✓ Données déjà initialisées (admin موجود) -> skip");
            System.out.println("=== Initialisation terminée ===");
            return;
        }

        // 1. Créer l'administrateur par défaut
        createDefaultAdmin(storage);

        // 2. Créer des spécialités
        createSpecialties(storage);

        // 3. Créer des salles de consultation
        createConsultationRooms(storage);

        // 4. Créer quelques médecins de test
        createTestDoctors(storage);

        // 5. Créer un réceptionniste de test
        createTestReceptionist(storage);

        System.out.println("=== Initialisation terminée avec succès ===");
    }

    private void createDefaultAdmin(DataStorage storage) {
        Administrator admin = new Administrator(
                "admin",
                PasswordUtil.hashPassword("admin"), // ✅ نفس الشرط admin/admin
                "Super",
                "Administrateur",
                "admin@clinic.com",
                "+222 12345678"
        );

        storage.addUser(admin);
        System.out.println("✓ Administrateur créé: admin/admin");
    }

    private void createSpecialties(DataStorage storage) {
        Specialty[] specialties = {
                new Specialty("Cardiologie", "Spécialiste du cœur et système cardiovasculaire", 5000.0),
                new Specialty("Pédiatrie", "Médecine des enfants et adolescents", 3500.0),
                new Specialty("Dermatologie", "Traitement des maladies de la peau", 4000.0),
                new Specialty("Médecine Générale", "Consultations générales", 2500.0),
                new Specialty("Gynécologie", "Santé de la femme", 4500.0),
                new Specialty("Ophtalmologie", "Soins des yeux", 3800.0),
                new Specialty("ORL", "Oreilles, nez et gorge", 3700.0),
                new Specialty("Dentisterie", "Soins dentaires", 3000.0)
        };

        for (Specialty specialty : specialties) {
            storage.addSpecialty(specialty);
        }
        System.out.println("✓ " + specialties.length + " spécialités créées");
    }

    private void createConsultationRooms(DataStorage storage) {
        String[] specialtyNames = {"Cardiologie", "Pédiatrie", "Dermatologie", "Médecine Générale"};

        int roomCounter = 1;
        for (String specialtyName : specialtyNames) {
            Specialty specialty = findSpecialtyByName(storage, specialtyName);
            if (specialty != null) {
                ConsultationRoom room = new ConsultationRoom("Salle " + roomCounter++, specialty.getId());
                storage.addConsultationRoom(room);
            }
        }

        // Salles polyvalentes
        for (int i = 0; i < 2; i++) {
            ConsultationRoom room = new ConsultationRoom("Salle " + roomCounter++, null);
            storage.addConsultationRoom(room);
        }

        System.out.println("✓ " + (roomCounter - 1) + " salles de consultation créées");
    }

    private void createTestDoctors(DataStorage storage) {
        Specialty cardio = findSpecialtyByName(storage, "Cardiologie");
        Specialty pediatrie = findSpecialtyByName(storage, "Pédiatrie");
        Specialty dermato = findSpecialtyByName(storage, "Dermatologie");

        if (cardio != null) {
            Doctor dr1 = new Doctor(
                    "dr.mohamed",
                    PasswordUtil.hashPassword("doctor123"),
                    "Mohamed",
                    "Ould Ahmed",
                    "mohamed@clinic.com",
                    "+222 22334455",
                    cardio.getId(),
                    "CARD-2024-001"
            );
            addDoctorAvailability(dr1);
            storage.addUser(dr1);
        }

        if (pediatrie != null) {
            Doctor dr2 = new Doctor(
                    "dr.fatima",
                    PasswordUtil.hashPassword("doctor123"),
                    "Fatima",
                    "Mint Sidi",
                    "fatima@clinic.com",
                    "+222 22334466",
                    pediatrie.getId(),
                    "PED-2024-002"
            );
            addDoctorAvailability(dr2);
            storage.addUser(dr2);
        }

        if (dermato != null) {
            Doctor dr3 = new Doctor(
                    "dr.ahmed",
                    PasswordUtil.hashPassword("doctor123"),
                    "Ahmed",
                    "Ould Salem",
                    "ahmed@clinic.com",
                    "+222 22334477",
                    dermato.getId(),
                    "DERM-2024-003"
            );
            addDoctorAvailability(dr3);
            storage.addUser(dr3);
        }

        System.out.println("✓ 3 médecins de test créés (username: dr.mohamed, dr.fatima, dr.ahmed / password: doctor123)");
    }

    private void addDoctorAvailability(Doctor doctor) {
        for (DayOfWeek day : new DayOfWeek[]{
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY}) {
            doctor.addAvailability(day, LocalTime.of(8, 0), LocalTime.of(12, 0));
            doctor.addAvailability(day, LocalTime.of(14, 0), LocalTime.of(18, 0));
        }
        doctor.addAvailability(DayOfWeek.SATURDAY, LocalTime.of(9, 0), LocalTime.of(13, 0));
    }

    private void createTestReceptionist(DataStorage storage) {
        Receptionist receptionist = new Receptionist(
                "reception",
                PasswordUtil.hashPassword("reception123"),
                "Aïcha",
                "Mint Mohamed",
                "reception@clinic.com",
                "+222 22334488",
                "REC-001"
        );
        storage.addUser(receptionist);
        System.out.println("✓ Réceptionniste créée (username: reception / password: reception123)");
    }

    private Specialty findSpecialtyByName(DataStorage storage, String name) {
        return storage.getAllSpecialties().stream()
                .filter(s -> s.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("=== Application Clinic Management arrêtée ===");
    }
}
