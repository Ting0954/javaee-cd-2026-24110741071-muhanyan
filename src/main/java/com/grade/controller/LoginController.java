package com.grade.controller;

import com.grade.entity.Student;
import com.grade.entity.SysUser;
import com.grade.mapper.StudentMapper;
import com.grade.service.OverviewService;
import com.grade.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpSession;

/**
 * 登录/登出/首页
 */
@Controller
public class LoginController {

    private final UserService userService;
    private final OverviewService overviewService;
    private final StudentMapper studentMapper;

    public LoginController(UserService userService, OverviewService overviewService,
                           StudentMapper studentMapper) {
        this.userService = userService;
        this.overviewService = overviewService;
        this.studentMapper = studentMapper;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          HttpSession session,
                          Model model) {
        SysUser user = userService.login(username, password);
        if (user == null) {
            model.addAttribute("error", "用户名或密码错误");
            return "login";
        }
        session.setAttribute("loginUser", user);
        return "redirect:/home";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    /** 按角色进入对应首页，并准备首页概览数据 */
    @GetMapping("/home")
    public String home(HttpSession session, Model model) {
        SysUser user = (SysUser) session.getAttribute("loginUser");
        if (user == null) {
            return "redirect:/login";
        }
        String role = user.getRole();
        if ("teacher".equals(role)) {
            model.addAttribute("ov", overviewService.teacherOverview(user.getId()));
        } else if ("admin".equals(role)) {
            model.addAttribute("ov", overviewService.adminOverview());
        } else if ("student".equals(role)) {
            Student st = studentMapper.selectByUserId(user.getId());
            if (st != null) {
                model.addAttribute("ov", overviewService.studentOverview(st.getId()));
            }
        }
        return "home/" + role;
    }
}
