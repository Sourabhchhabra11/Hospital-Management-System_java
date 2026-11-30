package com.hms.controller;

import com.hms.config.FlaskSession;
import com.hms.dto.FormData;
import com.hms.entity.*;
import com.hms.service.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.Locale;

@Controller
public class HospitalController {
    private final HospitalService service;
    private final BookingMailService mail;
    public HospitalController(HospitalService service, BookingMailService mail) { this.service=service; this.mail=mail; }
    private FlaskSession session(HttpServletRequest r) { return FlaskSession.of(r); }
    private boolean post(HttpServletRequest r) { return r.getMethod().equals("POST"); }
    private String redirect(String path) { return "redirect:"+path; }
    @GetMapping("/") public String index() { return "index"; }

    @RequestMapping(value="/doctors", method={RequestMethod.GET,RequestMethod.POST})
    public String doctors(FormData f, HttpServletRequest r) {
        if (post(r)) { service.addDoctor(f); session(r).flash("Information is Stored", "primary"); }
        return "doctor";
    }
    @RequestMapping(value="/patients", method={RequestMethod.GET,RequestMethod.POST})
    public String patient(FormData f, HttpServletRequest r, Model model) {
        model.addAttribute("doct", service.doctors().findAll());
        if (post(r)) {
            
            if (f.text("number").length()!=10) {
                session(r).flash("Please give 10 digit number", "message"); return "patient";
            }
            service.addPatient(f); // Commit before SMTP, just as in Flask.
            boolean sent=mail.sendBookingEmail(f.text("email"),f.text("name"),f.text("dept"),f.text("date"),
                f.text("time"),f.text("slot"),f.text("disease"),f.text("number"));
            session(r).flash(sent ? "Booking Confirmed! A confirmation email has been sent to you." :
                "Booking Confirmed! (Email could not be sent, check mail config.)", sent ? "info" : "warning");
        }
        return "patient";
    }
    @GetMapping("/bookings") public String bookings(HttpServletRequest r, Model model) {
        User user=session(r).user();
        model.addAttribute("query", "Doctor".equals(user.getUsertype()) ? service.patients().findAll() : service.patients().findByEmail(user.getEmail()));
        return "booking";
    }
    @RequestMapping(value="/edit/{pid}",method={RequestMethod.GET,RequestMethod.POST})
    public String edit(@PathVariable String pid,FormData f,HttpServletRequest r,Model model) {
        if (post(r)) { service.editPatient(pid,f); session(r).flash("Slot is Updated","success"); return redirect("/bookings"); }
        model.addAttribute("posts",service.patient(pid)); return "edit";
    }
    @RequestMapping(value="/delete/{pid}",method={RequestMethod.GET,RequestMethod.POST})
    public String delete(@PathVariable String pid,HttpServletRequest r) {
        service.deletePatient(pid);session(r).flash("Slot Deleted Successful","danger");return redirect("/bookings");
    }
    @RequestMapping(value="/signup",method={RequestMethod.GET,RequestMethod.POST})
    public String signup(FormData f,HttpServletRequest r) {
        if (post(r)) {
            
            if (service.users().findFirstByEmail(f.text("email")).isPresent()) { session(r).flash("Email Already Exist","warning");return "signup"; }
            service.signup(f);session(r).flash("Signup Success Please Login","success");return "login";
        }
        return "signup";
    }
    @RequestMapping(value="/login",method={RequestMethod.GET,RequestMethod.POST})
    public String login(FormData f,HttpServletRequest r) {
        if (post(r)) {
            var user=service.authenticate(f.text("email"),f.text("password"));
            if (user.isPresent()) { session(r).login(user.get());session(r).flash("Login Success","primary");return redirect("/"); }
            session(r).flash("Invalid credentials","danger");
        }
        return "login";
    }
    @GetMapping("/logout") public String logout(HttpServletRequest r) {
        session(r).logout();session(r).flash("Logout Successful","warning");return redirect("/login");
    }
    @GetMapping(value="/test",produces="text/html;charset=UTF-8") @ResponseBody public String test() {
        try { service.test().findAll();return "My database is Connected"; }
        catch (Exception e) { return "My db is not Connected"; }
    }
    @GetMapping("/details") public String details(Model model) { model.addAttribute("posts",service.logs().findAll());return "trigers"; }
    @RequestMapping(value="/search",method={RequestMethod.GET,RequestMethod.POST})
    public String search(FormData f,HttpServletRequest r) {
        if (post(r)) {
            boolean found=service.doctors().findFirstByDoctorname(f.text("search")).isPresent();
            session(r).flash(found ? "Doctor is Available" : "Doctor is Not Available",found ? "info" : "danger");
        }
        return "index";
    }
    @GetMapping("/beds") public String beds(Model m) { m.addAttribute("beds",service.beds().findAll());return "beds"; }
    @RequestMapping(value="/beds/add",method={RequestMethod.GET,RequestMethod.POST})
    public String addBed(FormData f,HttpServletRequest r) {
        if (post(r)) { service.addBed(f);session(r).flash("Bed added successfully","success");return redirect("/beds"); } return "add_bed";
    }
    @GetMapping("/admissions") public String admissions(Model m) {
        m.addAttribute("admissions",service.admissions().findAll());m.addAttribute("today",LocalDate.now());return "admissions";
    }
    @RequestMapping(value="/admissions/add",method={RequestMethod.GET,RequestMethod.POST})
    public String addAdmission(FormData f,HttpServletRequest r,Model m) {
        if (post(r)) { service.addAdmission(f);session(r).flash("Patient admitted successfully","success");return redirect("/admissions"); }
        m.addAttribute("patients",service.patients().findAll());m.addAttribute("beds",service.beds().available());return "add_admission";
    }
    @PostMapping("/admissions/discharge/{admission_id:[0-9]+}") public String discharge(@PathVariable int admission_id,HttpServletRequest r) {
        service.discharge(admission_id);session(r).flash("Patient discharged successfully","info");return redirect("/admissions");
    }
    @GetMapping("/medicines") public String medicines(Model m) { m.addAttribute("medicines",service.medicines().findAll());return "medicines"; }
    @RequestMapping(value="/medicines/add",method={RequestMethod.GET,RequestMethod.POST})
    public String addMedicine(FormData f,HttpServletRequest r) {
        if(post(r)) { service.addMedicine(f);session(r).flash("Medicine added successfully","success");return redirect("/medicines"); } return "add_medicine";
    }
    @GetMapping("/prescriptions") public String prescriptions(Model m) { m.addAttribute("prescriptions",service.prescriptions().ordered());return "prescriptions"; }
    @RequestMapping(value="/prescriptions/add",method={RequestMethod.GET,RequestMethod.POST})
    public String addPrescription(FormData f,HttpServletRequest r,Model m) {
        if (post(r)) {
            
            // The source parses these IDs before checking for a missing medicine list.
            f.integer("patient_id");f.integer("doctor_id");
            if (!f.list("med_id[]").isEmpty()) {
                int saved=service.addPrescriptions(f);
                session(r).flash("Prescription saved — "+saved+" medicine(s) added successfully.","success");return redirect("/prescriptions");
            }
            session(r).flash("Please add at least one medicine.","warning");
        }
        m.addAttribute("patients",service.patients().findAll());m.addAttribute("doctors",service.doctors().findAll());
        m.addAttribute("medicines",service.medicines().findAll());return "add_prescription";
    }
    @GetMapping("/labtests") public String labTests(Model m) { m.addAttribute("tests",service.labTests().findAll());return "lab_tests"; }
    @RequestMapping(value="/labtests/add",method={RequestMethod.GET,RequestMethod.POST})
    public String addLabTest(FormData f,HttpServletRequest r) {
        if(post(r)) { service.addLabTest(f);session(r).flash("Lab test added successfully","success");return redirect("/labtests"); } return "add_lab_test";
    }
    @GetMapping("/labreports") public String labReports(Model m) { m.addAttribute("reports",service.labReports().findAll());return "lab_reports"; }
    @RequestMapping(value="/labreports/add",method={RequestMethod.GET,RequestMethod.POST})
    public String addLabReport(FormData f,HttpServletRequest r,Model m) {
        if(post(r)) { service.addLabReport(f);session(r).flash("Lab report saved successfully","success");return redirect("/labreports"); }
        m.addAttribute("patients",service.patients().findAll());m.addAttribute("tests",service.labTests().findAll());return "add_lab_report";
    }
    @GetMapping("/bills") public String bills(Model m) { m.addAttribute("bills",service.bills().findAll());return "bills"; }
    @RequestMapping(value="/bills/add",method={RequestMethod.GET,RequestMethod.POST})
    public String addBill(FormData f,HttpServletRequest r,Model m) {
        if(post(r)) { Bill bill=service.addBill(f);session(r).flash(String.format(Locale.ROOT,"Bill generated. Total: ₹%.2f",bill.getTotal()),"success");return redirect("/bills"); }
        m.addAttribute("patients",service.patients().findAll());return "add_bill";
    }
    @GetMapping("/bills/view/{bill_id:[0-9]+}") public String viewBill(@PathVariable int bill_id,Model m) {
        m.addAttribute("bill",service.bill(bill_id));return "view_bill";
    }
}
