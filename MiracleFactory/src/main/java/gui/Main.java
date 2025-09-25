package gui;

import factory.Accessory;
import factory.AssemblerTask;
import factory.Auto;
import factory.Body;
import factory.Config;
import factory.Controller;
import factory.Dealer;
import factory.Delays;
import factory.Motor;
import factory.SaleLogger;
import factory.Storage;
import factory.SupplierBase;
import threadpool.ThreadPool;

import javax.swing.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Main {
    private final List<Thread> threads = new ArrayList<>();
    private final List<SupplierBase<?>> suppliers = new ArrayList<>();
    private final List<Dealer> dealers = new ArrayList<>();

    private ThreadPool pool;
    private Controller controller;
    private SaleLogger logger;

    private Storage<Body> bodyStorage;
    private Storage<Motor> motorStorage;
    private Storage<Accessory> accessoryStorage;
    private Storage<Auto> autoStorage;

    private final FactoryUI ui = new FactoryUI();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().start());
    }

    private void start() {
        Config cfg = new Config();

        int bodyCap = cfg.getInt("StorageBodySize", 50);
        int motorCap = cfg.getInt("StorageMotorSize", 50);
        int accCap = cfg.getInt("StorageAccessorySize", 100);
        int autoCap = cfg.getInt("StorageAutoSize", 50);

        bodyStorage = new Storage<>(bodyCap);
        motorStorage = new Storage<>(motorCap);
        accessoryStorage = new Storage<>(accCap);
        autoStorage = new Storage<>(autoCap);

        pool = new ThreadPool(cfg.getInt("Workers", 4));

        controller = new Controller(
                autoStorage, bodyStorage, motorStorage, accessoryStorage,
                pool, cfg.getDouble("AutoTargetRatio", 0.6)
        );

        boolean logEnabled = cfg.getBool("LogSale", true);
        String logFile = cfg.get("LogFile", "factory-sales.log");
        try {
            logger = logEnabled ? new SaleLogger(new File(logFile)) : new SaleLogger();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                    null,
                    "Cannot open log file: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            logger = new SaleLogger();
        }

        Delays delays = new Delays(
                cfg.getInt("SupplierBodyDelay", 400),
                cfg.getInt("SupplierMotorDelay", 500),
                cfg.getInt("SupplierAccessoryDelay", 200),
                cfg.getInt("DealerDelay", 800)
        );

        int bodySup = cfg.getInt("BodySuppliers", 1);
        int motorSup = cfg.getInt("MotorSuppliers", 1);
        int accSup = cfg.getInt("AccessorySuppliers", 3);

        for (int i = 0; i < bodySup; i++) {
            suppliers.add(new SupplierBase<>(bodyStorage, Body::new, delays.body){});
        }
        for (int i = 0; i < motorSup; i++) {
            suppliers.add(new SupplierBase<>(motorStorage, Motor::new, delays.motor){});
        }
        for (int i = 0; i < accSup; i++) {
            suppliers.add(new SupplierBase<>(accessoryStorage, Accessory::new, delays.accessory){});
        }

        int dealersCount = cfg.getInt("Dealers", 3);
        for (int i = 0; i < dealersCount; i++) {
            dealers.add(new Dealer(i + 1, autoStorage, delays.dealer, logger, controller));
        }


        ui.build(delays, this::shutdown);
        bodyStorage.setOnSizeChange(ui::setBodyCount);
        motorStorage.setOnSizeChange(ui::setMotorCount);
        accessoryStorage.setOnSizeChange(ui::setAccessoryCount);
        autoStorage.setOnSizeChange(ui::setAutoCount);
        ui.bindQueue(pool);

        Thread controllerThread = new Thread(controller, "Controller");
        controllerThread.setDaemon(true);
        controllerThread.start();
        threads.add(controllerThread);

        for (int i = 0; i < suppliers.size(); i++) {
            Thread t = new Thread(suppliers.get(i), "Supplier-" + (i + 1));
            t.setDaemon(true);
            t.start();
            threads.add(t);
        }

        for (int i = 0; i < dealers.size(); i++) {
            Thread t = new Thread(dealers.get(i), "Dealer-" + (i + 1));
            t.setDaemon(true);
            t.start();
            threads.add(t);
        }


        controller.notifyCarSold();
    }

    private void shutdown() {
        for (Dealer d : dealers) d.stop();
        for (SupplierBase<?> s : suppliers) s.stop();
        controller.stop();
        pool.shutdownNow();
        logger.close();
    }
}
