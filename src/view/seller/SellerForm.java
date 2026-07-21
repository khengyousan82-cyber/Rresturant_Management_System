package view.seller;

import dao.CategoryDAO;
import dao.MenuDAO;
import dao.OrderDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.RenderingHints;
import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import model.Menu;
import model.Order;
import model.OrderDetail;
import model.OrderSummary;
import utils.Session;
import view.login.LoginForm;

/** Seller point-of-sale workspace. */
public class SellerForm extends JFrame {
    private static final Color ORANGE = new Color(255, 101, 55);
    private static final Color ORANGE_DARK = new Color(190, 62, 20);
    private static final Color INK = new Color(43, 29, 27);
    private static final Color MUTED = new Color(123, 87, 82);
    private static final Color PAGE = new Color(239, 240, 241);
    private static final Color LINE = new Color(241, 207, 198);
    private final JTextField tableNumber = new JTextField();
    private final JPanel cartRows = new JPanel();
    private final JPanel categoryButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
    private final JPanel productGrid = new JPanel(new FlowLayout(FlowLayout.LEFT, 13, 14));
    private final Map<Item, Integer> cart = new LinkedHashMap<>();
    private final List<Menu> availableMenuItems = new ArrayList<>();
    private final JLabel total = amount();
    private long selectedCategoryId;

    public SellerForm() {
        super(" Seller-page");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1220, 760);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(menuArea(), BorderLayout.CENTER);
        add(currentOrder(), BorderLayout.EAST);
    }

    private JPanel menuArea() {
        JPanel page = new JPanel(new BorderLayout()); page.setBackground(PAGE);
        JPanel top = new JPanel(); top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS)); top.setBackground(Color.WHITE); top.setBorder(new EmptyBorder(7, 14, 9, 14));
        JPanel bar = new JPanel(new BorderLayout(14, 0)); bar.setOpaque(false);
        JLabel brand = label("SwiftServe", 16, Font.BOLD, ORANGE_DARK); bar.add(brand, BorderLayout.WEST);
        JTextField search = new JTextField(); search.setToolTipText("Search menu items..."); search.setFont(new Font("SansSerif", Font.PLAIN, 11)); search.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(186, 144, 135)), new EmptyBorder(8, 12, 8, 12))); bar.add(search, BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0)); actions.setOpaque(false);
        JButton info = outline("Order Information"); info.addActionListener(e -> openOrderManagement()); actions.add(info);
        JButton logout = outline("Logout"); logout.addActionListener(e -> logout()); actions.add(logout); bar.add(actions, BorderLayout.EAST); top.add(bar); top.add(Box.createVerticalStrut(12));
        categoryButtons.setOpaque(false); top.add(categoryButtons); page.add(top, BorderLayout.NORTH);
        productGrid.setBackground(PAGE);
        loadProducts();
        JScrollPane scroll = new JScrollPane(productGrid); scroll.setBorder(null); scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER); scroll.getViewport().setBackground(PAGE); page.add(scroll, BorderLayout.CENTER);
        return page;
    }

    /** Loads the products created in ProductForm from the menu_items table. */
    private void loadProducts() {
        try {
            availableMenuItems.clear(); availableMenuItems.addAll(MenuDAO.findAll(true));
            renderCategoryButtons(CategoryDAO.findActive()); renderProducts();
        } catch (IllegalStateException exception) {
            productGrid.removeAll(); productGrid.add(label("Could not load products from the database.", 12, Font.PLAIN, ORANGE_DARK));
            JOptionPane.showMessageDialog(this, "Could not load products from the database.\n" + exception.getMessage(), "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void renderCategoryButtons(List<CategoryDAO.Category> categories) {
        categoryButtons.removeAll();
        addCategoryButton("All", 0);
        for (CategoryDAO.Category category : categories) addCategoryButton(categoryLabel(category.getName()), category.getId());
        categoryButtons.revalidate(); categoryButtons.repaint();
    }

    private void addCategoryButton(String text, long categoryId) {
        boolean selected = selectedCategoryId == categoryId;
        JButton button = pill(text, selected ? ORANGE : new Color(233, 234, 236), selected ? Color.WHITE : INK);
        button.addActionListener(e -> { selectedCategoryId = categoryId; renderCategoryButtonsFromDatabase(); renderProducts(); });
        categoryButtons.add(button);
    }

    private void renderCategoryButtonsFromDatabase() {
        try { renderCategoryButtons(CategoryDAO.findActive()); }
        catch (IllegalStateException exception) { /* The existing category buttons remain available. */ }
    }

    private String categoryLabel(String name) {
        if ("Main Course".equalsIgnoreCase(name)) return "Main Courses";
        if ("Salad".equalsIgnoreCase(name)) return "Salads";
        if ("Beverage".equalsIgnoreCase(name)) return "Beverages";
        if ("Dessert".equalsIgnoreCase(name)) return "Desserts";
        return name;
    }

    private void renderProducts() {
        productGrid.removeAll();
        for (Menu menuItem : availableMenuItems) if (selectedCategoryId == 0 || menuItem.getCategoryId() == selectedCategoryId) productGrid.add(productCard(new Item(menuItem.getId(), menuItem.getName(), menuItem.getDescription(), menuItem.getPrice(), menuItem.getImagePath(), colorFor(menuItem))));
        if (productGrid.getComponentCount() == 0) productGrid.add(label("No products in this category.", 12, Font.PLAIN, MUTED));
        productGrid.revalidate(); productGrid.repaint();
    }

    private Color colorFor(Menu menuItem) {
        Color[] colors = {new Color(120, 61, 30), new Color(177, 74, 36), new Color(25, 147, 181), new Color(201, 139, 52), new Color(174, 75, 42)};
        return colors[(int) Math.floorMod(menuItem.getId(), colors.length)];
    }

    /** Uses the image path saved with the menu item; the illustration is only a fallback. */
    private Component productImage(Item item, int width, int height) {
        if (item.imagePath != null && !item.imagePath.isBlank() && new File(item.imagePath).isFile()) {
            ImageIcon original = new ImageIcon(item.imagePath);
            Image scaled = original.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            JLabel picture = new JLabel(new ImageIcon(scaled));
            picture.setOpaque(true);
            picture.setBackground(new Color(40, 29, 25));
            picture.setHorizontalAlignment(SwingConstants.CENTER);
            return picture;
        }
        return new FoodPicture(item.color);
    }

    private JPanel productCard(Item item) {
        JPanel card = new JPanel(new BorderLayout(0, 8)); card.setBackground(Color.WHITE); card.setPreferredSize(new Dimension(137, 245)); card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), new EmptyBorder(9, 9, 9, 9)));
        Component picture = productImage(item, 117, 108); picture.setPreferredSize(new Dimension(117, 108)); card.add(picture, BorderLayout.NORTH);
        JPanel details = new JPanel(); details.setOpaque(false); details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS)); details.add(label(item.name, 10, Font.BOLD, INK)); details.add(label("<html>" + item.description + "</html>", 9, Font.PLAIN, MUTED)); card.add(details, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout(4, 0)); bottom.setOpaque(false); bottom.add(label(money(item.price), 12, Font.BOLD, ORANGE_DARK), BorderLayout.WEST); JButton add = pill("add  Add", ORANGE, INK); add.setFont(new Font("SansSerif", Font.BOLD, 9)); add.addActionListener(e -> add(item)); bottom.add(add, BorderLayout.EAST); card.add(bottom, BorderLayout.SOUTH); return card;
    }

    private JPanel currentOrder() {
        JPanel side = new JPanel(new BorderLayout()); side.setPreferredSize(new Dimension(332, 0)); side.setBackground(Color.WHITE); side.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, LINE));
        JPanel header = new JPanel(new BorderLayout()); header.setBackground(Color.WHITE); header.setBorder(new EmptyBorder(14, 16, 15, 15)); header.add(label("Current Order", 12, Font.BOLD, INK), BorderLayout.WEST);
        JPanel table = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0)); table.setOpaque(false); table.add(label("TABLE NO.", 8, Font.BOLD, INK)); tableNumber.setPreferredSize(new Dimension(42, 25)); tableNumber.setHorizontalAlignment(SwingConstants.CENTER); tableNumber.setFont(new Font("SansSerif", Font.BOLD, 10)); tableNumber.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(188, 145, 136)), new EmptyBorder(2, 4, 2, 4))); table.add(tableNumber); header.add(table, BorderLayout.EAST); side.add(header, BorderLayout.NORTH);
        cartRows.setLayout(new BoxLayout(cartRows, BoxLayout.Y_AXIS)); cartRows.setBackground(Color.WHITE); cartRows.setBorder(new EmptyBorder(14, 15, 8, 15)); JScrollPane cartScroll = new JScrollPane(cartRows); cartScroll.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, LINE)); cartScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER); cartScroll.getViewport().setBackground(Color.WHITE); side.add(cartScroll, BorderLayout.CENTER); side.add(totals(), BorderLayout.SOUTH); return side;
    }

    private JPanel totals() {
        JPanel panel = new JPanel(); panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS)); panel.setBackground(Color.WHITE); panel.setBorder(new EmptyBorder(13, 15, 17, 15));
        panel.add(totalRow("Total", total, true));
        JButton print = outline("print   Print Transaction Bill"); print.addActionListener(e -> JOptionPane.showMessageDialog(this, "Transaction bill is ready to print.", "Print bill", JOptionPane.INFORMATION_MESSAGE)); panel.add(print); panel.add(Box.createVerticalStrut(8));
        JButton checkout = pill("sync   Processing Checkout...", ORANGE, INK); checkout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40)); checkout.addActionListener(e -> checkout()); panel.add(checkout); return panel;
    }

    private JPanel totalRow(String text, JLabel value, boolean isTotal) { JPanel row = new JPanel(new BorderLayout()); row.setOpaque(false); row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30)); row.add(label(text, isTotal ? 14 : 9, isTotal ? Font.BOLD : Font.PLAIN, INK), BorderLayout.WEST); value.setFont(new Font("SansSerif", isTotal ? Font.BOLD : Font.PLAIN, isTotal ? 14 : 9)); row.add(value, BorderLayout.EAST); return row; }
    private void add(Item item) { cart.put(item, cart.getOrDefault(item, 0) + 1); refreshCart(); }
    private void change(Item item, int difference) { int count = cart.get(item) + difference; if (count <= 0) cart.remove(item); else cart.put(item, count); refreshCart(); }
    private void refreshCart() {
        cartRows.removeAll();
        for (Map.Entry<Item, Integer> entry : cart.entrySet()) { Item item = entry.getKey(); int count = entry.getValue(); JPanel row = new JPanel(new BorderLayout(7, 0)); row.setBackground(new Color(255, 252, 251)); row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60)); row.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), new EmptyBorder(7, 8, 7, 8))); Component icon = productImage(item, 34, 34); icon.setPreferredSize(new Dimension(34, 34)); row.add(icon, BorderLayout.WEST); JPanel description = new JPanel(); description.setOpaque(false); description.setLayout(new BoxLayout(description, BoxLayout.Y_AXIS)); description.add(label(item.name, 9, Font.BOLD, INK)); description.add(label("Quantity: " + count, 8, Font.PLAIN, MUTED)); row.add(description, BorderLayout.CENTER); JPanel control = new JPanel(); control.setOpaque(false); control.setLayout(new BoxLayout(control, BoxLayout.Y_AXIS)); control.add(label(money(item.price.multiply(BigDecimal.valueOf(count))), 9, Font.BOLD, ORANGE_DARK)); JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 3, 0)); buttons.setOpaque(false); JButton minus = link("remove"); JButton plus = link("add"); minus.addActionListener(e -> change(item, -1)); plus.addActionListener(e -> change(item, 1)); buttons.add(minus); buttons.add(plus); control.add(buttons); row.add(control, BorderLayout.EAST); cartRows.add(row); cartRows.add(Box.createVerticalStrut(8)); }
        total.setText(money(cartSubtotal())); cartRows.revalidate(); cartRows.repaint();
    }
    private void checkout() {
        if (cart.isEmpty()) { JOptionPane.showMessageDialog(this, "Add an item before checkout.", "No items", JOptionPane.WARNING_MESSAGE); return; }
        String table = tableNumber.getText().trim();
        if (table.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter a table number before checkout.", "Table required", JOptionPane.WARNING_MESSAGE); return; }
        try {
            long tableId = OrderDAO.findOrCreateTableId(table);
            java.util.ArrayList<OrderDetail> details = new java.util.ArrayList<>();
            for (Map.Entry<Item, Integer> entry : cart.entrySet()) details.add(new OrderDetail(0, entry.getKey().menuItemId, entry.getValue(), entry.getKey().price, null));
            BigDecimal totalAmount = cartSubtotal();
            Long sellerId = Session.getCurrentUser() == null ? null : Session.getCurrentUser().getId();
            String number = "ORD-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
            long orderId = OrderDAO.create(new Order(0, number, null, tableId, sellerId, "Pending", null, details));
            JOptionPane.showMessageDialog(this, "Order #" + orderId + " for table " + table + " was saved.\nTotal: " + money(totalAmount), "Checkout complete", JOptionPane.INFORMATION_MESSAGE);
            cart.clear(); refreshCart(); tableNumber.setText("");
        } catch (RuntimeException exception) { JOptionPane.showMessageDialog(this, "Could not save the order.\n" + exception.getMessage(), "Database error", JOptionPane.ERROR_MESSAGE); }
    }

    private void logout() {
        Session.signOut();
        new LoginForm().setVisible(true);
        dispose();
    }

    private void openOrderManagement() {
        JFrame orders = new JFrame("Order Information"); orders.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); orders.setSize(980, 700); orders.setMinimumSize(new Dimension(760, 560)); orders.setLocationRelativeTo(this); orders.setContentPane(orderManagement(orders)); orders.addWindowListener(new java.awt.event.WindowAdapter() { @Override public void windowClosed(java.awt.event.WindowEvent e) { SellerForm.this.setVisible(true); } }); setVisible(false); orders.setVisible(true);
    }
    private JPanel orderManagement(JFrame orders) {
        JPanel page = new JPanel(new BorderLayout()); page.setBackground(new Color(249, 250, 251)); JPanel head = new JPanel(new BorderLayout()); head.setBackground(Color.WHITE); head.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LINE)); head.setPreferredSize(new Dimension(0, 52)); JLabel brand = label("SwiftServe mPOS", 25, Font.BOLD, ORANGE_DARK); brand.setBorder(new EmptyBorder(0, 20, 0, 0)); head.add(brand, BorderLayout.WEST); page.add(head, BorderLayout.NORTH);
        JPanel body = new JPanel(); body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS)); body.setBackground(new Color(249, 250, 251)); body.setBorder(new EmptyBorder(20, 25, 25, 20)); JButton back = outline("← Back to Dashboard"); back.setMaximumSize(new Dimension(145, 26)); back.setAlignmentX(Component.LEFT_ALIGNMENT); back.addActionListener(e -> orders.dispose()); body.add(back); body.add(Box.createVerticalStrut(10)); JLabel title = label("Order Management", 20, Font.BOLD, INK); title.setAlignmentX(Component.LEFT_ALIGNMENT); body.add(title); JLabel sub = label("Real-time checkout and table status overview", 10, Font.PLAIN, ORANGE_DARK); sub.setAlignmentX(Component.LEFT_ALIGNMENT); body.add(sub); body.add(Box.createVerticalStrut(21)); body.add(orderTable()); page.add(body, BorderLayout.CENTER); return page;
    }
    private JPanel orderTable() {
        JPanel table = new JPanel(); table.setLayout(new BoxLayout(table, BoxLayout.Y_AXIS)); table.setAlignmentX(Component.LEFT_ALIGNMENT); table.setMaximumSize(new Dimension(Integer.MAX_VALUE, 500)); table.setBackground(Color.WHITE); table.setBorder(BorderFactory.createLineBorder(LINE)); JPanel headers = new JPanel(new GridLayout(1, 3)); headers.setBackground(new Color(248, 249, 250)); headers.setMaximumSize(new Dimension(Integer.MAX_VALUE, 37)); headers.setBorder(new EmptyBorder(0, 15, 0, 15)); for (String name : new String[] {"TABLE NUMBER", "TOTAL PRICE", "ACTIVE"}) headers.add(label(name, 10, Font.BOLD, INK)); table.add(headers);
        try {
            Long sellerId = Session.getCurrentUser() == null ? null : Session.getCurrentUser().getId();
            List<OrderSummary> orders = OrderDAO.findSellerOrderSummaries(sellerId);
            if (orders.isEmpty()) table.add(label("No saved orders yet.", 10, Font.PLAIN, MUTED));
            for (OrderSummary order : orders) orderRow(table, order);
        } catch (RuntimeException exception) { table.add(label("Could not load saved orders.", 10, Font.PLAIN, ORANGE_DARK)); }
        return table;
    }
    private void orderRow(JPanel table, OrderSummary order) {
        JPanel row = new JPanel(new GridLayout(1, 3)); row.setBackground(Color.WHITE); row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56)); row.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, LINE), new EmptyBorder(0, 15, 0, 15))); row.add(label(order.getTableNumber(), 10, Font.PLAIN, ORANGE_DARK)); row.add(label(money(order.getTotalAmount()), 10, Font.PLAIN, INK)); row.add(activeCell(order)); table.add(row);
    }

    private JPanel activeCell(OrderSummary order) {
        JPanel cell = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 12));
        cell.setBackground(Color.WHITE);
        cell.add(statusButton(order));
        return cell;
    }

    private JButton statusButton(OrderSummary order) {
        boolean pending = "Pending".equalsIgnoreCase(order.getStatus());
        JButton button = pill(pending ? "Pending" : "Completed", pending ? ORANGE : new Color(91, 151, 105), INK);
        button.setPreferredSize(new Dimension(78, 28));
        button.setEnabled(pending);
        if (pending) button.addActionListener(e -> { try { if (OrderDAO.completeOrder(order.getOrderId())) { button.setText("Completed"); button.setBackground(new Color(91, 151, 105)); button.setEnabled(false); } } catch (RuntimeException exception) { JOptionPane.showMessageDialog(this, "Could not complete the order.\n" + exception.getMessage(), "Order error", JOptionPane.ERROR_MESSAGE); } });
        return button;
    }

    private BigDecimal cartSubtotal() { BigDecimal base = BigDecimal.ZERO; for (Map.Entry<Item, Integer> entry : cart.entrySet()) base = base.add(entry.getKey().price.multiply(BigDecimal.valueOf(entry.getValue()))); return base; }
    private JLabel amount() { JLabel label = new JLabel("$0.00", SwingConstants.RIGHT); label.setForeground(ORANGE_DARK); return label; }
    private String money(BigDecimal value) { return "$" + value.setScale(2, RoundingMode.HALF_UP).toPlainString(); }
    private JLabel label(String text, int size, int style, Color color) { JLabel label = new JLabel(text); label.setFont(new Font("SansSerif", style, size)); label.setForeground(color); return label; }
    private JButton link(String text) { JButton b = new JButton(text); b.setForeground(INK); b.setFont(new Font("Monospaced", Font.PLAIN, 9)); b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false); return b; }
    private JButton outline(String text) { JButton b = new JButton(text); b.setForeground(ORANGE_DARK); b.setFont(new Font("SansSerif", Font.BOLD, 10)); b.setFocusPainted(false); b.setContentAreaFilled(false); b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(ORANGE_DARK), new EmptyBorder(7, 11, 7, 11))); return b; }
    private JButton pill(String text, Color fill, Color foreground) { JButton b = new JButton(text); b.setBackground(fill); b.setForeground(foreground); b.setFont(new Font("SansSerif", Font.BOLD, 10)); b.setFocusPainted(false); b.setBorder(new EmptyBorder(7, 11, 7, 11)); return b; }
    private static class Item { final long menuItemId; final String name; final String description; final BigDecimal price; final String imagePath; final Color color; Item(long menuItemId, String name, String description, BigDecimal price, String imagePath, Color color) { this.menuItemId = menuItemId; this.name = name; this.description = description; this.price = price; this.imagePath = imagePath; this.color = color; } }
    private static class FoodPicture extends JPanel { private final Color color; FoodPicture(Color color) { this.color = color; } @Override protected void paintComponent(Graphics graphics) { super.paintComponent(graphics); Graphics2D g = (Graphics2D) graphics.create(); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); int w = getWidth(), h = getHeight(); g.setColor(new Color(40, 29, 25)); g.fillRoundRect(0, 0, w, h, 8, 8); g.setColor(color); g.fillOval(10, h / 2 - 16, w - 20, 32); g.setColor(new Color(245, 198, 117)); g.fillRoundRect(14, h / 2 - 26, w - 28, 14, 8, 8); g.setColor(new Color(79, 117, 40)); g.fillRoundRect(16, h / 2 - 10, w - 32, 6, 4, 4); g.setColor(new Color(245, 198, 117)); g.fillRoundRect(14, h / 2 + 10, w - 28, 13, 8, 8); g.dispose(); } }
}
