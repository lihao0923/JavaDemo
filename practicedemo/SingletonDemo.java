/**
 * ============================================================================
 * 01. 单例模式 (Singleton Pattern) —— 创建型模式
 * ============================================================================
 * 【定义】保证一个类在整个应用中只有一个实例，并提供一个全局访问点。
 * 【适用场景】配置管理器、线程池、日志对象、数据库连接池、Windows 任务管理器等。
 * 【角色】
 *   - Singleton：私有构造方法 + 静态实例 + 全局访问方法
 * 【优点】节省内存、避免重复创建开销、提供统一访问入口。
 * 【缺点】违背单一职责（既管业务又管生命周期）；不利于扩展与单元测试；
 *         反射/反序列化可能破坏单例（枚举实现可天然防御）。
 * 【练习要点】
 *   1. 对比 5 种写法的线程安全性与懒加载特性
 *   2. 理解 volatile 在双重检查锁中禁止指令重排序的作用
 *   3. 思考为什么《Effective Java》推荐枚举单例
 * ============================================================================
 */
public class SingletonDemo {

    /** 1) 饿汉式：类加载时就创建实例，天然线程安全，但不能懒加载 */
    static class EagerSingleton {
        private static final EagerSingleton INSTANCE = new EagerSingleton();

        // 私有构造：禁止外部 new
        private EagerSingleton() {}

        public static EagerSingleton getInstance() {
            return INSTANCE;
        }
    }

    /** 2) 懒汉式（方法同步）：第一次调用才创建，但每次获取都要加锁，性能低 */
    static class LazySyncSingleton {
        private static LazySyncSingleton instance;

        private LazySyncSingleton() {}

        public static synchronized LazySyncSingleton getInstance() {
            if (instance == null) {
                instance = new LazySyncSingleton();
            }
            return instance;
        }
    }

    /** 3) 双重检查锁 (DCL)：兼顾懒加载与性能，是面试高频考点 */
    static class DoubleCheckSingleton {
        // volatile 关键：禁止 new 对象的指令重排序，避免其他线程拿到"半初始化"对象
        private static volatile DoubleCheckSingleton instance;

        private DoubleCheckSingleton() {}

        public static DoubleCheckSingleton getInstance() {
            if (instance == null) {                       // 第一次检查：避免已创建后还加锁
                synchronized (DoubleCheckSingleton.class) {
                    if (instance == null) {               // 第二次检查：防止并发下重复创建
                        instance = new DoubleCheckSingleton();
                    }
                }
            }
            return instance;
        }
    }

    /** 4) 静态内部类：利用 JVM 类加载机制保证线程安全，且实现懒加载（推荐） */
    static class InnerClassSingleton {
        private InnerClassSingleton() {}

        // 只有调用 getInstance() 时才会加载 Holder 类并初始化 INSTANCE
        private static class Holder {
            private static final InnerClassSingleton INSTANCE = new InnerClassSingleton();
        }

        public static InnerClassSingleton getInstance() {
            return Holder.INSTANCE;
        }
    }

    /** 5) 枚举单例：最简洁、线程安全、天然防反射和反序列化破坏（最推荐） */
    enum EnumSingleton {
        INSTANCE;

        public void doSomething() {
            System.out.println("枚举单例执行业务方法");
        }
    }

    /** 演示：单例类的实际用途 —— 全局配置中心 */
    static class AppConfig {
        private static final AppConfig INSTANCE = new AppConfig();
        private String theme = "light";

        private AppConfig() {}

        public static AppConfig getInstance() {
            return INSTANCE;
        }

        public String getTheme() { return theme; }
        public void setTheme(String theme) { this.theme = theme; }
    }

    public static void main(String[] args) {
        System.out.println("=== 1. 饿汉式 ===");
        System.out.println(EagerSingleton.getInstance() == EagerSingleton.getInstance());

        System.out.println("=== 2. 懒汉式（同步）===");
        System.out.println(LazySyncSingleton.getInstance() == LazySyncSingleton.getInstance());

        System.out.println("=== 3. 双重检查锁 ===");
        System.out.println(DoubleCheckSingleton.getInstance() == DoubleCheckSingleton.getInstance());

        System.out.println("=== 4. 静态内部类 ===");
        System.out.println(InnerClassSingleton.getInstance() == InnerClassSingleton.getInstance());

        System.out.println("=== 5. 枚举单例 ===");
        EnumSingleton.INSTANCE.doSomething();
        System.out.println(EnumSingleton.INSTANCE == EnumSingleton.INSTANCE);

        System.out.println("=== 实战：全局配置共享状态 ===");
        AppConfig config1 = AppConfig.getInstance();
        AppConfig config2 = AppConfig.getInstance();
        config1.setTheme("dark");
        System.out.println("config1 的主题：" + config1.getTheme()
                + "，config2 看到的主题：" + config2.getTheme());
    }
}
