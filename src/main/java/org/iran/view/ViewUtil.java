package org.iran.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.function.Function;

/** Utilitários compartilhados pelas telas Swing. */
public final class ViewUtil {

    private static final String TITULO = "Sistema de Gerenciamento de Eventos";

    private ViewUtil() {}

    public static void info(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, TITULO, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void erro(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, TITULO, JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirmar(Component pai, String mensagem) {
        return JOptionPane.showConfirmDialog(pai, mensagem, TITULO, JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    /** Converte um valor possivelmente nulo em texto para exibir em campos e tabelas. */
    public static String texto(Object valor) {
        return valor == null ? "" : valor.toString();
    }

    /** Modelo de tabela somente leitura: a edição é feita pelo formulário, não pela célula. */
    public static DefaultTableModel modeloTabela(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }

    public static JTable criarTabela(DefaultTableModel modelo) {
        JTable tabela = new JTable(modelo);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        return tabela;
    }

    /** Adiciona "rótulo + campo" em uma linha de um painel com GridBagLayout. */
    public static void adicionarLinha(JPanel painel, int linha, String rotulo, JComponent campo) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 5, 3, 5);
        c.gridy = linha;

        c.gridx = 0;
        c.anchor = GridBagConstraints.EAST;
        painel.add(new JLabel(rotulo), c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        painel.add(campo, c);
    }

    /** Define como um objeto (ex.: um DTO) aparece escrito dentro de um JComboBox. */
    @SuppressWarnings("unchecked")
    public static <T> ListCellRenderer<Object> renderizador(Function<T, String> texto) {
        return new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                          boolean selecionado, boolean foco) {
                super.getListCellRendererComponent(lista, valor, indice, selecionado, foco);
                if (valor != null) {
                    setText(texto.apply((T) valor));
                }
                return this;
            }
        };
    }
}
