/**
 * ============================================================================
 * 14. 命令模式 (Command Pattern) —— 行为型模式
 * ============================================================================
 * 【定义】将一个请求封装为对象，从而可用不同请求对客户端进行参数化、
 *         支持请求排队、记录日志以及撤销/重做操作。
 * 【适用场景】遥控器按钮、事务回滚、线程池任务队列、文本的 Undo/Redo、
 *             Spring 的 JmsTemplate / Runnable 都是命令思想的体现。
 * 【角色】
 *   - Command：命令接口，声明 execute()/undo()
 *   - ConcreteCommand：绑定接收者与动作
 *   - Receiver：真正执行命令的接收者（业务逻辑）
 *   - Invoker：调用者/遥控器，持有一组命令并触发执行
 *   - Client：创建命令对象并设置到 Invoker
 * 【优点】请求发起者与执行者解耦；易扩展新命令；支持撤销、排队、宏命令。
 * 【缺点】每个操作都要生成一个命令类，类数量较多。
 * ============================================================================
 */
public class CommandDemo {

    /** Receiver：接收者 —— 电灯，真正干活的对象 */
    static class Light {
        private final String location;
        private boolean on = false;
        Light(String location) { this.location = location; }
        public void turnOn() { on = true; System.out.println(location + " 的灯：开"); }
        public void turnOff() { on = false; System.out.println(location + " 的灯：关"); }
        public boolean isOn() { return on; }
    }

    /** Command：命令抽象 */
    interface Command {
        void execute();
        void undo();
    }

    /** ConcreteCommand：开灯命令，持有接收者 */
    static class LightOnCommand implements Command {
        private final Light light;
        LightOnCommand(Light light) { this.light = light; }
        @Override public void execute() { light.turnOn(); }
        @Override public void undo() { light.turnOff(); } // 反向操作即撤销
    }

    /** ConcreteCommand：关灯命令 */
    static class LightOffCommand implements Command {
        private final Light light;
        LightOffCommand(Light light) { this.light = light; }
        @Override public void execute() { light.turnOff(); }
        @Override public void undo() { light.turnOn(); }
    }

    /** Invoker：遥控器，不关心命令具体做什么，只负责触发与撤销 */
    static class RemoteControl {
        private final java.util.Map<Integer, Command> slots = new java.util.HashMap<>();
        private Command lastCommand; // 记录最近执行的命令以支持 undo

        public void setButton(int slot, Command command) {
            slots.put(slot, command);
        }

        public void pressButton(int slot) {
            Command cmd = slots.get(slot);
            if (cmd != null) {
                cmd.execute();
                lastCommand = cmd;
            }
        }

        public void pressUndo() {
            if (lastCommand != null) {
                System.out.println("↩ 撤销上一次操作：");
                lastCommand.undo();
                lastCommand = null;
            }
        }
    }

    public static void main(String[] args) {
        Light livingRoom = new Light("客厅");
        RemoteControl remote = new RemoteControl();

        // 客户端把命令绑定到按钮
        remote.setButton(1, new LightOnCommand(livingRoom));
        remote.setButton(2, new LightOffCommand(livingRoom));

        System.out.println("按下按钮 1：");
        remote.pressButton(1);
        System.out.println("按下撤销键：");
        remote.pressUndo();

        System.out.println("\n按下按钮 2：");
        remote.pressButton(2);
        System.out.println("按下撤销键：");
        remote.pressUndo();
    }
}
