package com.grade.service;

import com.grade.entity.ClassInfo;
import com.grade.entity.Course;
import com.grade.entity.SysConfig;
import com.grade.entity.Term;
import com.grade.mapper.ClassInfoMapper;
import com.grade.mapper.CourseMapper;
import com.grade.mapper.SysConfigMapper;
import com.grade.mapper.TermMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 管理员基础数据维护（班级/课程/学期 + 成绩参数）
 */
@Service
public class AdminBaseService {

    private final ClassInfoMapper classInfoMapper;
    private final CourseMapper courseMapper;
    private final TermMapper termMapper;
    private final SysConfigMapper sysConfigMapper;
    private final StatsService statsService;

    public AdminBaseService(ClassInfoMapper classInfoMapper, CourseMapper courseMapper,
                            TermMapper termMapper, SysConfigMapper sysConfigMapper,
                            StatsService statsService) {
        this.classInfoMapper = classInfoMapper;
        this.courseMapper = courseMapper;
        this.termMapper = termMapper;
        this.sysConfigMapper = sysConfigMapper;
        this.statsService = statsService;
    }

    // ---------- 成绩参数 ----------
    public List<SysConfig> listParams() {
        return sysConfigMapper.selectAll();
    }

    public SysConfig getParam(String key) {
        return sysConfigMapper.selectByKey(key);
    }

    /**
     * 保存成绩参数（三项权重 + 及格线），并重算所有已有成绩。
     * 返回 null 表示成功；返回字符串表示错误原因（用于页面提示）。
     */
    public String saveParams(double usual, double mid, double fin, double passLine) {
        if (usual < 0 || mid < 0 || fin < 0) return "权重不能为负数";
        double sum = usual + mid + fin;
        if (Math.abs(sum - 1.0) > 0.001) {
            return "三项权重之和必须等于 1（当前为 " + round(sum) + "）";
        }
        if (passLine < 0 || passLine > 100) return "及格线必须在 0 ~ 100 之间";

        updateParam("usual_weight", String.valueOf(usual), "平时成绩权重（F8 权重折算）");
        updateParam("mid_weight", String.valueOf(mid), "期中成绩权重（F8 权重折算）");
        updateParam("final_weight", String.valueOf(fin), "期末成绩权重（F8 权重折算）");
        updateParam("pass_line", String.valueOf(passLine), "及格分数线");

        // 参数变化后，按新规则重算全部成绩的总评、及格标记与排名
        statsService.refreshAll();
        return null;
    }

    private void updateParam(String key, String value, String remark) {
        SysConfig c = sysConfigMapper.selectByKey(key);
        if (c == null) {
            SysConfig nc = new SysConfig();
            nc.setConfigKey(key);
            nc.setConfigValue(value);
            nc.setRemark(remark);
            sysConfigMapper.insert(nc);
        } else {
            c.setConfigValue(value);
            sysConfigMapper.update(c);
        }
    }

    private double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    // ---------- 班级 ----------
    public List<ClassInfo> listClasses() {
        return classInfoMapper.selectAll();
    }

    public void addClass(String className, String grade, String major) {
        ClassInfo c = new ClassInfo();
        c.setClassName(className);
        c.setGrade(grade);
        c.setMajor(major);
        classInfoMapper.insert(c);
    }

    public void updateClass(Integer id, String className, String grade, String major) {
        ClassInfo c = classInfoMapper.selectById(id);
        if (c == null) return;
        c.setClassName(className);
        c.setGrade(grade);
        c.setMajor(major);
        classInfoMapper.update(c);
    }

    public void deleteClass(Integer id) {
        classInfoMapper.deleteById(id);
    }

    // ---------- 课程 ----------
    public List<Course> listCourses() {
        return courseMapper.selectAll();
    }

    public void addCourse(String courseName, Double credit) {
        Course c = new Course();
        c.setCourseName(courseName);
        c.setCredit(credit);
        courseMapper.insert(c);
    }

    public void updateCourse(Integer id, String courseName, Double credit) {
        Course c = courseMapper.selectById(id);
        if (c == null) return;
        c.setCourseName(courseName);
        c.setCredit(credit);
        courseMapper.update(c);
    }

    public void deleteCourse(Integer id) {
        courseMapper.deleteById(id);
    }

    // ---------- 学期 ----------
    public List<Term> listTerms() {
        return termMapper.selectAll();
    }

    public void addTerm(String termName, String startYear, Integer semester) {
        Term t = new Term();
        t.setTermName(termName);
        t.setStartYear(startYear);
        t.setSemester(semester);
        termMapper.insert(t);
    }

    public void updateTerm(Integer id, String termName, String startYear, Integer semester) {
        Term t = termMapper.selectById(id);
        if (t == null) return;
        t.setTermName(termName);
        t.setStartYear(startYear);
        t.setSemester(semester);
        termMapper.update(t);
    }

    public void deleteTerm(Integer id) {
        termMapper.deleteById(id);
    }
}
