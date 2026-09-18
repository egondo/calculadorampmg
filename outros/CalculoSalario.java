import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

    public class CalculadoraSalarioMPMG {

        // Armazena o Índice de cada Padrão (ex: "MP-01" -> 1.0000, "MP-02" -> 1.0326)
        private static final Map<String, Double> INDICES = new HashMap<>();

        // Armazena os multiplicadores base por faixa e por data (em formato "AAAA-MM-DD")
        private static final Map<String, Map<String, Double>> MULTIPLICADORES = new HashMap<>();

        static {
            // 1. Inicializando os Índices
            INDICES.put("MP-01", 1.0000);
            INDICES.put("MP-02", 1.0326);
            INDICES.put("MP-03", 1.0662);
            INDICES.put("MP-04", 1.1009);
            INDICES.put("MP-05", 1.1367);
            INDICES.put("MP-06", 1.1737);
            INDICES.put("MP-07", 1.2120);
            INDICES.put("MP-08", 1.2514);
            INDICES.put("MP-09", 1.2922);
            INDICES.put("MP-10", 1.3342);
            INDICES.put("MP-11", 1.3777);
            INDICES.put("MP-12", 1.4225);
            INDICES.put("MP-13", 1.4688);
            INDICES.put("MP-14", 1.5166);
            INDICES.put("MP-15", 1.5660);
            // (Adicione os demais padrões conforme necessário até MP-98)

            // 2. Inicializando os Multiplicadores Base por Faixa e Data
            cadastrarFaixa("MP-01 ao MP-44", Map.ofEntries("2025-05-01", 18 09.98,
                    "2024-05-01", 1715.13,
                    "2023-05-01", 1654.09,
                    "2022-05-01", 1587.72,
                    "2021-05-01", 1415.96,
                    "2020-05-01", 1326.31,
                    "2019-05-01", 1295.22,
                    "2018-05-01", 1234.25,
                    "2017-05-01", 1201.10,
                    "2016-05-01", 1154.02,
                    "2015-05-01", 1105.49,
                    "2014-05-01", 1052.85,
                    "2013-05-01", 993.25,
                    "2012-05-01", 932.720208,
                    "2011-05-01", 887.459760,
                    "2010-01-01", 811.80
            ));

            cadastrarFaixa("MP-45 ao MP-60", Map.of(
                    "2025-05-01", 1780.54,
                    "2024-05-01", 1687.24,
                    "2023-05-01", 1627.20,
                    "2022-05-01", 1561.91,
                    "2021-05-01", 1392.95,
                    "2020-05-01", 1304.75,
                    "2019-05-01", 1274.17,
                    "2018-05-01", 1214.19,
                    "2017-05-01", 1181.58,
                    "2016-05-01", 1135.26,
                    "2015-05-01", 1087.52,
                    "2014-05-01", 1035.73,
                    "2013-05-01", 977.10,
                    "2012-05-01", 917.554026,
                    "2011-05-01", 873.02952,
                    "2010-01-01", 798.60
            ));

            cadastrarFaixa("MP-61 ao MP-79", Map.of(
                    "2025-05-01", 1753.56, "2024-05-01", 1661.67, "2023-05-01", 1602.54,
                    "2022-05-01", 1538.24, "2021-05-01", 1371.84, "2020-05-01", 1284.98,
                    "2019-05-01", 1254.86, "2018-05-01", 1195.79, "2017-05-01", 1163.67,
                    "2016-05-01", 1118.05, "2015-05-01", 1071.03, "2014-05-01", 1020.03,
                    "2013-05-01", 962.30,  "2012-05-01", 903.651692, "2011-05-01", 859.80180,
                    "2010-01-01", 786.50
            ));

            cadastrarFaixa("MP-80 ao MP-90", Map.of(
                    "2025-05-01", 1711.89, "2024-05-01", 1622.18, "2023-05-01", 1564.45,
                    "2022-05-01", 1501.68, "2021-05-01", 1339.23, "2020-05-01", 1254.43,
                    "2019-05-01", 1225.03, "2018-05-01", 1167.36, "2017-05-01", 1136.01,
                    "2016-05-01", 1091.48, "2015-05-01", 1045.58, "2014-05-01", 995.79,
                    "2013-05-01", 939.42,  "2012-05-01", 882.166267, "2011-05-01", 839.35896,
                    "2010-01-01", 767.80
            ));

            cadastrarFaixa("MP-91 ao MP-98", Map.of(
                    "2025-05-01", 1650.96, "2024-05-01", 1564.45, "2023-05-01", 1564.45,
                    "2022-05-01", 1501.68, "2021-05-01", 1339.23, "2020-05-01", 1254.43,
                    "2019-05-01", 1225.03, "2018-05-01", 1167.36, "2017-05-01", 1136.01,
                    "2016-05-01", 1091.48, "2015-05-01", 1045.58, "2014-05-01", 995.79,
                    "2013-05-01", 939.42,  "2012-05-01", 882.166267, "2011-05-01", 839.35896,
                    "2010-01-01", 767.80
            ));
        }

        private static void cadastrarFaixa(String faixa, Map<String, Double> valoresPorData) {
            MULTIPLICADORES.put(faixa, valoresPorData);
        }

        /**
         * Calcula o salário com base no padrão e na data fornecidos.
         *
         * @param padrao Ex: "MP-05"
         * @param data   Ex: LocalDate.of(2025, 5, 1) ou String "2025-05-01"
         * @return O valor do salário calculado.
         */
        public static double calcularSalario(String padrao, String dataStr) {
            Double indice = INDICES.get(padrao);
            if (indice == null) {
                throw new IllegalArgumentException("Padrão inválido: " + padrao);
            }

            String faixa = identificarFaixa(padrao);
            Map<String, Double> precosData = MULTIPLICADORES.get(faixa);

            if (precosData == null || !precosData.containsKey(dataStr)) {
                throw new IllegalArgumentException("Data não encontrada ou sem multiplicador cadastrado: " + dataStr);
            }

            double multiplicadorBase = precosData.get(dataStr);
            return indice * multiplicadorBase;
        }

        public static double calcularSalario(String padrao, LocalDate data) {
            return calcularSalario(padrao, data.format(DateTimeFormatter.ISO_LOCAL_DATE));
        }

        // Método auxiliar para descobrir a qual faixa de multiplicadores o padrão pertence
        private static String identificarFaixa(String padrao) {
            int numero = Integer.parseInt(padrao.replace("MP-", ""));
            if (numero <= 44) return "MP-01 ao MP-44";
            if (numero <= 60) return "MP-45 ao MP-60";
            if (numero <= 79) return "MP-61 ao MP-79";
            if (numero <= 90) return "MP-80 ao MP-90";
            if (numero <= 98) return "MP-91 ao MP-98";
            throw new IllegalArgumentException("Padrão fora do intervalo suportado: " + padrao);
        }

        // Exemplo de uso
        public static void main(String[] args) {
            String padrao = "MP-05";
            String data = "2025-05-01";

            double salario = calcularSalario(padrao, data);
            System.out.printf("Salário para o %s em %s: R$ %.2f\n", padrao, data, salario);
            // Saída esperada: Salário para o MP-05 em 2025-05-01: R$ 2057.40
        }
    }


