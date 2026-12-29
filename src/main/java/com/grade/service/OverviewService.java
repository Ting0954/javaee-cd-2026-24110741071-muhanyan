package com.grade.service;

import com.grade.entity.ClassInfo;
import com.grade.entity.Course;
import com.grade.entity.Score;
import com.grade.entity.Student;
import com.grade.entity.SysConfig;
import com.grade.entity.TeacherCourse;
import com.grade.entity.Term;
import com.grade.mapper.ClassInfoMapper;
import com.grade.mapper.CourseMapper;
import com.grade.mapper.ScoreMapper;
import com.grade.mapper.StudentMapper;
import com.grade.mapper.SysConfigMapper;
import com.grade.mapper.TeacherCourseMapper;
import com.grade.mapper.TermMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 首页概览数据：把「教师今日概览 / 需关注学生」「学生成绩概况」「管理员数据统计」
 * 这些需要跨表汇总的只读数据集中到一个服务里，避免控制器里堆业务逻辑。
 */
@Service
public class OverviewService {

    private final ScoreMapper scoreMapper;
    private final StudentMapper studentMapper;
    private final CourseMapper courseMapper;
    private final ClassInfoMapper classInfoMapper;
    private final TermMapper termMapper;
    private final TeacherCourseMapper teacherCourseMapper;
    private final SysConfigMapper sysConfigMapper;

    public OverviewService(ScoreMapper scoreMapper, StudentMapper studentMapper,
                           CourseMapper courseMapper, ClassInfoMapper classInfoMapper,
                           TermMapper termMapper, TeacherCourseMapper teacherCourseMapper,
                           SysConfigMapper sysConfigMapper) {
        this.scoreMapper = scoreMapper;
        this.studentMapper = studentMapper;
        this.courseMapper = courseMapper;
        this.classInfoMapper = classInfoMapper;
        this.termMapper = termMapper;
        this.teacherCourseMapper = teacherCourseMapper;
        this.sysConfigMapper = sysConfigMapper;
    }

    private double passLine() {
        SysConfig c = sysConfigMapper.selectByKey("pass_line");
        if (c == null || c.getConfigValue() == null) return 60;
        try {
            return Double.parseDouble(c.getConfigValue());
        } catch (Exception e) {
            return 60;
        }
    }

    private String fmt(LocalDateTime t) {
        if (t == null) return null;
        return t.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    /**
     * 教师首页概览。
     * 返回键：courseCount 任教课程数、classCount 任教班级数、studentCount 学生数、
     *        failCount 不及格记录数、recordCount 已录成绩条数、lastUpdate 最近录入时间、
     *        focusList 需关注学生（不及格 + 临界）、courses 课程名列表、classes 班级名列表
     */
    public Map<String, Object> teacherOverview(Integer teacherId) {
        Map<String, Object> m = new LinkedHashMap<>();

        List<TeacherCourse> tcs = teacherCourseMapper.selectByTeacherId(teacherId);
        Set<Integer> myCourseIds = new HashSet<>();
        Set<Integer> myClassIds = new HashSet<>();
        for (TeacherCourse tc : tcs) {
            myCourseIds.add(tc.getCourseId());
            myClassIds.add(tc.getClassId());
        }

        List<String> courseNames = new ArrayList<>();
        for (Integer cid : myCourseIds) {
            Course c = courseMapper.selectById(cid);
            if (c != null) courseNames.add(c.getCourseName());
        }
        List<String> classNames = new ArrayList<>();
        for (Integer cid : myClassIds) {
            ClassInfo ci = classInfoMapper.selectById(cid);
            if (ci != null) classNames.add(ci.getClassName());
        }

        // 我教的班级里的学生（按学号去重）
        Set<Integer> studentIds = new HashSet<>();
        for (Integer cid : myClassIds) {
            for (Student st : studentMapper.selectByClassId(cid)) {
                studentIds.add(st.getId());
            }
        }

        double pl = passLine();
        List<Map<String, Object>> focusList = new ArrayList<>();
        List<Score> scores = scoreMapper.selectAll();
        int failCount = 0;
        int recordCount = 0;
        LocalDateTime last = null;

        for (Score s : scores) {
            if (!myCourseIds.contains(s.getCourseId()) || !myClassIds.contains(s.getClassId())) continue;
            if (s.getTotalScore() == null) continue;
            recordCount++;
            if (s.getIsPass() != null && s.getIsPass() == 0) failCount++;

            LocalDateTime t = s.getUpdatedAt() != null ? s.getUpdatedAt() : s.getCreatedAt();
            if (t != null && (last == null || t.isAfter(last))) last = t;

            boolean fail = s.getIsPass() != null && s.getIsPass() == 0;
            boolean near = s.getTotalScore() >= pl && s.getTotalScore() < pl + 5;
            if (fail || near) {
                Student st = studentMapper.selectById(s.getStudentId());
                Course c = courseMapper.selectById(s.getCourseId());
                ClassInfo ci = classInfoMapper.selectById(s.getClassId());
                Map<String, Object> it = new LinkedHashMap<>();
                it.put("name", st != null ? st.getName() : "");
                it.put("studentNo", st != null ? st.getStudentNo() : "");
                it.put("courseName", c != null ? c.getCourseName() : "");
                it.put("className", ci != null ? ci.getClassName() : "");
                it.put("totalScore", s.getTotalScore());
                it.put("level", fail ? "不及格" : "临界");
                focusList.add(it);
            }
        }

        // 不及格排在前面，其次按分数升序
        focusList.sort(new Comparator<Map<String, Object>>() {
            @Override
            public int compare(Map<String, Object> a, Map<String, Object> b) {
                int la = "不及格".equals(a.get("level")) ? 0 : 1;
                int lb = "不及格".equals(b.get("level")) ? 0 : 1;
                if (la != lb) return la - lb;
                return Double.compare(((Number) a.get("totalScore")).doubleValue(),
                        ((Number) b.get("totalScore")).doubleValue());
            }
        });

        m.put("courseCount", myCourseIds.size());
        m.put("classCount", myClassIds.size());
        m.put("studentCount", studentIds.size());
        m.put("failCount", failCount);
        m.put("recordCount", recordCount);
        m.put("lastUpdate", fmt(last));
        m.put("focusList", focusList);
        m.put("courseNames", courseNames);
        m.put("classNames", classNames);
        return m;
    }

    /**
     * 学生成绩概况：课程数、有总评的课程数、平均总评、最高、最低、
     * 及格数、不及格数、最好排名、班级名称
     */
    public Map<String, Object> studentOverview(Integer studentId) {
        Map<String, Object> m = new LinkedHashMap<>();
        List<Score> scores = scoreMapper.selectByStudentId(studentId);

        int total = 0;
        double sum = 0;
        Double max = null, min = null;
        int passCount = 0, failCount = 0;
        Integer bestRank = null;

        for (Score s : scores) {
            Double t = s.getTotalScore();
            if (t == null) continue;
            total++;
            sum += t;
            if (max == null || t > max) max = t;
            if (min == null || t < min) min = t;
            if (s.getIsPass() != null && s.getIsPass() == 1) passCount++;
            if (s.getIsPass() != null && s.getIsPass() == 0) failCount++;
            if (s.getRankInClass() != null && (bestRank == null || s.getRankInClass() < bestRank)) {
                bestRank = s.getRankInClass();
            }
        }

        Student st = studentMapper.selectById(studentId);
        String className = "";
        if (st != null && st.getClassId() != null) {
            ClassInfo ci = classInfoMapper.selectById(st.getClassId());
            if (ci != null) className = ci.getClassName();
        }

        m.put("courseCount", scores.size());
        m.put("gradedCount", total);
        m.put("avg", total > 0 ? Math.round(sum / total * 10.0) / 10.0 : null);
        m.put("max", max);
        m.put("min", min);
        m.put("passCount", passCount);
        m.put("failCount", failCount);
        m.put("bestRank", bestRank);
        m.put("className", className);
        m.put("studentNo", st != null ? st.getStudentNo() : "");
        m.put("passLine", passLine());
        return m;
    }

    /** 管理员首页：基础数据统计 */
    public Map<String, Object> adminOverview() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("classCount", classInfoMapper.selectAll().size());
        m.put("courseCount", courseMapper.selectAll().size());
        m.put("termCount", termMapper.selectAll().size());
        m.put("studentCount", studentMapper.selectAll().size());
        m.put("scoreCount", scoreMapper.selectAll().size());
        m.put("passLine", passLine());
        return m;
    }
}
