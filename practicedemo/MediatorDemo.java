/**
 * ============================================================================
 * 17. 中介者模式 (Mediator Pattern) —— 行为型模式
 * ============================================================================
 * 【定义】用一个中介对象来封装一系列对象之间的交互，
 *         使各对象不需要显式地相互引用，从而使其耦合松散。
 * 【适用场景】聊天室多人消息转发、GUI 对话框各控件联动、
 *             机场塔台调度飞机、微服务消息总线/EventBus。
 * 【角色】
 *   - Mediator：中介者接口，定义组件通知方法
 *   - ConcreteMediator：具体中介者，持有所有组件并协调它们
 *   - Colleague：组件抽象，持有中介者引用
 *   - ConcreteColleague：具体组件，只与中介者通信，不直接依赖其他组件
 * 【优点】把网状依赖（O(n²)）变成星形依赖（O(n)）；集中控制交互逻辑。
 * 【缺点】中介者容易变成复杂的「上帝类」，承担过多职责。
 * ============================================================================
 */
public class MediatorDemo {

    /** Mediator：聊天室中介者接口 */
    interface ChatMediator {
        void sendMessage(String from, String to, String content);
        void register(User user);
    }

    /** Colleague：用户抽象 —— 只知道中介者，不直接引用其他用户 */
    abstract static class User {
        protected final String name;
        protected final ChatMediator mediator;

        protected User(String name, ChatMediator mediator) {
            this.name = name;
            this.mediator = mediator;
        }

        /** 发送消息给指定人（to 为 null 表示群发） */
        public void send(String to, String content) {
            System.out.println(name + " 发送消息：" + content);
            mediator.sendMessage(name, to, content);
        }

        /** 接收消息，由中介者回调 */
        public abstract void receive(String from, String content);
    }

    /** ConcreteColleague：具体用户 */
    static class ChatUser extends User {
        ChatUser(String name, ChatMediator mediator) {
            super(name, mediator);
        }

        @Override
        public void receive(String from, String content) {
            System.out.println("  → " + name + " 收到来自 " + from + " 的消息：" + content);
        }
    }

    /** ConcreteMediator：具体聊天室，维护成员列表并负责转发 */
    static class ChatRoom implements ChatMediator {
        private final java.util.Map<String, User> users = new java.util.HashMap<>();

        @Override
        public void register(User user) {
            users.put(user.name, user);
        }

        @Override
        public void sendMessage(String from, String to, String content) {
            if (to == null) {
                // 群发：转发给除发送者外的所有人
                for (User user : users.values()) {
                    if (!user.name.equals(from)) user.receive(from, content);
                }
            } else {
                // 私聊：只通知目标用户
                User receiver = users.get(to);
                if (receiver != null) receiver.receive(from, content);
            }
        }
    }

    public static void main(String[] args) {
        ChatRoom room = new ChatRoom();
        ChatUser alice = new ChatUser("Alice", room);
        ChatUser bob = new ChatUser("Bob", room);
        ChatUser carol = new ChatUser("Carol", room);

        room.register(alice);
        room.register(bob);
        room.register(carol);

        System.out.println("=== 私聊 ===");
        alice.send("Bob", "今晚一起吃饭吗？");

        System.out.println("\n=== 群聊 ===");
        bob.send(null, "大家好，我是 Bob！");
    }
}
