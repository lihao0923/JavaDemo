/**
 * ============================================================================
 * 09. 装饰器模式 (Decorator Pattern) —— 结构型模式
 * ============================================================================
 * 【定义】动态地给一个对象增加一些额外职责，
 *         就扩展功能而言，比生成子类更为灵活。
 * 【适用场景】咖啡加料、IO 流包装（BufferedInputStream 包装 FileInputStream）、
 *             给请求动态叠加日志/缓存/重试、MyBatis 的 Decorator 缓存。
 * 【角色】
 *   - Component：抽象组件，定义被装饰对象的接口
 *   - ConcreteComponent：具体组件（被装饰的原始对象）
 *   - Decorator：抽象装饰器，持有 Component 引用（组合而非继承）
 *   - ConcreteDecorator：具体装饰器，在调用前后附加新行为
 * 【优点】比继承更灵活（可任意组合、运行时动态增减）；符合开闭原则。
 * 【缺点】会产生较多小类；多层包装后调试和排查问题稍困难。
 * 【练习要点】对比继承：若用继承实现「咖啡 × 4 种配料」需要大量子类，而装饰器只需 4 个装饰类。
 * ============================================================================
 */
public class DecoratorDemo {

    /** Component：饮料抽象 */
    interface Beverage {
        String description();
        double cost();
    }

    /** ConcreteComponent：基础饮料 —— 美式咖啡 */
    static class Americano implements Beverage {
        public String description() { return "美式咖啡"; }
        public double cost() { return 18.0; }
    }

    /** ConcreteComponent：基础饮料 —— 拿铁 */
    static class Latte implements Beverage {
        public String description() { return "拿铁"; }
        public double cost() { return 24.0; }
    }

    /** Decorator：抽象装饰器 —— 持有被装饰对象，默认原样委派 */
    abstract static class CondimentDecorator implements Beverage {
        protected final Beverage beverage;

        protected CondimentDecorator(Beverage beverage) {
            this.beverage = beverage;
        }

        @Override
        public String description() {
            return beverage.description();
        }

        @Override
        public double cost() {
            return beverage.cost();
        }
    }

    /** ConcreteDecorator A：加浓缩 */
    static class ExtraShot extends CondimentDecorator {
        ExtraShot(Beverage beverage) { super(beverage); }
        @Override public String description() { return super.description() + " + 浓缩"; }
        @Override public double cost() { return super.cost() + 6.0; }
    }

    /** ConcreteDecorator B：加燕麦奶 */
    static class OatMilk extends CondimentDecorator {
        OatMilk(Beverage beverage) { super(beverage); }
        @Override public String description() { return super.description() + " + 燕麦奶"; }
        @Override public double cost() { return super.cost() + 4.0; }
    }

    /** ConcreteDecorator C：加糖 */
    static class Sugar extends CondimentDecorator {
        Sugar(Beverage beverage) { super(beverage); }
        @Override public String description() { return super.description() + " + 糖"; }
        @Override public double cost() { return super.cost() + 1.0; }
    }

    public static void main(String[] args) {
        // 一层层包裹，装饰顺序可任意组合
        Beverage order1 = new Americano();
        System.out.println(order1.description() + "：¥" + order1.cost());

        Beverage order2 = new Sugar(new OatMilk(new ExtraShot(new Latte())));
        System.out.println(order2.description() + "：¥" + order2.cost());

        // 运行时动态叠加：给 order2 再加一份浓缩
        Beverage order3 = new ExtraShot(order2);
        System.out.println(order3.description() + "：¥" + order3.cost());
    }
}
