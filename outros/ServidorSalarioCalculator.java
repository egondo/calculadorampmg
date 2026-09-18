
import java.util.HashMap;
import java.util.Map;

public class ServidorSalarioCalculator {
    
    // Tabela salarial simplificada (em um sistema real, viria do banco de dados)
    // Apenas os padrões 67, 68, e 69 como exemplo para a classe Analista, ano 2024
    private static final Map<Integer, Double> TABELA_SALARIAL_2024 = new HashMap<>();
    
    static {
        // Valores extraídos da planilha (Tabelas) para o ano de 2024 (Lei nº 24.750)
        // Considerando o multiplicador da planilha. O padrão 67 (Analista inicial 35h)
        TABELA_SALARIAL_2024.put(50, 7750.00); // Exemplo de valor
        TABELA_SALARIAL_2024.put(55, 8500.00); // Exemplo de valor
        TABELA_SALARIAL_2024.put(61, 9520.10); // Analista 30h
        TABELA_SALARIAL_2024.put(67, 10830.40); // Analista 35h
        TABELA_SALARIAL_2024.put(68, 11155.30); // Analista 35h
        TABELA_SALARIAL_2024.put(70, 11835.80); // Analista 35h
    }

    private String cargo;
    private String jornada;
    private int padraoAtualTravado;
    private int anoTravamento;
    private int anoAtual;
    private boolean possuiPosGraduacao;

    public ServidorSalarioCalculator(String cargo, String jornada, int padraoAtualTravado, int anoTravamento, int anoAtual, boolean possuiPosGraduacao) {
        this.cargo = cargo;
        this.jornada = jornada;
        this.padraoAtualTravado = padraoAtualTravado;
        this.anoTravamento = anoTravamento;
        this.anoAtual = anoAtual;
        this.possuiPosGraduacao = possuiPosGraduacao;
    }

    public double calcularSalarioAtualComTravamento() {
        return getSalarioPorPadrao(padraoAtualTravado);
    }

    public double calcularSalarioDestravado() {
        int padraoIdeal = calcularPadraoIdeal();
        return getSalarioPorPadrao(padraoIdeal);
    }

    private int calcularPadraoIdeal() {
        int padrao = padraoAtualTravado;
        int anosEstagnado = anoAtual - anoTravamento;

        // Regra: +1 padrão por ano de progressão
        padrao += anosEstagnado;
        
        // Simplificação: Assumindo promoção horizontal (a cada 2 ou 3 anos dependendo da classe)
        // Como não temos os anos exatos em cada classe na entrada simples, fazemos uma estimativa
        // Vamos considerar 1 promoção horizontal (+2 padrões) a cada 3 anos em média para classes subsequentes
        int promocoesHorizontais = anosEstagnado / 3;
        padrao += (promocoesHorizontais * 2);

        // Regra da Pós-Graduação: +3 padrões se possuir
        if (possuiPosGraduacao) {
            padrao += 3;
        }

        return padrao;
    }

    private double getSalarioPorPadrao(int padrao) {
        // Fallback simples: se não achar o padrão exato, estima 3% a mais por padrão a partir de um base
        if (TABELA_SALARIAL_2024.containsKey(padrao)) {
            return TABELA_SALARIAL_2024.get(padrao);
        } else {
            // Estimação rudimentar se não estiver no map (na vida real isso quebra)
            return 7750.00 * Math.pow(1.03, (padrao - 50));
        }
    }
    
    public double calcularPrejuizoMensalBase() {
        return calcularSalarioDestravado() - calcularSalarioAtualComTravamento();
    }

    public static void main(String[] args) {
        // Exemplo de uso
        // Servidor travado no padrão 67 (início de Analista 35h) desde 2018. Ano atual 2026.
        ServidorSalarioCalculator calc = new ServidorSalarioCalculator("Analista", "35h", 67, 2018, 2026, true);

        System.out.println("Cenário de Análise do Servidor:");
        System.out.printf("Salário Base Atual (Travado): R$ %.2f%n", calc.calcularSalarioAtualComTravamento());
        
        System.out.println("\nCenário Ideal (Destravado):");
        System.out.printf("Padrão Ideal Projetado: %d%n", calc.calcularPadraoIdeal());
        System.out.printf("Salário Base Destravado: R$ %.2f%n", calc.calcularSalarioDestravado());
        
        System.out.printf("\nDiferença Mensal: R$ %.2f%n", calc.calcularPrejuizoMensalBase());
    }
}
