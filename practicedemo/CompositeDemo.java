/**
 * ============================================================================
 * 08. 组合模式 (Composite Pattern) —— 结构型模式
 * ============================================================================
 * 【定义】将对象组合成树形结构以表示「部分-整体」的层次结构，
 *         使客户端对单个对象（叶子）和组合对象（容器）的使用具有一致性。
 * 【适用场景】文件系统（文件/文件夹）、组织架构树、UI 组件树、
 *             菜单与子菜单、JSON/XML 树形节点。
 * 【角色】
 *   - Component：统一接口，声明叶子和容器共有的操作
 *   - Leaf：叶子节点，无子节点
 *   - Composite：容器节点，持有子组件列表并实现 add/remove/getChild
 * 【透明式 vs 安全式】
 *   本例采用「安全式」：add/remove 只定义在 Composite 中，避免叶子实现无意义方法。
 * 【优点】客户端无需区分叶子与容器，递归处理非常自然；易于扩展新节点类型。
 * 【缺点】设计变复杂；当叶子与容器差异过大时，统一接口会变得牵强。
 * ============================================================================
 */
public class CompositeDemo {

    /** Component：文件系统的统一抽象 */
    interface FileSystemNode {
        String getName();
        /** 统一操作：打印节点信息（容器会递归打印子节点） */
        void display(String indent);
        long getSize();
    }

    /** Leaf：文件 —— 没有子节点 */
    static class File implements FileSystemNode {
        private final String name;
        private final long size;

        File(String name, long size) {
            this.name = name;
            this.size = size;
        }

        public String getName() { return name; }
        public long getSize() { return size; }

        @Override
        public void display(String indent) {
            System.out.println(indent + "📄 " + name + " (" + size + " KB)");
        }
    }

    /** Composite：文件夹 —— 可包含其他文件或文件夹 */
    static class Directory implements FileSystemNode {
        private final String name;
        private final java.util.List<FileSystemNode> children = new java.util.ArrayList<>();

        Directory(String name) { this.name = name; }
        public String getName() { return name; }

        /** 容器特有的管理子节点的方法 */
        public void add(FileSystemNode node) { children.add(node); }
        public void remove(FileSystemNode node) { children.remove(node); }

        @Override
        public void display(String indent) {
            System.out.println(indent + "📁 " + name + "/");
            // 递归调用子节点的同一方法，无需判断它是文件还是文件夹
            for (FileSystemNode child : children) {
                child.display(indent + "  ");
            }
        }

        @Override
        public long getSize() {
            // 组合对象的大小 = 所有子节点大小之和（递归累加）
            long total = 0;
            for (FileSystemNode child : children) {
                total += child.getSize();
            }
            return total;
        }
    }

    public static void main(String[] args) {
        Directory root = new Directory("project");
        Directory src = new Directory("src");
        Directory resources = new Directory("resources");

        src.add(new File("Main.java", 12));
        src.add(new File("Utils.java", 8));
        resources.add(new File("config.yml", 3));

        root.add(src);
        root.add(resources);
        root.add(new File("README.md", 5));

        // 客户端以完全统一的方式对待整棵树
        FileSystemNode node = root;
        node.display("");
        System.out.println("\n项目总大小：" + root.getSize() + " KB");

        // 练习：写一个 countFiles(FileSystemNode) 递归统计文件数量
    }
}
