package org.iran.view;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.time.LocalDate;
import java.time.format.*;
import java.util.function.BooleanSupplier;
import org.iran.controller.*;
import org.iran.dto.*;

/** View completa. Os Controllers e DTOs devem seguir o contrato fornecido. */
public class GerenciamentoEventosFrame extends JFrame {
    private final EventoController eventoController = new EventoController();
    private final LocalController localController = new LocalController();
    private final ParticipanteController participanteController = new ParticipanteController();
    private final CredencialController credencialController = new CredencialController();
    private final InscricaoController inscricaoController = new InscricaoController();
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final Color NAVY = new Color(24, 48, 85);
    private static final Color BLUE = new Color(34, 96, 190);
    private static final Color BG = new Color(245, 247, 251);
    private static final Color TEXT = new Color(33, 45, 64);
    private final CardLayout cards = new CardLayout();
    private final JPanel pages = new JPanel(cards);
    private final JPanel navigation = new JPanel();

    public final DefaultTableModel eventosModel = model("ID", "Nome", "Data", "Local");
    public final DefaultTableModel locaisModel = model("ID", "Nome", "Capacidade", "Endereço");
    public final DefaultTableModel participantesModel = model("ID", "Nome", "E-mail", "Telefone", "Credencial");
    public final DefaultTableModel inscricoesModel = model("ID evento", "Evento", "ID participante", "Participante");

    public final JTable tblEventos = table(eventosModel);
    public final JTable tblLocais = table(locaisModel);
    public final JTable tblParticipantes = table(participantesModel);
    public final JTable tblInscricoes = table(inscricoesModel);

    // Combos acessíveis para carregamento pelos Controllers.
    public final JComboBox<Item> cmbEventoInscricao = new JComboBox<>();
    public final JComboBox<Item> cmbParticipanteInscricao = new JComboBox<>();

    public GerenciamentoEventosFrame() {
        super("Sistema de Gerenciamento de Eventos");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(900, 610));
        setSize(1100, 720);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(header(), BorderLayout.NORTH);
        add(sidebar(), BorderLayout.WEST);
        pages.setBackground(BG);
        pages.add(eventosPage(), "Eventos");
        pages.add(locaisPage(), "Locais");
        pages.add(participantesPage(), "Participantes");
        pages.add(inscricoesPage(), "Inscrições");
        add(pages, BorderLayout.CENTER);
        executar(() -> navigate("Eventos"));
    }

    private JPanel header() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(23, 62, 126));
        p.setBorder(new EmptyBorder(16, 24, 16, 24));
        JLabel l = new JLabel("▣   SISTEMA DE GERENCIAMENTO DE EVENTOS");
        l.setFont(new Font("SansSerif", Font.BOLD, 18));
        l.setForeground(Color.WHITE);
        p.add(l);
        return p;
    }

    private JPanel sidebar() {
        navigation.setLayout(new BoxLayout(navigation, BoxLayout.Y_AXIS));
        navigation.setBackground(NAVY);
        navigation.setBorder(new EmptyBorder(22, 12, 12, 12));
        navigation.setPreferredSize(new Dimension(195, 0));
        for (String name : new String[]{"Eventos", "Locais", "Participantes", "Inscrições"}) {
            JButton b = new JButton("  " + name);
            b.setName("nav" + name);
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            b.setMaximumSize(new Dimension(175, 45));
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setForeground(Color.WHITE);
            b.setBackground(NAVY);
            b.setFocusPainted(false);
            b.setBorder(new EmptyBorder(10, 12, 10, 12));
            b.setFont(new Font("SansSerif", Font.BOLD, 13));
            b.addActionListener(e -> executar(() -> navigate(name)));
            navigation.add(b);
            navigation.add(Box.createVerticalStrut(7));
        }
        return navigation;
    }

    private void navigate(String name) {
        cards.show(pages, name);
        for (Component c : navigation.getComponents()) {
            if (c instanceof JButton) {
                JButton b = (JButton)c;
                b.setBackground(b.getName().equals("nav" + name) ? BLUE : NAVY);
            }
        }
        switch (name) {
            case "Eventos": listarEventos(); break;
            case "Locais": listarLocais(); break;
            case "Participantes": listarParticipantes(); break;
            case "Inscrições": atualizarInscricoes(); break;
        }
    }

    private JPanel basePage(String title, String subtitle) {
        JPanel p = new JPanel(new BorderLayout(0, 18));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(24, 26, 24, 26));
        JPanel head = new JPanel(new GridLayout(2, 1, 0, 5));
        head.setOpaque(false);
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("SansSerif", Font.BOLD, 26));
        heading.setForeground(TEXT);
        JLabel sub = new JLabel(subtitle);
        sub.setForeground(new Color(105, 115, 132));
        head.add(heading);
        head.add(sub);
        p.add(head, BorderLayout.NORTH);
        return p;
    }

    private JPanel eventosPage() {
        JPanel p = basePage("Eventos", "Cadastro, consulta, alteração e exclusão de eventos");
        JPanel panel = card();
        panel.add(toolbar("Eventos cadastrados", new String[]{"Novo evento", "Editar", "Excluir", "Atualizar"},
                new Runnable[]{this::eventoDialog, this::editarEvento, this::excluirEvento, this::listarEventos}), BorderLayout.NORTH);
        panel.add(new JScrollPane(tblEventos), BorderLayout.CENTER);
        p.add(panel, BorderLayout.CENTER);
        return p;
    }

    private JPanel locaisPage() {
        JPanel p = basePage("Locais", "Cadastre os locais onde os eventos acontecerão");
        JPanel panel = card();
        panel.add(toolbar("Locais cadastrados", new String[]{"Novo local", "Consultar", "Atualizar"},
                new Runnable[]{this::localDialog, this::consultarLocal, this::listarLocais}), BorderLayout.NORTH);
        panel.add(new JScrollPane(tblLocais), BorderLayout.CENTER);
        p.add(panel, BorderLayout.CENTER);
        return p;
    }

    private JPanel participantesPage() {
        JPanel p = basePage("Participantes", "Cadastro de participantes e emissão de credenciais");
        JPanel panel = card();
        panel.add(toolbar("Participantes cadastrados", new String[]{"Novo participante", "Emitir credencial", "Consultar", "Atualizar"},
                new Runnable[]{this::participanteDialog, this::credencialDialog,
                        this::consultarParticipante, this::listarParticipantes}), BorderLayout.NORTH);
        panel.add(new JScrollPane(tblParticipantes), BorderLayout.CENTER);
        p.add(panel, BorderLayout.CENTER);
        return p;
    }

    private JPanel inscricoesPage() {
        JPanel p = basePage("Inscrições", "Gerencie o relacionamento entre participantes e eventos");
        JPanel content = new JPanel(new BorderLayout(0, 15));
        content.setOpaque(false);
        JPanel form = card();
        JPanel fields = new JPanel(new GridLayout(2, 2, 14, 10));
        fields.setOpaque(false);
        fields.add(fieldLabel("Evento"));
        fields.add(fieldLabel("Participante"));
        fields.add(cmbEventoInscricao);
        fields.add(cmbParticipanteInscricao);
        form.add(fields, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 12));
        buttons.setOpaque(false);
        JButton add = action("Inscrever", true);
        add.addActionListener(e -> executar(this::inscreverParticipante));
        JButton remove = action("Cancelar inscrição", false);
        remove.addActionListener(e -> executar(this::cancelarInscricao));
        buttons.add(add);
        buttons.add(remove);
        form.add(buttons, BorderLayout.SOUTH);
        content.add(form, BorderLayout.NORTH);
        JPanel list = card();
        list.add(toolbar("Inscrições registradas", new String[]{"Por evento", "Por participante", "Atualizar"},
                new Runnable[]{this::porEvento, this::porParticipante, this::atualizarInscricoes}), BorderLayout.NORTH);
        list.add(new JScrollPane(tblInscricoes), BorderLayout.CENTER);
        content.add(list, BorderLayout.CENTER);
        p.add(content, BorderLayout.CENTER);
        return p;
    }

    private JPanel toolbar(String title, String[] actions, Runnable[] callbacks) {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0, 0, 14, 0));
        JLabel label = new JLabel(title);
        label.setFont(new Font("SansSerif", Font.BOLD, 16));
        label.setForeground(TEXT);
        p.add(label, BorderLayout.NORTH);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        for (int i = 0; i < actions.length; i++) {
            JButton b = action(actions[i], i == 0);
            final Runnable callback = callbacks[i];
            b.addActionListener(e -> executar(callback));
            buttons.add(b);
        }
        p.add(buttons, BorderLayout.CENTER);
        return p;
    }

    private JPanel card() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(Color.WHITE);
        p.setBorder(new CompoundBorder(new LineBorder(new Color(222, 228, 238), 1, true), new EmptyBorder(20, 20, 20, 20)));
        return p;
    }

    private static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    private static JTable table(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(32);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setFont(new Font("SansSerif", Font.PLAIN, 13));
        t.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        t.getTableHeader().setBackground(new Color(233, 238, 246));
        t.setGridColor(new Color(232, 235, 241));
        t.setFillsViewportHeight(true);
        return t;
    }

    private JButton action(String text, boolean primary) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        b.setBackground(primary ? BLUE : new Color(234, 238, 244));
        b.setForeground(primary ? Color.WHITE : TEXT);
        b.setOpaque(true);
        b.setBorder(new CompoundBorder(new LineBorder(primary ? BLUE : new Color(215, 221, 230), 1, true), new EmptyBorder(8, 13, 8, 13)));
        return b;
    }

    private static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(TEXT);
        l.setFont(new Font("SansSerif", Font.BOLD, 13));
        return l;
    }

    private JPanel row(String name, JComponent component) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        p.add(fieldLabel(name), BorderLayout.NORTH);
        p.add(component, BorderLayout.CENTER);
        return p;
    }

    private void dialog(String title, JPanel form, BooleanSupplier save) {
        JDialog d = new JDialog(this, title, true);
        d.setLayout(new BorderLayout());
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(Color.WHITE);
        wrap.setBorder(new EmptyBorder(22, 25, 12, 25));
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("SansSerif", Font.BOLD, 22));
        heading.setForeground(TEXT);
        wrap.add(heading, BorderLayout.NORTH);
        wrap.add(form, BorderLayout.CENTER);
        d.add(wrap, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        buttons.setBackground(Color.WHITE);
        JButton cancel = action("Cancelar", false);
        cancel.addActionListener(e -> d.dispose());
        JButton submit = action("Salvar", true);
        submit.addActionListener(e -> executar(() -> { if (save.getAsBoolean()) d.dispose(); }));
        buttons.add(cancel);
        buttons.add(submit);
        d.add(buttons, BorderLayout.SOUTH);
        d.setSize(520, 430);
        d.setLocationRelativeTo(this);
        d.setVisible(true);
    }

    private JPanel form(int rows) {
        JPanel p = new JPanel(new GridLayout(rows, 1, 0, 10));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(16, 0, 0, 0));
        return p;
    }

    // Integração MVC: a View já extrai, converte e apresenta os dados.
    private void executar(Runnable acao) {
        try { acao.run(); }
        catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Não foi possível concluir a operação: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void mensagem(String texto) { JOptionPane.showMessageDialog(this, texto); }
    private boolean resultado(boolean sucesso, String texto, Runnable atualizar) {
        JOptionPane.showMessageDialog(this, texto, sucesso ? "Sucesso" : "Erro", sucesso ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
        if (sucesso) executar(atualizar);
        return sucesso;
    }
    private Long selecionado(JTable tabela, int coluna) {
        int linha = tabela.getSelectedRow();
        if (linha < 0) { mensagem("Selecione um registro na tabela."); return null; }
        return ((Number)tabela.getModel().getValueAt(tabela.convertRowIndexToModel(linha), coluna)).longValue();
    }
    private Long idCombo(JComboBox<Item> combo) {
        Item item = (Item) combo.getSelectedItem();
        return item == null ? null : item.getId();
    }
    private void selecionar(JComboBox<Item> combo, Long id) {
        for (int i=0; i<combo.getItemCount(); i++)
            if (combo.getItemAt(i).getId().equals(id)) { combo.setSelectedIndex(i); return; }
        combo.setSelectedIndex(-1);
    }
    private boolean confirmar(String texto) {
        return JOptionPane.showConfirmDialog(this, texto, "Confirmação", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
    private void eventoDialog() { eventoDialog(null); }
    private void editarEvento() {
        Long id = selecionado(tblEventos, 0);
        if (id == null) return;
        EventoResponseDTO dto = eventoController.getById(id);
        if (dto == null) { mensagem("Evento não encontrado."); return; }
        eventoDialog(dto);
    }
    private void eventoDialog(EventoResponseDTO anterior) {
        JTextField nome = new JTextField();
        JTextField data = new JTextField();
        JComboBox<Item> local = new JComboBox<>();
        JTextArea descricao = new JTextArea(3,25);
        descricao.setLineWrap(true); descricao.setWrapStyleWord(true);
        for (LocalResponseDTO l : localController.getAll()) local.addItem(new Item(l.getId(), l.getNome()));
        if (anterior != null) {
            nome.setText(anterior.getNome()); 
            data.setText(anterior.getData());
            descricao.setText(anterior.getDescricao()); selecionar(local, anterior.getLocalId());
        }
        JPanel f = form(4);
        f.add(row("Nome *", nome)); f.add(row("Data (dd/MM/aaaa) *", data));
        f.add(row("Local *", local)); f.add(row("Descrição", new JScrollPane(descricao)));
        dialog(anterior == null ? "Novo evento" : "Editar evento", f, () -> {
            if (nome.getText().trim().isEmpty() || idCombo(local)==null) { mensagem("Informe o nome e selecione um local."); return false; }
            String dia;
            try { dia = data.getText().trim(); }
            catch (DateTimeParseException ex) { mensagem("Informe uma data válida (dd/MM/aaaa)."); return false; }
            EventoDTO dto = new EventoDTO();
            dto.setNome(nome.getText().trim()); dto.setData(dia); dto.setDescricao(descricao.getText()); dto.setLocalId(idCombo(local));
            EventoResponseDTO r;
            if (anterior == null) r = eventoController.add(dto);
            else { dto.setId(anterior.getId()); r = eventoController.update(dto); }
            return resultado(r.isSucesso(), r.getMensagem(), this::listarEventos);
        });
    }
    private void listarEventos() {
        List<EventoResponseDTO> lista = eventoController.getAll();
        eventosModel.setRowCount(0);
        for (EventoResponseDTO e : lista) eventosModel.addRow(new Object[]{e.getId(), e.getNome(), e.getData(), e.getLocalNome()});
    }
    private void excluirEvento() {
        Long id = selecionado(tblEventos,0);
        if (id == null || !confirmar("Deseja excluir o evento?")) return;
        EventoResponseDTO r = eventoController.remove(id);
        resultado(r.isSucesso(), r.getMensagem(), this::listarEventos);
    }
    private void localDialog() {
        JTextField nome = new JTextField(), capacidade = new JTextField(), endereco = new JTextField();
        JPanel f = form(3); f.add(row("Nome *",nome)); f.add(row("Capacidade *",capacidade)); f.add(row("Endereço *",endereco));
        dialog("Novo local", f, () -> {
            int cap;
            try { cap = Integer.parseInt(capacidade.getText().trim()); if (cap <= 0) throw new NumberFormatException(); }
            catch (NumberFormatException ex) { mensagem("Informe uma capacidade inteira positiva."); return false; }
            if (nome.getText().trim().isEmpty() || endereco.getText().trim().isEmpty()) { mensagem("Preencha nome e endereço."); return false; }
            LocalDTO dto = new LocalDTO(); dto.setNome(nome.getText().trim()); dto.setCapacidade(cap); dto.setEndereco(endereco.getText().trim());
            LocalResponseDTO r = localController.add(dto);
            return resultado(r.isSucesso(), r.getMensagem(), this::listarLocais);
        });
    }
    private void listarLocais() {
        List<LocalResponseDTO> lista = localController.getAll(); locaisModel.setRowCount(0);
        for (LocalResponseDTO l : lista) locaisModel.addRow(new Object[]{l.getId(),l.getNome(),l.getCapacidade(),l.getEndereco()});
    }
    private void consultarLocal() {
        Long id = selecionado(tblLocais,0); if (id == null) return;
        LocalResponseDTO l = localController.getById(id);
        if (l == null) { mensagem("Local não encontrado."); return; }
        mensagem("Nome: " + l.getNome() + "\nCapacidade: " + l.getCapacidade() + "\nEndereço: " + l.getEndereco());
    }
    private void participanteDialog() {
        JTextField nome = new JTextField(), email = new JTextField(), telefone = new JTextField();
        JPanel f = form(3); f.add(row("Nome *",nome)); f.add(row("E-mail *",email)); f.add(row("Telefone",telefone));
        dialog("Novo participante", f, () -> {
            if (nome.getText().trim().isEmpty() || email.getText().trim().isEmpty()) { mensagem("Informe nome e e-mail."); return false; }
            ParticipanteDTO dto = new ParticipanteDTO(); dto.setNome(nome.getText().trim()); dto.setEmail(email.getText().trim()); dto.setTelefone(telefone.getText().trim());
            ParticipanteResponseDTO r = participanteController.add(dto);
            return resultado(r.isSucesso(),r.getMensagem(),this::listarParticipantes);
        });
    }
    private void listarParticipantes() {
        List<ParticipanteResponseDTO> lista = participanteController.getAll(); participantesModel.setRowCount(0);
        for (ParticipanteResponseDTO p : lista) participantesModel.addRow(new Object[]{p.getId(),p.getNome(),p.getEmail(),p.getTelefone(),p.getCodigoCredencial()});
    }
    private void consultarParticipante() {
        Long id = selecionado(tblParticipantes,0); if (id == null) return;
        ParticipanteResponseDTO p = participanteController.getById(id);
        if (p == null) { mensagem("Participante não encontrado."); return; }
        mensagem("Nome: " + p.getNome() + "\nE-mail: " + p.getEmail() + "\nTelefone: " + p.getTelefone() + "\nCredencial: " + (p.getCodigoCredencial()==null ? "Não emitida" : p.getCodigoCredencial()));
    }
    private void credencialDialog() {
        Long id = selecionado(tblParticipantes,0); if (id == null) return;
        JTextField codigo = new JTextField();
        JComboBox<String> tipo = new JComboBox<>(new String[]{"Participante","Palestrante","Organizador","Convidado"});
        JPanel f = form(2); f.add(row("Código *",codigo)); f.add(row("Tipo *",tipo));
        dialog("Emitir credencial",f,() -> {
            if (codigo.getText().trim().isEmpty()) { mensagem("Informe o código."); return false; }
            CredencialDTO dto = new CredencialDTO(); dto.setCodigo(codigo.getText().trim()); dto.setTipo((String)tipo.getSelectedItem()); dto.setIdParticipante(id);
            CredencialResponseDTO r = credencialController.emitir(dto);
            return resultado(r.isSucesso(),r.getMensagem(),this::listarParticipantes);
        });
    }
    private void atualizarInscricoes() {
        Long e = idCombo(cmbEventoInscricao), p = idCombo(cmbParticipanteInscricao);
        cmbEventoInscricao.removeAllItems(); cmbParticipanteInscricao.removeAllItems();
        for (EventoResponseDTO dto : eventoController.getAll()) cmbEventoInscricao.addItem(new Item(dto.getId(),dto.getNome()));
        for (ParticipanteResponseDTO dto : participanteController.getAll()) cmbParticipanteInscricao.addItem(new Item(dto.getId(),dto.getNome()));
        if (e != null) selecionar(cmbEventoInscricao,e); if (p != null) selecionar(cmbParticipanteInscricao,p);
        listarInscricoes();
    }
    private InscricaoDTO inscricao(Long e, Long p) {
        InscricaoDTO dto = new InscricaoDTO(); dto.setIdEvento(e); dto.setIdParticipante(p); return dto;
    }
    private void inscreverParticipante() {
        Long e = idCombo(cmbEventoInscricao), p = idCombo(cmbParticipanteInscricao);
        if (e == null || p == null) { mensagem("Selecione evento e participante."); return; }
        InscricaoResponseDTO r = inscricaoController.inscrever(inscricao(e,p));
        resultado(r.isSucesso(),r.getMensagem(),this::listarInscricoes);
    }
    private void cancelarInscricao() {
        Long e = selecionado(tblInscricoes,0); if (e == null) return;
        Long p = selecionado(tblInscricoes,2);
        if (!confirmar("Deseja cancelar a inscrição selecionada?")) return;
        InscricaoResponseDTO r = inscricaoController.cancelar(inscricao(e,p));
        resultado(r.isSucesso(),r.getMensagem(),this::listarInscricoes);
    }
    private void preencherInscricoes(List<InscricaoResponseDTO> lista) {
        inscricoesModel.setRowCount(0);
        for (InscricaoResponseDTO i : lista) inscricoesModel.addRow(new Object[]{i.getIdEvento(),i.getNomeEvento(),i.getIdParticipante(),i.getNomeParticipante()});
    }
    private void listarInscricoes() { preencherInscricoes(inscricaoController.getAll()); }
    private void porEvento() {
        Long id = idCombo(cmbEventoInscricao); if (id == null) { mensagem("Selecione um evento."); return; }
        preencherInscricoes(inscricaoController.listarPorEvento(id));
    }
    private void porParticipante() {
        Long id = idCombo(cmbParticipanteInscricao); if (id == null) { mensagem("Selecione um participante."); return; }
        preencherInscricoes(inscricaoController.listarPorParticipante(id));
    }

    /** Item para JComboBox: apresenta nome, mas preserva o ID. */
    public static class Item {
        private final Long id;
        private final String descricao;
        public Item(Long id, String descricao) { this.id = id; this.descricao = descricao; }
        public Long getId() { return id; }
        @Override public String toString() { return descricao; }
    }
}
