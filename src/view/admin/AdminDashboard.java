package view.admin;

import dao.ReportDAO;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import model.OrderReportRow;
import utils.Session;
import view.login.LoginForm;
import view.seller.ProductForm;

/** Light themed restaurant administration portal. */
public class AdminDashboard extends JFrame {
    private static final Color ORANGE = new Color(255, 102, 60);
    private static final Color INK = new Color(38, 43, 51);
    private static final Color MUTED = new Color(111, 120, 132);
    private static final Color SIDEBAR = new Color(42, 56, 72);
    private static final Color TEXT = new Color(36, 43, 51);
    private static final Color CANVAS = new Color(247, 248, 250);
    private static final Color CARD = Color.WHITE;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    public AdminDashboard() {
        super("Velocity-Admin Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1260, 780);
        setMinimumSize(new Dimension(1050, 680));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(sidebar(), BorderLayout.WEST);
        content.setBackground(CANVAS);
        content.add(reportsPage(), "Reports");
        content.add(new InventoryForm(), "Inventory");
        content.add(new ProductForm(), "Products");
        content.add(new StaffForm(), "Staff");
        add(content, BorderLayout.CENTER);
        selectPage("Reports");
    }

    private JPanel sidebar() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(220, 0));
        panel.setBackground(SIDEBAR);
        panel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(35, 46, 59)));
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new javax.swing.BoxLayout(top, javax.swing.BoxLayout.Y_AXIS));
        top.setBorder(new EmptyBorder(26, 18, 12, 18));
        JLabel logo = label("Velocity", 23, Font.BOLD, ORANGE);
        JLabel restaurant = label("Restaurant", 17, Font.BOLD, Color.WHITE);
        JLabel branch = label(" HQ", 11, Font.PLAIN, new Color(205, 214, 223));
        top.add(logo); top.add(restaurant); top.add(branch);
        top.add(javax.swing.Box.createVerticalStrut(52));
        addNav(top, "▥   Reports");
        addNav(top, "▣   Inventory");
        addNav(top, "▣   Products");
        addNav(top, "♟   Staff");
        panel.add(top, BorderLayout.NORTH);
        JPanel user = new JPanel();
        user.setOpaque(false);
        user.setLayout(new javax.swing.BoxLayout(user, javax.swing.BoxLayout.Y_AXIS));
        user.setBorder(new EmptyBorder(16, 18, 22, 18));
        user.add(new javax.swing.JSeparator());
        user.add(javax.swing.Box.createVerticalStrut(14));
        user.add(label("●  Alex Chen", 13, Font.BOLD, INK));
        user.add(label("    Restaurant Manager", 11, Font.PLAIN, MUTED));
        user.add(javax.swing.Box.createVerticalStrut(12));
        JButton logout = new JButton("Logout");
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.setMaximumSize(new Dimension(175, 36));
        logout.setHorizontalAlignment(SwingConstants.LEFT);
        logout.setBackground(new Color(255, 174, 145));
        logout.setForeground(Color.BLACK);
        logout.setFont(new Font("SansSerif", Font.BOLD, 12));
        logout.setFocusPainted(false);
        logout.setBorder(new EmptyBorder(8, 10, 8, 10));
        logout.addActionListener(e -> logout());
        user.add(logout);
        panel.add(user, BorderLayout.SOUTH);
        return panel;
    }

    private void addNav(JPanel holder, String text) {
        String page = text.substring(text.lastIndexOf(' ') + 1);
        JButton button = new NavButton(text);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setPreferredSize(new Dimension(184, 70));
        button.setMinimumSize(new Dimension(184, 70));
        button.setMaximumSize(new Dimension(184, 70));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setBorder(new EmptyBorder(0, 14, 0, 8));
        button.setBackground(SIDEBAR);
        button.setForeground(new Color(235, 240, 245));
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.addActionListener((ActionEvent e) -> selectPage(page));
        navButtons.put(page, button);
        holder.add(button);
        holder.add(javax.swing.Box.createVerticalStrut(7));
    }

    private void selectPage(String page) {
        cardLayout.show(content, page);
        navButtons.forEach((name, button) -> {
            boolean active = name.equals(page);
            button.setBackground(active ? ORANGE : SIDEBAR);
            button.setForeground(active ? INK : Color.WHITE);
        });
    }

    private void logout() {
        Session.signOut();
        new LoginForm().setVisible(true);
        dispose();
    }

    private JPanel reportsPage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(CANVAS);
        page.setBorder(new EmptyBorder(24, 28, 26, 28));
        page.add(recentOrders(), BorderLayout.CENTER);
        return page;
    }

    private JPanel inventoryPage() {
        return managementPage("Inventory Management", "Manage and track restaurant supplies in real time.", "Item",
                new String[] {"Item Name", "Category", "Stock Level", "Unit", "Value", "Status"},
                new Object[][] {{"Heirloom Tomatoes", "Vegetables", "24.5", "kg", "$196.00", "IN STOCK"}, {"Atlantic Salmon Fillet", "Seafood", "2.0", "kg", "$340.00", "LOW STOCK"}, {"Sourdough Loaves", "Bakery", "15", "units", "$112.50", "IN STOCK"}});
    }

    private JPanel staffPage() {
        return managementPage("Staff Management", "Create and maintain staff profiles and shifts.", "Staff Member",
                new String[] {"Profile","Name", "Role", "Phone", "Shift", "Status"},
                new Object[][] {{null, "Elena Vance", "Executive Chef", "555-0101", "08:00 AM - 04:00 PM", "Active"}, {null, "Julian Black", "Lead Server", "555-0102", "11:30 AM - 11:00 PM", "Active"}, {null, "Maya Sterling", "Pastry Chef", "555-0103", "08:00 AM - 04:00 PM", "On Break"}});
    }

    private JPanel managementPage(String title, String subtitle, String entity, String[] columns, Object[][] rows) {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(CANVAS);
        DefaultTableModel model = new DefaultTableModel(rows, withActions(columns)) { @Override public boolean isCellEditable(int row, int column) { return column == getColumnCount() - 1; } };
        JTable table = new JTable(model);
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        JPanel header = new JPanel(new BorderLayout(16, 0)); header.setBackground(Color.WHITE); header.setBorder(new EmptyBorder(16, 20, 16, 20));
        JPanel heading = new JPanel(); heading.setOpaque(false); heading.setLayout(new javax.swing.BoxLayout(heading, javax.swing.BoxLayout.Y_AXIS)); heading.add(label(title, 20, Font.BOLD, INK)); heading.add(label(subtitle, 11, Font.PLAIN, MUTED)); header.add(heading, BorderLayout.WEST);
        JPanel controls = new JPanel(new BorderLayout(10, 0)); controls.setOpaque(false); controls.setPreferredSize(new Dimension(360, 36));
        JTextField search = new JTextField(); search.setToolTipText("Search " + entity.toLowerCase() + "..."); search.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(215, 219, 225)), new EmptyBorder(7, 10, 7, 10))); search.getDocument().addDocumentListener(new TableSearch(() -> { String q = search.getText().trim(); sorter.setRowFilter(q.isEmpty() ? null : RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(q))); })); controls.add(search, BorderLayout.CENTER);
        JButton add = managementButton("+  Add " + entity, ORANGE, Color.WHITE); add.addActionListener(e -> showRecordDialog(entity, columns, model, -1)); controls.add(add, BorderLayout.EAST); header.add(controls, BorderLayout.EAST); page.add(header, BorderLayout.NORTH);
        table.setRowHeight(52); table.setShowVerticalLines(false); table.setGridColor(new Color(235, 237, 240)); table.setBackground(Color.WHITE); table.setForeground(INK); table.getTableHeader().setBackground(new Color(248, 249, 251)); table.getTableHeader().setForeground(MUTED); table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer(); renderer.setBorder(new EmptyBorder(4, 10, 4, 8)); for (int i = 0; i < columns.length; i++) table.getColumnModel().getColumn(i).setCellRenderer(renderer); if (columns.length > 0 && "Profile".equals(columns[0])) { table.setRowHeight(72); table.getColumnModel().getColumn(0).setPreferredWidth(105); table.getColumnModel().getColumn(0).setCellRenderer(new ProfileRenderer()); }
        int actionColumn = columns.length; table.getColumnModel().getColumn(actionColumn).setPreferredWidth(145); table.getColumnModel().getColumn(actionColumn).setCellRenderer(new CrudActionRenderer()); table.getColumnModel().getColumn(actionColumn).setCellEditor(new CrudActionEditor(table, model, entity, columns));
        JScrollPane scroll = new JScrollPane(table); scroll.setBorder(BorderFactory.createLineBorder(new Color(229, 232, 236))); JPanel holder = new JPanel(new BorderLayout()); holder.setBackground(CANVAS); holder.setBorder(new EmptyBorder(20, 22, 22, 22)); holder.add(scroll, BorderLayout.CENTER); page.add(holder, BorderLayout.CENTER);
        return page;
    }

    private String[] withActions(String[] columns) { String[] all = java.util.Arrays.copyOf(columns, columns.length + 1); all[columns.length] = "Actions"; return all; }
    private JButton managementButton(String text, Color background, Color foreground) { JButton b = new RoundedCrudButton(text, background); b.setForeground(foreground); b.setFocusPainted(false); b.setFont(new Font("SansSerif", Font.BOLD, 11)); b.setBorder(new EmptyBorder(7, 11, 7, 11)); b.setContentAreaFilled(false); b.setOpaque(false); return b; }
    private void showRecordDialog(String entity, String[] columns, DefaultTableModel model, int row) { boolean edit = row >= 0; javax.swing.JDialog dialog = new javax.swing.JDialog(this, (edit ? "Edit " : "Add ") + entity, true); JPanel form = new JPanel(new GridBagLayout()); form.setBackground(Color.WHITE); form.setBorder(new EmptyBorder(18, 20, 18, 20)); JTextField[] fields = new JTextField[columns.length]; final javax.swing.ImageIcon[] profile = new javax.swing.ImageIcon[1]; for (int i = 0; i < columns.length; i++) { form.add(label(columns[i], 11, Font.BOLD, INK), gbc(0, i, 1, 1, 0, 0, new Insets(0, 0, 10, 12))); if ("Profile".equals(columns[i])) { JLabel preview = new JLabel("No image", SwingConstants.CENTER); preview.setPreferredSize(new Dimension(100, 66)); preview.setBorder(BorderFactory.createLineBorder(new Color(215, 219, 225))); preview.setForeground(MUTED); if (edit && model.getValueAt(row, i) instanceof javax.swing.ImageIcon) { profile[0] = (javax.swing.ImageIcon) model.getValueAt(row, i); preview.setIcon(profile[0]); preview.setText(""); } JButton choose = managementButton("Choose Image", new Color(238, 241, 245), INK); choose.addActionListener(e -> { javax.swing.JFileChooser picker = new javax.swing.JFileChooser(); if (picker.showOpenDialog(dialog) == javax.swing.JFileChooser.APPROVE_OPTION) { javax.swing.ImageIcon original = new javax.swing.ImageIcon(picker.getSelectedFile().getAbsolutePath()); java.awt.Image scaled = original.getImage().getScaledInstance(82, 58, java.awt.Image.SCALE_SMOOTH); profile[0] = new javax.swing.ImageIcon(scaled); preview.setIcon(profile[0]); preview.setText(""); } }); JPanel imageField = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0)); imageField.setOpaque(false); imageField.add(preview); imageField.add(choose); form.add(imageField, gbc(1, i, 1, 1, 1, 0, new Insets(0, 0, 10, 0))); } else { fields[i] = new JTextField(20); if (edit) fields[i].setText(String.valueOf(model.getValueAt(row, i))); form.add(fields[i], gbc(1, i, 1, 1, 1, 0, new Insets(0, 0, 10, 0))); } } JPanel actions = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0)); actions.setOpaque(false); JButton cancel = managementButton("Cancel", new Color(238, 241, 245), INK); JButton save = managementButton(edit ? "Save Changes" : "Add " + entity, ORANGE, Color.WHITE); cancel.addActionListener(e -> dialog.dispose()); save.addActionListener(e -> { int required = "Profile".equals(columns[0]) ? 1 : 0; if (fields[required].getText().trim().isEmpty()) { javax.swing.JOptionPane.showMessageDialog(dialog, columns[required] + " is required."); return; } Object[] values = new Object[columns.length + 1]; for (int i = 0; i < columns.length; i++) values[i] = "Profile".equals(columns[i]) ? profile[0] : fields[i].getText().trim(); values[columns.length] = ""; if (edit) for (int i = 0; i < values.length; i++) model.setValueAt(values[i], row, i); else model.addRow(values); dialog.dispose(); }); actions.add(cancel); actions.add(save); form.add(actions, gbc(0, columns.length, 2, 1, 1, 0, new Insets(8, 0, 0, 0))); dialog.setContentPane(form); dialog.pack(); dialog.setLocationRelativeTo(this); dialog.setVisible(true); }

    private JPanel pagePanel(String title, String subtitle) {
        JPanel page = new JPanel(new GridBagLayout()); page.setBackground(CANVAS); page.setBorder(new EmptyBorder(24, 28, 26, 28));
        JPanel heading = new JPanel(); heading.setOpaque(false); heading.setLayout(new javax.swing.BoxLayout(heading, javax.swing.BoxLayout.Y_AXIS));
        heading.add(label(title, 25, Font.BOLD, INK)); heading.add(label(subtitle, 13, Font.PLAIN, MUTED));
        page.add(heading, gbc(0, 0, 1, 1, 1, 0, new Insets(0, 0, 14, 0)));
        return page;
    }

    private JPanel statCard(String title, String value, String detail, Color tint) {
        JPanel p = card(new BorderLayout(0, 8)); p.setBackground(CARD);
        JLabel badge = label("  " + title.toUpperCase() + "  ", 10, Font.BOLD, INK); badge.setOpaque(true); badge.setBackground(tint); badge.setBorder(new EmptyBorder(5, 4, 5, 4));
        p.add(badge, BorderLayout.NORTH); p.add(label(value, 23, Font.BOLD, INK), BorderLayout.CENTER); p.add(label(detail, 11, Font.PLAIN, MUTED), BorderLayout.SOUTH); return p;
    }

    private JPanel salesChart() {
        JPanel p = card(new BorderLayout()); p.add(label("Sales Overview", 18, Font.BOLD, INK), BorderLayout.NORTH); p.add(new Chart(), BorderLayout.CENTER); return p;
    }

    private JPanel topSelling() { return infoCard("Top Selling", new String[]{"1. Signature Wagyu Burger       $3,124", "2. Truffle Kale Salad              $1,764", "3. Artisan Margherita              $1,290", "4. Aged Old Fashioned           $1,110"}); }

    private JPanel recentOrders() {
        return recentOrdersFromDatabase();
        /*
        String[] cols = {"Order ID", "Customer / Table", "Items", "Time", "Total", "Status"}; Object[][] rows = {{"#V-9021", "Table 12 • Sarah M.", "Wagyu Burger (x2), Iced Tea", "14:24:05", "$76.50", "PAID"}, {"#V-9020", "Table 04 • James L.", "Truffle Pizza, Pinot Noir", "14:15:32", "$112.00", "PAID"}, {"#V-9019", "Table 07 • Elena R.", "Caesar Salad, Ginger Ale", "14:02:11", "$34.25", "PAID"}}; return tableCard("Recent Completed Orders", cols, rows);
        */
    }

    private JPanel recentOrdersFromDatabase() {
        String[] cols = {"Customer / Table", "Items", "Time", "Total", "Status"};
        try {
            java.util.List<OrderReportRow> orders = ReportDAO.recentOrders();
            Object[][] rows = new Object[orders.size()][cols.length];
            for (int i = 0; i < orders.size(); i++) {
                OrderReportRow order = orders.get(i);
                rows[i] = new Object[] {order.getCustomerOrTable(), order.getItems(), order.getTime(), "$" + order.getTotal().setScale(2, java.math.RoundingMode.HALF_UP).toPlainString(), order.getStatus()};
            }
            return tableCard("Recent Orders", cols, rows);
        } catch (IllegalStateException exception) {
            return tableCard("Recent Orders", cols, new Object[][] {{"Could not load orders", "", "", "", ""}});
        }
    }

    private JPanel tableCard(String title, String[] cols, Object[][] rows) {
        JPanel p = card(new BorderLayout(0, 10)); p.add(label(title, 17, Font.BOLD, INK), BorderLayout.NORTH);
        JTable table = new JTable(new DefaultTableModel(rows, cols) { public boolean isCellEditable(int r, int c) { return false; } });
        table.setRowHeight(38); table.setShowVerticalLines(false); table.setGridColor(new Color(237, 239, 242)); table.setForeground(INK); table.setBackground(Color.WHITE); table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.getTableHeader().setBackground(new Color(248, 249, 251)); table.getTableHeader().setForeground(MUTED); table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        DefaultTableCellRenderer center = new DefaultTableCellRenderer(); center.setHorizontalAlignment(SwingConstants.CENTER); table.getColumnModel().getColumn(cols.length - 1).setCellRenderer(center);
        JScrollPane scroll = new JScrollPane(table); scroll.setBorder(BorderFactory.createLineBorder(new Color(235, 237, 240))); p.add(scroll, BorderLayout.CENTER); return p;
    }

    private JPanel employee(String name, String role, String status, String schedule) { JPanel p = card(new BorderLayout(0, 6)); JLabel initials = label(name.equals("+") ? "+" : "●", 30, Font.BOLD, name.equals("+") ? ORANGE : ORANGE); initials.setHorizontalAlignment(SwingConstants.CENTER); p.add(initials, BorderLayout.NORTH); JPanel middle = new JPanel(); middle.setOpaque(false); middle.setLayout(new javax.swing.BoxLayout(middle, javax.swing.BoxLayout.Y_AXIS)); JLabel n = label(name, 17, Font.BOLD, INK); n.setAlignmentX(.5f); JLabel r = label(role, 12, Font.PLAIN, MUTED); r.setAlignmentX(.5f); middle.add(n); middle.add(r); p.add(middle, BorderLayout.CENTER); JLabel end = label(status + "  " + schedule, 10, Font.BOLD, MUTED); end.setHorizontalAlignment(SwingConstants.CENTER); p.add(end, BorderLayout.SOUTH); return p; }
    private JPanel infoCard(String title, String[] lines) { JPanel p = card(new BorderLayout(0, 12)); p.add(label(title, 16, Font.BOLD, INK), BorderLayout.NORTH); JPanel content = new JPanel(); content.setOpaque(false); content.setLayout(new javax.swing.BoxLayout(content, javax.swing.BoxLayout.Y_AXIS)); for (String s : lines) content.add(label(s, 12, Font.PLAIN, MUTED)); p.add(content, BorderLayout.CENTER); return p; }
    private JPanel card(java.awt.LayoutManager layout) { JPanel p = new JPanel(layout); p.setBackground(CARD); p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(229, 232, 236)), new EmptyBorder(16, 16, 16, 16))); return p; }
    private JLabel label(String text, int size, int style, Color color) { JLabel l = new JLabel(text); l.setFont(new Font("SansSerif", style, size)); l.setForeground(color); return l; }
    private GridBagConstraints gbc(int x, int y, int width, int height, double wx, double wy, Insets insets) { GridBagConstraints c = new GridBagConstraints(); c.gridx=x; c.gridy=y; c.gridwidth=width; c.gridheight=height; c.weightx=wx; c.weighty=wy; c.fill=GridBagConstraints.BOTH; c.anchor=GridBagConstraints.NORTHWEST; c.insets=insets; return c; }

    private JPanel crudActions() { JPanel panel = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 5, 6)); panel.setOpaque(true); JButton edit = managementButton("Edit", new Color(220, 239, 255), new Color(32, 91, 137)); JButton delete = managementButton("Delete", new Color(255, 225, 225), new Color(170, 55, 55)); edit.setPreferredSize(new Dimension(50, 28)); delete.setPreferredSize(new Dimension(62, 28)); panel.add(edit); panel.add(delete); return panel; }
    private class ProfileRenderer extends DefaultTableCellRenderer { @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focused, int row, int column) { JLabel image = new JLabel("No image", SwingConstants.CENTER); image.setOpaque(true); image.setBackground(selected ? new Color(242, 244, 247) : Color.WHITE); image.setForeground(MUTED); if (value instanceof javax.swing.ImageIcon) { image.setIcon((javax.swing.ImageIcon) value); image.setText(""); } return image; } }
    private class CrudActionRenderer extends DefaultTableCellRenderer { @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focused, int row, int column) { JPanel panel = crudActions(); panel.setBackground(selected ? new Color(242, 244, 247) : Color.WHITE); return panel; } }
    private class CrudActionEditor extends DefaultCellEditor {
        private final JTable table; private final DefaultTableModel model; private final String entity; private final String[] columns; private int modelRow;
        CrudActionEditor(JTable table, DefaultTableModel model, String entity, String[] columns) { super(new javax.swing.JCheckBox()); this.table = table; this.model = model; this.entity = entity; this.columns = columns; setClickCountToStart(1); }
        @Override public Component getTableCellEditorComponent(JTable source, Object value, boolean selected, int row, int column) { modelRow = table.convertRowIndexToModel(row); JPanel panel = crudActions(); ((JButton) panel.getComponent(0)).addActionListener(e -> { fireEditingStopped(); SwingUtilities.invokeLater(() -> showRecordDialog(entity, columns, model, modelRow)); }); ((JButton) panel.getComponent(1)).addActionListener(e -> { fireEditingStopped(); if (javax.swing.JOptionPane.showConfirmDialog(AdminDashboard.this, "Delete this " + entity.toLowerCase() + "?", "Delete " + entity, javax.swing.JOptionPane.YES_NO_OPTION, javax.swing.JOptionPane.WARNING_MESSAGE) == javax.swing.JOptionPane.YES_OPTION) model.removeRow(modelRow); }); return panel; }
        @Override public Object getCellEditorValue() { return ""; }
    }
    private interface SearchChange { void changed(); }
    private static class TableSearch implements javax.swing.event.DocumentListener { private final SearchChange change; TableSearch(SearchChange change) { this.change = change; } @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { change.changed(); } @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { change.changed(); } @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { change.changed(); } }

    private static class Chart extends JPanel { Chart() { setOpaque(false); } protected void paintComponent(Graphics g) { super.paintComponent(g); Graphics2D a=(Graphics2D)g.create(); a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); int w=getWidth(), h=getHeight(); a.setColor(new Color(231,234,238)); for(int i=1;i<4;i++) a.drawLine(12,h*i/4,w-12,h*i/4); int[] values={45,60,52,78,68,92,108}; int bw=Math.max(18,(w-90)/9); for(int i=0;i<values.length;i++){int x=22+i*(bw+9), bh=values[i]*Math.max(1,(h-56))/120; a.setPaint(new GradientPaint(0,h-bh,ORANGE,0,h,new Color(255,194,170))); a.fillRoundRect(x,h-26-bh,bw,bh,7,7);} a.setColor(MUTED); a.setFont(new Font("SansSerif",Font.BOLD,10)); String[] d={"Mon","Tue","Wed","Thu","Fri","Sat","Sun"}; for(int i=0;i<d.length;i++)a.drawString(d[i],20+i*(bw+9),h-8); a.dispose(); } }

    /** Keeps CRUD button colors consistent across Windows look-and-feel themes. */
    private static class RoundedCrudButton extends JButton {
        private final Color fill;
        RoundedCrudButton(String text, Color fill) { super(text); this.fill = fill; }
        @Override protected void paintComponent(Graphics graphics) { Graphics2D g = (Graphics2D) graphics.create(); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); g.setColor(fill); g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10); g.dispose(); super.paintComponent(graphics); }
    }

    /** Draws navigation backgrounds ourselves so Windows themes cannot replace them. */
    private static class NavButton extends JButton {
        NavButton(String text) { super(text); }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(getBackground());
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 9, 9);
            g.dispose();
            super.paintComponent(graphics);
        }
    }
}
