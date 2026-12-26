/**
 * ============================================================================
 * 13. 责任链模式 (Chain of Responsibility Pattern) —— 行为型模式
 * ============================================================================
 * 【定义】为请求创建一个接收者对象的链，每个接收者要么处理它，
 *         要么把它传递给链上的下一个接收者。
 * 【适用场景】请假/报销多级审批、Servlet Filter 过滤器链、
 *             异常逐级向上抛、日志级别过滤、Spring WebFlux 过滤器。
 * 【角色】
 *   - Handler：处理请求的抽象接口，持有 next 指向下一节点
 *   - ConcreteHandler：具体处理者，判断自己能否处理，否则转发
 *   - Client：把请求交给链头，无需知道由谁最终处理
 * 【优点】请求者与处理者解耦；可动态增删/调整链顺序；符合开闭原则。
 * 【缺点】请求可能走到链尾仍无人处理；链过长影响性能；排查时不易看清调用路径。
 * ============================================================================
 */
public class ChainOfResponsibilityDemo {

    /** 请求对象：请假申请 */
    static class LeaveRequest {
        final String employee;
        final int days;
        LeaveRequest(String employee, int days) {
            this.employee = employee;
            this.days = days;
        }
        @Override public String toString() {
            return employee + " 请假 " + days + " 天";
        }
    }

    /** Handler：抽象审批者，内部维护 next 形成链表 */
    abstract static class Approver {
        protected final String name;
        protected Approver next; // 下一个审批人

        protected Approver(String name) { this.name = name; }

        public Approver setNext(Approver next) {
            this.next = next;
            return next; // 返回 next 便于链式组装
        }

        /** 模板方法：能处理就处理，否则交给下一节点 */
        public final void handle(LeaveRequest request) {
            if (canHandle(request)) {
                doHandle(request);
            } else if (next != null) {
                System.out.println(name + "：超出权限，转交下一级");
                next.handle(request);
            } else {
                System.out.println(name + "：无人能处理该请求 → " + request);
            }
        }

        protected abstract boolean canHandle(LeaveRequest request);
        protected abstract void doHandle(LeaveRequest request);
    }

    /** ConcreteHandler A：组长，最多批 2 天 */
    static class TeamLeader extends Approver {
        TeamLeader(String name) { super(name); }
        @Override protected boolean canHandle(LeaveRequest r) { return r.days <= 2; }
        @Override protected void doHandle(LeaveRequest r) {
            System.out.println("✅ [" + name + "] 批准：" + r);
        }
    }

    /** ConcreteHandler B：部门经理，最多批 5 天 */
    static class Manager extends Approver {
        Manager(String name) { super(name); }
        @Override protected boolean canHandle(LeaveRequest r) { return r.days <= 5; }
        @Override protected void doHandle(LeaveRequest r) {
            System.out.println("✅ [" + name + "] 批准：" + r);
        }
    }

    /** ConcreteHandler C：总监，最多批 15 天 */
    static class Director extends Approver {
        Director(String name) { super(name); }
        @Override protected boolean canHandle(LeaveRequest r) { return r.days <= 15; }
        @Override protected void doHandle(LeaveRequest r) {
            System.out.println("✅ [" + name + "] 批准：" + r);
        }
    }

    public static void main(String[] args) {
        // 组装责任链：组长 → 经理 → 总监
        Approver leader = new TeamLeader("张组长");
        leader.setNext(new Manager("李经理"))
              .setNext(new Director("王总监"));

        System.out.println("--- 请假 1 天 ---");
        leader.handle(new LeaveRequest("小明", 1));
        System.out.println("\n--- 请假 4 天 ---");
        leader.handle(new LeaveRequest("小红", 4));
        System.out.println("\n--- 请假 10 天 ---");
        leader.handle(new LeaveRequest("小刚", 10));
        System.out.println("\n--- 请假 30 天（超出所有权限）---");
        leader.handle(new LeaveRequest("小强", 30));
    }
}
