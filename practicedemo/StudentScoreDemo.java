import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;

/**
 * 学生成绩管理系统（控制台版）
 *
 * 练习目标（对应学习路线 W2 ~ W4）：
 *   1. 基础语法：变量、流程控制、方法拆分、Scanner 交互
 *   2. 面向对象：类与对象、封装（private + getter/setter）、构造方法
 *   3. 集合与函数式：ArrayList、泛型、Lambda、Stream API、Comparator
 *   4. 异常处理：输入校验、try-catch
 *
 * 运行方式（在文件所在目录执行）：
 *   javac StudentScoreDemo.java
 *   java  StudentScoreDemo
 */
public class StudentScoreDemo {

    /* ==================== 1. 实体类：学生（封装） ==================== */

    /** 静态内部类：把「学生」的数据和行为封装在一起 */
    static class Student {
        // private 字段：外部不能直接改，只能通过方法访问，这就是「封装」
        private String id;
        private String name;
        private double chinese;
        private double math;
        private double english;

        public Student(String id, String name, double chinese, double math, double english) {
            this.id = id;
            this.name = name;
            this.chinese = chinese;
            this.math = math;
            this.english = english;
        }

        // Getter / Setter
        public String getId() { return id; }
        public String getName() { return name; }
        public double getChinese() { return chinese; }
        public double getMath() { return math; }
        public double getEnglish() { return english; }
        public void setName(String name) { this.name = name; }
        public void setChinese(double chinese) { this.chinese = chinese; }
        public void setMath(double math) { this.math = math; }
        public void setEnglish(double english) { this.english = english; }

        // 派生行为：总分、平均分（由字段计算得来，不单独存，避免数据不一致）
        public double total() { return chinese + math + english; }
        public double average() { return total() / 3.0; }

        /** 是否有一科不及格 */
        public boolean hasFailedSubject() {
            return chinese < 60 || math < 60 || english < 60;
        }

        /** 打印一行学生信息 */
        public void printRow() {
            System.out.printf("%-10s %-10s %6.1f %6.1f %6.1f %8.1f %8.1f%n",
                    id, name, chinese, math, english, total(), average());
        }
    }

    /* ==================== 2. 全局状态与工具 ==================== */

    private static final Scanner sc = new Scanner(System.in);
    // ArrayList：动态数组，泛型 <Student> 限定只能装 Student 对象
    private static final List<Student> students = new ArrayList<>();

    public static void main(String[] args) {
        seedData(); // 预置两条示例数据，方便一运行就能体验全部功能

        while (true) {
            printMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1": addStudent(); break;
                case "2": listAll(); break;
                case "3": findStudent(); break;
                case "4": sortByTotal(); break;
                case "5": statistics(); break;
                case "6": listFailed(); break;
                case "7": deleteStudent(); break;
                case "0":
                    System.out.println("已退出，再见！");
                    return;
                default:
                    System.out.println("无效选择，请输入 0 ~ 7 之间的数字。");
            }
        }
    }

    /** 预置示例数据 */
    private static void seedData() {
        students.add(new Student("S001", "张三", 88, 92, 79));
        students.add(new Student("S002", "李四", 59, 75, 84));
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("====== 学生成绩管理系统 ======");
        System.out.println(" 1. 添加学生");
        System.out.println(" 2. 查看全部学生");
        System.out.println(" 3. 按学号查询");
        System.out.println(" 4. 按总分排序查看（降序）");
        System.out.println(" 5. 成绩统计");
        System.out.println(" 6. 查看不及格名单");
        System.out.println(" 7. 删除学生");
        System.out.println(" 0. 退出");
        System.out.print("请选择功能：");
    }

    /* ==================== 3. 各功能实现 ==================== */

    /** 1. 添加学生 */
    private static void addStudent() {
        System.out.print("请输入学号：");
        String id = sc.nextLine().trim();
        if (id.isEmpty()) {
            System.out.println("学号不能为空。");
            return;
        }
        if (findById(id).isPresent()) {
            System.out.println("该学号已存在，不能重复添加。");
            return;
        }
        System.out.print("请输入姓名：");
        String name = sc.nextLine().trim();
        double chinese = readScore("语文");
        double math = readScore("数学");
        double english = readScore("英语");

        students.add(new Student(id, name, chinese, math, english));
        System.out.println("添加成功！");
    }

    /** 2. 查看全部学生 */
    private static void listAll() {
        printTableHeader();
        if (students.isEmpty()) {
            System.out.println("（暂无学生数据）");
            return;
        }
        for (Student s : students) { // 增强 for 循环遍历集合
            s.printRow();
        }
    }

    /** 3. 按学号查询：Optional 优雅处理「可能找不到」的情况 */
    private static void findStudent() {
        System.out.print("请输入要查询的学号：");
        String id = sc.nextLine().trim();
        Optional<Student> result = findById(id);
        if (result.isPresent()) {
            printTableHeader();
            result.get().printRow();
        } else {
            System.out.println("未找到学号为 " + id + " 的学生。");
        }
    }

    /** 4. 按总分降序排序：Stream + Lambda + Comparator */
    private static void sortByTotal() {
        if (students.isEmpty()) {
            System.out.println("（暂无学生数据）");
            return;
        }
        List<Student> sorted = students.stream()
                .sorted(Comparator.comparingDouble(Student::total).reversed())
                .collect(Collectors.toList());

        printTableHeader();
        sorted.forEach(Student::printRow); // 方法引用，等价于 s -> s.printRow()
    }

    /** 5. 成绩统计：Stream 的数值统计 */
    private static void statistics() {
        if (students.isEmpty()) {
            System.out.println("（暂无学生数据）");
            return;
        }
        double avgTotal = students.stream()
                .mapToDouble(Student::total)
                .average()
                .orElse(0.0);
        double maxTotal = students.stream()
                .mapToDouble(Student::total)
                .max()
                .orElse(0.0);
        long passCount = students.stream()
                .filter(s -> !s.hasFailedSubject()) // Lambda 过滤：全部及格的人数
                .count();

        System.out.println("---------- 成绩统计 ----------");
        System.out.printf("学生人数：%d%n", students.size());
        System.out.printf("总分平均分：%.2f%n", avgTotal);
        System.out.printf("最高总分：%.1f%n", maxTotal);
        System.out.printf("全科及格人数：%d（及格率 %.1f%%）%n",
                passCount, passCount * 100.0 / students.size());
    }

    /** 6. 查看不及格名单：Stream 过滤 + 打印 */
    private static void listFailed() {
        List<Student> failed = students.stream()
                .filter(Student::hasFailedSubject)
                .collect(Collectors.toList());
        if (failed.isEmpty()) {
            System.out.println("没有不及格的学生，不错！");
            return;
        }
        System.out.println("---------- 不及格名单 ----------");
        printTableHeader();
        failed.forEach(Student::printRow);
    }

    /** 7. 删除学生：removeIf + Lambda */
    private static void deleteStudent() {
        System.out.print("请输入要删除的学号：");
        String id = sc.nextLine().trim();
        boolean removed = students.removeIf(s -> s.getId().equals(id));
        System.out.println(removed ? "删除成功！" : "未找到该学号，删除失败。");
    }

    /* ==================== 4. 辅助方法 ==================== */

    /** 按学号查找，返回 Optional 而不是 null，更安全 */
    private static Optional<Student> findById(String id) {
        return students.stream()
                .filter(s -> s.getId().equals(id))
                .findFirst();
    }

    /** 读取成绩并校验范围（异常处理练习） */
    private static double readScore(String subject) {
        while (true) {
            System.out.print("请输入" + subject + "成绩（0~100）：");
            try {
                double score = Double.parseDouble(sc.nextLine().trim());
                if (score >= 0 && score <= 100) {
                    return score;
                }
                System.out.println("成绩需在 0~100 之间，请重新输入。");
            } catch (NumberFormatException e) {
                System.out.println("输入不是有效数字，请重新输入。");
            }
        }
    }

    private static void printTableHeader() {
        System.out.println("------------------------------------------------------------");
        System.out.printf("%-10s %-10s %6s %6s %6s %8s %8s%n",
                "学号", "姓名", "语文", "数学", "英语", "总分", "平均分");
        System.out.println("------------------------------------------------------------");
    }
}
