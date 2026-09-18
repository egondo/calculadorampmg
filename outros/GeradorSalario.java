import java.util.*;

public class GeradorSalario {

    // Represents the structure returned by calculo_diferenca_salarial
    public record DiferencaInfo(int anomes, double salarioParado, double salarioAndando, int padrao, int quinq, double diferenca) {
        @Override
        public String toString() {
            return String.format("[%d, %.2f, %.2f, %d, %d, %.2f]", anomes, salarioParado, salarioAndando, padrao, quinq, diferenca);
        }
    }

    private static final Map<Integer, Map<String, Double>> MULTIPLICADORES = new HashMap<>();
    private static final double[] INDICES = {
            0, 1.0000, 1.0326, 1.0662, 1.1009, 1.1367, 1.1737, 1.2120, 1.2514, 1.2922, 1.3342, 1.3777, 1.4225, 1.4688, 1.5166, 1.5660, 1.6170, 1.6697, 1.7240, 1.7801, 1.8381, 1.8979, 1.9597, 2.0235, 2.0894, 2.1574, 2.2277, 2.3002, 2.3751, 2.4524, 2.5323, 2.6147, 2.6998, 2.7877, 2.8785, 2.9722, 3.0690, 3.1689, 3.2721, 3.3786, 3.4886, 3.6022, 3.7195, 3.8406, 3.9656, 4.0947, 4.2280, 4.3657, 4.5078, 4.6546, 4.8061, 4.9626, 5.1242, 5.2910, 5.4632, 5.6411, 5.8248, 6.0144, 6.2102, 6.4124, 6.6212, 6.8367, 7.0593, 7.2892, 7.5265, 7.7715, 8.0245, 8.2858, 8.5556, 8.8341, 9.1217, 9.4187, 9.7254, 10.0420, 10.3689, 10.7065, 11.0551, 11.4150, 11.7867, 12.1703, 12.6521, 13.1530, 13.6738, 14.2151, 14.7779, 15.3630, 15.9712, 16.6036, 17.2609, 17.9443, 18.6547, 19.3932, 20.1610, 20.8702, 21.6087, 22.3472, 23.0857, 23.8242, 24.5627
    };

    static {
        MULTIPLICADORES.put(202505, Map.of("MP_01_44", 1809.98, "MP_45_60", 1780.54, "MP_61_79", 1753.56, "MP_80_90", 1711.89, "MP_91_98", 1650.96));
        MULTIPLICADORES.put(202405, Map.of("MP_01_44", 1715.13, "MP_45_60", 1687.24, "MP_61_79", 1661.67, "MP_80_90", 1622.18, "MP_91_98", 1564.45));
        MULTIPLICADORES.put(202305, Map.of("MP_01_44", 1654.09, "MP_45_60", 1627.20, "MP_61_79", 1602.54, "MP_80_90", 1564.45, "MP_91_98", 1564.45));
        MULTIPLICADORES.put(202205, Map.of("MP_01_44", 1587.72, "MP_45_60", 1561.91, "MP_61_79", 1538.24, "MP_80_90", 1501.68, "MP_91_98", 1501.68));
        MULTIPLICADORES.put(202105, Map.of("MP_01_44", 1415.96, "MP_45_60", 1392.95, "MP_61_79", 1371.84, "MP_80_90", 1339.23, "MP_91_98", 1339.23));
        MULTIPLICADORES.put(202005, Map.of("MP_01_44", 1326.31, "MP_45_60", 1304.75, "MP_61_79", 1284.98, "MP_80_90", 1254.43, "MP_91_98", 1254.43));
        MULTIPLICADORES.put(201905, Map.of("MP_01_44", 1295.22, "MP_45_60", 1274.17, "MP_61_79", 1254.86, "MP_80_90", 1225.03, "MP_91_98", 1225.03));
        MULTIPLICADORES.put(201805, Map.of("MP_01_44", 1234.25, "MP_45_60", 1214.19, "MP_61_79", 1195.79, "MP_80_90", 1167.36, "MP_91_98", 1167.36));
        MULTIPLICADORES.put(201705, Map.of("MP_01_44", 1201.10, "MP_45_60", 1181.58, "MP_61_79", 1163.67, "MP_80_90", 1136.01, "MP_91_98", 1136.01));
        MULTIPLICADORES.put(201605, Map.of("MP_01_44", 1154.02, "MP_45_60", 1135.26, "MP_61_79", 1118.05, "MP_80_90", 1091.48, "MP_91_98", 1091.48));
        MULTIPLICADORES.put(201505, Map.of("MP_01_44", 1105.49, "MP_45_60", 1087.52, "MP_61_79", 1071.03, "MP_80_90", 1045.58, "MP_91_98", 1045.58));
        MULTIPLICADORES.put(201405, Map.of("MP_01_44", 1052.85, "MP_45_60", 1035.73, "MP_61_79", 1020.03, "MP_80_90",  995.79, "MP_91_98",  995.79));
        MULTIPLICADORES.put(201305, Map.of("MP_01_44",  993.25, "MP_45_60",  977.10, "MP_61_79",  962.30, "MP_80_90",  939.42, "MP_91_98",  939.42));
        MULTIPLICADORES.put(201205, Map.of("MP_01_44",  932.72, "MP_45_60",  917.55, "MP_61_79",  903.65, "MP_80_90",  882.17, "MP_91_98",  882.17));
        MULTIPLICADORES.put(201105, Map.of("MP_01_44",  887.46, "MP_45_60",  873.03, "MP_61_79",  859.80, "MP_80_90",  839.36, "MP_91_98",  839.36));
        MULTIPLICADORES.put(201001, Map.of("MP_01_44",  811.80, "MP_45_60",  798.60, "MP_61_79",  786.50, "MP_80_90",  767.80, "MP_91_98",  767.80));
    }

    public static int recuperaChaveAnomes(int anomes) {
        int[] datas = {201001, 201105, 201205, 201305, 201405, 201505, 201605, 201705, 201805, 201905, 202005, 202105, 202205, 202305, 202405, 202505};
        int i = datas.length - 1;
        while (i >= 0 && anomes <= datas[i]) {
            i = i - 1;
        }
        // Protect against negative bounds that Python might accept dynamically
        if (i < 0) return datas[0];
        return datas[i];
    }

    public static String recuperaChavePadrao(int valor) {
        if (valor >= 1 && valor <= 44) return "MP_01_44";
        if (valor >= 45 && valor <= 60) return "MP_45_60";
        if (valor >= 61 && valor <= 79) return "MP_61_79";
        if (valor >= 80 && valor <= 90) return "MP_80_90";
        if (valor >= 91 && valor <= 98) return "MP_91_98";
        throw new IllegalArgumentException("Não existe padrão para o valor " + valor);
    }

    public static Map<String, Double> recuperaMultiplicadores(int chave) {
        if (MULTIPLICADORES.containsKey(chave)) {
            return MULTIPLICADORES.get(chave);
        }
        throw new IllegalArgumentException("A chave " + chave + " não foi encontrada!");
    }

    public static double recuperaSalario(int padrao, int anomes) {
        int chaveAnomes = recuperaChaveAnomes(anomes);
        String chavePadrao = recuperaChavePadrao(padrao);
        Map<String, Double> multiplicadorDict = recuperaMultiplicadores(chaveAnomes);

        if (!multiplicadorDict.containsKey(chavePadrao)) {
            throw new IllegalArgumentException("A chave " + chavePadrao + " não foi encontrada");
        }

        double multiplicador = multiplicadorDict.get(chavePadrao);
        return Math.round((INDICES[padrao] * multiplicador) * 100.0) / 100.0;
    }

    public static int next(int anomes) {
        int ano = anomes / 100;
        int mes = anomes % 100;
        mes = mes + 1;
        if (mes == 13) {
            mes = 1;
            ano = ano + 1;
        }
        return ano * 100 + mes;
    }

    public static List<DiferencaInfo> calculoDiferencaSalarial(int padrao, int anomesPromo, int anomesAtual, int carga, int anomesEnt) {
        int anomes = anomesPromo;
        int padraoParado = padrao;
        padrao = padrao + 1;
        int delta = 0;
        List<DiferencaInfo> resultado = new ArrayList<>();
        double total = 0;

        while (anomes <= anomesAtual) {
            int quinq = calculoQuinquenio(anomesEnt, anomes);
            double salarioParado = recuperaSalario(padraoParado, anomes);
            double salarioAndando = recuperaSalario(padrao, anomes);
            double diferenca = (salarioAndando - salarioParado) * (1 + quinq * 0.1);
            
            total += diferenca;
            resultado.add(new DiferencaInfo(anomes, salarioParado, salarioAndando, padrao, quinq, diferenca));
            
            anomes = next(anomes);
            delta = delta + 1;
            if (delta % 12 == 0) {
                padrao = padrao + salto(padrao, carga);
            }
        }
        return resultado;
    }

    public static int calculoQuinquenio(int anomesEntrada, int anomes) {
        int mesEnt = anomesEntrada % 100;
        int anoEnt = anomesEntrada / 100;
        int mes = anomes % 100;
        int ano = anomes / 100;
        return (ano * 12 + mes + 1 - (anoEnt * 12 + mesEnt)) / 60;
    }

    public static int salto(int padrao, int carga) {
        Set<Integer> saltoTriplo = (carga == 35) 
            ? Set.of(39, 43, 47, 53, 58, 63, 69, 74, 79) 
            : Set.of(33, 37, 41, 47, 51, 57, 63, 68, 73);
        
        return saltoTriplo.contains(padrao) ? 3 : 1;
    }

    public static boolean finalCarreira(int padrao, int carga) {
        Set<Integer> finalSets = (carga == 35) 
            ? Set.of(36, 50, 66, 85) 
            : Set.of(30, 44, 60, 79);
        return finalSets.contains(padrao);
    }

    public static String recuperaClasse(int padrao, int carga) {
        if (carga == 35) {
            if (padrao >= 21 && padrao <= 36) return "E";
            if (padrao <= 50) return "D";
            if (padrao <= 66) return "C";
            if (padrao <= 85) return "B";
            return "A";
        } else {
            if (padrao >= 21 && padrao <= 30) return "E";
            if (padrao <= 44) return "D";
            if (padrao <= 60) return "C";
            if (padrao <= 79) return "B";
            return "A";
        }
    }

    public static int progressaoCarreira(int totalMeses, int stepInicial) {
        int stepAtual = stepInicial;

        for (int mes = 1; mes <= totalMeses; mes++) {
            int anoAtual = (mes - 1) / 12 + 1;
            int mesNoAno = (mes - 1) % 12 + 1;

            if (mesNoAno == 1) {
                int incremento = (anoAtual % 2 != 0) ? 1 : 3;
                stepAtual += incremento;
            }

            System.out.printf("Mes %3d | Ano %d (mes %2d) | Step: %d%n", mes, anoAtual, mesNoAno, stepAtual);
        }
        return stepAtual;
    }

    public static void main(String[] args) {
        List<DiferencaInfo> dados = calculoDiferencaSalarial(45, 202208, 202609, 35, 200406);
        for (DiferencaInfo info : dados) {
            System.out.println(info);
        }
    }
}