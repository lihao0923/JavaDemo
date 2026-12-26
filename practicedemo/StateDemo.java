/**
 * ============================================================================
 * 20. 状态模式 (State Pattern) —— 行为型模式
 * ============================================================================
 * 【定义】允许一个对象在其内部状态改变时改变它的行为，
 *         对象看起来似乎修改了它的类。
 * 【适用场景】订单状态流转（待付款→已付款→已发货→已完成）、
 *             电梯/自动售货机状态机、TCP 连接状态、线程状态。
 * 【角色】
 *   - State：状态接口，封装该状态下的行为
 *   - ConcreteState：具体状态，处理请求并可触发状态切换
 *   - Context：上下文，持有当前 State 对象，把请求委派给它
 * 【优点】消除大量 if-else / switch 状态判断；状态与行为内聚；新增状态容易。
 * 【缺点】状态类数量增加；状态之间的转换关系分散在各状态类中，不如状态图直观。
 * 【对比策略模式】策略是客户端主动选算法；状态是内部自动按当前状态切换行为。
 * ============================================================================
 */
public class StateDemo {

    /** State：订单状态接口 */
    interface OrderState {
        void pay(OrderContext context);
        void ship(OrderContext context);
        void confirm(OrderContext context);
        void cancel(OrderContext context);
        String name();
    }

    /** 通用基类：默认所有操作非法，子类只覆写当前状态允许的操作 */
    abstract static class IllegalState implements OrderState {
        protected void reject(String action, String current) {
            System.out.println("❌ 当前状态【" + current + "】不允许执行：" + action);
        }
    }

    /** ConcreteState：待付款 */
    static class UnpaidState extends IllegalState {
        @Override public String name() { return "待付款"; }
        @Override public void pay(OrderContext ctx) {
            System.out.println("支付成功，订单进入【待发货】");
            ctx.setState(new PaidState());
        }
        @Override public void cancel(OrderContext ctx) {
            System.out.println("订单已取消");
            ctx.setState(new CancelledState());
        }
        @Override public void ship(OrderContext c) { reject("发货", name()); }
        @Override public void confirm(OrderContext c) { reject("确认收货", name()); }
    }

    /** ConcreteState：已付款/待发货 */
    static class PaidState extends IllegalState {
        @Override public String name() { return "待发货"; }
        @Override public void ship(OrderContext ctx) {
            System.out.println("商品已发出，订单进入【已发货】");
            ctx.setState(new ShippedState());
        }
        @Override public void cancel(OrderContext ctx) {
            System.out.println("退款成功，订单已取消");
            ctx.setState(new CancelledState());
        }
        @Override public void pay(OrderContext c) { reject("重复支付", name()); }
        @Override public void confirm(OrderContext c) { reject("确认收货", name()); }
    }

    /** ConcreteState：已发货 */
    static class ShippedState extends IllegalState {
        @Override public String name() { return "已发货"; }
        @Override public void confirm(OrderContext ctx) {
            System.out.println("确认收货，订单进入【已完成】");
            ctx.setState(new CompletedState());
        }
        @Override public void pay(OrderContext c) { reject("支付", name()); }
        @Override public void ship(OrderContext c) { reject("重复发货", name()); }
        @Override public void cancel(OrderContext c) { reject("取消订单(已发货)", name()); }
    }

    /** ConcreteState：已完成 */
    static class CompletedState extends IllegalState {
        @Override public String name() { return "已完成"; }
        @Override public void pay(OrderContext c) { reject("支付", name()); }
        @Override public void ship(OrderContext c) { reject("发货", name()); }
        @Override public void confirm(OrderContext c) { reject("重复确认", name()); }
        @Override public void cancel(OrderContext c) { reject("取消订单", name()); }
    }

    /** ConcreteState：已取消（终态） */
    static class CancelledState extends IllegalState {
        @Override public String name() { return "已取消"; }
        @Override public void pay(OrderContext c) { reject("支付", name()); }
        @Override public void ship(OrderContext c) { reject("发货", name()); }
        @Override public void confirm(OrderContext c) { reject("确认收货", name()); }
        @Override public void cancel(OrderContext c) { reject("重复取消", name()); }
    }

    /** Context：订单，把行为委派给当前状态 */
    static class OrderContext {
        private OrderState state = new UnpaidState(); // 初始状态

        public void setState(OrderState state) { this.state = state; }
        public String getStateName() { return state.name(); }

        // 客户端调用统一接口，具体行为随 state 自动变化
        public void pay() { state.pay(this); }
        public void ship() { state.ship(this); }
        public void confirm() { state.confirm(this); }
        public void cancel() { state.cancel(this); }
    }

    public static void main(String[] args) {
        OrderContext order = new OrderContext();
        System.out.println("当前状态：" + order.getStateName());

        order.pay();
        order.pay();      // 非法：重复支付
        order.ship();
        order.confirm();
        order.cancel();   // 非法：已完成不可取消
        System.out.println("最终状态：" + order.getStateName());
    }
}
