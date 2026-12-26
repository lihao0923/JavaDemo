/**
 * ============================================================================
 * 11. 享元模式 (Flyweight Pattern) —— 结构型模式
 * ============================================================================
 * 【定义】运用共享技术有效地支持大量细粒度对象的复用。
 * 【适用场景】棋盘上成千上万的棋子、文本编辑器中大量字符对象、
 *             连接池/线程池、Integer.valueOf(-128~127) 缓存。
 * 【核心概念】
 *   - 内部状态（Intrinsic）：可共享、不随环境改变（如棋子的颜色、形状）
 *   - 外部状态（Extrinsic）：随环境变化、由客户端传入（如棋子的坐标 x, y）
 * 【角色】
 *   - Flyweight：享元接口
 *   - ConcreteFlyweight：包含内部状态的可共享对象
 *   - FlyweightFactory：缓存池，保证相同内部状态只创建一次
 *   - Client：保存外部状态，调用时把外部状态传入
 * 【优点】大幅减少内存占用，对象数量多时效果显著。
 * 【缺点】拆分内/外部状态使逻辑复杂；需要额外维护缓存池。
 * ============================================================================
 */
public class FlyweightDemo {

    /** Flyweight：棋子享元接口，draw 接收外部状态（坐标） */
    interface ChessPiece {
        void draw(int x, int y);
    }

    /** ConcreteFlyweight：内部状态为颜色，同一颜色的棋子全局共享一个实例 */
    static class ConcreteChessPiece implements ChessPiece {
        private final String color; // 内部状态：不可变、可共享

        ConcreteChessPiece(String color) {
            this.color = color;
            System.out.println("【创建新享元对象】颜色=" + color);
        }

        @Override
        public void draw(int x, int y) {
            // x、y 是外部状态，由调用方传入，不保存在共享对象中
            System.out.println("在 (" + x + ", " + y + ") 绘制 " + color + " 棋子");
        }
    }

    /** FlyweightFactory：享元池，按内部状态缓存 */
    static class ChessPieceFactory {
        private final java.util.Map<String, ChessPiece> pool = new java.util.HashMap<>();

        public ChessPiece getPiece(String color) {
            // 相同颜色直接返回缓存实例，不再 new
            return pool.computeIfAbsent(color, ConcreteChessPiece::new);
        }

        public int getPoolSize() {
            return pool.size();
        }
    }

    /** Client：持有外部状态（棋盘上每个棋子的位置） */
    static class ChessBoard {
        private final ChessPieceFactory factory = new ChessPieceFactory();
        // 外部状态集合：记录每一步棋的颜色与坐标
        private final java.util.List<String> moves = new java.util.ArrayList<>();

        public void place(String color, int x, int y) {
            ChessPiece piece = factory.getPiece(color);
            piece.draw(x, y);
            moves.add(color + "@(" + x + "," + y + ")");
        }

        public void showStats() {
            System.out.println("\n共落子 " + moves.size() + " 次，实际创建的享元对象仅 "
                    + factory.getPoolSize() + " 个");
        }
    }

    public static void main(String[] args) {
        ChessBoard board = new ChessBoard();
        // 模拟大量落子：只有黑白两种颜色，对象被反复复用
        board.place("黑", 3, 4);
        board.place("白", 3, 5);
        board.place("黑", 4, 4);
        board.place("白", 5, 5);
        board.place("黑", 6, 7);
        board.place("白", 7, 8);
        board.showStats();
    }
}
