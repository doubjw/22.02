import java.util.ArrayList;
import java.util.List;
import java.io.FileWriter;
import java.io.IOException;

interface Observer
{
    void update(ServerMonitor server);
}

interface Subject
{
    void attach(Observer o);
    void detach(Observer o);
    void notifyObservers();
}

class ServerMonitor implements Subject
{
    private List<Observer> observers;
    private String name;
    private double cpuLoad;
    private double memoryUsage;
    private String status;

    public ServerMonitor(String name)
    {
        this.name = name;
        this.observers = new ArrayList<>();
    }

    public String getName() { return name; }
    public double getCpuLoad() { return cpuLoad; }
    public double getMemoryUsage() { return memoryUsage; }
    public String getStatus() { return status; }

    public void setServerData(double cpuLoad, double memoryUsage, String status)
    {
        this.cpuLoad = cpuLoad;
        this.memoryUsage = memoryUsage;
        this.status = status;
        notifyObservers();
    }

    @Override
    public void attach(Observer o)
    {
        if (o != null && !observers.contains(o))
        {
            observers.add(o);
        }
    }

    @Override
    public void detach(Observer o)
    {
        observers.remove(o);
    }

    @Override
    public void notifyObservers()
    {
        for (Observer o : observers)
        {
            o.update(this);
        }
    }
}

class EmailAlert implements Observer
{
    @Override
    public void update(ServerMonitor server)
    {
        if (server.getCpuLoad() > 85.0)
        {
            System.out.println("📧 Email to admin@company.com: Server " + server.getName() + " CPU overload: " + server.getCpuLoad() + "%");
        }
    }
}

class SMSAlert implements Observer
{
    @Override
    public void update(ServerMonitor server)
    {
        if ("OFFLINE".equals(server.getStatus()))
        {
            System.out.println("📱 SMS to +7-999-123-45-67: Server " + server.getName() + " is DOWN!");
        }
    }
}

class DashboardLogger implements Observer
{
    @Override
    public void update(ServerMonitor server)
    {
        String json = String.format("{\"name\":\"%s\",\"cpu\":%.1f,\"memory\":%.1f,\"status\":\"%s\"}",
                server.getName(), server.getCpuLoad(), server.getMemoryUsage(), server.getStatus());
        System.out.println("📊 Dashboard: " + json);
    }
}

class PerformanceRecorder implements Observer
{
    @Override
    public void update(ServerMonitor server)
    {
        try (FileWriter writer = new FileWriter("metrics.csv", true)) {
            writer.write(server.getName() + "," + server.getCpuLoad() + "\n");
        }
        catch (IOException e)
        {
            System.out.println("Ошибка записи в файл: " + e.getMessage());
        }
    }
}

public class Main
{
    public static void main(String[] args)
    {
        System.out.println("Запуск системы мониторинга...");

        ServerMonitor server = new ServerMonitor("web-server-01");

        Observer email = new EmailAlert();
        Observer sms = new SMSAlert();
        Observer dashboard = new DashboardLogger();
        Observer recorder = new PerformanceRecorder();

        server.attach(email);
        server.attach(sms);
        server.attach(dashboard);
        server.attach(recorder);
        System.out.println("Добавлены наблюдатели: EmailAlert, SMSAlert, DashboardLogger, PerformanceRecorder\n");

        System.out.println("[ИЗМЕНЕНИЕ] Сервер 'web-server-01' CPU: 92.0%");
        server.setServerData(92.0, 45.0, "ONLINE");

        System.out.println("\n[ИЗМЕНЕНИЕ] Сервер 'web-server-01' статус: OFFLINE");
        server.setServerData(92.0, 45.0, "OFFLINE");
        System.out.println("\nEmailAlert отписался от уведомлений.");
        server.detach(email); // Демонстрация отписки

        System.out.println("[ИЗМЕНЕНИЕ] Сервер 'web-server-01' CPU: 95.0%");
        server.setServerData(95.0, 45.0, "OFFLINE");
    }
}