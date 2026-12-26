/**
 * ============================================================================
 * 23. 访问者模式 (Visitor Pattern) —— 行为型模式
 * ============================================================================
 * 【定义】表示一个作用于某对象结构中的各元素的操作，
 *         使你可以在不改变各元素类的前提下定义作用于这些元素的新操作。
 * 【适用场景】编译器 AST 语法树遍历、购物车按不同规则计价/导出、
 *             对象结构稳定但操作经常变化（报表、序列化、校验）。
 * 【角色】
 *   - Visitor：访问者接口，为每种元素声明一个 visit 方法
 *   - ConcreteVisitor：具体访问者（如面积计算、JSON 导出）
 *   - Element：元素接口，声明 accept(Visitor)
 *   - ConcreteElement：具体元素，实现 accept 时回调 visitor.visit(this)
 *   - ObjectStructure：元素集合，提供遍历入口
 * 【核心机制 —— 双分派】
 *   1. 第一次分派：element.accept(visitor) 按元素真实类型分派
 *   2. 第二次分派：visitor.visit(this) 按访问者真实类型分派
 *   合起来实现「根据元素类型 + 访问者类型」动态选择不同处理逻辑。
 * 【优点】新增操作只需新增访问者类，无需改元素类；相关操作集中管理。
 * 【缺点】新增元素类型需要修改所有 Visitor 接口及实现（违反开闭原则）；
 *         元素往往要暴露内部状态给访问者，破坏封装。
 * ============================================================================
 */
public class VisitorDemo {

    /** Visitor：访问者接口 —— 为每种具体元素提供重载的 visit 方法 */
    interface ShapeVisitor {
        void visit(Circle circle);
        void visit(Rectangle rectangle);
    }

    /** Element：元素接口 */
    interface Shape {
        void accept(ShapeVisitor visitor);
        String getName();
    }

    /** ConcreteElement A：圆形（暴露内部数据供访问者使用） */
    static class Circle implements Shape {
        final double radius;
        Circle(double radius) { this.radius = radius; }
        public String getName() { return "圆形"; }
        @Override public void accept(ShapeVisitor visitor) {
            visitor.visit(this); // 第二次分派的关键：this 是 Circle 类型
        }
    }

    /** ConcreteElement B：矩形 */
    static class Rectangle implements Shape {
        final double width, height;
        Rectangle(double width, double height) {
            this.width = width;
            this.height = height;
        }
        public String getName() { return "矩形"; }
        @Override public void accept(ShapeVisitor visitor) {
            visitor.visit(this);
        }
    }

    /** ConcreteVisitor A：面积计算访问者 */
    static class AreaVisitor implements ShapeVisitor {
        @Override public void visit(Circle circle) {
            double area = Math.PI * circle.radius * circle.radius;
            System.out.println("圆形面积 = " + String.format("%.2f", area));
        }
        @Override public void visit(Rectangle rectangle) {
            double area = rectangle.width * rectangle.height;
            System.out.println("矩形面积 = " + area);
        }
    }

    /** ConcreteVisitor B：XML 导出访问者 —— 新增操作无需改动任何 Shape 类 */
    static class XmlExportVisitor implements ShapeVisitor {
        @Override public void visit(Circle circle) {
            System.out.println("<circle radius=\"" + circle.radius + "\"/>");
        }
        @Override public void visit(Rectangle rectangle) {
            System.out.println("<rectangle width=\"" + rectangle.width
                    + "\" height=\"" + rectangle.height + "\"/>");
        }
    }

    /** ObjectStructure：对象结构，保存元素并提供统一 accept 入口 */
    static class Drawing {
        private final java.util.List<Shape> shapes = new java.util.ArrayList<>();
        public void add(Shape shape) { shapes.add(shape); }
        public void accept(ShapeVisitor visitor) {
            for (Shape shape : shapes) {
                shape.accept(visitor); // 第一次分派
            }
        }
    }

    public static void main(String[] args) {
        Drawing drawing = new Drawing();
        drawing.add(new Circle(3));
        drawing.add(new Rectangle(4, 5));

        System.out.println("=== 访问者 1：计算面积 ===");
        drawing.accept(new AreaVisitor());

        System.out.println("\n=== 访问者 2：导出 XML ===");
        drawing.accept(new XmlExportVisitor());

        // 练习：新增 JsonExportVisitor，无需修改 Circle / Rectangle / Drawing
    }
}
