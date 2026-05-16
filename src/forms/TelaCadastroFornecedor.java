package forms;

import dao.FornecedorDAO;
import dao.ContatoFornecedorDAO;
import dao.EnderecoFornecedorDAO;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import models.Fornecedor;
import models.ContatoFornecedor;
import models.EnderecoFornecedor;

public class TelaCadastroFornecedor extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(TelaCadastroFornecedor.class.getName());

    private Integer idFornecedorAtual = null;
    private boolean modoEdicao = false;

    private List<EnderecoFornecedor> listaEnderecos = new ArrayList<>();
    private List<ContatoFornecedor> listaContatos = new ArrayList<>();

    public TelaCadastroFornecedor() {
        initComponents();
        configurarTabelas();
        iniciarTelaNovoFornecedor();
    }

    public TelaCadastroFornecedor(int idFornecedor) {
        initComponents();
        configurarTabelas();
        carregarFornecedorParaEdicao(idFornecedor);
    }

    private void iniciarTelaNovoFornecedor() {
        idFornecedorAtual = null;
        modoEdicao = false;
        lbIdResult.setText("Fornecedor novo");
        btnCadastrar.setText("Cadastrar");
    }

    private void carregarFornecedorParaEdicao(int idFornecedor) {

        this.idFornecedorAtual = idFornecedor;
        this.modoEdicao = true;

        FornecedorDAO fornecedorDAO = new FornecedorDAO();
        Fornecedor a = fornecedorDAO.buscarPorId(idFornecedor);

        txtNome.setText(a.getNome());
        txtEmail.setText(a.getEmail());

        lbIdResult.setText(String.valueOf(idFornecedor));

        // carregar listas
        EnderecoFornecedorDAO endDAO = new EnderecoFornecedorDAO();
        ContatoFornecedorDAO contDAO = new ContatoFornecedorDAO();

        listaEnderecos = endDAO.listarEnderecosPorFornecedor(idFornecedor);
        listaContatos = contDAO.listarContatosPorFornecedor(idFornecedor);

        atualizarTabelaEnderecos();
        atualizarTabelaContatos();

        btnCadastrar.setText("Atualizar");
    }

    private void configurarTabelas() {

        tblListaContatos.setModel(new DefaultTableModel(
                new Object[]{"Número"}, 0
        ));

        tblListaEnderecos.setModel(new DefaultTableModel(
                new Object[]{"CEP", "Estado", "Cidade", "Rua", "Número", "Complemento"}, 0
        ));
    }

    private void atualizarTabelaContatos() {

        DefaultTableModel modelo = (DefaultTableModel) tblListaContatos.getModel();
        modelo.setRowCount(0);

        for (ContatoFornecedor c : listaContatos) {
            modelo.addRow(new Object[]{
                c.getNumero()
            });
        }
    }

    private void atualizarTabelaEnderecos() {

        DefaultTableModel modelo = (DefaultTableModel) tblListaEnderecos.getModel();
        modelo.setRowCount(0);

        for (EnderecoFornecedor e : listaEnderecos) {
            modelo.addRow(new Object[]{
                e.getCep(),
                e.getEstado(),
                e.getCidade(),
                e.getRua(),
                e.getNumero(),
                e.getComplemento()
            });
        }
    }

    private boolean validarContato(String numero) {

        // remove espaços, parênteses, traços
        numero = numero.replaceAll("[^0-9]", "");

        // deve ter DDD + número (10 ou 11 dígitos)
        if (numero.length() != 10 && numero.length() != 11) {
            return false;
        }

        return numero.matches("\\d+");
    }

    private boolean validarEndereco() {

        if (txtCep.getText().trim().isEmpty()) {
            return false;
        }
        if (txtEstado.getText().trim().isEmpty()) {
            return false;
        }
        if (txtCidade.getText().trim().isEmpty()) {
            return false;
        }
        if (txtRua.getText().trim().isEmpty()) {
            return false;
        }

        String cep = txtCep.getText().replaceAll("\\D", "");

        // CEP deve ter 8 dígitos
        if (cep.length() != 8) {
            return false;
        }

        // estado deve ter 2 letras
        if (txtEstado.getText().trim().length() != 2) {
            return false;
        }

        return true;
    }

    private void atualizarFornecedor() {

        if (idFornecedorAtual == null) {
            JOptionPane.showMessageDialog(this, "Nenhum fornecedor selecionado para edição!");
            return;
        }

        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setId(idFornecedorAtual);
        fornecedor.setNome(txtNome.getText());
        fornecedor.setEmail(txtEmail.getText());

        FornecedorDAO dao = new FornecedorDAO();
        dao.atualizar(fornecedor);

        EnderecoFornecedorDAO endDAO = new EnderecoFornecedorDAO();
        ContatoFornecedorDAO contDAO = new ContatoFornecedorDAO();

        endDAO.excluirPorFornecedor(idFornecedorAtual);
        contDAO.excluirPorFornecedor(idFornecedorAtual);

        for (EnderecoFornecedor e : listaEnderecos) {
            endDAO.inserir(idFornecedorAtual, e);
        }

        for (ContatoFornecedor c : listaContatos) {
            contDAO.inserir(idFornecedorAtual, c);
        }

        JOptionPane.showMessageDialog(this, "Fornecedor atualizado!");

        this.dispose();

        TelaListaFornecedores tela = new TelaListaFornecedores();
        tela.setLocationRelativeTo(null);
        tela.setVisible(true);
    }

    private void inserirFornecedor() {

        String nome = txtNome.getText().trim();
        String email = txtEmail.getText().trim();

        if (nome.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe o nome do fornecedor!");
            return;
        }

        if (email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe o e-mail do fornecedor!");
            return;
        }

        if (listaEnderecos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Adicione pelo menos um endereço!");
            return;
        }

        if (listaContatos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Adicione pelo menos um contato!");
            return;
        }

        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setNome(nome);
        fornecedor.setEmail(email);

        FornecedorDAO fornecedorDAO = new FornecedorDAO();
        int idFornecedor = fornecedorDAO.inserir(fornecedor);

        if (idFornecedor == -1) {
            JOptionPane.showMessageDialog(this, "Erro ao cadastrar fornecedor!");
            return;
        }

        EnderecoFornecedorDAO enderecoDAO = new EnderecoFornecedorDAO();
        ContatoFornecedorDAO contatoDAO = new ContatoFornecedorDAO();

        for (EnderecoFornecedor e : listaEnderecos) {
            enderecoDAO.inserir(idFornecedor, e);
        }

        for (ContatoFornecedor c : listaContatos) {
            contatoDAO.inserir(idFornecedor, c);
        }

        JOptionPane.showMessageDialog(this, "Fornecedor cadastrado com sucesso!");

        listaEnderecos.clear();
        listaContatos.clear();

        ((DefaultTableModel) tblListaEnderecos.getModel()).setRowCount(0);
        ((DefaultTableModel) tblListaContatos.getModel()).setRowCount(0);

        txtNome.setText("");
        txtEmail.setText("");
        lbIdResult.setText("Fornecedor novo");

        modoEdicao = false;
        idFornecedorAtual = null;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        lbTitle = new javax.swing.JLabel();
        lbId = new javax.swing.JLabel();
        lbIdResult = new javax.swing.JLabel();
        lbNome = new javax.swing.JLabel();
        txtCep = new javax.swing.JTextField();
        lbEmail = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        lbContato = new javax.swing.JLabel();
        txtContato = new javax.swing.JTextField();
        btnAddContato = new javax.swing.JButton();
        lbListaContatos = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblListaContatos = new javax.swing.JTable();
        lbCep = new javax.swing.JLabel();
        txtNome = new javax.swing.JTextField();
        lbEstado = new javax.swing.JLabel();
        txtEstado = new javax.swing.JTextField();
        lbCidade = new javax.swing.JLabel();
        txtCidade = new javax.swing.JTextField();
        lbBairro = new javax.swing.JLabel();
        txtBairro = new javax.swing.JTextField();
        lbComplemento = new javax.swing.JLabel();
        txtComplemento = new javax.swing.JTextField();
        lbRua = new javax.swing.JLabel();
        txtRua = new javax.swing.JTextField();
        lbNumero = new javax.swing.JLabel();
        txtNumero = new javax.swing.JTextField();
        btnAddEndereco = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblListaEnderecos = new javax.swing.JTable();
        lbListaEnderecos = new javax.swing.JLabel();
        btnLimpar = new javax.swing.JButton();
        btnCadastrar = new javax.swing.JButton();
        btnVoltar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Cadastro de Fornecedor");

        jPanel2.setBackground(new java.awt.Color(204, 204, 204));

        lbTitle.setFont(new java.awt.Font("Segoe UI", 0, 48)); // NOI18N
        lbTitle.setText("CADASTRO DE FORNECEDOR");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lbTitle)
                .addGap(163, 163, 163))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lbTitle, javax.swing.GroupLayout.DEFAULT_SIZE, 80, Short.MAX_VALUE)
        );

        lbId.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        lbId.setText("ID Fornecedor:");

        lbIdResult.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        lbIdResult.setText("XXXX");

        lbNome.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        lbNome.setText("Nome completo:");

        txtCep.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N

        lbEmail.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        lbEmail.setText("E-mail:");

        txtEmail.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N

        lbContato.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        lbContato.setText("Contato:");

        txtContato.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N

        btnAddContato.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnAddContato.setText("Adicionar Contato");
        btnAddContato.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddContatoActionPerformed(evt);
            }
        });

        lbListaContatos.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        lbListaContatos.setText("Lista de contatos:");

        tblListaContatos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tblListaContatos);

        lbCep.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        lbCep.setText("CEP:");

        txtNome.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N

        lbEstado.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        lbEstado.setText("Estado:");

        txtEstado.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N

        lbCidade.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        lbCidade.setText("Cidade:");

        txtCidade.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N

        lbBairro.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        lbBairro.setText("Bairro:");

        txtBairro.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N

        lbComplemento.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        lbComplemento.setText("Complemento:");

        txtComplemento.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N

        lbRua.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        lbRua.setText("Rua:");

        txtRua.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N

        lbNumero.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        lbNumero.setText("Nº:");

        txtNumero.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N

        btnAddEndereco.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnAddEndereco.setText("Adicionar Endereço");
        btnAddEndereco.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddEnderecoActionPerformed(evt);
            }
        });

        tblListaEnderecos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(tblListaEnderecos);

        lbListaEnderecos.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        lbListaEnderecos.setText("Lista de endereços:");

        btnLimpar.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        btnLimpar.setText("Limpar");
        btnLimpar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimparActionPerformed(evt);
            }
        });

        btnCadastrar.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        btnCadastrar.setText("Cadastrar");
        btnCadastrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCadastrarActionPerformed(evt);
            }
        });

        btnVoltar.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        btnVoltar.setText("Voltar");
        btnVoltar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVoltarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(86, 86, 86)
                        .addComponent(btnAddContato)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnAddEndereco)
                        .addGap(175, 175, 175))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbNome)
                            .addComponent(txtNome, javax.swing.GroupLayout.PREFERRED_SIZE, 334, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbEmail)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(txtContato)
                                .addComponent(txtEmail)
                                .addComponent(lbContato)
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 334, Short.MAX_VALUE)))
                        .addGap(39, 39, 39)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(txtBairro, javax.swing.GroupLayout.PREFERRED_SIZE, 375, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txtComplemento))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(lbCep)
                                        .addGap(178, 178, 178)
                                        .addComponent(lbEstado))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(txtCep, javax.swing.GroupLayout.PREFERRED_SIZE, 212, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(txtEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 93, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(lbCidade)
                                        .addGap(0, 0, Short.MAX_VALUE))
                                    .addComponent(txtCidade)))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(lbBairro)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(lbComplemento, javax.swing.GroupLayout.PREFERRED_SIZE, 158, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                                        .addComponent(lbRua)
                                        .addGap(0, 0, Short.MAX_VALUE)))
                                .addGap(32, 32, 32))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(txtRua, javax.swing.GroupLayout.PREFERRED_SIZE, 375, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lbNumero)
                                    .addComponent(txtNumero, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(0, 98, Short.MAX_VALUE))
                            .addComponent(jScrollPane2)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(lbListaContatos)
                                .addGap(188, 188, 188)
                                .addComponent(lbListaEnderecos))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(351, 351, 351)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(btnLimpar)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(lbId)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(lbIdResult))))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(504, 504, 504)
                                .addComponent(btnCadastrar)))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(431, 431, 431)
                .addComponent(btnVoltar)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbId)
                    .addComponent(lbIdResult))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbNome)
                    .addComponent(lbCep)
                    .addComponent(lbEstado)
                    .addComponent(lbCidade))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtCep, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNome, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCidade, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbEmail)
                    .addComponent(lbBairro)
                    .addComponent(lbComplemento))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtBairro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtComplemento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbContato)
                    .addComponent(lbRua)
                    .addComponent(lbNumero))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtContato, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtRua, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNumero, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAddContato)
                    .addComponent(btnAddEndereco))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbListaContatos)
                    .addComponent(lbListaEnderecos))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 111, Short.MAX_VALUE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnLimpar)
                    .addComponent(btnCadastrar))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnVoltar)
                .addGap(0, 19, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnVoltarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVoltarActionPerformed
        TelaFornecedor telaFornecedor = new TelaFornecedor();
        telaFornecedor.setLocationRelativeTo(null);
        telaFornecedor.setVisible(true);

        this.dispose();
    }//GEN-LAST:event_btnVoltarActionPerformed

    private void btnAddContatoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddContatoActionPerformed
        String numero = txtContato.getText().trim();

        if (!validarContato(numero)) {
            JOptionPane.showMessageDialog(this,
                    "Contato inválido! Use DDD + número (ex: 11999999999)");
            return;
        }

        ContatoFornecedor c = new ContatoFornecedor();
        c.setNumero(txtContato.getText());

        listaContatos.add(c);

        atualizarTabelaContatos();

        txtContato.setText("");
    }//GEN-LAST:event_btnAddContatoActionPerformed

    private void btnAddEnderecoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddEnderecoActionPerformed
        if (!validarEndereco()) {
            JOptionPane.showMessageDialog(this,
                    "Preencha corretamente os campos obrigatórios do endereço! Obs: CEP com 8 dígitos e estado com duas letras.");
            return;
        }

        EnderecoFornecedor e = new EnderecoFornecedor();

        e.setCep(txtCep.getText());
        e.setEstado(txtEstado.getText());
        e.setCidade(txtCidade.getText());
        e.setRua(txtRua.getText());
        e.setNumero(txtNumero.getText());
        e.setComplemento(txtComplemento.getText());

        listaEnderecos.add(e);

        atualizarTabelaEnderecos();

        txtCep.setText("");
        txtEstado.setText("");
        txtCidade.setText("");
        txtBairro.setText("");
        txtRua.setText("");
        txtNumero.setText("");
        txtComplemento.setText("");
        txtContato.setText("");
    }//GEN-LAST:event_btnAddEnderecoActionPerformed

    private void btnLimparActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimparActionPerformed
        // 1. Limpar campos de texto
        txtNome.setText("");
        txtEmail.setText("");

        txtCep.setText("");
        txtEstado.setText("");
        txtCidade.setText("");
        txtBairro.setText("");
        txtRua.setText("");
        txtNumero.setText("");
        txtComplemento.setText("");
        txtContato.setText("");

        // 2. Limpar listas (memória)
        listaEnderecos.clear();
        listaContatos.clear();

        // 3. Limpar tabelas
        DefaultTableModel modeloEnd = (DefaultTableModel) tblListaEnderecos.getModel();
        modeloEnd.setRowCount(0);

        DefaultTableModel modeloCont = (DefaultTableModel) tblListaContatos.getModel();
        modeloCont.setRowCount(0);

        // 4. Resetar ID (se tiver auto controle visual)
        lbIdResult.setText("XXXX");

        JOptionPane.showMessageDialog(this, "Formulário limpo!");
    }//GEN-LAST:event_btnLimparActionPerformed

    private void btnCadastrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCadastrarActionPerformed
        if (modoEdicao) {
            atualizarFornecedor();
        } else {
            inserirFornecedor();
        }
    }//GEN-LAST:event_btnCadastrarActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new TelaCadastroFornecedor().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddContato;
    private javax.swing.JButton btnAddEndereco;
    private javax.swing.JButton btnCadastrar;
    private javax.swing.JButton btnLimpar;
    private javax.swing.JButton btnVoltar;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lbBairro;
    private javax.swing.JLabel lbCep;
    private javax.swing.JLabel lbCidade;
    private javax.swing.JLabel lbComplemento;
    private javax.swing.JLabel lbContato;
    private javax.swing.JLabel lbEmail;
    private javax.swing.JLabel lbEstado;
    private javax.swing.JLabel lbId;
    private javax.swing.JLabel lbIdResult;
    private javax.swing.JLabel lbListaContatos;
    private javax.swing.JLabel lbListaEnderecos;
    private javax.swing.JLabel lbNome;
    private javax.swing.JLabel lbNumero;
    private javax.swing.JLabel lbRua;
    private javax.swing.JLabel lbTitle;
    private javax.swing.JTable tblListaContatos;
    private javax.swing.JTable tblListaEnderecos;
    private javax.swing.JTextField txtBairro;
    private javax.swing.JTextField txtCep;
    private javax.swing.JTextField txtCidade;
    private javax.swing.JTextField txtComplemento;
    private javax.swing.JTextField txtContato;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtEstado;
    private javax.swing.JTextField txtNome;
    private javax.swing.JTextField txtNumero;
    private javax.swing.JTextField txtRua;
    // End of variables declaration//GEN-END:variables
}
