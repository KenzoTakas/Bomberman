# Bomberman — Trabalho Final de POO (UFPel 2026/2)

Jogo inspirado no Bomberman, feito em Java com interface gráfica Swing escrita à mão, sem bibliotecas externas.

## Como abrir e rodar no NetBeans

O projeto usa a estrutura de um projeto **Ant** do NetBeans: o código fica em `src/` e os mapas em `mapas/`.

1. Se a pasta `nbproject/` ainda não existir, crie o projeto em **File > New Project > Java with Ant > Java Project with Existing Sources**:
   - em *Project Folder*, escolha esta pasta;
   - em *Source Package Folders*, adicione a pasta `src`.
2. Se ela já existir, abra o projeto em **File > Open Project** e escolha esta pasta.
3. Clique em **Run**. Se o NetBeans pedir a classe principal, escolha **`br.ufpel.poo.bomberman.Main`**.

O jogo lê `mapas/` e grava `ranking.txt` e `save.txt` na **raiz do projeto**. Rodando pelo NetBeans, a raiz já é o diretório de trabalho.

Também dá para rodar pelo terminal, a partir da raiz do projeto:

```
javac -encoding UTF-8 -d build/classes $(find src -name "*.java")
java -cp build/classes br.ufpel.poo.bomberman.Main
```

## Controles

| Tecla | Ação |
|---|---|
| Setas ou W A S D | Andar (só na horizontal e na vertical) |
| Barra de espaço | Plantar bomba |

Botões da partida:
- **Pausar/Continuar**: para os inimigos e o relógio das bombas.
- **Dica**: informe "linha coluna" (ex.: `5 7`) e o jogo diz se há power-up escondido por perto. São 3 por partida, e os números das linhas e colunas aparecem na borda do mapa.
- **DEBUG**: mostra o que está embaixo dos caixotes.
- **Sair**: oferece *Reiniciar Jogo* ou *Novo Jogo*.

## Regras principais

- O jogador começa com 3 vidas, 1 bomba por vez e raio de explosão 1.
- A bomba explode 5 s depois de plantada. O fogo vai em cruz até o raio: para na parede e destrói o caixote, parando nele.
- **Vitória**: eliminar todos os inimigos e depois entrar na porta de saída (**S**).
- **Derrota**: as vidas acabam.
- **Pontuação**: caixote +10, inimigo +100, vitória +500.
- **Power-ups**, escondidos sob caixotes:
  - **R**: +1 no raio da explosão;
  - **B**: +1 bomba simultânea.
- **Inimigos**:
  - **C** (Comum): lento, anda aleatoriamente;
  - **R** (Rastreador): rápido, persegue em linha reta;
  - **S** (Sabotador): transforma bombas em armadilhas.

| Dificuldade | Caixotes | Comuns | Rastreadores | Sabotadores |
|---|---|---|---|---|
| Fácil | 35 | 3 | 1 | 0 |
| Médio | 45 | 3 | 2 | 1 |
| Difícil | 55 | 3 | 2 | 2 |

Todos os níveis têm 2 power-ups de raio, 2 de bomba e 1 porta.

## Onde estão os conceitos de POO

| Conceito | Onde |
|---|---|
| **Herança** | `Jogador` e `Inimigo` herdam de `Personagem`. `InimigoComum`, `InimigoRastreador` e `InimigoSabotador` herdam de `Inimigo`. `Parede` e `Caixote` herdam de `Bloco`. `PowerUpRaio` e `PowerUpBomba` herdam de `PowerUp`. As telas herdam de `JPanel`/`JFrame`. |
| **Classes abstratas** | `Personagem`, `Inimigo` (método abstrato `mover()`), `Bloco` e `PowerUp` |
| **Polimorfismo** | `mover()` é diferente em cada inimigo. `aplicar(Jogador)` é diferente em cada power-up. `receberExplosao()` e `getPontos()` são chamados pela explosão sem saber o tipo do objeto (`Jogo.explodir`). Também `getSimbolo()` e `paintComponent` sobrescrito em `PainelMapa`. |
| **Interface** | `IDestrutivel` (`receberExplosao()`, `getPontos()`), implementada por `Jogador`, `Inimigo` e `Caixote`. A `Parede` não implementa. |
| **Encapsulamento** | Todos os atributos são `private`, com getters e setters quando fazem sentido (ex.: `Jogador`, `Celula`, `Bomba`). |
| **Composição** | `Jogo` tem `Tabuleiro`, `Jogador`, lista de `Inimigo` e lista de `Bomba`. `Tabuleiro` tem uma matriz de `Celula`. `Celula` tem `Bloco`, `PowerUp` e `Bomba`. |
| **Exceções personalizadas** | `MovimentoInvalidoException` (lançada em `Jogo.moverJogador`), `LimiteDeBombasAtingidoException` (lançada em `Jogo.plantarBomba`) e `ArquivoInvalidoException` (mapa ou save com problema). As duas primeiras são tratadas no teclado (`TelaJogo.tratarTecla`). Erros de arquivo são tratados na `JanelaPrincipal` e na `TelaJogo` com mensagens, sem fechar o programa. |
| **Threads** | Uma thread por inimigo (`Inimigo.run`, com `Thread.sleep` para a velocidade). Uma thread por bomba (`Bomba.run`, o cronômetro). Uma thread que redesenha a tela (`TelaJogo.run`). O acesso ao tabuleiro é protegido com `synchronized` em `Jogo` e com `synchronized (jogo)`. As threads terminam pela flag `ativo`. |
| **Arquivos** | `LeitorMapa` lê `mapas/*.txt`. `Ranking` lê e grava `ranking.txt`. `ArquivoSave` lê e grava `save.txt`. |

## Arquivos de dados

- `mapas/facil.txt`, `mapas/medio.txt` e `mapas/dificil.txt` têm 15x15 caracteres: `#` parede, `.` chão e `J` início do jogador.
- `ranking.txt` tem uma linha `nome;pontos` por jogador, com os 10 melhores.
- `save.txt` é um texto legível com:
  - o nome, a dificuldade e a semente;
  - os atributos do jogador;
  - o mapa linha a linha;
  - a lista de inimigos.

## Interpretações do enunciado

Onde o PDF deixa margem, foi escolhida a interpretação mais simples que atende ao texto.

1. **Mapa aleatório a partir de arquivo**: o arquivo de cada dificuldade define as paredes fixas e o início do jogador. Caixotes, power-ups, porta e inimigos são sorteados com uma **semente** guardada pelo jogo. O mapa tem 15x15 (o PDF cita 20x20 e 40x40 só como exemplo), mas o código aceita qualquer tamanho quadrado.
2. **Personagens na matriz**: a matriz guarda blocos, itens e bombas. O jogador e os inimigos ficam no `Jogo`, cada um com sua linha e coluna.
3. **Perder uma vida**, por fogo ou por encostar num inimigo, reinicia a fase, como pede o enunciado. A fase volta ao começo com a mesma semente: mesmo mapa, inimigos nas posições iniciais e jogador no início. As vidas, a pontuação e as dicas continuam. O raio e as bombas voltam a 1, porque os power-ups voltam a ficar escondidos no mapa. A tela de fim de jogo só aparece quando as vidas chegam a zero.
4. **Reiniciar Jogo** recria a partida com a mesma dificuldade e semente: mesmo mapa e mesmas posições iniciais, com 3 vidas e pontuação zerada.
5. **Ranking**: é ordenado por pontuação e gravado no fim de toda partida, com vitória ou derrota.
6. **Rastreador**: a cada passo, se o jogador estiver na mesma linha ou coluna, sem parede, caixote ou bomba no meio, ele anda um passo na direção do jogador. Senão, anda aleatoriamente.
7. **Sabotador**: "encontrar" uma bomba significa que ela está numa célula vizinha (N, S, L ou O) e passaram menos de 2,5 s desde que foi plantada.
   - A armadilha é desenhada como caixote e o cronômetro para.
   - Ela explode na hora se o jogador tentar entrar na célula ou se o fogo de outra bomba a atingir.
   - Armadilhas não contam no limite de bombas do jogador.
8. **Reação em cadeia**: uma bomba atingida pelo fogo explode na hora, e a chama para nela.
9. **Fogo**: aparece na tela por 0,5 s, mas o dano acontece só no instante da explosão. A porta e os power-ups já revelados não são destruídos pelo fogo.
10. **Dica**: "proximidades" é um quadrado 5x5 em volta da posição informada, e a resposta é só "sim" ou "não". Posição inválida não gasta dica.
11. **Diálogos e pausa**: durante os diálogos de Dica e Sair o jogo fica pausado. Fechar no X o diálogo do Sair continua a partida. Fechar no X o diálogo de fim de jogo vale como "Novo Jogo".
12. **DEBUG**: além de power-ups e porta, mostra as armadilhas camufladas, marcadas com `!`.
13. **Salvar**:
    - O PDF coloca "salvar" no Sair da tela inicial. Por isso, ao escolher **Sair > Novo Jogo** durante uma partida, ela fica guardada, e o **Sair** da tela inicial oferece *Salvar e sair* ou *Sair sem salvar*. A tela inicial avisa quando há partida para salvar.
    - Bombas plantadas não são salvas.
    - O jogo salvo é aberto em **Jogar > Carregar jogo salvo**.
14. **Pausa**: as threads continuam vivas, mas os inimigos não andam e as bombas não contam tempo. Ao sair, reiniciar ou no fim de jogo, as threads são encerradas pela flag `ativo`, nunca com `stop()`.
15. **Inimigos**: podem ocupar a mesma célula, mas não atravessam parede, caixote nem bomba.
