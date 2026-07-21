package view.seller;

import dao.CategoryDAO;
import dao.MenuDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.io.File;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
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
import model.Menu;

/** Product CRUD screen backed by the menu_items and categories MySQL tables. */
public class ProductForm extends JPanel {
    private static final Color BG = new Color(247, 248, 250);
    private static final Color TEXT = new Color(36, 43, 51);
    private static final Color MUTED = new Color(105, 117, 132);
    private static final Color LINE = new Color(224, 228, 233);
    private static final Color ORANGE = new Color(255, 101, 55);
    private static final Color LIGHT = new Color(242, 244, 247);
    private final DefaultTableModel model = new DefaultTableModel(new String[] {"ID", "PRODUCT NAME", "IMAGE", "CATEGORY", "PRICE", "ACTIONS"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return column == 5; }
    };
    private final JTable table = new JTable(model);
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
    private final Map<Long, CategoryDAO.Category> categories = new HashMap<>();

    public ProductForm() {
        setLayout(new BorderLayout()); setBackground(BG);
        table.setRowSorter(sorter);
        add(header(), BorderLayout.NORTH); add(content(), BorderLayout.CENTER);
        configureTable(); reloadProducts();
    }

    private JPanel header() {
        JPanel header = new JPanel(new BorderLayout(16, 0)); header.setBackground(Color.WHITE); header.setBorder(new EmptyBorder(12, 18, 12, 18));
        header.add(label("Product Management", 18, Font.BOLD, TEXT), BorderLayout.WEST);
        JPanel controls = new JPanel(new BorderLayout(10, 0)); controls.setOpaque(false); controls.setPreferredSize(new Dimension(350, 36));
        JTextField search = new JTextField(); search.setToolTipText("Search products..."); search.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), new EmptyBorder(7, 10, 7, 10)));
        search.getDocument().addDocumentListener(new ChangeListener(() -> filter(search.getText()))); controls.add(search, BorderLayout.CENTER);
        JButton add = button("+ Add Product", ORANGE, Color.BLACK); add.addActionListener(e -> showProductForm(-1)); controls.add(add, BorderLayout.EAST); header.add(controls, BorderLayout.EAST); return header;
    }

    private JPanel content() {
        JPanel holder = new JPanel(new BorderLayout()); holder.setOpaque(false); holder.setBorder(new EmptyBorder(16, 18, 18, 18));
        JPanel card = new JPanel(new BorderLayout(0, 12)); card.setBackground(Color.WHITE); card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), new EmptyBorder(14, 14, 14, 14)));
        JPanel heading = new JPanel(); heading.setOpaque(false); heading.setLayout(new javax.swing.BoxLayout(heading, javax.swing.BoxLayout.Y_AXIS)); heading.add(label("Products", 16, Font.BOLD, TEXT)); heading.add(label("Products are loaded from your MySQL / phpMyAdmin database.", 10, Font.PLAIN, MUTED)); card.add(heading, BorderLayout.NORTH);
        JScrollPane pane = new JScrollPane(table); pane.setBorder(BorderFactory.createLineBorder(LINE)); pane.getViewport().setBackground(Color.WHITE); card.add(pane, BorderLayout.CENTER); holder.add(card, BorderLayout.CENTER); return holder;
    }

    private void configureTable() {
        table.setRowHeight(74); table.setBackground(Color.WHITE); table.setForeground(TEXT); table.setGridColor(LINE); table.setShowVerticalLines(false); table.setSelectionBackground(LIGHT); table.setSelectionForeground(TEXT);
        table.getTableHeader().setBackground(LIGHT); table.getTableHeader().setForeground(MUTED); table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 10)); table.getTableHeader().setReorderingAllowed(false);
        table.getColumnModel().getColumn(0).setMinWidth(0); table.getColumnModel().getColumn(0).setMaxWidth(0); table.getColumnModel().getColumn(0).setPreferredWidth(0);
        table.getColumnModel().getColumn(1).setPreferredWidth(210); table.getColumnModel().getColumn(2).setPreferredWidth(220); table.getColumnModel().getColumn(5).setPreferredWidth(130);
        CellRenderer cells = new CellRenderer(); for (int i = 1; i < 5; i++) table.getColumnModel().getColumn(i).setCellRenderer(cells);
        table.getColumnModel().getColumn(2).setCellRenderer(new ImageRenderer());
        table.getColumnModel().getColumn(5).setCellRenderer(new ActionRenderer()); table.getColumnModel().getColumn(5).setCellEditor(new ActionEditor());
    }

    /** Reloads SELECT results from menu_items so phpMyAdmin changes appear in this form. */
    private void reloadProducts() {
        try {
            categories.clear(); for (CategoryDAO.Category category : CategoryDAO.findActive()) categories.put(category.getId(), category);
            model.setRowCount(0);
            for (Menu product : MenuDAO.findAll(false)) model.addRow(new Object[] {product.getId(), product.getName(), product.getImagePath(), categoryName(product.getCategoryId()), money(product.getPrice()), ""});
        } catch (IllegalStateException exception) { showError("Could not load products from the database.", exception); }
    }

    private void filter(String query) { String text = query == null ? "" : query.trim(); sorter.setRowFilter(text.isEmpty() ? null : RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(text), 1, 2, 3)); }
    private String categoryName(long id) { CategoryDAO.Category category = categories.get(id); return category == null ? "Category #" + id : category.getName(); }
    private String displayPath(String path) { return path == null || path.isBlank() ? "No image" : new File(path).getName(); }
    private String money(BigDecimal price) { return "$" + price.setScale(2).toPlainString(); }

    private void showProductForm(int viewRow) {
        List<CategoryDAO.Category> options;
        try { options = CategoryDAO.findActive(); }
        catch (IllegalStateException exception) { showError("Could not load categories from the database.", exception); return; }
        if (options.isEmpty()) { JOptionPane.showMessageDialog(this, "Add at least one active category in phpMyAdmin before adding a product.", "No categories", JOptionPane.WARNING_MESSAGE); return; }
        boolean editing = viewRow >= 0; int row = editing ? table.convertRowIndexToModel(viewRow) : -1;
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), editing ? "Edit Product" : "Add Product", java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        JPanel form = new JPanel(new GridBagLayout()); form.setBackground(Color.WHITE); form.setBorder(new EmptyBorder(18, 20, 18, 20));
        JTextField name = new JTextField(20), price = new JTextField(20), imagePath = new JTextField(20), description = new JTextField(20);
        JComboBox<CategoryDAO.Category> category = new JComboBox<>(options.toArray(new CategoryDAO.Category[0]));
        if (editing) { name.setText(String.valueOf(model.getValueAt(row, 1))); imagePath.setText(valueAt(row, 2, "No image")); price.setText(valueAt(row, 4, "$0.00").replace("$", "")); selectCategory(category, String.valueOf(model.getValueAt(row, 3))); }
        addField(form, "Product name", name, 0); addField(form, "Category", category, 1); addField(form, "Price ($)", price, 2); addField(form, "Description", description, 3);
        form.add(label("Image", 11, Font.BOLD, TEXT), gbc(0, 4, 1, 1, 0, 0, new Insets(0, 0, 10, 12)));
        JPanel imageControls = new JPanel(new BorderLayout(7, 0)); imageControls.setOpaque(false); imageControls.add(imagePath, BorderLayout.CENTER); JButton browse = button("Browse", LIGHT, TEXT); browse.addActionListener(e -> chooseImage(dialog, imagePath)); imageControls.add(browse, BorderLayout.EAST); form.add(imageControls, gbc(1, 4, 1, 1, 1, 0, new Insets(0, 0, 10, 0)));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0)); actions.setOpaque(false); JButton cancel = button("Cancel", LIGHT, TEXT), save = button(editing ? "Save Changes" : "Add Product", ORANGE, Color.BLACK); cancel.addActionListener(e -> dialog.dispose()); save.addActionListener(e -> saveProduct(dialog, row, name, category, price, description, imagePath)); actions.add(cancel); actions.add(save); form.add(actions, gbc(0, 5, 2, 1, 1, 0, new Insets(8, 0, 0, 0)));
        dialog.setContentPane(form); dialog.pack(); dialog.setResizable(false); dialog.setLocationRelativeTo(this); dialog.setVisible(true);
    }

    private void chooseImage(JDialog dialog, JTextField target) { JFileChooser picker = new JFileChooser(); if (picker.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) target.setText(picker.getSelectedFile().getAbsolutePath()); }
    private void selectCategory(JComboBox<CategoryDAO.Category> box, String name) { for (int i = 0; i < box.getItemCount(); i++) if (box.getItemAt(i).getName().equals(name)) { box.setSelectedIndex(i); return; } }
    private String valueAt(int row, int column, String emptyValue) { Object raw = model.getValueAt(row, column); if (raw == null) return ""; String value = String.valueOf(raw); return emptyValue.equals(value) ? "" : value; }

    private void saveProduct(JDialog dialog, int row, JTextField name, JComboBox<CategoryDAO.Category> category, JTextField price, JTextField description, JTextField imagePath) {
        String title = name.getText().trim(); if (title.isEmpty()) { JOptionPane.showMessageDialog(dialog, "Product name is required.", "Missing details", JOptionPane.WARNING_MESSAGE); return; }
        BigDecimal amount; try { amount = new BigDecimal(price.getText().trim()); if (amount.signum() < 0) throw new NumberFormatException(); } catch (NumberFormatException exception) { JOptionPane.showMessageDialog(dialog, "Enter a valid positive price.", "Invalid price", JOptionPane.WARNING_MESSAGE); return; }
        try {
            long id = row >= 0 ? ((Number) model.getValueAt(row, 0)).longValue() : 0;
            Menu product = new Menu(id, ((CategoryDAO.Category) category.getSelectedItem()).getId(), title, description.getText().trim(), amount, imagePath.getText().trim(), true);
            boolean saved = row >= 0 ? MenuDAO.update(product) : MenuDAO.create(product) > 0;
            if (!saved) { JOptionPane.showMessageDialog(dialog, "The product was not saved.", "Save product", JOptionPane.WARNING_MESSAGE); return; }
            dialog.dispose(); reloadProducts();
        } catch (IllegalStateException exception) { showError("Could not save the product to the database.", exception); }
    }

    private void deleteProduct(int viewRow) {
        int row = table.convertRowIndexToModel(viewRow); String name = String.valueOf(model.getValueAt(row, 1));
        if (JOptionPane.showConfirmDialog(this, "Delete " + name + " from the database?", "Delete Product", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) return;
        try { if (!MenuDAO.delete(((Number) model.getValueAt(row, 0)).longValue())) JOptionPane.showMessageDialog(this, "Product was not found.", "Delete Product", JOptionPane.WARNING_MESSAGE); reloadProducts(); }
        catch (IllegalStateException exception) { showError("Could not delete the product. It may be used in an existing order.", exception); }
    }

    private void addField(JPanel form, String name, Component field, int row) { form.add(label(name, 11, Font.BOLD, TEXT), gbc(0, row, 1, 1, 0, 0, new Insets(0, 0, 10, 12))); form.add(field, gbc(1, row, 1, 1, 1, 0, new Insets(0, 0, 10, 0))); }
    private void showError(String message, Exception exception) { JOptionPane.showMessageDialog(this, message + "\n" + exception.getMessage(), "Database error", JOptionPane.ERROR_MESSAGE); }
    private JLabel label(String text, int size, int style, Color color) { JLabel label = new JLabel(text); label.setFont(new Font("SansSerif", style, size)); label.setForeground(color); return label; }
    private GridBagConstraints gbc(int x, int y, int width, int height, double wx, double wy, Insets insets) { GridBagConstraints c = new GridBagConstraints(); c.gridx=x; c.gridy=y; c.gridwidth=width; c.gridheight=height; c.weightx=wx; c.weighty=wy; c.fill=GridBagConstraints.BOTH; c.insets=insets; return c; }
    private JButton button(String text, Color background, Color foreground) { JButton button = new JButton(text); button.setBackground(background); button.setForeground(foreground); button.setFont(new Font("SansSerif", Font.BOLD, 11)); button.setFocusPainted(false); button.setBorder(new EmptyBorder(7, 11, 7, 11)); if (ORANGE.equals(background)) primaryButtonStyle(button); return button; }
    private void primaryButtonStyle(JButton button) { button.setOpaque(true); button.setContentAreaFilled(true); button.getModel().addChangeListener(e -> button.setBackground(button.getModel().isPressed() ? new Color(218, 75, 36) : ORANGE)); }

    private class CellRenderer extends DefaultTableCellRenderer { CellRenderer() { setBorder(new EmptyBorder(4, 9, 4, 7)); } @Override public Component getTableCellRendererComponent(JTable t, Object value, boolean selected, boolean focus, int row, int column) { JLabel cell = (JLabel) super.getTableCellRendererComponent(t, value, selected, focus, row, column); if (column == 2) cell.setText(value == null || String.valueOf(value).isBlank() ? "No image" : displayPath(String.valueOf(value))); cell.setBackground(selected ? LIGHT : Color.WHITE); cell.setForeground(column == 4 ? ORANGE : TEXT); cell.setFont(new Font("SansSerif", column == 1 || column == 4 ? Font.BOLD : Font.PLAIN, 11)); return cell; } }
    private class ImageRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focused, int row, int column) {
            JLabel image = new JLabel("No image", SwingConstants.CENTER);
            image.setOpaque(true); image.setBackground(selected ? LIGHT : Color.WHITE); image.setForeground(MUTED); image.setFont(new Font("SansSerif", Font.PLAIN, 10));
            String path = value == null ? "" : String.valueOf(value).trim();
            if (!path.isEmpty() && new File(path).isFile()) {
                javax.swing.ImageIcon original = new javax.swing.ImageIcon(path);
                Image scaled = original.getImage().getScaledInstance(72, 54, Image.SCALE_SMOOTH);
                image.setIcon(new javax.swing.ImageIcon(scaled)); image.setText("");
            }
            return image;
        }
    }
    private class ActionRenderer extends DefaultTableCellRenderer { @Override public Component getTableCellRendererComponent(JTable t, Object value, boolean selected, boolean focus, int row, int column) { JPanel actions = actions(); actions.setBackground(selected ? LIGHT : Color.WHITE); return actions; } }
    private class ActionEditor extends DefaultCellEditor { private int row; ActionEditor() { super(new javax.swing.JCheckBox()); setClickCountToStart(1); } @Override public Component getTableCellEditorComponent(JTable t, Object value, boolean selected, int viewRow, int column) { row = viewRow; JPanel actions = actions(); ((JButton) actions.getComponent(0)).addActionListener(e -> { fireEditingStopped(); SwingUtilities.invokeLater(() -> showProductForm(row)); }); ((JButton) actions.getComponent(1)).addActionListener(e -> { fireEditingStopped(); deleteProduct(row); }); return actions; } @Override public Object getCellEditorValue() { return ""; } }
    private JPanel actions() { JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 8)); panel.setOpaque(true); JButton edit = button("Edit", new Color(220, 239, 255), new Color(32, 91, 137)); JButton delete = button("Delete", new Color(255, 225, 225), new Color(170, 55, 55)); edit.setPreferredSize(new Dimension(50, 28)); delete.setPreferredSize(new Dimension(62, 28)); panel.add(edit); panel.add(delete); return panel; }
    private interface Changed { void changed(); }
    private static class ChangeListener implements javax.swing.event.DocumentListener { private final Changed action; ChangeListener(Changed action) { this.action = action; } public void insertUpdate(javax.swing.event.DocumentEvent event) { action.changed(); } public void removeUpdate(javax.swing.event.DocumentEvent event) { action.changed(); } public void changedUpdate(javax.swing.event.DocumentEvent event) { action.changed(); } }
}
