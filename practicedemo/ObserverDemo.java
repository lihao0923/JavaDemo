/**
 * ============================================================================
 * 19. 观察者模式 (Observer Pattern) —— 行为型模式
 * ============================================================================
 * 【定义】定义对象间的一种一对多依赖关系，
 *         当一个对象状态发生改变时，所有依赖于它的对象都会得到通知并自动更新。
 * 【适用场景】气象站推送天气、GUI 事件监听、消息队列订阅/发布、
 *             Spring 事件机制（ApplicationEvent）、Vue/React 响应式原理。
 * 【角色】
 *   - Subject：被观察者/主题，提供注册、注销、通知方法
 *   - ConcreteSubject：具体主题，状态变化时通知观察者
 *   - Observer：观察者接口，定义 update()
 *   - ConcreteObserver：具体观察者，收到通知后自行处理
 * 【推模型 vs 拉模型】
 *   推模型：update 直接传入新状态（本例）；拉模型：update 传入 Subject 引用，观察者自己取。
 * 【优点】主题与观察者解耦；支持广播通信；动态增删订阅者。
 * 【缺点】观察者过多时通知开销大；循环依赖可能导致递归调用；
 *         Java 自带的 java.util.Observer 自 JDK 9 起已标记为 Deprecated。
 * ============================================================================
 */
public class ObserverDemo {

    /** Observer：观察者接口 */
    interface Observer {
        void update(float temperature, float humidity);
    }

    /** Subject：主题接口 */
    interface Subject {
        void attach(Observer observer);   // 订阅
        void detach(Observer observer);   // 取消订阅
        void notifyObservers();           // 广播通知
    }

    /** ConcreteSubject：气象站 */
    static class WeatherStation implements Subject {
        private final java.util.List<Observer> observers = new java.util.ArrayList<>();
        private float temperature;
        private float humidity;

        @Override public void attach(Observer o) { observers.add(o); }
        @Override public void detach(Observer o) { observers.remove(o); }

        @Override
        public void notifyObservers() {
            for (Observer o : observers) {
                o.update(temperature, humidity);
            }
        }

        /** 气象数据变化时主动触发通知 */
        public void setMeasurements(float temperature, float humidity) {
            this.temperature = temperature;
            this.humidity = humidity;
            notifyObservers();
        }
    }

    /** ConcreteObserver A：手机 App 显示 */
    static class PhoneDisplay implements Observer {
        private final String name;
        PhoneDisplay(String name) { this.name = name; }
        @Override
        public void update(float temp, float humidity) {
            System.out.println("[" + name + "] 手机推送：温度 " + temp + "℃，湿度 " + humidity + "%");
        }
    }

    /** ConcreteObserver B：公告板显示 */
    static class BulletinBoard implements Observer {
        @Override
        public void update(float temp, float humidity) {
            System.out.println("[公告板] 当前天气：温度 " + temp + "℃，湿度 " + humidity + "%");
        }
    }

    public static void main(String[] args) {
        WeatherStation station = new WeatherStation();
        Observer phone = new PhoneDisplay("小明手机");
        Observer board = new BulletinBoard();

        station.attach(phone);
        station.attach(board);

        System.out.println("=== 第一次气象更新 ===");
        station.setMeasurements(26.5f, 60);

        System.out.println("\n=== 小明取消订阅后再次更新 ===");
        station.detach(phone);
        station.setMeasurements(30.0f, 45);
    }
}
