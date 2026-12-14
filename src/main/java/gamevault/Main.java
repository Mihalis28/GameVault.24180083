package gamevault;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;

public class Main extends JFrame {
    private static final Color BG = new Color(18, 24, 42), PANEL = new Color(28, 36, 57), TEXT = new Color(232, 237, 250), ACCENT = new Color(116, 77, 220);
    // Попълнете собствените си данни за курсовата работа.
    private static final String AUTHOR = "Михалис Евангелос Гиоуванакис", FACULTY = "24180083", GROUP = "1973";
    private Database db;
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Заглавие", "Жанр", "Платформа", "Година", "Цена (€)"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JLabel status = new JLabel("Няма връзка с базата данни");
    public Main() {
        super("GameVault | Каталог с видеоигри");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 600); setMinimumSize(new Dimension(760, 420)); setLocationRelativeTo(null);
        JMenuBar bar = new JMenuBar(); JMenu menu = new JMenu("Меню");
        addItem(menu, "Свързване", this::login);
        addItem(menu, "Добавяне", () -> edit(false));
        addItem(menu, "Преглед", this::refresh);
        addItem(menu, "Редактиране", () -> edit(true));
        addItem(menu, "Изтриване", this::delete);
        menu.addSeparator(); addItem(menu, "Изход", this::dispose);
        bar.add(menu);
        JMenu help = new JMenu("Помощ"); addItem(help, "За приложението", this::about); bar.add(help); setJMenuBar(bar);
        JPanel top = new JPanel(new BorderLayout(8,8));
        JLabel title = new JLabel("GameVault — каталог с видеоигри");
        title.setForeground(new Color(190, 170, 255)); title.setFont(title.getFont().deriveFont(Font.BOLD, 32f)); top.add(title, BorderLayout.NORTH);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        button(buttons,"Свързване",this::login); button(buttons,"Добави",()->edit(false));
        button(buttons,"Обнови",this::refresh); button(buttons,"Редактирай",()->edit(true)); button(buttons,"Изтрий",this::delete);
        top.add(buttons,BorderLayout.SOUTH);
        JPanel content = new JPanel(new BorderLayout(10,10)); content.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));
        content.add(top,BorderLayout.NORTH); table.setRowHeight(38); table.setAutoCreateRowSorter(true); table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowGrid(false); table.setIntercellSpacing(new Dimension(0,0));
        table.setFillsViewportHeight(true); table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t,Object value,boolean selected,boolean focus,int row,int col) {
                super.getTableCellRendererComponent(t,value,selected,focus,row,col);
                setBackground(selected ? ACCENT : (row % 2 == 0 ? PANEL : BG)); setForeground(TEXT);
                setBorder(BorderFactory.createEmptyBorder(0,12,0,8)); return this;
            }
        });
        JScrollPane scroll = new JScrollPane(table); scroll.getViewport().setBackground(BG);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(57,68,96)));
        status.setBorder(BorderFactory.createEmptyBorder(8,4,4,4)); status.setForeground(new Color(251,191,100));
        content.add(scroll,BorderLayout.CENTER); content.add(status,BorderLayout.SOUTH); setContentPane(content);
    }
    private void addItem(JMenu menu,String name,Runnable action) { JMenuItem item=new JMenuItem(name); item.addActionListener(e->action.run()); menu.add(item); }
    private void button(JPanel panel,String name,Runnable action) { JButton b=new JButton(name); b.setBackground(name.equals("Изтрий") ? new Color(150,48,76) : name.equals("Свързване") ? new Color(35,91,170) : ACCENT); b.setForeground(Color.WHITE); b.setFocusPainted(false); b.setOpaque(true); b.setBorder(BorderFactory.createEmptyBorder(10,16,10,16)); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); b.addActionListener(e->action.run()); panel.add(b); }
    private void login() {
        JTextField server=new JTextField("127.0.0.1:1433"), user=new JTextField("gamevault_user"); JPasswordField pass=new JPasswordField();
        JPanel p=new JPanel(new GridLayout(0,2,8,8)); p.add(new JLabel("SQL Server:"));p.add(server);p.add(new JLabel("Потребител:"));p.add(user);p.add(new JLabel("Парола:"));p.add(pass);
        if(JOptionPane.showConfirmDialog(this,p,"Връзка с GameDB",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        Database candidate=new Database(server.getText().trim(),user.getText().trim(),new String(pass.getPassword()));
        try(Connection c=candidate.connect(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT TOP 0 * FROM dbo.Games")) { db=candidate; }
        catch(SQLException e){error(e);return;} refresh();
    }
    private boolean ready(){if(db!=null)return true; JOptionPane.showMessageDialog(this,"Първо изберете Свързване.");return false;}
    // SELECT: извличане на всички записи от таблицата.
    private void refresh(){if(!ready())return;
        try(Connection c=db.connect(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT ID, Title, Genre, Platform, ReleaseYear, Price FROM dbo.Games ORDER BY ID")){
            model.setRowCount(0); while(r.next())model.addRow(new Object[]{r.getInt(1),r.getString(2),r.getString(3),r.getString(4),r.getInt(5),r.getBigDecimal(6)});
            status.setForeground(new Color(99,220,170)); status.setText("Свързано с GameDB | Записи: "+model.getRowCount());
        }catch(SQLException e){error(e);}
    }
    private int selected(){int row=table.getSelectedRow();if(row<0){JOptionPane.showMessageDialog(this,"Изберете игра от таблицата.");return -1;}return table.convertRowIndexToModel(row);}
    // INSERT и UPDATE: параметризирани заявки с проверка на входните данни.
    private void edit(boolean update){if(!ready())return; int row=update?selected():-1;if(update&&row<0)return;
        String[] labels={"Заглавие","Жанр","Платформа","Година","Цена (€)"}; JTextField[] fields=new JTextField[5]; JPanel p=new JPanel(new GridLayout(0,2,8,8));
        for(int i=0;i<5;i++){fields[i]=new JTextField(update?model.getValueAt(row,i+1).toString():"");p.add(new JLabel(labels[i]));p.add(fields[i]);}
        while(JOptionPane.showConfirmDialog(this,p,update?"Редактиране":"Добавяне",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
            String title=fields[0].getText().trim(),genre=fields[1].getText().trim(),platform=fields[2].getText().trim(); int year; BigDecimal price;
            try{year=Integer.parseInt(fields[3].getText().trim());price=new BigDecimal(fields[4].getText().trim().replace(',','.'));
                if(title.isEmpty()||title.length()>100||genre.isEmpty()||genre.length()>50||platform.isEmpty()||platform.length()>50||year<1950||year>2100||price.signum()<0||price.compareTo(new BigDecimal("99999999.99"))>0||price.stripTrailingZeros().scale()>2)throw new IllegalArgumentException();
            }catch(IllegalArgumentException ex){JOptionPane.showMessageDialog(this,"Попълнете всички полета. Година: 1950–2100; цена: неотрицателна, до 2 десетични знака. Заглавие до 100, жанр и платформа до 50 знака.");continue;}
            String sql=update?"UPDATE dbo.Games SET Title=?, Genre=?, Platform=?, ReleaseYear=?, Price=? WHERE ID=?":"INSERT INTO dbo.Games (Title, Genre, Platform, ReleaseYear, Price) VALUES (?,?,?,?,?)";
            try(Connection c=db.connect();PreparedStatement s=c.prepareStatement(sql)){s.setString(1,title);s.setString(2,genre);s.setString(3,platform);s.setInt(4,year);s.setBigDecimal(5,price);if(update)s.setInt(6,(Integer)model.getValueAt(row,0));int n=s.executeUpdate();JOptionPane.showMessageDialog(this,n==1?"Записът е запазен.":"Записът вече не съществува.");}catch(SQLException e){error(e);return;}refresh();return;
        }
    }
    // DELETE: изтриване само на избрания запис по уникален ID.
    private void delete(){if(!ready())return;int row=selected();if(row<0)return;
        if(JOptionPane.showConfirmDialog(this,"Да се изтрие ли "+model.getValueAt(row,1)+"?","Потвърждение",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        try(Connection c=db.connect();PreparedStatement s=c.prepareStatement("DELETE FROM dbo.Games WHERE ID=?")){s.setInt(1,(Integer)model.getValueAt(row,0));s.executeUpdate();}catch(SQLException e){error(e);return;}refresh();
    }
    private void error(SQLException e){status.setForeground(new Color(255,130,145)); status.setText("Грешка при SQL операция");JOptionPane.showMessageDialog(this,e.getMessage(),"Грешка в базата данни",JOptionPane.ERROR_MESSAGE);}
    private void about() {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        String[] lines = {"GameVault", "Курсова работа по Основи на програмирането", " ", "Тема: Каталог с видеоигри", "Изготвил: " + AUTHOR, "Факултетен номер: " + FACULTY, "Група: " + GROUP, " ", "Java Swing, JDBC и MS SQL Server"};
        for (int i=0;i<lines.length;i++) { JLabel l=new JLabel(lines[i]); l.setBorder(BorderFactory.createEmptyBorder(3,4,3,4)); if(i==0){l.setFont(l.getFont().deriveFont(Font.BOLD,26f));l.setForeground(new Color(190,170,255));} p.add(l); }
        JOptionPane.showMessageDialog(this,p,"За приложението",JOptionPane.INFORMATION_MESSAGE);
    }
    private static void theme() {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); } catch(Exception ignored) {}
        String[] backgrounds={"Panel","OptionPane","MenuBar","Menu","MenuItem","PopupMenu","Table","TableHeader","Viewport","ScrollPane","TextField","PasswordField","Button","Label"};
        for(String key:backgrounds){ UIManager.put(key+".background",key.equals("Panel")||key.equals("OptionPane")||key.equals("Viewport")?BG:PANEL); UIManager.put(key+".foreground",TEXT); UIManager.put(key+".font",new Font("SansSerif",Font.PLAIN,14)); }
        UIManager.put("Table.selectionBackground",ACCENT); UIManager.put("Table.selectionForeground",Color.WHITE);
        UIManager.put("Menu.selectionBackground",ACCENT); UIManager.put("MenuItem.selectionBackground",ACCENT); UIManager.put("Menu.selectionForeground",Color.WHITE); UIManager.put("MenuItem.selectionForeground",Color.WHITE);
        UIManager.put("TextField.caretForeground",TEXT); UIManager.put("PasswordField.caretForeground",TEXT); UIManager.put("OptionPane.messageForeground",TEXT);
    }
    public static void main(String[] args){SwingUtilities.invokeLater(()->{theme();new Main().setVisible(true);});}
}
