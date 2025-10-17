// WeatherObserverDemo.java
import java.util.ArrayList;
import java.util.List;

// Интерфейс наблюдателя
interface IObserver {
    void update(float temperatureCelsius);
}

// Интерфейс субъекта
interface ISubject {
    void registerObserver(IObserver observer);
    void removeObserver(IObserver observer);
    void notifyObservers();
}

// Конкретный субъект — метеостанция
class WeatherStation implements ISubject {
    private final List<IObserver> observers = new ArrayList<>();
    private Float temperatureCelsius = null;

    @Override
    public void registerObserver(IObserver observer) {
        if (observer == null) throw new IllegalArgumentException("observer == null");
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(IObserver observer) {
        if (!observers.remove(observer)) {
            System.out.println("[Warning] Попытка удалить наблюдателя, которого нет в списке.");
        }
    }

    @Override
    public void notifyObservers() {
        if (temperatureCelsius == null) return;
        for (IObserver o : new ArrayList<>(observers)) { // защищаем от ConcurrentModification
            try {
                o.update(temperatureCelsius);
            } catch (Exception ex) {
                System.out.println("[Error] Ошибка при уведомлении наблюдателя: " + ex.getMessage());
            }
        }
    }

    // Установить температуру и уведомить
    public void setTemperature(Float newTemp) {
        if (newTemp == null) {
            System.out.println("Неверные данные температуры (null) — уведомление не отправлено.");
            return;
        }
        System.out.println("WeatherStation: температура обновлена -> " + newTemp + "°C");
        this.temperatureCelsius = newTemp;
        notifyObservers();
    }
}

// Конкретные наблюдатели
class MobileDisplay implements IObserver {
    private final String name;
    public MobileDisplay(String name) { this.name = name; }
    @Override
    public void update(float temperatureCelsius) {
        System.out.println("[Mobile] " + name + " показывает " + temperatureCelsius + "°C");
    }
}

class DigitalBillboard implements IObserver {
    private final String location;
    public DigitalBillboard(String location) { this.location = location; }
    @Override
    public void update(float temperatureCelsius) {
        System.out.println("[Billboard] " + location + " — текущая t = " + temperatureCelsius + "°C (обновлённое табло)");
    }
}

class EmailNotifier implements IObserver {
    private final String email;
    public EmailNotifier(String email) { this.email = email; }
    @Override
    public void update(float temperatureCelsius) {
        System.out.println("[Email] Отправлено письмо на " + email + ": температура " + temperatureCelsius + "°C");
    }
}

class SoundAlarm implements IObserver {
    private final String id;
    public SoundAlarm(String id) { this.id = id; }
    @Override
    public void update(float temperatureCelsius) {
        if (temperatureCelsius > 35.0f) {
            System.out.println("[Alarm " + id + "] Внимание! Высокая температура: " + temperatureCelsius + "°C — включаю сирену!");
        } else {
            System.out.println("[Alarm " + id + "] Температура " + temperatureCelsius + "°C — состояние нормально.");
        }
    }
}

// Демонстрация работы
public class Main {
    public static void main(String[] args) {
        WeatherStation station = new WeatherStation();

        IObserver mobile = new MobileDisplay("МобПриложение v1");
        IObserver billboard = new DigitalBillboard("Центральная площадь");
        IObserver email = new EmailNotifier("alerts@example.com");
        IObserver alarm = new SoundAlarm("A1");

        // Регистрация наблюдателей
        station.registerObserver(mobile);
        station.registerObserver(billboard);
        station.registerObserver(email);
        station.registerObserver(alarm);

        System.out.println("=== Первое обновление ===");
        station.setTemperature(22.5f);

        System.out.println("\n=== Второе обновление ===");
        station.setTemperature(36.2f);

        // Удаляем email-уведомления
        System.out.println("\n=== Удаляем EmailNotifier и обновляем ===");
        station.removeObserver(email);

        station.setTemperature(28.0f);

        // Попытка удаления несуществующего наблюдателя
        System.out.println("\n=== Пробуем удалить снова (должно предупредить) ===");
        station.removeObserver(email);

        // Некорректные данные
        System.out.println("\n=== Попытка установить некорректную температуру (null) ===");
        station.setTemperature(null);
    }
}
