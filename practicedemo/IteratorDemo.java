/**
 * ============================================================================
 * 16. 迭代器模式 (Iterator Pattern) —— 行为型模式
 * ============================================================================
 * 【定义】提供一种顺序访问聚合对象各个元素的方法，
 *         而又不暴露该对象的内部表示。
 * 【适用场景】遍历集合、数据库游标结果集、树/图的遍历封装、
 *             Java Collection 的 Iterator / foreach 语法。
 * 【角色】
 *   - Iterator：迭代器接口（hasNext / next）
 *   - ConcreteIterator：实现遍历逻辑，记录当前位置
 *   - Aggregate：聚合接口，提供 iterator() 工厂方法
 *   - ConcreteAggregate：具体集合，内部用数组/list 存储元素
 * 【优点】封装内部数据结构；同一聚合可支持多种遍历方式；客户端与集合解耦。
 * 【缺点】简单集合使用迭代器反而增加类数量；Java 中已由 JDK 集合框架内置。
 * 【练习要点】理解 foreach 本质就是调用 Iterable.iterator()；
 *             尝试为「书架」再实现一个「按书名倒序」的迭代器。
 * ============================================================================
 */
public class IteratorDemo {

    /** Iterator：迭代器抽象 */
    interface Iterator<E> {
        boolean hasNext();
        E next();
    }

    /** Aggregate：聚合抽象 —— 让集合自己提供迭代器 */
    interface Aggregate<E> {
        Iterator<E> iterator();
    }

    /** ConcreteAggregate：书架（内部用数组存储，对客户端隐藏） */
    static class BookShelf implements Aggregate<String> {
        private final String[] books;
        private int size = 0;

        BookShelf(int capacity) { this.books = new String[capacity]; }

        public void addBook(String book) {
            if (size >= books.length) throw new IllegalStateException("书架已满");
            books[size++] = book;
        }

        public int size() { return size; }

        /** 返回一个能顺序遍历书架的迭代器 */
        @Override
        public Iterator<String> iterator() {
            return new BookShelfIterator(0, 1); // 从 0 开始，步长 +1
        }

        /** 同一集合还能提供另一种遍历策略：倒序迭代 */
        public Iterator<String> reverseIterator() {
            return new BookShelfIterator(size - 1, -1); // 从末尾开始，步长 -1
        }

        /** ConcreteIterator：作为内部类，可直接访问书架的私有数组 */
        private class BookShelfIterator implements Iterator<String> {
            private int index;   // 迭代游标，与集合本身解耦
            private final int step; // 步长：+1 正序，-1 倒序

            BookShelfIterator(int start, int step) {
                this.index = start;
                this.step = step;
            }

            @Override public boolean hasNext() {
                return step > 0 ? index < size : index >= 0;
            }

            @Override public String next() {
                if (!hasNext()) throw new java.util.NoSuchElementException("已到书架末尾");
                String book = books[index];
                index += step;
                return book;
            }
        }
    }

    public static void main(String[] args) {
        BookShelf shelf = new BookShelf(5);
        shelf.addBook("《设计模式》");
        shelf.addBook("《Effective Java》");
        shelf.addBook("《重构》");

        // 方式一：显式使用迭代器，不接触底层数组
        System.out.println("=== 正序遍历 ===");
        Iterator<String> it = shelf.iterator();
        while (it.hasNext()) {
            System.out.println("  " + it.next());
        }

        // 方式二：同一聚合，换一个迭代器即可改变遍历策略
        System.out.println("\n=== 倒序遍历 ===");
        Iterator<String> reverseIt = shelf.reverseIterator();
        while (reverseIt.hasNext()) {
            System.out.println("  " + reverseIt.next());
        }

        // 练习：让 BookShelf 实现 java.lang.Iterable，用 for(String s : shelf) 遍历
    }
}
