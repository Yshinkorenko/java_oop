package gui;

import factory.Delays;
import threadpool.ThreadPool;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.atomic.AtomicInteger;

public class FactoryUI {
    private JFrame frame;

    private final JLabel bodyLabel = new JLabel("0");
    private final JLabel motorLabel = new JLabel("0");
    private final JLabel accessoryLabel = new JLabel("0");
    private final JLabel autoLabel = new JLabel("0");
    private final JLabel queueLabel = new JLabel("0");

    public void build(Delays delays, Runnable onClose) {
        frame = new JFrame("MiracleFactory — эмулятор");
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                onClose.run();
            }
        });

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.gridx = 0;
        c.gridy = 0;
        c.anchor = GridBagConstraints.WEST;

        p.add(new JLabel("Кузова на складе:"), c);
        c.gridx = 1;
        p.add(bodyLabel, c);

        c.gridx = 0;
        c.gridy++;
        p.add(new JLabel("Двигатели на складе:"), c);
        c.gridx = 1;
        p.add(motorLabel, c);

        c.gridx = 0;
        c.gridy++;
        p.add(new JLabel("Аксессуары на складе:"), c);
        c.gridx = 1;
        p.add(accessoryLabel, c);

        c.gridx = 0;
        c.gridy++;
        p.add(new JLabel("Готовые авто на складе:"), c);
        c.gridx = 1;
        p.add(autoLabel, c);

        c.gridx = 0;
        c.gridy++;
        p.add(new JLabel("Очередь задач (ThreadPool):"), c);
        c.gridx = 1;
        p.add(queueLabel, c);

        c.gridx = 0;
        c.gridy++;
        c.gridwidth = 2;
        p.add(new JSeparator(), c);
        c.gridwidth = 1;

        addSliderRow(p, c, "Скорость поставщика кузовов (мс)", delays.body);
        addSliderRow(p, c, "Скорость поставщика двигателей (мс)", delays.motor);
        addSliderRow(p, c, "Скорость поставщика аксессуаров (мс)", delays.accessory);
        addSliderRow(p, c, "Скорость дилеров (мс)", delays.dealer);

        frame.setContentPane(p);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void addSliderRow(JPanel p, GridBagConstraints c, String label, AtomicInteger bound) {
        c.gridx = 0;
        c.gridy++;
        p.add(new JLabel(label), c);

        c.gridx = 1;
        JSlider s = new JSlider(50, 2000, bound.get());
        s.setMajorTickSpacing(500);
        s.setMinorTickSpacing(50);
        s.setPaintTicks(true);
        s.setPaintLabels(true);
        s.addChangeListener(ev -> bound.set(((JSlider) ev.getSource()).getValue()));
        p.add(s, c);
    }

    public void setBodyCount(int v) {
        SwingUtilities.invokeLater(() -> bodyLabel.setText(Integer.toString(v)));
    }

    public void setMotorCount(int v) {
        SwingUtilities.invokeLater(() -> motorLabel.setText(Integer.toString(v)));
    }

    public void setAccessoryCount(int v) {
        SwingUtilities.invokeLater(() -> accessoryLabel.setText(Integer.toString(v)));
    }

    public void setAutoCount(int v) {
        SwingUtilities.invokeLater(() -> autoLabel.setText(Integer.toString(v)));
    }

    public void bindQueue(ThreadPool pool) {
        new javax.swing.Timer(300, e -> queueLabel.setText(Integer.toString(pool.getQueueSize()))).start();
    }
}
