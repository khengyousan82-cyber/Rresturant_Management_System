package view.seller;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.ImageIcon;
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

/** Product management page used by the seller workspace. */
public class ProductForm extends JPanel {
    private static final Color BG = new Color(247, 248, 250);
    private static final Color TEXT = new Color(36, 43, 51);
    private static final Color MUTED = new Color(105, 117, 132);
    private static final Color LINE = new Color(224, 228, 233);
    private static final Color ORANGE = new Color(255, 101, 55);
    private static final Color PANEL_LIGHT = new Color(242, 244, 247);

    private final DefaultTableModel model;
    private final JTable table;
    private final TableRowSorter<DefaultTableModel> sorter;

    public ProductForm() {
        setLayout(new BorderLayout());
        setBackground(BG);
        String[] columns = {"PRODUCT NAME", "IMAGE", "CATEGORY", "PRICE", "ACTIONS"};
        model = new DefaultTableModel(seedProducts(), columns) {
            @Override public boolean isCellEditable(int row, int column) { return column == 4; }
        };
        table = new JTable(model);
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        add(header(), BorderLayout.NORTH);
        add(productCard(), BorderLayout.CENTER);
    }

    private JPanel header() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(12, 18, 12, 18));
        header.add(label("Product Management", 18, Font.BOLD, TEXT), BorderLayout.WEST);
        JPanel controls = new JPanel(new BorderLayout(10, 0)); controls.setOpaque(false);
        JTextField search = new JTextField();
        search.setToolTipText("Search products..."); search.setFont(new Font("SansSerif", Font.PLAIN, 11));
        search.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), new EmptyBorder(7, 10, 7, 10)));
        search.getDocument().addDocumentListener(new DocumentChange(() -> filter(search.getText())));
        controls.add(search, BorderLayout.CENTER);
        JButton add = button("+  Add Product", ORANGE, Color.WHITE);
        add.addActionListener(e -> showProductForm(-1));
        controls.add(add, BorderLayout.EAST); controls.setPreferredSize(new Dimension(335, 36));
        header.add(controls, BorderLayout.EAST);
        return header;
    }

    private JPanel productCard() {
        JPanel holder = new JPanel(new BorderLayout()); holder.setOpaque(false); holder.setBorder(new EmptyBorder(16, 18, 18, 18));
        JPanel card = new JPanel(new BorderLayout(0, 12)); card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), new EmptyBorder(14, 14, 14, 14)));
        JPanel title = new JPanel(new BorderLayout()); title.setOpaque(false);
        JPanel text = new JPanel(); text.setOpaque(false); text.setLayout(new javax.swing.BoxLayout(text, javax.swing.BoxLayout.Y_AXIS));
        text.add(label("Products", 16, Font.BOLD, TEXT));
        text.add(label("Create and maintain menu products, prices, and images.", 10, Font.PLAIN, MUTED));
        title.add(text, BorderLayout.WEST); card.add(title, BorderLayout.NORTH);
        configureTable();
        JScrollPane scroll = new JScrollPane(table); scroll.setBorder(BorderFactory.createLineBorder(LINE)); scroll.getViewport().setBackground(Color.WHITE);
        card.add(scroll, BorderLayout.CENTER); holder.add(card, BorderLayout.CENTER);
        return holder;
    }

    private void configureTable() {
        table.setRowHeight(74); table.setBackground(Color.WHITE); table.setForeground(TEXT); table.setGridColor(LINE);
        table.setShowVerticalLines(false); table.setSelectionBackground(PANEL_LIGHT); table.setSelectionForeground(TEXT);
        table.getTableHeader().setBackground(PANEL_LIGHT); table.getTableHeader().setForeground(MUTED);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 10)); table.getTableHeader().setReorderingAllowed(false);
        table.getColumnModel().getColumn(0).setPreferredWidth(170); table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(130);
        ProductRenderer renderer = new ProductRenderer();
        for (int i = 0; i < 4; i++) table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        table.getColumnModel().getColumn(1).setCellRenderer(new ImageRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(new ActionRenderer());
        table.getColumnModel().getColumn(4).setCellEditor(new ActionEditor());
    }

    private void filter(String query) {
        String text = query == null ? "" : query.trim();
        sorter.setRowFilter(text.isEmpty() ? null : RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(text), 0, 2));
    }

    private void showProductForm(int row) {
        boolean edit = row >= 0;
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), edit ? "Edit Product" : "Add Product", DialogModality.modal());
        JPanel form = new JPanel(new GridBagLayout()); form.setBackground(Color.WHITE); form.setBorder(new EmptyBorder(18, 20, 18, 20));
        JTextField name = new JTextField(18), price = new JTextField(18);
        JComboBox<String> category = new JComboBox<>(new String[] {"Burgers", "Pizzas", "Pastas", "Salads", "Drinks", "Desserts"});
        final ImageIcon[] image = new ImageIcon[1];
        JLabel preview = new JLabel("No image", SwingConstants.CENTER); preview.setPreferredSize(new Dimension(110, 78));
        preview.setBorder(BorderFactory.createLineBorder(LINE)); preview.setForeground(MUTED);
        if (edit) {
            name.setText(String.valueOf(model.getValueAt(row, 0))); category.setSelectedItem(String.valueOf(model.getValueAt(row, 2)));
            price.setText(String.valueOf(model.getValueAt(row, 3)).replace("$", ""));
            Object old = model.getValueAt(row, 1); if (old instanceof ImageIcon) { image[0] = (ImageIcon) old; preview.setIcon(image[0]); preview.setText(""); }
        }
        JButton choose = button("Choose Image", PANEL_LIGHT, TEXT);
        choose.addActionListener(e -> {
            JFileChooser picker = new JFileChooser();
            if (picker.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                image[0] = scaledIcon(picker.getSelectedFile()); preview.setIcon(image[0]); preview.setText("");
            }
        });
        addField(form, "Product name", name, 0); addField(form, "Category", category, 1); addField(form, "Price ($)", price, 2);
        form.add(label("Product image", 11, Font.BOLD, TEXT), gbc(0, 3, 1, 1, 0, 0, new Insets(0, 0, 10, 12)));
        JPanel imageField = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); imageField.setOpaque(false); imageField.add(preview); imageField.add(choose);
        form.add(imageField, gbc(1, 3, 1, 1, 1, 0, new Insets(0, 0, 10, 0)));
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0)); controls.setOpaque(false);
        JButton cancel = button("Cancel", PANEL_LIGHT, TEXT), save = button(edit ? "Save Changes" : "Add Product", ORANGE, Color.WHITE);
        cancel.addActionListener(e -> dialog.dispose());
        save.addActionListener(e -> {
            if (name.getText().trim().isEmpty() || price.getText().trim().isEmpty()) { JOptionPane.showMessageDialog(dialog, "Product name and price are required.", "Missing details", JOptionPane.WARNING_MESSAGE); return; }
            Object[] values = {name.getText().trim(), image[0], category.getSelectedItem(), "$" + price.getText().trim(), ""};
            if (edit) for (int col = 0; col < values.length; col++) model.setValueAt(values[col], row, col); else model.addRow(values);
            dialog.dispose();
        });
        controls.add(cancel); controls.add(save); form.add(controls, gbc(0, 4, 2, 1, 1, 0, new Insets(8, 0, 0, 0)));
        dialog.setContentPane(form); dialog.pack(); dialog.setResizable(false); dialog.setLocationRelativeTo(this); dialog.setVisible(true);
    }

    private void addField(JPanel form, String name, Component field, int row) {
        form.add(label(name, 11, Font.BOLD, TEXT), gbc(0, row, 1, 1, 0, 0, new Insets(0, 0, 10, 12)));
        form.add(field, gbc(1, row, 1, 1, 1, 0, new Insets(0, 0, 10, 0)));
    }

    private ImageIcon scaledIcon(File image) {
        ImageIcon original = new ImageIcon(image.getAbsolutePath());
        Image scaled = original.getImage().getScaledInstance(92, 66, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    private Object[][] seedProducts() {
        return new Object[][] {{"Classic Burger", null, "Main Course", "$8.50", ""}, {"Caesar Salad", null, "Salad", "$6.00", ""}, {"Iced Latte", null, "Beverage", "$4.25", ""}, {"Chocolate Cake", null, "Dessert", "$5.50", ""}};
    }

    private JLabel label(String text, int size, int style, Color color) { JLabel l = new JLabel(text); l.setFont(new Font("SansSerif", style, size)); l.setForeground(color); return l; }
    private GridBagConstraints gbc(int x, int y, int w, int h, double wx, double wy, Insets insets) { GridBagConstraints c = new GridBagConstraints(); c.gridx=x; c.gridy=y; c.gridwidth=w; c.gridheight=h; c.weightx=wx; c.weighty=wy; c.fill=GridBagConstraints.BOTH; c.insets=insets; return c; }
    private JButton button(String text, Color background, Color foreground) { JButton b = new RoundedButton(text, background); b.setForeground(foreground); b.setFont(new Font("SansSerif", Font.BOLD, 11)); b.setBorder(new EmptyBorder(7, 11, 7, 11)); b.setFocusPainted(false); b.setContentAreaFilled(false); return b; }

    private class ProductRenderer extends DefaultTableCellRenderer { ProductRenderer() { setBorder(new EmptyBorder(4, 9, 4, 7)); } @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean selected, boolean focus, int row, int col) { JLabel l=(JLabel)super.getTableCellRendererComponent(t,v,selected,focus,row,col); l.setBackground(selected?PANEL_LIGHT:Color.WHITE); l.setForeground(TEXT); l.setFont(new Font("SansSerif", col==0||col==3?Font.BOLD:Font.PLAIN, 11)); return l; } }
    private class ImageRenderer extends DefaultTableCellRenderer { @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean selected, boolean focus, int row, int col) { JLabel l=new JLabel("No image", SwingConstants.CENTER); l.setOpaque(true); l.setBackground(selected?PANEL_LIGHT:Color.WHITE); l.setForeground(MUTED); if(v instanceof ImageIcon){l.setIcon((ImageIcon)v); l.setText("");} return l; } }
    private class ActionRenderer extends DefaultTableCellRenderer { @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean s,boolean f,int r,int c){ JPanel p=actionPanel(); p.setBackground(s?PANEL_LIGHT:Color.WHITE); return p; } }
    private class ActionEditor extends DefaultCellEditor { private int modelRow; ActionEditor(){super(new javax.swing.JCheckBox());setClickCountToStart(1);} @Override public Component getTableCellEditorComponent(JTable t,Object v,boolean s,int row,int col){ modelRow=t.convertRowIndexToModel(row); JPanel p=actionPanel(); ((JButton)p.getComponent(0)).addActionListener(e->{fireEditingStopped(); SwingUtilities.invokeLater(()->showProductForm(modelRow));}); ((JButton)p.getComponent(1)).addActionListener(e->{fireEditingStopped(); if(JOptionPane.showConfirmDialog(ProductForm.this,"Delete this product?","Delete Product",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE)==JOptionPane.YES_OPTION)model.removeRow(modelRow);}); return p;} @Override public Object getCellEditorValue(){return "";} }
    private JPanel actionPanel(){ JPanel p=new JPanel(new FlowLayout(FlowLayout.CENTER,4,8)); p.setOpaque(true); JButton edit=button("Edit",new Color(220,239,255),new Color(32,91,137)), delete=button("Delete",new Color(255,225,225),new Color(170,55,55)); edit.setPreferredSize(new Dimension(50,28)); delete.setPreferredSize(new Dimension(62,28)); p.add(edit);p.add(delete);return p; }
    private static class RoundedButton extends JButton { private final Color color; RoundedButton(String text,Color color){super(text);this.color=color;} @Override protected void paintComponent(Graphics g){Graphics2D d=(Graphics2D)g.create();d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);d.setColor(color);d.fillRoundRect(0,0,getWidth(),getHeight(),10,10);d.dispose();super.paintComponent(g);} }
    private interface Changed { void run(); }
    private static class DocumentChange implements javax.swing.event.DocumentListener { private final Changed changed; DocumentChange(Changed changed){this.changed=changed;} public void insertUpdate(javax.swing.event.DocumentEvent e){changed.run();} public void removeUpdate(javax.swing.event.DocumentEvent e){changed.run();} public void changedUpdate(javax.swing.event.DocumentEvent e){changed.run();} }
    private static class DialogModality { static java.awt.Dialog.ModalityType modal(){ return java.awt.Dialog.ModalityType.APPLICATION_MODAL; } }
}
