package chatclient.gui;

import chatclient.ChatClient;

import chatclient.Models;

import javax.swing.*;

import java.awt.*;

import java.awt.event.*;

import java.awt.image.BufferedImage;

import javax.imageio.ImageIO;

import java.io.*;

import java.nio.file.Files;

import java.util.HashMap;

import java.util.Map;

public class ChatWindow extends JFrame {

    private final JLabel userLabel = new JLabel("");

    private final DefaultListModel<String> convModel = new DefaultListModel<>();

    private final JList<String> convList = new JList<>(convModel);

    private final JPanel cards = new JPanel(new CardLayout());

    private final java.util.Map<String, Integer> unread = new java.util.HashMap<>();

    private static final String COMMON_KEY = "common";

    private final JTextField commonInput = new JTextField();

    private final JButton commonSendBtn = new JButton("Отправить");

    private final JButton attachBtn = new JButton("📎 Файл");

    private final MessageView commonView = new MessageView();

    private final Map<String, PrivatePanel> privPanels = new HashMap<>();

    private ChatClient client;

    private String myName;

    private String lastPresenceText = null;

    public ChatWindow() {

        super("ChatApp");

        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setSize(900, 600);

        setLocationRelativeTo(null);

        JPanel header = new JPanel(new BorderLayout());

        userLabel.setHorizontalAlignment(SwingConstants.CENTER);

        userLabel.setFont(userLabel.getFont().deriveFont(Font.BOLD, 16f));

        header.add(userLabel, BorderLayout.CENTER);

        JButton hbPm = new JButton("ЛС…");

        hbPm.addActionListener(e -> choosePeerAndOpen());

        header.add(hbPm, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        convList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        convList.setCellRenderer(new javax.swing.DefaultListCellRenderer() {

            @Override public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {

                java.awt.Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

                String label = String.valueOf(value);

                int cnt = unread.getOrDefault(label, 0);

                String base = label;

                setText(cnt > 0 ? base + "  (" + cnt + ")" : base);

                setFont(getFont().deriveFont(cnt>0 ? java.awt.Font.BOLD : java.awt.Font.PLAIN));

                return c;

            }

    }
);

convList.setFixedCellHeight(28);

convList.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

JPanel left = new JPanel(new BorderLayout(6, 6));

left.add(new JLabel("  Чаты"), BorderLayout.NORTH);

left.add(new JScrollPane(convList), BorderLayout.CENTER);

JButton newPmBtn = new JButton("ЛС…");

newPmBtn.addActionListener(e -> choosePeerAndOpen());

left.add(newPmBtn, BorderLayout.SOUTH);

add(left, BorderLayout.WEST);

left.setPreferredSize(new Dimension(200, 600));

JPanel commonCard = new JPanel(new BorderLayout(6, 6));

commonCard.add(commonView.panel, BorderLayout.CENTER);

JPanel bottom = new JPanel(new BorderLayout(6, 6));

bottom.add(commonInput, BorderLayout.CENTER);

JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));

right.add(attachBtn);
right.add(commonSendBtn);

bottom.add(right, BorderLayout.EAST);

commonCard.add(bottom, BorderLayout.SOUTH);

cards.add(commonCard, COMMON_KEY);

add(cards, BorderLayout.CENTER);

convModel.addElement("Общий");

commonSendBtn.addActionListener(e -> sendTextToCommon());

commonInput.addActionListener(e -> sendTextToCommon());

attachBtn.addActionListener(e -> sendFileToCommon());

convList.addListSelectionListener(e -> {
    if (!e.getValueIsAdjusting()) {
        switchTo(convList.getSelectedValue());

    }

}
);

convList.setSelectedIndex(0);

}

public void connect() {

    LoginDialog dlg = new LoginDialog(this);
    dlg.setVisible(true);

    if (!dlg.ok) System.exit(0);

    try {

        String host = dlg.tfHost.getText().trim();

        int port = Integer.parseInt(dlg.tfPort.getText().trim());

        client = new ChatClient(host, port,
        this::onEvent, this::onSystem);

        client.connect(dlg.tfName.getText().trim(), "SWING");

        myName = client.getMyName();

        userLabel.setText("Вы: " + myName);

    }

catch (Exception ex) {
    JOptionPane.showMessageDialog(this, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
    System.exit(1);

}

}

private void onSystem(String s) {

}

private void onEvent(Models.IncomingItem it) {

    SwingUtilities.invokeLater(() -> {

        if ("userlogin".equals(it.kind)) {
            String msg = it.from + " теперь в тусовке";
            if (!msg.equals(lastPresenceText)) {
                commonView.addText("", msg);
                addUnread("Общий");
                lastPresenceText = msg;

            }
        return;

    }

if ("userlogout".equals(it.kind)) {
    return;

}

if ("privmsg".equals(it.kind) || "privfile".equals(it.kind)) {

    String me = client.getMyName();

    String peer = (it.from != null && !it.from.equals(me)) ? it.from : it.to;

    if (peer == null) peer = "(unknown)";

    ensurePrivate(peer);

    PrivatePanel pp = privPanels.get(peer);

    pp.view.addItem(it);

    addUnread("ЛС: " + peer);

}

else {

    commonView.addItem(it);

    addUnread("Общий");

}

}
);

}

private void sendTextToCommon() {

    String t = commonInput.getText().trim();
    if (t.isEmpty()) return;
    commonInput.setText("");

    try {
        client.sendText(t);

    }

catch (Exception e) {
    showError("Send failed: " + e.getMessage());

}

}

private void sendFileToCommon() {

    JFileChooser ch = new JFileChooser();

    if (ch.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {

        File f = ch.getSelectedFile();

        try {

            byte[] data = readAll(f);

            String mime = null;

            try {
                mime = java.nio.file.Files.probeContentType(f.toPath());

            }

        catch (IOException ignored) {

        }

    if (mime == null || mime.equals("application/octet-stream")) {

        String n = f.getName().toLowerCase();

        if (n.endsWith(".png")) mime = "image/png";

        else if (n.endsWith(".jpg")||n.endsWith(".jpeg")) mime = "image/jpeg";

        else if (n.endsWith(".gif")) mime = "image/gif";

        else if (n.endsWith(".bmp")) mime = "image/bmp";

        else if (n.endsWith(".webp")) mime = "image/webp";

        else mime = "application/octet-stream";

    }

client.sendFile(f.getName(), mime, data);

}

catch (Exception ex) {
    showError("File send failed: " + ex.getMessage());

}

}

}

private void switchTo(String label) {

    if (label == null) return;

    CardLayout cl = (CardLayout) cards.getLayout();

    if ("Общий".equals(label)) {

        cl.show(cards, COMMON_KEY);

        clearUnread("Общий");

        commonView.scrollToBottom();

    }

else if (label.startsWith("ЛС: ")) {

    String peer = label.substring(4);

    ensurePrivate(peer);

    cl.show(cards, "pm:" + peer);

    clearUnread("ЛС: " + peer);

    privPanels.get(peer).view.scrollToBottom();

}

}

private void addUnread(String label) {

    if (label == null) return;

    if (label.equals(convList.getSelectedValue())) return;

    unread.put(label, unread.getOrDefault(label, 0) + 1);

    convList.repaint();

}

private void clearUnread(String label) {

    if (label == null) return;

    if (unread.remove(label) != null) convList.repaint();

}

private void selectConversation(String label) {

    int idx = -1;

    for (int i=0;i<convModel.size();i++) {
        if (label.equals(convModel.get(i))) {
            idx=i;
            break;

        }

}

if (idx >= 0) convList.setSelectedIndex(idx);

}

private void ensurePrivate(String peer) {

    if (privPanels.containsKey(peer)) return;

    PrivatePanel p = new PrivatePanel(peer);

    privPanels.put(peer, p);

    cards.add(p.panel, "pm:" + peer);

    convModel.addElement("ЛС: " + peer);

}

private void choosePeerAndOpen() {

    String to = JOptionPane.showInputDialog(this, "Кому отправить ЛС? (ник)", "Личные сообщения", JOptionPane.QUESTION_MESSAGE);

    if (to == null || to.trim().isEmpty()) return;

    ensurePrivate(to.trim());

    selectConversation("ЛС: " + to.trim());

}

class PrivatePanel {

    final String peer;

    final JPanel panel = new JPanel(new BorderLayout(6, 6));

    final MessageView view = new MessageView();

    final JTextField input = new JTextField();

    final JButton send = new JButton("Отправить");

    final JButton attach = new JButton("📎 Файл");

    PrivatePanel(String peer) {

        this.peer = peer;

        panel.add(view.panel, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(6, 6));

        bottom.add(input, BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.add(attach);
        right.add(send);

        bottom.add(right, BorderLayout.EAST);

        panel.add(bottom, BorderLayout.SOUTH);

        send.addActionListener(e -> doSend());

        input.addActionListener(e -> doSend());

        attach.addActionListener(e -> doAttach());

    }

void doSend() {

    String t = input.getText().trim();
    if (t.isEmpty()) return;
    input.setText("");

    try {
        client.sendPrivate(peer, t);

    }

catch (Exception e) {
    showError("PM failed: "+e.getMessage());

}

}

void doAttach() {

    JFileChooser ch = new JFileChooser();

    if (ch.showOpenDialog(panel) == JFileChooser.APPROVE_OPTION) {

        File f = ch.getSelectedFile();

        try {

            byte[] data = readAll(f);

            String mime = null;

            try {
                mime = Files.probeContentType(f.toPath());

            }

        catch (IOException ignored) {

        }

    if (mime == null || mime.equals("application/octet-stream")) {

        String n = f.getName().toLowerCase();

        if (n.endsWith(".png")) mime = "image/png";

        else if (n.endsWith(".jpg")||n.endsWith(".jpeg")) mime = "image/jpeg";

        else if (n.endsWith(".gif")) mime = "image/gif";

        else if (n.endsWith(".bmp")) mime = "image/bmp";

        else if (n.endsWith(".webp")) mime = "image/webp";

        else mime = "application/octet-stream";

    }

client.sendPrivateFile(peer, f.getName(), mime, data);

}

catch (Exception ex) {
    showError("PM file failed: "+ex.getMessage());

}

}

}

}

class MessageView {

    final JPanel panel = new JPanel(new BorderLayout());

    final JPanel list = new JPanel();

    final JScrollPane scroll;

    final JPanel filler = new JPanel();

    MessageView() {

        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

        list.setBackground(Color.WHITE);

        filler.setOpaque(false);

        list.add(filler);

        scroll = new JScrollPane(list);

        scroll.setBorder(BorderFactory.createEmptyBorder());

        panel.add(scroll, BorderLayout.CENTER);

        scroll.getViewport().addComponentListener(new ComponentAdapter() {

            @Override public void componentResized(ComponentEvent e) {
                refreshFiller();

            }

    }
);

}

void addItem(Models.IncomingItem it) {

    if (it == null) return;

    JComponent bubble = renderItem(it);

    list.add(bubble);

    list.revalidate();

    refreshFiller();

    scrollToBottom();

}

void addText(String from, String text) {

    addItem(Models.IncomingItem.text(from, text));

}

void scrollToBottom() {

    SwingUtilities.invokeLater(() -> {

        JScrollBar bar = scroll.getVerticalScrollBar();

        bar.setValue(bar.getMaximum());

    }
);

}

private void refreshFiller() {

    SwingUtilities.invokeLater(() -> {

        int viewportH = scroll.getViewport().getHeight();

        int contentH = 0;

        for (Component c : list.getComponents()) {

            if (c == filler) continue;

            contentH += c.getPreferredSize().height;

        }

    int newH = Math.max(0, viewportH - contentH);

    Dimension d = new Dimension(1, newH);

    filler.setPreferredSize(d);

    filler.setMinimumSize(d);

    filler.setMaximumSize(new Dimension(Integer.MAX_VALUE, newH));

    list.revalidate();

}
);

}

private JComponent renderItem(Models.IncomingItem value) {

    boolean mine = (value.from != null && value.from.equals(myName));

    JPanel line = new JPanel();

    line.setLayout(new BoxLayout(line, BoxLayout.X_AXIS));

    line.setOpaque(false);

    BubblePanel p = new BubblePanel(mine ? new Color(209, 241, 255) : new Color(240, 242, 245));

    p.setLayout(new BorderLayout(8, 4));

    p.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

    JLabel lbl = new JLabel();

    p.add(lbl, BorderLayout.NORTH);

    JLabel img = new JLabel();

    p.add(img, BorderLayout.CENTER);

    switch (value.kind) {

        case "message":
        if (value.from == null || value.from.isEmpty()) {

            lbl.setText("<html><i>"+escape(value.text)+"</i></html>");

        }

    else {

        lbl.setText("<html><b>"+escape(value.from)+"</b>: "+escape(value.text)+"</html>");

    }

break;

case "file":
lbl.setText("<html><b>"+escape(value.from)+"</b> отправил файл: "+escape(value.filename)+" ("+escape(value.mime)+")</html>");

renderImageIfPossible(value, img);

attachFilePopup(p, value);

break;

case "privmsg":
lbl.setText("<html><b>"+escape(value.from)+" → "+(value.to==null?"?":escape(value.to))+"</b>: "+escape(value.text)+"</html>");

break;

case "privfile":
lbl.setText("<html><b>"+escape(value.from)+" → "+(value.to==null?"?":escape(value.to))+"</b> отправил файл: "+escape(value.filename)+" ("+escape(value.mime)+")</html>");

renderImageIfPossible(value, img);

attachFilePopup(p, value);

break;

case "userlogin":
lbl.setText("<html><i>"+escape(value.from)+" теперь в тусовке</i></html>");

break;

case "userlogout":
lbl.setText("<html><i>"+escape(value.from)+" покинул тусовку</i></html>");

break;

default:
lbl.setText(escape(value.kind));

}

if (mine) {
    line.add(Box.createHorizontalGlue());
    line.add(p);

}

else {
    line.add(p);
    line.add(Box.createHorizontalGlue());

}

line.setAlignmentX(0f);

return line;

}

class BubblePanel extends JPanel {

    private final Color bg;

    BubblePanel(Color bg) {
        this.bg = bg;
        setOpaque(false);

    }

@Override protected void paintComponent(Graphics g) {

    Graphics2D g2 = (Graphics2D) g.create();

    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    g2.setColor(bg);

    int arc = 18;

    g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);

    g2.dispose();

    super.paintComponent(g);

}

@Override public Dimension getMaximumSize() {
    return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);

}

}

private void renderImageIfPossible(Models.IncomingItem value, JLabel target) {

    if (value.mime != null && value.mime.toLowerCase().startsWith("image/") && value.data != null) {

        try {

            BufferedImage bi = ImageIO.read(new java.io.ByteArrayInputStream(value.data));

            if (bi != null) {

                int w = Math.min(480, bi.getWidth());

                int h = (int)((double)w / bi.getWidth() * bi.getHeight());

                Image scaled = bi.getScaledInstance(w, h, Image.SCALE_SMOOTH);

                target.setIcon(new ImageIcon(scaled));

            }

    }

catch (Exception ignored) {

}

}

}

private void attachFilePopup(JComponent comp, Models.IncomingItem it) {

    comp.addMouseListener(new MouseAdapter() {

        private void popup(MouseEvent e) {

            if (it == null || it.data == null) return;

            if (!("file".equals(it.kind) || "privfile".equals(it.kind))) return;

            JPopupMenu pm = new JPopupMenu();

            JMenuItem miSave = new JMenuItem("Сохранить как…");

            miSave.addActionListener(a -> saveItem(it, comp));

            pm.add(miSave);

            JMenuItem miOpen = new JMenuItem("Открыть");

            miOpen.addActionListener(a -> openItem(it, comp));

            pm.add(miOpen);

            pm.show(comp, e.getX(), e.getY());

        }

    @Override public void mousePressed(MouseEvent e) {
        if (e.isPopupTrigger()) popup(e);

    }

@Override public void mouseReleased(MouseEvent e) {
    if (e.isPopupTrigger()) popup(e);

}

@Override public void mouseClicked(MouseEvent e) {
    if (e.getClickCount() >= 2) saveItem(it, comp);

}

}
);

}

}

private void showError(String msg) {

    JOptionPane.showMessageDialog(this, msg, "Ошибка", JOptionPane.ERROR_MESSAGE);

}

private static boolean isFileItem(Models.IncomingItem it) {

    return it != null && ("file".equals(it.kind) || "privfile".equals(it.kind)) && it.data != null;

}

private void saveItem(Models.IncomingItem it, Component parent) {

    JFileChooser ch = new JFileChooser();

    String def = (it.filename != null && !it.filename.isEmpty()) ? it.filename : "file.bin";

    ch.setSelectedFile(new File(def));

    int rc = ch.showSaveDialog(parent);

    if (rc == JFileChooser.APPROVE_OPTION) {

        File out = ch.getSelectedFile();

        try (FileOutputStream fos = new FileOutputStream(out)) {

            fos.write(it.data);

        }

    catch (Exception ex) {

        JOptionPane.showMessageDialog(this, "Не удалось сохранить файл: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);

        return;

    }

JOptionPane.showMessageDialog(this, "Сохранено: " + out.getAbsolutePath(), "Готово", JOptionPane.INFORMATION_MESSAGE);

}

}

private void openItem(Models.IncomingItem it, Component parent) {

    try {

        if (it.mime != null && it.mime.toLowerCase().startsWith("image/")) {

            BufferedImage bi = ImageIO.read(new java.io.ByteArrayInputStream(it.data));

            if (bi == null) {
                JOptionPane.showMessageDialog(this, "Не удалось открыть изображение", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;

            }

        Image scaled = scaleImage(bi, 1000, 800);

        JLabel pic = new JLabel(new ImageIcon(scaled));

        JScrollPane sp = new JScrollPane(pic);

        sp.setPreferredSize(new Dimension(Math.min(1000, scaled.getWidth(null)+40), Math.min(800, scaled.getHeight(null)+40)));

        JDialog dlg = new JDialog(this, it.filename == null ? "Изображение" : it.filename, true);

        dlg.getContentPane().add(sp);

        dlg.pack();

        dlg.setLocationRelativeTo(this);

        dlg.setVisible(true);

    }

else {

    if (!Desktop.isDesktopSupported()) {
        saveItem(it, parent);
        return;

    }

String suffix = "";

if (it.filename != null && it.filename.contains(".")) suffix = it.filename.substring(it.filename.lastIndexOf('.'));

java.nio.file.Path tmp = java.nio.file.Files.createTempFile("chatapp_", suffix.isEmpty()?".bin":suffix);

java.nio.file.Files.write(tmp, it.data);

try {
    Desktop.getDesktop().open(tmp.toFile());

}

catch (Exception ex) {
    saveItem(it, parent);

}

}

}

catch (Exception ex) {

    JOptionPane.showMessageDialog(this, "Не удалось открыть: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);

}

}

private static Image scaleImage(BufferedImage bi, int maxW, int maxH) {

    int w = bi.getWidth(), h = bi.getHeight();

    double k = Math.min((double)maxW / w, (double)maxH / h);

    if (k >= 1.0) return bi;

    int nw = (int)(w * k), nh = (int)(h * k);

    return bi.getScaledInstance(nw, nh, Image.SCALE_SMOOTH);

}

private static byte[] readAll(File f) throws IOException {

    try (InputStream is = new FileInputStream(f);
    ByteArrayOutputStream bos = new ByteArrayOutputStream()) {

        byte[] buf = new byte[8192];
        int r;
        while ((r=is.read(buf))!=-1) bos.write(buf, 0, r);
        return bos.toByteArray();

    }

}

private static String escape(String s) {

    if (s == null) return "";

    return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");

}

}


