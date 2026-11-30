package com.hms.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hms.dto.FormData;
import com.hms.entity.Admission;
import com.hms.entity.Bed;
import com.hms.entity.Bill;
import com.hms.entity.Doctors;
import com.hms.entity.LabReport;
import com.hms.entity.LabTest;
import com.hms.entity.Medicine;
import com.hms.entity.Patients;
import com.hms.entity.Prescription;
import com.hms.entity.User;
import com.hms.exception.NotFoundException;
import com.hms.repository.AdmissionRepository;
import com.hms.repository.BedRepository;
import com.hms.repository.BillRepository;
import com.hms.repository.DoctorsRepository;
import com.hms.repository.LabReportRepository;
import com.hms.repository.LabTestRepository;
import com.hms.repository.MedicineRepository;
import com.hms.repository.PatientsRepository;
import com.hms.repository.PrescriptionRepository;
import com.hms.repository.TestRepository;
import com.hms.repository.TrigrRepository;
import com.hms.repository.UserRepository;

@Service
public class HospitalService {
    private final TestRepository test;
    private final UserRepository users;
    private final PatientsRepository patients;
    private final DoctorsRepository doctors;
    private final TrigrRepository logs;
    private final BedRepository beds;
    private final AdmissionRepository admissions;
    private final MedicineRepository medicines;
    private final PrescriptionRepository prescriptions;
    private final LabTestRepository labTests;
    private final LabReportRepository labReports;
    private final BillRepository bills;
    public HospitalService(TestRepository test, UserRepository users, PatientsRepository patients,
            DoctorsRepository doctors, TrigrRepository logs, BedRepository beds, AdmissionRepository admissions,
            MedicineRepository medicines, PrescriptionRepository prescriptions, LabTestRepository labTests,
            LabReportRepository labReports, BillRepository bills) {
        this.test=test; this.users=users; this.patients=patients; this.doctors=doctors; this.logs=logs;
        this.beds=beds; this.admissions=admissions; this.medicines=medicines; this.prescriptions=prescriptions;
        this.labTests=labTests; this.labReports=labReports; this.bills=bills;
    }
    public TestRepository test() { return test; }
    public UserRepository users() { return users; }
    public PatientsRepository patients() { return patients; }
    public DoctorsRepository doctors() { return doctors; }
    public TrigrRepository logs() { return logs; }
    public BedRepository beds() { return beds; }
    public AdmissionRepository admissions() { return admissions; }
    public MedicineRepository medicines() { return medicines; }
    public PrescriptionRepository prescriptions() { return prescriptions; }
    public LabTestRepository labTests() { return labTests; }
    public LabReportRepository labReports() { return labReports; }
    public BillRepository bills() { return bills; }
    public Optional<User> authenticate(String email, String password) {
        // Deliberately preserve the original equality check, including existing hash-string behavior.
        return users.findFirstByEmail(email).filter(user -> Objects.equals(user.getPassword(), password));
    }
    @Transactional public User signup(FormData f) {
        User user = new User();
        user.setUsername(f.text("username")); user.setUsertype(f.text("usertype"));
        user.setEmail(f.text("email")); user.setPassword(f.text("password"));
        return users.saveAndFlush(user);
    }
    @Transactional public void addDoctor(FormData f) {
        Doctors doctor = new Doctors();
        doctor.setEmail(f.text("email")); doctor.setDoctorname(f.text("doctorname")); doctor.setDept(f.text("dept"));
        doctors.saveAndFlush(doctor);
    }
    @Transactional public Patients addPatient(FormData f) {
        Patients patient = new Patients(); fillPatient(patient, f);
        return patients.saveAndFlush(patient);
    }
    @Transactional public void editPatient(String id, FormData f) {
        Patients patient = patient(id);
        fillPatient(patient, f); patients.saveAndFlush(patient);
    }
    public Patients patient(String id) {
        try { return patients.findById(Integer.valueOf(id)).orElse(null); }
        catch (NumberFormatException e) { return null; }
    }
    private void fillPatient(Patients p, FormData f) {
        p.setEmail(f.text("email")); p.setName(f.text("name")); p.setGender(f.text("gender")); p.setSlot(f.text("slot"));
        p.setDisease(f.text("disease")); p.setTime(LocalTime.parse(f.text("time"))); p.setDate(f.date("date"));
        p.setDept(f.text("dept")); p.setNumber(f.text("number"));
    }
@Transactional
public void deletePatient(String id) {
    Patients patient = patient(id);
    Objects.requireNonNull(patient, "Patient not found");

    patients.delete(patient);
    patients.flush();
}
    @Transactional public void addBed(FormData f) {
        Bed b = new Bed(); b.setWard_name(f.text("ward_name")); b.setRoom_no(f.text("room_no")); b.setBed_type(f.text("bed_type"));
        b.setIs_occupied(false); beds.saveAndFlush(b);
    }
    @Transactional public void addAdmission(FormData f) {
        Admission a = new Admission();
        a.setPatient_id(f.integer("patient_id")); a.setBed_id(f.integer("bed_id"));
        a.setAdmit_date(f.date("admit_date")); a.setDischarge_date(f.optionalDate("discharge_date"));
        beds.findById(a.getBed_id()).ifPresent(b -> b.setIs_occupied(true));
        admissions.saveAndFlush(a);
    }
    @Transactional public void discharge(int id) {
        Admission a = admissions.findById(id).orElseThrow(NotFoundException::new);
        a.setDischarge_date(LocalDate.now());
        beds.findById(a.getBed_id()).ifPresent(b -> b.setIs_occupied(false));
        admissions.flush();
    }
    @Transactional public void addMedicine(FormData f) {
        Medicine m = new Medicine(); m.setName(f.text("name")); m.setCategory(f.text("category"));
        m.setQuantity(f.integer("quantity")); m.setUnit_price(f.decimal("unit_price")); m.setReorder_level(f.integer("reorder_level"));
        medicines.saveAndFlush(m);
    }
    @Transactional public int addPrescriptions(FormData f) {
        int patientId=f.integer("patient_id"), doctorId=f.integer("doctor_id");
        List<String> ids=f.list("med_id[]"), dosages=f.list("dosage[]"), durations=f.list("duration[]");
        int saved=0;
        for (int i=0; i<Math.min(ids.size(), Math.min(dosages.size(), durations.size())); i++) {
            if (ids.get(i).isEmpty()) continue;
            Prescription p = new Prescription(); p.setPatient_id(patientId); p.setDoctor_id(doctorId);
            p.setMed_id(Integer.parseInt(ids.get(i))); p.setDosage(dosages.get(i).strip()); p.setDuration(durations.get(i).strip());
            prescriptions.save(p); saved++;
        }
        prescriptions.flush(); return saved;
    }
    @Transactional public void addLabTest(FormData f) {
        LabTest t = new LabTest(); t.setTest_name(f.text("test_name")); t.setNormal_range(f.text("normal_range")); t.setPrice(f.decimal("price"));
        labTests.saveAndFlush(t);
    }
    @Transactional public void addLabReport(FormData f) {
        LabReport r = new LabReport(); r.setPatient_id(f.integer("patient_id")); r.setTest_id(f.integer("test_id"));
        r.setResult(f.text("result")); r.setReport_date(f.date("report_date")); labReports.saveAndFlush(r);
    }
    @Transactional public Bill addBill(FormData f) {
        Bill b = new Bill(); b.setPatient_id(f.integer("patient_id")); b.setConsult_fee(f.charge("consult_fee"));
        b.setBed_charge(f.charge("bed_charge")); b.setMed_charge(f.charge("med_charge")); b.setLab_charge(f.charge("lab_charge"));
        return bills.saveAndFlush(b);
    }
    public Bill bill(int id) { return bills.findById(id).orElseThrow(NotFoundException::new); }
}
