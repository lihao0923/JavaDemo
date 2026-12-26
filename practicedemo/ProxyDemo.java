/**
 * ============================================================================
 * 12. 代理模式 (Proxy Pattern) —— 结构型模式
 * ============================================================================
 * 【定义】为其他对象提供一种代理，以控制对这个对象的访问。
 * 【适用场景】AOP 日志/事务/权限校验、远程调用 RPC 存根、
 *             延迟加载（虚拟代理）、Spring 的 JDK 动态代理与 CGLIB 代理。
 * 【角色】
 *   - Subject：抽象主题接口（真实主题与代理共同实现）
 *   - RealSubject：真实主题，真正执行业务逻辑
 *   - Proxy：代理类，持有真实主题引用，在调用前后做增强
 * 【常见类型】
 *   - 静态代理：代理类编写期确定，一个真实类对应一个代理类
 *   - 动态代理：运行时用 Proxy.newProxyInstance 生成代理类（JDK 动态代理）
 * 【对比装饰器】装饰器重在「增强功能」，代理重在「控制访问」（权限/日志/事务）。
 * ============================================================================
 */
public class ProxyDemo {

    /** Subject：业务接口 */
    public interface UserService {
        void addUser(String name);
        void deleteUser(String name);
    }

    /** RealSubject：真实业务实现 */
    static class UserServiceImpl implements UserService {
        @Override public void addUser(String name) {
            System.out.println("  → 真实业务：新增用户 " + name);
        }
        @Override public void deleteUser(String name) {
            System.out.println("  → 真实业务：删除用户 " + name);
        }
    }

    /** 静态代理：手写代理类，每个方法都要显式增强，代码重复 */
    static class StaticUserServiceProxy implements UserService {
        private final UserService target;

        StaticUserServiceProxy(UserService target) { this.target = target; }

        @Override public void addUser(String name) {
            checkPermission();
            target.addUser(name);
            log("addUser");
        }
        @Override public void deleteUser(String name) {
            checkPermission();
            target.deleteUser(name);
            log("deleteUser");
        }
        private void checkPermission() { System.out.println("[静态代理] 权限校验..."); }
        private void log(String method) { System.out.println("[静态代理] 记录日志：" + method); }
    }

    /** JDK 动态代理：一个 InvocationHandler 可代理任意接口的所有方法 */
    static class LogInvocationHandler implements java.lang.reflect.InvocationHandler {
        private final Object target; // 被代理的真实对象

        LogInvocationHandler(Object target) { this.target = target; }

        @Override
        public Object invoke(Object proxy, java.lang.reflect.Method method, Object[] args)
                throws Throwable {
            System.out.println("[动态代理] 调用前：方法=" + method.getName()
                    + "，参数=" + java.util.Arrays.toString(args));
            long start = System.currentTimeMillis();
            try {
                // 反射调用真实对象的方法
                return method.invoke(target, args);
            } finally {
                System.out.println("[动态代理] 调用后：耗时="
                        + (System.currentTimeMillis() - start) + "ms");
            }
        }
    }

    /** 动态代理工厂 */
    static class ProxyFactory {
        @SuppressWarnings("unchecked")
        public static <T> T getProxy(T target) {
            return (T) java.lang.reflect.Proxy.newProxyInstance(
                    target.getClass().getClassLoader(),   // 类加载器
                    target.getClass().getInterfaces(),    // 要代理的接口列表
                    new LogInvocationHandler(target));    // 方法拦截器
        }
    }

    public static void main(String[] args) {
        UserService real = new UserServiceImpl();

        System.out.println("=== 静态代理 ===");
        UserService staticProxy = new StaticUserServiceProxy(real);
        staticProxy.addUser("Alice");

        System.out.println("\n=== JDK 动态代理 ===");
        UserService dynamicProxy = ProxyFactory.getProxy(real);
        dynamicProxy.addUser("Bob");
        dynamicProxy.deleteUser("Alice");

        // 注意：JDK 动态代理要求目标类实现接口；若没有接口，可用 CGLIB/ByteBuddy 生成子类代理。
    }
}
