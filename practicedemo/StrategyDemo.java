/**
 * ============================================================================
 * 21. 策略模式 (Strategy Pattern) —— 行为型模式
 * ============================================================================
 * 【定义】定义一组算法，将每个算法都封装起来，并且使它们之间可以互换。
 * 【适用场景】支付方式选择、促销折扣计算、排序算法切换、
 *             Java Comparator、Spring Resource 访问策略。
 * 【角色】
 *   - Strategy：策略接口
 *   - ConcreteStrategy：具体策略实现
 *   - Context：上下文，持有策略引用，对外提供统一执行入口
 * 【优点】消除大量 if-else；符合开闭原则（新增策略无需改上下文）；算法可复用。
 * 【缺点】客户端必须了解各策略的区别才能选对；策略类数量增加。
 * 【现代 Java 写法】若策略接口是函数式接口，可以直接传入 Lambda 表达式，
 *                   省去大量策略类（见 main 中的 sort 示例）。
 * ============================================================================
 */
public class StrategyDemo {

    /** Strategy：折扣策略 */
    interface DiscountStrategy {
        double discount(double originalPrice);
    }

    /** ConcreteStrategy A：无折扣 */
    static class NoDiscount implements DiscountStrategy {
        @Override public double discount(double price) { return price; }
    }

    /** ConcreteStrategy B：满 200 减 30 */
    static class FullReduction implements DiscountStrategy {
        @Override public double discount(double price) {
            return price >= 200 ? price - 30 : price;
        }
    }

    /** ConcreteStrategy C：会员 8 折 */
    static class VipDiscount implements DiscountStrategy {
        @Override public double discount(double price) { return price * 0.8; }
    }

    /** Context：购物车，把具体折扣算法委托给策略对象 */
    static class ShoppingCart {
        private DiscountStrategy strategy;

        public ShoppingCart(DiscountStrategy strategy) {
            this.strategy = strategy;
        }

        /** 运行时可随时切换策略 */
        public void setStrategy(DiscountStrategy strategy) {
            this.strategy = strategy;
        }

        public double checkout(double total) {
            return strategy.discount(total);
        }
    }

    /** 函数式策略接口：用于演示 Lambda 简化策略类 */
    @FunctionalInterface
    interface Sorter {
        void sort(Integer[] array);
    }

    public static void main(String[] args) {
        double price = 300.0;
        ShoppingCart cart = new ShoppingCart(new NoDiscount());
        System.out.println("无折扣：¥" + cart.checkout(price));

        cart.setStrategy(new FullReduction());
        System.out.println("满减：¥" + cart.checkout(price));

        cart.setStrategy(new VipDiscount());
        System.out.println("会员 8 折：¥" + cart.checkout(price));

        System.out.println("\n=== 函数式接口 + Lambda 实现策略 ===");
        Integer[] data = {5, 2, 8, 1};
        Sorter ascending = arr -> java.util.Arrays.sort(arr);
        Sorter descending = arr -> java.util.Arrays.sort(arr, (a, b) -> b - a);

        ascending.sort(data);
        System.out.println("升序：" + java.util.Arrays.toString(data));
        descending.sort(data);
        System.out.println("降序：" + java.util.Arrays.toString(data));
    }
}
