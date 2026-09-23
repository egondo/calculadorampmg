from flask import Flask, request, jsonify
from flask_cors import CORS, cross_origin
from dataclasses import dataclass
from datetime import datetime


app = Flask(__name__)
CORS(app, origins="http://127.0.0.1:5000")

multiplicadores = {
    202505: {"MP_01_44": 1809.98, "MP_45_60": 1780.54, "MP_61_79": 1753.56, "MP_80_90": 1711.89, "MP_91_98": 1650.96},
    202405: {"MP_01_44": 1715.13, "MP_45_60": 1687.24, "MP_61_79": 1661.67, "MP_80_90": 1622.18, "MP_91_98": 1564.45},
    202305: {"MP_01_44": 1654.09, "MP_45_60": 1627.20, "MP_61_79": 1602.54, "MP_80_90": 1564.45, "MP_91_98": 1564.45},
    202205: {"MP_01_44": 1587.72, "MP_45_60": 1561.91, "MP_61_79": 1538.24, "MP_80_90": 1501.68, "MP_91_98": 1501.68},
    202105: {"MP_01_44": 1415.96, "MP_45_60": 1392.95, "MP_61_79": 1371.84, "MP_80_90": 1339.23, "MP_91_98": 1339.23},
    202005: {"MP_01_44": 1326.31, "MP_45_60": 1304.75, "MP_61_79": 1284.98, "MP_80_90": 1254.43, "MP_91_98": 1254.43},
    201905: {"MP_01_44": 1295.22, "MP_45_60": 1274.17, "MP_61_79": 1254.86, "MP_80_90": 1225.03, "MP_91_98": 1225.03},
    201805: {"MP_01_44": 1234.25, "MP_45_60": 1214.19, "MP_61_79": 1195.79, "MP_80_90": 1167.36, "MP_91_98": 1167.36},
    201705: {"MP_01_44": 1201.10, "MP_45_60": 1181.58, "MP_61_79": 1163.67, "MP_80_90": 1136.01, "MP_91_98": 1136.01},
    201605: {"MP_01_44": 1154.02, "MP_45_60": 1135.26, "MP_61_79": 1118.05, "MP_80_90": 1091.48, "MP_91_98": 1091.48},
    201505: {"MP_01_44": 1105.49, "MP_45_60": 1087.52, "MP_61_79": 1071.03, "MP_80_90": 1045.58, "MP_91_98": 1045.58},
    201405: {"MP_01_44": 1052.85, "MP_45_60": 1035.73, "MP_61_79": 1020.03, "MP_80_90": 995.79, "MP_91_98": 995.79},
    201305: {"MP_01_44": 993.25, "MP_45_60": 977.10, "MP_61_79": 962.30, "MP_80_90": 939.42, "MP_91_98": 939.42},
    201205: {"MP_01_44": 932.72, "MP_45_60": 917.55, "MP_61_79": 903.65, "MP_80_90": 882.17, "MP_91_98": 882.17},
    201105: {"MP_01_44": 887.46, "MP_45_60": 873.03, "MP_61_79": 859.80, "MP_80_90": 839.36, "MP_91_98": 839.36},
    201001: {"MP_01_44": 811.80, "MP_45_60": 798.60, "MP_61_79": 786.50, "MP_80_90": 767.80, "MP_91_98": 767.80}
}

def recupera_chave_anomes(anomes: int) -> int:
    #exemplo anomes = 202208 vale a tabela salarial de 202205
    datas = [201001, 201105, 201205, 201305, 201405, 201505, 201605, 201705, 201805, 201905, 202005, 202105, 202205, 202305, 202405, 202505]
    i = len(datas) - 1
    while anomes <= datas[i]:
        i = i - 1
    return datas[i] 

def recupera_chave_padrao(valor: int) -> str:
    if valor >= 1 and valor <= 44:
        return "MP_01_44"
    elif valor >= 45 and valor <= 60:
        return "MP_45_60"
    elif valor >= 61 and valor <= 79:
        return "MP_61_79"
    elif valor >= 80 and valor <= 90:
        return "MP_80_90"
    elif valor >= 91 and valor <= 98:
        return "MP_91_98"
    else:
        raise Exception(f"Não existe padrão para o valor {valor}")    


def recupera_multiplicadores(chave: int) -> dict:
    if chave in multiplicadores:
        return multiplicadores[chave]
    else:
        raise Exception(f"A chave {chave} não foi encontrada!")


def recupera_salario(padrao: int, anomes: int) -> float:
    indices = [0, 1.0000, 1.0326, 1.0662, 1.1009, 1.1367, 1.1737, 1.2120, 1.2514, 1.2922, 1.3342, 1.3777, 1.4225, 1.4688, 1.5166, 1.5660, 1.6170, 1.6697, 1.7240, 1.7801, 1.8381, 1.8979, 1.9597, 2.0235, 2.0894, 2.1574, 2.2277, 2.3002, 2.3751, 2.4524, 2.5323, 2.6147, 2.6998, 2.7877, 2.8785, 2.9722, 3.0690, 3.1689, 3.2721, 3.3786, 3.4886, 3.6022, 3.7195, 3.8406, 3.9656, 4.0947, 4.2280, 4.3657, 4.5078, 4.6546, 4.8061, 4.9626, 5.1242, 5.2910, 5.4632, 5.6411, 5.8248, 6.0144, 6.2102, 6.4124, 6.6212, 6.8367, 7.0593, 7.2892, 7.5265, 7.7715, 8.0245, 8.2858, 8.5556, 8.8341, 9.1217, 9.4187, 9.7254, 10.0420, 10.3689, 10.7065, 11.0551, 11.4150, 11.7867, 12.1703, 12.6521, 13.1530, 13.6738, 14.2151, 14.7779, 15.3630, 15.9712, 16.6036, 17.2609, 17.9443, 18.6547, 19.3932, 20.1610, 20.8702, 21.6087, 22.3472, 23.0857, 23.8242, 24.5627]  

    chave_anomes = recupera_chave_anomes(anomes)
    chave_padrao = recupera_chave_padrao(padrao)

    multiplicador_dict = recupera_multiplicadores(chave_anomes)

    if not chave_padrao in multiplicador_dict:
        raise Exception(f"A chave {chave_padrao} não foi encontrada")
    
    multiplicador = multiplicador_dict[chave_padrao]

    return round(indices[padrao] * multiplicador, 2)


def next(anomes: int) -> int:
    ano = anomes // 100
    mes = anomes % 100
    mes = mes + 1
    if mes == 13:
        mes = 1
        ano = ano + 1
    return ano*100 + mes

def calculo_diferenca_salarial(trab: dict) -> list:
    anomes_ent = trab['anomes_ent']
    anomes = trab['anomes_promo']
    padrao_parado = trab['padrao']
    padrao = padrao_parado + 1
    delta = 0
    resultado = []
    total = 0
    quantidade_salto_simples = 0
    while anomes <= trab['anomes_atual']:
        adicional = calculo_quinquenio(anomes_ent, anomes)
        salario_parado = recupera_salario(padrao_parado, anomes)
        salario_andando = recupera_salario(padrao, anomes)
        diferenca = (salario_andando - salario_parado)
        total += diferenca
        resultado.append([anomes, padrao, salario_parado, salario_andando, f"{adicional}%", round(diferenca * 100) * 0.01])
        anomes = next(anomes)
        delta = delta + 1
        if delta % 12 == 0:
            valor_salto = salto(padrao, trab['jornada'], trab['cargo'], quantidade_salto_simples)
            padrao = padrao + valor_salto
            if valor_salto == 3:
                quantidade_salto_simples = 0

    print("Total", total)
    return resultado


def calculo_quinquenio(anomes_entrada: int, anomes: int) -> int:
    #calcula o valor em percentual do adicional do servidor, por exemplo, se servidor
    #tem adicional de 20%, ele retornará 20

    mes_ent = anomes_entrada % 100
    ano_ent = anomes_entrada // 100

    mes = anomes % 100
    ano = anomes // 100

    meses_trabalhados = (ano * 12 + mes + 1 - (ano_ent * 12 + mes_ent)) 
    if anomes_entrada >= 200307:
        if meses_trabalhados >= 36 and meses_trabalhados < 50:
            return 6
        else:
            return max((meses_trabalhados // 60) * 10, 70)
    else:
        return (meses_trabalhados // 60) * 10


def salto(padrao: int, jornada: int, cargo: str, quantidade_salto_simples: int) -> int:
    classe = recupera_classe(padrao, jornada, cargo)
    if classe in ('E', 'D'):
        if quantidade_salto_simples == 1:
            return 3
        else:
            return 1
    else:
        if quantidade_salto_simples == 2:
            return 3
        else:
            return 1 


def limites_carreira(padrao: int, jornada: int, cargo: str) -> tuple:
    if cargo.lower() == 'agente':
        if jornada == 30:
            return (30, 44, 60, 79, 92)
        else:
            return (36, 50, 66, 85, 98)
    elif cargo.lower() == 'oficial':
        if jornada == 30:
            return (44, 60, 79, 92)
        else:
            return (50, 66, 85, 98)
    else:
        if jornada == 30:
            return (60, 79, 92)
        else:
            return (66, 85, 98)



def final_carreira(padrao: int, jornada: int, cargo: str) -> bool:
    final = limites_carreira(padrao, jornada, cargo)
    return padrao in final

def recupera_classe(padrao: int, jornada: int, cargo: str) -> str:
    limites = limites_carreira(padrao, jornada, cargo)
    if cargo.lower() == 'agente':
        classes = ('E', 'D', 'C', 'B', 'A')
    elif cargo.lower() == 'oficial':
        classes = ('D', 'C', 'B', 'A')
    else:
        classes = ('C', 'B', 'A')
    for i in range(len(limites)):
        if padrao <= limites[i]:
            return classes[i]

def progressao_carreira(total_meses, step_inicial=0):
    """
    Mostra mes a mes o step do trabalhador.
    Regra: a cada ano (12 meses) o trabalhador ganha steps:
        - anos impares (1o, 3o, 5o...) -> avanca 1 step
        - anos pares   (2o, 4o, 6o...) -> avanca 3 steps
    O incremento do ano acontece no primeiro mes daquele ano
    e o step permanece constante ate o fim do ano.
    """
    step_atual = step_inicial

    for mes in range(1, total_meses + 1):
        ano_atual = (mes - 1) // 12 + 1        # em que ano estamos
        mes_no_ano = (mes - 1) % 12 + 1        # mes dentro do ano (1 a 12)

        # No primeiro mes de cada ano, aplica o incremento
        if mes_no_ano == 1:
            incremento = 1 if ano_atual % 2 != 0 else 3
            step_atual += incremento

        print(f"Mes {mes:3d} | Ano {ano_atual} (mes {mes_no_ano:2d}) | Step: {step_atual}")

    return step_atual


@app.route("/api/v1/diferenca_salarial", methods=["POST"])
@cross_origin()
def get_diferenca_salarial():
    aux = request.json
    agora = datetime.now()
    ano = agora.year
    mes = agora.month

    ingresso = aux['data_ingresso'].split('-')
    
    data_ingresso = int(ingresso[0]) * 100 + int(ingresso[1])
    trab = {
        "padrao": int(aux['padrao']), 
        "anomes_promo": int(aux['ano']) * 100 + int(aux['mes']), 
        "anomes_atual": ano * 100 + mes, 
        "jornada": int(aux['jornada']), 
        "anomes_ent": data_ingresso
    }
    #print(trab)
    dados = calculo_diferenca_salarial(trab)
    return jsonify(dados), 200



def teste_recuperacao_classe():
    cargos = ['agente', 'oficial', 'analista']
    jornada = 35
    inicio = [26, 34, 48]
    for i in range(3):
        cargo = cargos[i]
        padrao = inicio[i]
        while padrao < 92:
            classe = recupera_classe(padrao, jornada, cargo)
            print("Padrao", padrao, classe, cargo)
            padrao = padrao + 1



if __name__ == "__main__":
    app.run(debug=True)


    # Exemplo: mostrar 48 meses (4 anos) de progressao
    #progressao_carreira(48, 26)

    #Vamos represetar um trabalhador real e um trabalhador ideal que vai ganhando as promocoes
    #trab_real = {"padrao": 50, "anomes_promo": 202204, "anomes_atual": 202608, "carga": 35, "anomes_ent": 200706}
    #dados = calculo_diferenca_salarial(45, 202208, 202609, 35, 200406)
    #dados = calculo_diferenca_salarial(trab_real)

    #for info in dados:
    #    print(info)
    #ano = 202506
    #while ano > 200906:
    #    print(f"Salarios de {ano}")
    #    for i in range(26, 98):
    #        salario = recupera_salario(i, ano)
    #        print(f"Sal: {salario} padrao: {i}")
    #    ano = ano - 100
