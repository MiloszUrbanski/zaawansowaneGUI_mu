import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.ArrayList;
class Zadanie {
    private String nazwa;
    private boolean zrobione;
    private String priorytet;

    public Zadanie(String nazwa, boolean zrobione, String priorytet) {
        this.nazwa = nazwa;
        this.zrobione = zrobione;
        this.priorytet = priorytet;
    }

    public String getNazwa() { return nazwa; }
    public boolean isZrobione() { return zrobione; }
    public String getPriorytet() { return priorytet; }
    public void setNazwa(String n) { nazwa = n; }
    public void setZrobione(boolean z) { zrobione = z; }
    public void setPriorytet(String p) { priorytet = p; }
}

class MojaTabela extends AbstractTableModel {
    private List<Zadanie> lista;
    private String[] kolumny = {"Nazwa", "Status", "Priorytet"};
    public MojaTabela(List<Zadanie> l) {
        lista = l;
    }

    @Override
    public int getRowCount() { return lista.size(); }
    @Override
    public int getColumnCount() { return kolumny.length; }
    @Override
    public String getColumnName(int col) { return kolumny[col]; }
    @Override
    public Object getValueAt(int row, int col) {
        Zadanie z = lista.get(row);
        switch(col) {
            case 0: return z.getNazwa();
            case 1: return z.isZrobione();
            case 2: return z.getPriorytet();
            default: return null;
        }
    }

    @Override
    public void setValueAt(Object val, int row, int col) {
        Zadanie z = lista.get(row);
        switch(col) {
            case 0: z.setNazwa(val.toString()); break;
            case 1: z.setZrobione((boolean) val); break;
            case 2: z.setPriorytet(val.toString()); break;
        }
        fireTableCellUpdated(row, col);
    }

    @Override
    public boolean isCellEditable(int row, int col) { return true; }

    @Override
    public Class<?> getColumnClass(int col) {
        if (col == 1) return Boolean.class;
        return String.class;
    }

    public void dodaj(Zadanie z) {
        lista.add(z);
        fireTableRowsInserted(lista.size()-1, lista.size()-1);
    }

    public void usun(int row) {
        if(row >= 0 && row < lista.size()) {
            lista.remove(row);
            fireTableRowsDeleted(row, row);
        }
    }
}

class MojRenderer extends DefaultTableCellRenderer {
    @Override
    public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean focus, int row, int col) {
        Component c = super.getTableCellRendererComponent(t, val, sel, focus, row, col);
        String p = (String) val;
        if("Wysoki".equalsIgnoreCase(p)) c.setBackground(new Color(255,150,150));
        else if("Sredni".equalsIgnoreCase(p)) c.setBackground(new Color(255,255,180));
        else c.setBackground(Color.WHITE);
        if(sel) c.setBackground(c.getBackground().darker());
        return c;
    }
}

public class TaskManager extends JFrame {
    private MojaTabela model;
    private JTable tabela;

    public TaskManager() {
        setTitle("Menedżer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500,400);
        setLocationRelativeTo(null);

        List<Zadanie> lista = new ArrayList<>();
        model = new MojaTabela(lista);
        tabela = new JTable(model);

        tabela.getColumnModel().getColumn(2).setCellRenderer(new MojRenderer());

        JPanel panel = new JPanel(new GridLayout(2,1,5,5));
        JButton dodaj = new JButton("Dodaj");
        JButton usun = new JButton("Usun");
        panel.add(dodaj);
        panel.add(usun);

        JScrollPane scroll = new JScrollPane(tabela);
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panel, scroll);
        split.setDividerLocation(120);
        add(split);

        dodaj.addActionListener(e -> {
            String n = JOptionPane.showInputDialog(this, "Nazwa zadania:");
            if(n != null && !n.trim().isEmpty()) {
                String[] opcje = {"Wysoki","Sredni","Niski"};
                String p = (String) JOptionPane.showInputDialog(this,"Priorytet:","",JOptionPane.PLAIN_MESSAGE,null,opcje,opcje[1]);
                if(p != null) model.dodaj(new Zadanie(n,false,p));
            }
        });

        usun.addActionListener(e -> {
            int r = tabela.getSelectedRow();
            if(r >= 0) model.usun(r);
            else JOptionPane.showMessageDialog(this,"Nie wybrano zadania");
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TaskManager().setVisible(true));
    }
}
