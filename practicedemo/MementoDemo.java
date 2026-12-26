/**
 * ============================================================================
 * 18. 备忘录模式 (Memento Pattern) —— 行为型模式
 * ============================================================================
 * 【定义】在不破坏封装性的前提下，捕获一个对象的内部状态，
 *         并在该对象之外保存这个状态，以便之后恢复到原先的状态。
 * 【适用场景】文本编辑器撤销/重做（Undo/Redo）、游戏存档、
 *             数据库事务回滚、浏览器表单恢复。
 * 【角色】
 *   - Originator：原发器，创建备忘录并用备忘录恢复自身状态
 *   - Memento：备忘录，存储原发器的内部状态（对外部不可见）
 *   - Caretaker：负责人，保存备忘录列表，但不修改/读取其内容
 * 【优点】状态保存与业务对象解耦；封装性好，外部看不到内部细节。
 * 【缺点】状态很大或保存频繁时内存开销高；需考虑备忘录的生命周期管理。
 * ============================================================================
 */
public class MementoDemo {

    /** Memento：备忘录 —— 用不可变对象保存状态快照 */
    static class TextMemento {
        private final String text;        // 内部状态
        private final int cursorPosition;

        private TextMemento(String text, int cursorPosition) {
            this.text = text;
            this.cursorPosition = cursorPosition;
        }
        // 不提供公开 setter，保证快照不可篡改
    }

    /** Originator：原发器 —— 文本编辑器 */
    static class TextEditor {
        private String text = "";
        private int cursorPosition = 0;

        public void write(String content) {
            text += content;
            cursorPosition = text.length();
            System.out.println("写入后内容：" + text);
        }

        public void setCursor(int pos) {
            this.cursorPosition = pos;
        }

        /** 创建当前状态的快照 */
        public TextMemento save() {
            System.out.println("  [保存快照]");
            return new TextMemento(text, cursorPosition);
        }

        /** 从快照恢复状态 */
        public void restore(TextMemento memento) {
            this.text = memento.text;
            this.cursorPosition = memento.cursorPosition;
            System.out.println("恢复到：" + text + "（光标=" + cursorPosition + "）");
        }

        public String getText() { return text; }
    }

    /** Caretaker：负责人 —— 管理快照栈，支持多次撤销 */
    static class History {
        private final java.util.Deque<TextMemento> stack = new java.util.ArrayDeque<>();

        public void push(TextMemento memento) { stack.push(memento); }

        /** 撤销：弹出最近一次快照 */
        public TextMemento pop() {
            if (stack.isEmpty()) return null;
            return stack.pop();
        }
    }

    public static void main(String[] args) {
        TextEditor editor = new TextEditor();
        History history = new History();

        history.push(editor.save());          // 变更前先保存空文档
        editor.write("Hello");
        history.push(editor.save());          // 变更前先保存 "Hello"
        editor.write(" World");               // 当前为 "Hello World"

        System.out.println("\n--- 第一次撤销：回到 \"Hello\" ---");
        editor.restore(history.pop());

        System.out.println("\n--- 第二次撤销：回到初始空文档 ---");
        editor.restore(history.pop());
    }
}
