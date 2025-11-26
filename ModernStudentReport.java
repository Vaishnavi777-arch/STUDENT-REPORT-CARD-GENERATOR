package srivaishnavi;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class ModernStudentReport extends JFrame {

    // --- Color Palette ---
    private final Color SIDEBAR_COLOR = Color.decode("#2c3e50");
    private final Color BG_COLOR = Color.decode("#ecf0f1");
    private final Color SUCCESS_COLOR = Color.decode("#27ae60");
    private final Color DANGER_COLOR = Color.decode("#c0392b");
    private final Color ACCENT_COLOR = Color.decode("#2980b9");

    // --- Components ---
    private JTextField nameField;
    private JTextField[] markFields = new JTextField[5];
    private final String[] subjects = {"Mathematics", "Science", "English", "History", "Computer Sci"};
    private JTable table;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;

    public ModernStudentReport() {
        setTitle("Student Academic Report System");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);
        add(createMainContent(), BorderLayout.CENTER);
    }

    // --- 1. Sidebar (Input) ---
    private JPanel createSidebar() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(SIDEBAR_COLOR);
        panel.setPreferredSize(new Dimension(320, 0));
        panel.setBorder(new EmptyBorder(30, 20, 30, 20));

        JLabel title = new JLabel("Enter Marks");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        addLabelAndField(panel, "Student Name", nameField = createTextField());
        
        for (int i = 0; i < 5; i++) {
            markFields[i] = createTextField();
            addLabelAndField(panel, subjects[i], markFields[i]);
        }

        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        btnPanel.setBackground(SIDEBAR_COLOR);
        btnPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnPanel.setMaximumSize(new Dimension(500, 40));

        JButton addBtn = createButton("Add Student", SUCCESS_COLOR);
        addBtn.addActionListener(e -> addStudent());
        
        JButton clearBtn = createButton("Clear", ACCENT_COLOR);
        clearBtn.addActionListener(e -> clearForm());

        btnPanel.add(addBtn);
        btnPanel.add(clearBtn);
        panel.add(btnPanel);

        return panel;
    }

    // --- 2. Main Content (Table) ---
    private JPanel createMainContent() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_COLOR);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel tableTitle = new JLabel("Class Rankings (Auto-Sorted)");
        tableTitle.setFont(new Font("SansSerif", Font.PLAIN, 24));
        tableTitle.setBorder(new EmptyBorder(0, 0, 15, 0));
        panel.add(tableTitle, BorderLayout.NORTH);

        // Columns: Name, Total, %, Grade, Result, Button, (Hidden: Marks Array)
        String[] columns = {"Name", "Total", "%", "Grade", "Result", "Action", "RawMarks"};
        
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return column == 5; }
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if(columnIndex == 1) return Integer.class; // Sort Total numerically
                if(columnIndex == 2) return Double.class;
                return Object.class;
            }
        };

        table = new JTable(tableModel);
        styleTable(table);

        // Hide "RawMarks" column
        table.getColumnModel().getColumn(6).setMinWidth(0);
        table.getColumnModel().getColumn(6).setMaxWidth(0);
        table.getColumnModel().getColumn(6).setWidth(0);

        // Sorting
        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);
        List<RowSorter.SortKey> sortKeys = new ArrayList<>();
        sortKeys.add(new RowSorter.SortKey(1, SortOrder.DESCENDING)); 
        sorter.setSortKeys(sortKeys);

        // Button Renderer
        TableColumn buttonColumn = table.getColumnModel().getColumn(5);
        buttonColumn.setCellRenderer(new ButtonRenderer());
        buttonColumn.setCellEditor(new ButtonEditor(new JCheckBox()));

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        panel.add(sp, BorderLayout.CENTER);

        JButton deleteBtn = createButton("Delete Selected", DANGER_COLOR);
        deleteBtn.setPreferredSize(new Dimension(150, 40));
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row != -1) tableModel.removeRow(table.convertRowIndexToModel(row));
        });
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(BG_COLOR);
        bottomPanel.add(deleteBtn);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    // --- 3. Logic ---
    private void addStudent() {
        String name = nameField.getText().trim();
        if(name.isEmpty()) { JOptionPane.showMessageDialog(this, "Name Missing"); return; }
        
        int total = 0;
        int[] marks = new int[5];
        try {
            for(int i=0; i<5; i++) {
                int m = Integer.parseInt(markFields[i].getText().trim());
                if(m < 0 || m > 100) throw new Exception();
                marks[i] = m;
                total += m;
            }
            double p = total / 5.0;
            String grade = (p>=90)?"A+":(p>=80)?"A":(p>=70)?"B":(p>=60)?"C":(p>=50)?"D":"F";
            String result = (p>=40)?"PASS":"FAIL";
            
            tableModel.addRow(new Object[]{name, total, p, grade, result, "View Report", marks});
            sorter.sort();
            clearForm();
        } catch(Exception e) {
            JOptionPane.showMessageDialog(this, "Marks must be 0-100");
        }
    }

    private void clearForm() {
        nameField.setText("");
        for(JTextField tf : markFields) tf.setText("");
    }

    // --- 4. THE PURE JAVA GRAPHICS REPORT CARD ---
    private void openReportCard(String name, int[] marks, int total, double per, String grade, String result) {
        JDialog dialog = new JDialog(this, "Official Report Card: " + name, true);
        dialog.setSize(600, 750);
        dialog.setLocationRelativeTo(this);
        
        // Custom Panel that draws using Graphics2D (No HTML)
        JPanel reportPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                
                // Make lines smooth
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // 1. Paper Background
                g2.setColor(Color.WHITE);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // 2. Borders
                g2.setColor(new Color(44, 62, 80)); // Dark Blue Border
                g2.setStroke(new BasicStroke(4));
                g2.drawRect(20, 20, getWidth()-40, getHeight()-40);
                
                g2.setColor(new Color(211, 84, 0)); // Inner Orange Border
                g2.setStroke(new BasicStroke(1));
                g2.drawRect(28, 28, getWidth()-56, getHeight()-56);

                // 3. Header Text
                g2.setColor(Color.BLACK);
                g2.setFont(new Font("Serif", Font.BOLD, 32));
                drawCenteredString(g2, "NATIONAL HIGH SCHOOL", 80);
                
                g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
                drawCenteredString(g2, "Excellence in Education | Est. 1995", 105);
                
                // Divider
                g2.setColor(Color.GRAY);
                g2.drawLine(100, 120, getWidth()-100, 120);

                // 4. Student Details
                g2.setColor(Color.BLACK);
                g2.setFont(new Font("SansSerif", Font.BOLD, 18));
                g2.drawString("OFFICIAL MARK SHEET", 50, 160);
                
                g2.setFont(new Font("SansSerif", Font.PLAIN, 16));
                g2.drawString("Name: " + name, 50, 200);
                g2.drawString("Class: Grade 10", 50, 225);
                g2.drawString("Session: 2024-2025", 400, 200);

                // 5. The Marks Table (Drawing lines and text manually)
                int tableY = 260;
                int rowHeight = 35;
                
                // Table Header Box
                g2.setColor(new Color(236, 240, 241)); // Light Gray header
                g2.fillRect(50, tableY, getWidth()-100, rowHeight);
                g2.setColor(Color.BLACK);
                g2.drawRect(50, tableY, getWidth()-100, rowHeight);
                
                g2.setFont(new Font("SansSerif", Font.BOLD, 14));
                g2.drawString("SUBJECT", 70, tableY + 23);
                g2.drawString("MAX MARKS", 300, tableY + 23);
                g2.drawString("OBTAINED", 450, tableY + 23);
                
                // Table Rows
                g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
                int currentY = tableY + rowHeight;
                
                for (int i = 0; i < 5; i++) {
                    // Draw row box
                    g2.drawRect(50, currentY, getWidth()-100, rowHeight);
                    
                    // Draw Text
                    g2.drawString(subjects[i], 70, currentY + 23);
                    g2.drawString("100", 320, currentY + 23);
                    g2.drawString(String.valueOf(marks[i]), 470, currentY + 23);
                    
                    currentY += rowHeight;
                }

                // 6. Summary Box
                int summaryY = currentY + 30;
                g2.setColor(new Color(250, 250, 250));
                g2.fillRect(50, summaryY, getWidth()-100, 100);
                g2.setColor(Color.BLACK);
                g2.drawRect(50, summaryY, getWidth()-100, 100);
                
                g2.setFont(new Font("SansSerif", Font.BOLD, 16));
                g2.drawString("Total Score: " + total + " / 500", 70, summaryY + 35);
                g2.drawString("Percentage: " + String.format("%.2f", per) + "%", 350, summaryY + 35);
                
                g2.drawString("Final Result: ", 70, summaryY + 75);
                if(result.equals("PASS")) g2.setColor(new Color(39, 174, 96));
                else g2.setColor(Color.RED);
                g2.drawString(result, 180, summaryY + 75);
                
                g2.setColor(Color.BLACK);
                g2.drawString("Grade: " + grade, 350, summaryY + 75);

                // 7. Footer / Signatures
                int footerY = getHeight() - 100;
                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(1));
                
                g2.drawLine(50, footerY, 200, footerY);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
                g2.drawString("Class Teacher", 80, footerY + 20);
                
                g2.drawLine(350, footerY, 500, footerY);
                g2.drawString("Principal Signature", 380, footerY + 20);
                
                // Watermark (Optional)
                g2.setColor(new Color(200, 200, 200, 50)); // Very light gray transparent
                g2.setFont(new Font("Serif", Font.BOLD, 60));
                drawCenteredString(g2, "OFFICIAL COPY", 400);
            }
            
            // Helper to center text horizontally
            private void drawCenteredString(Graphics2D g, String text, int y) {
                FontMetrics metrics = g.getFontMetrics();
                int x = (getWidth() - metrics.stringWidth(text)) / 2;
                g.drawString(text, x, y);
            }
        };

        dialog.add(reportPanel);
        dialog.setVisible(true);
    }

    // --- UI Helpers ---
    private void addLabelAndField(JPanel panel, String labelText, JTextField field) {
        JLabel lbl = new JLabel(labelText);
        lbl.setForeground(new Color(189, 195, 199));
        panel.add(lbl);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(field);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
    }

    private JTextField createTextField() {
        JTextField tf = new JTextField();
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        tf.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(52, 73, 94)), new EmptyBorder(5, 10, 5, 10)));
        tf.setBackground(new Color(52, 73, 94));
        tf.setForeground(Color.WHITE);
        tf.setCaretColor(Color.WHITE);
        return tf;
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        return btn;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(45);
        table.setShowVerticalLines(false);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        table.getTableHeader().setBackground(Color.WHITE);
        
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for(int i=1; i<5; i++) table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
    }

    // --- Button Logic ---
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setBackground(ACCENT_COLOR);
            setForeground(Color.WHITE);
        }
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            setText("View Report");
            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private int modelRow;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.setBackground(ACCENT_COLOR);
            button.setForeground(Color.WHITE);
            
            button.addActionListener(e -> {
                fireEditingStopped();
                String name = (String) tableModel.getValueAt(modelRow, 0);
                int total = (Integer) tableModel.getValueAt(modelRow, 1);
                double per = (Double) tableModel.getValueAt(modelRow, 2);
                String grade = (String) tableModel.getValueAt(modelRow, 3);
                String res = (String) tableModel.getValueAt(modelRow, 4);
                int[] marks = (int[]) tableModel.getValueAt(modelRow, 6); 

                openReportCard(name, marks, total, per, grade, res);
            });
        }

        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            modelRow = table.convertRowIndexToModel(row);
            button.setText("View Report");
            return button;
        }
        public Object getCellEditorValue() { return "View Report"; }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ModernStudentReport().setVisible(true));
    }
}