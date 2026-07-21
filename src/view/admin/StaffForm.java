package view.admin;

import dao.StaffDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/** Staff management CRUD screen backed by the users table. */
public class StaffForm extends JPanel {
    private static final Color BG = new Color(247, 248, 250), TEXT = new Color(36, 43, 51), MUTED = new Color(105, 117, 132), LINE = new Color(224, 228, 233), ORANGE = new Color(255, 101, 55), LIGHT = new Color(242, 244, 247);
    private final DefaultTableModel model = new DefaultTableModel(new String[] {"ID", "NAME", "EMAIL", "ROLE", "STATUS", "ACTIONS"}, 0) { @Override public boolean isCellEditable(int row, int column) { return column == 5; } };
    private final JTable table = new JTable(model);
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);

    public StaffForm() { setLayout(new BorderLayout()); setBackground(BG); table.setRowSorter(sorter); add(header(), BorderLayout.NORTH); add(content(), BorderLayout.CENTER); configureTable(); reloadStaff(); }

    private JPanel header() {
        JPanel header = new JPanel(new BorderLayout(16, 0)); header.setBackground(Color.WHITE); header.setBorder(new EmptyBorder(12, 18, 12, 18)); header.add(label("Staff Management", 18, Font.BOLD, TEXT), BorderLayout.WEST);
        JPanel controls = new JPanel(new BorderLayout(10, 0)); controls.setOpaque(false); controls.setPreferredSize(new Dimension(350, 36)); JTextField search = new JTextField(); search.setToolTipText("Search staff..."); search.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), new EmptyBorder(7, 10, 7, 10))); search.getDocument().addDocumentListener(new ChangeListener(() -> filter(search.getText()))); controls.add(search, BorderLayout.CENTER); JButton add = button("+ Add Staff", ORANGE, Color.BLACK); add.addActionListener(e -> showStaffForm(-1)); controls.add(add, BorderLayout.EAST); header.add(controls, BorderLayout.EAST); return header;
    }

    private JPanel content() {
        JPanel holder = new JPanel(new BorderLayout()); holder.setOpaque(false); holder.setBorder(new EmptyBorder(16, 18, 18, 18)); JPanel card = new JPanel(new BorderLayout(0, 12)); card.setBackground(Color.WHITE); card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), new EmptyBorder(14, 14, 14, 14))); JPanel title = new JPanel(); title.setOpaque(false); title.setLayout(new javax.swing.BoxLayout(title, javax.swing.BoxLayout.Y_AXIS)); title.add(label("Staff Accounts", 16, Font.BOLD, TEXT)); title.add(label("Staff records are loaded from the users table in phpMyAdmin.", 10, Font.PLAIN, MUTED)); card.add(title, BorderLayout.NORTH); JScrollPane pane = new JScrollPane(table); pane.setBorder(BorderFactory.createLineBorder(LINE)); pane.getViewport().setBackground(Color.WHITE); card.add(pane, BorderLayout.CENTER); holder.add(card, BorderLayout.CENTER); return holder;
    }

    private void configureTable() {
        table.setRowHeight(58); table.setBackground(Color.WHITE); table.setForeground(TEXT); table.setGridColor(LINE); table.setShowVerticalLines(false); table.setSelectionBackground(LIGHT); table.getTableHeader().setBackground(LIGHT); table.getTableHeader().setForeground(MUTED); table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 10)); table.getTableHeader().setReorderingAllowed(false); table.getColumnModel().getColumn(0).setMinWidth(0); table.getColumnModel().getColumn(0).setMaxWidth(0); table.getColumnModel().getColumn(0).setPreferredWidth(0); table.getColumnModel().getColumn(1).setPreferredWidth(180); table.getColumnModel().getColumn(2).setPreferredWidth(240); table.getColumnModel().getColumn(5).setPreferredWidth(130); CellRenderer renderer = new CellRenderer(); for (int column = 1; column < 5; column++) table.getColumnModel().getColumn(column).setCellRenderer(renderer); table.getColumnModel().getColumn(5).setCellRenderer(new ActionRenderer()); table.getColumnModel().getColumn(5).setCellEditor(new ActionEditor());
    }

    private void reloadStaff() { try { model.setRowCount(0); for (StaffDAO.Staff staff : StaffDAO.findAll()) model.addRow(new Object[] {staff.getId(), staff.getName(), staff.getEmail(), staff.getRole(), staff.isActive() ? "Active" : "Inactive", ""}); } catch (IllegalStateException exception) { error("Could not load staff from the database.", exception); } }
    private void filter(String query) { String text = query == null ? "" : query.trim(); sorter.setRowFilter(text.isEmpty() ? null : RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(text), 1, 2, 3, 4)); }

    private void showStaffForm(int viewRow) {
        boolean editing = viewRow >= 0; int row = editing ? table.convertRowIndexToModel(viewRow) : -1; JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), editing ? "Edit Staff" : "Add Staff", java.awt.Dialog.ModalityType.APPLICATION_MODAL); JPanel form = new JPanel(new GridBagLayout()); form.setBackground(Color.WHITE); form.setBorder(new EmptyBorder(18, 20, 18, 20)); JTextField name = new JTextField(20), email = new JTextField(20), password = new JTextField(20); JComboBox<String> role = new JComboBox<>(new String[] {"Seller", "Admin"}); JComboBox<String> status = new JComboBox<>(new String[] {"Active", "Inactive"});
        if (editing) { name.setText(String.valueOf(model.getValueAt(row, 1))); email.setText(String.valueOf(model.getValueAt(row, 2))); role.setSelectedItem(String.valueOf(model.getValueAt(row, 3))); status.setSelectedItem(String.valueOf(model.getValueAt(row, 4))); }
        addField(form, "Full name", name, 0); addField(form, "Email", email, 1); addField(form, editing ? "New password (optional)" : "Password", password, 2); addField(form, "Role", role, 3); addField(form, "Status", status, 4); JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0)); actions.setOpaque(false); JButton cancel = button("Cancel", LIGHT, TEXT), save = button(editing ? "Save Changes" : "Add Staff", ORANGE, Color.BLACK); cancel.addActionListener(e -> dialog.dispose()); save.addActionListener(e -> save(dialog, row, name, email, password, role, status)); actions.add(cancel); actions.add(save); form.add(actions, gbc(0, 5, 2, 1, 1, 0, new Insets(8, 0, 0, 0))); dialog.setContentPane(form); dialog.pack(); dialog.setResizable(false); dialog.setLocationRelativeTo(this); dialog.setVisible(true);
    }

    private void save(JDialog dialog, int row, JTextField name, JTextField email, JTextField password, JComboBox<String> role, JComboBox<String> status) {
        String fullName = name.getText().trim(), address = email.getText().trim(), secret = password.getText(); if (fullName.isEmpty() || address.isEmpty() || (row < 0 && secret.isBlank())) { JOptionPane.showMessageDialog(dialog, "Name, email, and password are required for a new staff account.", "Missing details", JOptionPane.WARNING_MESSAGE); return; } if (!address.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) { JOptionPane.showMessageDialog(dialog, "Enter a valid email address.", "Invalid email", JOptionPane.WARNING_MESSAGE); return; }
        try { boolean saved = row < 0 ? StaffDAO.create(fullName, address, secret, String.valueOf(role.getSelectedItem()), "Active".equals(status.getSelectedItem())) > 0 : StaffDAO.update(((Number) model.getValueAt(row, 0)).longValue(), fullName, address, secret, String.valueOf(role.getSelectedItem()), "Active".equals(status.getSelectedItem())); if (!saved) { JOptionPane.showMessageDialog(dialog, "The staff record was not saved.", "Staff", JOptionPane.WARNING_MESSAGE); return; } dialog.dispose(); reloadStaff(); } catch (IllegalStateException exception) { error("Could not save the staff record.", exception); }
    }

    private void delete(int viewRow) { int row = table.convertRowIndexToModel(viewRow); String name = String.valueOf(model.getValueAt(row, 1)); if (JOptionPane.showConfirmDialog(this, "Delete " + name + " from the users table?", "Delete Staff", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) return; try { if (!StaffDAO.delete(((Number) model.getValueAt(row, 0)).longValue())) JOptionPane.showMessageDialog(this, "Staff account was not found.", "Delete Staff", JOptionPane.WARNING_MESSAGE); reloadStaff(); } catch (IllegalStateException exception) { error("Could not delete this staff account. It may be used by orders.", exception); } }

    private void addField(JPanel form, String name, Component field, int row) { form.add(label(name, 11, Font.BOLD, TEXT), gbc(0, row, 1, 1, 0, 0, new Insets(0, 0, 10, 12))); form.add(field, gbc(1, row, 1, 1, 1, 0, new Insets(0, 0, 10, 0))); }
    private void error(String text, Exception exception) { JOptionPane.showMessageDialog(this, text + "\n" + exception.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE); }
    private JLabel label(String text, int size, int style, Color color) { JLabel label = new JLabel(text); label.setFont(new Font("SansSerif", style, size)); label.setForeground(color); return label; }
    private GridBagConstraints gbc(int x, int y, int width, int height, double wx, double wy, Insets insets) { GridBagConstraints c = new GridBagConstraints(); c.gridx=x; c.gridy=y; c.gridwidth=width; c.gridheight=height; c.weightx=wx; c.weighty=wy; c.fill=GridBagConstraints.BOTH; c.insets=insets; return c; }
    private JButton button(String text, Color bg, Color fg) { JButton button = new JButton(text); button.setBackground(bg); button.setForeground(fg); button.setFont(new Font("SansSerif", Font.BOLD, 11)); button.setFocusPainted(false); button.setBorder(new EmptyBorder(7, 11, 7, 11)); if (ORANGE.equals(bg)) primaryButtonStyle(button); return button; }
    private void primaryButtonStyle(JButton button) { button.setOpaque(true); button.setContentAreaFilled(true); button.getModel().addChangeListener(e -> button.setBackground(button.getModel().isPressed() ? new Color(218, 75, 36) : ORANGE)); }
    private class CellRenderer extends DefaultTableCellRenderer { CellRenderer() { setBorder(new EmptyBorder(4, 9, 4, 7)); } @Override public Component getTableCellRendererComponent(JTable source, Object value, boolean selected, boolean focus, int row, int column) { JLabel cell = (JLabel) super.getTableCellRendererComponent(source, value, selected, focus, row, column); cell.setBackground(selected ? LIGHT : Color.WHITE); cell.setForeground(column == 4 && "Active".equals(value) ? new Color(27, 130, 105) : TEXT); cell.setFont(new Font("SansSerif", column == 1 ? Font.BOLD : Font.PLAIN, 11)); return cell; } }
    private class ActionRenderer extends DefaultTableCellRenderer { @Override public Component getTableCellRendererComponent(JTable source, Object value, boolean selected, boolean focus, int row, int column) { JPanel panel = actions(); panel.setBackground(selected ? LIGHT : Color.WHITE); return panel; } }
    private class ActionEditor extends DefaultCellEditor { private int row; ActionEditor() { super(new javax.swing.JCheckBox()); setClickCountToStart(1); } @Override public Component getTableCellEditorComponent(JTable source, Object value, boolean selected, int viewRow, int column) { row=viewRow; JPanel panel=actions(); ((JButton)panel.getComponent(0)).addActionListener(e -> { fireEditingStopped(); SwingUtilities.invokeLater(() -> showStaffForm(row)); }); ((JButton)panel.getComponent(1)).addActionListener(e -> { fireEditingStopped(); delete(row); }); return panel; } @Override public Object getCellEditorValue() { return ""; } }
    private JPanel actions() { JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 8)); panel.setOpaque(true); JButton edit = button("Edit", new Color(220,239,255), new Color(32,91,137)); JButton delete = button("Delete", new Color(255,225,225), new Color(170,55,55)); edit.setPreferredSize(new Dimension(50,28)); delete.setPreferredSize(new Dimension(62,28)); panel.add(edit); panel.add(delete); return panel; }
    private interface Changed { void changed(); }
    private static class ChangeListener implements javax.swing.event.DocumentListener { private final Changed changed; ChangeListener(Changed changed) { this.changed=changed; } public void insertUpdate(javax.swing.event.DocumentEvent e) { changed.changed(); } public void removeUpdate(javax.swing.event.DocumentEvent e) { changed.changed(); } public void changedUpdate(javax.swing.event.DocumentEvent e) { changed.changed(); } }
}
