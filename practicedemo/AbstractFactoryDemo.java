/**
 * ============================================================================
 * 03. 抽象工厂模式 (Abstract Factory Pattern) —— 创建型模式
 * ============================================================================
 * 【定义】提供一个创建一系列相关或相互依赖对象的接口，
 *         而无需指定它们具体的类。
 * 【适用场景】UI 主题切换（一套主题包含按钮/输入框/菜单）、
 *             跨数据库产品族（Connection + Statement）、跨操作系统组件。
 * 【角色】
 *   - AbstractFactory：声明创建一整族产品的方法
 *   - ConcreteFactory：实现具体产品族的创建
 *   - AbstractProduct：每一类产品（如按钮、输入框）的接口
 *   - ConcreteProduct：具体产品族中的具体产品
 *   - Client：只使用抽象工厂和抽象产品
 * 【优点】保证同一产品族的一致性；切换产品族只需换一个工厂；符合开闭原则（加产品族容易）。
 * 【缺点】新增「产品等级结构」（如新增菜单类）需要修改所有工厂接口，较麻烦。
 * 【练习要点】
 *   1. 区分「产品族」（现代风: 按钮+输入框）与「产品等级」（按钮这个类目）
 *   2. 对比工厂方法：工厂方法针对一个产品等级，抽象工厂针对一整族产品
 * ============================================================================
 */
public class AbstractFactoryDemo {

    /* ---------------- 产品等级 1：按钮 ---------------- */
    interface Button {
        void render();
    }
    static class ModernButton implements Button {
        public void render() { System.out.println("渲染【现代风】圆角按钮"); }
    }
    static class ClassicButton implements Button {
        public void render() { System.out.println("渲染【复古风】立体按钮"); }
    }

    /* ---------------- 产品等级 2：输入框 ---------------- */
    interface InputField {
        void render();
    }
    static class ModernInputField implements InputField {
        public void render() { System.out.println("渲染【现代风】扁平输入框"); }
    }
    static class ClassicInputField implements InputField {
        public void render() { System.out.println("渲染【复古风】浮雕输入框"); }
    }

    /** AbstractFactory：一次创建同一主题的一整套组件 */
    interface UIFactory {
        Button createButton();
        InputField createInputField();
    }

    /** ConcreteFactory A：现代风格工厂 */
    static class ModernUIFactory implements UIFactory {
        public Button createButton() { return new ModernButton(); }
        public InputField createInputField() { return new ModernInputField(); }
    }

    /** ConcreteFactory B：复古风格工厂 */
    static class ClassicUIFactory implements UIFactory {
        public Button createButton() { return new ClassicButton(); }
        public InputField createInputField() { return new ClassicInputField(); }
    }

    /** Client：客户端只面对抽象接口，不感知具体主题类 */
    static class PageRenderer {
        private final Button button;
        private final InputField inputField;

        public PageRenderer(UIFactory factory) {
            // 由同一个工厂产出，天然保证风格一致
            this.button = factory.createButton();
            this.inputField = factory.createInputField();
        }

        public void render() {
            System.out.println("--- 渲染页面 ---");
            button.render();
            inputField.render();
        }
    }

    public static void main(String[] args) {
        UIFactory factory = new ModernUIFactory();
        new PageRenderer(factory).render();

        // 一行代码整体切换主题，按钮和输入框同步变化
        factory = new ClassicUIFactory();
        new PageRenderer(factory).render();
    }
}
