# Clínica Popular — Sistema de Gerenciamento de Fila de Atendimento

Aplicação desktop em **Java (Swing)** que organiza o fluxo de pacientes de uma clínica: cadastro na recepção, emissão de senha com prioridade na triagem, chamada e atendimento pelo médico e acompanhamento administrativo.

Projeto da disciplina **Estruturas de Dados** — Bacharelado em Sistemas de Informação, IFBA (Campus Vitória da Conquista), 2026.2.
Este repositório contém a **Unidade II (implementação)**.

## Equipe

| Integrante | User Story |
|---|---|
| Felipe Juan Dias Gonçalves | US01 — Recepção: cadastro e consulta de pacientes |
| Vanderson dos Santos Gomes | US02 — Enfermagem: triagem e emissão de senha |
| Débora de Jesus Lima | US03 — Médico: chamada e atendimento |
| Vinícius Silva Passos | US04 — Administrador: acompanhamento |

O backlog (User Stories e Subtasks, chave **SGFA**) está no Jira:
[ver backlog](https://vandersoncrw0789.atlassian.net/issues/?jql=project+%3D+SGFA+ORDER+BY+cf%5B10019%5D+ASC)
(é necessário ter acesso ao projeto).

## Estruturas de dados utilizadas

| Estrutura | Onde é usada | Classe |
|---|---|---|
| `ArrayList` | Cadastro de pacientes | `Clinica` |
| Fila de prioridade (`ArrayList` com inserção ordenada) | Fila de espera: prioridade e, no empate, ordem de chegada | `FilaPrioridade` |
| Pilha / LIFO (`Stack`) | Histórico de atendimentos finalizados, do mais recente ao mais antigo | `HistoricoAtendimentos` |

## Como executar

Requisito: **Java 8 ou superior**.

```bash
java -jar ClinicaPopular.jar
```

Em muitos sistemas também funciona dar dois cliques no `ClinicaPopular.jar`.

### Recompilar (exige JDK)

```bash
sh compilar.sh      # Linux/macOS
compilar.bat        # Windows
```

### Testes automatizados

Há 37 verificações das regras de negócio em `testes/TesteRegras.java`.

```bash
sh testar.sh        # Linux/macOS
testar.bat          # Windows
```

## Roteiro rápido de uso

1. Na tela inicial, clique em **Carregar dados de exemplo** (opcional) ou cadastre pacientes pela Recepção.
2. **Recepção:** cadastrar novo paciente ou buscar por CPF.
3. **Enfermagem:** buscar o paciente pelo CPF, escolher a prioridade e **Emitir senha**.
4. **Médico:** **Chamar próximo paciente** e depois **Finalizar atendimento**.
5. **Administrador:** abas Geral, Pacientes, Fila e Histórico.

CPFs válidos para teste: `529.982.247-25` e `111.444.777-35`
(os dados de exemplo já usam `123.456.789-09`, `234.567.890-92`, `987.654.321-00` e `345.111.222-10`).

## Regras de negócio

- Nome completo obrigatório (somente letras); idade entre 0 e 120; telefone com DDD.
- CPF com 11 dígitos e dígitos verificadores válidos; não permite CPF repetido.
  (Para desligar a conferência dos dígitos, mude `VALIDAR_DIGITOS_CPF` para `false` em `Clinica.java`.)
- A senha só é emitida para paciente já cadastrado e com prioridade escolhida.
- Um paciente não pode ter duas senhas ao mesmo tempo (aguardando ou em atendimento).
- Fila ordenada por prioridade (Urgente > Prioritário > Normal) e, dentro da mesma, por ordem de chegada.
- O médico só chama o próximo paciente se não houver atendimento em andamento e se houver fila.
- Ao finalizar, a senha vai para o histórico (pilha).
- Os dados ficam apenas em memória: ao fechar o programa, tudo é apagado.

## Arquitetura

```
src/clinicapopular/
├── Main.java          # ponto de entrada
├── dados/             # camada de dados
│   ├── Paciente, Senha, Prioridade
│   ├── FilaPrioridade
│   └── HistoricoAtendimentos
├── negocio/           # regras de negócio
│   ├── Clinica (controladora)
│   ├── Validador (CPF, formatação)
│   ├── RegraNegocioException
│   └── DadosExemplo
├── ui/                # interface gráfica (Swing): 13 telas + componentes
└── demo/              # modo demonstração
testes/TesteRegras.java
```

### Telas

Seguem o protótipo do Figma e o diagrama de navegação da Unidade I, com os mesmos códigos:

| Perfil | Telas |
|---|---|
| Geral | 00 `TelaPerfil` |
| Recepção | REC-01 `TelaMenuRecepcao` · REC-02 `TelaCadastroPaciente` · REC-03 `TelaBuscaCpf` |
| Enfermagem | ENF-01 `TelaPainelTriagem` · ENF-02 `TelaPrioridadeSenha` · ENF-03 `TelaFilaEspera` |
| Médico | MED-01 `TelaChamarProximo` · MED-02 `TelaEmAtendimento` |
| Administrador | ADM-01 `TelaDashboard` · ADM-02 `TelaListaPacientes` · ADM-03 `TelaFilaPrioridade` · ADM-04 `TelaHistoricoPilha` |

`JanelaPrincipal` controla a navegação entre as telas; as demais classes são componentes visuais reutilizáveis.

## Modo demonstração

O programa pode rodar sozinho, percorrendo todas as partes do roteiro, com cursor simulado, digitação automática, legendas e o código-fonte de cada método ao lado da tela (cerca de 16 minutos).

```bash
sh demo.sh                              # Linux/macOS (demo.bat no Windows)
java -jar ClinicaPopular.jar --demo
```

`ESPAÇO` pausa/continua e `ESC` encerra. Opções: `--parte=N` (começa na parte N), `--so` (com `--parte`, executa só aquela parte) e `--velocidade=X` (1 = normal).

## Conteúdo do repositório

| Item | Descrição |
|---|---|
| `ClinicaPopular.jar` | executável |
| `src/` | código-fonte |
| `testes/` | testes das regras de negócio |
| `compilar.*`, `testar.*`, `demo.*` | scripts de apoio |
| `LEIAME.txt` | instruções originais entregues com o trabalho |
