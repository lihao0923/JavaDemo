/**
 * ============================================================================
 * 22. 模板方法模式 (Template Method Pattern) —— 行为型模式
 * ============================================================================
 * 【定义】定义一个操作中的算法骨架，而将一些步骤延迟到子类中；
 *         使得子类可以不改变算法结构，即可重定义该算法的某些特定步骤。
 * 【适用场景】Servlet 的 doGet/doPost、Spring JdbcTemplate、
 *             Junit 测试生命周期（setUp/test/tearDown）、冲泡饮品流程。
 * 【角色】
 *   - AbstractClass：定义 final 模板方法 + 抽象步骤 + 钩子方法
 *   - ConcreteClass：实现抽象步骤，可选覆写钩子方法
 * 【关键设计】
 *   - 模板方法用 final 修饰，防止子类篡改算法骨架
 *   - 钩子方法（Hook）提供默认空实现，子类按需扩展，影响流程分支
 * 【优点】复用公共流程；体现「好莱坞原则：别调用我，我来调用你」（控制反转）。
 * 【缺点】每个不同实现都要新增子类；骨架变更会影响所有子类。
 * ============================================================================
 */
public class TemplateMethodDemo {

    /** AbstractClass：饮料制作流程的抽象模板 */
    abstract static class BeverageTemplate {
        /** 模板方法：固定算法骨架，final 防止子类改变步骤顺序 */
        public final void prepare() {
            boilWater();
            brew();
            if (needsCondiments()) { // 钩子方法控制是否执行某步骤
                addCondiments();
            }
            pourInCup();
            extraHook();            // 空钩子，子类可选覆写
            System.out.println("===== 制作完成 =====\n");
        }

        // 公共步骤：所有饮料都一样，直接复用
        private void boilWater() {
            System.out.println("1. 把水煮沸");
        }
        private void pourInCup() {
            System.out.println("4. 倒入杯中");
        }

        // 抽象步骤：由子类各自实现
        protected abstract void brew();
        protected abstract void addCondiments();

        // 钩子方法 1：默认需要加调料，子类可覆写改变流程
        protected boolean needsCondiments() { return true; }

        // 钩子方法 2：默认什么都不做
        protected void extraHook() {}
    }

    /** ConcreteClass A：咖啡 */
    static class Coffee extends BeverageTemplate {
        @Override protected void brew() {
            System.out.println("2. 用沸水冲泡咖啡粉");
        }
        @Override protected void addCondiments() {
            System.out.println("3. 加糖和牛奶");
        }
        @Override protected void extraHook() {
            System.out.println("5. 附赠一块方糖");
        }
    }

    /** ConcreteClass B：茶（覆写钩子，不加调料） */
    static class Tea extends BeverageTemplate {
        @Override protected void brew() {
            System.out.println("2. 用沸水浸泡茶叶");
        }
        @Override protected void addCondiments() {
            System.out.println("3. 加柠檬片"); // 因 needsCondiments 返回 false，本步不会执行
        }
        @Override protected boolean needsCondiments() {
            return false; // 喝清茶，跳过加调料步骤
        }
    }

    public static void main(String[] args) {
        System.out.println("=== 制作咖啡 ===");
        new Coffee().prepare();

        System.out.println("=== 制作清茶 ===");
        new Tea().prepare();
    }
}
