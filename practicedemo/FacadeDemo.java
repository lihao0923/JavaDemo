/**
 * ============================================================================
 * 10. 外观模式 (Facade Pattern) —— 结构型模式
 * ============================================================================
 * 【定义】为子系统中的一组接口提供一个统一的高层接口，
 *         使子系统更容易使用。
 * 【适用场景】一键开机/观影、微服务网关、Slf4j 门面统一底层日志实现、
 *             Spring 的 JdbcTemplate 封装 JDBC 繁琐流程。
 * 【角色】
 *   - Facade：外观类，知道各子系统职责，按固定顺序组合调用
 *   - SubSystem：多个子系统类，客户端原本需要逐一打交道
 *   - Client：只与外观类交互
 * 【优点】简化调用、降低耦合（客户端与子系统解耦）、隐藏内部实现。
 * 【缺点】外观类可能演变成「上帝类」；新增子系统流程时需修改外观类。
 * 【设计原则】迪米特法则（最少知识原则）：只与直接朋友通信。
 * ============================================================================
 */
public class FacadeDemo {

    /* ---------------- 子系统：家庭影院的各个设备 ---------------- */
    static class Amplifier {
        void on() { System.out.println("功放：开机，设置音量 20"); }
        void off() { System.out.println("功放：关机"); }
    }
    static class Projector {
        void on() { System.out.println("投影仪：开机，切换 HDMI 输入"); }
        void off() { System.out.println("投影仪：关机"); }
    }
    static class Lights {
        void dim(int level) { System.out.println("灯光：调暗至 " + level + "%"); }
        void on() { System.out.println("灯光：恢复全亮"); }
    }
    static class PopcornMaker {
        void start() { System.out.println("爆米花机：开始制作爆米花"); }
        void stop() { System.out.println("爆米花机：停止"); }
    }
    static class Player {
        void play(String movie) { System.out.println("播放器：开始播放《" + movie + "》"); }
        void stop() { System.out.println("播放器：停止播放"); }
    }

    /** Facade：一键观影外观，封装了多个子系统的协作顺序 */
    static class HomeTheaterFacade {
        private final Amplifier amplifier = new Amplifier();
        private final Projector projector = new Projector();
        private final Lights lights = new Lights();
        private final PopcornMaker popcorn = new PopcornMaker();
        private final Player player = new Player();

        /** 一键观影：客户端不必知道设备启动顺序 */
        public void watchMovie(String movie) {
            System.out.println("=== 准备观影 ===");
            popcorn.start();
            lights.dim(10);
            projector.on();
            amplifier.on();
            player.play(movie);
        }

        /** 一键结束 */
        public void endMovie() {
            System.out.println("\n=== 结束观影 ===");
            player.stop();
            projector.off();
            amplifier.off();
            popcorn.stop();
            lights.on();
        }
    }

    public static void main(String[] args) {
        // 没有外观时，客户端要依次操作 5 个子系统（且顺序不能出错）
        // 有了外观后，只需两行代码
        HomeTheaterFacade theater = new HomeTheaterFacade();
        theater.watchMovie("星际穿越");
        theater.endMovie();
    }
}
