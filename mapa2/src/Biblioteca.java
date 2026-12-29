
package mapa2.src;

import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

abstract class ItemBiblioteca {

    private Long id;
    private String titulo;

    public ItemBiblioteca(Long id, String titulo) {
        setId(id);
        setTitulo(titulo);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID deve ser positivo!");
        }
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("Título não pode ser vazio!");
        }
        this.titulo = titulo.trim();
    }

    public abstract double calcularMulta(long diasAtraso);
}

class Livro extends ItemBiblioteca {

    private String isbn;
    private String autor;
    private int ano;
    private String categoria;
    private boolean emprestado;

    public Livro(Long id, String titulo, String isbn, String autor,
                 int ano, String categoria) {

        super(id, titulo);

        setIsbn(isbn);
        setAutor(autor);
        setAno(ano);
        setCategoria(categoria);
        this.emprestado = false;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new IllegalArgumentException("ISBN não pode ser vazio!");
        }
        this.isbn = isbn.trim();
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        if (autor == null || autor.trim().isEmpty()) {
            throw new IllegalArgumentException("Autor não pode ser vazio!");
        }
        this.autor = autor.trim();
    }

    public int getAno() {
        return ano;
    }

    public void setAno(int ano) {
        if (ano <= 0) {
            throw new IllegalArgumentException("Ano deve ser positivo!");
        }
        this.ano = ano;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new IllegalArgumentException("Categoria não pode ser vazia!");
        }
        this.categoria = categoria.trim();
    }

    public boolean isEmprestado() {
        return emprestado;
    }

    public void setEmprestado(boolean emprestado) {
        this.emprestado = emprestado;
    }

    @Override
    public double calcularMulta(long diasAtraso) {
        return Math.max(0, diasAtraso) * 1.50;
    }

    @Override
    public String toString() {
        return "\nID: " + getId()
                + "\nTítulo: " + getTitulo()
                + "\nCategoria: " + categoria
                + "\nISBN: " + isbn
                + "\nAutor: " + autor
                + "\nAno: " + ano
                + "\nSituação: " + (emprestado ? "Emprestado" : "Disponível")
                + "\n";
    }
}

class Emprestimo {

    private Livro livro;
    private String cpf;
    private String nome;
    private LocalDate dataEmprestimo;
    private LocalDate dataPrevista;
    private LocalDate dataDevolucao;
    private double multa;
    private boolean ativo;

    public Emprestimo(Livro livro, String cpf, String nome) {

        this.livro = livro;
        this.cpf = cpf;
        this.nome = nome;

        this.dataEmprestimo = LocalDate.now();
        this.dataPrevista = dataEmprestimo.plusDays(10);

        this.ativo = true;
        this.multa = 0;
    }

    public Livro getLivro() {
        return livro;
    }

    public String getCpf() {
        return cpf;
    }

    public String getNome() {
        return nome;
    }

    public LocalDate getDataEmprestimo() {
        return dataEmprestimo;
    }

    public LocalDate getDataPrevista() {
        return dataPrevista;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    public double getMulta() {
        return multa;
    }

    public boolean isAtivo() {
        return ativo;
    }

    // Calcula a multa considerando a data de referência
    public double calcularMultaAtual() {

        LocalDate referencia = (dataDevolucao == null)
                ? LocalDate.now()
                : dataDevolucao;

        long diasAtraso = Math.max(
                0, ChronoUnit.DAYS.between(dataPrevista, referencia)
        );

        return livro.calcularMulta(diasAtraso);
    }

    // Finaliza o empréstimo
    public void devolver() {

        dataDevolucao = LocalDate.now();
        multa = calcularMultaAtual();
        ativo = false;

        livro.setEmprestado(false);
    }

    @Override
    public String toString() {

        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        return "\nLivro: " + livro.getTitulo()
                + "\nID: " + livro.getId()
                + "\nLeitor: " + nome
                + "\nCPF: " + cpf
                + "\nData do empréstimo: " + dataEmprestimo.format(formato)
                + "\nDevolução prevista: " + dataPrevista.format(formato)
                + "\nData da devolução: "
                + (dataDevolucao == null ? "Pendente" : dataDevolucao.format(formato))
                + "\nMulta: R$ " + String.format("%.2f", ativo ? calcularMultaAtual() : multa)
                + "\nSituação: " + (ativo ? "Em andamento" : "Finalizado")
                + "\n";
    }
}

public class Biblioteca {

    private static Scanner sc = new Scanner(System.in);

    private static List<Livro> livros = new ArrayList<>();
    private static List<Emprestimo> emprestimos = new ArrayList<>();

    private static long proximoId = 1;

    public static void main(String[] args) throws Exception {

        int op;

        do {

            new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();

            System.out.println("\n===================== BIBLIOTECA =====================");
            System.out.println("\n1 - Cadastrar livro");
            System.out.println("2 - Alterar livro");
            System.out.println("3 - Pesquisar livro");
            System.out.println("4 - Excluir livro");
            System.out.println("5 - Listar acervo");
            System.out.println("6 - Emprestar livro");
            System.out.println("7 - Devolver livro");
            System.out.println("8 - Relatórios");
            System.out.println("0 - Sair");

            op = lerInt("\nDigite uma opção: ");

            switch (op) {

                case 1:
                    cadastrarLivro();
                    break;

                case 2:
                    alterarLivro();
                    break;

                case 3:
                    pesquisarLivro();
                    break;

                case 4:
                    excluirLivro();
                    break;

                case 5:
                    listarAcervo();
                    break;

                case 6:
                    emprestarLivro();
                    break;

                case 7:
                    devolverLivro();
                    break;

                case 8:
                    relatorio();
                    break;

                case 0:
                    System.out.println("\nEncerrando o sistema... Até mais!");
                    break;

                default:
                    System.out.println("\nOpção inválida!");
                    break;
            }

            if (op != 0) {
                pausar();
            }

        } while (op != 0);

        sc.close();
    }

    public static void cadastrarLivro() {

        System.out.println("\n========== CADASTRAR LIVRO ==========");

        try {

            String titulo = lerTexto("Título: ");
            String categoria = lerTexto("Categoria: ");
            String isbn = lerTexto("ISBN: ");
            String autor = lerTexto("Autor: ");
            int ano = lerIntPositivo("Ano: ");

            if (buscarPorIsbn(isbn) != null) {
                System.out.println("\nJá existe um livro cadastrado com esse ISBN!");
                return;
            }

            Livro livro = new Livro(
                    proximoId++, titulo, isbn, autor, ano, categoria
            );

            livros.add(livro);

            System.out.println("\nLivro cadastrado com sucesso!");
            System.out.println(livro);

        } catch (IllegalArgumentException e) {
            System.out.println("\nErro: " + e.getMessage());
        }
    }

    public static void alterarLivro() {

        System.out.println("\n========== ALTERAR LIVRO ==========");
        System.out.println("1 - Buscar por ID");
        System.out.println("2 - Buscar por ISBN");

        int op = lerInt("Escolha uma opção: ");

        Livro livro = null;

        switch (op) {

            case 1:
                long id = lerLong("Digite o ID: ");
                livro = buscarPorId(id);
                break;

            case 2:
                String isbn = lerTexto("Digite o ISBN: ");
                livro = buscarPorIsbn(isbn);
                break;

            default:
                System.out.println("\nOpção inválida!");
                return;
        }

        if (livro == null) {
            System.out.println("\nLivro não encontrado!");
            return;
        }

        System.out.println("\nLivro encontrado:");
        System.out.println(livro);

        if (livro.isEmprestado()) {
            System.out.println("\nNão é possível alterar um livro emprestado!");
            return;
        }

        try {

            String novoTitulo = lerTexto("Novo título: ");
            String novaCategoria = lerTexto("Nova categoria: ");
            String novoIsbn = lerTexto("Novo ISBN: ");
            String novoAutor = lerTexto("Novo autor: ");
            int novoAno = lerIntPositivo("Novo ano: ");

            Livro outroLivro = buscarPorIsbn(novoIsbn);

            if (outroLivro != null && outroLivro != livro) {
                System.out.println("\nEsse ISBN já pertence a outro livro!");
                return;
            }

            livro.setTitulo(novoTitulo);
            livro.setCategoria(novaCategoria);
            livro.setIsbn(novoIsbn);
            livro.setAutor(novoAutor);
            livro.setAno(novoAno);

            System.out.println("\nLivro atualizado com sucesso!");

        } catch (IllegalArgumentException e) {
            System.out.println("\nErro: " + e.getMessage());
        }
    }

    public static void pesquisarLivro() {

        System.out.println("\n========== PESQUISAR LIVRO ==========");
        System.out.println("1 - Título");
        System.out.println("2 - Autor");
        System.out.println("3 - ISBN");

        int op = lerInt("Escolha uma opção: ");

        String termo;
        int contador = 0;

        switch (op) {

            case 1:
                termo = lerTexto("Digite o título: ");

                for (Livro l : livros) {
                    if (l.getTitulo().toLowerCase().contains(termo.toLowerCase())) {
                        System.out.println(l);
                        contador++;
                    }
                }
                break;

            case 2:
                termo = lerTexto("Digite o autor: ");

                for (Livro l : livros) {
                    if (l.getAutor().toLowerCase().contains(termo.toLowerCase())) {
                        System.out.println(l);
                        contador++;
                    }
                }
                break;

            case 3:
                termo = lerTexto("Digite o ISBN: ");

                Livro encontrado = buscarPorIsbn(termo);

                if (encontrado != null) {
                    System.out.println(encontrado);
                    contador++;
                }
                break;

            default:
                System.out.println("\nOpção inválida!");
                return;
        }

        if (contador == 0) {
            System.out.println("\nNenhum livro encontrado!");
        }
    }

    public static void excluirLivro() {

        System.out.println("\n========== EXCLUIR LIVRO ==========");

        long id = lerLong("Digite o ID do livro: ");

        Livro livro = buscarPorId(id);

        if (livro == null) {
            System.out.println("\nLivro não encontrado!");
            return;
        }

        if (livro.isEmprestado()) {
            System.out.println("\nNão é possível excluir um livro emprestado!");
            return;
        }

        System.out.println(livro);

        System.out.print("\nDeseja realmente excluir? (S/N): ");
        String confirmacao = sc.nextLine().trim();

        if (confirmacao.equalsIgnoreCase("S")) {

            livros.remove(livro);

            System.out.println("\nLivro excluído com sucesso!");

        } else {

            System.out.println("\nExclusão cancelada!");
        }
    }

    public static void listarAcervo() {

        System.out.println("\n========== ACERVO DA BIBLIOTECA ==========");

        if (livros.isEmpty()) {
            System.out.println("\nNenhum livro cadastrado.");
            return;
        }

        for (Livro l : livros) {
            System.out.println(l);
        }
    }

    public static void emprestarLivro() {

        System.out.println("\n========== EMPRESTAR LIVRO ==========");

        long id = lerLong("Digite o ID do livro: ");

        Livro livro = buscarPorId(id);

        if (livro == null) {
            System.out.println("\nLivro não encontrado!");
            return;
        }

        if (livro.isEmprestado()) {
            System.out.println("\nEsse livro já está emprestado!");
            return;
        }

        System.out.println("\nLivro selecionado:");
        System.out.println(livro);

        String nome = lerTexto("Nome do leitor: ");
        String cpf = lerTexto("CPF do leitor: ");

        Emprestimo emprestimo = new Emprestimo(livro, cpf, nome);

        livro.setEmprestado(true);
        emprestimos.add(emprestimo);

        System.out.println("\nEmpréstimo realizado com sucesso!");
        System.out.println(emprestimo);
    }

    public static void devolverLivro() {

        System.out.println("\n========== DEVOLVER LIVRO ==========");

        long id = lerLong("Digite o ID do livro: ");

        Emprestimo emprestimo = buscarEmprestimoAtivo(id);

        if (emprestimo == null) {
            System.out.println("\nNão existe empréstimo ativo para esse livro!");
            return;
        }

        emprestimo.devolver();

        System.out.println("\nDevolução realizada com sucesso!");
        System.out.println(emprestimo);

        if (emprestimo.getMulta() > 0) {
            System.out.println("\nO livro foi devolvido com atraso.");
            System.out.printf("Multa a pagar: R$ %.2f%n", emprestimo.getMulta());
        } else {
            System.out.println("\nDevolução realizada dentro do prazo!");
        }
    }

    public static void relatorio() {

        System.out.println("\n========== RELATÓRIOS ==========");
        System.out.println("1 - Livros disponíveis");
        System.out.println("2 - Livros emprestados");
        System.out.println("3 - Histórico de empréstimos");

        int op = lerInt("Escolha uma opção: ");

        switch (op) {

            case 1:
                System.out.println("\n========== LIVROS DISPONÍVEIS ==========");

                int disponiveis = 0;

                for (Livro l : livros) {
                    if (!l.isEmprestado()) {
                        System.out.println(l);
                        disponiveis++;
                    }
                }

                if (disponiveis == 0) {
                    System.out.println("\nNenhum livro disponível.");
                }

                System.out.println("\nTotal disponíveis: " + disponiveis);
                break;

            case 2:
                System.out.println("\n========== LIVROS EMPRESTADOS ==========");

                int emprestados = 0;

                for (Livro l : livros) {
                    if (l.isEmprestado()) {
                        System.out.println(l);

                        Emprestimo e = buscarEmprestimoAtivo(l.getId());

                        if (e != null) {
                            System.out.println("Leitor: " + e.getNome());
                            System.out.println("CPF: " + e.getCpf());
                            System.out.println("Devolução prevista: " + e.getDataPrevista());
                            System.out.printf("Multa atual: R$ %.2f%n", e.calcularMultaAtual());
                        }

                        emprestados++;
                    }
                }

                if (emprestados == 0) {
                    System.out.println("\nNenhum livro emprestado.");
                }

                System.out.println("\nTotal emprestados: " + emprestados);
                break;

            case 3:
                System.out.println("\n========== HISTÓRICO DE EMPRÉSTIMOS ==========");

                if (emprestimos.isEmpty()) {
                    System.out.println("\nNenhum empréstimo registrado.");
                } else {
                    for (Emprestimo e : emprestimos) {
                        System.out.println(e);
                    }
                }
                break;

            default:
                System.out.println("\nOpção inválida!");
                break;
        }
    }

    private static Livro buscarPorId(long id) {

        for (Livro l : livros) {
            if (l.getId() == id) {
                return l;
            }
        }

        return null;
    }

    private static Livro buscarPorIsbn(String isbn) {

        for (Livro l : livros) {
            if (l.getIsbn().equalsIgnoreCase(isbn.trim())) {
                return l;
            }
        }

        return null;
    }

    private static Emprestimo buscarEmprestimoAtivo(long id) {

        for (Emprestimo e : emprestimos) {
            if (e.getLivro().getId() == id && e.isAtivo()) {
                return e;
            }
        }

        return null;
    }

    private static String lerTexto(String mensagem) {

        while (true) {

            System.out.print(mensagem);

            String texto = sc.nextLine().trim();

            if (!texto.isEmpty()) {
                return texto;
            }

            System.out.println("\nO campo não pode ficar vazio!");
        }
    }

    private static int lerInt(String mensagem) {

        while (true) {

            System.out.print(mensagem);

            try {

                int valor = Integer.parseInt(sc.nextLine().trim());

                if (valor >= 0) {
                    return valor;
                }

                System.out.println("\nDigite um número maior ou igual a zero!");

            } catch (NumberFormatException e) {

                System.out.println("\nEntrada inválida! Digite um número inteiro.");
            }
        }
    }

    private static int lerIntPositivo(String mensagem) {

        while (true) {

            int valor = lerInt(mensagem);

            if (valor > 0) {
                return valor;
            }

            System.out.println("\nO valor deve ser maior que zero!");
        }
    }

    private static long lerLong(String mensagem) {

        while (true) {

            System.out.print(mensagem);

            try {

                long valor = Long.parseLong(sc.nextLine().trim());

                if (valor > 0) {
                    return valor;
                }

                System.out.println("\nDigite um número maior que zero!");

            } catch (NumberFormatException e) {

                System.out.println("\nEntrada inválida! Digite um número válido.");
            }
        }
    }

    private static void pausar() {

        System.out.println("\nPressione ENTER para continuar...");
        sc.nextLine();
    }
}


