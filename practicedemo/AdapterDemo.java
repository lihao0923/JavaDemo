/**
 * ============================================================================
 * 06. 适配器模式 (Adapter Pattern) —— 结构型模式
 * ============================================================================
 * 【定义】将一个类的接口转换成客户期望的另一个接口，
 *         使原本因接口不兼容而不能一起工作的类可以协同工作。
 * 【适用场景】系统集成老接口、兼容第三方库、Spring MVC 中的 HandlerAdapter、
 *             java.util.Arrays.asList() 把数组适配成 List。
 * 【角色】
 *   - Target：客户期望的目标接口
 *   - Adaptee：已存在的、接口不兼容的被适配者
 *   - Adapter：把 Adaptee 的接口转换成 Target
 * 【三种实现】
 *   - 类适配器：Adapter 继承 Adaptee 并实现 Target（Java 单继承受限）
 *   - 对象适配器：Adapter 持有 Adaptee 实例（组合优于继承，最常用）
 *   - 接口适配器：抽象类提供所有方法的空实现，子类只覆写需要的方法
 * 【优点】解耦客户端与被适配者；复用已有类；符合开闭原则。
 * 【缺点】过多使用适配器会让系统调用关系变得混乱，建议优先改造源接口。
 * ============================================================================
 */
public class AdapterDemo {

    /** Target：客户端期望的统一充电口（Type-C） */
    interface TypeCCharger {
        void chargeByTypeC();
    }

    /** Adaptee：老式 USB-A 充电器，接口不匹配 */
    static class UsbACharger {
        public void chargeByUsbA() {
            System.out.println("使用 USB-A 接口充电中...");
        }
    }

    /** 对象适配器（推荐）：持有 Adaptee，通过组合完成转换 */
    static class UsbAToTypeCAdapter implements TypeCCharger {
        private final UsbACharger adaptee;

        public UsbAToTypeCAdapter(UsbACharger adaptee) {
            this.adaptee = adaptee;
        }

        @Override
        public void chargeByTypeC() {
            System.out.println("适配器：将 Type-C 请求转换为 USB-A ...");
            adaptee.chargeByUsbA(); // 委派给被适配者
        }
    }

    /** 类适配器：继承 Adaptee 同时实现 Target（仅作对比演示） */
    static class ClassAdapter extends UsbACharger implements TypeCCharger {
        @Override
        public void chargeByTypeC() {
            System.out.println("类适配器：转换后调用继承自父类的方法");
            chargeByUsbA();
        }
    }

    /** 接口适配器：庞大的接口不必全部实现，用抽象默认实现兜底 */
    interface MultiFunctionDevice {
        void print();
        void scan();
        void fax();
    }
    static class DefaultDeviceAdapter implements MultiFunctionDevice {
        @Override public void print() {}
        @Override public void scan() {}
        @Override public void fax() {}
    }
    static class SimplePrinter extends DefaultDeviceAdapter {
        @Override public void print() {
            System.out.println("只实现需要的 print() 方法");
        }
    }

    /** 客户端：只认识 Target 接口 */
    static class Laptop {
        public void plugIn(TypeCCharger charger) {
            charger.chargeByTypeC();
        }
    }

    public static void main(String[] args) {
        Laptop laptop = new Laptop();

        System.out.println("=== 对象适配器 ===");
        laptop.plugIn(new UsbAToTypeCAdapter(new UsbACharger()));

        System.out.println("\n=== 类适配器 ===");
        laptop.plugIn(new ClassAdapter());

        System.out.println("\n=== 接口适配器 ===");
        new SimplePrinter().print();
    }
}
