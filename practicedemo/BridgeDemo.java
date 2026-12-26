/**
 * ============================================================================
 * 07. 桥接模式 (Bridge Pattern) —— 结构型模式
 * ============================================================================
 * 【定义】将抽象与实现分离，使它们可以独立地变化；
 *         用组合关系代替继承关系，避免「类爆炸」。
 * 【适用场景】两个维度都在变化（形状 × 颜色、品牌 × 类型、
 *             平台 × 功能）、JDBC 驱动、日志框架与输出目的地。
 * 【角色】
 *   - Abstraction：抽象层，持有 Implementor 引用
 *   - RefinedAbstraction：扩充的抽象层
 *   - Implementor：实现层接口
 *   - ConcreteImplementor：具体实现
 * 【解决的问题】
 *   若有 3 种形状 × 4 种颜色，用继承需要 3×4=12 个类；
 *   桥接后只需 3 + 4 = 7 个类，新增维度也互不影响。
 * 【优点】解耦两个变化维度；扩展性好；符合开闭原则与合成复用原则。
 * 【缺点】增加了一层抽象，理解与设计成本略高。
 * ============================================================================
 */
public class BridgeDemo {

    /** Implementor：实现层接口 —— 绘制引擎（变化维度二） */
    interface DrawAPI {
        void draw(String shapeName);
    }

    /** ConcreteImplementor A：红色绘制 */
    static class RedDrawAPI implements DrawAPI {
        public void draw(String shapeName) {
            System.out.println("用【红色】绘制 " + shapeName);
        }
    }

    /** ConcreteImplementor B：蓝色绘制 */
    static class BlueDrawAPI implements DrawAPI {
        public void draw(String shapeName) {
            System.out.println("用【蓝色】绘制 " + shapeName);
        }
    }

    /** Abstraction：抽象层 —— 形状（变化维度一），通过组合桥接到 DrawAPI */
    abstract static class Shape {
        // 桥接的关键：持有实现层接口，而不是继承具体实现
        protected final DrawAPI drawAPI;

        protected Shape(DrawAPI drawAPI) {
            this.drawAPI = drawAPI;
        }

        public abstract void draw();
    }

    /** RefinedAbstraction：具体形状 A */
    static class Circle extends Shape {
        private final double radius;
        Circle(double radius, DrawAPI drawAPI) {
            super(drawAPI);
            this.radius = radius;
        }
        @Override
        public void draw() {
            drawAPI.draw("圆形(半径=" + radius + ")");
        }
    }

    /** RefinedAbstraction：具体形状 B */
    static class Rectangle extends Shape {
        private final double width, height;
        Rectangle(double width, double height, DrawAPI drawAPI) {
            super(drawAPI);
            this.width = width;
            this.height = height;
        }
        @Override
        public void draw() {
            drawAPI.draw("矩形(" + width + "x" + height + ")");
        }
    }

    public static void main(String[] args) {
        // 形状与颜色自由组合，无需为每种组合新建一个类
        new Circle(5, new RedDrawAPI()).draw();
        new Circle(5, new BlueDrawAPI()).draw();
        new Rectangle(10, 6, new RedDrawAPI()).draw();
        new Rectangle(10, 6, new BlueDrawAPI()).draw();

        // 练习：新增 GreenDrawAPI 后，所有已有形状可直接复用，零修改
    }
}
