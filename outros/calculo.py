def obter_faixa(numero):
    """Retorna a letra da faixa com base no número atual."""
    if 21 <= numero <= 36: return 'E'
    elif 37 <= numero <= 50: return 'D'
    elif 51 <= numero <= 66: return 'C'
    elif 67 <= numero <= 85: return 'B'
    else: return 'Indefinida'

def evolucao_mensal_salarial(numero_atual, anos):
    numero = numero_atual
    
    # Variáveis de estado
    salto_35_50 = 3
    ano_faixa_c_b = 1
    
    total_meses = anos * 12
    
    print(f"{'MÊS':<10} | {'NÚMERO':<10} | {'FAIXA':<10} | {'STATUS'}")
    print("-" * 50)
    print(f"Mês 0      | {numero:<10} | Faixa {obter_faixa(numero):<4} | Início")
    
    for mes in range(1, total_meses + 1):
        status = "-"
        
        # A progressão acontece a cada 12 meses fechados
        if mes % 12 == 0:
            if numero < 85:
                if numero < 35:
                    numero += 1
                elif 35 <= numero < 50:
                    numero += salto_35_50
                    salto_35_50 = 1 if salto_35_50 == 3 else 3
                else: # numero >= 50
                    if ano_faixa_c_b < 3:
                        numero += 1
                        ano_faixa_c_b += 1
                    else:
                        numero += 3
                        ano_faixa_c_b = 1
                
                # Trava no limite máximo
                if numero > 85:
                    numero = 85
                    
            status = "Progressão!"
            
        # Imprime o estado do mês atual
        print(f"Mês {mes:<6} | {numero:<10} | Faixa {obter_faixa(numero):<4} | {status}")
        
    return numero

# --- Testando o código ---
# Simulando um trabalhador que começa no número 33 por 4 anos
print("Simulação: Iniciando no número 33 por 4 anos (48 meses)\n")
numero_final = evolucao_mensal_salarial(33, 4)
print("-" * 50)
print(f"O trabalhador terminou no número {numero_final}.")