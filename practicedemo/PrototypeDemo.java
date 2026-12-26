/**
 * ============================================================================
 * 05. 原型模式 (Prototype Pattern) —— 创建型模式
 * ============================================================================
 * 【定义】用原型实例指定创建对象的种类，并通过拷贝这些原型创建新的对象。
 * 【适用场景】对象创建成本高（如数据库查询、复杂计算）、
 *             需要大量相似对象、需要保存对象快照、Spring 的 Bean 作用域 prototype。
 * 【角色】
 *   - Prototype：声明 clone() 接口（Java 中常用 Cloneable 标记接口）
 *   - ConcretePrototype：实现拷贝逻辑（浅拷贝 / 深拷贝）
 *   - Client：通过拷贝原型获得新对象
 * 【优点】绕过繁琐构造过程，性能通常优于 new；可动态增加/删除原型。
 * 【缺点】深拷贝实现复杂（引用链多时容易遗漏）；每个类都必须配备克隆方法。
 * 【练习要点】
 *   1. 浅拷贝只复制引用，深拷贝要递归复制引用对象
 *   2. Object.clone() 是浅拷贝；也可用序列化或拷贝构造器实现深拷贝
 * ============================================================================
 */
public class PrototypeDemo {

    /** 引用类型成员：用于演示浅拷贝与深拷贝的差异 */
    static class Tag {
        String name;
        Tag(String name) { this.name = name; }
        @Override public String toString() { return name; }
    }

    /** ConcretePrototype：浅拷贝版本 —— 只复制了 Tag 的引用 */
    static class ShallowResume implements Cloneable {
        String name;
        Tag tag;

        ShallowResume(String name, Tag tag) {
            this.name = name;
            this.tag = tag;
        }

        @Override
        protected ShallowResume clone() throws CloneNotSupportedException {
            return (ShallowResume) super.clone(); // 默认浅拷贝
        }

        @Override public String toString() {
            return "Resume{name='" + name + "', tag=" + tag + "}";
        }
    }

    /** ConcretePrototype：深拷贝版本 —— 连同引用对象一起复制 */
    static class DeepResume implements Cloneable {
        String name;
        Tag tag;

        DeepResume(String name, Tag tag) {
            this.name = name;
            this.tag = tag;
        }

        @Override
        protected DeepResume clone() throws CloneNotSupportedException {
            DeepResume copy = (DeepResume) super.clone();
            // 关键：对可变的引用字段单独克隆，切断与原对象的共享
            copy.tag = new Tag(this.tag.name);
            return copy;
        }

        @Override public String toString() {
            return "Resume{name='" + name + "', tag=" + tag + "}";
        }
    }

    /** 原型注册表：按 key 缓存原型，客户端按需取模板再克隆 */
    static class PrototypeRegistry {
        private final java.util.Map<String, DeepResume> templates = new java.util.HashMap<>();

        public void register(String key, DeepResume prototype) {
            templates.put(key, prototype);
        }

        public DeepResume create(String key, String name) throws CloneNotSupportedException {
            DeepResume prototype = templates.get(key);
            if (prototype == null) throw new IllegalArgumentException("未知模板：" + key);
            DeepResume copy = prototype.clone();
            copy.name = name; // 克隆后只改个性化字段
            return copy;
        }
    }

    public static void main(String[] args) throws CloneNotSupportedException {
        System.out.println("=== 浅拷贝：修改副本的引用字段会影响原对象 ===");
        ShallowResume s1 = new ShallowResume("张三", new Tag("Java"));
        ShallowResume s2 = s1.clone();
        s2.tag.name = "Go";
        System.out.println("原对象：" + s1 + "，副本：" + s2);
        System.out.println("是否共享同一个 Tag：" + (s1.tag == s2.tag));

        System.out.println("\n=== 深拷贝：引用对象独立，互不影响 ===");
        DeepResume d1 = new DeepResume("李四", new Tag("Java"));
        DeepResume d2 = d1.clone();
        d2.tag.name = "Go";
        System.out.println("原对象：" + d1 + "，副本：" + d2);
        System.out.println("是否共享同一个 Tag：" + (d1.tag == d2.tag));

        System.out.println("\n=== 原型注册表：批量生成简历 ===");
        PrototypeRegistry registry = new PrototypeRegistry();
        registry.register("backend", new DeepResume("模板", new Tag("后端开发")));
        System.out.println(registry.create("backend", "王五"));
        System.out.println(registry.create("backend", "赵六"));
    }
}
