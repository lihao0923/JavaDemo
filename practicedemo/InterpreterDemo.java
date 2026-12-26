/**
 * ============================================================================
 * 15. 解释器模式 (Interpreter Pattern) —— 行为型模式
 * ============================================================================
 * 【定义】给定一门语言，定义它的文法的一种表示，并定义一个解释器，
 *         使用该解释器来解释语言中的句子。
 * 【适用场景】简单表达式求值（SQL 条件、规则引擎）、正则表达式、
 *             配置文件语法解析、数学公式计算。
 * 【角色】
 *   - AbstractExpression：抽象表达式，声明 interpret(context)
 *   - TerminalExpression：终结符表达式（数字、变量），不可再分
 *   - NonterminalExpression：非终结符表达式（加号、减号），组合子表达式
 *   - Context：上下文，存放解释所需的外部信息（如变量值表）
 * 【优点】易扩展文法（新增运算符只需新增非终结符表达式类）；实现简单。
 * 【缺点】文法复杂时类会急剧膨胀；执行效率较低；实际项目多用 ANTLR 等解析器生成器。
 * 【练习示例】解释简单整数加减表达式，支持变量，例如 "7 + 3 - 2"、"x + 5"
 * ============================================================================
 */
public class InterpreterDemo {

    /** Context：上下文，保存变量值（外部信息不写死在表达式树里） */
    static class Context {
        private final java.util.Map<String, Integer> variables = new java.util.HashMap<>();

        public Context set(String name, int value) {
            variables.put(name, value);
            return this;
        }

        public int get(String name) {
            if (!variables.containsKey(name)) {
                throw new IllegalArgumentException("未定义变量：" + name);
            }
            return variables.get(name);
        }
    }

    /** AbstractExpression：表达式接口 */
    interface Expression {
        int interpret(Context ctx);
    }

    /** TerminalExpression：终结符 —— 数字字面量 */
    static class NumberExpression implements Expression {
        private final int value;
        NumberExpression(int value) { this.value = value; }
        @Override public int interpret(Context ctx) { return value; }
        @Override public String toString() { return String.valueOf(value); }
    }

    /** TerminalExpression：终结符 —— 变量引用，从上下文中取值 */
    static class VariableExpression implements Expression {
        private final String name;
        VariableExpression(String name) { this.name = name; }
        @Override public int interpret(Context ctx) { return ctx.get(name); }
        @Override public String toString() { return name; }
    }

    /** NonterminalExpression：非终结符 —— 二元加减运算 */
    static class BinaryExpression implements Expression {
        private final Expression left, right;
        private final char operator;

        BinaryExpression(Expression left, Expression right, char operator) {
            this.left = left;
            this.right = right;
            this.operator = operator;
        }

        @Override
        public int interpret(Context ctx) {
            int l = left.interpret(ctx);
            int r = right.interpret(ctx);
            return switch (operator) {
                case '+' -> l + r;
                case '-' -> l - r;
                default -> throw new IllegalArgumentException("未知运算符：" + operator);
            };
        }

        @Override public String toString() {
            return "(" + left + " " + operator + " " + right + ")";
        }
    }

    /** 简易语法分析器：把字符串解析为表达式树（左结合） */
    static class ExpressionParser {
        public Expression parse(String text) {
            String source = text.replaceAll("\\s+", "");
            int pos = 0;

            // 先解析第一个终结符（数字或变量名）
            Expression expr = readTerminal(source, pos);
            pos = endOfTerminal(source, pos);

            // 循环读取 "运算符 + 终结符"，不断把已有表达式作为左子树
            while (pos < source.length()) {
                char op = source.charAt(pos++);
                if (op != '+' && op != '-') {
                    throw new IllegalArgumentException("不支持的运算符：" + op);
                }
                Expression right = readTerminal(source, pos);
                pos = endOfTerminal(source, pos);
                expr = new BinaryExpression(expr, right, op);
            }
            return expr;
        }

        /** 读取一个终结符：连续数字为 NumberExpression，否则为 VariableExpression */
        private Expression readTerminal(String s, int start) {
            if (start >= s.length()) throw new IllegalArgumentException("缺少操作数");
            if (Character.isDigit(s.charAt(start))) {
                int end = start;
                while (end < s.length() && Character.isDigit(s.charAt(end))) end++;
                return new NumberExpression(Integer.parseInt(s.substring(start, end)));
            }
            return new VariableExpression(String.valueOf(s.charAt(start)));
        }

        private int endOfTerminal(String s, int start) {
            int end = start;
            if (end < s.length() && Character.isDigit(s.charAt(end))) {
                while (end < s.length() && Character.isDigit(s.charAt(end))) end++;
            } else {
                end++; // 单字符变量名
            }
            return end;
        }
    }

    public static void main(String[] args) {
        ExpressionParser parser = new ExpressionParser();
        Context ctx = new Context().set("x", 10).set("y", 4);

        for (String text : new String[]{"7 + 3 - 2", "100 - 40 + 5", "x + y - 3", "8"}) {
            Expression tree = parser.parse(text);
            System.out.println(text + "  →  语法树 " + tree + "  =  " + tree.interpret(ctx));
        }
    }
}
