package com.grade.controller;

import com.grade.entity.SysConfig;
import com.grade.service.AdminBaseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 管理员端：班级/课程/学期基础数据维护
 */
@Controller
@RequestMapping("/admin")
public class AdminBaseDataController {

    private final AdminBaseService service;

    public AdminBaseDataController(AdminBaseService service) {
        this.service = service;
    }

    // ---------- 班级 ----------
    @GetMapping("/class/list")
    public String classList(Model model) {
        model.addAttribute("classes", service.listClasses());
        return "admin/classList";
    }

    @PostMapping("/class/add")
    public String classAdd(@RequestParam String className,
                           @RequestParam(required = false) String grade,
                           @RequestParam(required = false) String major) {
        service.addClass(className, grade, major);
        return "redirect:/admin/class/list";
    }

    @PostMapping("/class/edit")
    public String classEdit(@RequestParam Integer id,
                            @RequestParam String className,
                            @RequestParam(required = false) String grade,
                            @RequestParam(required = false) String major) {
        service.updateClass(id, className, grade, major);
        return "redirect:/admin/class/list";
    }

    @GetMapping("/class/delete")
    public String classDelete(@RequestParam Integer id) {
        service.deleteClass(id);
        return "redirect:/admin/class/list";
    }

    // ---------- 课程 ----------
    @GetMapping("/course/list")
    public String courseList(Model model) {
        model.addAttribute("courses", service.listCourses());
        return "admin/courseList";
    }

    @PostMapping("/course/add")
    public String courseAdd(@RequestParam String courseName,
                            @RequestParam(required = false) Double credit) {
        service.addCourse(courseName, credit);
        return "redirect:/admin/course/list";
    }

    @PostMapping("/course/edit")
    public String courseEdit(@RequestParam Integer id,
                             @RequestParam String courseName,
                             @RequestParam(required = false) Double credit) {
        service.updateCourse(id, courseName, credit);
        return "redirect:/admin/course/list";
    }

    @GetMapping("/course/delete")
    public String courseDelete(@RequestParam Integer id) {
        service.deleteCourse(id);
        return "redirect:/admin/course/list";
    }

    // ---------- 学期 ----------
    @GetMapping("/term/list")
    public String termList(Model model) {
        model.addAttribute("terms", service.listTerms());
        return "admin/termList";
    }

    @PostMapping("/term/add")
    public String termAdd(@RequestParam String termName,
                          @RequestParam(required = false) String startYear,
                          @RequestParam(required = false) Integer semester) {
        service.addTerm(termName, startYear, semester);
        return "redirect:/admin/term/list";
    }

    @PostMapping("/term/edit")
    public String termEdit(@RequestParam Integer id,
                           @RequestParam String termName,
                           @RequestParam(required = false) String startYear,
                           @RequestParam(required = false) Integer semester) {
        service.updateTerm(id, termName, startYear, semester);
        return "redirect:/admin/term/list";
    }

    @GetMapping("/term/delete")
    public String termDelete(@RequestParam Integer id) {
        service.deleteTerm(id);
        return "redirect:/admin/term/list";
    }

    // ---------- 成绩参数（权重折算 / 及格线） ----------
    @GetMapping("/param/list")
    public String paramList(Model model) {
        Map<String, String> cfg = new LinkedHashMap<>();
        for (SysConfig c : service.listParams()) {
            cfg.put(c.getConfigKey(), c.getConfigValue());
        }
        model.addAttribute("params", service.listParams());
        model.addAttribute("usualWeight", cfg.containsKey("usual_weight") ? cfg.get("usual_weight") : "0.3");
        model.addAttribute("midWeight", cfg.containsKey("mid_weight") ? cfg.get("mid_weight") : "0.3");
        model.addAttribute("finalWeight", cfg.containsKey("final_weight") ? cfg.get("final_weight") : "0.4");
        model.addAttribute("passLine", cfg.containsKey("pass_line") ? cfg.get("pass_line") : "60");
        return "admin/paramList";
    }

    @PostMapping("/param/save")
    public String paramSave(@RequestParam double usualWeight,
                            @RequestParam double midWeight,
                            @RequestParam double finalWeight,
                            @RequestParam double passLine,
                            RedirectAttributes ra) {
        String err = service.saveParams(usualWeight, midWeight, finalWeight, passLine);
        if (err != null) {
            ra.addFlashAttribute("msgErr", err);
        } else {
            ra.addFlashAttribute("msgOk", "参数已保存，并按新规则重算了全部已有成绩的总评、及格与排名");
        }
        return "redirect:/admin/param/list";
    }
}
