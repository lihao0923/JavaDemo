/**
 * ============================================================================
 * 02. 工厂方法模式 (Factory Method Pattern) —— 创建型模式
 * ============================================================================
 * 【定义】定义一个用于创建对象的接口，让子类决定实例化哪一个类；
 *         工厂方法使一个类的实例化延迟到其子类。
 * 【适用场景】日志框架（文件/控制台日志）、支付渠道选择、跨数据库驱动等。
 * 【角色】
 *   - Product（抽象产品）：定义产品的公共接口
 *   - ConcreteProduct（具体产品）：实现抽象产品
 *   - Creator（抽象创建者）：声明工厂方法 factoryMethod()
 *   - ConcreteCreator（具体创建者）：重写工厂方法，返回具体产品
 * 【优点】符合开闭原则（新增产品只需新增工厂类）；屏蔽具体产品类名；单一职责。
 * 【缺点】每新增一个产品就要新增一个工厂类，类数量成对增长。
 * 【练习要点】
 *   1. 对比「简单工厂」：简单工厂用 if-else 集中判断，新增产品需改工厂类（违背开闭原则）
 *   2. 体会「把创建逻辑交给子类」这一核心思想
 * ============================================================================
 */
public class FactoryMethodDemo {

    /** Product：抽象产品 —— 支付渠道 */
    interface Payment {
        void pay(double amount);
    }

    /** ConcreteProduct A：支付宝 */
    static class Alipay implements Payment {
        @Override
        public void pay(double amount) {
            System.out.println("使用支付宝支付 ¥" + amount);
        }
    }

    /** ConcreteProduct B：微信支付 */
    static class WeChatPay implements Payment {
        @Override
        public void pay(double amount) {
            System.out.println("使用微信支付 ¥" + amount);
        }
    }

    /** Creator：抽象创建者 —— 订单处理，业务代码只依赖抽象 Payment */
    abstract static class OrderProcessor {
        /** 工厂方法：由子类决定创建哪种支付方式 */
        protected abstract Payment createPayment();

        /** 模板业务方法：不关心具体是哪种支付 */
        public void checkout(double amount) {
            System.out.println("开始处理订单，金额：¥" + amount);
            Payment payment = createPayment(); // 通过工厂方法获取产品
            payment.pay(amount);
            System.out.println("订单处理完成\n");
        }
    }

    /** ConcreteCreator A：支付宝订单处理器 */
    static class AlipayOrderProcessor extends OrderProcessor {
        @Override
        protected Payment createPayment() {
            return new Alipay();
        }
    }

    /** ConcreteCreator B：微信支付订单处理器 */
    static class WeChatPayOrderProcessor extends OrderProcessor {
        @Override
        protected Payment createPayment() {
            return new WeChatPay();
        }
    }

    public static void main(String[] args) {
        // 面向抽象编程：把具体创建者传给客户端即可切换产品
        OrderProcessor processor = new AlipayOrderProcessor();
        processor.checkout(99.9);

        processor = new WeChatPayOrderProcessor();
        processor.checkout(128.0);

        // 练习：新增银行卡支付时，只需新增 BankCardPay + BankCardOrderProcessor，
        // 无需修改 OrderProcessor 的任何代码 —— 这就是开闭原则。
    }
}
