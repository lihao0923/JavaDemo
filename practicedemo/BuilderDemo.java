/**
 * ============================================================================
 * 04. 建造者模式 (Builder Pattern) —— 创建型模式
 * ============================================================================
 * 【定义】将一个复杂对象的构建过程与它的表示分离，
 *         使得同样的构建过程可以创建不同的表示。
 * 【适用场景】参数很多的对象（如 HTTP 请求、电脑配置、SQL 查询条件）、
 *             StringBuilder、Lombok @Builder、OkHttpClient.Builder。
 * 【角色】
 *   - Product：最终要构建的复杂对象（通常字段为 final）
 *   - Builder：提供链式设置各部件的方法，并提供 build()
 *   - Director（可选）：封装固定的构建步骤/组装顺序
 * 【优点】解决「构造函数参数列表过长」；可以逐步构建、链式调用；
 *         对象一旦 build 后不可变，线程安全且状态合法。
 * 【缺点】代码量增加；产品差异很大时难以复用同一套 Builder。
 * 【练习要点】
 *   1. 体会「telescoping constructor（重叠构造器）」的痛点
 *   2. 在 build() 中加入必填字段校验，保证不产生非法对象
 * ============================================================================
 */
public class BuilderDemo {

    /** Product：复杂对象 —— 电脑（所有字段 final，构建后不可变） */
    static class Computer {
        private final String cpu;       // 必填
        private final int ram;          // 必填
        private final String disk;      // 可选
        private final String gpu;       // 可选
        private final boolean waterCooler; // 可选

        // 构造器私有：只能通过 Builder 创建
        private Computer(Builder builder) {
            this.cpu = builder.cpu;
            this.ram = builder.ram;
            this.disk = builder.disk;
            this.gpu = builder.gpu;
            this.waterCooler = builder.waterCooler;
        }

        @Override
        public String toString() {
            return "Computer{cpu='" + cpu + "', ram=" + ram + "GB"
                    + ", disk='" + disk + "', gpu='" + gpu
                    + "', waterCooler=" + waterCooler + "}";
        }

        /** Builder：链式设置各参数，返回 this 以支持连续调用 */
        static class Builder {
            private final String cpu;   // 必填项用 final 构造器参数强制传入
            private final int ram;
            private String disk = "512GB SSD"; // 可选字段给默认值
            private String gpu = "集成显卡";
            private boolean waterCooler = false;

            public Builder(String cpu, int ram) {
                this.cpu = cpu;
                this.ram = ram;
            }

            public Builder disk(String disk) { this.disk = disk; return this; }
            public Builder gpu(String gpu) { this.gpu = gpu; return this; }
            public Builder waterCooler(boolean waterCooler) {
                this.waterCooler = waterCooler;
                return this;
            }

            /** 在 build 中做合法性校验，避免创建出非法对象 */
            public Computer build() {
                if (cpu == null || cpu.isBlank()) {
                    throw new IllegalStateException("CPU 不能为空");
                }
                if (ram <= 0) {
                    throw new IllegalArgumentException("内存容量必须大于 0");
                }
                return new Computer(this);
            }
        }
    }

    /** Director（可选）：定义固定的组装流程，隔离客户端与构建细节 */
    static class ComputerDirector {
        public Computer buildGamingPC() {
            return new Computer.Builder("i9-14900K", 32)
                    .disk("2TB NVMe SSD")
                    .gpu("RTX 4090")
                    .waterCooler(true)
                    .build();
        }

        public Computer buildOfficePC() {
            return new Computer.Builder("i5-14400", 16).build(); // 其余用默认值
        }
    }

    public static void main(String[] args) {
        // 方式一：客户端直接使用 Builder 自由组合
        Computer custom = new Computer.Builder("Ryzen 7 7800X3D", 32)
                .disk("1TB SSD")
                .gpu("RX 7900 XTX")
                .build();
        System.out.println("自定义配置：" + custom);

        // 方式二：通过 Director 使用预设的构建流程
        ComputerDirector director = new ComputerDirector();
        System.out.println("游戏主机：" + director.buildGamingPC());
        System.out.println("办公主机：" + director.buildOfficePC());
    }
}
